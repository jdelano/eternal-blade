package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;

/**
 * Tobias Krell's vault, sunk in lava below a Nether fortress. A hole ringed in red nether brick opens in the middle of
 * the fortress's first crossing, and below it a shaft drops into a cistern of lava twenty blocks deep, walled with
 * basalt where it meets open air. The vault sits on the cistern's floor in a casing of blackstone and gold, its door
 * on a ledge: only a player who can swim in lava, and see in it, gets there.
 */
final class FortressVault {
    private static final int RADIUS = 9;
    /** How deep the cistern is below the lava sea. */
    private static final int DEPTH = 23;

    private FortressVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos center = host.anchor();
        int deck = center.getY();
        if (host.start() != null) {
            BoundingBox crossing = host.start().getPieces().getFirst().getBoundingBox();
            center = crossing.getCenter();
            deck = crossing.minY() + 4;
        }
        int sea = level.getSeaLevel() - 1;
        if (deck <= sea + 4) sea = deck - 5; // a "here" vault out of the Nether: under the player's feet
        int bottom = Math.max(level.getMinY() + 6, sea - DEPTH);
        int cx = center.getX();
        int cz = center.getZ();
        BlockState air = Rooms.AIR;
        BlockState lava = Blocks.LAVA.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);

        // The hole in the deck, ringed in red nether brick, and the shaft below it down to the lava.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    set(level, cx + dx, deck, cz + dz, Blocks.RED_NETHER_BRICKS.defaultBlockState());
                    continue;
                }
                for (int y = sea + 1; y <= deck; y++) set(level, cx + dx, y, cz + dz, air);
            }
        }

        // The cistern: lava down to its floor, kept in by basalt wherever it would spill into open air.
        int ring = (RADIUS + 1) * (RADIUS + 1) + 1;
        for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
            for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
                int d = dx * dx + dz * dz;
                if (d > ring) continue;
                boolean inside = d <= RADIUS * RADIUS;
                for (int y = bottom - 1; y <= sea; y++) {
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    if (inside && y >= bottom) Canvas.place(level, pos, lava, false);
                    else if (Spots.open(level, pos)) Canvas.place(level, pos, basalt, false);
                }
            }
        }

        // The vault on the cistern's floor, cased in blackstone (some of it gilded) with a ledge at its door.
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        Canvas c = Canvas.at(level, new BlockPos(cx, bottom + 1, cz), back, 5, 0, 5);
        BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState();
        BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        for (int x = -1; x <= 11; x++) {
            for (int y = -1; y <= 8; y++) {
                for (int z = -1; z <= 11; z++) {
                    if (x > -1 && x < 11 && y > -1 && y < 8 && z > -1 && z < 11) continue;
                    BlockState casing = random.nextInt(10) == 0 ? gilded : bricks;
                    if (y == 8 && random.nextInt(5) == 0) casing = magma;
                    c.set(x, y, z, casing);
                }
            }
        }
        c.fill(4, 1, -2, 6, 1, -1, bricks);
        c.fill(5, 2, -1, 5, 3, -1, lava);
        Palette palette = new Palette(bricks, Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                Blocks.POLISHED_BASALT.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(), false, gilded, Blocks.CRIMSON_WALL_SIGN);
        return Rooms.vault(c, VaultKind.FORTRESS, palette, random);
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        Canvas.place(level, new BlockPos(x, y, z), state, false);
    }
}
