package dev.eternalblade.halcyon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.site.DigSites;
import dev.eternalblade.vault.MaelstromVault;
import dev.eternalblade.world.Builds;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Maelstrom: a storm that never ends over the wreck of the engine that became Entropy, with Ilse Marrow's vault at
 * its eye (chapter 7). There's one, chosen as Halcyon's capital is founded, {@link #MIN_DISTANCE} to
 * {@link #MAX_DISTANCE} blocks from it on dry, level ground.
 *
 * <p>Its storms are the Storms mod's pinned storms, set going as soon as it's chosen so they're there from the
 * start: a category 5 hurricane held over the eye, and three supercells held in its outer bands that put down
 * tornadoes of EF3 and up. They never weaken and never end. The wreck itself is too big to build as its land happens
 * to load, so when a player first comes within {@link #APPROACH} blocks its land is loaded on purpose, in the
 * background, and the wreck is built once it's all there (see {@link MaelstromBuilder}).
 *
 * <p>The vault's door stays shut until the engine's heart is set on the pedestal before it: a player wearing the
 * Stormeye Anchor tears the heart out of the hull, the ring round it comes down (see {@link MaelstromCollapse}), and
 * Halcyon's storms die with it (see {@link #heartTaken}).
 */
public final class Maelstrom extends SavedData {
    private static final int MIN_DISTANCE = 1500, MAX_DISTANCE = 2400;
    /** How far the wreck reaches from the eye: all of it has to be loaded to build it. */
    private static final int REACH = MaelstromBuilder.CRATER + 12;
    private static final int APPROACH = 700;
    /** How far from the eye the supercells are held, and how far they may wander. */
    private static final int BANDS = 300, WANDER = 200;
    /** How long after the heart is taken the last of Halcyon's storms die (once its ring is down), and how long the sky stays clear. */
    private static final int STILL = 140, CALM = 24_000;

    private static final String CHOSEN = "chosen", LOADING = "loading", BUILT = "built";

    private static final Codec<Maelstrom> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.optionalFieldOf("eye").forGetter(data -> Optional.ofNullable(data.eye)),
            Codec.STRING.optionalFieldOf("phase", CHOSEN).forGetter(data -> data.phase),
            Codec.BOOL.optionalFieldOf("storms", false).forGetter(data -> data.storms),
            BlockPos.CODEC.optionalFieldOf("door").forGetter(data -> Optional.ofNullable(data.door)),
            Codec.BOOL.optionalFieldOf("pedestal", false).forGetter(data -> data.pedestal),
            Codec.BOOL.optionalFieldOf("heart_taken", false).forGetter(data -> data.heartTaken),
            Codec.LONG.optionalFieldOf("still_at", -1L).forGetter(data -> data.stillAt),
            UUIDUtil.CODEC.listOf().optionalFieldOf("takers", List.of()).forGetter(data -> List.copyOf(data.takers))
    ).apply(instance, (eye, phase, storms, door, pedestal, heartTaken, stillAt, takers) ->
            new Maelstrom(eye.orElse(null), phase, storms, door.orElse(null), pedestal, heartTaken, stillAt, takers)));
    private static final SavedDataType<Maelstrom> TYPE = new SavedDataType<>(EternalBlade.id("maelstrom"), Maelstrom::new, CODEC);

    private @Nullable BlockPos eye;
    private String phase;
    private boolean storms;
    private @Nullable BlockPos door;
    /** Whether the vault has its pedestal for the engine's heart: vaults built before there was one get it added. */
    private boolean pedestal;
    /** Whether the heart has been taken; and the game time the storms left in Halcyon die then, or -1. */
    private boolean heartTaken;
    private long stillAt;
    /** The players who have had a heart: from the hull, or since then from the pedestal ({@link #mayCallHeart}). */
    private final Set<UUID> takers = new LinkedHashSet<>();

    private Maelstrom() {
        this(null, CHOSEN, false, null, false, false, -1L, List.of());
    }

    private Maelstrom(@Nullable BlockPos eye, String phase, boolean storms, @Nullable BlockPos door, boolean pedestal, boolean heartTaken,
                      long stillAt, List<UUID> takers) {
        this.eye = eye;
        this.phase = phase;
        this.storms = storms;
        this.door = door;
        this.pedestal = pedestal;
        this.heartTaken = heartTaken;
        this.stillAt = stillAt;
        this.takers.addAll(takers);
    }

    private static Maelstrom get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Maelstrom::onServerTick);
        bus.addListener(Maelstrom::onRegisterCommands);
    }

    /** Where the eye is while the engine's heart still beats in it, or null (not chosen yet, or the heart taken). */
    public static @Nullable BlockPos activeEye(MinecraftServer server) {
        Maelstrom data = get(server);
        return data.heartTaken ? null : data.eye;
    }

    /** Where the eye is, or null if it hasn't been chosen. */
    static @Nullable BlockPos eye(MinecraftServer server) {
        return get(server).eye;
    }

    /** Chooses where the Maelstrom is, far from the capital at from, and sets its storms going. Once only. */
    static void choose(ServerLevel level, BlockPos from, RandomSource random) {
        Maelstrom data = get(level.getServer());
        if (data.eye != null) return;
        long start = System.nanoTime();
        data.eye = DigSites.choose(level, from, random, MIN_DISTANCE, MAX_DISTANCE, REACH);
        data.phase = CHOSEN;
        data.setDirty();
        data.pinStorms(level, random);
        EternalBlade.LOGGER.info("The Maelstrom is at {}, {} blocks from Halcyon's capital ({} ms)", data.eye.toShortString(),
                (int) Math.sqrt(data.eye.distSqr(from.atY(data.eye.getY()))), (System.nanoTime() - start) / 1_000_000);
    }

    /** Sets the Maelstrom's storms going over the eye, if the Storms mod is there. */
    private void pinStorms(ServerLevel level, RandomSource random) {
        if (eye == null || !ModList.get().isLoaded("storms")) return;
        MinecraftServer server = level.getServer();
        CommandSourceStack source = server.createCommandSourceStack().withLevel(level).withPosition(Vec3.atCenterOf(eye)).withSuppressedOutput();
        run(server, source, "storms hurricane 5 " + eye.getX() + " " + eye.getY() + " " + eye.getZ() + " pinned 0");
        double turn = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double angle = turn + i * Math.PI * 2 / 3;
            int x = eye.getX() + (int) Math.round(Math.cos(angle) * BANDS), z = eye.getZ() + (int) Math.round(Math.sin(angle) * BANDS);
            run(server, source, "storms supercell " + x + " " + eye.getY() + " " + z + " pinned " + WANDER + " EF3");
        }
        storms = true;
        setDirty();
    }

    private static void run(MinecraftServer server, CommandSourceStack source, String command) {
        server.getCommands().performPrefixedCommand(source, command);
    }

    // --- The heart taken

    /**
     * Whether {@code player} can call a Heart of the Engine to them from the pedestal outside the vault. There's only one
     * in the hull, so once it's been taken, a player who's never had one (another team, on a server) can have their own;
     * and while the pedestal stands empty anyone can, in case it's been lost.
     */
    public static boolean mayCallHeart(ServerPlayer player, boolean pedestalEmpty) {
        Maelstrom data = get(player.level().getServer());
        return data.heartTaken && (pedestalEmpty || !data.takers.contains(player.getUUID()));
    }

    /** Whether the heart has been taken out of the hull. */
    public static boolean isHeartTaken(MinecraftServer server) {
        return get(server).heartTaken;
    }

    /** {@code player} has a heart of their own. */
    public static void hasHeart(ServerPlayer player) {
        Maelstrom data = get(player.level().getServer());
        if (data.takers.add(player.getUUID())) data.setDirty();
    }

    /**
     * The heart has been torn out of the engine: Halcyon's storms die with it, so the long way home is safe. Its
     * tornadoes rope out at once and the sky starts to clear (for a day: the weather is the same in every dimension,
     * so it clears at home too). Once the ring is down, {@link #STILL} ticks later, every storm, earthquake and tsunami
     * still in Halcyon is gone, the Maelstrom's own with them for good. Natural storms can come back, but rarely under
     * a clear sky.
     */
    public static void heartTaken(ServerLevel level) {
        MinecraftServer server = level.getServer();
        Maelstrom data = get(server);
        data.heartTaken = true;
        data.storms = false;
        data.stillAt = level.getGameTime() + STILL;
        data.setDirty();
        server.setWeatherParameters(CALM, 0, false, false);
        if (ModList.get().isLoaded("storms")) run(server, quiet(level), "storms dissipate");
    }

    /** Ends every storm still in Halcyon, once the heart's been taken and its ring has come down. */
    private void still(ServerLevel level) {
        stillAt = -1;
        setDirty();
        MinecraftServer server = level.getServer();
        if (ModList.get().isLoaded("storms")) run(server, quiet(level), "storms clear");
        for (ServerPlayer player : level.players()) player.sendSystemMessage(Component.translatable("message.eternalblade.halcyon_still"));
        EternalBlade.LOGGER.info("Halcyon's storms have died with the Maelstrom's heart");
    }

    private static CommandSourceStack quiet(ServerLevel level) {
        return level.getServer().createCommandSourceStack().withLevel(level).withSuppressedOutput();
    }

    // --- Building

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 7) return;
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        if (level == null) return;
        Maelstrom data = get(server);
        if (data.stillAt >= 0 && level.getGameTime() >= data.stillAt) data.still(level);
        if (data.eye == null) {
            if (level.players().isEmpty()) return;
            WaygateRing ring = Waygates.halcyonGate(server);
            if (ring != null) choose(level, ring.origin(), level.getRandom());
            return;
        }
        BlockPos eye = data.eye;
        if (data.phase.equals(CHOSEN)) {
            boolean near = false;
            for (ServerPlayer player : level.players()) {
                double dx = player.getX() - eye.getX(), dz = player.getZ() - eye.getZ();
                near |= dx * dx + dz * dz < (double) APPROACH * APPROACH;
            }
            if (!near) return;
            data.force(level, true);
            data.phase = LOADING;
            data.setDirty();
        } else if (data.phase.equals(LOADING)) {
            if (!level.hasChunksAt(eye.getX() - REACH, eye.getZ() - REACH, eye.getX() + REACH, eye.getZ() + REACH)) return;
            data.build(level, Halcyon.groundAt(level, eye.getX(), eye.getZ()));
            data.force(level, false);
        } else if (!data.pedestal && data.door != null && level.isLoaded(data.door)) {
            MaelstromVault.addHeart(level, data.door);
            data.pedestal = true;
            data.setDirty();
            EternalBlade.LOGGER.info("Added the heart's pedestal to the Maelstrom's vault at {}", data.door.toShortString());
        }
    }

    /** Loads, or lets go of, the chunks the wreck covers. */
    private void force(ServerLevel level, boolean load) {
        if (eye == null) return;
        for (int x = (eye.getX() - REACH) >> 4; x <= (eye.getX() + REACH) >> 4; x++) {
            for (int z = (eye.getZ() - REACH) >> 4; z <= (eye.getZ() + REACH) >> 4; z++) level.setChunkForced(x, z, load);
        }
    }

    private void build(ServerLevel level, BlockPos center) {
        long start = System.nanoTime();
        MaelstromBuilder builder = new MaelstromBuilder(level, center, level.getRandom());
        door = null;
        Builds.run(level, "the Maelstrom", center, "/eternalblade maelstrom here builds it where you stand in Halcyon.", () -> door = builder.build());
        eye = builder.eye();
        phase = BUILT;
        pedestal = true;
        heartTaken = false;
        takers.clear();
        setDirty();
        EternalBlade.LOGGER.info("Built the Maelstrom at {}, its vault's door at {} ({} ms)", eye.toShortString(),
                door == null ? "nowhere" : door.toShortString(), (System.nanoTime() - start) / 1_000_000);
    }

    // --- Commands

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("maelstrom").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("map")
                                .executes(context -> map(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> map(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("here").executes(context -> here(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("storms").executes(context -> storms(context.getSource())))
                        .then(Commands.literal("heart")
                                .executes(context -> heart(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> heart(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("info").executes(context -> info(context.getSource())))));
    }

    /** Gives each player a map to the Maelstrom's eye, choosing it first if need be. */
    private static int map(Collection<ServerPlayer> players) {
        if (players.isEmpty()) return 0;
        MinecraftServer server = players.iterator().next().level().getServer();
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        WaygateRing ring = Waygates.halcyonGate(server);
        if (level == null || ring == null) return 0;
        choose(level, ring.origin(), level.getRandom());
        BlockPos eye = get(server).eye;
        if (eye == null) return 0;
        for (ServerPlayer player : players) {
            ItemStack map = DigSites.siteMap(level, eye, "item.eternalblade.maelstrom_map", "item.eternalblade.maelstrom_map.hint");
            if (!player.getInventory().add(map)) player.drop(map, false);
        }
        return players.size();
    }

    /** Gives each player a Heart of the Engine: for testing, or to replace one that's been lost. */
    private static int heart(Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            ItemStack heart = new ItemStack(ModItems.ENGINE_HEART.get());
            if (!player.getInventory().add(heart)) player.drop(heart, false);
        }
        return players.size();
    }

    /** Builds the Maelstrom where the player stands, in Halcyon, and moves its storms there: for testing. */
    private static int here(ServerPlayer player) {
        ServerLevel level = player.level();
        if (!Halcyon.is(level)) {
            player.sendSystemMessage(Component.literal("The Maelstrom can only be in Halcyon."));
            return 0;
        }
        Maelstrom data = get(level.getServer());
        if (data.phase.equals(LOADING)) data.force(level, false);
        data.eye = player.blockPosition();
        data.build(level, Halcyon.groundAt(level, player.getBlockX(), player.getBlockZ()));
        data.pinStorms(level, level.getRandom());
        player.sendSystemMessage(Component.literal("Built the Maelstrom at " + data.eye.toShortString()
                + (data.storms ? "; its storms are on their way (the old ones are still pinned: /storms list, /storms unpin)" : "")));
        return 1;
    }

    /** Sets the Maelstrom's storms going again over its eye: if they were cleared, say. */
    private static int storms(CommandSourceStack source) {
        Maelstrom data = get(source.getServer());
        ServerLevel level = source.getServer().getLevel(Halcyon.HALCYON);
        if (data.eye == null || level == null) {
            source.sendFailure(Component.literal("The Maelstrom hasn't been chosen yet"));
            return 0;
        }
        data.pinStorms(level, level.getRandom());
        source.sendSuccess(() -> Component.literal(data.storms ? "The Maelstrom's storms are on their way" : "The Storms mod isn't loaded"), true);
        return 1;
    }

    private static int info(CommandSourceStack source) {
        Maelstrom data = get(source.getServer());
        String where = data.eye == null ? "not chosen yet" : data.eye.toShortString() + " in Halcyon, " + data.phase
                + (data.door != null ? ", its vault's door at " + data.door.toShortString() : "") + (data.storms ? ", storms pinned" : "")
                + (data.pedestal ? "" : ", its vault's pedestal not added yet") + (data.heartTaken ? ", its heart taken" : "");
        source.sendSuccess(() -> Component.literal("The Maelstrom: " + where), false);
        return 1;
    }
}
