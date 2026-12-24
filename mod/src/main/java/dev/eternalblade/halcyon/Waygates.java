package dev.eternalblade.halcyon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.site.DigSites;
import dev.eternalblade.world.Builds;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The two Waygates: the ruined one at home, which a Waygate Core rebuilds, and Halcyon's, which only lets people in
 * (John's call: a Mekanism Teleporter is the way home). When the Meridian fled they took its core and burned out its
 * socket behind them, so its ring stands dark, but for a moment as someone arrives.
 *
 * <p>Claiming chapter 7's Waygate quest runs {@code /eternalblade waygate}, which picks the home gate's place the first
 * time (in unexplored land 500 to 2500 blocks from world spawn, like a dig site) and gives a map to it. The ruin is
 * built once its chunks are loaded. Halcyon's gate is made the first time anyone steps through: near the middle of
 * Halcyon, on its ground and never on an island, its chunks generated there and then, with Halcyon's capital round it
 * (see {@link Towns}).
 */
public final class Waygates extends SavedData {
    private static final int HOME_MIN = 500, HOME_MAX = 2500;
    /** How far the gate reaches from its middle, in blocks, for choosing its place. */
    private static final int RADIUS = 10;
    /** How far from the chosen spot the gate may move, off water or out of another structure. */
    private static final int SHIFT = 24;
    /** The chunks within this many blocks of the chosen spot have to be loaded before the ruin is built. */
    private static final int REACH = SHIFT + RADIUS;
    private static final int COOLDOWN = 60;
    /** How long Halcyon's ring stays lit behind someone arriving, in ticks. */
    private static final int GLOW = 60;

    /** A gate: where its platform's middle is, and which way is through its ring. */
    private record Gate(ResourceKey<Level> dimension, BlockPos origin, Direction back, boolean built) {
        static final Codec<Gate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Gate::dimension),
                BlockPos.CODEC.fieldOf("origin").forGetter(Gate::origin),
                Direction.CODEC.fieldOf("back").forGetter(Gate::back),
                Codec.BOOL.fieldOf("built").forGetter(Gate::built)
        ).apply(instance, Gate::new));

        WaygateRing ring(ServerLevel level) {
            return WaygateRing.at(level, origin, back);
        }
    }

    private static final Codec<Waygates> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Gate.CODEC.optionalFieldOf("home").forGetter(data -> Optional.ofNullable(data.home)),
            Gate.CODEC.optionalFieldOf("halcyon").forGetter(data -> Optional.ofNullable(data.halcyon))
    ).apply(instance, (home, halcyon) -> new Waygates(home.orElse(null), halcyon.orElse(null))));
    private static final SavedDataType<Waygates> TYPE = new SavedDataType<>(EternalBlade.id("waygates"), Waygates::new, CODEC);

    private @Nullable Gate home;
    private @Nullable Gate halcyon;
    /** The server tick Halcyon's ring goes dark again after the last arrival. Not saved: a ring left lit goes dark at once. */
    private int darkAt;

    private Waygates() {
        this(null, null);
    }

    private Waygates(@Nullable Gate home, @Nullable Gate halcyon) {
        this.home = home;
        this.halcyon = halcyon;
    }

    private static Waygates get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Waygates::onRegisterCommands);
        bus.addListener(Waygates::onServerTick);
    }

    /** Halcyon's gate, building it first if nobody has been yet; null if there's no Halcyon. */
    public static @Nullable WaygateRing halcyonGate(MinecraftServer server) {
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        if (level == null) return null;
        return get(server).halcyonGate(level);
    }

    // --- Crossing

    /** A player stepped into the light of a Waygate in level. Halcyon's goes nowhere. */
    public static void travel(ServerPlayer player, ServerLevel level) {
        if (player.isOnPortalCooldown() || player.isPassenger()) return;
        player.setPortalCooldown(COOLDOWN);
        if (Halcyon.is(level)) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.waygate_halcyon"));
            return;
        }
        cross(player, level);
    }

    /** To Halcyon's gate, or (for {@code /eternalblade waygate travel} only) from Halcyon to the one at home. */
    private static void cross(ServerPlayer player, ServerLevel from) {
        MinecraftServer server = from.getServer();
        Waygates data = get(server);
        if (Halcyon.is(from)) {
            Gate home = data.home;
            ServerLevel level = home == null ? null : server.getLevel(home.dimension());
            if (home != null && home.built() && level != null) {
                arrive(player, level, home.ring(level));
            } else {
                TeleportTransition spawn = TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING);
                player.teleport(spawn);
                player.setPortalCooldown(COOLDOWN);
            }
            return;
        }
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        if (level == null) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.halcyon_missing"));
            return;
        }
        WaygateRing ring = data.halcyonGate(level);
        ring.open();
        data.darkAt = server.getTickCount() + GLOW;
        arrive(player, level, ring);
    }

    private static void arrive(ServerPlayer player, ServerLevel level, WaygateRing ring) {
        BlockPos at = ring.arrival();
        player.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, Set.of(), ring.facing().toYRot(), 0.0f, false);
        player.setPortalCooldown(COOLDOWN);
        level.playSound(null, at, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0f, 1.4f);
    }

    /** Halcyon's gate, chosen and built (with the land round it generated) if it isn't yet. */
    private WaygateRing halcyonGate(ServerLevel level) {
        if (halcyon != null) return halcyon.ring(level);
        long start = System.nanoTime();
        RandomSource random = level.getRandom();
        BlockPos near = DigSites.choose(level, BlockPos.ZERO, random, 32, 1500, RADIUS);
        for (int x = near.getX() - REACH; x <= near.getX() + REACH + 15; x += 16) {
            for (int z = near.getZ() - REACH; z <= near.getZ() + REACH + 15; z += 16) level.getChunk(x >> 4, z >> 4);
        }
        BlockPos origin = site(level, near);
        WaygateRing ring = WaygateRing.at(level, origin, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        Builds.run(level, "Halcyon's Waygate", origin, "Players still arrive there, but its ring may be broken.", () -> ring.build(false, random));
        halcyon = new Gate(level.dimension(), origin, ring.back(), true);
        setDirty();
        Towns.foundCapital(level, ring, random);
        EternalBlade.LOGGER.info("Built Halcyon's Waygate at {} ({} ms)", origin.toShortString(), (System.nanoTime() - start) / 1_000_000);
        return ring;
    }

    /** Puts out the light in Halcyon's ring once nobody is arriving: in worlds from before 0.3.0, too, where it was always lit. */
    private void darken(MinecraftServer server) {
        ServerLevel level = halcyon == null ? null : server.getLevel(halcyon.dimension());
        if (level == null || server.getTickCount() < darkAt) return;
        BlockPos pos = halcyon.origin();
        if (!level.hasChunksAt(pos.getX() - RADIUS, pos.getZ() - RADIUS, pos.getX() + RADIUS, pos.getZ() + RADIUS)) return;
        WaygateRing ring = halcyon.ring(level);
        if (!ring.lit()) return;
        ring.close();
        level.playSound(null, ring.center(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0f, 0.7f);
    }

    // --- The ruin at home

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        Waygates data = get(server);
        data.darken(server);
        Gate home = data.home;
        if (home == null || home.built()) return;
        ServerLevel level = server.getLevel(home.dimension());
        BlockPos pos = home.origin();
        if (level == null || !level.hasChunksAt(pos.getX() - REACH, pos.getZ() - REACH, pos.getX() + REACH, pos.getZ() + REACH)) return;
        BlockPos origin = site(level, pos);
        if (Builds.run(level, "the ruined Waygate", origin, "/eternalblade waygate here builds it where you stand.",
                () -> WaygateRing.at(level, origin, home.back()).build(true, level.getRandom()))) {
            EternalBlade.LOGGER.info("Built the ruined Waygate at {}", origin.toShortString());
        }
        data.home = new Gate(home.dimension(), origin, home.back(), true);
        data.setDirty();
    }

    /** Where to build: the ground at pos, or the first spot near it that's dry and outside any structure. */
    static BlockPos site(ServerLevel level, BlockPos pos) {
        BlockPos first = null;
        for (int distance = 0; distance <= SHIFT; distance += SHIFT / 2) {
            for (int step = 0; step < (distance == 0 ? 1 : 8); step++) {
                double angle = step * Math.PI / 4;
                BlockPos ground = Halcyon.groundAt(level, pos.getX() + (int) Math.round(Math.cos(angle) * distance),
                        pos.getZ() + (int) Math.round(Math.sin(angle) * distance));
                if (first == null) first = ground;
                if (level.getFluidState(ground).isEmpty() && level.getFluidState(ground.above()).isEmpty()
                        && !level.structureManager().getStructureWithPieceAt(ground, structure -> true).isValid()) {
                    return ground;
                }
            }
        }
        return first;
    }

    // --- Commands

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("waygate").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> give(List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("here").executes(context -> here(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("travel").executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            cross(player, player.level());
                            return 1;
                        }))
                        .then(Commands.literal("info").executes(context -> info(context.getSource())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> give(EntityArgument.getPlayers(context, "targets"))))));
    }

    /** Picks the home gate's place if it hasn't been, and gives each player a map to it. */
    private static int give(Collection<ServerPlayer> players) {
        if (players.isEmpty()) return 0;
        MinecraftServer server = players.iterator().next().level().getServer();
        Waygates data = get(server);
        if (data.home == null) {
            ServerLevel level = server.overworld();
            BlockPos spawn = level.getRespawnData().pos();
            long start = System.nanoTime();
            BlockPos pos = DigSites.choose(level, spawn, level.getRandom(), HOME_MIN, HOME_MAX, RADIUS);
            data.home = new Gate(level.dimension(), pos, Direction.Plane.HORIZONTAL.getRandomDirection(level.getRandom()), false);
            data.setDirty();
            EternalBlade.LOGGER.info("The ruined Waygate will be at {}, {} blocks from spawn ({} ms)", pos.toShortString(),
                    (int) Math.sqrt(spawn.distSqr(pos)), (System.nanoTime() - start) / 1_000_000);
        }
        ServerLevel level = server.getLevel(data.home.dimension());
        if (level == null) return 0;
        for (ServerPlayer player : players) {
            ItemStack map = DigSites.siteMap(level, data.home.origin(), "item.eternalblade.waygate_map", "item.eternalblade.waygate_map.hint");
            if (!player.getInventory().add(map)) player.drop(map, false);
        }
        return players.size();
    }

    /** Builds the ruined home gate where the player stands, facing the way they look: for testing. */
    private static int here(ServerPlayer player) {
        ServerLevel level = player.level();
        if (Halcyon.is(level)) {
            player.sendSystemMessage(Component.literal("The home Waygate can't be in Halcyon."));
            return 0;
        }
        BlockPos origin = player.blockPosition().below();
        Direction back = player.getDirection();
        WaygateRing.at(level, origin, back).build(true, level.getRandom());
        Waygates data = get(level.getServer());
        data.home = new Gate(level.dimension(), origin, back, true);
        data.setDirty();
        player.sendSystemMessage(Component.literal("Built the ruined Waygate at " + origin.toShortString()));
        return 1;
    }

    private static int info(CommandSourceStack source) {
        Waygates data = get(source.getServer());
        source.sendSuccess(() -> Component.literal("Home Waygate: " + describe(data.home)), false);
        source.sendSuccess(() -> Component.literal("Halcyon's Waygate: " + describe(data.halcyon)), false);
        return 1;
    }

    private static String describe(@Nullable Gate gate) {
        if (gate == null) return "not chosen yet";
        return gate.origin().toShortString() + " in " + gate.dimension().identifier() + (gate.built() ? "" : ", waiting for its chunks");
    }
}
