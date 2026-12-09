package dev.eternalblade.map;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.jspecify.annotations.Nullable;

/**
 * Vanilla's search for the structure an explorer map points to ({@code ChunkGenerator.findNearestMapStructure}), cut
 * into steps so it can run a few milliseconds per tick instead of all at once.
 *
 * <p>Vanilla checks rings of cells around the origin, one cell per {@code spacing} chunks of the structure's placement,
 * out to the map's search radius. Each check can generate chunks, or read them from disk, so a map for a rare
 * structure could stall the server for many seconds (When Dungeons Arise's maps search 50 cells of 50 chunks: 40,000
 * blocks). This keeps vanilla's order and results but bounds the reach: at least {@link #MIN_CHUNKS} chunks, so treasure
 * maps look twice as far as vanilla's, and at most {@link #MAX_CHUNKS}. It also skips cells whose biomes rule the
 * structure out before working out the terrain there, which made a desert temple map ten times quicker to chart.
 */
final class ChartSearch {
    static final int MIN_CHUNKS = 100;
    static final int MAX_CHUNKS = 500;
    /** Where in a chunk {@link #biomesIn} looks: its corners and middle. */
    private static final int[][] CHUNK_POINTS = {{0, 0}, {15, 0}, {0, 15}, {15, 15}, {8, 8}};

    private record Spread(RandomSpreadStructurePlacement placement, List<Holder<Structure>> structures, int lastRing) {}

    private final ServerLevel level;
    private final MapChart chart;
    private final StructureManager structureManager;
    private final BiomeSource biomeSource;
    private final Climate.Sampler sampler;
    private final List<Spread> spreads = new ArrayList<>();
    private final long seed;
    private final int originX;
    private final int originZ;
    private final int lastRing;
    private final int reachBlocks;

    private int ring;
    private int spreadIndex;
    private int cell;
    private boolean foundInRing;
    private boolean finished;
    private @Nullable BlockPos nearest;
    private double nearestDistance = Double.MAX_VALUE;
    private long spentNanos;
    private long longestNanos;
    private int steps;
    private int cellsChecked;
    private int chunkLoads;
    private long chunkNanos;
    private int biomeChecks;
    private long biomeNanos;

    ChartSearch(ServerLevel level, MapChart chart) {
        this.level = level;
        this.chart = chart;
        this.structureManager = level.structureManager();
        this.biomeSource = level.getChunkSource().getGenerator().getBiomeSource();
        this.sampler = level.getChunkSource().randomState().sampler();
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        this.seed = state.getLevelSeed();
        this.originX = SectionPos.blockToSectionCoord(chart.origin().getX());
        this.originZ = SectionPos.blockToSectionCoord(chart.origin().getZ());

        Optional<HolderSet.Named<Structure>> wanted = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(chart.destination());
        if (!level.getServer().getWorldGenSettings().options().generateStructures() || wanted.isEmpty()) {
            this.lastRing = -1;
            this.reachBlocks = 0;
            this.finished = true;
            return;
        }

        Map<StructurePlacement, List<Holder<Structure>>> byPlacement = new LinkedHashMap<>();
        for (Holder<Structure> structure : wanted.get()) {
            for (StructurePlacement placement : state.getPlacementsForStructure(structure)) {
                byPlacement.computeIfAbsent(placement, p -> new ArrayList<>()).add(structure);
            }
        }
        List<Holder<Structure>> others = new ArrayList<>();
        int last = -1;
        int reach = chart.searchRadius() * 16;
        for (Map.Entry<StructurePlacement, List<Holder<Structure>>> entry : byPlacement.entrySet()) {
            if (entry.getKey() instanceof RandomSpreadStructurePlacement spread) {
                int spacing = Math.max(1, spread.spacing());
                int rings = Math.min(Math.max(chart.searchRadius(), ceilDiv(MIN_CHUNKS, spacing)), ceilDiv(MAX_CHUNKS, spacing));
                spreads.add(new Spread(spread, entry.getValue(), rings));
                last = Math.max(last, rings);
                reach = Math.max(reach, rings * spacing * 16);
            } else {
                others.addAll(entry.getValue());
            }
        }
        this.lastRing = last;
        this.reachBlocks = reach;

        // Strongholds and other ring placements: vanilla works those out from fixed positions, so let it.
        if (!others.isEmpty()) {
            Pair<BlockPos, Holder<Structure>> found = level.getChunkSource().getGenerator()
                    .findNearestMapStructure(level, HolderSet.direct(others), chart.origin(), chart.searchRadius(), chart.skipKnown());
            if (found != null) consider(found.getFirst());
        }
        if (spreads.isEmpty()) finished = true;
    }

    MapChart chart() {
        return chart;
    }

    ServerLevel level() {
        return level;
    }

    /** What the map should point to, once {@link #step} has returned true; null if nothing was found. */
    @Nullable BlockPos result() {
        return nearest;
    }

    /** How far the search reaches, in blocks. */
    int reachBlocks() {
        return reachBlocks;
    }

    /** How far the search has got so far, in blocks. */
    int searchedBlocks() {
        int searched = 0;
        for (Spread spread : spreads) {
            searched = Math.max(searched, Math.min(ring, spread.lastRing()) * spread.placement().spacing() * 16);
        }
        return Math.min(searched, reachBlocks);
    }

    /** What the search cost, for the log: time, ticks, the longest tick, and where the time went. */
    String stats() {
        return String.format("%.1f s of searching over %d ticks, longest tick %d ms; %d cells to ring %d, %d biome checks taking %.2f s, %d chunk loads taking %.1f s",
                spentNanos / 1e9, steps, longestNanos / 1_000_000, cellsChecked, ring, biomeChecks, biomeNanos / 1e9, chunkLoads, chunkNanos / 1e9);
    }

