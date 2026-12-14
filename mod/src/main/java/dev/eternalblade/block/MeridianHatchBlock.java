package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The hatch in Ada Vane's workshop floor, behind the cage with her burnt-out Stabilizer, over the ladder down to her
 * bunker (chapter 8's vault; John's idea). It can't be broken, and while it's sealed nothing opens it, redstone
 * included, until someone carrying the Fold Coordinates tries it, or the Breach's reading completes (see
 * {@code AdaWorkshop.unsealHatch}). Unsealed, it's a hatch like any other, opened by hand, so a team can follow.
 */
public class MeridianHatchBlock extends TrapDoorBlock {
    public static final MapCodec<MeridianHatchBlock> CODEC = simpleCodec(MeridianHatchBlock::new);
    public static final BooleanProperty SEALED = BooleanProperty.create("sealed");

    public MeridianHatchBlock(Properties properties) {
        super(BlockSetType.COPPER, properties);
        registerDefaultState(defaultBlockState().setValue(SEALED, true));
    }

    @Override
    public MapCodec<? extends TrapDoorBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SEALED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!state.getValue(SEALED)) return super.useWithoutItem(state, level, pos, player, hitResult);
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!player.getInventory().contains(stack -> stack.is(ModItems.FOLD_COORDINATES.get()))) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.hatch_sealed"));
            return InteractionResult.SUCCESS;
        }
        unseal(server, pos, true);
        player.sendOverlayMessage(Component.translatable("message.eternalblade.hatch_unsealed"));
        return InteractionResult.SUCCESS;
    }

    /** Unseals the hatch at {@code pos}, if it's a sealed one, opening it if asked; returns whether it was sealed. */
    public static boolean unseal(ServerLevel level, BlockPos pos, boolean open) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof MeridianHatchBlock) || !state.getValue(SEALED)) return false;
        level.setBlock(pos, state.setValue(SEALED, false).setValue(OPEN, open || state.getValue(OPEN)), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.5f, 0.6f);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0f, 1.6f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.4, 0.1, 0.4, 0.05);
        return true;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation,
                                   boolean movedByPiston) {
        // Redstone doesn't open a sealed hatch.
        if (!state.getValue(SEALED)) super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
    }
}
