package dev.eternalblade.block;

import dev.eternalblade.fold.FoldArena;
import dev.eternalblade.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The walls of Ada's stasis cell, in the Fold: solid light that nothing breaks or passes. Seen through it like glass,
 * its faces against one another hidden. Its lock takes a Block of Eternium, offered to any of its walls, and only once
 * Entropy has fallen (see {@link FoldArena#offerKey}).
 */
public class StasisFieldBlock extends HalfTransparentBlock {
    public StasisFieldBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.ETERNIUM_BLOCK.get())) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            FoldArena arena = FoldArena.in(server);
            if (arena == null) {
                serverPlayer.sendOverlayMessage(Component.translatable("message.eternalblade.ada.cell"));
            } else if (arena.offerKey(server, serverPlayer)) {
                stack.consume(1, player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.eternalblade.ada.cell"));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) != 0) return;
        double x = pos.getX() + random.nextDouble(), y = pos.getY() + random.nextDouble(), z = pos.getZ() + random.nextDouble();
        level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.01, 0.0);
    }
}
