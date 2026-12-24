package dev.eternalblade.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.entropy.EntropyMonster;
import dev.eternalblade.mixin.world.BaseSpawnerAccessor;
import dev.eternalblade.registry.ModAttachments;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Outer Fold: what's outside the arena's sealed wall (data/eternalblade/dimension/outer_fold.json). Islands hang in
 * the void in every direction, with ruins on some of them ({@link OuterRuin}) and chests in those, richer the bigger
 * the ruin. It's a dimension of its own: the Fold itself is walled in, and worlds have saved the empty space round it.
 *
 * <p>The way in is a Fold Gate with the Outer Fold Coordinates in it, which Entropy leaves each player the first time
 * they have a hand in its fall ({@link FoldArena}). It opens in front of Ada's lock, on the lock's far side
 * ({@link OuterLanding}), and walking into the lock goes home. The large ruins each have a doorway back to there.
 * Everything else about it is the Fold's: the seal, the Gate's power, and being thrown out if the Gate closes
 * ({@link Fold}). Entropy has no part in it: a Gate opened to it doesn't bring Entropy back.
 *
 * <p>The large ruins have spawners besides their guards ({@link #onSpawnerMob}), until players break them.
 *
 * <p>Ruins built before their towers had tiled floors and stairs get them the next time they load ({@link #touchUp}).
 *
 * <p>Whoever falls out of the bottom lands back at the landing, unhurt.
 */
public final class OuterFold {
    public static final ResourceKey<Level> OUTER_FOLD = ResourceKey.create(Registries.DIMENSION, EternalBlade.id("outer_fold"));
    /** How far under the world's floor a falling player is caught: well before the void starts to hurt. */
    private static final int CATCH = 16;
    /** How many of the creatures its spawners sent can be about at once, before the players there are counted. */
    private static final int SENT = 3;
    /** How far from a spawner's new creature counts as about, in blocks. */
    private static final double ABOUT = 48.0;
    /** How long a spawner waits before it tries again when there are enough about, in ticks. */
    private static final int WAIT = 200;

    /** Chunks with some of a ruin in them that have loaded, and might have been built before the ruin was last redrawn. */
    private static final Queue<ChunkPos> TO_TOUCH_UP = new ConcurrentLinkedQueue<>();

    private OuterFold() {}

    public static boolean is(Level level) {
        return level.dimension().equals(OUTER_FOLD);
    }

    static @Nullable ServerLevel level(MinecraftServer server) {
        return server.getLevel(OUTER_FOLD);
    }

    /** Takes a player to the landing (a game master's command). */
    static boolean enter(ServerPlayer player) {
        if (!Fold.sealed(player.level())) {
            player.setData(ModAttachments.FOLD_RETURN, GlobalPos.of(player.level().dimension(), player.blockPosition()));
        }
        player.removeData(ModAttachments.FOLD_GATE);
        return arrive(player);
    }

    /** Takes a player to the landing, building it first if it isn't there. */
    static boolean arrive(ServerPlayer player) {
        ServerLevel level = level(player.level().getServer());
        if (level == null) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.missing"));
            return false;
        }
        OuterLanding.ensureBuilt(level);
        toLanding(player, level, 0.6F);
        return true;
    }

    /** A player walked into a field in the Outer Fold: the lock's goes home, a ruin's doorway back to the landing. */
    public static void walkInto(ServerPlayer player, ServerLevel level, BlockPos field) {
        if (player.isOnPortalCooldown() || player.isPassenger()) return;
        if (OuterLanding.isLock(field)) Fold.leave(player);
        else toLanding(player, level, 0.9F);
    }

    private static void toLanding(ServerPlayer player, ServerLevel level, float pitch) {
        Vec3 at = OuterLanding.ARRIVAL;
        player.resetFallDistance();
        Fold.pass(() -> player.teleportTo(level, at.x, at.y, at.z, Set.of(), OuterLanding.ARRIVAL_YAW, 0.0F, false));
        player.setPortalCooldown(Fold.COOLDOWN);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0F, pitch);
    }

    /**
     * The large ruins' spawners keep sending Entropy's creatures, but not without end: those they've sent count, and while
     * there are {@link #SENT} of them about, and one more for each player there, no more come. Its guards don't count.
     */
    static void onSpawnerMob(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() != EntitySpawnReason.SPAWNER || !(event.getEntity() instanceof EntropyMonster mob)
                || !(event.getLevel() instanceof ServerLevel level) || !is(level)) return;
        AABB about = mob.getBoundingBox().inflate(ABOUT);
        int most = SENT + (int) level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && about.contains(p.position())).count();
        if (level.getEntitiesOfClass(EntropyMonster.class, about, e -> e != mob && e.isAlive() && !e.isPersistenceRequired()).size() < most) return;
        event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        if (event.getSpawner() != null) ((BaseSpawnerAccessor) event.getSpawner()).eternalblade$setSpawnDelay(WAIT);
    }

    /** Notes a chunk with some of a ruin in it as it loads: chunk loading isn't the moment to touch the world, so it waits. */
    static void onChunkLoad(ChunkEvent.Load event) {
        if (event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level) || !is(level)) return;
        for (Map.Entry<Structure, LongSet> ruins : event.getChunk().getAllReferences().entrySet()) {
            if (ruins.getKey() instanceof OuterRuin && !ruins.getValue().isEmpty()) {
                TO_TOUCH_UP.add(event.getChunk().getPos());
                return;
            }
        }
    }

    static void onServerStopped(ServerStoppedEvent event) {
        TO_TOUCH_UP.clear();
    }

    /** Brings the ruins in the chunks that have loaded up to date, a chunk a tick ({@link OuterRuin.Piece#touchUp}). */
    private static void touchUp(ServerLevel level) {
        ChunkPos chunk = TO_TOUCH_UP.poll();
        if (chunk == null || level.getChunkSource().getChunkNow(chunk.x(), chunk.z()) == null) return;
        for (StructureStart start : level.structureManager().startsForStructure(chunk, structure -> structure instanceof OuterRuin)) {
            for (StructurePiece piece : start.getPieces()) {
                if (!(piece instanceof OuterRuin.Piece ruin)) continue;
                int changed = ruin.touchUp(level, chunk);
                if (changed > 0) EternalBlade.LOGGER.info("Tiled the floors and laid the stairs of an older ruin in the Outer Fold, in chunk {}: {} blocks", chunk, changed);
            }
        }
    }

    /** Catches whoever has fallen out of the bottom, and puts them back on the landing. */
    static void tick(ServerLevel level) {
        touchUp(level);
        int floor = level.getMinY() - CATCH;
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.getY() >= floor || player.isSpectator() || !player.isAlive()) continue;
            player.stopRiding();
            OuterLanding.ensureBuilt(level);
            player.setDeltaMovement(Vec3.ZERO);
            toLanding(player, level, 0.9F);
            player.resetFallDistance();
            player.sendOverlayMessage(Component.translatable("message.eternalblade.outer_fold.caught"));
        }
    }
}
