package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The sculk lock in the Archive's reading room, before Dov Arkell's vault door (John's idea): Dov grew it to listen for
 * the one thing that guards the city, so until a Warden Tendril is set in it, the door won't open, Lumen Lens or no
 * (see {@link VaultDoorBlock}). A Warden killed by a player always drops a tendril. Once set, the tendril stays.
 */
public class ArchiveLockBlock extends Block implements VaultLock {
    public static final MapCodec<ArchiveLockBlock> CODEC = simpleCodec(ArchiveLockBlock::new);
    public static final BooleanProperty TENDRIL = BooleanProperty.create("tendril");
    /** A plinth, a deepslate column and a sculk seat, as the model draws them; and the tendril standing on the seat. */
    private static final VoxelShape EMPTY = Shapes.or(Block.column(14, 0, 2), Block.column(8, 2, 8), Block.column(12, 8, 10));
    private static final VoxelShape FULL = Shapes.or(EMPTY, Block.column(6, 10, 16));

    public ArchiveLockBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TENDRIL, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TENDRIL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(TENDRIL) ? FULL : EMPTY;
    }

    @Override
    public boolean locked(BlockState state) {
        return !state.getValue(TENDRIL);
    }

    @Override
    public String lockedMessage() {
        return "message.eternalblade.vault_door_tendril";
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                          BlockHitResult hit) {
        if (!stack.is(ModItems.WARDEN_TENDRIL.get()) || state.getValue(TENDRIL)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            server.setBlock(pos, state.setValue(TENDRIL, true), Block.UPDATE_ALL);
            stack.consume(1, player);
            double x = pos.getX() + 0.5, y = pos.getY() + 0.9, z = pos.getZ() + 0.5;
            server.playSound(null, pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 2.0f, 0.8f);
            server.playSound(null, pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1.5f, 0.7f);
            server.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 30, 0.3, 0.4, 0.3, 0.03);
            server.sendParticles(ParticleTypes.SCULK_CHARGE_POP, x, y, z, 20, 0.3, 0.3, 0.3, 0.05);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.tendril_set"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(state.getValue(TENDRIL) ? "message.eternalblade.archive_lock_full"
                    : "message.eternalblade.archive_lock_empty"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(TENDRIL)) return;
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3, z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
        if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.SCULK_CHARGE_POP, x, pos.getY() + 1.0, z, 0.0, 0.02, 0.0);
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 0.5f, 0.6f, false);
        }
    }
}
