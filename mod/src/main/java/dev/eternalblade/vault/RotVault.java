package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Petra Quill's vault, deep in the Undergarden's Infected Depths among the rotspawn. Four dreadrock pillars topped
 * with lanterns stand around a stairway in the cave floor, in a patch of coarse deepsoil and utherium. It leads down to
 * a ruined antechamber of cracked depthrock with rotwalkers in it, and the vault beyond is clean: Petra kept the rot
 * out, and the Purity Censer is how a player gets in through it.
 */
final class RotVault {
    static final ResourceKey<Level> UNDERGARDEN = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("undergarden", "undergarden"));
    static final ResourceKey<Biome> INFECTED_DEPTHS = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("undergarden", "infected_depths"));
    /** The size of a region, in chunks: each region with some Infected Depths in it gets one vault. */
    static final int REGION = 16;
    private static final int DEPTH = 6;
    private static final int FRONT = -DEPTH - 1;
    private static final int TOP = 10;

    private RotVault() {}

    /**
     * Where in a region of the Undergarden to put Petra's vault: the first of 25 points spread over it (in an order
     * fixed by the world's seed) that's in the Infected Depths at some height, or null if none is. Read from the
     * biome layout alone, so it works before the region's chunks exist.
     */
    static @Nullable BlockPos anchor(ServerLevel level, int regionX, int regionZ) {
        BiomeSource biomes = level.getChunkSource().getGenerator().getBiomeSource();
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        RandomSource random = RandomSource.create(level.getSeed() ^ regionX * 341873128712L ^ regionZ * 132897987541L ^ 0x2B07L);
        int size = REGION * 16;
        int cell = (size - 64) / 5;
        int[] order = new int[25];
        for (int i = 0; i < 25; i++) order[i] = i;
        for (int i = 24; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        for (int index : order) {
            int x = regionX * size + 32 + (index % 5) * cell + random.nextInt(cell);
            int z = regionZ * size + 32 + (index / 5) * cell + random.nextInt(cell);
            for (int y = -48; y <= -8; y += 8) {
                if (biomes.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), sampler).is(INFECTED_DEPTHS)) {
                    return new BlockPos(x, y, z);
                }
            }
        }
        return null;
    }

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        if (host.facing() == null) {
            BlockPos anchor = host.anchor();
            int minY = Math.max(level.getMinY() + TOP + 4, anchor.getY() - 20);
            Spots.Spot found = Spots.find(level, anchor, 0, 32, minY, anchor.getY() + 20, random, (pos, direction) ->
                    level.getBiome(pos.above()).is(INFECTED_DEPTHS) && Spots.stairsFit(level, pos, direction, FRONT, TOP));
            if (found == null) return null;
            spot = found.pos();
            back = found.back();
        }
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, FRONT - top + 1);

        BlockState depthrockBricks = Rooms.block("undergarden:depthrock_bricks", Blocks.STONE_BRICKS);
        BlockState cracked = Rooms.block("undergarden:cracked_depthrock_bricks", Blocks.CRACKED_STONE_BRICKS);
        BlockState chiseled = Rooms.block("undergarden:chiseled_depthrock_bricks", Blocks.CHISELED_STONE_BRICKS);
        BlockState dreadrockBricks = Rooms.block("undergarden:dreadrock_bricks", Blocks.DEEPSLATE_BRICKS);
        BlockState dreadrockStairs = Rooms.block("undergarden:dreadrock_brick_stairs", Blocks.DEEPSLATE_BRICK_STAIRS);
        BlockState deepsoil = Rooms.block("undergarden:coarse_deepsoil", Blocks.COARSE_DIRT);
        BlockState utherium = Rooms.block("undergarden:utherium_growth", Blocks.AIR);
        BlockState gloomLantern = Rooms.block("undergarden:gloom_o_lantern", Blocks.JACK_O_LANTERN);
        BlockState shardLantern = Rooms.block("undergarden:shard_o_lantern", Blocks.JACK_O_LANTERN);
        BlockState cloggrumLantern = Rooms.block("undergarden:cloggrum_lantern", Blocks.LANTERN);

        // The antechamber: old depthrock, half of it cracked, with the rot creeping in over the floor.
        Rooms.antechamber(c, DEPTH, depthrockBricks, dreadrockBricks, depthrockBricks);
        for (int x = 1; x <= 9; x++) {
            for (int y = 1; y <= 6; y++) {
                for (int z = FRONT; z <= -1; z++) {
                    boolean shell = x == 1 || x == 9 || z == FRONT || y == 1 || y == 6;
                    if (shell && y > 1 && random.nextInt(3) == 0) c.set(x, y, z, cracked);
                    if (y == 1 && x > 1 && x < 9 && z > FRONT && random.nextInt(4) == 0) c.set(x, y, z, deepsoil);
                }
            }
        }
        for (int x = 2; x <= 8; x += 6) {
            c.fill(x, 2, -1, x, 5, -1, chiseled);
            c.fill(x, 2, FRONT + 1, x, 5, FRONT + 1, chiseled);
        }
        c.set(5, 5, -3, Rooms.with(cloggrumLantern, "hanging", true));
        Rooms.stairs(c, FRONT, top, dreadrockStairs, dreadrockBricks, depthrockBricks);

        // The shrine on the cave floor: a lantern-topped pillar at each corner of the stairway, in a patch of rot.
        int head = FRONT - top;
        for (int x = 2; x <= 8; x += 6) {
            for (int z = head - 1; z <= head + 4; z += 5) {
                c.set(x, top, z, dreadrockBricks);
                c.fill(x, top + 1, z, x, top + 3, z, dreadrockBricks);
                c.set(x, top + 4, z, Rooms.facing(random.nextBoolean() ? gloomLantern : shardLantern, c.front));
            }
        }
        for (int x = 0; x <= 10; x++) {
            for (int z = head - 4; z <= head + 7; z++) {
                if (x >= 3 && x <= 7 && z >= head && z <= head + 3) continue;
                BlockPos ground = c.pos(x, top, z);
                if (!Spots.standable(level, ground) || random.nextInt(3) != 0) continue;
                Canvas.place(level, ground, deepsoil, false);
                if (!utherium.isAir() && random.nextInt(4) == 0) Canvas.place(level, ground.above(), utherium, false);
            }
        }

        Palette palette = new Palette(Rooms.block("undergarden:depthrock_tiles", Blocks.DEEPSLATE_TILES),
                Rooms.block("undergarden:polished_depthrock", Blocks.POLISHED_DEEPSLATE),
                Rooms.block("undergarden:cloggrum_tiles", Blocks.DEEPSLATE_TILES),
                Rooms.block("undergarden:cloggrum_pillar", Blocks.POLISHED_BASALT),
                cloggrumLantern, true, shardLantern,
                Rooms.block("undergarden:smogstem_wall_sign", Blocks.DARK_OAK_WALL_SIGN).getBlock());
        BlockPos door = Rooms.vault(c, VaultKind.ROT, palette, random);
        Rooms.guard(level, "undergarden:rotwalker", c.pos(3, 2, -3));
        Rooms.guard(level, "undergarden:rotwalker", c.pos(7, 2, -4));
        Rooms.guard(level, "undergarden:rotbelcher", c.pos(5, top + 1, head - 1));
        return door;
    }
}
