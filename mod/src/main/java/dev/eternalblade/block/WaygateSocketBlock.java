package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The pedestal beside a Waygate's ring that its Waygate Core sits on. It faces the way through the ring, which is how
 * the core finds the ring it drives (see {@link dev.eternalblade.halcyon.WaygateRing}).
 *
 * <p>While it's empty, violet sparks rise from its seat to show where the core goes, and a core used on any face of it is
 * set on top. The one at Halcyon's gate is burned out: it has no sparks, takes no core, and says so when it's used.
 */
public class WaygateSocketBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WaygateSocketBlock> CODEC = simpleCodec(WaygateSocketBlock::new);
    /** A plinth, a column and a wide seat on top, as the model draws them. */
    private static final VoxelShape SHAPE = Shapes.or(Block.column(14, 0, 3), Block.column(8, 3, 12), Block.column(12, 12, 16));

    public WaygateSocketBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                          BlockHitResult hit) {
        // Halcyon's is burned out: useWithoutItem says so.
        if (Halcyon.is(level)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        // Used on the socket's top the core goes there anyway; on a side it would land beside the socket, so put it on top.
        if (hit.getDirection() == Direction.UP || !(stack.getItem() instanceof BlockItem item) || item.getBlock() != ModBlocks.WAYGATE_CORE.get()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        return item.place(new BlockPlaceContext(player, hand, stack, new BlockHitResult(hit.getLocation(), Direction.UP, pos, false)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!Halcyon.is(level)) return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.eternalblade.waygate_halcyon"));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Halcyon's is burned out.
        if (random.nextInt(3) != 0 || Halcyon.is(level) || level.getBlockState(pos.above()).is(ModBlocks.WAYGATE_CORE.get())) return;
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5, z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        level.addParticle(ParticleTypes.REVERSE_PORTAL, x, pos.getY() + 1.05, z, 0.0, 0.04 + random.nextDouble() * 0.03, 0.0);
    }
}
