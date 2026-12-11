package dev.eternalblade.forge;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jspecify.annotations.Nullable;

/**
 * One of the Eternal Forge's ports: the Power Port (left side), the Input Hatch (top) or the Output Hatch (right side).
 * It holds nothing itself. Once the Forge is whole, it hands whatever touches it the panel's power or items: the Power
 * Port takes FE with no cap, the Input Hatch takes the Forge's ingredients, and the Output Hatch gives up what the Forge
 * made (see {@link EternalForgeBlockEntity}).
 */
public class ForgePortBlock extends Block {
    private final ForgeStructure.Role role;
    private final MapCodec<ForgePortBlock> codec;

    public ForgePortBlock(ForgeStructure.Role role, Properties properties) {
        super(properties);
        this.role = role;
        this.codec = simpleCodec(p -> new ForgePortBlock(role, p));
        registerDefaultState(stateDefinition.any().setValue(ForgeStructure.FORMED, false)
                .setValue(ForgeStructure.FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return codec;
    }

    public ForgeStructure.Role role() {
        return role;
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

    /** The panel of the whole Forge this port belongs to, or null if it isn't part of one. */
    public static @Nullable EternalForgeBlockEntity forge(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ForgePortBlock port) || !state.getValue(ForgeStructure.FORMED)) return null;
        BlockPos panel = ForgeStructure.panelFrom(port.role, pos, state.getValue(ForgeStructure.FACING));
        return level.getBlockEntity(panel) instanceof EternalForgeBlockEntity forge && forge.isFormed() ? forge : null;
    }
}
