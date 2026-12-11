package dev.eternalblade.power;

import dev.eternalblade.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * An Uplink: bound to the player who placed it, it takes FE on every side, as much as arrives each tick, and puts it
 * straight into that player's reserve ({@link UplinkReserves}), wherever they are. It takes only what the reserve has
 * room for, so with the reserve full the power stays where it came from. It holds nothing itself.
 */
public class UplinkBlockEntity extends BlockEntity {
    private @Nullable UUID owner;
    private String ownerName = "";
    /** FE taken this second, and in the last whole second (for players who use it). */
    private long received, rate;
    private final Energy energy = new Energy();

    public UplinkBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.UPLINK.get(), pos, state);
    }

    public EnergyHandler energy() {
        return energy;
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    /** FE a tick, over the last second. */
    public long rate() {
        return rate;
    }

    public void bind(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().name();
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, UplinkBlockEntity uplink) {
        if (level.getGameTime() % 20 == 0) {
            uplink.rate = uplink.received / 20;
            uplink.received = 0;
        }
    }

    private @Nullable UplinkReserves reserves() {
        return level instanceof ServerLevel server ? UplinkReserves.get(server.getServer()) : null;
    }

    /**
     * Takes FE into the owner's reserve. Within a transaction it only counts what it took ({@code pending}), and puts
     * it in the reserve once the whole transaction is committed.
     */
    private final class Energy extends SnapshotJournal<Long> implements EnergyHandler {
        private long pending;

        @Override
        public long getAmountAsLong() {
            UplinkReserves reserves = reserves();
            return owner == null || reserves == null ? 0 : reserves.reserve(owner) + pending;
        }

        @Override
        public long getCapacityAsLong() {
            return UplinkReserves.CAP;
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            UplinkReserves reserves = reserves();
            if (owner == null || reserves == null) return 0;
            int accepted = (int) Math.min(amount, Math.max(0, reserves.room(owner) - pending));
            if (accepted > 0) {
                updateSnapshots(transaction);
                pending += accepted;
            }
            return accepted;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return 0;
        }

        @Override
        protected Long createSnapshot() {
            return pending;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            pending = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            UplinkReserves reserves = reserves();
            if (pending > 0 && owner != null && reserves != null) received += reserves.add(owner, pending);
            pending = 0;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (owner != null) {
            output.store("owner", UUIDUtil.CODEC, owner);
            output.putString("owner_name", ownerName);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        ownerName = input.getStringOr("owner_name", "");
    }
}
