package dev.eternalblade.fold;

import dev.eternalblade.entropy.Entropy;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The finishing move, as the server plays it and every player's game draws it, from the same numbers: when the Blade
 * brings Entropy's body to nothing, the player who struck the blow leaps above its head, drives the Blade down into its
 * chest, rides it as it topples backwards onto the arena floor, and jumps clear as it comes apart.
 *
 * <p>Ticks count from the blow (Entropy's {@code deathTime}, and the game time since it on clients). Positions are worked
 * out from where Entropy stands ({@code at}, its feet), the way it faces ({@code yaw}, turned to the hero when it falls)
 * and where the hero was ({@code start}). Entropy topples about its heels, a little behind its feet, so it lands on its
 * back rather than sinking into the floor.
 */
public final class Finisher {
    /** The hero reaches the top of the leap, above Entropy's head. */
    public static final int LEAP = 16;
    /** The hero hangs there, the Blade raised, then drives it down. */
    public static final int HANG = 26;
    /** The Blade goes into Entropy's chest. */
    public static final int STRIKE = 31;
    /** Entropy topples, slowly and then fast, and hits the floor. */
    public static final int FALL_START = 34, FALL_END = 52;
    /** It settles on the floor after the blow of landing. */
    public static final int SETTLE = 58;
    /** The hero pulls the Blade out and jumps clear, landing in front of Entropy's feet. */
    public static final int DISMOUNT = 60, LANDED = 72;
    /** Entropy comes apart and fades away. */
    public static final int DISSOLVE = 72, GONE = 128;
    /** The camera comes back to the players. */
    public static final int END = 140;

    /** How far back it topples, in degrees: not quite flat, lying on its arm and stones. */
    public static final float FALL_DEGREES = 86.0F;
    /** How far behind its feet it pivots, in blocks: about its heels. */
    public static final double PIVOT_BACK = 0.75;
    /** Where the crack in its chest is, from its feet: ahead and up, in blocks (Entropy.CHEST on the model). */
    public static final double CHEST_AHEAD = -Entropy.CHEST.z / 16.0 * Entropy.SCALE,
            CHEST_UP = -(Entropy.CHEST.y / 16.0 - 1.501) * Entropy.SCALE;
    /**
     * Where the hero is while the Blade is in its chest, on its body: in front of the crack and below it as it stands,
     * and a little further down its body as they ride it over, leaning onto the hilt.
     */
    private static final double GRIP_AHEAD = CHEST_AHEAD + 0.7, GRIP_UP = CHEST_UP - 1.4, RIDE_UP = CHEST_UP - 2.0;
    /** How far the hero leans forward onto the hilt as they ride it down, from 0 (upright) to 1 (flat). */
    public static final float LEAN = 0.78F;
    /** The top of the leap, above its head. */
    private static final double APEX_AHEAD = 1.6, APEX_UP = 10.8;
    /** Where the hero lands, in front of its feet. */
    private static final double LANDING_AHEAD = 3.4;

    private Finisher() {}

    /** The way Entropy faces, along the ground, for a body turned to {@code yaw}. */
    public static Vec3 forward(float yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
    }

    /** The yaw that faces along {@code direction} on the ground. */
    public static float yawOf(Vec3 direction) {
        return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
    }

    /** How far Entropy has toppled backwards {@code t} ticks after the blow, in degrees. */
    public static float fallDegrees(float t) {
        if (t < STRIKE) return 0.0F;
        // The blow rocks it back a little; then it goes over, slowly and then fast, and bounces once on the floor.
        float rock = 5.0F * smooth(progress(t, STRIKE, STRIKE + 3));
        if (t < FALL_START) return rock;
        if (t < FALL_END) {
            float p = progress(t, FALL_START, FALL_END);
            return rock + (FALL_DEGREES - rock) * p * p;
        }
        float q = progress(t, FALL_END, SETTLE);
        return FALL_DEGREES - 6.0F * Mth.sin(q * Mth.PI) * (1.0F - q);
    }

    /**
     * Where a point on Entropy's body is {@code t} ticks after the blow: {@code ahead} and {@code up} from its feet as it
     * stood, carried round as it topples backwards about its heels.
     */
    public static Vec3 onBody(Vec3 at, float yaw, double ahead, double up, float t) {
        Vec3 f = forward(yaw);
        double a = Math.toRadians(fallDegrees(t)), cos = Math.cos(a), sin = Math.sin(a);
        double fromHeel = ahead + PIVOT_BACK;
        double nowAhead = fromHeel * cos - up * sin - PIVOT_BACK, nowUp = fromHeel * sin + up * cos;
        return at.add(f.scale(nowAhead)).add(0.0, nowUp, 0.0);
    }

    /** Where the crack in its chest is {@code t} ticks after the blow, where the Blade goes in. */
    public static Vec3 chest(Vec3 at, float yaw, float t) {
        return onBody(at, yaw, CHEST_AHEAD, CHEST_UP, t);
    }

    /** Where the hero lands, in front of Entropy's feet. */
    public static Vec3 landing(Vec3 at, float yaw) {
        return at.add(forward(yaw).scale(LANDING_AHEAD));
    }

    /** Where the hero is (their feet) {@code t} ticks after the blow, having started at {@code start}. */
    public static Vec3 heroAt(Vec3 start, Vec3 at, float yaw, float t) {
        Vec3 f = forward(yaw);
        Vec3 apex = at.add(f.scale(APEX_AHEAD)).add(0.0, APEX_UP, 0.0);
        if (t < LEAP) {
            // A leap: quick off the ground and slowing to the top, curving up over the straight line.
            float u = easeOut(progress(t, 0, LEAP));
            Vec3 line = start.lerp(apex, u);
            return line.add(0.0, 3.0 * Mth.sin(u * Mth.PI), 0.0);
        }
        if (t < HANG) return apex.add(0.0, 0.4 * smooth(progress(t, LEAP, HANG)), 0.0);
        Vec3 grip = onBody(at, yaw, GRIP_AHEAD, GRIP_UP, 0.0F);
        if (t < STRIKE) {
            float u = progress(t, HANG, STRIKE);
            return apex.add(0.0, 0.4, 0.0).lerp(grip, u * u);
        }
        if (t < DISMOUNT) return onBody(at, yaw, GRIP_AHEAD, gripUp(t), t);
        Vec3 off = onBody(at, yaw, GRIP_AHEAD, RIDE_UP, DISMOUNT);
        Vec3 land = landing(at, yaw);
        if (t < LANDED) {
            float u = progress(t, DISMOUNT, LANDED);
            return off.lerp(land, smooth(u)).add(0.0, 2.5 * Mth.sin(u * Mth.PI), 0.0);
        }
        return land;
    }

    private static double gripUp(float t) {
        return Mth.lerp(smooth(progress(t, FALL_START, FALL_END)), GRIP_UP, RIDE_UP);
    }

    /** How far the hero leans onto the hilt {@code t} ticks after the blow, riding Entropy over: 0 to {@link #LEAN}. */
    public static float heroLean(float t) {
        if (t < FALL_START || t >= LANDED) return 0.0F;
        if (t < DISMOUNT) return LEAN * smooth(progress(t, FALL_START, FALL_END));
        return LEAN * (1.0F - smooth(progress(t, DISMOUNT, DISMOUNT + 5)));
    }

    /** How far the hero looks down {@code t} ticks after the blow, in degrees. */
    public static float heroPitch(float t) {
        if (t < LEAP) return Mth.lerp(progress(t, 0, LEAP), 0.0F, 45.0F);
        if (t < STRIKE) return Mth.lerp(progress(t, HANG, STRIKE), 45.0F, 70.0F);
        if (t < DISMOUNT) return 60.0F;
        return Mth.lerp(progress(t, DISMOUNT, LANDED), 60.0F, 15.0F);
    }

    /** How far through coming apart Entropy is {@code t} ticks after the blow, from 0 to 1. */
    public static float dissolve(float t) {
        return progress(t, DISSOLVE, GONE);
    }

    public static float progress(float t, float from, float to) {
        return Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
    }

    public static float smooth(float k) {
        return k * k * (3.0F - 2.0F * k);
    }

    private static float easeOut(float k) {
        return 1.0F - (1.0F - k) * (1.0F - k);
    }
}
