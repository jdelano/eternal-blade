package dev.eternalblade.halcyon;

import dev.eternalblade.EternalBlade;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/**
 * Halcyon, the Meridian's own world (chapter 7). The world itself is data, written by tools/gen/halcyon.py: vanilla's
 * overworld ground under a scattering of floating islands, held at dusk for good. This class holds its keys and keeps
 * other structures out of it.
 */
public final class Halcyon {
    public static final ResourceKey<Level> HALCYON = ResourceKey.create(Registries.DIMENSION, EternalBlade.id("halcyon"));
    public static final ResourceKey<NoiseGeneratorSettings> SETTINGS = ResourceKey.create(Registries.NOISE_SETTINGS, EternalBlade.id("halcyon"));
    /** The only structures Halcyon has besides the Meridian's own: mines, wrecks and ruins. */
    public static final TagKey<Structure> STRUCTURES = TagKey.create(Registries.STRUCTURE, EternalBlade.id("in_halcyon"));
    /** The floating islands' tops are between about 168 and 224; nothing below this is an island. */
    public static final int ISLANDS_BELOW = 140;

    private Halcyon() {}

    public static boolean is(Level level) {
        return level.dimension() == HALCYON;
    }

    /**
     * The top of the ground in a column of blocks, from top down to bottom: the first block that isn't open, or bottom
     * - 1 if there's none. With skipIslands, a floating island over the ground is passed over: anything above
     * {@link #ISLANDS_BELOW} with a gap of open blocks under it, its underside high enough to be an island's.
     */
    public static int ground(IntFunction<BlockState> column, int top, int bottom, Predicate<BlockState> open, boolean skipIslands) {
        int y = top;
        while (true) {
            while (y >= bottom && open.test(column.apply(y))) y--;
            int surface = y;
            if (!skipIslands || surface <= ISLANDS_BELOW) return surface;
            while (y >= bottom && !open.test(column.apply(y))) y--;
            int underside = y + 1, gap = 0;
            while (y >= bottom && open.test(column.apply(y))) {
                y--;
                gap++;
            }
            if (gap < 6 || underside <= ISLANDS_BELOW - 30 || y < bottom) return surface;
        }
    }

    /** The top block of the ground at x, z, as built: below plants, trees and (in Halcyon) floating islands. */
    public static BlockPos groundAt(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, 0, z);
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int y = ground(h -> level.getBlockState(cursor.setY(h)), top, level.getMinY(), Halcyon::open, is(level));
        return new BlockPos(x, Math.max(y, level.getMinY()), z);
    }

    /** Whether a block is no part of the ground: air, a plant, a tree. */
    public static boolean open(BlockState state) {
        return state.isAir() || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    /**
     * The structure sets Halcyon's generator may place: those with a structure in {@link #STRUCTURES}. Other
     * generators get every set, as usual. Called as each dimension's generator is set up.
     */
    public static HolderLookup<StructureSet> structureSets(ChunkGenerator generator, HolderLookup<StructureSet> sets) {
        if (generator instanceof NoiseBasedChunkGenerator noise && noise.generatorSettings().is(SETTINGS)
                && sets instanceof HolderLookup.RegistryLookup<StructureSet> lookup) {
            return lookup.filterElements(set -> set.structures().stream().anyMatch(entry -> entry.structure().is(STRUCTURES)));
        }
        return sets;
    }
}
