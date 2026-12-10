package dev.eternalblade.halcyon;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.vault.Canvas;
import dev.eternalblade.vault.VaultKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Builds the Maelstrom's eye: the wreck of the engine that became Entropy. Its hull floats {@link #HOVER} blocks over
 * a scorched crater, a cube of cracked plates with the heart still turning inside it and the shattered ring of the
 * hull circling it (drawn by the client). Below, the crater is strewn with what fell: plates half buried, arcs of the
 * ring standing on end, copper pipes and lightning rods. Ilse's vault is under the crater's floor, its stairs at the
 * middle between two Meridian pillars.
 */
final class MaelstromBuilder {
    static final int CRATER = 26;
    static final int HOVER = 58;
    /** Half the hull's width: it runs from HALF one side of the heart to HALF the other. */
    static final int HALF = 5;

    private final ServerLevel level;
    /** The middle of the crater, on the ground before it was dug. */
    private final BlockPos center;
    private final RandomSource random;

    MaelstromBuilder(ServerLevel level, BlockPos center, RandomSource random) {
        this.level = level;
        this.center = center;
        this.random = random;
    }

    /** The crater floor's middle, where the vault's stairs come up. */
    BlockPos eye() {
        return center.below(depth(0));
    }

    /** Builds it all; returns where the vault's door is, or null if the vault couldn't be built. */
    @Nullable BlockPos build() {
        crater();
        wreckage();
        Direction back = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos door = VaultKind.MAELSTROM.buildAt(level, eye(), back, random);
        BlockState bricks = ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState();
        for (int side = -1; side <= 1; side += 2) {
            BlockPos pillar = eye().relative(back.getClockWise(), side * 4);
            for (int y = 1; y <= 3; y++) set(pillar.above(y), bricks);
            set(pillar.above(4), Blocks.WAXED_OXIDIZED_LIGHTNING_ROD.defaultBlockState());
        }
        hull();
        return door;
    }

    private static int depth(double distance) {
        double t = distance / CRATER;
        return (int) Math.round(5 * (1 - t * t));
    }

