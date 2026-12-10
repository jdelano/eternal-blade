package dev.eternalblade.block;

import dev.eternalblade.world.MiningDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Mining Teleporter: right-click it to go to the mining dimension, and right-click the one there to come back.
 * See {@link MiningDimension}.
 */
public class MiningTeleporterBlock extends Block {
    /** True on the teleporters the mining dimension builds for arrivals: those drop nothing, so trips can't make more. */
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    public MiningTeleporterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(NATURAL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NATURAL);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            MiningDimension.travel(serverPlayer, server, pos);
        }
        return InteractionResult.SUCCESS;
    }
}
