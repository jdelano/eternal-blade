package dev.eternalblade.entropy;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Where the dangers of Entropy's great attacks are, tick by tick. The server hits players by it ({@link GreatAttack}) and
 * their games draw it ({@code client.fold.HazardClient}), each working it out from the same few numbers: the weapon, the
 * middle it spreads from, a seed, and the ticks since it struck. The dangers that follow players about (the Tempest's
 * marks, the Blight's patches, the Fallout's circles) are circles the server sends one by one instead.
 */
public final class Hazards {
    /** How far from the middle the rings and arms reach: past the corners of the Fold's arena. */
    public static final double REACH = 56.0;
    /** Feet this far over the ground are clear of a ring or an arm. */
    public static final double CLEAR = 0.45;

    /** The Shockwave's rings: how many, ticks between them, blocks a tick, and half as wide as they are. */
    public static final int RINGS = 4, RING_EVERY = 28;
    public static final double RING_SPEED = 0.65, RING_HALF = 0.8;

    /** The Flood's waves: how many, ticks between them, and ticks the lanes through one show before it sets off. */
    public static final int WAVES = 2, WAVE_EVERY = 65, WAVE_SIGHT = 30;
    /** Blocks from the middle to where a wave starts and ends, blocks a tick, and half as thick as it is. */
    public static final double WAVE_REACH = 42.0, WAVE_SPEED = 1.1, WAVE_HALF = 1.1;
    /** A lane as wide as the second, every so many blocks across the wave. */
    public static final double LANE_EVERY = 20.0, LANE = 7.0;

    /** The Inferno's squares: how wide, how many times they burn, ticks from one time to the next, ticks marked, ticks alight. */
    public static final int CELL = 6, PULSES = 4, PULSE_EVERY = 40, PULSE_SIGHT = 28, PULSE_BURN = 8;

    /** The Blackout's arms: how many, ticks they show before they turn, and radians a tick. */
    public static final int ARMS = 4, ARM_SIGHT = 25;
    public static final double ARM_TURN = 0.03, ARM_HALF = 0.9, ARM_FROM = 3.0;

    /** The Tempest's marks: ticks between them, ticks from mark to lightning, and how wide. */
    public static final int MARK_EVERY = 24, MARK_SIGHT = 22;
    public static final double MARK_RADIUS = 2.5;

    /** The Blight's patches: ticks between them, how many times, ticks before one bites, and how wide. */
    public static final int PATCH_EVERY = 30, PATCHES = 5, PATCH_SIGHT = 20;
    public static final double PATCH_RADIUS = 3.5;

    /** The Fallout's rounds: how many, ticks to reach a circle, ticks the air is poison, and how wide the circles are. */
    public static final int ROUNDS = 2, ROUND_SIGHT = 50, ROUND_POISON = 35;
    public static final double CIRCLE_RADIUS = 4.0;

    /** The Siphon reaches anyone this near Entropy that it can see. */
    public static final double SIPHON_RANGE = 18.0;

    private Hazards() {}

    /** Ticks a weapon's danger lasts, from its strike. */
    public static int time(EntropyWeapon weapon) {
        return switch (weapon) {
            case FLOOD -> (WAVES - 1) * WAVE_EVERY + WAVE_SIGHT + Mth.ceil(2 * WAVE_REACH / WAVE_SPEED);
            case BLIGHT -> 170;
            case INFERNO -> PULSES * PULSE_EVERY;
            case SHOCKWAVE -> (RINGS - 1) * RING_EVERY + Mth.ceil(REACH / RING_SPEED);
            case FALLOUT -> ROUNDS * (ROUND_SIGHT + ROUND_POISON);
            case TEMPEST, SIPHON -> 160;
            case BLACKOUT -> 170;
            // Nothing dodges the Verdict: it strikes, and lets go.
            case VERDICT -> 20;
        };
    }

    /** How far out ring {@code i} is; -1 while there's none. */
    public static double ring(int i, double t) {
        double r = (t - i * RING_EVERY) * RING_SPEED;
        return r < 0.0 || r > REACH ? -1.0 : r;
    }

    /** The way wave {@code i} goes: along one of the arena's sides, the next at right angles to the one before. */
    public static Vec3 waveWay(int seed, int i) {
        return switch ((seed + i) & 3) {
            case 0 -> new Vec3(1.0, 0.0, 0.0);
            case 1 -> new Vec3(0.0, 0.0, 1.0);
            case 2 -> new Vec3(-1.0, 0.0, 0.0);
            default -> new Vec3(0.0, 0.0, -1.0);
        };
    }

    /** How far along its way wave {@code i} is, from the middle; NaN before it sets off and once it's gone. */
    public static double wave(int i, double t) {
        double since = t - i * WAVE_EVERY - WAVE_SIGHT;
        double at = -WAVE_REACH + since * WAVE_SPEED;
        return since < 0.0 || at > WAVE_REACH ? Double.NaN : at;
    }

    /** Whether the lanes through wave {@code i} show: from a little before it sets off until it's gone. */
    public static boolean lanesShow(int i, double t) {
        double since = t - i * WAVE_EVERY;
        return since >= 0.0 && since < WAVE_SIGHT + 2 * WAVE_REACH / WAVE_SPEED;
    }

    /** Blocks across wave {@code i} from its nearest lane's near edge: less than {@link #LANE} is inside the lane. */
    public static double intoLane(int seed, int i, double across) {
        double shift = (seed >>> 2 + i * 5 & 31) * LANE_EVERY / 32.0;
        return Mth.positiveModulo(across + shift, LANE_EVERY);
    }

    /** Whether the square at (x, z) from the middle is one that burns the {@code pulse}th time: every other one, turn about. */
    public static boolean burns(int pulse, double x, double z) {
        return (Mth.floor(x / CELL) + Mth.floor(z / CELL) + pulse & 1) == 0;
    }

    /** The way arm {@code i} points. */
    public static Vec3 arm(int seed, int i, double t) {
        double turned = Math.max(0.0, t - ARM_SIGHT) * ARM_TURN * ((seed & 1) == 0 ? 1.0 : -1.0);
        double angle = (seed >>> 1 & 255) / 256.0 * Math.PI * 2.0 + i * Math.PI * 2.0 / ARMS + turned;
        return new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
    }
}
