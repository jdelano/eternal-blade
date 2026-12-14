package dev.eternalblade.breach;

import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.vault.Canvas;
import dev.eternalblade.vault.Rooms;
import dev.eternalblade.vault.VaultKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * Builds Ada Vane's workshop on the Moon (see {@link AdaWorkshop}), in Stellaris's moon stone and plating where
 * Stellaris is loaded: a plated hall on a levelled foundation, entered through a short passage, with her bench (the
 * chest with her Stabilizer plans, a sign with her note), her books and bed, a burnt-out prototype in a cage, lights in
 * the ceiling, a skylight, solar panels and an antenna on the roof; and in front of it, open to the sky, her Breach pad,
 * a ring of stone where the Stabilizer goes, with a sign saying so. Beside the prototype's cage is the sealed hatch to her
 * bunker, chapter 8's vault, which runs under the hall toward the pad ({@code vault.WorkshopVault}).
 *
 * <p>On the canvas, x runs across (0 to 20), z back from the pad (0) to the hall's back wall (30), y up from the floor
 * (0). The pad's middle is (10, 0, 6).
 */
final class WorkshopBuilder {
    static final int WIDTH = 21, DEPTH = 31;
    /** The pad's middle, on the canvas, and its radius. */
    static final int PAD_X = 10, PAD_Z = 6, PAD_RADIUS = 5;
    private static final int HALL_X1 = 2, HALL_X2 = 18, HALL_Z1 = 16, HALL_Z2 = 30, HALL_TOP = 6;
    /** The burnt-out prototype in its cage, and the hatch to the bunker beside it, on the aisle side. */
    private static final int PROTOTYPE_X = HALL_X2 - 3, PROTOTYPE_Z = HALL_Z1 + 7, HATCH_X = PROTOTYPE_X - 2, HATCH_Z = PROTOTYPE_Z;
    /** How deep the foundation may reach down to meet the ground. */
    private static final int FOOTING = 16;

    private WorkshopBuilder() {}

    /** The canvas a workshop round {@code pad} (the pad's middle, on the floor) facing {@code back} is drawn on. */
    static Canvas canvas(ServerLevel level, BlockPos pad, Direction back) {
        return Canvas.at(level, pad, back, PAD_X, 0, PAD_Z);
    }

    /** The floor's height for a workshop round (x, z): the middle of the ground's heights over its footprint. */
    static int floor(ServerLevel level, BlockPos pad, Direction back) {
        Canvas flat = canvas(level, new BlockPos(pad.getX(), 0, pad.getZ()), back);
        List<Integer> heights = new ArrayList<>();
        for (int x = 0; x < WIDTH; x += 4) {
            for (int z = 0; z < DEPTH; z += 4) {
                BlockPos at = flat.pos(x, 0, z);
                heights.add(Halcyon.groundAt(level, at.getX(), at.getZ()).getY());
            }
        }
        Collections.sort(heights);
        return heights.get(heights.size() / 2);
    }

    static void build(ServerLevel level, BlockPos pad, Direction back, RandomSource random) {
        Canvas c = canvas(level, pad, back);
        BlockState stone = Rooms.block("stellaris:moon_stone", Blocks.STONE);
        BlockState bricks = Rooms.block("stellaris:moon_stone_bricks", Blocks.STONE_BRICKS);
        BlockState polished = Rooms.block("stellaris:polished_moon_stone", Blocks.POLISHED_ANDESITE);
        BlockState chiseled = Rooms.block("stellaris:chiseled_moon_stone", Blocks.CHISELED_STONE_BRICKS);
        BlockState pillar = Rooms.block("stellaris:moon_stone_pillar", Blocks.QUARTZ_PILLAR);
        BlockState plating = Rooms.block("stellaris:titanium_plating_block", Blocks.LIGHT_GRAY_CONCRETE);
        BlockState roof = Rooms.block("stellaris:iron_plating_block", Blocks.IRON_BLOCK);
        BlockState trim = Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();

        // The ground: a level foundation of moon stone down to the land, and nothing above it.
        for (int x = -1; x <= WIDTH; x++) {
            for (int z = -1; z <= DEPTH; z++) {
                for (int y = 1; y <= HALL_TOP + 10; y++) c.air(x, y, z);
                c.set(x, 0, z, stone);
                for (int y = -1; y >= -FOOTING; y--) {
                    BlockState below = c.get(x, y, z);
                    if (!below.isAir() && !below.canBeReplaced()) break;
                    c.set(x, y, z, stone);
                }
            }
        }
        pad(c, polished, chiseled, bricks, pillar, trim);
        // The path from the pad to the hall's door.
        for (int z = PAD_Z + PAD_RADIUS + 1; z < HALL_Z1; z++) {
            for (int x = PAD_X - 1; x <= PAD_X + 1; x++) c.set(x, 0, z, x == PAD_X ? trim : polished);
        }
        hall(c, polished, pillar, plating, roof, trim, random);
        sign(c, PAD_X + 2, 1, PAD_Z + PAD_RADIUS + 2, c.front, "workshop.eternalblade.pad");
        bunker(level, pad, back, random);
    }

