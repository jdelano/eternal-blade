package dev.eternalblade.breach;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.MeridianHatchBlock;
import dev.eternalblade.site.DigSites;
import dev.eternalblade.world.Builds;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Ada Vane's workshop, on the far side of the Moon (DESIGN.md, "The Breach"): her plans for the Breach Stabilizer on
 * her bench, and outside it her pad, the one place the Fold is near enough for the Stabilizer to reach.
 *
 * <p>Landing on the Moon (chapter 8's quest) runs {@code /eternalblade workshop}, which picks the workshop's place the
 * first time (on the Moon, in land nobody has explored, {@link #MIN} to {@link #MAX} blocks from where that player is:
 * the far side from where they came down) and gives a map to it. It's built once its land is loaded, by
 * {@link WorkshopBuilder}. {@code /eternalblade workshop here} builds it where a game master stands, for testing, and
 * {@code info} says where it is; {@code bunker} builds Ada's bunker (chapter 8's vault) under a workshop built before
 * the bunker was part of it.
 */
public final class AdaWorkshop extends SavedData {
    public static final int MIN = 1500, MAX = 2500;
    /** How far from the pad's middle a Breach Stabilizer may open a crack, across and up or down. */
    public static final int PAD_REACH = 8, PAD_HEIGHT = 6;
    /** How far the workshop reaches from its pad, for choosing its place and for its land to be loaded before it's built. */
    private static final int RADIUS = 24, REACH = 40;
    /** Within this many blocks of the pad, a Stabilizer off it is at the workshop, and is told the pad is the disc out front. */
    private static final int NEAR = 48;
    private static final String[] COMPASS = {"north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest"};

    /** Where the pad's middle is (its floor, once built), which way is the hall behind it, and whether it's built. */
    private record Site(BlockPos pad, Direction back, boolean built) {
        static final Codec<Site> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pad").forGetter(Site::pad),
                Direction.CODEC.fieldOf("back").forGetter(Site::back),
                Codec.BOOL.fieldOf("built").forGetter(Site::built)
        ).apply(instance, Site::new));
    }

    private static final Codec<AdaWorkshop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Site.CODEC.optionalFieldOf("site").forGetter(data -> Optional.ofNullable(data.site))
    ).apply(instance, site -> new AdaWorkshop(site.orElse(null))));
    private static final SavedDataType<AdaWorkshop> TYPE = new SavedDataType<>(EternalBlade.id("ada_workshop"), AdaWorkshop::new, CODEC);

    private @Nullable Site site;

    private AdaWorkshop() {
        this(null);
    }

    private AdaWorkshop(@Nullable Site site) {
        this.site = site;
    }

    private static AdaWorkshop get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(AdaWorkshop::onRegisterCommands);
        bus.addListener(AdaWorkshop::onServerTick);
    }

    /** Whether {@code pos} is on or near the pad of a built workshop: where the Stabilizer can reach the Fold. */
    public static boolean atPad(ServerLevel level, BlockPos pos) {
        if (!level.dimension().equals(BreachStabilizerBlockEntity.MOON)) return false;
        Site site = get(level.getServer()).site;
        if (site == null || !site.built()) return false;
        BlockPos pad = site.pad();
        double dx = pos.getX() - pad.getX(), dz = pos.getZ() - pad.getZ();
        return dx * dx + dz * dz <= PAD_REACH * PAD_REACH && Math.abs(pos.getY() - pad.getY()) <= PAD_HEIGHT;
    }

    /**
     * Unseals the hatch to Ada's bunker, once the Breach's reading completes; returns whether there was a sealed one.
     * (A player carrying the Fold Coordinates can unseal it too: see {@link MeridianHatchBlock}.)
     */
    public static boolean unsealHatch(ServerLevel level) {
        Site site = get(level.getServer()).site;
        if (site == null || !site.built()) return false;
        BlockPos hatch = WorkshopBuilder.hatch(level, site.pad(), site.back());
        return level.isLoaded(hatch) && MeridianHatchBlock.unseal(level, hatch, false);
    }

    /** Where the pad's middle is, once the workshop is built; null before. */
    public static @Nullable BlockPos pad(ServerLevel level) {
        Site site = get(level.getServer()).site;
        return site == null || !site.built() ? null : site.pad();
    }

    /**
     * What a Stabilizer at {@code pos} on the Moon, but not at the pad, tells the player: how far the pad is and which
     * way, or how far up or down when it's over or under it; that it's the disc out front, near the workshop; or, before
     * the workshop is built, only that it has to be at Ada's pad.
     */
    public static Component offPad(ServerLevel level, BlockPos pos) {
        BlockPos pad = pad(level);
        if (pad == null) return Component.translatable("message.eternalblade.breach.not_pad");
        int dx = pad.getX() - pos.getX(), dz = pad.getZ() - pos.getZ();
        long across = Math.round(Math.sqrt((double) dx * dx + (double) dz * dz));
        if (across <= PAD_REACH) {
            int dy = pad.getY() - pos.getY();
            return Component.translatable("message.eternalblade.breach.pad_" + (dy < 0 ? "below" : "above"), Math.abs(dy));
        }
        Component way = Component.translatable("message.eternalblade.compass." + compass(dx, dz));
        return Component.translatable("message.eternalblade.breach.pad_" + (across <= NEAR ? "near" : "far"), across, way);
    }

    /** The way (dx, dz) points, as one of eight compass points: north is -z, east +x. */
    static String compass(int dx, int dz) {
        double degrees = Math.toDegrees(Math.atan2(dx, -dz));
        return COMPASS[Math.floorMod((int) Math.round(degrees / 45.0), COMPASS.length)];
    }

    // --- Building

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        AdaWorkshop data = get(server);
        Site site = data.site;
        if (site == null || site.built()) return;
        ServerLevel level = server.getLevel(BreachStabilizerBlockEntity.MOON);
        BlockPos pos = site.pad();
        if (level == null || !level.hasChunksAt(pos.getX() - REACH, pos.getZ() - REACH, pos.getX() + REACH, pos.getZ() + REACH)) return;
        data.site = build(level, pos, site.back());
        data.setDirty();
    }

    /** Builds the workshop round (x, z) of {@code near}, its floor where the ground is, and returns its site. */
    private static Site build(ServerLevel level, BlockPos near, Direction back) {
        int floor = WorkshopBuilder.floor(level, near, back);
        BlockPos pad = new BlockPos(near.getX(), floor, near.getZ());
        if (Builds.run(level, "Ada's workshop", pad, "/eternalblade workshop here builds it where you stand on the Moon.",
                () -> WorkshopBuilder.build(level, pad, back, level.getRandom()))) {
            EternalBlade.LOGGER.info("Built Ada's workshop on the Moon, its pad at {}", pad.toShortString());
        }
        return new Site(pad, back, true);
    }

    // --- Commands

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("workshop").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> give(List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("here").executes(context -> here(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("info").executes(context -> info(context.getSource())))
                        .then(Commands.literal("bunker").executes(context -> bunker(context.getSource())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> give(EntityArgument.getPlayers(context, "targets"))))));
    }

    /** Picks the workshop's place if it hasn't been, and gives each player a map to it. */
    private static int give(Collection<ServerPlayer> players) {
        if (players.isEmpty()) return 0;
        ServerPlayer first = players.iterator().next();
        MinecraftServer server = first.level().getServer();
        ServerLevel moon = server.getLevel(BreachStabilizerBlockEntity.MOON);
        if (moon == null) {
            first.sendSystemMessage(Component.translatable("message.eternalblade.workshop.no_moon"));
            return 0;
        }
        AdaWorkshop data = get(server);
        if (data.site == null) {
            BlockPos from = new BlockPos(first.getBlockX(), 0, first.getBlockZ());
            long start = System.nanoTime();
            BlockPos pos = DigSites.choose(moon, from, moon.getRandom(), MIN, MAX, RADIUS);
            data.site = new Site(pos, Direction.Plane.HORIZONTAL.getRandomDirection(moon.getRandom()), false);
            data.setDirty();
            EternalBlade.LOGGER.info("Ada's workshop will be at {} on the Moon ({} ms)", pos.toShortString(), (System.nanoTime() - start) / 1_000_000);
        }
        for (ServerPlayer player : players) {
            ItemStack map = DigSites.siteMap(moon, data.site.pad(), "item.eternalblade.workshop_map", "item.eternalblade.workshop_map.hint");
            if (!player.getInventory().add(map)) player.drop(map, false);
        }
        return players.size();
    }

    /** Builds the workshop with its pad where the player stands, the hall on the side they look toward: for testing. */
    private static int here(ServerPlayer player) {
        ServerLevel level = player.level();
        if (!level.dimension().equals(BreachStabilizerBlockEntity.MOON)) {
            player.sendSystemMessage(Component.literal("Ada's workshop has to be on the Moon."));
            return 0;
        }
        AdaWorkshop data = get(level.getServer());
        data.site = build(level, player.blockPosition(), player.getDirection());
        data.setDirty();
        player.sendSystemMessage(Component.literal("Built Ada's workshop, its pad at " + data.site.pad().toShortString()));
        return 1;
    }

    /** Builds Ada's bunker under a workshop built before the bunker was part of it. */
    private static int bunker(CommandSourceStack source) {
        Site site = get(source.getServer()).site;
        ServerLevel level = source.getServer().getLevel(BreachStabilizerBlockEntity.MOON);
        if (site == null || !site.built() || level == null) {
            source.sendFailure(Component.literal("Ada's workshop isn't built yet."));
            return 0;
        }
        WorkshopBuilder.bunker(level, site.pad(), site.back(), level.getRandom());
        BlockPos hatch = WorkshopBuilder.hatch(level, site.pad(), site.back());
        source.sendSuccess(() -> Component.literal("Built Ada's bunker, its hatch at " + hatch.toShortString()), false);
        return 1;
    }

    private static int info(CommandSourceStack source) {
        Site site = get(source.getServer()).site;
        String text = site == null ? "not chosen yet (landing on the Moon chooses it)"
                : "its pad at " + site.pad().toShortString() + " on the Moon" + (site.built() ? "" : ", waiting for its land to load");
        source.sendSuccess(() -> Component.literal("Ada's workshop: " + text), false);
        return 1;
    }
}
