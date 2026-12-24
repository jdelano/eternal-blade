package dev.eternalblade.client.fold;

import dev.eternalblade.entropy.EntropyWeapon;
import dev.eternalblade.entropy.Hazards;
import dev.eternalblade.fold.FoldNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the dangers of Entropy's great attacks ({@code entropy.GreatAttack}) on a player's game, from the same numbers the
 * server hits by ({@link Hazards}). The colors mean the same in all of them: red is about to hurt, pale light is safe,
 * and the weapon's own color is the harm itself. The marks go through the particle setting, since they're what a player
 * dodges by, and each lasts only a few ticks, so what moves is drawn where it is.
 *
 * <p>Everything along the ground is drawn at the height of the ground under this player, and only near them.
 */
final class HazardClient {
    private static final DustParticleOptions DANGER = new DustParticleOptions(0xFF2A1E, 1.4F), SAFE = new DustParticleOptions(0xC8F4FF, 1.3F);
    /** How far off things are drawn. */
    private static final double NEAR = 30.0;
    private static FoldNet.@Nullable Hazard hazard;
    private static @Nullable ClientLevel level;
    private static final List<FoldNet.HazardCircle> CIRCLES = new ArrayList<>();
    private static double floor;

    private HazardClient() {}

    static void start(FoldNet.Hazard started) {
        hazard = started.weapon() < 0 || started.weapon() >= EntropyWeapon.values().length ? null : started;
        level = Minecraft.getInstance().level;
        CIRCLES.clear();
    }

    static void circle(FoldNet.HazardCircle circle) {
        if (hazard != null) CIRCLES.add(circle);
    }

