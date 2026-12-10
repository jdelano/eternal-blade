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
 * The pedestal in the hall outside Ilse Marrow's vault, where the Heart of the Engine goes. Until the heart is set on
 * it, the vault door won't open, Stormeye Anchor or no (see {@link VaultDoorBlock}). Once set, the heart stays.
 */
public class HeartPedestalBlock extends Block {
    public static final MapCodec<HeartPedestalBlock> CODEC = simpleCodec(HeartPedestalBlock::new);
    public static final BooleanProperty HEART = BooleanProperty.create("heart");
    /** A plinth, a copper column and a seat, as the model draws them; and the heart on the seat. */
    private static final VoxelShape EMPTY = Shapes.or(Block.column(14, 0, 2), Block.column(8, 2, 8), Block.column(12, 8, 10));
    private static final VoxelShape FULL = Shapes.or(EMPTY, Block.column(10, 10, 16));
    /** How near a vault door an empty pedestal keeps it shut. */
    private static final int REACH = 5;

    public HeartPedestalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HEART, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HEART) ? FULL : EMPTY;
    }

    /** Whether an empty pedestal near this vault door is keeping it shut. */
    public static boolean holdsShut(Level level, BlockPos door) {
        for (BlockPos pos : BlockPos.betweenClosed(door.offset(-REACH, -2, -REACH), door.offset(REACH, 1, REACH))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof HeartPedestalBlock && !state.getValue(HEART)) return true;
        }
        return false;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                          BlockHitResult hit) {
        if (!stack.is(ModItems.ENGINE_HEART.get()) || state.getValue(HEART)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel server) {
            server.setBlock(pos, state.setValue(HEART, true), Block.UPDATE_ALL);
            stack.consume(1, player);
            double x = pos.getX() + 0.5, y = pos.getY() + 0.8, z = pos.getZ() + 0.5;
            server.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 0.6f);
            server.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.5f, 0.8f);
            server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0f, 0.5f);
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 60, 0.4, 0.4, 0.4, 0.05);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 30, 0.3, 0.3, 0.3, 0.2);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.heart_set"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.sendOverlayMessage(Component.translatable(state.getValue(HEART) ? "message.eternalblade.heart_pedestal_full"
                    : "message.eternalblade.heart_pedestal_empty"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(HEART)) return;
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4, z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        if (random.nextInt(2) == 0) level.addParticle(ParticleTypes.REVERSE_PORTAL, x, pos.getY() + 0.95, z, 0.0, 0.05, 0.0);
        if (random.nextInt(5) == 0) level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.8, z, 0.0, 0.02, 0.0);
        if (random.nextInt(80) == 0) {
            level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.6f, false);
        }
    }
}
