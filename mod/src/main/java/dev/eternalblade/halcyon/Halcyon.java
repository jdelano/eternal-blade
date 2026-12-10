package dev.eternalblade.halcyon;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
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