    /** Whether one is under way: the weapon's cloud thins, so the marks can be seen. */
    static boolean active() {
        return hazard != null;
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        FoldNet.Hazard now = hazard;
        LocalPlayer player = mc.player;
        if (now == null || player == null || mc.isPaused()) return;
        ClientLevel here = mc.level;
        EntropyWeapon weapon = EntropyWeapon.values()[now.weapon()];
        if (here == null || here != level || here.getGameTime() - now.start() > Hazards.time(weapon)) {
            hazard = null;
            CIRCLES.clear();
            return;
        }
        BlockHitResult hit = here.clip(new ClipContext(player.position().add(0.0, 0.1, 0.0), player.position().subtract(0.0, 40.0, 0.0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) floor = hit.getLocation().y;
        long time = here.getGameTime();
        int t = (int) Math.max(0, time - now.start());
        Vec3 me = player.position();
        RandomSource random = here.getRandom();
        DustParticleOptions own = new DustParticleOptions(weapon.color(), 1.8F);
        switch (weapon) {
            case SHOCKWAVE -> rings(now, me, own, t);
            case FLOOD -> waves(now, me, own, t, random);
            case INFERNO -> squares(now, me, t, random);
            case BLACKOUT -> arms(now, me, own, t);
            case SIPHON -> siphon(here, now, me, own, t);
            default -> {
            }
        }
        CIRCLES.removeIf(circle -> time > circle.until());
        for (FoldNet.HazardCircle circle : CIRCLES) circle(weapon, circle, me, own, time, random);
    }

    private static void rings(FoldNet.Hazard now, Vec3 me, ParticleOptions own, int t) {
        for (int i = 0; i < Hazards.RINGS; i++) {
            double ring = Hazards.ring(i, t);
            if (ring < 1.0) continue;
            int points = Mth.ceil(ring * Math.PI * 2.0 / 0.7);
            for (int p = 0; p < points; p++) {
                double angle = p * Math.PI * 2.0 / points;
                double x = now.middle().x + Math.cos(angle) * ring, z = now.middle().z + Math.sin(angle) * ring;
                if (!near(me, x, z)) continue;
                mote(p % 2 == 0 ? DANGER : own, x, floor + 0.15, z, 3);
                if (p % 4 == 0) mote(ParticleTypes.CLOUD, x, floor + 0.35, z, 4);
            }
        }
    }

    private static void waves(FoldNet.Hazard now, Vec3 me, ParticleOptions own, int t, RandomSource random) {
        for (int i = 0; i < Hazards.WAVES; i++) {
            if (!Hazards.lanesShow(i, t)) continue;
            Vec3 way = Hazards.waveWay(now.seed(), i);
            // Where this player is, along the wave's way and across it.
            double mine = (me.x - now.middle().x) * way.x + (me.z - now.middle().z) * way.z;
            double across = (me.x - now.middle().x) * way.z + (me.z - now.middle().z) * way.x;
            double wave = Hazards.wave(i, t);
            if (!Double.isNaN(wave) && wave > mine + 6.0) continue;
            // The lanes' edges, out to twenty blocks either side.
            double into = Hazards.intoLane(now.seed(), i, across);
            for (int lane = -1; lane <= 1; lane++) {
                double edge = across - into + lane * Hazards.LANE_EVERY;
                for (double side : new double[] {edge, edge + Hazards.LANE}) {
                    if (Math.abs(side - across) > 20.0) continue;
                    for (double along = Math.floor(mine) - 15.0 + (t & 1); along <= mine + 15.0; along += 2.0) {
                        flat(now, way, along, side, SAFE, 0.12, 3);
                    }
                }
            }
            if (Double.isNaN(wave)) continue;
            for (double a = Math.floor(across - 26.0); a <= across + 26.0; a += 1.0) {
                if (Math.abs(a) > Hazards.WAVE_REACH || Hazards.intoLane(now.seed(), i, a) < Hazards.LANE) continue;
                flat(now, way, wave, a, DANGER, 0.2, 2);
                for (double y = 0.9; y < 4.0; y += 0.9) flat(now, way, wave + (random.nextDouble() - 0.5) * 0.8, a + random.nextDouble() - 0.5, own, y, 3);
                if (random.nextInt(3) == 0) flat(now, way, wave, a, ParticleTypes.SPLASH, 3.0, 8);
            }
        }
    }

    /** A mote on a wave's own grid: so far along its way, so far across. */
    private static void flat(FoldNet.Hazard now, Vec3 way, double along, double across, ParticleOptions options, double up, int life) {
        double x = now.middle().x + way.x * along + way.z * across, z = now.middle().z + way.z * along + way.x * across;
        mote(options, x, floor + up, z, life);
    }

    private static void squares(FoldNet.Hazard now, Vec3 me, int t, RandomSource random) {
        int pulse = t / Hazards.PULSE_EVERY, into = t % Hazards.PULSE_EVERY;
        if (pulse >= Hazards.PULSES) return;
        boolean alight = into >= Hazards.PULSE_SIGHT && into < Hazards.PULSE_SIGHT + Hazards.PULSE_BURN;
        if (into >= Hazards.PULSE_SIGHT + Hazards.PULSE_BURN || !alight && t % 2 != 0) return;
        int cx = Mth.floor((me.x - now.middle().x) / Hazards.CELL), cz = Mth.floor((me.z - now.middle().z) / Hazards.CELL);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double x0 = (cx + dx) * Hazards.CELL, z0 = (cz + dz) * Hazards.CELL;
                if (!Hazards.burns(pulse, x0 + 1.0, z0 + 1.0)) continue;
                x0 += now.middle().x;
                z0 += now.middle().z;
                if (alight) {
                    for (int i = 0; i < 9; i++) {
                        rising(ParticleTypes.FLAME, x0 + random.nextDouble() * Hazards.CELL, floor + 0.1, z0 + random.nextDouble() * Hazards.CELL,
                                0.15 + random.nextDouble() * 0.2);
                    }
                    continue;
                }
                for (double s = 0.3; s < Hazards.CELL; s += 1.1) {
                    mote(DANGER, x0 + s, floor + 0.12, z0 + 0.2, 3);
                    mote(DANGER, x0 + s, floor + 0.12, z0 + Hazards.CELL - 0.2, 3);
                    mote(DANGER, x0 + 0.2, floor + 0.12, z0 + s, 3);
                    mote(DANGER, x0 + Hazards.CELL - 0.2, floor + 0.12, z0 + s, 3);
                }
                rising(ParticleTypes.SMALL_FLAME, x0 + random.nextDouble() * Hazards.CELL, floor + 0.1, z0 + random.nextDouble() * Hazards.CELL, 0.03);
            }
        }
    }

