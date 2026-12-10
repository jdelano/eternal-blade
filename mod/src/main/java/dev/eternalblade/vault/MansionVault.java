package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.jspecify.annotations.Nullable;

/**
 * Mirela Ost's vault, the mansion's last secret room. A trapdoor in the ground floor, near the middle of the house,
 * opens on a ladder down to a hidden gallery: dark oak, bookshelves, a red runner and cobwebs, with an evoker and two
 * vindicators waiting. The vault at the end of it is panelled to match.
 */
final class MansionVault {
    private static final int DEPTH = 9;
    private static final int TOP = 13;

    private MansionVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        if (host.start() != null) {
            BoundingBox box = host.start().getBoundingBox();
            int ground = box.maxY();
            for (StructurePiece piece : host.start().getPieces()) ground = Math.min(ground, piece.getBoundingBox().minY());
            BlockPos center = new BlockPos(box.getCenter().getX(), ground, box.getCenter().getZ());
            Spots.Spot found = Spots.find(level, center, 0, 40, ground - 1, ground + 2, random,
                    (pos, direction) -> Spots.roofed(level, pos) && Spots.shaftFits(level, pos));
            if (found == null) found = Spots.find(level, center, 0, 40, ground - 1, ground + 12, random,
                    (pos, direction) -> Spots.roofed(level, pos) && Spots.shaftFits(level, pos));
            if (found == null) return null;
            spot = found.pos();
            back = found.back();
        }
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, -DEPTH);

        BlockState planks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();
        BlockState shelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState lantern = Blocks.LANTERN.defaultBlockState();

        // The gallery: panelled walls with bookshelves between log pillars, a runner down the middle.
        Rooms.antechamber(c, DEPTH, planks, planks, planks);
        for (int z = -DEPTH; z <= -1; z++) {
            boolean pillar = (z + 1) % 4 == 0;
            for (int x = 1; x <= 9; x += 8) {
                if (pillar) c.fill(x, 2, z, x, 5, z, log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
                else if (z > -DEPTH) c.fill(x, 2, z, x, 4, z, shelf);
            }
            if (z > -DEPTH) c.set(5, 2, z, Blocks.RED_CARPET.defaultBlockState());
        }
        c.set(5, 5, -3, lantern.setValue(LanternBlock.HANGING, true));
        c.set(5, 5, -7, lantern.setValue(LanternBlock.HANGING, true));
        BlockState web = Blocks.COBWEB.defaultBlockState();
        c.set(2, 5, -1, web);
        c.set(8, 5, -2, web);
        c.set(2, 5, -DEPTH, web);
        c.set(8, 4, -DEPTH, web);

        // The way down: a ladder in a stone shaft under the house, and a trapdoor set flush with its floor.
        Rooms.shaft(c, -DEPTH, top, Blocks.COBBLESTONE.defaultBlockState(), Blocks.LADDER.defaultBlockState());
        c.set(5, top, -DEPTH, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, c.back)
                .setValue(TrapDoorBlock.HALF, Half.TOP).setValue(TrapDoorBlock.OPEN, false));
        for (int y = top + 1; y <= top + 2; y++) {
            if (c.get(5, y, -DEPTH).is(BlockTags.WOOL_CARPETS)) c.air(5, y, -DEPTH);
        }

        Palette palette = new Palette(planks, Blocks.BIRCH_PLANKS.defaultBlockState(), planks,
                Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), lantern, true, Blocks.RED_WOOL.defaultBlockState(),
                Blocks.DARK_OAK_WALL_SIGN);
        BlockPos door = Rooms.vault(c, VaultKind.MANSION, palette, random);
        Rooms.guard(level, "minecraft:evoker", c.pos(5, 2, -2));
        Rooms.guard(level, "minecraft:vindicator", c.pos(3, 2, -5));
        Rooms.guard(level, "minecraft:vindicator", c.pos(7, 2, -6));
        return door;
    }
}
