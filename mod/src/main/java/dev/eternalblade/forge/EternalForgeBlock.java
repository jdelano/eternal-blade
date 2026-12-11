package dev.eternalblade.forge;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's panel, on its right side behind the Output Hatch: the block players craft from the Forge's plans.
 * Use it to open the Forge, once the cube around it is whole; until then it says what's missing and where.
 */
public class EternalForgeBlock extends BaseEntityBlock {
    public static final MapCodec<EternalForgeBlock> CODEC = simpleCodec(EternalForgeBlock::new);

    public EternalForgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ForgeStructure.FACING, Direction.NORTH).setValue(ForgeStructure.FORMED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EternalForgeBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.ETERNAL_FORGE.get(), EternalForgeBlockEntity::serverTick);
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(level.getBlockEntity(pos) instanceof EternalForgeBlockEntity forge)) {
            return InteractionResult.SUCCESS;
        }
        forge.checkStructure(server);
        if (!forge.isFormed()) {
            Component problem = forge.problem(server);
            if (problem != null) player.sendSystemMessage(problem);
            return InteractionResult.SUCCESS;
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new EternalForgeMenu(id, inventory, forge,
                ContainerLevelAccess.create(level, pos)), Component.translatable("container.eternalblade.eternal_forge")));
        return InteractionResult.CONSUME;
    }

    /** A Forge whose panel is gone stops being whole at once. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (state.getValue(ForgeStructure.FORMED)) ForgeStructure.unform(level, pos, state.getValue(ForgeStructure.FACING));
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
}
