package dev.eternalblade.halcyon;

import java.util.List;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The shattered ring of hull circling the Maelstrom's heart: two tilted rings of tumbling fragments, the inner one
 * turning one way and the outer the other, gaps where pieces have broken away. The client draws it (see
 * dev.eternalblade.client.MaelstromHeartRenderer) and {@link MaelstromCollapse} brings it down when the heart is taken,
 * so where each piece is at a given moment is worked out here, once, for both.
 */
public final class MaelstromRing {
    /** The clock the rings turn by, in ticks; each ring makes a whole number of turns in it, so it never jumps. */
    public static final long PERIOD = 72_000L;

    /** One ring: its radius, how many pieces it has room for, its tilt, its speed (degrees a tick) and its pieces' size. */
    public record Ring(float radius, int pieces, float tilt, float speed, float size) {}

    public static final List<Ring> RINGS = List.of(new Ring(13.0f, 56, 18.0f, 0.06f, 1.0f), new Ring(18.5f, 44, -11.0f, -0.035f, 0.7f));

    private MaelstromRing() {}

    /** The time the rings are at, in a level whose game time is gameTime. */
    public static float time(long gameTime, float partialTicks) {
        return gameTime % PERIOD + partialTicks;
    }

    private static int hash(int ring, int piece) {
        return (piece * 73_856_093) ^ (ring * 19_349_663);
    }

    /** Whether this piece has broken away, leaving a gap. */
    public static boolean broken(int ring, int piece) {
        int hash = hash(ring, piece);
        return Math.floorMod(hash, 7) == 0 || Math.floorMod(hash >> 3, 11) == 0;
    }

    /** How big the piece is, as a fraction of a block. */
    public static float size(int ring, int piece) {
        return RINGS.get(ring).size() * (0.55f + 0.45f * Math.floorMod(hash(ring, piece) >> 5, 100) / 100.0f);
    }

    /** Where the piece's middle is at the time, from the middle of the heart. */
    public static Vector3f offset(int ring, int piece, float time) {
        Ring r = RINGS.get(ring);
        return new Vector3f(r.radius(), 0.25f * (Math.floorMod(hash(ring, piece) >> 9, 9) - 4), 0.0f)
                .rotateY(turn(r, piece, time) * Mth.DEG_TO_RAD).rotateZ(r.tilt() * Mth.DEG_TO_RAD);
    }

    /** How the piece is turned at the time, round its middle: carried round the ring, and tumbling as it goes. */
    public static Quaternionf rotation(int ring, int piece, float time) {
        Ring r = RINGS.get(ring);
        return new Quaternionf().rotateZ(r.tilt() * Mth.DEG_TO_RAD).rotateY(turn(r, piece, time) * Mth.DEG_TO_RAD)
                .rotateX((time * 2.0f + piece * 37.0f) * Mth.DEG_TO_RAD).rotateZ(piece * 53.0f * Mth.DEG_TO_RAD);
    }

    /** How far round the ring the piece has come, in degrees. */
    private static float turn(Ring ring, int piece, float time) {
        return time * ring.speed() + piece * 360.0f / ring.pieces();
    }
}
