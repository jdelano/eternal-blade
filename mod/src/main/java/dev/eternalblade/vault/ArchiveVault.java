package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;

/**
 * Dov Arkell's Archive, under the middle of an ancient city. Deepslate stairs lead down from the city's floor into a
 * reading room lined with shelves, which the sculk has got into: its shriekers can still call the Warden, and its
 * sensors listen for footsteps. The vault beyond is the Archive itself, walled in books.
 */
final class ArchiveVault {
    private static final int DEPTH = 9;
    private static final int FRONT = -DEPTH - 1;
    private static final int TOP = 12;

    private ArchiveVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        if (host.start() != null) {
            // The city's middle piece: its floor is two blocks above its bottom, and its portal is in the middle.
            BoundingBox middle = host.start().getPieces().getFirst().getBoundingBox();
            BlockPos center = new BlockPos(middle.getCenter().getX(), middle.minY() + 2, middle.getCenter().getZ());
            Spots.Spot found = Spots.find(level, center, 6, 24, middle.minY() + 1, middle.minY() + 4, random,
                    (pos, direction) -> Spots.stairsFit(level, pos, direction, FRONT, TOP));
            // If the floor isn't where the city's templates put it (another mod's city, say), any floor in the piece.
            if (found == null) found = Spots.find(level, center, 0, 24, middle.minY(), middle.maxY() - 4, random,
                    (pos, direction) -> Spots.stairsFit(level, pos, direction, FRONT, TOP));
            if (found == null) return null;
            spot = found.pos();
            back = found.back();
        }
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, FRONT - top + 1);

        BlockState bricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState tiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState polished = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState sculk = Blocks.SCULK.defaultBlockState();
        BlockState soulLantern = Blocks.SOUL_LANTERN.defaultBlockState();

        // The reading room: shelves down both walls between deepslate pillars, sculk spreading over the floor.
        Rooms.antechamber(c, DEPTH, bricks, tiles, bricks);
        for (int z = FRONT + 1; z <= -1; z++) {
            boolean pillar = (z - FRONT) % 3 == 1;
            for (int x = 1; x <= 9; x += 8) {
                if (pillar) {
                    c.fill(x, 2, z, x, 5, z, polished);
                } else {
                    for (int y = 2; y <= 4; y++) {
                        boolean chiseled = random.nextInt(3) == 0;
                        c.set(x, y, z, chiseled ? Rooms.facing(Blocks.CHISELED_BOOKSHELF.defaultBlockState(), x == 1 ? c.right : c.left)
                                .setValue(ChiseledBookShelfBlock.SLOT_0_OCCUPIED, random.nextBoolean())
                                .setValue(ChiseledBookShelfBlock.SLOT_4_OCCUPIED, random.nextBoolean()) : shelf);
                    }
                }
            }
            for (int x = 2; x <= 8; x++) {
                if (random.nextInt(3) == 0) c.set(x, 1, z, sculk);
            }
        }
        c.set(5, 5, -3, soulLantern.setValue(LanternBlock.HANGING, true));
        c.set(5, 5, -7, soulLantern.setValue(LanternBlock.HANGING, true));
        BlockState shrieker = Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, true);
        c.set(3, 1, -4, sculk);
        c.set(3, 2, -4, shrieker);
        c.set(7, 1, -7, sculk);
        c.set(7, 2, -7, shrieker);
        c.set(7, 2, -2, Blocks.SCULK_SENSOR.defaultBlockState());
        c.set(3, 2, -8, Blocks.SCULK_SENSOR.defaultBlockState());
        BlockState candles = Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true);
        c.set(3, 2, -1, candles);
        c.set(7, 2, -5, candles.setValue(CandleBlock.CANDLES, 2));

        Rooms.stairs(c, FRONT, top, Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState(), bricks, tiles);

        Palette palette = new Palette(shelf, polished, tiles, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), soulLantern, true,
                Blocks.SCULK_CATALYST.defaultBlockState(), Blocks.DARK_OAK_WALL_SIGN);
        return Rooms.vault(c, VaultKind.ARCHIVE, palette, random);
    }
}
