package dev.eternalblade.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.map.MapPreviews;
import dev.eternalblade.world.Builds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Meridian dig sites, where the first journal is buried.
 *
 * <p>Claiming the prologue's brush quest runs {@code /eternalblade dig_site}, which picks a spot of dry, fairly level
 * ground in the nearest land nobody has explored, at least 150 blocks from the player, gives them a map to it, and
 * remembers it. The site (a shallow pit of
 * suspicious gravel among broken stone pillars, with a signal fire whose smoke shows the way) is built once its chunks
 * are loaded, so nothing has to be generated early. The block in the middle of the pit always holds the journal; the
 * others hold small finds.
 */
public final class DigSites extends SavedData {
    private static final int MIN_DISTANCE = 150;
    private static final int MAX_DISTANCE = 2000;
    private static final int STEP = 50;
    /** How many spots' ground to judge at most: each takes a few columns of terrain to work out. */
    private static final int MAX_JUDGED = 24;
    /** How far the site reaches from its middle, in blocks. */
    private static final int RADIUS = 5;
    private static final ResourceKey<LootTable> JOURNAL_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, EternalBlade.id("archaeology/dig_site_journal"));
    private static final ResourceKey<LootTable> FINDS_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, EternalBlade.id("archaeology/dig_site"));

    private record Site(ResourceKey<Level> dimension, BlockPos pos, boolean built) {
        static final Codec<Site> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Site::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Site::pos),
                Codec.BOOL.fieldOf("built").forGetter(Site::built)
        ).apply(instance, Site::new));
    }

    private static final Codec<DigSites> CODEC = Site.CODEC.listOf().fieldOf("sites").codec()
            .xmap(DigSites::new, sites -> sites.sites);
    private static final SavedDataType<DigSites> TYPE = new SavedDataType<>(EternalBlade.id("dig_sites"), DigSites::new, CODEC);

    private final List<Site> sites;

    private DigSites() {
        this(List.of());
    }

    private DigSites(List<Site> sites) {
        this.sites = new ArrayList<>(sites);
    }

    private static DigSites get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(DigSites::onRegisterCommands);
        bus.addListener(DigSites::onServerTick);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("dig_site").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> give(List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> give(EntityArgument.getPlayers(context, "targets"))))));
    }

    /** Picks a site near each player (in the Overworld: near world spawn if they're elsewhere) and gives them a map to it. */
    private static int give(Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            MinecraftServer server = player.level().getServer();
            ServerLevel level = server.overworld();
            BlockPos center = player.level() == level ? player.blockPosition() : level.getRespawnData().pos();
            long start = System.nanoTime();
            BlockPos pos = choose(level, center, player.getRandom(), MIN_DISTANCE, MAX_DISTANCE, RADIUS);
            DigSites sites = get(server);
            sites.sites.add(new Site(level.dimension(), pos, false));
            sites.setDirty();

            ItemStack map = siteMap(level, pos, "item.eternalblade.dig_site_map", "item.eternalblade.dig_site_map.hint");
            if (!player.getInventory().add(map)) player.drop(map, false);
            EternalBlade.LOGGER.info("Dig site for {} at {}, {} blocks away ({} ms)", player.getName().getString(), pos.toShortString(),
                    (int) Math.sqrt(center.distSqr(pos)), (System.nanoTime() - start) / 1_000_000);
        }
        return players.size();
    }

    /** A map centred on pos with a red X on it, named and captioned by the given translation keys. */
    public static ItemStack siteMap(ServerLevel level, BlockPos pos, String nameKey, String hintKey) {
        return siteMap(level, pos, Component.translatable(nameKey), Component.translatable(hintKey));
    }

    /** A map centred on pos with a red X on it, with the given name and caption. */
    public static ItemStack siteMap(ServerLevel level, BlockPos pos, Component name, Component hint) {
        ItemStack map = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
        MapPreviews.render(level, map);
        MapItemSavedData.addTargetDecoration(map, pos, "+", MapDecorationTypes.RED_X);
        map.set(DataComponents.ITEM_NAME, name);
        map.set(DataComponents.LORE, new ItemLore(List.of(hint.copy()
                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))));
        return map;
    }

    /**
     * The nearest good spot at least minDistance blocks from the center, searching rings outward to maxDistance. Good
     * means in land nobody has explored yet, so the site is built as that land is generated and nobody sees it appear;
     * on dry ground above sea level; level enough; and not high up a mountain. The ground is judged from the terrain's
     * shape, which takes a while to work out, so only so many spots are judged: past that, the best one found will do.
     */
    public static BlockPos choose(ServerLevel level, BlockPos center, RandomSource random, int minDistance, int maxDistance, int radius) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState randomState = level.getChunkSource().randomState();
        int sea = level.getSeaLevel();
        Map<Long, Boolean> explored = new HashMap<>();
        BlockPos unexploredHigh = null;
        BlockPos exploredGood = null;
        BlockPos anyDry = null;
        int judged = 0;
        double turn = random.nextDouble() * Math.PI * 2;
        for (int distance = minDistance; distance <= maxDistance && judged < MAX_JUDGED; distance += STEP) {
            int points = 8 + distance / 50;
            for (int point = 0; point < points && judged < MAX_JUDGED; point++) {
                double angle = turn + point * 2 * Math.PI / points;
                int x = center.getX() + (int) Math.round(Math.cos(angle) * distance);
                int z = center.getZ() + (int) Math.round(Math.sin(angle) * distance);
                boolean fresh = !explored(level, x, z, radius, explored);
                if (!fresh && exploredGood != null) continue;
                judged++;
                Integer y = dryGround(level, generator, randomState, x, z);
                if (y == null || y <= sea) continue;
                BlockPos pos = new BlockPos(x, y, z);
                if (anyDry == null) anyDry = pos;
                Integer a = dryGround(level, generator, randomState, x + 5, z + 5);
                Integer b = dryGround(level, generator, randomState, x - 5, z - 5);
                if (a == null || b == null || Math.abs(a - y) > 3 || Math.abs(b - y) > 3) continue;
                if (!fresh) exploredGood = pos;
                else if (y <= sea + 40) return pos;
                else if (unexploredHigh == null) unexploredHigh = pos;
            }
        }
        if (unexploredHigh != null) return unexploredHigh;
        if (exploredGood != null) return exploredGood;
        if (anyDry != null) return anyDry;
        double angle = random.nextDouble() * Math.PI * 2;
        return BlockPos.containing(center.getX() + Math.cos(angle) * minDistance, sea, center.getZ() + Math.sin(angle) * minDistance);
    }

    /** Whether any chunk the site at x, z would cover has been generated (fully: not just looked at by a map's search). */
    public static boolean explored(ServerLevel level, int x, int z, int radius, Map<Long, Boolean> cache) {
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                ChunkPos chunk = ChunkPos.containing(new BlockPos(x + dx * radius, 0, z + dz * radius));
                if (cache.computeIfAbsent(chunk.pack(), key -> generated(level, chunk))) return true;
            }
        }
        return false;
    }

    private static boolean generated(ServerLevel level, ChunkPos chunk) {
        if (level.getChunkSource().hasChunk(chunk.x(), chunk.z())) return true;
        try {
            return level.getChunkSource().chunkMap.read(chunk).join()
                    .map(tag -> SerializableChunkData.getChunkStatusFromTag(tag) == ChunkStatus.FULL).orElse(false);
        } catch (RuntimeException e) {
            return true;
        }
    }

    /** The top of the terrain's base shape at x, z (in Halcyon, under any floating island), or null if water or lava covers it. */
    public static @Nullable Integer dryGround(ServerLevel level, ChunkGenerator generator, RandomState randomState, int x, int z) {
        NoiseColumn column = generator.getBaseColumn(x, z, level, randomState);
        int y = Halcyon.ground(column::getBlock, level.getMaxY(), level.getMinY(), BlockState::isAir, Halcyon.is(level));
        if (y < level.getMinY()) return null;
        return column.getBlock(y).getFluidState().isEmpty() ? y : null;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 10 != 0) return;
        DigSites data = get(server);
        for (int i = 0; i < data.sites.size(); i++) {
            Site site = data.sites.get(i);
            if (site.built()) continue;
            ServerLevel level = server.getLevel(site.dimension());
            BlockPos pos = site.pos();
            int reach = RADIUS + 24; // the site may move up to 24 blocks, off water or out of a structure
            if (level == null || !level.hasChunksAt(pos.getX() - reach, pos.getZ() - reach, pos.getX() + reach, pos.getZ() + reach)) continue;
            BlockPos center = spot(level, pos);
            boolean built = Builds.run(level, "the dig site", center, "/eternalblade dig_site gives you a map to another.", () -> build(level, center));
            data.sites.set(i, new Site(site.dimension(), center, true));
            data.setDirty();
            if (built) EternalBlade.LOGGER.info("Built the dig site at {}", center.toShortString());
        }
    }

    /** Builds the site, its middle at center (the ground there: see {@link #spot}). */
    private static void build(ServerLevel level, BlockPos center) {
        RandomSource random = level.getRandom();
        int floor = center.getY();
        boolean sandy = level.getBlockState(center).is(BlockTags.SAND);
        BlockState loose = (sandy ? Blocks.SAND : Blocks.GRAVEL).defaultBlockState();
        Block suspicious = sandy ? Blocks.SUSPICIOUS_SAND : Blocks.SUSPICIOUS_GRAVEL;
        BlockState rim = (sandy ? Blocks.SANDSTONE : Blocks.COARSE_DIRT).defaultBlockState();
        BlockState fill = Blocks.STONE.defaultBlockState();

        // Clear plants and snow over the whole site, then dig the pit: 5 by 5 and two deep, inside a rim of firm ground.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int y = floor + 1; y <= floor + 4; y++) {
                    BlockPos pos = center.offset(dx, y - floor, dz);
                    if (level.getBlockState(pos).canBeReplaced() && level.getFluidState(pos).isEmpty()) set(level, pos, Blocks.AIR.defaultBlockState());
                }
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                if (ring <= 2) {
                    set(level, center.offset(dx, 0, dz), Blocks.AIR.defaultBlockState());
                    set(level, center.offset(dx, -1, dz), Blocks.AIR.defaultBlockState());
                    set(level, center.offset(dx, -2, dz), loose);
                    supportBelow(level, center.offset(dx, -2, dz), fill);
                } else if (ring == 3) {
                    for (int y = -2; y <= 0; y++) {
                        BlockPos pos = center.offset(dx, y, dz);
                        if (level.getBlockState(pos).canBeReplaced()) set(level, pos, y == 0 ? rim : fill);
                    }
                }
            }
        }

        // The finds: the journal in the middle, small things around it.
        bury(level, center.offset(0, -2, 0), suspicious, JOURNAL_LOOT, random);
        int[][] finds = {{-2, -1}, {1, -2}, {2, 1}, {-1, 2}};
        for (int[] find : finds) bury(level, center.offset(find[0], -2, find[1]), suspicious, FINDS_LOOT, random);

        // Broken pillars at the corners, standing on firm ground.
        BlockState[] stones = {Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState()};
        int[][] corners = {{-4, -4}, {4, -4}, {4, 4}, {-4, 4}};
        for (int[] corner : corners) {
            BlockPos base = groundAt(level, center.offset(corner[0], 0, corner[1]));
            supportBelow(level, base.above(), fill);
            int height = 1 + random.nextInt(3);
            for (int h = 1; h <= height; h++) set(level, base.above(h), stones[random.nextInt(stones.length)]);
        }

        // A signal fire beside the pit: its smoke rises high enough to find the place by.
        BlockPos hay = groundAt(level, center.offset(0, 0, -4)).above();
        supportBelow(level, hay, fill);
        set(level, hay, Blocks.HAY_BLOCK.defaultBlockState());
        set(level, hay.above(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
    }

    /** Where to build: the ground at pos, or the first nearby spot that's dry and outside any structure. */
    private static BlockPos spot(ServerLevel level, BlockPos pos) {
        BlockPos first = groundAt(level, pos);
        for (int distance = 0; distance <= 24; distance += 12) {
            for (int step = 0; step < (distance == 0 ? 1 : 8); step++) {
                double angle = step * Math.PI / 4;
                BlockPos ground = groundAt(level, pos.offset((int) Math.round(Math.cos(angle) * distance), 0,
                        (int) Math.round(Math.sin(angle) * distance)));
                if (level.getFluidState(ground).isEmpty() && level.getFluidState(ground.above()).isEmpty()
                        && !level.structureManager().getStructureWithPieceAt(ground, structure -> true).isValid()) {
                    return ground;
                }
            }
        }
        return first;
    }

    /** The top block of the ground at x, z: below any plants, leaves and tree trunks. */
    private static BlockPos groundAt(ServerLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(pos.getX(),
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) - 1, pos.getZ());
        while (cursor.getY() > level.getMinY()) {
            BlockState state = level.getBlockState(cursor);
            if (!state.is(BlockTags.LOGS) && !state.is(BlockTags.LEAVES) && !state.canBeReplaced()) break;
            if (!state.getFluidState().isEmpty()) break;
            cursor.move(0, -1, 0);
        }
        return cursor.immutable();
    }

    /** Fills air (a cave, say) under pos, so sand, gravel and pillars stay put. */
    private static void supportBelow(ServerLevel level, BlockPos pos, BlockState fill) {
        for (BlockPos below = pos.below(); below.getY() > level.getMinY() && level.getBlockState(below).canBeReplaced(); below = below.below()) {
            set(level, below, fill);
        }
    }

    private static void bury(ServerLevel level, BlockPos pos, Block block, ResourceKey<LootTable> loot, RandomSource random) {
        set(level, pos, block.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof BrushableBlockEntity brushable) brushable.setLootTable(loot, random.nextLong());
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
