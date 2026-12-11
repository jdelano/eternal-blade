package dev.eternalblade.power;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The Uplink (see {@link UplinkBlockEntity}): bound to whoever places it. Using it shows whose it is, their reserve and
 * the FE a tick coming in; an Uplink no one owns (one a machine placed) is bound to the first player who uses it.
 */
public class UplinkBlock extends BaseEntityBlock {
    public static final MapCodec<UplinkBlock> CODEC = simpleCodec(UplinkBlock::new);

    public UplinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new UplinkBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.UPLINK.get(), UplinkBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (!level.isClientSide() && by instanceof Player player && level.getBlockEntity(pos) instanceof UplinkBlockEntity uplink) {
            uplink.bind(player);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(level.getBlockEntity(pos) instanceof UplinkBlockEntity uplink)) {
            return InteractionResult.SUCCESS;
        }
        if (uplink.owner() == null) {
            uplink.bind(player);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.4F);
        }
        long reserve = UplinkReserves.get(server.getServer()).reserve(uplink.owner());
        player.sendSystemMessage(Component.translatable("message.eternalblade.uplink.status",
                Component.literal(uplink.ownerName()).withStyle(ChatFormatting.AQUA),
                Component.literal(Power.format(reserve)).withStyle(ChatFormatting.AQUA),
                Component.literal(Power.format(UplinkReserves.CAP)),
                Component.literal(Power.format(uplink.rate())).withStyle(ChatFormatting.AQUA)));
        return InteractionResult.CONSUME;
    }
}
