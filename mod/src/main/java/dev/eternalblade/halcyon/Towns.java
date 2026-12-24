package dev.eternalblade.halcyon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.site.DigSites;
import dev.eternalblade.world.Builds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Where Halcyon's ruined towns are, and building them (see {@link TownBuilder}).
 *
 * <p>Halcyon is cut into regions {@link #REGION} blocks across, and three regions in four have a town, on dry, fairly
 * level ground in land nobody has seen yet. A region's town is chosen when a player first comes into a region next
 * to it, and built a moment after its land is generated, like the vaults. The capital is the exception: it's built
 * round Halcyon's Waygate as the gate is made, together with the choice of the towns round it, so its signposts can
 * point the way to them.
 */
public final class Towns extends SavedData {
    static final int REGION = 512;
    /** How far inside its region a town's middle is. */
    private static final int MARGIN = 96;
    /** How far a town reaches from its middle: all of it has to be loaded before it's built. */
    private static final int REACH = 40;
    private static final int CAPITAL_REACH = 56;
    /** How near the capital another town may be. */
    private static final int CAPITAL_ROOM = 320;
    /** How near the Maelstrom's eye a town may be: none stands in its eyewall. */
    private static final int MAELSTROM_ROOM = 450;
    private static final int INTERVAL = 20;

    private static final String[] FIRST = {"Ash", "Bright", "Calder", "Dun", "Ever", "Fair", "Gale", "Hollow", "Kest", "Lark",
            "Mere", "North", "Pell", "Rook", "Salt", "Thorn", "Vale", "Wren", "Storm", "Grey", "Brack", "Corr", "Elder", "Lynd",
            "Marsh", "Oster", "Raven", "Sedge", "Tarn", "Wick"};
    private static final String[] LAST = {"ford", "haven", "stead", "wick", "moor", "holt", "fell", "reach", "mouth", "bury",
            "combe", "ley", "by", "gate", "well", "crest", "ton", "hythe", "mere", "dale"};

    /** A town: where its middle is, its name, and whether it's the capital and whether it's been built yet. */
    record Town(String name, BlockPos center, boolean capital, boolean built) {
        static final Codec<Town> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("name").forGetter(Town::name),
                BlockPos.CODEC.fieldOf("center").forGetter(Town::center),
                Codec.BOOL.fieldOf("capital").forGetter(Town::capital),
                Codec.BOOL.fieldOf("built").forGetter(Town::built)
        ).apply(instance, Town::new));

        double distanceSqr(BlockPos pos) {
            double dx = center.getX() - pos.getX(), dz = center.getZ() - pos.getZ();
            return dx * dx + dz * dz;
        }
    }

    private static final Codec<Towns> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Town.CODEC.listOf().fieldOf("towns").forGetter(data -> data.towns),
            Codec.LONG.listOf().fieldOf("regions").forGetter(data -> List.copyOf(data.regions))
    ).apply(instance, Towns::new));
    private static final SavedDataType<Towns> TYPE = new SavedDataType<>(EternalBlade.id("halcyon_towns"), Towns::new, CODEC);

    private final List<Town> towns;
    /** The regions whose town (or lack of one) has been chosen. */
    private final Set<Long> regions;

    private Towns() {
        this(List.of(), List.of());
    }

    private Towns(List<Town> towns, List<Long> regions) {
        this.towns = new ArrayList<>(towns);
        this.regions = new HashSet<>(regions);
    }

    private static Towns get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Towns::onServerTick);
        bus.addListener(Towns::onRegisterCommands);
    }

    private @Nullable Town capital() {
        for (Town town : towns) {
            if (town.capital()) return town;
        }
        return null;
    }

    /**
     * Builds the capital round Halcyon's newly made Waygate, generating the land round it first, and chooses the towns
     * in the regions round it so its signposts can point to the nearest.
     */
    static void foundCapital(ServerLevel level, WaygateRing ring, RandomSource random) {
        Towns data = get(level.getServer());
        if (data.capital() != null) return;
        long start = System.nanoTime();
        BlockPos center = ring.origin();
        for (int x = center.getX() - CAPITAL_REACH; x <= center.getX() + CAPITAL_REACH + 15; x += 16) {
            for (int z = center.getZ() - CAPITAL_REACH; z <= center.getZ() + CAPITAL_REACH + 15; z += 16) level.getChunk(x >> 4, z >> 4);
        }
        Town capital = new Town(data.name(random), center, true, true);
        data.towns.add(capital);
        Maelstrom.choose(level, center, random);
        int regionX = Math.floorDiv(center.getX(), REGION), regionZ = Math.floorDiv(center.getZ(), REGION);
        data.regions.add(ChunkPos.pack(regionX, regionZ));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) data.examine(level, regionX + dx, regionZ + dz);
        }
        data.setDirty();
        if (Builds.run(level, "Halcyon's capital", center, "The rest of Halcyon doesn't need it.",
                () -> new TownBuilder(level, center, random).buildCapital(capital.name(), ring, data.signposted(center)))) {
            EternalBlade.LOGGER.info("Built Halcyon's capital, {}, round the Waygate ({} ms)", capital.name(), (System.nanoTime() - start) / 1_000_000);
        }
    }

    /**
     * The towns the capital's signposts point to: the nearest four in the regions round it, which are the ones chosen
     * as it was founded.
     */
    private List<Town> signposted(BlockPos center) {
        int regionX = Math.floorDiv(center.getX(), REGION), regionZ = Math.floorDiv(center.getZ(), REGION);
        return towns.stream().filter(town -> !town.capital())
                .filter(town -> Math.abs(Math.floorDiv(town.center().getX(), REGION) - regionX) <= 1
                        && Math.abs(Math.floorDiv(town.center().getZ(), REGION) - regionZ) <= 1)
                .sorted(Comparator.comparingDouble(town -> town.distanceSqr(center))).limit(4).toList();
    }

    // --- Choosing and building

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % INTERVAL != 0) return;
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        if (level == null || level.players().isEmpty()) return;
        Towns data = get(server);
        // Someone came by another way before the Waygate was ever used: make the gate, and the capital round it.
        if (data.capital() == null) {
            WaygateRing ring = Waygates.halcyonGate(server);
            if (ring != null) foundCapital(level, ring, level.getRandom());
        }
        // A couple of regions at a time: each takes a few columns of terrain to judge.
        int examined = 0;
        for (ServerPlayer player : level.players()) {
            int regionX = Math.floorDiv(player.getBlockX(), REGION), regionZ = Math.floorDiv(player.getBlockZ(), REGION);
            for (int dx = -1; dx <= 1 && examined < 2; dx++) {
                for (int dz = -1; dz <= 1 && examined < 2; dz++) {
                    if (data.examine(level, regionX + dx, regionZ + dz)) examined++;
                }
            }
        }
        data.buildOne(level);
    }

    /**
     * Chooses a region's town, once: the first of a few spots in it that's dry, level enough and unexplored. Returns
     * whether the region was new.
     */
    private boolean examine(ServerLevel level, int regionX, int regionZ) {
        if (!regions.add(ChunkPos.pack(regionX, regionZ))) return false;
        setDirty();
        RandomSource random = RandomSource.create(level.getSeed() ^ (regionX * 341873128712L + regionZ * 132897987541L));
        if (random.nextInt(4) == 0) return true;
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        Town capital = capital();
        BlockPos eye = Maelstrom.eye(level.getServer());
        Map<Long, Boolean> explored = new HashMap<>();
        for (int attempt = 0; attempt < 6; attempt++) {
            int x = regionX * REGION + MARGIN + random.nextInt(REGION - 2 * MARGIN);
            int z = regionZ * REGION + MARGIN + random.nextInt(REGION - 2 * MARGIN);
            BlockPos pos = new BlockPos(x, 0, z);
            if (capital != null && capital.distanceSqr(pos) < (double) CAPITAL_ROOM * CAPITAL_ROOM) continue;
            if (eye != null && eye.distSqr(pos.atY(eye.getY())) < (double) MAELSTROM_ROOM * MAELSTROM_ROOM) continue;
            if (DigSites.explored(level, x, z, REACH, explored)) continue;
            Integer y = DigSites.dryGround(level, generator, randomState, x, z);
            if (y == null || y <= level.getSeaLevel()) continue;
            boolean level0 = true;
            for (int i = 0; i < 4 && level0; i++) {
                int ox = (i & 1) == 0 ? 14 : -14, oz = (i & 2) == 0 ? 14 : -14;
                Integer h = DigSites.dryGround(level, generator, randomState, x + ox, z + oz);
                level0 = h != null && Math.abs(h - y) <= 6;
            }
            if (!level0) continue;
            towns.add(new Town(name(random), pos.atY(y), false, false));
            return true;
        }
        return true;
    }

    /** Builds the first town whose land is loaded, if any. */
    private void buildOne(ServerLevel level) {
        for (int i = 0; i < towns.size(); i++) {
            Town town = towns.get(i);
            if (town.built()) continue;
            BlockPos pos = town.center();
            if (!level.hasChunksAt(pos.getX() - REACH, pos.getZ() - REACH, pos.getX() + REACH, pos.getZ() + REACH)) continue;
            BlockPos center = build(level, town);
            towns.set(i, new Town(town.name(), center, false, true));
            setDirty();
            return;
        }
    }

    private static BlockPos build(ServerLevel level, Town town) {
        long start = System.nanoTime();
        BlockPos center = Halcyon.groundAt(level, town.center().getX(), town.center().getZ());
        if (Builds.run(level, "the town of " + town.name(), center, "/eternalblade town here builds one where you stand.",
                () -> new TownBuilder(level, center, level.getRandom()).buildTown(town.name()))) {
            EternalBlade.LOGGER.info("Built the ruined town of {} at {} ({} ms)", town.name(), center.toShortString(),
                    (System.nanoTime() - start) / 1_000_000);
        }
        return center;
    }

    private String name(RandomSource random) {
        Set<String> used = new HashSet<>();
        for (Town town : towns) used.add(town.name());
        String name = "";
        for (int i = 0; i < 20; i++) {
            name = FIRST[random.nextInt(FIRST.length)] + LAST[random.nextInt(LAST.length)];
            if (!used.contains(name)) break;
        }
        return name;
    }

    // --- Commands

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("town").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("map")
                                .executes(context -> map(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> map(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("here").executes(context -> here(context.getSource().getPlayerOrException())))
                        .then(Commands.literal("list").executes(context -> list(context.getSource())))
                        .then(Commands.literal("signs").executes(context -> signs(context.getSource())))));
    }

    /** Turns and rewrites the capital's signposts so their arrows point the way: for capitals built before they did. */
    private static int signs(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        Towns data = get(server);
        Town capital = data.capital();
        if (level == null || capital == null) {
            source.sendFailure(Component.literal("Halcyon's capital hasn't been built yet"));
            return 0;
        }
        WaygateRing ring = Waygates.halcyonGate(server);
        if (ring == null) return 0;
        List<Town> towns = data.signposted(capital.center());
        new TownBuilder(level, capital.center(), level.getRandom()).pointTo(ring, towns);
        source.sendSuccess(() -> Component.literal("Pointed " + capital.name() + "'s signposts at " + towns.size() + " towns"), false);
        return towns.size();
    }

    /**
     * Gives each player a map to the nearest town other than the capital: nearest them if they're in Halcyon,
     * otherwise nearest the capital.
     */
    private static int map(Collection<ServerPlayer> players) {
        if (players.isEmpty()) return 0;
        MinecraftServer server = players.iterator().next().level().getServer();
        ServerLevel level = server.getLevel(Halcyon.HALCYON);
        if (level == null) return 0;
        WaygateRing ring = Waygates.halcyonGate(server);
        Towns data = get(server);
        if (ring != null) foundCapital(level, ring, level.getRandom());
        for (ServerPlayer player : players) {
            BlockPos from = player.level() == level ? player.blockPosition() : data.capital() != null ? data.capital().center() : BlockPos.ZERO;
            int regionX = Math.floorDiv(from.getX(), REGION), regionZ = Math.floorDiv(from.getZ(), REGION);
            Town nearest = null;
            for (int reach = 1; reach <= 3 && nearest == null; reach++) {
                for (int dx = -reach; dx <= reach; dx++) {
                    for (int dz = -reach; dz <= reach; dz++) data.examine(level, regionX + dx, regionZ + dz);
                }
                nearest = data.towns.stream().filter(town -> !town.capital())
                        .min(Comparator.comparingDouble(town -> town.distanceSqr(from))).orElse(null);
            }
            if (nearest == null) continue;
            ItemStack map = DigSites.siteMap(level, nearest.center(), Component.translatable("item.eternalblade.town_map", nearest.name()),
                    Component.translatable("item.eternalblade.town_map.hint"));
            if (!player.getInventory().add(map)) player.drop(map, false);
        }
        return players.size();
    }

    /** Builds a town where the player stands: for testing. */
    private static int here(ServerPlayer player) {
        ServerLevel level = player.level();
        Towns data = get(level.getServer());
        String name = data.name(level.getRandom());
        BlockPos center = Halcyon.groundAt(level, player.getBlockX(), player.getBlockZ());
        new TownBuilder(level, center, level.getRandom()).buildTown(name);
        if (Halcyon.is(level)) {
            data.towns.add(new Town(name, center, false, true));
            data.setDirty();
        }
        player.sendSystemMessage(Component.literal("Built the town of " + name + " at " + center.toShortString()));
        return 1;
    }

    private static int list(CommandSourceStack source) {
        Towns data = get(source.getServer());
        BlockPos from = BlockPos.containing(source.getPosition());
        List<Town> sorted = new ArrayList<>(data.towns);
        sorted.sort(Comparator.comparingDouble(town -> town.distanceSqr(from)));
        source.sendSuccess(() -> Component.literal(sorted.size() + " towns in Halcyon, from " + data.regions.size() + " regions looked at"), false);
        for (Town town : sorted) {
            source.sendSuccess(() -> Component.literal(town.name() + (town.capital() ? " (the capital)" : "") + " at "
                    + town.center().toShortString() + (town.built() ? "" : ", waiting for its land")).withStyle(ChatFormatting.GRAY), false);
        }
        return sorted.size();
    }
}
