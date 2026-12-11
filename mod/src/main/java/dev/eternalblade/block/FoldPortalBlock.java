package dev.eternalblade.block;

import dev.eternalblade.fold.Fold;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The field strung across Ada's lock, the way into the Fold seen from inside. Walking into it goes home (see
 * {@link Fold#leave}). It looks and stands like an open Waygate's light.
 */
public class FoldPortalBlock extends WaygatePortalBlock {
    public FoldPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player) Fold.walkOut(player);
    }
}
