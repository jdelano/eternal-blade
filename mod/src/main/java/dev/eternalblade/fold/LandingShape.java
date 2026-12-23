package dev.eternalblade.fold;

import java.util.Random;

/**
 * The shape of the Outer Fold's landing, block by block: the arena seen from outside, an eight-sided hull of cut stone
 * sealed with a band of Eternium, domed over and tapering to a point underneath; Ada's lock in its south face; and an
 * island in front of that, where players arrive, with the start of a road that breaks off over the void.
 *
 * <p>The hull stands where the arena does in the Fold (x and z 0 to 79) and is only a shell. {@link OuterLanding} puts
 * it in the world. This has nothing of the game's in it, so it can be drawn and looked at without it.
 */
final class LandingShape {
    enum Part { STONE, BRICKS, RIFT, FRAME, FIELD }

    interface Sink {
        void set(int x, int y, int z, Part part);
    }

    /** The landing's top layer. */
    static final int FLOOR = 100;
    /** The hull's middle (the arena's), its wall's half width, and the heights of its wall's top, its dome's and its point. */
    private static final double MIDDLE = 39.5;
    private static final int WALL = 35, WALL_TOP = FLOOR + 38, DOME = 22, DEEP = 46;
    /** The band of Eternium that seals it, over the floor. */
    private static final int SEAL = 22;
    /** Ada's lock: its frame's plane and left edge, as in the arena. */
    static final int LOCK_Z = 77, LOCK_X = 38;
    /** The island in front: its middle, and its half widths. */
    private static final int ISLAND_X = 40, ISLAND_Z = 93, ISLAND_RX = 21, ISLAND_RZ = 17;

    private LandingShape() {}

    static void draw(Sink sink) {
        Random random = new Random(0x0F01DL);
        hull(sink);
        island(sink, random);
        plaza(sink, random);
        lock(sink);
        road(sink, random);
    }

    // --- The hull

    private static double half(int y) {
        if (y > WALL_TOP) {
            double up = (y - WALL_TOP) / (double) DOME;
            return up >= 1.0 ? -1.0 : (WALL - 2) * Math.sqrt(1.0 - up * up);
        }
        if (y >= FLOOR - 1) return WALL + (y < FLOOR + 3 || y >= WALL_TOP - 1 ? 1 : 0);
        double down = (FLOOR - 1 - y) / (double) DEEP;
        return down >= 1.0 ? -1.0 : (WALL + 1) * Math.pow(1.0 - down, 0.62);
    }

    /** How far out (x, z) is from the middle, to an eight-sided wall. */
    private static double out(double dx, double dz) {
        return Math.max(Math.max(Math.abs(dx), Math.abs(dz)), (Math.abs(dx) + Math.abs(dz)) * 0.7071);
    }

    /** How far along its face of the wall (x, z) is from the face's middle. */
    private static int along(double dx, double dz) {
        double ax = Math.abs(dx), az = Math.abs(dz);
        if ((ax + az) * 0.7071 > Math.max(ax, az)) return (int) Math.round((ax - az) * 0.7071);
        return (int) Math.floor(ax > az ? dz : dx);
    }

    /** A pilaster stands out from the wall every nine blocks, three wide. */
    private static boolean pilaster(int along) {
        int at = Math.floorMod(along, 9);
        return at >= 3 && at <= 5;
    }

    private static boolean inside(int x, int y, int z) {
        double dx = x - MIDDLE, dz = z - MIDDLE, out = out(dx, dz), half = half(y);
        return out <= half || y >= FLOOR && y <= WALL_TOP && out <= half + 1 && pilaster(along(dx, dz));
    }

    private static void hull(Sink sink) {
        for (int y = FLOOR - DEEP; y <= WALL_TOP + DOME; y++) {
            for (int x = 0; x < 80; x++) {
                for (int z = 0; z < 80; z++) {
                    if (inside(x, y, z) && shell(x, y, z)) sink.set(x, y, z, hullPart(x, y, z));
                }
            }
        }
    }

    /** Whether it's in the hull's outer two blocks. */
    private static boolean shell(int x, int y, int z) {
        for (int d = 1; d <= 2; d++) {
            if (!inside(x + d, y, z) || !inside(x - d, y, z) || !inside(x, y, z + d) || !inside(x, y, z - d)
                    || !inside(x, y + d, z) || !inside(x, y - d, z)) return true;
        }
        return false;
    }

    private static Part hullPart(int x, int y, int z) {
        double dx = x - MIDDLE, dz = z - MIDDLE;
        int along = along(dx, dz), up = y - FLOOR;
        if (up < 0) {
            // Bare stone under the floor, a few glowing veins running down it.
            double vein = Math.sin(x * 0.19 + y * 0.11) + Math.sin(z * 0.17 - y * 0.13) + 0.5 * Math.sin((x - z) * 0.31);
            return Math.abs(vein) < 0.05 ? Part.RIFT : Part.STONE;
        }
        boolean rib = Math.floorMod(along, 9) == 4;
        if (y > WALL_TOP) return rib && (y - WALL_TOP) % 4 != 0 ? Part.RIFT : (y - WALL_TOP) % 6 == 0 ? Part.STONE : Part.BRICKS;
        if (Math.abs(up - SEAL) <= 1) return up == SEAL && !pilaster(along) ? Part.RIFT : Part.FRAME;
        if (rib && (up % 12 == 8 || up % 12 == 9)) return Part.RIFT;
        return !pilaster(along) && up % 6 == 5 ? Part.STONE : Part.BRICKS;
    }

