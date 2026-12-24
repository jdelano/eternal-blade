package dev.eternalblade.fold;

import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

/**
 * Lays out the Fold: a floating arena five chunks across (x and z 0 to 79), after John's concept art of Entropy's
 * creatures, all in stone nothing can break.
 *
 * <ul>
 * <li>A floor of Fold Stone five blocks thick, split with glowing rifts, a ring of cut stone round its middle where
 *     Entropy waits.</li>
 * <li>A broken wall along its rim, with pillars and two ruined arches; the world border stops everyone at the edge,
 *     and a ceiling of barriers 80 blocks up.</li>
 * <li>Four towers of different heights, a crystal floating over each one (see {@link FoldArena}).</li>
 * <li>Ada's lock, the way home, in the middle of the south side: a frame of sealed Eternium five by five, like the
 *     Fold Gate's, the field across it. Players arrive just in front of it, facing the arena.</li>
 * <li>Ada's stasis cell across the arena on the north side: walls of solid light in an Eternium frame, Ada asleep in
 *     it (see {@link Ada}). Once it's opened, building again leaves it open.</li>
 * <li>A few islands of the same stone floating in the void outside the border.</li>
 * </ul>
 * Building again puts back every block, so it repairs whatever the fight did.
 */
final class FoldBuilder {
    /** Bumped when the layout changes, so the arena is built again the next time anyone goes in. */
    static final int LAYOUT = 2;
    static final int SIZE = 80;
    /** The floor's top layer, the height everyone stands at, and the barrier ceiling. */
    static final int FLOOR = 4, GROUND = FLOOR + 1, CEILING = SIZE - 1;
    static final Vec3 ENTROPY_AT = new Vec3(SIZE / 2.0, GROUND, SIZE / 2.0);
    /** Where players arrive, just inside Ada's lock, and which way they face: north, into the arena. */
    static final Vec3 ARRIVAL = new Vec3(SIZE / 2.0 + 0.5, GROUND, 74.5);
    static final float ARRIVAL_YAW = 180.0F;
    /** The towers' middles (x, z) and how tall each stands. */
    private static final int[][] TOWERS = {{16, 16}, {63, 16}, {16, 63}, {63, 63}};
    private static final int[] TOWER_HEIGHT = {22, 26, 28, 24};
    /** How far from a tower's middle, and how far over its top, still counts as on it ({@link TowerTops}). */
    private static final double TOP_RADIUS = 4.5, TOP_OVER = 5.0;
    /** Ada's lock: its frame's plane, and its left edge; it's five wide, like the Gate, so its middle is LOCK_X + 2. */
    private static final int LOCK_Z = 77, LOCK_X = 38;
    /** Ada's cell: its frame from (CELL_X, CELL_Z), five by five. */
    private static final int CELL_X = 38, CELL_Z = 2;
    /** Where Ada stands asleep, in the air over the middle of her cell, facing the arena. */
    static final Vec3 ADA_AT = new Vec3(CELL_X + 2.5, GROUND + 0.25, CELL_Z + 2.5);
    /** Islands outside the border: x, top, z, radius. */
    private static final int[][] ISLANDS = {{-22, 14, 10, 5}, {-15, 32, 58, 4}, {100, 22, 24, 6}, {104, 10, 66, 4},
            {58, 40, -22, 5}, {22, 26, 103, 5}, {-28, 46, -24, 3}, {108, 52, 104, 4}};
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private FoldBuilder() {}

    /** Where crystal {@code i} floats: half a block over its tower's top. */
    static Vec3 crystalAt(int i) {
        return new Vec3(TOWERS[i][0] + 0.5, GROUND + TOWER_HEIGHT[i] + 0.5, TOWERS[i][1] + 0.5);
    }

    /** The middle of tower {@code i}'s top, where someone on it stands. */
    static Vec3 towerTop(int i) {
        return new Vec3(TOWERS[i][0] + 0.5, GROUND + TOWER_HEIGHT[i], TOWERS[i][1] + 0.5);
    }

    /** The tower whose top {@code at} is on, or just over; -1 if none. */
    static int towerUnder(Vec3 at) {
        for (int i = 0; i < TOWERS.length; i++) {
            Vec3 from = at.subtract(towerTop(i));
            if (from.x * from.x + from.z * from.z <= TOP_RADIUS * TOP_RADIUS && from.y > -0.6 && from.y < TOP_OVER) return i;
        }
        return -1;
    }

