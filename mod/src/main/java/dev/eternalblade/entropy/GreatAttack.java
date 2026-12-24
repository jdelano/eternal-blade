package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.fold.FoldArena;
import dev.eternalblade.fold.FoldNet;
import dev.eternalblade.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * One of Entropy's nine weapons, as a danger to dodge (John's call: with the Crown on, the weapons themselves do nothing,
 * and the fight was easy). What the weapon does to anyone without its Relic is {@link EntropyWeapon}'s, as ever; this is
 * for everyone, Crown or not. Its hits are Entropy's own, which no Relic stops, so the shield takes them.
 *
 * <p>From the warning until the danger has passed, everyone fighting is held to the ground ({@link Grounding}). Then, for
 * about eight seconds, while Entropy goes on fighting:
 * <ul>
 * <li><b>The Flood:</b> waves cross the arena, with lanes through them that show before each comes.</li>
 * <li><b>The Blight:</b> rot spreads where each player stands, and stays.</li>
 * <li><b>The Inferno:</b> the ground burns in squares, every other one, turn about.</li>
 * <li><b>The Shockwave:</b> rings roll out along the ground: jump them.</li>
 * <li><b>The Fallout:</b> the air turns to poison twice, but in the circles that show before each time.</li>
 * <li><b>The Tempest:</b> lightning strikes where each player stood a second before.</li>
 * <li><b>The Siphon:</b> no shield refills, and it drinks from anyone near it that it can see.</li>
 * <li><b>The Blackout:</b> four arms of dark sweep the ground round it: jump them.</li>
 * <li><b>The Verdict:</b> nothing to dodge. It empties the shield, which is enough.</li>
 * </ul>
 * Where the danger is comes from {@link Hazards}, which players' games draw it by. It isn't saved: if the world closes
 * during one, it's over.
 */
final class GreatAttack {
    /**
     * What each does to anyone who doesn't dodge it: as much as Entropy's slam, a fifth of a full shield, and the Flood's
     * wave a quarter. They were 120 and 150, and John's family still found the fight a little easy.
     */
    private static final float RING_DAMAGE = 200.0F, WAVE_DAMAGE = 250.0F, BURN_DAMAGE = 200.0F, BOLT_DAMAGE = 200.0F, ARM_DAMAGE = 200.0F;
    /** What standing in the rot, in the poison or in the Siphon's reach does, twice a second. */
    private static final float ROT_DAMAGE = 40.0F, POISON_DAMAGE = 65.0F, DRINK_DAMAGE = 40.0F;
    /** Lightning strikes at least this many places at a time, even against one player. */
    private static final int LEAST_MARKS = 3;
    /** Ticks after it's over that a fall still doesn't hurt. */
    private static final int CUSHION = 100;

    /** A circle on the ground: a danger in it (or, in the Fallout, everywhere else) from one game time to another. */
    private record Circle(Vec3 at, double radius, long from, long until) {
        boolean holds(ServerPlayer player) {
            double dx = player.getX() - at.x, dz = player.getZ() - at.z;
            return dx * dx + dz * dz <= radius * radius && Math.abs(player.getY() - at.y) < 4.0;
        }
    }

    private final ServerLevel level;
    private final Entropy entropy;
    private final EntropyWeapon weapon;
    private final int time;
    private final int seed;
    private final List<Circle> circles = new ArrayList<>();
    /** The game time it's due to strike; once it has, the game time it did. */
    private long strikes;
    private boolean struck;
    private Vec3 middle = Vec3.ZERO;

    /** Named on everyone's screen, to strike in {@code warning} ticks: no one flies from now on. */
    GreatAttack(ServerLevel level, Entropy entropy, EntropyWeapon weapon, int warning) {
        this.level = level;
        this.entropy = entropy;
        this.weapon = weapon;
        this.time = Hazards.time(weapon);
        this.seed = entropy.getRandom().nextInt() >>> 1;
        this.strikes = level.getGameTime() + warning;
        for (ServerPlayer player : fighters()) {
            hold(player);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.entropy.grounded", dodge()));
        }
    }

    boolean struck() {
        return struck;
    }

