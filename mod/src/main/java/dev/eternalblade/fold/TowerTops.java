package dev.eternalblade.fold;

import dev.eternalblade.entropy.Entropy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * The tops of the arena's towers are no place to stay (John's call: Entropy's fist and its walkers couldn't reach anyone
 * up there, so his family camped on them). There's time to fly up and put a crystal out; after a second the top starts to
 * glow, and after two it burns whoever is on it, twice a second and harder the longer they stay. Someone who has camped
 * for a second also brings Entropy's fist ({@link Entropy#PUNCH}), which shakes them off.
 *
 * <p>Each player has their own heat, which goes up a tick at a time while they're on a top, or just over it, and down
 * twice as fast while they aren't, so hopping off and back on doesn't start it over. It isn't saved.
 */
final class TowerTops {
    /** Ticks of heat: when the top warns them, and so when Entropy takes notice; when it burns; and the most there is. */
    private static final int WARNS = 20, BURNS = 40, HOTTEST = 160;
    private static final int COOLS = 2, BURN_EVERY = 10;
    /** What it does at first, and what each second longer adds: a shield is empty after about five seconds of it. */
    private static final float BURN = 50.0F, BURN_MORE = 25.0F;
    /** The red of every other mark on the ground that means harm. */
    private static final DustParticleOptions GLOW = new DustParticleOptions(0xFF2A1E, 1.8F);

    private final Map<UUID, Integer> heat = new HashMap<>();

    void clear() {
        heat.clear();
    }

    /** One tick of the fight. */
    void tick(ServerLevel level, Entropy entropy) {
        long time = level.getGameTime();
        for (ServerPlayer player : new ArrayList<>(level.players())) {
            int tower = under(player);
            int was = heat.getOrDefault(player.getUUID(), 0);
            int now = tower < 0 ? Math.max(0, was - COOLS) : Math.min(HOTTEST, was + 1);
            if (now == 0) heat.remove(player.getUUID());
            else heat.put(player.getUUID(), now);
            if (tower < 0 || now < WARNS) continue;
            Vec3 top = FoldBuilder.towerTop(tower);
            if (was < WARNS) {
                player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.tower_hot"));
                level.playSound(null, top.x, top.y, top.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
            boolean burning = now >= BURNS;
            if (time % 4 == 0) {
                level.sendParticles(GLOW, top.x, top.y + 0.2, top.z, burning ? 24 : 10, 1.8, 0.1, 1.8, 0.0);
                if (burning) level.sendParticles(ParticleTypes.FLAME, top.x, top.y + 0.2, top.z, 10, 1.8, 0.1, 1.8, 0.03);
            }
            if (burning && time % BURN_EVERY == 0) {
                float damage = BURN + BURN_MORE * ((now - BURNS) / 20);
                player.hurtServer(level, level.damageSources().mobAttack(entropy), damage);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.7F, 0.8F);
            }
        }
    }

    /** The tower someone has camped on the longest, a second at least; -1 if there's none. */
    int camped(ServerLevel level) {
        int tower = -1, most = WARNS - 1;
        for (ServerPlayer player : level.players()) {
            int hot = heat.getOrDefault(player.getUUID(), 0);
            if (hot <= most) continue;
            int under = under(player);
            if (under < 0) continue;
            tower = under;
            most = hot;
        }
        return tower;
    }

    /** Everyone on tower {@code tower}'s top. */
    List<ServerPlayer> on(ServerLevel level, int tower) {
        return level.getPlayers(player -> under(player) == tower);
    }

    /** The tower whose top a player is on, or just over; -1 if they aren't, or nothing hurts them. */
    private static int under(ServerPlayer player) {
        return !player.isAlive() || player.isSpectator() || player.isCreative() ? -1 : FoldBuilder.towerUnder(player.position());
    }
}
