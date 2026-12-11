package dev.eternalblade.fold;

import dev.eternalblade.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The Fold Gate's frame: sixteen blocks in a ring five by five, corners included, standing on end round an opening
 * three by three, like Botania's portal to Alfheim with its corners filled. The Gate Controller is the middle of the
 * bottom row; the rest are Eternium Frames. The opening must be clear (air, or anything that gives way, like grass), or
 * already the Gate's field.
 *
 * @param origin the frame's bottom corner on the left, seen from the side {@code right} turns right of
 * @param right  the way along the frame's width
 */
public record FoldGateFrame(BlockPos origin, Direction right) {
    public static final int WIDTH = 5, HEIGHT = 5;
    /** Where the controller is: the middle of the bottom row. */
    public static final int CONTROLLER_DX = WIDTH / 2;

    /** A place in the frame where the wrong thing is: an Eternium Frame missing, or the opening blocked. */
    public record Problem(BlockPos pos, boolean opening) {}

    public BlockPos at(int dx, int dy) {
        return origin.relative(right, dx).above(dy);
    }

    public Direction.Axis axis() {
        return right.getAxis();
    }

    /** The way out of the frame's face: one side of it, the other being its opposite. */
    public Direction normal() {
        return right.getClockWise();
    }

    public static boolean edge(int dx, int dy) {
        return dx == 0 || dx == WIDTH - 1 || dy == 0 || dy == HEIGHT - 1;
    }

    /** The opening's nine places, bottom row first. */
    public List<BlockPos> opening() {
        List<BlockPos> list = new ArrayList<>();
        for (int dy = 1; dy < HEIGHT - 1; dy++) {
            for (int dx = 1; dx < WIDTH - 1; dx++) list.add(at(dx, dy));
        }
        return list;
    }

    /** Whether {@code pos} is in the opening. */
    public boolean inOpening(BlockPos pos) {
        return opening().contains(pos);
    }

    /** Whether all of a frame round {@code controller} is loaded, so it can be checked without loading chunks. */
    public static boolean loaded(Level level, BlockPos controller) {
        int r = WIDTH + HEIGHT;
        return level.isLoaded(controller.offset(-r, -r, -r)) && level.isLoaded(controller.offset(r, r, r))
                && level.isLoaded(controller.offset(-r, 0, r)) && level.isLoaded(controller.offset(r, 0, -r));
    }

    /** The whole frame {@code controller} is part of, if there is one. */
    public static @Nullable FoldGateFrame find(Level level, BlockPos controller) {
        for (FoldGateFrame frame : candidates(controller)) {
            if (frame.problems(level, controller, true).isEmpty()) return frame;
        }
        return null;
    }

    /** What's wrong with the frame round {@code controller} that's closest to whole, to tell a player. */
    public static List<Problem> closest(Level level, BlockPos controller) {
        List<Problem> best = null;
        for (FoldGateFrame frame : candidates(controller)) {
            List<Problem> problems = frame.problems(level, controller, false);
            if (best == null || problems.size() < best.size()) best = problems;
        }
        return best == null ? List.of() : best;
    }

    /** The frames {@code controller} could be the middle of the bottom row of: one each way it could stand. */
    private static List<FoldGateFrame> candidates(BlockPos controller) {
        List<FoldGateFrame> list = new ArrayList<>();
        for (Direction right : new Direction[] {Direction.EAST, Direction.SOUTH}) {
            list.add(new FoldGateFrame(controller.relative(right, -CONTROLLER_DX), right));
        }
        return list;
    }

    /** What's in the wrong place: each Eternium Frame missing (any block but the controller), and each blocked place in the opening. */
    private List<Problem> problems(Level level, BlockPos controller, boolean stopAtFirst) {
        List<Problem> list = new ArrayList<>();
        for (int dy = 0; dy < HEIGHT; dy++) {
            for (int dx = 0; dx < WIDTH; dx++) {
                BlockPos pos = at(dx, dy);
                BlockState state = level.getBlockState(pos);
                if (edge(dx, dy)) {
                    if (pos.equals(controller) || state.is(ModBlocks.ETERNIUM_FRAME.get())) continue;
                    list.add(new Problem(pos, false));
                } else {
                    if (state.isAir() || state.is(ModBlocks.FOLD_PORTAL.get()) || state.canBeReplaced()) continue;
                    list.add(new Problem(pos, true));
                }
                if (stopAtFirst) return list;
            }
        }
        return list;
    }
}