    /** The weapon strikes: the danger starts. */
    void strike() {
        struck = true;
        strikes = level.getGameTime();
        FoldArena arena = FoldArena.in(level);
        boolean across = weapon == EntropyWeapon.FLOOD || weapon == EntropyWeapon.INFERNO;
        middle = across && arena != null && arena.owns(entropy) ? FoldArena.middle() : entropy.position();
        send(new FoldNet.Hazard(weapon.ordinal(), entropy.getId(), middle, seed, strikes));
    }

    /** One tick of it; whether it's still going. */
    boolean tick() {
        long now = level.getGameTime();
        int t = (int) (now - strikes);
        List<ServerPlayer> fighters = fighters();
        if (now % 4 == 0) fighters.forEach(this::hold);
        if (!struck) return true;
        if (t >= time) return false;
        if (t == 40 && weapon != EntropyWeapon.VERDICT) fighters.forEach(player -> player.sendOverlayMessage(dodge()));
        switch (weapon) {
            case FLOOD -> flood(fighters, t);
            case BLIGHT -> blight(fighters, t, now);
            case INFERNO -> inferno(fighters, t);
            case SHOCKWAVE -> shockwave(fighters, t);
            case FALLOUT -> fallout(fighters, t, now);
            case TEMPEST -> tempest(fighters, t, now);
            case SIPHON -> siphon(fighters, t);
            case BLACKOUT -> blackout(fighters, t);
            case VERDICT -> {
            }
        }
        return true;
    }

    /** Over, or cut short: everyone can fly again, and their games stop drawing it. */
    void end() {
        for (ServerPlayer player : level.players()) {
            player.removeEffect(ModEffects.GROUNDED);
            player.removeEffect(ModEffects.DRAINED);
        }
        if (struck) send(FoldNet.Hazard.OVER);
    }

