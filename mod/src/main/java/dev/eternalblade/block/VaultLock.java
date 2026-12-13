package dev.eternalblade.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A block near a vault door that keeps it shut, Relic or no, until something is set in it: Ilse Marrow's
 * {@link HeartPedestalBlock} and Dov Arkell's {@link ArchiveLockBlock}. {@link VaultDoorBlock} asks before it opens.
 */
public interface VaultLock {
    /** How near a vault door a lock keeps it shut. */
    int REACH = 5;

    /** Whether this lock, in this state, still keeps the door shut. */
    boolean locked(BlockState state);

    /** What a player trying the door is told while this lock keeps it shut. */
    String lockedMessage();

    /** The lock near this vault door that's keeping it shut, if any. */
    static @Nullable VaultLock holding(Level level, BlockPos door) {
        for (BlockPos pos : BlockPos.betweenClosed(door.offset(-REACH, -2, -REACH), door.offset(REACH, 1, REACH))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof VaultLock lock && lock.locked(state)) return lock;
        }
        return null;
    }
}
