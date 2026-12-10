package dev.eternalblade.vault;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Finding a spot of floor in a host structure for a vault's way down. */
public final class Spots {
    /** A floor block to dig down from, and which way the vault lies from it. */
    public record Spot(BlockPos pos, Direction back) {}

    private Spots() {}

    /** Room to stand in: air, water, plants, carpet. Not lava. */
    public static boolean open(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (state.canBeReplaced() || state.is(BlockTags.WOOL_CARPETS)) && !state.getFluidState().is(FluidTags.LAVA);
    }

    /** A plain solid block to stand on: no fluid, nothing with contents. */
    public static boolean floor(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && !state.hasBlockEntity() && state.isFaceSturdy(level, pos, Direction.UP);
    }

    /** Floor at pos with room for a player above it. */
    public static boolean standable(BlockGetter level, BlockPos pos) {
        return floor(level, pos) && open(level, pos.above()) && open(level, pos.above(2)) && open(level, pos.above(3));
    }

    /** Whether something solid is overhead (a ceiling within a dozen blocks): indoors, or underground. */
    public static boolean roofed(BlockGetter level, BlockPos pos) {
        for (int dy = 4; dy <= 14; dy++) {
            if (!open(level, pos.above(dy))) return true;
        }
        return false;
    }

    /** Room around pos for a shaft's opening: floor and headroom all over the 3 by 3 around it. */
    public static boolean shaftFits(BlockGetter level, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!standable(level, pos.offset(dx, 0, dz))) return false;
            }
        }
        return true;
    }

    /**
     * Room for {@link Rooms#stairs} to come up at pos (the second step from the top) heading down toward back: floor
     * and headroom over the steps that break the floor, and one row in front of them.
     */
    public static boolean stairsFit(ServerLevel level, BlockPos pos, Direction back, int front, int top) {
        Canvas c = Canvas.at(level, pos, back, 5, top, front - top + 1);
        for (int x = 4; x <= 6; x++) {
            for (int z = front - top - 1; z <= front - top + 3; z++) {
                if (!standable(level, c.pos(x, top, z))) return false;
            }
        }
        return true;
    }

    /**
     * The nearest spot to center (ring by ring outward; the lowest first in each column) between the radii and
     * heights, where fits passes for some direction. Directions are tried toward center first, so a vault reached
     * from its host's edge is dug in under the host.
     */
    public static @Nullable Spot find(ServerLevel level, BlockPos center, int minRadius, int maxRadius, int minY, int maxY,
                               RandomSource random, BiPredicate<BlockPos, Direction> fits) {
        List<Direction> shuffled = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        for (int i = shuffled.size() - 1; i > 0; i--) shuffled.set(i, shuffled.set(random.nextInt(i + 1), shuffled.get(i)));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int r = minRadius; r <= maxRadius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    for (int y = minY; y <= maxY; y++) {
                        pos.set(center.getX() + dx, y, center.getZ() + dz);
                        if (!standable(level, pos)) continue;
                        BlockPos found = pos.immutable();
                        for (Direction direction : order(-dx, -dz, shuffled)) {
                            if (fits.test(found, direction)) return new Spot(found, direction);
                        }
                    }
                }
            }
        }
        return null;
    }

    /** The direction nearest (dx, dz) first, then the rest. */
    private static List<Direction> order(int dx, int dz, List<Direction> shuffled) {
        if (dx == 0 && dz == 0) return shuffled;
        Direction first = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        List<Direction> order = new ArrayList<>(4);
        order.add(first);
        for (Direction direction : shuffled) if (direction != first) order.add(direction);
        return order;
    }

    /** A random horizontal direction. */
    public static Direction anyDirection(RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }
}
