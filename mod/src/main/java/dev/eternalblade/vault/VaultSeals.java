package dev.eternalblade.vault;

import com.mojang.serialization.Codec;
import dev.eternalblade.EternalBlade;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The Meridian vault doors that have been opened at least once in this world, by where their lower half stands. The
 * first opening is a vault being unsealed after all this time, and plays the pack's sting for everyone near
 * ({@link dev.eternalblade.block.VaultDoorBlock}); every opening after that is just a door.
 */
public final class VaultSeals extends SavedData {
    private static final Codec<VaultSeals> CODEC = GlobalPos.CODEC.listOf()
            .xmap(VaultSeals::new, seals -> new ArrayList<>(seals.unsealed));
    private static final SavedDataType<VaultSeals> TYPE = new SavedDataType<>(EternalBlade.id("vault_seals"), VaultSeals::new, CODEC);

    private final Set<GlobalPos> unsealed = new HashSet<>();

    private VaultSeals() {}

    private VaultSeals(List<GlobalPos> unsealed) {
        this.unsealed.addAll(unsealed);
    }

    /** Marks the door whose lower half is at {@code pos} as unsealed; true the first time only. */
    public static boolean unseal(ServerLevel level, BlockPos pos) {
        VaultSeals seals = level.getServer().getDataStorage().computeIfAbsent(TYPE);
        boolean first = seals.unsealed.add(GlobalPos.of(level.dimension(), pos.immutable()));
        if (first) seals.setDirty();
        return first;
    }
}
