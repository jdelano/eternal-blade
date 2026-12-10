package dev.eternalblade.halcyon;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/**
 * Dresses Halcyon's floating islands: cave vines, hanging roots and glow lichen under them, and now and then the ruin
 * of something the Meridian built on top (an arch, a colonnade, a ring of standing pillars or the stump of a tower),
 * in weathered stone brick with a purple glint of amethyst. A ring or a tower may keep a chest.
 *
 * <p>The feature is added to every overworld biome, since Halcyon uses them, and does nothing outside Halcyon.
 */
public final class IslandFeature extends Feature<NoneFeatureConfiguration> {
    public static final ResourceKey<LootTable> RUIN_LOOT = ResourceKey.create(Registries.LOOT_TABLE, EternalBlade.id("chests/halcyon_ruin"));
    /** The highest island tops reach about 230. */
    private static final int SCAN_TOP = 250;
    /** One chunk in this many, of those with an island's top in the middle, gets a ruin. */
    private static final int RUIN_ODDS = 7;

    public IslandFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        if (level.getLevel().dimension() != Halcyon.HALCYON) return false;
        RandomSource random = context.random();
        int minX = context.origin().getX() & ~15, minZ = context.origin().getZ() & ~15;
        boolean placed = undersides(level, minX, minZ, random);
        if (random.nextInt(RUIN_ODDS) == 0) {
            Integer top = islandTop(level, minX + 8, minZ + 8);
            if (top != null && level(level, minX + 8, minZ + 8, top)) {
                new Ruin(level, new BlockPos(minX + 8, top + 1, minZ + 8), random).build();
                placed = true;
            }
        }
        return placed;
    }

    /** Hangs vines, roots and lichen from the islands' undersides over this chunk. */
    private static boolean undersides(WorldGenLevel level, int minX, int minZ, RandomSource random) {
        boolean placed = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                // The lowest underside in the column: a solid block with air under it.
                boolean airBelow = false;
                for (int y = Halcyon.ISLANDS_BELOW; y < SCAN_TOP; y++) {
                    BlockState state = level.getBlockState(pos.set(x, y, z));
                    if (state.isAir()) {
                        airBelow = true;
                        continue;
                    }
                    if (airBelow && state.isSolidRender()) {
                        placed |= hang(level, pos.set(x, y - 1, z), random);
                        break;
                    }
                    airBelow = false;
                }
            }
        }
        return placed;
    }

    private static boolean hang(WorldGenLevel level, BlockPos.MutableBlockPos pos, RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.09f) {
            int length = 2 + random.nextInt(7);
            int y = pos.getY();
            int bottom = y;
            while (bottom > y - length + 1 && level.getBlockState(pos.setY(bottom - 1)).isAir()) bottom--;
            for (int at = y; at >= bottom; at--) {
                boolean berries = random.nextFloat() < 0.12f;
                BlockState state = at == bottom
                        ? Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVinesBlock.AGE, 25)
                        : Blocks.CAVE_VINES_PLANT.defaultBlockState();
                level.setBlock(pos.setY(at), state.setValue(BlockStateProperties.BERRIES, berries), Block.UPDATE_CLIENTS);
            }
            return true;
        }
        if (roll < 0.15f) {
            level.setBlock(pos, Blocks.HANGING_ROOTS.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        if (roll < 0.19f) {
            level.setBlock(pos, Blocks.GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.UP, true), Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    /** The top of a floating island's ground at x, z (under its plants and trees), or null if there's no island there. */
    static @Nullable Integer islandTop(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = SCAN_TOP; y > Halcyon.ISLANDS_BELOW; y--) {
            BlockState state = level.getBlockState(pos.set(x, y, z));
            if (state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) continue;
            // An island has open air somewhere under it before the ground below.
            for (int below = y - 4; below > Math.max(Halcyon.ISLANDS_BELOW - 30, y - 70); below--) {
                if (level.getBlockState(pos.set(x, below, z)).isAir() && level.getBlockState(pos.set(x, below - 6, z)).isAir()) return y;
            }
            return null;
        }
        return null;
    }

    /** Whether the island's top around x, z is level enough to build on: within 2 of top a few blocks out each way. */
    private static boolean level(WorldGenLevel level, int x, int z, int top) {
        for (int[] d : new int[][] {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}, {0, -5}, {0, 5}, {-5, 0}, {5, 0}}) {
            Integer other = islandTop(level, x + d[0], z + d[1]);
            if (other == null || Math.abs(other - top) > 2) return false;
        }
        return true;
    }

    /** One ruin, built around a point just above the island's ground. */
    private static final class Ruin {
        private final WorldGenLevel level;
        private final BlockPos center;
        private final RandomSource random;
        private final Direction along;

        Ruin(WorldGenLevel level, BlockPos center, RandomSource random) {
            this.level = level;
            this.center = center;
            this.random = random;
            this.along = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        }

        void build() {
            switch (random.nextInt(4)) {
                case 0 -> arch();
                case 1 -> colonnade();
                case 2 -> ring();
                default -> tower();
            }
        }

        /** Two pillars and the arch between them, one side often fallen. */
        private void arch() {
            int half = 2 + random.nextInt(2), height = 5 + random.nextInt(3);
            boolean broken = random.nextInt(3) == 0;
            Direction across = along.getClockWise();
            for (int side = -1; side <= 1; side += 2) {
                BlockPos foot = center.relative(across, side * half);
                int h = broken && side == 1 ? 2 + random.nextInt(height - 2) : height;
                pillar(foot, h, true);
            }
            int top = height + 1;
            for (int i = -half; i <= half; i++) {
                if (broken && i > 0) {
                    rubble(center.relative(across, i + 1).relative(along, random.nextInt(3) - 1));
                    continue;
                }
                BlockPos at = center.relative(across, i).above(top - 1);
                if (i == 0) set(at, random.nextInt(3) == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                else set(at, brick());
                // The arch's curve: upside-down stairs inside each corner.
                if (Math.abs(i) == half - 1) {
                    Direction toward = i < 0 ? across.getOpposite() : across;
                    set(at.below(), stairs(toward, Half.TOP));
                }
            }
            if (!broken && random.nextBoolean()) amethyst(center.relative(across, -half).above(top));
        }

        /** A row of pillars, most of them broken off, on a worn paved strip, with one lying where it fell. */
        private void colonnade() {
            int count = 4 + random.nextInt(2);
            int start = -(count - 1) * 3 / 2;
            for (int i = 0; i < count; i++) {
                BlockPos foot = center.relative(along, start + i * 3);
                for (int w = -1; w <= 1; w++) pave(foot.relative(along.getClockWise(), w));
                pave(foot.relative(along));
                pave(foot.relative(along, 2));
                pillar(foot, 2 + random.nextInt(5), random.nextBoolean());
            }
            // A fallen pillar beside the row.
            BlockPos fallen = center.relative(along.getClockWise(), 3);
            for (int i = 0; i < 3 + random.nextInt(2); i++) {
                BlockPos at = fallen.relative(along, i - 1);
                if (onGround(at)) set(at, brick());
            }
            if (random.nextBoolean()) amethyst(fallen.relative(along, -1).above());
        }

        /** A ring of standing pillars round a paved floor, with an altar in the middle. */
        private void ring() {
            int radius = 4;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz <= radius * radius && random.nextInt(4) != 0) pave(center.offset(dx, 0, dz));
                }
            }
            for (int k = 0; k < 8; k++) {
                double angle = k * Math.PI / 4;
                BlockPos foot = center.offset((int) Math.round(Math.cos(angle) * radius), 0, (int) Math.round(Math.sin(angle) * radius));
                int h = random.nextInt(4) == 0 ? 1 + random.nextInt(2) : 4 + random.nextInt(2);
                pillar(foot, h, true);
                if (h >= 4 && random.nextInt(3) == 0) amethyst(foot.above(h));
            }
            set(center, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            if (random.nextBoolean()) chest(center.above(), along.getOpposite());
            else set(center.above(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
        }

        /** The stump of a square tower: broken walls of uneven height, a doorway, and perhaps a chest inside. */
        private void tower() {
            int r = 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos column = center.offset(dx, 0, dz);
                    boolean wall = Math.abs(dx) == r || Math.abs(dz) == r;
                    pave(column);
                    if (!wall) {
                        for (int y = 0; y < 8; y++) clear(column.above(y));
                        continue;
                    }
                    int h = 2 + random.nextInt(6);
                    boolean corner = Math.abs(dx) == r && Math.abs(dz) == r;
                    if (corner) h = Math.max(h, 5);
                    for (int y = 0; y < h; y++) set(column.above(y), corner ? Blocks.STONE_BRICKS.defaultBlockState() : brick());
                    if (corner && random.nextInt(3) == 0) amethyst(column.above(h));
                }
            }
            BlockPos door = center.relative(along, r);
            clear(door);
            clear(door.above());
            set(door.above(2), stairs(along.getOpposite(), Half.TOP));
            // Steps up the inside of the back wall, worn to a stub.
            Direction back = along.getOpposite();
            for (int i = 0; i < 3; i++) set(center.relative(back, 1).relative(back.getClockWise(), i - 1).above(i), stairs(along.getClockWise(), Half.BOTTOM));
            if (random.nextBoolean()) chest(center.relative(along.getCounterClockWise()), along);
            for (int i = 0; i < 4; i++) rubble(center.relative(along, r + 1 + random.nextInt(3)).relative(along.getClockWise(), random.nextInt(5) - 2));
        }

        private void pillar(BlockPos foot, int height, boolean capital) {
            if (!onGround(foot)) return;
            set(foot, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            for (int y = 1; y < height; y++) set(foot.above(y), y == height - 1 && capital ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : brick());
        }

        private void rubble(BlockPos at) {
            if (!onGround(at)) return;
            BlockState state = switch (random.nextInt(3)) {
                case 0 -> Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
                case 1 -> Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
                default -> Blocks.COBBLESTONE.defaultBlockState();
            };
            set(at, state);
        }

        /** Swaps the island's ground under at for worn paving. */
        private void pave(BlockPos at) {
            clear(at);
            clear(at.above());
            BlockPos ground = at.below();
            if (!level.getBlockState(ground).isSolidRender()) return;
            BlockState state = switch (random.nextInt(5)) {
                case 0 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                case 1 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                case 2 -> Blocks.GRAVEL.defaultBlockState();
                default -> Blocks.STONE_BRICKS.defaultBlockState();
            };
            set(ground, state);
        }

        private void amethyst(BlockPos at) {
            if (level.getBlockState(at).isAir() && level.getBlockState(at.below()).isSolidRender()) {
                set(at, Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
            }
        }

        private void chest(BlockPos at, Direction facing) {
            if (!onGround(at)) return;
            set(at, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            RandomizableContainer.setBlockEntityLootTable(level, random, at, RUIN_LOOT);
        }

        /** Whether there's solid ground right under at (the island's edge may fall away). */
        private boolean onGround(BlockPos at) {
            return level.getBlockState(at.below()).isSolidRender();
        }

        private void clear(BlockPos at) {
            BlockState state = level.getBlockState(at);
            if (!state.isAir() && (state.canBeReplaced() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)
                    || state.is(BlockTags.FLOWERS) || state.is(Blocks.SNOW))) {
                set(at, Blocks.AIR.defaultBlockState());
            }
        }

        private BlockState brick() {
            return switch (random.nextInt(6)) {
                case 0, 1 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                case 2 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                default -> Blocks.STONE_BRICKS.defaultBlockState();
            };
        }

        private BlockState stairs(Direction facing, Half half) {
            Block block = random.nextBoolean() ? Blocks.STONE_BRICK_STAIRS : Blocks.MOSSY_STONE_BRICK_STAIRS;
            return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
        }

        private void set(BlockPos at, BlockState state) {
            level.setBlock(at, state, Block.UPDATE_CLIENTS);
        }
    }
}
