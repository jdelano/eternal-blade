package dev.eternalblade.mixin.display;

import com.mojang.math.Transformation;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Display entities' setters, which vanilla keeps private (commands set them through NBT): for the Waygate's pieces. */
@Mixin(Display.class)
public interface DisplayInvoker {
    @Invoker("setTransformation")
    void eternalblade$setTransformation(Transformation transformation);

    @Invoker("setTransformationInterpolationDuration")
    void eternalblade$setTransformationInterpolationDuration(int duration);

    /** Setting it, even to the same value, starts a new interpolation toward the latest transformation. */
    @Invoker("setTransformationInterpolationDelay")
    void eternalblade$setTransformationInterpolationDelay(int ticks);
}
