package dev.eternalblade.forge;

import dev.eternalblade.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's shape: a 3×3×3 cube whose front is nine Relic Mounts, with a Power Port in the middle of its left
 * side, an Input Hatch in the middle of its top, an Output Hatch in the middle of its right side and the Forge's panel
 * (the Eternal Forge block) behind it, a Block of Nether Star hidden in the middle, and Forge Casing everywhere else.
 *
 * <p>Places in the cube are given as (x, y, z), seen from the front: x from left to right, y from the bottom up, z from
 * the front back, each 0 to 2. The panel, at (2, 1, 2), works out where the rest should be from the way it faces: its
 * screen faces out of the right side. A panel set down facing any way finds the cube around it in whichever of the four
 * ways it fits, and once the cube is whole the panel turns every part to face its own way and lights it.
 */
public final class ForgeStructure {
    /** Set on every part of a whole Forge: their seams and faces light up. */
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public enum Role { MOUNT, CASING, POWER, INPUT, OUTPUT, PANEL, HEART }

    /** One place in the cube that holds the wrong block. */
    public record Problem(BlockPos pos, Role role) {}

    private ForgeStructure() {}

    public static Role role(int x, int y, int z) {
        if (z == 0) return Role.MOUNT;
        if (x == 1 && y == 1 && z == 1) return Role.HEART;
        if (x == 0 && y == 1 && z == 1) return Role.POWER;
        if (x == 1 && y == 2 && z == 1) return Role.INPUT;
        if (x == 2 && y == 1 && z == 1) return Role.OUTPUT;
        if (x == 2 && y == 1 && z == 2) return Role.PANEL;
        return Role.CASING;
    }

    /** The front, for a Forge whose panel faces right: a player facing the mounts has the panel on their right. */
    public static Direction front(Direction right) {
        return right.getClockWise();
    }

    private static Direction back(Direction right) {
        return right.getCounterClockWise();
    }

    /** Where (x, y, z) is, for the Forge whose panel is at panel and faces right. */
    public static BlockPos at(BlockPos panel, Direction right, int x, int y, int z) {
        return panel.relative(right, x - 2).relative(Direction.UP, y - 1).relative(back(right), z - 2);
    }

    /** The mounts' places, left to right along the top row first, as the Blend reads. */
    public static List<BlockPos> mounts(BlockPos panel, Direction right) {
        List<BlockPos> out = new ArrayList<>(9);
        for (int y = 2; y >= 0; y--) {
            for (int x = 0; x < 3; x++) out.add(at(panel, right, x, y, 0));
        }
        return out;
    }

    /** Which way a part in this role faces in a whole Forge (casing and the heart don't face any way). */
    public static Direction facing(Role role, Direction right) {
        return switch (role) {
            case MOUNT -> front(right);
            case POWER -> right.getOpposite();
            default -> right;
        };
    }

    /**
     * Where the panel of a whole Forge is, seen from one of its ports or mounts, from the way the part was turned when the
     * Forge was made.
     */
    public static BlockPos panelFrom(Role role, BlockPos pos, Direction facing) {
        return switch (role) {
            case POWER -> pos.relative(facing.getOpposite(), 2).relative(back(facing.getOpposite()), 1);
            case INPUT -> pos.relative(facing, 1).below().relative(back(facing), 1);
            case OUTPUT -> pos.relative(back(facing), 1);
            default -> pos;
        };
    }

    public static boolean fits(Role role, BlockState state) {
        Block block = switch (role) {
            case MOUNT -> ModBlocks.RELIC_MOUNT.get();
            case CASING -> ModBlocks.FORGE_CASING.get();
            case POWER -> ModBlocks.FORGE_POWER_PORT.get();
            case INPUT -> ModBlocks.FORGE_INPUT_HATCH.get();
            case OUTPUT -> ModBlocks.FORGE_OUTPUT_HATCH.get();
            case PANEL -> ModBlocks.ETERNAL_FORGE.get();
            case HEART -> ModBlocks.NETHER_STAR_BLOCK.get();
        };
        return state.is(block);
    }

    /** Whether every place in the cube around a panel is loaded, so the cube can be checked at all. */
    public static boolean loaded(Level level, BlockPos panel, Direction right) {
        return level.isLoaded(at(panel, right, 0, 0, 0)) && level.isLoaded(at(panel, right, 2, 2, 2))
                && level.isLoaded(at(panel, right, 0, 2, 2)) && level.isLoaded(at(panel, right, 2, 0, 0));
    }

    /** Every place in the cube that holds the wrong block, for a panel at panel facing right. */
    public static List<Problem> problems(Level level, BlockPos panel, Direction right) {
        List<Problem> out = new ArrayList<>();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos pos = at(panel, right, x, y, z);
                    Role role = role(x, y, z);
                    if (!fits(role, level.getBlockState(pos))) out.add(new Problem(pos, role));
                }
            }
        }
        return out;
    }

    /** The way the panel at panel would face in a whole Forge, trying the way it faces first; null if no way fits. */
    public static @Nullable Direction find(Level level, BlockPos panel, Direction facing) {
        for (Direction right : turns(facing)) {
            if (problems(level, panel, right).isEmpty()) return right;
        }
        return null;
    }

    /** What's wrong with the Forge around a panel, for the way that fits best (the one with the fewest wrong blocks). */
    public static List<Problem> closest(Level level, BlockPos panel, Direction facing) {
        List<Problem> best = null;
        for (Direction right : turns(facing)) {
            List<Problem> problems = problems(level, panel, right);
            if (best == null || problems.size() < best.size()) best = problems;
        }
        return best;
    }

    private static List<Direction> turns(Direction first) {
        return List.of(first, first.getClockWise(), first.getOpposite(), first.getCounterClockWise());
    }

    /** Lights every part of a whole Forge and turns each to face its way (the cube must already be whole). */
    public static void form(Level level, BlockPos panel, Direction right) {
        set(level, panel, right, true);
    }

    /** Puts out every part still standing of a Forge that has stopped being whole. */
    public static void unform(Level level, BlockPos panel, Direction right) {
        set(level, panel, right, false);
    }

    private static void set(Level level, BlockPos panel, Direction right, boolean formed) {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos pos = at(panel, right, x, y, z);
                    Role role = role(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!fits(role, state) || !state.hasProperty(FORMED)) continue;
                    BlockState next = state.setValue(FORMED, formed);
                    if (formed && next.hasProperty(FACING)) next = next.setValue(FACING, facing(role, right));
                    if (next != state) level.setBlock(pos, next, Block.UPDATE_ALL);
                    if (role == Role.POWER || role == Role.INPUT || role == Role.OUTPUT) level.invalidateCapabilities(pos);
                }
            }
        }
    }
}