    /** Searches until it finishes (returns true) or the clock passes {@code deadline} (returns false). */
    boolean step(long deadline) {
        long start = System.nanoTime();
        try {
            return search(deadline);
        } finally {
            long spent = System.nanoTime() - start;
            spentNanos += spent;
            longestNanos = Math.max(longestNanos, spent);
            steps++;
        }
    }

    private boolean search(long deadline) {
        while (!finished) {
            if (ring > lastRing) {
                finished = true;
                break;
            }
            if (spreadIndex >= spreads.size()) {
                // Like vanilla, stop at the first ring where any placement had one.
                if (foundInRing) {
                    finished = true;
                    break;
                }
                ring++;
                spreadIndex = 0;
                cell = 0;
                continue;
            }
            Spread spread = spreads.get(spreadIndex);
            int cells = ring == 0 ? 1 : 8 * ring;
            if (ring > spread.lastRing() || cell >= cells) {
                spreadIndex++;
                cell = 0;
                continue;
            }
            BlockPos found = check(spread, cell++);
            if (found != null) {
                consider(found);
                foundInRing = true;
                spreadIndex++;
                cell = 0;
            }
            if (System.nanoTime() - deadline > 0) return false;
        }
        return true;
    }

    private void consider(BlockPos pos) {
        double distance = chart.origin().distSqr(pos);
        if (distance < nearestDistance) {
            nearestDistance = distance;
            nearest = pos;
        }
    }

    /** One cell of the current ring: vanilla's {@code getNearestGeneratedStructure} and {@code getStructureGeneratingAt}. */
    private @Nullable BlockPos check(Spread spread, int index) {
        int x;
        int z;
        if (ring == 0) {
            x = 0;
            z = 0;
        } else {
            int side = index / (2 * ring);
            int offset = index % (2 * ring);
            switch (side) {
                case 0 -> { x = -ring + offset; z = -ring; }
                case 1 -> { x = ring; z = -ring + offset; }
                case 2 -> { x = ring - offset; z = ring; }
                default -> { x = -ring; z = ring - offset; }
            }
        }
        RandomSpreadStructurePlacement placement = spread.placement();
        int spacing = placement.spacing();
        ChunkPos target = placement.getPotentialStructureChunk(seed, originX + spacing * x, originZ + spacing * z);
        cellsChecked++;
        // Vanilla checks the placement's frequency, which is quick, and then where exactly the structure would start, which
        // means working out the terrain's height: tens of milliseconds in this pack's worlds. In between, this rules out
        // cells where none of the structure's biomes are anywhere near.
        if (!placement.applyAdditionalChunkRestrictions(target.x(), target.z(), seed)) return null;
        Set<Holder<Biome>> biomes = null;
        for (Holder<Structure> structure : spread.structures()) {
            if (biomes == null) biomes = biomesIn(target);
            if (!containsAny(structure.value().biomes(), biomes)) continue;
            StructureCheckResult presence = structureManager.checkStructurePresence(target, structure.value(), placement, chart.skipKnown());
            if (presence == StructureCheckResult.START_NOT_PRESENT) continue;
            if (!chart.skipKnown() && presence == StructureCheckResult.START_PRESENT) {
                return placement.getLocatePos(target);
            }
            long loadStart = System.nanoTime();
            ChunkAccess chunk = level.getChunk(target.x(), target.z(), ChunkStatus.STRUCTURE_STARTS);
            chunkNanos += System.nanoTime() - loadStart;
            chunkLoads++;
            StructureStart start = structureManager.getStartForStructure(SectionPos.bottomOf(chunk), structure.value(), chunk);
            if (start != null && start.isValid() && (!chart.skipKnown() || addReference(start))) {
                return placement.getLocatePos(start.getChunkPos());
            }
        }
        return null;
    }

    /**
     * The biomes at the corners and middle of a chunk, at heights from the bottom of the world to the top. A structure
     * checks its biome at one place, its start, which is in or by the chunk at a height only the terrain can tell, so
     * this looks everywhere it could be.
     */
    private Set<Holder<Biome>> biomesIn(ChunkPos chunk) {
        long start = System.nanoTime();
        Set<Holder<Biome>> found = new HashSet<>();
        int bottom = level.getMinY();
        int top = bottom + level.getHeight();
        int sea = level.getSeaLevel();
        // Above the ground every height gives the surface's biome, so the top of the world stands for all of those; the
        // rest are for the cave biomes below.
        int[] heights = {top - 8, sea + 64, sea, (bottom + sea) / 2, bottom + 8};
        for (int[] offset : CHUNK_POINTS) {
            int quartX = QuartPos.fromBlock(chunk.getMinBlockX() + offset[0]);
            int quartZ = QuartPos.fromBlock(chunk.getMinBlockZ() + offset[1]);
            for (int y : heights) found.add(biomeSource.getNoiseBiome(quartX, QuartPos.fromBlock(y), quartZ, sampler));
        }
        biomeNanos += System.nanoTime() - start;
        biomeChecks++;
        return found;
    }

    private static boolean containsAny(HolderSet<Biome> allowed, Set<Holder<Biome>> biomes) {
        for (Holder<Biome> biome : biomes) {
            if (allowed.contains(biome)) return true;
        }
        return false;
    }

    private boolean addReference(StructureStart start) {
        if (!start.canBeReferenced()) return false;
        structureManager.addReference(start);
        return true;
    }

    private static int ceilDiv(int a, int b) {
        return (a + b - 1) / b;
    }
}