    /** Builds the arena; Ada's cell open if {@code cellOpen}, its walls of light gone. */
    static void build(ServerLevel level, boolean cellOpen) {
        RandomSource random = RandomSource.create(0xF01DL);
        BlockState stone = ModBlocks.FOLD_STONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.FOLD_BRICKS.get().defaultBlockState();
        BlockState rift = ModBlocks.FOLD_RIFT.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

        // Clear what the fight left, then the floor and the ceiling.
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                for (int y = 0; y <= FLOOR; y++) set(level, at.set(x, y, z), stone);
                for (int y = GROUND; y < CEILING; y++) {
                    if (!level.getBlockState(at.set(x, y, z)).isAir()) level.setBlock(at, air, FLAGS);
                }
                set(level, at.set(x, CEILING, z), Blocks.BARRIER.defaultBlockState());
            }
        }
        // Rifts across the floor: wandering cracks, some forking.
        for (int i = 0; i < 16; i++) {
            crack(level, random, rift, random.nextInt(SIZE), random.nextInt(SIZE), random.nextFloat() * Mth.TWO_PI, 14 + random.nextInt(18));
        }
        // The ring round the middle, where Entropy waits, its middle split open.
        double c = SIZE / 2.0 - 0.5;
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                double r = Math.hypot(x - c, z - c);
                if (r >= 11.0 && r < 12.6) set(level, at.set(x, FLOOR, z), bricks);
                else if (r < 1.8) set(level, at.set(x, FLOOR, z), rift);
            }
        }
        rim(level, random, stone, bricks, rift);
        for (int i = 0; i < TOWERS.length; i++) tower(level, TOWERS[i][0], TOWERS[i][1], TOWER_HEIGHT[i], bricks, rift);
        lock(level, bricks, rift);
        cell(level, rift, cellOpen);
        for (int[] island : ISLANDS) island(level, random, island[0], island[1], island[2], island[3], stone, bricks, rift);

        WorldBorder border = level.getWorldBorder();
        if (border.getCenterX() != SIZE / 2.0 || border.getCenterZ() != SIZE / 2.0) border.setCenter(SIZE / 2.0, SIZE / 2.0);
        if (border.getSize() != SIZE) border.setSize(SIZE);
        border.setWarningBlocks(0);
        border.setDamagePerBlock(0.0);
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos) != state) level.setBlock(pos, state, FLAGS);
    }

    /** A crack wandering across the floor from (x, z), sometimes forking. */
    private static void crack(ServerLevel level, RandomSource random, BlockState rift, double x, double z, float angle, int length) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int step = 0; step < length; step++) {
            int bx = Mth.floor(x), bz = Mth.floor(z);
            if (bx < 1 || bz < 1 || bx > SIZE - 2 || bz > SIZE - 2) return;
            set(level, at.set(bx, FLOOR, bz), rift);
            if (random.nextInt(20) == 0) crack(level, random, rift, x, z, angle + (random.nextBoolean() ? 0.9F : -0.9F), length / 3);
            angle += (random.nextFloat() - 0.5F) * 0.8F;
            x += Mth.cos(angle);
            z += Mth.sin(angle);
        }
    }

    /** The broken wall along the rim, open in front of the lock and behind the cell, with pillars and two arches. */
    private static void rim(ServerLevel level, RandomSource random, BlockState stone, BlockState bricks, BlockState rift) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = 0; i < SIZE; i++) {
            int[][] spots = {{i, 0}, {i, SIZE - 1}, {0, i}, {SIZE - 1, i}};
            for (int[] spot : spots) {
                int x = spot[0], z = spot[1];
                if (x >= 33 && x <= 46 && (z == 0 || z == SIZE - 1)) continue;
                int height = Mth.clamp(Math.round(1.6F + 1.4F * Mth.sin(i * 0.41F + x * 0.07F + z * 0.05F) + random.nextFloat() - 0.5F), 0, 3);
                boolean pillar = i % 13 == 6 || i == 0 || i == SIZE - 1;
                if (pillar) height = 6 + random.nextInt(4);
                for (int y = 0; y < height; y++) set(level, at.set(x, GROUND + y, z), y == height - 1 && random.nextInt(3) == 0 ? stone : bricks);
                if (pillar) set(level, at.set(x, GROUND + height, z), rift);
            }
        }
        // Two ruined arches over the west and east walls, the west one broken through the middle.
        arch(level, 1, true, bricks, rift);
        arch(level, SIZE - 2, false, bricks, rift);
    }

    private static void arch(ServerLevel level, int x, boolean broken, BlockState bricks, BlockState rift) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int z0 = 34, z1 = 45, top = GROUND + 10;
        for (int y = GROUND; y <= top; y++) {
            for (int dz = 0; dz < 2; dz++) {
                set(level, at.set(x, y, z0 + dz), bricks);
                set(level, at.set(x, y, z1 - dz), bricks);
            }
        }
        for (int z = z0; z <= z1; z++) {
            // The lintel is thicker toward the pillars, and gone from the middle if it's broken.
            int fromMiddle = (int) Math.abs(z - (z0 + z1) / 2.0);
            if (broken && fromMiddle < 2) continue;
            set(level, at.set(x, top, z), bricks);
            if (fromMiddle >= 3) set(level, at.set(x, top - 1, z), bricks);
        }
        set(level, at.set(x, top + 1, z0), rift);
        set(level, at.set(x, top + 1, z1), rift);
    }

    /** A round tower of cut stone, a band of rift every six blocks, a wider crown with a rift pedestal for its crystal. */
    private static void tower(ServerLevel level, int cx, int cz, int height, BlockState bricks, BlockState rift) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int top = GROUND + height - 1;
        for (int y = GROUND; y <= top; y++) {
            int from = y - GROUND;
            // Flared at the foot and at the crown.
            double radius = from < 2 || y >= top - 1 ? 3.2 : 2.4;
            boolean band = from > 2 && from % 6 == 3;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > radius * radius) continue;
                    set(level, at.set(cx + dx, y, cz + dz), band ? rift : bricks);
                }
            }
        }
        set(level, at.set(cx, top, cz), rift);
        // Broken battlements round the crown, every other block.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 6 && d2 <= 10 && (dx + dz) % 2 == 0) set(level, at.set(cx + dx, top + 1, cz + dz), bricks);
            }
        }
    }

    /** Ada's lock on the south side: the frame, the field across it, and a pillar on each side. */
    private static void lock(ServerLevel level, BlockState bricks, BlockState rift) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        BlockState frame = ModBlocks.SEALED_ETERNIUM_FRAME.get().defaultBlockState();
        BlockState field = ModBlocks.FOLD_PORTAL.get().defaultBlockState().setValue(WaygatePortalBlock.AXIS, Direction.Axis.X);
        // The frame's foot is set into the floor, so the opening is level with it.
        for (int dx = 0; dx < FoldGateFrame.WIDTH; dx++) {
            for (int dy = 0; dy < FoldGateFrame.HEIGHT; dy++) {
                set(level, at.set(LOCK_X + dx, FLOOR + dy, LOCK_Z), FoldGateFrame.edge(dx, dy) ? frame : field);
            }
        }
        for (int x : new int[] {LOCK_X - 2, LOCK_X + FoldGateFrame.WIDTH + 1}) {
            for (int y = GROUND; y < GROUND + 6; y++) set(level, at.set(x, y, LOCK_Z), bricks);
            set(level, at.set(x, GROUND + 6, LOCK_Z), rift);
        }
    }

    /** Ada's stasis cell on the north side: an Eternium frame round walls of solid light, a rift glowing in its floor. */
    private static void cell(ServerLevel level, BlockState rift, boolean open) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        BlockState frame = ModBlocks.SEALED_ETERNIUM_FRAME.get().defaultBlockState();
        BlockState field = open ? Blocks.AIR.defaultBlockState() : ModBlocks.STASIS_FIELD.get().defaultBlockState();
        for (int dx = -1; dx <= 5; dx++) {
            for (int dz = -1; dz <= 5; dz++) set(level, at.set(CELL_X + dx, FLOOR, CELL_Z + dz), frame);
        }
        set(level, at.set(CELL_X + 2, FLOOR, CELL_Z + 2), rift);
        for (int dx = 0; dx < 5; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                boolean corner = (dx == 0 || dx == 4) && (dz == 0 || dz == 4);
                boolean wall = dx == 0 || dx == 4 || dz == 0 || dz == 4;
                for (int y = GROUND; y < GROUND + 4; y++) {
                    set(level, at.set(CELL_X + dx, y, CELL_Z + dz), corner ? frame : wall ? field : Blocks.AIR.defaultBlockState());
                }
                set(level, at.set(CELL_X + dx, GROUND + 4, CELL_Z + dz), frame);
            }
        }
    }

    /** Ada's cell opens: its walls of light go out, each with a flash. */
    static void openCell(ServerLevel level) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 5; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                for (int y = GROUND; y < GROUND + 4; y++) {
                    if (!level.getBlockState(at.set(CELL_X + dx, y, CELL_Z + dz)).is(ModBlocks.STASIS_FIELD.get())) continue;
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.05);
                }
            }
        }
        Vec3 middle = ADA_AT.add(0.0, 1.0, 0.0);
        level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFC9A6FF), middle.x, middle.y, middle.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 2.0F, 0.6F);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0F, 0.7F);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 2.0F, 0.8F);
    }

    /** An island hanging in the void: a rough cone of stone, rifts on its top, sometimes the stump of a pillar. */
    private static void island(ServerLevel level, RandomSource random, int cx, int top, int cz, int radius, BlockState stone,
                               BlockState bricks, BlockState rift) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int depth = radius * 2;
        for (int d = 0; d <= depth; d++) {
            double r = radius * Math.pow(1.0 - d / (double) (depth + 1), 0.7);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double wobble = Math.sin(dx * 1.7 + cz) * 0.4 + Math.cos(dz * 1.3 + cx) * 0.4;
                    if (dx * dx + dz * dz > (r + wobble) * (r + wobble)) continue;
                    BlockState state = d == 0 && random.nextInt(9) == 0 ? rift : stone;
                    set(level, at.set(cx + dx, top - d, cz + dz), state);
                }
            }
        }
        if (radius >= 4) {
            int height = 2 + random.nextInt(4);
            for (int y = 1; y <= height; y++) set(level, at.set(cx + 1, top + y, cz - 1), bricks);
        }
    }
}
