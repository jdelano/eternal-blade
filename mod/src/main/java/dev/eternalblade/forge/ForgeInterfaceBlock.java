package dev.eternalblade.forge;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/**
 * The Forge Interface, in the middle of the Eternal Forge's top: the one way in and out for pipes and Iron Vault, and a
 * redstone input. Its item handler ({@link EternalForgeBlockEntity#interfaceHandler()}) has the grid's nine slots in
 * reading order, which take items in, and the output, which gives them up. A rising redstone signal on it is a press of
 * the Craft button, so a Pattern Provider can lay a recipe in the grid, pulse the Interface and collect what it made.
 */
public class ForgeInterfaceBlock extends ForgePortBlock {
    public static final MapCodec<ForgeInterfaceBlock> CODEC = simpleCodec(ForgeInterfaceBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public ForgeInterfaceBlock(Properties properties) {
        super(ForgeStructure.Role.INTERFACE, properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    /** A signal that has just come on presses Craft once; one that stays on presses it no more. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation,
                                   boolean movedByPiston) {
        boolean signal = level.hasNeighborSignal(pos);
        if (signal == state.getValue(POWERED)) return;
        level.setBlock(pos, state.setValue(POWERED, signal), Block.UPDATE_CLIENTS);
        if (signal && !level.isClientSide()) {
            EternalForgeBlockEntity forge = forge(level, pos, state);
            if (forge != null) forge.press();
        }
    }
}