    /** A bowl five deep at its middle, its floor scorched, everything on it blown away. */
    private void crater() {
        for (int dx = -CRATER - 3; dx <= CRATER + 3; dx++) {
            for (int dz = -CRATER - 3; dz <= CRATER + 3; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > CRATER + 3) continue;
                BlockPos ground = Halcyon.groundAt(level, center.getX() + dx, center.getZ() + dz);
                if (!level.getFluidState(ground).isEmpty()) continue;
                int floor = distance <= CRATER ? Math.min(ground.getY(), center.getY() - depth(distance)) : ground.getY();
                if (Math.abs(ground.getY() - floor) > 12) continue;
                for (int y = floor + 1; y <= ground.getY() + 12; y++) {
                    BlockPos pos = new BlockPos(ground.getX(), y, ground.getZ());
                    if (!level.getBlockState(pos).isAir()) set(pos, Blocks.AIR.defaultBlockState());
                }
                // Scorched most at the middle, thinning out past the rim.
                double burn = 1.0 - distance / (CRATER + 3);
                if (random.nextDouble() < 0.25 + 0.75 * burn) set(ground.atY(floor), scorch(burn));
            }
        }
    }

    private BlockState scorch(double burn) {
        int roll = random.nextInt(100);
        if (roll < 8 * burn) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        if (roll < 30) return Blocks.COARSE_DIRT.defaultBlockState();
        if (roll < 50) return Blocks.GRAVEL.defaultBlockState();
        if (roll < 70) return Blocks.TUFF.defaultBlockState();
        if (roll < 88) return Blocks.BLACKSTONE.defaultBlockState();
        return Blocks.BASALT.defaultBlockState();
    }

    /** What fell from the engine: hull plates, arcs of its ring, pipes, and rods that still draw the lightning. */
    private void wreckage() {
        BlockState hull = ModBlocks.MAELSTROM_HULL.get().defaultBlockState();
        for (int i = 0; i < 14; i++) {
            BlockPos ground = around(6, CRATER + 8);
            int count = 4 + random.nextInt(11);
            for (int k = 0; k < count; k++) {
                set(ground.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1),
                        random.nextInt(10) == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : hull);
            }
        }
        // Arcs of the ring, standing on end where they came down, half buried.
        for (int i = 0; i < 3; i++) {
            BlockPos base = around(10, CRATER).below(2);
            double heading = random.nextDouble() * Math.PI;
            double ax = Math.cos(heading), az = Math.sin(heading);
            int radius = 6 + random.nextInt(3);
            double start = random.nextDouble() * Math.PI * 0.5;
            for (double a = start; a <= start + Math.PI * 0.6; a += 0.08) {
                double u = Math.cos(a) * radius, v = Math.sin(a) * radius;
                set(base.offset((int) Math.round(u * ax), (int) Math.round(v), (int) Math.round(u * az)), hull);
            }
        }
        // Copper columns with their lightning rods, and pipes lying where they fell.
        for (int i = 0; i < 6; i++) {
            BlockPos ground = around(8, CRATER + 4);
            int height = 2 + random.nextInt(5);
            for (int y = 1; y <= height; y++) set(ground.above(y), Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState());
            set(ground.above(height + 1), Blocks.WAXED_OXIDIZED_LIGHTNING_ROD.defaultBlockState());
        }
        for (int i = 0; i < 5; i++) {
            BlockPos start = around(8, CRATER + 6);
            Direction along = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int length = 4 + random.nextInt(6);
            for (int k = 0; k < length; k++) {
                BlockPos at = start.relative(along, k);
                BlockPos ground = Halcyon.groundAt(level, at.getX(), at.getZ());
                if (Math.abs(ground.getY() - start.getY()) > 2 || !level.getFluidState(ground).isEmpty()) break;
                set(ground.above(), Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState());
            }
        }
    }

    /** The ground at a random spot between the two distances from the middle. */
    private BlockPos around(int near, int far) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = near + random.nextDouble() * (far - near);
        return Halcyon.groundAt(level, center.getX() + (int) Math.round(Math.cos(angle) * distance),
                center.getZ() + (int) Math.round(Math.sin(angle) * distance));
    }

    /**
     * The hull: a cube eleven blocks across, its edges and corners broken off and a few plates missing, hollow, with
     * the heart in the middle; and pieces of it hanging in the air round it.
     */
    private void hull() {
        BlockState hull = ModBlocks.MAELSTROM_HULL.get().defaultBlockState();
        BlockPos middle = new BlockPos(center.getX(), Math.min(center.getY() + HOVER, level.getMaxY() - 2 * HALF - 4), center.getZ());
        for (int dx = -HALF; dx <= HALF; dx++) {
            for (int dy = -HALF; dy <= HALF; dy++) {
                for (int dz = -HALF; dz <= HALF; dz++) {
                    BlockPos pos = middle.offset(dx, dy, dz);
                    int faces = (Math.abs(dx) == HALF ? 1 : 0) + (Math.abs(dy) == HALF ? 1 : 0) + (Math.abs(dz) == HALF ? 1 : 0);
                    if (faces == 0) {
                        set(pos, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    double broken = faces == 3 ? 0.7 : faces == 2 ? 0.3 : 0.04;
                    if (random.nextDouble() < broken) {
                        set(pos, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    set(pos, random.nextInt(30) == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : hull);
                }
            }
        }
        set(middle, ModBlocks.MAELSTROM_HEART.get().defaultBlockState());
        for (int i = 0; i < 18; i++) {
            double yaw = random.nextDouble() * Math.PI * 2, pitch = (random.nextDouble() - 0.5) * Math.PI * 0.8;
            double distance = 8 + random.nextDouble() * 3;
            BlockPos pos = middle.offset((int) Math.round(Math.cos(yaw) * Math.cos(pitch) * distance),
                    (int) Math.round(Math.sin(pitch) * distance), (int) Math.round(Math.sin(yaw) * Math.cos(pitch) * distance));
            if (level.getBlockState(pos).isAir()) set(pos, hull);
        }
    }

    private void set(BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Canvas.FLAGS);
    }
}