    /** Ada's bunker, chapter 8's vault, under the hall: its hatch beside the prototype's cage, the rest toward the pad. */
    static void bunker(ServerLevel level, BlockPos pad, Direction back, RandomSource random) {
        Canvas c = canvas(level, pad, back);
        VaultKind.WORKSHOP.buildAt(level, hatch(level, pad, back), c.front, random);
    }

    /** Where the hatch to the bunker is, in the hall's floor, for a workshop round {@code pad} facing {@code back}. */
    static BlockPos hatch(ServerLevel level, BlockPos pad, Direction back) {
        return canvas(level, pad, back).pos(HATCH_X, 0, HATCH_Z);
    }

    /** The pad: a disc of polished stone round a chiseled middle, a ring of Ada's blue, a rim of bricks, four lights. */
    private static void pad(Canvas c, BlockState polished, BlockState chiseled, BlockState bricks, BlockState pillar, BlockState trim) {
        for (int x = PAD_X - PAD_RADIUS - 1; x <= PAD_X + PAD_RADIUS + 1; x++) {
            for (int z = PAD_Z - PAD_RADIUS - 1; z <= PAD_Z + PAD_RADIUS + 1; z++) {
                double r = Math.hypot(x - PAD_X, z - PAD_Z);
                if (r > PAD_RADIUS + 0.5) continue;
                BlockState floor = r < 0.5 ? chiseled : r < 2.5 && r >= 1.5 ? trim : r > PAD_RADIUS - 0.5 ? bricks : polished;
                c.set(x, 0, z, floor);
            }
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int x = PAD_X + d.getStepX() * PAD_RADIUS, z = PAD_Z + d.getStepZ() * PAD_RADIUS;
            if (d.getStepZ() > 0) continue; // the path comes in on the hall's side
            c.set(x, 1, z, pillar);
            c.set(x, 2, z, Rooms.facing(Blocks.END_ROD.defaultBlockState(), Direction.UP));
        }
    }

