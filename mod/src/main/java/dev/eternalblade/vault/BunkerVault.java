package dev.eternalblade.vault;

import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Oren Vask's bunker, under the bottom of a Dungeon Crawl dungeon. A ladder from the dungeon's lowest floor drops into
 * a concrete entry room; a corridor runs past a lab (where the Leadheart Filter's Schematic is) and a bunk room to a
 * sealed door that only a Nether Star opens. Past it is the reactor hall, its core still running and still hot, and at
 * the far end of the hall, the vault. The hall is sealed as the vault is, in Meridian bricks nothing breaks, so no one
 * digs around the star door (John's son did).
 *
 * <p>Laid out along +z: the entry room (z -33 to -26), the corridor (-26 to -17) with the lab to its left and the bunk
 * room to its right, the hall (-17 to 0), the vault (0 to 10).
 */
final class BunkerVault {
    private static final int SHAFT = -32;
    private static final int TOP = 14;
    private static final ResourceKey<LootTable> LAB = Rooms.loot("chests/bunker_lab");
    private static final ResourceKey<LootTable> SUPPLIES = Rooms.loot("chests/bunker_supplies");

    private BunkerVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        if (host.start() != null) {
            BoundingBox box = host.start().getBoundingBox();
            BlockPos center = new BlockPos(box.getCenter().getX(), box.minY(), box.getCenter().getZ());
            Spots.Spot found = Spots.find(level, center, 0, 40, box.minY(), box.minY() + 10, random,
                    (pos, direction) -> Spots.roofed(level, pos) && Spots.shaftFits(level, pos));
            // The dungeon's lowest floor should be near the bottom of its box; if not, its lowest floor anywhere.
            for (int y = box.minY() + 11; found == null && y <= box.maxY() - 4; y += 10) {
                found = Spots.find(level, center, 0, 40, y, y + 9, random, (pos, direction) -> Spots.roofed(level, pos) && Spots.shaftFits(level, pos));
            }
            if (found == null) return null;
            spot = found.pos();
            back = found.back();
        }
        int top = Math.max(8, Math.min(TOP, spot.getY() - level.getMinY() - 2));
        Canvas c = Canvas.at(level, spot, back, 5, top, SHAFT);

        BlockState wall = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
        BlockState floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState ceiling = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState light = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState iron = Blocks.IRON_BLOCK.defaultBlockState();
        BlockState web = Blocks.COBWEB.defaultBlockState();

        // The rooms, the hall first: the corridor and side rooms share its walls and each other's. Its shell goes in before it.
        c.room(-5, 0, -17, 15, 11, 1, ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState(), ModBlocks.MERIDIAN_STONE.get().defaultBlockState(),
                ModBlocks.MERIDIAN_STONE.get().defaultBlockState());
        c.room(-4, 1, -17, 14, 10, 0, wall, floor, ceiling);
        c.room(1, 1, -33, 9, 6, -26, wall, floor, ceiling);
        c.room(-5, 1, -26, 3, 5, -18, wall, floor, ceiling);
        c.room(7, 1, -26, 15, 5, -18, wall, floor, ceiling);
        c.room(3, 1, -26, 7, 5, -17, wall, floor, ceiling);
        // The hall's front wall, which the star door stands in, is part of the shell.
        c.fill(-5, 0, -17, 15, 11, -17, ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState());
        c.fill(4, 2, -26, 6, 4, -26, Rooms.AIR);
        c.fill(3, 2, -22, 3, 3, -22, Rooms.AIR);
        c.fill(7, 2, -22, 7, 3, -22, Rooms.AIR);

        // The entry room, and the ladder up to the dungeon.
        c.set(3, 6, -29, light);
        c.set(7, 6, -29, light);
        Rooms.shaft(c, SHAFT, top, wall, Blocks.LADDER.defaultBlockState());

        // The corridor, with hazard stripes before the star door.
        c.set(5, 5, -24, light);
        c.set(5, 5, -20, light);
        for (int x = 4; x <= 6; x++) {
            for (int z = -19; z <= -18; z++) c.set(x, 1, z, stripe(x, z));
        }

        // The lab: a bench along the back wall, and the chest with the Schematic.
        c.set(-1, 5, -22, light);
        c.set(-3, 2, -25, Blocks.CAULDRON.defaultBlockState());
        c.set(-2, 2, -25, Blocks.BREWING_STAND.defaultBlockState());
        c.set(-1, 2, -25, Blocks.CRAFTING_TABLE.defaultBlockState());
        c.set(0, 2, -25, Rooms.facing(Blocks.LECTERN.defaultBlockState(), c.back));
        Rooms.container(c, -4, 2, -22, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, c.right), LAB, random);
        c.set(2, 4, -25, web);
        c.set(-4, 4, -19, web);

        // The bunk room: three beds and the supply barrels.
        c.set(11, 5, -22, light);
        for (int z = -25; z <= -19; z += 2) {
            if (z == -21) continue;
            BlockState bed = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, c.right);
            c.set(13, 2, z, bed.setValue(BedBlock.PART, BedPart.FOOT));
            c.set(14, 2, z, bed.setValue(BedBlock.PART, BedPart.HEAD));
        }
        Rooms.container(c, 8, 2, -25, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), SUPPLIES, random);
        Rooms.container(c, 8, 2, -19, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), SUPPLIES, random);
        c.set(14, 4, -25, web);

        // The hall: lights in the ceiling, pipes in the corners, and the reactor in the middle in a ring of stripes.
        for (int x = 0; x <= 10; x += 5) {
            for (int z = -14; z <= -4; z += 5) {
                if (x != 5 || z != -9) c.set(x, 10, z, light);
            }
        }
        for (int x = -3; x <= 13; x += 16) {
            for (int z = -16; z <= -1; z += 15) c.fill(x, 2, z, x, 9, z, Blocks.IRON_BARS.defaultBlockState());
        }
        for (int x = 2; x <= 8; x++) {
            for (int z = -12; z <= -6; z++) {
                if (x == 2 || x == 8 || z == -12 || z == -6) c.set(x, 1, z, stripe(x, z));
            }
        }
        c.fill(4, 2, -10, 6, 2, -8, iron);
        c.fill(4, 6, -10, 6, 6, -8, iron);
        for (int x = 4; x <= 6; x++) {
            for (int z = -10; z <= -8; z++) {
                boolean corner = x != 5 && z != -9;
                boolean middle = x == 5 && z == -9;
                if (middle) continue;
                c.fill(x, 3, z, x, 5, z, corner ? iron : Blocks.LIME_STAINED_GLASS.defaultBlockState());
            }
        }
        c.set(5, 3, -9, Blocks.VERDANT_FROGLIGHT.defaultBlockState());
        c.set(5, 4, -9, ModBlocks.REACTOR_CORE.get().defaultBlockState());
        c.set(5, 5, -9, Blocks.VERDANT_FROGLIGHT.defaultBlockState());
        c.fill(5, 7, -9, 5, 9, -9, Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y));

        Palette palette = new Palette(Blocks.WHITE_CONCRETE.defaultBlockState(), floor, ceiling,
                Blocks.GRAY_CONCRETE.defaultBlockState(), light, false, Blocks.VERDANT_FROGLIGHT.defaultBlockState(),
                Blocks.BIRCH_WALL_SIGN);
        BlockPos door = Rooms.vault(c, VaultKind.BUNKER, palette, random);
        Rooms.door(c, 5, 2, -17, ModBlocks.STAR_DOOR.get().defaultBlockState());
        return door;
    }

    /** Yellow and black, alternating. */
    private static BlockState stripe(int x, int z) {
        return ((x + z) & 1) == 0 ? Blocks.YELLOW_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
    }
}
