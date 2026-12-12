package dev.eternalblade.power;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
 * The Eternium Generator (100M FE a tick, no fuel) and the Meridian Engine (unlimited, forged from one of Entropy's
 * Cores): see {@link PowerSourceBlockEntity}. Using one shows what it makes and what went out last tick.
 */
public class PowerSourceBlock extends BaseEntityBlock {
    public static final long GENERATOR_RATE = 100_000_000L;
    public static final long UNLIMITED = Long.MAX_VALUE;
    public static final MapCodec<PowerSourceBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.LONG.fieldOf("rate").forGetter(PowerSourceBlock::rate), propertiesCodec()).apply(i, PowerSourceBlock::new));

    private final long rate;

    public PowerSourceBlock(long rate, Properties properties) {
        super(properties);
        this.rate = rate;
    }

    public long rate() {
        return rate;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowerSourceBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.POWER_SOURCE.get(), PowerSourceBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof PowerSourceBlockEntity source)) return InteractionResult.SUCCESS;
        Component makes = rate == UNLIMITED ? Component.translatable("message.eternalblade.power_source.unlimited")
                : Component.literal(Power.format(rate));
        player.sendOverlayMessage(Component.translatable("message.eternalblade.power_source.status",
                makes.copy().withStyle(ChatFormatting.AQUA), Component.literal(Power.format(source.lastOut())).withStyle(ChatFormatting.AQUA)));
        return InteractionResult.CONSUME;
    }
}
