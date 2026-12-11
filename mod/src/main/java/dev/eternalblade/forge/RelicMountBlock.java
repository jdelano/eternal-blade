package dev.eternalblade.forge;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.relic.RelicItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * One of the nine mounts on the Eternal Forge's face. Use it with a Relic to set the Relic in it, where it shows like an
 * item in a frame; sneak and use it with an empty hand to take the Relic back. The Forge works only with all nine
 * different Relics mounted, and never uses them up.
 */
public class RelicMountBlock extends BaseEntityBlock {
    public static final MapCodec<RelicMountBlock> CODEC = simpleCodec(RelicMountBlock::new);

    public RelicMountBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ForgeStructure.FACING, Direction.NORTH).setValue(ForgeStructure.FORMED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RelicMountBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ForgeStructure.FACING, ForgeStructure.FORMED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(ForgeStructure.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ForgeStructure.FACING, rotation.rotate(state.getValue(ForgeStructure.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ForgeStructure.FACING)));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        // Anything but a Relic is used as usual (a block in hand is placed against the mount); an empty hand takes a look.
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(stack.getItem() instanceof RelicItem relic)) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof RelicMountBlockEntity mount)) return InteractionResult.PASS;
        if (!mount.relic().isEmpty()) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.eternalblade.mount_full", mount.relic().getHoverName()));
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            mount.setRelic(stack.copyWithCount(1));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0f, 0.8f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 0.6f + 0.1f * relic.relic().chapter() / 3);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RelicMountBlockEntity mount)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack relic = mount.relic();
        if (relic.isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.mount_empty"));
        } else if (player.isSecondaryUseActive()) {
            mount.setRelic(ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(relic);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0f, 0.8f);
        } else {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.mount_full", relic.getHoverName()));
        }
        return InteractionResult.SUCCESS;
    }
}
