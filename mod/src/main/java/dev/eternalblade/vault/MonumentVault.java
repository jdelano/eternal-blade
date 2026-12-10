package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;

/**
 * Corin Hale's vault, under an ocean monument. A shaft in the floor of the core room (beside the gold) drops into a
 * flooded antechamber of prismarine; the vault beyond is flooded too, which the Tidewalker's Astrolabe makes easy.
 * Guardians keep the antechamber, and the monument's elder guardians bring Mining Fatigue on the way down.
 */
final class MonumentVault {
    private static final int DEPTH = 6;
    private static final int TOP = 14;

    private MonumentVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        if (host.start() != null) {
            BoundingBox box = host.start().getBoundingBox();
            BlockPos gold = gold(level, box);
            BlockPos center = gold != null ? gold : box.getCenter();
            // The core room's floor is four blocks below its gold; without the gold (mined out), any floor will do.
            int minY = gold != null ? gold.getY() - 5 : box.minY();
            int maxY = gold != null ? gold.getY() - 3 : box.maxY() - 4;
            Spots.Spot found = Spots.find(level, center, gold != null ? 3 : 0, 24, minY, maxY, random,
                    (pos, direction) -> Spots.shaftFits(level, pos));
            if (found == null) return null;
            spot = found.pos();
            back = found.back();
        }
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, -DEPTH);
        c.flood = true;

        BlockState prismarine = Blocks.PRISMARINE.defaultBlockState();
        BlockState bricks = Blocks.PRISMARINE_BRICKS.defaultBlockState();
        BlockState dark = Blocks.DARK_PRISMARINE.defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();

        Rooms.antechamber(c, DEPTH, prismarine, dark, bricks);
        for (int z = -DEPTH; z <= -1; z += DEPTH - 1) {
            c.fill(1, 2, z, 1, 5, z, dark);
            c.fill(9, 2, z, 9, 5, z, dark);
        }
        c.set(3, 6, -2, lantern);
        c.set(7, 6, -2, lantern);
        c.set(3, 6, -5, lantern);
        c.set(7, 6, -5, lantern);
        // Wet sponge in the walls, and sea pickles glowing in the corners.
        c.set(1, 3, -3, Blocks.WET_SPONGE.defaultBlockState());
        c.set(9, 4, -4, Blocks.WET_SPONGE.defaultBlockState());
        BlockState pickles = Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.PICKLES, 4);
        c.set(2, 2, -1, pickles);
        c.set(8, 2, -1, pickles);
        c.set(2, 2, -DEPTH, pickles.setValue(SeaPickleBlock.PICKLES, 3));
        c.set(8, 2, -DEPTH, pickles.setValue(SeaPickleBlock.PICKLES, 2));

        Rooms.shaft(c, -DEPTH, top, dark, null);
        Palette palette = new Palette(bricks, dark, prismarine, prismarine, lantern, false, lantern, Blocks.DARK_OAK_WALL_SIGN);
        BlockPos door = Rooms.vault(c, VaultKind.MONUMENT, palette, random);
        Rooms.guard(level, "minecraft:guardian", c.pos(3, 3, -3));
        Rooms.guard(level, "minecraft:guardian", c.pos(7, 3, -4));
        return door;
    }

    /** The middle of the core room's gold, or null if it's gone. */
    private static @Nullable BlockPos gold(ServerLevel level, BoundingBox box) {
        long x = 0;
        long y = Long.MAX_VALUE;
        long z = 0;
        int count = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int bx = box.minX(); bx <= box.maxX(); bx++) {
            for (int bz = box.minZ(); bz <= box.maxZ(); bz++) {
                for (int by = box.minY(); by <= box.maxY(); by++) {
                    if (!level.getBlockState(pos.set(bx, by, bz)).is(Blocks.GOLD_BLOCK)) continue;
                    x += bx;
                    z += bz;
                    y = Math.min(y, by);
                    count++;
                }
            }
        }
        if (count == 0) return null;
        return new BlockPos((int) Math.round((double) x / count), (int) y, (int) Math.round((double) z / count));
    }
}
