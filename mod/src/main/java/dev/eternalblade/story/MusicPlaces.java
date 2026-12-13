package dev.eternalblade.story;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.breach.BreachStabilizerBlockEntity;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.halcyon.Maelstrom;
import dev.eternalblade.vault.VaultSites;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

/**
 * The places with music of their own that only the server can see, told to each player's game once a second (it
 * plays it, client.ThemeMusic): a Breach while a Stabilizer within 48 blocks holds its crack open; the Maelstrom, within
 * 320 blocks of its eye in Halcyon (as far as its rings show) while the engine's heart still beats; and Dov Arkell's
 * Archive, within 40 blocks of its door. When two apply, the Breach comes first, then the Maelstrom.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class MusicPlaces {
    public static final int NONE = 0, BREACH = 1, MAELSTROM = 2, ARCHIVE = 3;
    private static final double BREACH_RANGE = 48.0, MAELSTROM_RANGE = 320.0, ARCHIVE_RANGE = 40.0;
    private static final int INTERVAL = 20;

    /** The place a player is in: one of the constants above. */
    public record Place(int place) implements CustomPacketPayload {
        public static final Type<Place> TYPE = new Type<>(EternalBlade.id("music_place"));
        public static final StreamCodec<ByteBuf, Place> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Place::place, Place::new);

        @Override
        public Type<Place> type() {
            return TYPE;
        }
    }

    private MusicPlaces() {}

    @SubscribeEvent
    static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Place.TYPE, Place.STREAM_CODEC);
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % INTERVAL != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, new Place(placeOf(player)));
        }
    }

    private static int placeOf(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 at = player.position();
        if (nearOpenBreach(level, at)) return BREACH;
        if (level.dimension() == Halcyon.HALCYON) {
            @Nullable BlockPos eye = Maelstrom.activeEye(level.getServer());
            if (eye != null && Math.hypot(at.x - eye.getX(), at.z - eye.getZ()) <= MAELSTROM_RANGE) return MAELSTROM;
        }
        if (VaultSites.nearArchive(level, at, ARCHIVE_RANGE)) return ARCHIVE;
        return NONE;
    }

    /** An open Stabilizer in the loaded chunks around {@code at}, within range. */
    private static boolean nearOpenBreach(ServerLevel level, Vec3 at) {
        int reach = (int) Math.ceil(BREACH_RANGE / 16.0);
        int cx = (int) Math.floor(at.x) >> 4, cz = (int) Math.floor(at.z) >> 4;
        for (int x = cx - reach; x <= cx + reach; x++) {
            for (int z = cz - reach; z <= cz + reach; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity instanceof BreachStabilizerBlockEntity stabilizer && stabilizer.isOpen()
                            && Vec3.atCenterOf(entity.getBlockPos()).distanceToSqr(at) <= BREACH_RANGE * BREACH_RANGE) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