    /** The players it's a danger to: those fighting Entropy, but no one in creative mode. */
    private List<ServerPlayer> fighters() {
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative()
                && p.distanceToSqr(entropy) < Entropy.FIGHT_RANGE * Entropy.FIGHT_RANGE);
    }

    private Component dodge() {
        return Component.translatable("weapon." + EternalBlade.MODID + "." + weapon.id() + ".dodge");
    }

    /** Holds a player to the ground until it's over, if they aren't already: anyone who joins the fight late too. */
    private void hold(ServerPlayer player) {
        int left = (int) (strikes - level.getGameTime()) + time;
        if (left <= 0) return;
        if (!player.hasEffect(ModEffects.GROUNDED)) {
            afflict(player, ModEffects.GROUNDED, left);
            Grounding.cushion(player, left + CUSHION);
        }
        if (struck && weapon == EntropyWeapon.SIPHON && !player.hasEffect(ModEffects.DRAINED)) afflict(player, ModEffects.DRAINED, left);
    }

    /** An effect with an icon and no particles; as a beacon's, so the icon doesn't flash for being short. */
    private void afflict(ServerPlayer player, Holder<MobEffect> effect, int ticks) {
        player.addEffect(new MobEffectInstance(effect, ticks, 0, true, false, true), entropy);
    }

    private void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
        for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(entropy) < Entropy.WATCH_RANGE * Entropy.WATCH_RANGE)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    private boolean hurt(ServerPlayer player, float damage) {
        return player.hurtServer(level, level.damageSources().mobAttack(entropy), damage);
    }

    /** A hit that throws, through the shield too, as Entropy's own blows do. */
    private void hurtAndThrow(ServerPlayer player, float damage, Vec3 push) {
        if (!hurt(player, damage)) return;
        EternalShield.thrown(player);
        player.setDeltaMovement(push);
        player.hurtMarked = true;
    }

    private void sound(Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    /** Too low to clear what rolls along the ground: they have to be in the middle of a jump. */
    private boolean low(ServerPlayer player) {
        return Grounding.heightOver(level, player, 2.0) < Hazards.CLEAR;
    }

    // --- The dangers

    private void flood(List<ServerPlayer> fighters, int t) {
        for (int i = 0; i < Hazards.WAVES; i++) {
            if (t == i * Hazards.WAVE_EVERY + Hazards.WAVE_SIGHT) {
                fighters.forEach(player -> sound(player.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5F, 0.5F));
            }
            double wave = Hazards.wave(i, t);
            if (Double.isNaN(wave)) continue;
            Vec3 way = Hazards.waveWay(seed, i);
            for (ServerPlayer player : fighters) {
                Vec3 from = player.position().subtract(middle);
                if (Math.abs(from.x * way.x + from.z * way.z - wave) > Hazards.WAVE_HALF) continue;
                if (Hazards.intoLane(seed, i, from.x * way.z + from.z * way.x) < Hazards.LANE) continue;
                hurtAndThrow(player, WAVE_DAMAGE, way.scale(1.2).add(0.0, 0.4, 0.0));
            }
        }
    }

    private void blight(List<ServerPlayer> fighters, int t, long now) {
        if (t % Hazards.PATCH_EVERY == 0 && t / Hazards.PATCH_EVERY < Hazards.PATCHES) {
            for (ServerPlayer player : fighters) {
                mark(ground(player.position(), 1.0, 12.0), Hazards.PATCH_RADIUS, now + Hazards.PATCH_SIGHT, strikes + time);
                sound(player.position(), SoundEvents.SCULK_BLOCK_SPREAD, 1.5F, 0.5F);
            }
        }
        if (t % 10 != 0) return;
        for (ServerPlayer player : fighters) {
            if (inCircle(player, now)) hurt(player, ROT_DAMAGE);
        }
    }

    private void inferno(List<ServerPlayer> fighters, int t) {
        int pulse = t / Hazards.PULSE_EVERY, into = t % Hazards.PULSE_EVERY;
        if (into < Hazards.PULSE_SIGHT || into >= Hazards.PULSE_SIGHT + Hazards.PULSE_BURN) return;
        for (ServerPlayer player : fighters) {
            if (into == Hazards.PULSE_SIGHT) sound(player.position(), SoundEvents.BLAZE_SHOOT, 1.5F, 0.6F);
            if (Hazards.burns(pulse, player.getX() - middle.x, player.getZ() - middle.z)) hurt(player, BURN_DAMAGE);
        }
    }

    private void shockwave(List<ServerPlayer> fighters, int t) {
        if (t % Hazards.RING_EVERY == 0 && t / Hazards.RING_EVERY < Hazards.RINGS) {
            sound(middle, SoundEvents.MACE_SMASH_GROUND_HEAVY, 4.0F, 0.6F);
        }
        for (int i = 0; i < Hazards.RINGS; i++) {
            double ring = Hazards.ring(i, t);
            if (ring < 0.0) continue;
            for (ServerPlayer player : fighters) {
                Vec3 from = player.position().subtract(middle).multiply(1.0, 0.0, 1.0);
                if (Math.abs(from.length() - ring) > Hazards.RING_HALF || !low(player)) continue;
                hurtAndThrow(player, RING_DAMAGE, from.normalize().scale(0.6).add(0.0, 0.8, 0.0));
            }
        }
    }

    private void fallout(List<ServerPlayer> fighters, int t, long now) {
        int round = Hazards.ROUND_SIGHT + Hazards.ROUND_POISON;
        if (t % round == 0) {
            circles.clear();
            long from = now + Hazards.ROUND_SIGHT;
            for (ServerPlayer player : fighters) {
                mark(shelter(player), Hazards.CIRCLE_RADIUS, from, from + Hazards.ROUND_POISON);
                sound(player.position(), SoundEvents.BEACON_ACTIVATE, 1.0F, 1.6F);
            }
        }
        int poison = t % round - Hazards.ROUND_SIGHT;
        if (poison < 0 || poison % 10 != 0) return;
        for (ServerPlayer player : fighters) {
            if (poison == 0) sound(player.position(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.5F, 0.5F);
            if (!inCircle(player, now)) hurt(player, POISON_DAMAGE);
        }
    }

    private void tempest(List<ServerPlayer> fighters, int t, long now) {
        if (t % Hazards.MARK_EVERY == 0 && t + Hazards.MARK_SIGHT < time) {
            long from = now + Hazards.MARK_SIGHT;
            for (ServerPlayer player : fighters) {
                mark(ground(player.position(), 1.0, 12.0), Hazards.MARK_RADIUS, from, from + 1);
                sound(player.position(), SoundEvents.TRIDENT_RETURN, 1.5F, 0.6F);
            }
            for (int i = fighters.size(); i < LEAST_MARKS && !fighters.isEmpty(); i++) {
                Vec3 near = fighters.get(entropy.getRandom().nextInt(fighters.size())).position()
                        .add(entropy.getRandom().nextDouble() * 12.0 - 6.0, 0.0, entropy.getRandom().nextDouble() * 12.0 - 6.0);
                mark(ground(near, 3.0, 12.0), Hazards.MARK_RADIUS, from, from + 1);
            }
        }
        for (Circle circle : circles) {
            if (circle.from != now) continue;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                // For show: it sets nothing alight and hurts nobody itself.
                bolt.snapTo(circle.at);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        for (ServerPlayer player : fighters) {
            if (inCircle(player, now)) hurt(player, BOLT_DAMAGE);
        }
    }

    private void siphon(List<ServerPlayer> fighters, int t) {
        if (t % 40 == 0) sound(entropy.position().add(0.0, 5.0, 0.0), SoundEvents.WARDEN_HEARTBEAT, 4.0F, 0.6F);
        if (t < 20 || t % 10 != 0) return;
        for (ServerPlayer player : fighters) {
            if (player.distanceToSqr(entropy) < Hazards.SIPHON_RANGE * Hazards.SIPHON_RANGE && entropy.hasLineOfSight(player)) hurt(player, DRINK_DAMAGE);
        }
    }

    private void blackout(List<ServerPlayer> fighters, int t) {
        if (t < Hazards.ARM_SIGHT) return;
        if (t % 20 == 0) sound(middle, SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 0.5F);
        for (ServerPlayer player : fighters) {
            Vec3 from = player.position().subtract(middle);
            for (int i = 0; i < Hazards.ARMS; i++) {
                Vec3 arm = Hazards.arm(seed, i, t);
                double along = from.x * arm.x + from.z * arm.z;
                if (along < Hazards.ARM_FROM || along > Hazards.REACH || Math.abs(from.x * arm.z - from.z * arm.x) > Hazards.ARM_HALF) continue;
                if (low(player)) hurt(player, ARM_DAMAGE);
            }
        }
    }

    // --- Circles

    private void mark(Vec3 at, double radius, long from, long until) {
        circles.add(new Circle(at, radius, from, until));
        send(new FoldNet.HazardCircle(at, (float) radius, level.getGameTime(), from, until));
    }

    /** Whether {@code player} is in a circle that's live. */
    private boolean inCircle(ServerPlayer player, long now) {
        for (Circle circle : circles) {
            if (now >= circle.from && now < circle.until && circle.holds(player)) return true;
        }
        return false;
    }

    /** The ground under {@code at}, looking from {@code up} blocks over it to {@code down} under it; {@code at} if there's none. */
    private Vec3 ground(Vec3 at, double up, double down) {
        BlockHitResult hit = level.clip(new ClipContext(at.add(0.0, up, 0.0), at.subtract(0.0, down, 0.0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, entropy));
        return hit.getType() == HitResult.Type.MISS || hit.isInside() ? at : hit.getLocation();
    }

    /** Somewhere open, a short run from {@code player}, for one of the Fallout's circles; where they stand if there's nowhere. */
    private Vec3 shelter(ServerPlayer player) {
        FoldArena arena = FoldArena.in(level);
        boolean inside = arena != null && arena.owns(entropy);
        Vec3 stand = ground(player.position(), 1.0, 40.0);
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = entropy.getRandom().nextDouble() * Math.PI * 2.0, away = 7.0 + entropy.getRandom().nextDouble() * 5.0;
            Vec3 spot = new Vec3(stand.x + Math.cos(angle) * away, inside ? FoldArena.middle().y : stand.y, stand.z + Math.sin(angle) * away);
            if (inside && FoldArena.roomAt(spot) < 5.0) continue;
            spot = ground(spot, 3.0, 6.0);
            AABB room = new AABB(spot.x - 1.5, spot.y + 0.1, spot.z - 1.5, spot.x + 1.5, spot.y + 2.0, spot.z + 1.5);
            if (level.noCollision(room) && !level.noCollision(room.move(0.0, -1.0, 0.0))) return spot;
        }
        return stand;
    }
}
