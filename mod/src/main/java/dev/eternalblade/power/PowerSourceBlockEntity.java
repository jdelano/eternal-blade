package dev.eternalblade.power;

import dev.eternalblade.registry.ModBlockEntities;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * The Eternium Generator and the Meridian Engine ({@link PowerSourceBlock}): power from nothing. Each tick it pushes
 * what it makes into whatever takes power on its six sides, and whatever is left that tick can be pulled from it on any
 * side. The Generator makes {@link PowerSourceBlock#GENERATOR_RATE} a tick, shared between its sides; the Engine has no
 * limit, so each side gets as much as it will take (NeoForge caps one transfer at about 2.1 billion FE), and pulls take
 * whatever they ask for. Neither takes power in, and neither keeps any: there's nothing to save.
 */
public class PowerSourceBlockEntity extends BlockEntity {
    private final Output output = new Output();
    private final Map<Direction, BlockCapabilityCache<EnergyHandler, @Nullable Direction>> neighbours = new EnumMap<>(Direction.class);
    /** The FE sent out since the start of this tick, pushed or pulled. */
    private long out;
    /** The FE sent out in the last whole tick. */
    private long lastOut;

    public PowerSourceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_SOURCE.get(), pos, state);
    }

    /** What this one makes a tick, or {@link PowerSourceBlock#UNLIMITED}. */
    public long rate() {
        return getBlockState().getBlock() instanceof PowerSourceBlock source ? source.rate() : 0;
    }

    public boolean unlimited() {
        return rate() == PowerSourceBlock.UNLIMITED;
    }

    public EnergyHandler energy() {
        return output;
    }

    /** The FE it sent out in the last whole tick. */
    public long lastOut() {
        return lastOut;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerSourceBlockEntity source) {
        source.lastOut = source.out;
        source.out = 0;
        for (Direction side : Direction.values()) {
            EnergyHandler target = source.neighbour((ServerLevel) level, side);
            if (target == null || target == source.output) continue;
            long room = source.room();
            if (room <= 0) break;
            try (Transaction tx = Transaction.openRoot()) {
                int got = target.insert((int) Math.min(Integer.MAX_VALUE, room), tx);
                if (got > 0 && source.output.extract(got, tx) == got) tx.commit();
            }
        }
    }

    /** What's left to send this tick. */
    private long room() {
        return unlimited() ? Long.MAX_VALUE : Math.max(0, rate() - out);
    }

    private @Nullable EnergyHandler neighbour(ServerLevel level, Direction side) {
        return neighbours.computeIfAbsent(side, d -> BlockCapabilityCache.create(Capabilities.Energy.BLOCK, level,
                worldPosition.relative(d), d.getOpposite())).getCapability();
    }

    private final class Output extends SnapshotJournal<Long> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return room();
        }

        @Override
        public long getCapacityAsLong() {
            return unlimited() ? Long.MAX_VALUE : rate();
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return 0;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            int took = (int) Math.min(amount, room());
            if (took > 0) {
                updateSnapshots(transaction);
                out = out > Long.MAX_VALUE - took ? Long.MAX_VALUE : out + took;
            }
            return took;
        }

        @Override
        protected Long createSnapshot() {
            return out;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            out = snapshot;
        }
    }
}
