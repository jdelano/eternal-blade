package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.block.entity.WaygateCoreBlockEntity;
import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The heart of a Waygate. Set on the socket beside the ruined Waygate, it pulls the ring back together, and fed enough
 * power (from chapter 6's reactor) it opens the ring onto Halcyon. Taken off again, it leaves the ring to fall apart. Use
 * it to see its charge.
 *
 * <p>It's a violet crystal in a cradle, smaller than a block, so it sits on the socket's seat. Whoever sets it down
 * is told at once whether it's on a socket.
 */
public class WaygateCoreBlock extends BaseEntityBlock {
    public static final MapCodec<WaygateCoreBlock> CODEC = simpleCodec(WaygateCoreBlock::new);
    /** Round the cradle, its prongs and the crystal, as the model draws them. */
    private static final VoxelShape SHAPE = Block.column(10, 0, 11);

    public WaygateCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaygateCoreBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof WaygateCoreBlockEntity core) {
            core.placed(server, by instanceof ServerPlayer player ? player : null);
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.WAYGATE_CORE.get(), WaygateCoreBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof WaygateCoreBlockEntity core) {
            player.sendOverlayMessage(core.status());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        WaygateCoreBlockEntity.collapseRingAt(level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
}
