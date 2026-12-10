package dev.eternalblade.block;

import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.Relics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * A Meridian vault door. It opens only for a player wearing its chapter's Relic, closes itself again after a moment,
 * and can't be broken, pushed or opened with redstone, so no other gear gets a player past it. An empty
 * {@link HeartPedestalBlock} beside it (Ilse Marrow's vault has one) keeps it shut even then.
 */
public class VaultDoorBlock extends DoorBlock {
    /** How long the door stays open: long enough to step through, too short to hold it for a team. */
    private static final int OPEN_TICKS = 40;

    private final Relic relic;

    public VaultDoorBlock(Relic relic, Properties properties) {
        super(BlockSetType.IRON, properties);
        this.relic = relic;
    }

    public Relic relic() {
        return relic;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!Relics.isWearing(player, relic)) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.vault_door_locked", Component.translatable(relic.item().getDescriptionId())));
            return InteractionResult.SUCCESS;
        }
        if (HeartPedestalBlock.holdsShut(level, pos)) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.vault_door_heart"));
            return InteractionResult.SUCCESS;
        }
        setOpen(player, level, state, pos, true);
        level.scheduleTick(pos, this, OPEN_TICKS);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        setOpen(null, level, state, pos, false);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        // Redstone doesn't open a vault door.
    }
}
