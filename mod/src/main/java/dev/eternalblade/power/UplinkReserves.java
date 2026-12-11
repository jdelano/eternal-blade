package dev.eternalblade.power;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Each player's Uplink reserve: the FE their Uplinks have taken in and their gear hasn't drawn yet, in any dimension.
 * Every Uplink a player owns feeds the same reserve. It holds at most {@link #CAP}, so once it's full (and their gear
 * is charged) the Uplinks take nothing and the power stays in the base. Saved with the overworld.
 */
public final class UplinkReserves extends SavedData {
    /**
     * The most a reserve holds: twenty billion FE, enough to fill the Eternal Armor's shield (five billion) and charge
     * the rest of the Eternal gear (a billion each) with plenty left over.
     */
    public static final long CAP = 20_000_000_000L;

    private static final Codec<UplinkReserves> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG).optionalFieldOf("reserves", Map.of()).forGetter(r -> Map.copyOf(r.reserves))
    ).apply(instance, UplinkReserves::new));
    private static final SavedDataType<UplinkReserves> TYPE = new SavedDataType<>(EternalBlade.id("uplink_reserves"),
            UplinkReserves::new, CODEC);

    private final Map<UUID, Long> reserves = new HashMap<>();

    private UplinkReserves() {}

    private UplinkReserves(Map<UUID, Long> saved) {
        saved.forEach((player, fe) -> {
            if (fe > 0) reserves.put(player, Math.min(fe, CAP));
        });
    }

    public static UplinkReserves get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public long reserve(UUID player) {
        return reserves.getOrDefault(player, 0L);
    }

    /** How much more the reserve takes before it's full. */
    public long room(UUID player) {
        return CAP - reserve(player);
    }

    /** Adds up to {@code fe} and returns how much went in. */
    public long add(UUID player, long fe) {
        long added = Math.min(Math.max(0, fe), room(player));
        if (added > 0) set(player, reserve(player) + added);
        return added;
    }

    /** Takes up to {@code fe} and returns how much came out. */
    public long take(UUID player, long fe) {
        long taken = Math.min(Math.max(0, fe), reserve(player));
        if (taken > 0) set(player, reserve(player) - taken);
        return taken;
    }

    public void set(UUID player, long fe) {
        long value = Math.max(0, Math.min(fe, CAP));
        Long before = value > 0 ? reserves.put(player, value) : reserves.remove(player);
        if (before == null ? value != 0 : before != value) setDirty();
    }
}
