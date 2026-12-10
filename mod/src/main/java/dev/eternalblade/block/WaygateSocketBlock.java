package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The pedestal beside a Waygate's ring that its Waygate Core sits on. It faces the way through the ring, which is how
 * the core finds the ring it drives (see {@link dev.eternalblade.halcyon.WaygateRing}).
 */
public class WaygateSocketBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WaygateSocketBlock> CODEC = simpleCodec(WaygateSocketBlock::new);

    public WaygateSocketBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }
}
