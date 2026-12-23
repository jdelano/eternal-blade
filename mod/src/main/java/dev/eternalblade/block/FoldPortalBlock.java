package dev.eternalblade.block;

import dev.eternalblade.fold.Fold;
import dev.eternalblade.fold.OuterFold;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The field strung across an open Fold Gate, and across Ada's lock, the Gate's other side in the Fold. Walking into the
 * Gate's goes into the Fold ({@link Fold#enterThrough}); walking into the lock's goes home ({@link Fold#leave}). The
 * doorways in the Outer Fold's large ruins have one too, back to its landing ({@link OuterFold#walkInto}). It looks and
 * stands like an open Waygate's light.
 */
public class FoldPortalBlock extends WaygatePortalBlock {
    public FoldPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof ServerPlayer player)) return;
        if (Fold.is(level)) Fold.walkOut(player);
        else if (OuterFold.is(level)) OuterFold.walkInto(player, server, pos);
        else Fold.enterThrough(player, server, pos);
    }
}
