package dev.eternalblade.mixin.display;

import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The block a block display shows, which vanilla keeps private: for the Waygate's pieces. */
@Mixin(Display.BlockDisplay.class)
public interface BlockDisplayInvoker {
    @Invoker("setBlockState")
    void eternalblade$setBlockState(BlockState state);
}