    private static void arms(FoldNet.Hazard now, Vec3 me, ParticleOptions own, int t) {
        boolean turning = t >= Hazards.ARM_SIGHT;
        for (int i = 0; i < Hazards.ARMS; i++) {
            Vec3 arm = Hazards.arm(now.seed(), i, t);
            for (double r = Hazards.ARM_FROM; r < Hazards.REACH; r += turning ? 0.8 : 2.0) {
                double x = now.middle().x + arm.x * r, z = now.middle().z + arm.z * r;
                if (!near(me, x, z)) continue;
                mote(DANGER, x, floor + 0.15, z, 2);
                if (turning) mote(own, x, floor + 0.45, z, 3);
            }
        }
    }

    /** Light drawn out of everyone it can reach, and the edge of its reach on the ground. */
    private static void siphon(ClientLevel here, FoldNet.Hazard now, Vec3 me, ParticleOptions own, int t) {
        Entity entropy = here.getEntity(now.entropy());
        if (!(entropy instanceof LivingEntity giant)) return;
        int points = Mth.ceil(Hazards.SIPHON_RANGE * Math.PI * 2.0 / 1.4);
        for (int p = t & 1; p < points; p += 2) {
            double angle = p * Math.PI * 2.0 / points;
            double x = giant.getX() + Math.cos(angle) * Hazards.SIPHON_RANGE, z = giant.getZ() + Math.sin(angle) * Hazards.SIPHON_RANGE;
            if (near(me, x, z)) mote(DANGER, x, floor + 0.15, z, 3);
        }
        Vec3 chest = giant.position().add(0.0, 5.0, 0.0);
        for (Player player : here.players()) {
            if (player.isSpectator() || player.isCreative() || player.distanceToSqr(giant) > Hazards.SIPHON_RANGE * Hazards.SIPHON_RANGE
                    || !giant.hasLineOfSight(player)) continue;
            Vec3 line = chest.subtract(player.getBoundingBox().getCenter());
            double length = line.length();
            // The motes run up the line, toward its chest.
            for (double d = t % 4 * 0.3; d < length; d += 1.2) {
                Vec3 at = player.getBoundingBox().getCenter().add(line.scale(d / length));
                mote(own, at.x, at.y, at.z, 2);
            }
        }
    }

    /** One of the circles: its edge, a second edge closing in on the middle until it goes live, and what fills it then. */
    private static void circle(EntropyWeapon weapon, FoldNet.HazardCircle circle, Vec3 me, ParticleOptions own, long time, RandomSource random) {
        if (!near(me, circle.at().x, circle.at().z)) return;
        boolean safe = weapon == EntropyWeapon.FALLOUT, live = time >= circle.from();
        DustParticleOptions edge = safe ? SAFE : DANGER;
        edge(circle, circle.radius(), edge, 0.7);
        if (!live) {
            float left = (circle.from() - time) / (float) Math.max(1, circle.from() - circle.start());
            if (left > 0.05F) edge(circle, circle.radius() * left, edge, 0.9);
        } else if (safe) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            rising(ParticleTypes.END_ROD, circle.at().x + Math.cos(angle) * circle.radius(), circle.at().y + 0.2,
                    circle.at().z + Math.sin(angle) * circle.radius(), 0.06);
        } else {
            for (int i = 0; i < 5; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0, r = Math.sqrt(random.nextDouble()) * circle.radius();
                mote(own, circle.at().x + Math.cos(angle) * r, circle.at().y + 0.15 + random.nextDouble() * 0.3, circle.at().z + Math.sin(angle) * r, 8);
            }
        }
    }

    private static void edge(FoldNet.HazardCircle circle, double radius, ParticleOptions options, double gap) {
        int points = Math.max(6, Mth.ceil(radius * Math.PI * 2.0 / gap));
        for (int p = 0; p < points; p++) {
            double angle = p * Math.PI * 2.0 / points;
            mote(options, circle.at().x + Math.cos(angle) * radius, circle.at().y + 0.12, circle.at().z + Math.sin(angle) * radius, 2);
        }
    }

    private static boolean near(Vec3 me, double x, double z) {
        double dx = x - me.x, dz = z - me.z;
        return dx * dx + dz * dz < NEAR * NEAR;
    }

    /** One mote, still, gone in {@code life} ticks. */
    private static void mote(ParticleOptions options, double x, double y, double z, int life) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0.0, 0.0, 0.0);
        if (particle != null) particle.setLifetime(life);
    }

    private static void rising(ParticleOptions options, double x, double y, double z, double speed) {
        Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0.0, speed, 0.0);
    }
}
