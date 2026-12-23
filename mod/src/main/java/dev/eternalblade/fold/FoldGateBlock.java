package dev.eternalblade.fold;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

/**
 * The Fold Gate Controller (see {@link FoldGateBlockEntity}). Using it opens its screen ({@link FoldGateMenu}): the
 * card's slot, how the Gate stands (its frame, its card, its charge) and the power coming in; taking the card out
 * closes an open Gate. Using it with the Fold Coordinates in hand puts them straight in the slot. Its lens lights while
 * the Gate is open.
 */
public class FoldGateBlock extends BaseEntityBlock {
    public static final MapCodec<FoldGateBlock> CODEC = simpleCodec(FoldGateBlock::new);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public FoldGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoldGateBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.FOLD_GATE.get(), FoldGateBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!FoldGateBlockEntity.isCard(ItemResource.of(stack))) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof FoldGateBlockEntity gate)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            Component name = stack.getHoverName();
            if (gate.insertCard(stack)) {
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.6F);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.5F);
                player.sendSystemMessage(Component.translatable("message.eternalblade.gate.card_in", name));
                player.sendSystemMessage(gate.status(server));
            } else {
                player.sendOverlayMessage(Component.translatable("message.eternalblade.gate.card_full"));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FoldGateBlockEntity gate)) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new FoldGateMenu(id, inventory, gate,
                ContainerLevelAccess.create(server, pos)), Component.translatable("block.eternalblade.fold_gate_controller")));
        return InteractionResult.CONSUME;
    }
}
