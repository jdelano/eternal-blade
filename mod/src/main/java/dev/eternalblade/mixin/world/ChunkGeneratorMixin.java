package dev.eternalblade.mixin.world;

import dev.eternalblade.halcyon.Halcyon;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Halcyon uses the overworld's biomes, so every overworld structure would turn up there too: villages, temples, the
 * other mods' dungeons. This hands Halcyon's generator only the structure sets it keeps (see {@link Halcyon}), which
 * stops them both generating and being found by /locate and maps.
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @ModifyVariable(method = "createState", at = @At("HEAD"), argsOnly = true)
    private HolderLookup<StructureSet> eternalblade$halcyonStructures(HolderLookup<StructureSet> sets) {
        return Halcyon.structureSets((ChunkGenerator) (Object) this, sets);
    }
}