    // --- The landing

    private static void island(Sink sink, Random random) {
        int depth = 26;
        for (int d = 0; d <= depth; d++) {
            double share = Math.pow(1.0 - d / (double) (depth + 1), 0.7);
            for (int x = ISLAND_X - ISLAND_RX - 2; x <= ISLAND_X + ISLAND_RX + 2; x++) {
                for (int z = ISLAND_Z - ISLAND_RZ - 2; z <= ISLAND_Z + ISLAND_RZ + 2; z++) {
                    if (inside(x, FLOOR - d, z)) continue;
                    double wobble = Math.sin(x * 0.9 + d) * 0.03 + Math.cos(z * 0.8 - d * 0.7) * 0.03;
                    if (Math.hypot((x - ISLAND_X) / (double) ISLAND_RX, (z - ISLAND_Z) / (double) ISLAND_RZ) > share + wobble) continue;
                    sink.set(x, FLOOR - d, z, d == 0 && random.nextInt(26) == 0 ? Part.RIFT : Part.STONE);
                }
            }
        }
    }

    /** The paved way from the lock, the ring in the island's middle, and the pillars round it. */
    private static void plaza(Sink sink, Random random) {
        for (int z = LOCK_Z; z <= ISLAND_Z + ISLAND_RZ; z++) {
            for (int x = ISLAND_X - 2; x <= ISLAND_X + 2; x++) sink.set(x, FLOOR, z, x == ISLAND_X && z % 4 == 0 ? Part.RIFT : Part.BRICKS);
        }
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 6.0 && r <= 7.4) sink.set(ISLAND_X + dx, FLOOR, ISLAND_Z + dz, Part.BRICKS);
                else if (r <= 1.5) sink.set(ISLAND_X + dx, FLOOR, ISLAND_Z + dz, Part.RIFT);
            }
        }
        int[] heights = {7, 4, 6, 2, 3, 7, 3, 5};
        for (int i = 0; i < heights.length; i++) {
            double angle = Math.PI / 8 + i * Math.PI / 4;
            int x = ISLAND_X + (int) Math.round(Math.cos(angle) * 12), z = ISLAND_Z + (int) Math.round(Math.sin(angle) * 11);
            for (int y = 1; y <= heights[i]; y++) sink.set(x, FLOOR + y, z, Part.BRICKS);
            if (heights[i] >= 6) sink.set(x, FLOOR + heights[i] + 1, z, Part.RIFT);
            else if (random.nextBoolean()) sink.set(x + 1, FLOOR + 1, z, Part.BRICKS);
        }
    }

    /** The lock's frame, five by five like the Gate's, its foot set into the floor, and the wall behind it. */
    private static void lock(Sink sink) {
        for (int x = LOCK_X - 3; x <= LOCK_X + 7; x++) {
            for (int y = FLOOR; y <= FLOOR + 8; y++) sink.set(x, y, LOCK_Z - 1, Part.BRICKS);
        }
        for (int dx = 0; dx < 5; dx++) {
            for (int dy = 0; dy < 5; dy++) {
                boolean edge = dx == 0 || dx == 4 || dy == 0 || dy == 4;
                sink.set(LOCK_X + dx, FLOOR + dy, LOCK_Z, edge ? Part.FRAME : Part.FIELD);
            }
        }
        for (int x : new int[] {LOCK_X - 2, LOCK_X + 6}) {
            for (int y = FLOOR; y <= FLOOR + 6; y++) sink.set(x, y, LOCK_Z, Part.BRICKS);
            sink.set(x, FLOOR + 7, LOCK_Z, Part.RIFT);
        }
        sink.set(LOCK_X + 2, FLOOR + 6, LOCK_Z - 1, Part.RIFT);
    }

    /** The road going on from the island's far side: more of it is missing the farther it goes. */
    private static void road(Sink sink, Random random) {
        int from = ISLAND_Z + ISLAND_RZ + 1, length = 17;
        for (int i = 0; i < length; i++) {
            for (int x = ISLAND_X - 2; x <= ISLAND_X + 2; x++) {
                boolean edge = Math.abs(x - ISLAND_X) == 2;
                if (random.nextInt(length + 3) < i + (edge ? 3 : 0)) continue;
                sink.set(x, FLOOR, from + i, x == ISLAND_X && (from + i) % 4 == 0 ? Part.RIFT : Part.BRICKS);
                if (edge && i < 10 && i % 5 == 2) sink.set(x, FLOOR + 1, from + i, Part.BRICKS);
            }
        }
    }
}
