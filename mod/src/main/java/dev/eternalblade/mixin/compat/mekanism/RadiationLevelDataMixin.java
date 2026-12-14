package dev.eternalblade.mixin.compat.mekanism;

import dev.eternalblade.compat.mekanism.ReactorCores;
import mekanism.common.lib.collection.IndexedCuboidMap;
import mekanism.common.lib.radiation.RadiationLevelData;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mekanism 10.8.3 tracks each radiation source with a box around it as wide as its check radius, and only places in
 * the box feel the source. A reactor core's source gets a box that fits its bunker instead, so its radiation never
 * leaves it: see {@link ReactorCores}.
 */
@Mixin(RadiationLevelData.class)
public abstract class RadiationLevelDataMixin {
    @Redirect(method = "addNew",
            at = @At(value = "INVOKE",
                    target = "Lmekanism/common/lib/collection/IndexedCuboidMap;track(Ljava/lang/Object;Lnet/minecraft/core/BlockPos;I)V"))
    private <V> void eternalblade$bunkerBox(IndexedCuboidMap<V> map, V source, BlockPos pos, int range) {
        if (ReactorCores.isCore(pos)) {
            int[] box = ReactorCores.reach(pos);
            map.track(source, pos, box[0], box[1], box[2], box[3], box[4], box[5]);
        } else {
            map.track(source, pos, range);
        }
    }
}