    /** The hall, its passage, and what's in it. */
    private static void hall(Canvas c, BlockState polished, BlockState pillar, BlockState plating, BlockState roof, BlockState trim,
                             RandomSource random) {
        c.room(HALL_X1, 0, HALL_Z1, HALL_X2, HALL_TOP, HALL_Z2, plating, polished, roof);
        for (int z = HALL_Z1 + 1; z < HALL_Z2; z++) c.set(PAD_X, 0, z, trim);
        // Corners and a skylight.
        for (int x : new int[] {HALL_X1, HALL_X2}) {
            for (int z : new int[] {HALL_Z1, HALL_Z2}) c.fill(x, 1, z, x, HALL_TOP, z, pillar);
        }
        for (int z = HALL_Z1 + 2; z <= HALL_Z2 - 2; z++) {
            for (int x = PAD_X - 1; x <= PAD_X + 1; x++) c.set(x, HALL_TOP, z, Blocks.GLASS.defaultBlockState());
        }
        // Windows: on the sides, and two in front looking out at the pad.
        BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
        for (int z = HALL_Z1 + 3; z <= HALL_Z2 - 3; z += 4) {
            for (int y = 2; y <= 3; y++) {
                c.set(HALL_X1, y, z, Blocks.GLASS.defaultBlockState());
                c.set(HALL_X2, y, z, Blocks.GLASS.defaultBlockState());
            }
        }
        for (int x : new int[] {PAD_X - 4, PAD_X + 4}) {
            for (int y = 2; y <= 3; y++) c.set(x, y, HALL_Z1, Blocks.GLASS.defaultBlockState());
        }
        // The way in: a doorway, a short passage between two walls, and a second door.
        c.air(PAD_X, 1, HALL_Z1);
        c.air(PAD_X, 2, HALL_Z1);
        for (int z = HALL_Z1 + 1; z <= HALL_Z1 + 3; z++) {
            for (int y = 1; y <= 3; y++) {
                c.set(PAD_X - 2, y, z, plating);
                c.set(PAD_X + 2, y, z, plating);
            }
            c.set(PAD_X - 1, 4, z, plating);
            c.set(PAD_X, 4, z, plating);
            c.set(PAD_X + 1, 4, z, plating);
        }
        for (int x = PAD_X - 1; x <= PAD_X + 1; x++) {
            for (int y = 1; y <= 3; y++) c.set(x, y, HALL_Z1 + 3, plating);
        }
        BlockState door = Blocks.WAXED_COPPER_DOOR.defaultBlockState();
        Rooms.door(c, PAD_X, 1, HALL_Z1, door);
        Rooms.door(c, PAD_X, 1, HALL_Z1 + 3, door);
        // Lights in the ceiling.
        for (int x = HALL_X1 + 3; x <= HALL_X2 - 3; x += 5) {
            for (int z = HALL_Z1 + 5; z <= HALL_Z2 - 2; z += 4) {
                if (Math.abs(x - PAD_X) > 1) c.set(x, HALL_TOP, z, Blocks.SEA_LANTERN.defaultBlockState());
            }
        }
        // Ada's bench along the back wall: her tables, the chest with her plans, her note over it.
        int bench = HALL_Z2 - 1;
        c.set(4, 1, bench, Blocks.CRAFTING_TABLE.defaultBlockState());
        c.set(5, 1, bench, Rooms.facing(Blocks.SMITHING_TABLE.defaultBlockState(), c.front));
        Rooms.container(c, 6, 1, bench, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, c.front),
                Rooms.loot("chests/ada_workshop"), random);
        c.set(7, 1, bench, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        c.set(8, 1, bench, Rooms.facing(Blocks.LECTERN.defaultBlockState(), c.front));
        wallSign(c, 6, 3, bench, "workshop.eternalblade.bench");
        // Her books, a lamp, and her bed, along the left wall.
        for (int z = HALL_Z1 + 5; z <= HALL_Z1 + 8; z++) {
            c.set(HALL_X1 + 1, 1, z, Blocks.BOOKSHELF.defaultBlockState());
            c.set(HALL_X1 + 1, 2, z, Blocks.BOOKSHELF.defaultBlockState());
        }
        c.set(HALL_X1 + 1, 1, HALL_Z1 + 10, Blocks.POTTED_DEAD_BUSH.defaultBlockState());
        bed(c, HALL_X1 + 1, HALL_Z2 - 3);
        // Her first Stabilizer, burnt out, in a cage on the right.
        int px = PROTOTYPE_X, pz = PROTOTYPE_Z;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                c.set(px + dx, 1, pz + dz, Blocks.IRON_BARS.defaultBlockState());
                c.set(px + dx, 2, pz + dz, Blocks.IRON_BARS.defaultBlockState());
            }
        }
        c.set(px, 1, pz, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        c.set(px, 2, pz, Blocks.IRON_CHAIN.defaultBlockState());
        c.set(px, 3, pz, Blocks.IRON_CHAIN.defaultBlockState());
        sign(c, px, 1, pz - 2, c.front, "workshop.eternalblade.prototype");
        // On the roof: solar panels, and an antenna in the corner.
        for (int x = HALL_X1 + 1; x <= HALL_X2 - 1; x++) {
            if (Math.abs(x - PAD_X) <= 1) continue;
            for (int z = HALL_Z1 + 2; z <= HALL_Z2 - 4; z += 3) c.set(x, HALL_TOP + 1, z, Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
        }
        for (int y = HALL_TOP + 1; y <= HALL_TOP + 5; y++) c.set(HALL_X2 - 1, y, HALL_Z2 - 1, Blocks.LIGHTNING_ROD.defaultBlockState());
        c.set(HALL_X2 - 1, HALL_TOP + 6, HALL_Z2 - 1, Rooms.facing(Blocks.END_ROD.defaultBlockState(), Direction.UP));
    }

    private static void bed(Canvas c, int x, int z) {
        BlockState foot = Blocks.LIGHT_BLUE_BED.defaultBlockState().setValue(BedBlock.FACING, c.back).setValue(BedBlock.PART, BedPart.FOOT);
        c.set(x, 1, z, foot);
        c.set(x, 1, z + 1, foot.setValue(BedBlock.PART, BedPart.HEAD));
    }

    /** A waxed sign on the wall behind (x, y, z), facing into the room, with four lines from the lang file. */
    private static void wallSign(Canvas c, int x, int y, int z, String key) {
        c.set(x, y, z, Rooms.facing(Blocks.SPRUCE_WALL_SIGN.defaultBlockState(), c.front));
        write(c, x, y, z, key);
    }

    /** A waxed standing sign at (x, y, z), its face toward {@code toward}. */
    private static void sign(Canvas c, int x, int y, int z, Direction toward, String key) {
        BlockState sign = Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, toward.get2DDataValue() * 4);
        c.set(x, y, z, sign);
        write(c, x, y, z, key);
    }

    private static void write(Canvas c, int x, int y, int z, String key) {
        if (!(c.level.getBlockEntity(c.pos(x, y, z)) instanceof SignBlockEntity entity)) return;
        SignText text = entity.getFrontText();
        for (int line = 0; line < 4; line++) text = text.setMessage(line, Component.translatable(key + "." + (line + 1)));
        entity.setText(text, true);
        entity.setWaxed(true);
        c.level.sendBlockUpdated(entity.getBlockPos(), entity.getBlockState(), entity.getBlockState(), Block.UPDATE_CLIENTS);
    }
}
