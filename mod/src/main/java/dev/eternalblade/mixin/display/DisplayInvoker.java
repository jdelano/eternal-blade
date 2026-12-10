package dev.eternalblade.mixin.display;

import com.mojang.math.Transformation;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Display entities' setters, which vanilla keeps private (commands set them through NBT): for the Waygate's pieces and
 * the Maelstrom's falling ring.
 */
@Mixin(Display.class)
public interface DisplayInvoker {
    @Invoker("setTransformation")
    void eternalblade$setTransformation(Transformation transformation);

    @Invoker("setTransformationInterpolationDuration")
    void eternalblade$setTransformationInterpolationDuration(int duration);

    /** Setting it, even to the same value, starts a new interpolation toward the latest transformation. */
    @Invoker("setTransformationInterpolationDelay")
    void eternalblade$setTransformationInterpolationDelay(int ticks);

    @Invoker("setBrightnessOverride")
    void eternalblade$setBrightnessOverride(@Nullable Brightness brightness);

    /** How far away it's drawn, in multiples of 64 blocks. */
    @Invoker("setViewRange")
    void eternalblade$setViewRange(float range);
}
