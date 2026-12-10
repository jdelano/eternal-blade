package dev.eternalblade.mixin.world;

import dev.eternalblade.world.MiningDimension;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No weather in the mining dimension. Every dimension with a sky shares the overworld's rain, which would darken the
 * mining dimension's sky and slow solar panels there; the dimension is meant to be at noon, in sunshine, for good.
 */
@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public abstract ResourceKey<Level> dimension();

    @Inject(method = "canHaveWeather", at = @At("HEAD"), cancellable = true)
    private void eternalblade$noWeatherInMining(CallbackInfoReturnable<Boolean> cir) {
        if (dimension() == MiningDimension.MINING) cir.setReturnValue(false);
    }
}
