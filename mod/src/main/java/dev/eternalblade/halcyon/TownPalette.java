package dev.eternalblade.halcyon;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.Nullable;

/**
 * What a ruined town is built of, to suit the land it stands in. The houses are timber frames (logs at the corners)
 * on a stone footing, so a tornado passing through one leaves Twisted Wood behind.
 *
 * @param log       the frame's corner posts
 * @param wall      the walls above the footing
 * @param base      the footing: the course of wall on the floor, and the foundations under it
 * @param baseAlt   the footing's weathered blocks, mixed in
 * @param roof      the roof's stairs
 * @param roofFill  the gable ends and the ridge
 * @param flatRoof  a flat roof's slabs, for the dry lands: null for a pitched roof
 * @param floor     the houses' floors
 * @param fence     fence posts: the well's and the signposts'
 * @param door      the houses' doors
 * @param hatch     the storm cellar's hatch
 * @param sign      standing signs
 * @param wallSign  signs on walls
 * @param road      paths where the ground isn't soil (dirt paths are made on soil)
 */
public record TownPalette(BlockState log, BlockState wall, BlockState base, BlockState baseAlt, BlockState roof, BlockState roofFill,
                          @Nullable BlockState flatRoof, BlockState floor, BlockState fence, BlockState door, BlockState hatch,
                          Block sign, Block wallSign, BlockState road) {
    static final TownPalette TEMPERATE = new TownPalette(s(Blocks.OAK_LOG), s(Blocks.OAK_PLANKS), s(Blocks.COBBLESTONE),
            s(Blocks.MOSSY_COBBLESTONE), s(Blocks.DARK_OAK_STAIRS), s(Blocks.DARK_OAK_PLANKS), null, s(Blocks.SPRUCE_PLANKS),
            s(Blocks.OAK_FENCE), s(Blocks.OAK_DOOR), s(Blocks.OAK_TRAPDOOR), Blocks.OAK_SIGN, Blocks.OAK_WALL_SIGN, s(Blocks.GRAVEL));
    static final TownPalette COLD = new TownPalette(s(Blocks.SPRUCE_LOG), s(Blocks.SPRUCE_PLANKS), s(Blocks.STONE_BRICKS),
            s(Blocks.CRACKED_STONE_BRICKS), s(Blocks.SPRUCE_STAIRS), s(Blocks.SPRUCE_PLANKS), null, s(Blocks.SPRUCE_PLANKS),
            s(Blocks.SPRUCE_FENCE), s(Blocks.SPRUCE_DOOR), s(Blocks.SPRUCE_TRAPDOOR), Blocks.SPRUCE_SIGN, Blocks.SPRUCE_WALL_SIGN,
            s(Blocks.GRAVEL));
    static final TownPalette DESERT = new TownPalette(s(Blocks.STRIPPED_BIRCH_LOG), s(Blocks.SMOOTH_SANDSTONE), s(Blocks.SANDSTONE),
            s(Blocks.CUT_SANDSTONE), s(Blocks.SANDSTONE_STAIRS), s(Blocks.CUT_SANDSTONE), s(Blocks.BIRCH_SLAB), s(Blocks.BIRCH_PLANKS),
            s(Blocks.BIRCH_FENCE), s(Blocks.BIRCH_DOOR), s(Blocks.BIRCH_TRAPDOOR), Blocks.BIRCH_SIGN, Blocks.BIRCH_WALL_SIGN,
            s(Blocks.SMOOTH_SANDSTONE));
    static final TownPalette BADLANDS = new TownPalette(s(Blocks.DARK_OAK_LOG), s(Blocks.TERRACOTTA), s(Blocks.RED_SANDSTONE),
            s(Blocks.CUT_RED_SANDSTONE), s(Blocks.RED_SANDSTONE_STAIRS), s(Blocks.ORANGE_TERRACOTTA), s(Blocks.DARK_OAK_SLAB),
            s(Blocks.DARK_OAK_PLANKS), s(Blocks.DARK_OAK_FENCE), s(Blocks.DARK_OAK_DOOR), s(Blocks.DARK_OAK_TRAPDOOR),
            Blocks.DARK_OAK_SIGN, Blocks.DARK_OAK_WALL_SIGN, s(Blocks.SMOOTH_RED_SANDSTONE));
    static final TownPalette JUNGLE = new TownPalette(s(Blocks.JUNGLE_LOG), s(Blocks.JUNGLE_PLANKS), s(Blocks.MOSSY_STONE_BRICKS),
            s(Blocks.MOSSY_COBBLESTONE), s(Blocks.JUNGLE_STAIRS), s(Blocks.JUNGLE_PLANKS), null, s(Blocks.JUNGLE_PLANKS),
            s(Blocks.JUNGLE_FENCE), s(Blocks.JUNGLE_DOOR), s(Blocks.JUNGLE_TRAPDOOR), Blocks.JUNGLE_SIGN, Blocks.JUNGLE_WALL_SIGN,
            s(Blocks.COARSE_DIRT));
    static final TownPalette SAVANNA = new TownPalette(s(Blocks.ACACIA_LOG), s(Blocks.ACACIA_PLANKS), s(Blocks.TERRACOTTA),
            s(Blocks.WHITE_TERRACOTTA), s(Blocks.ACACIA_STAIRS), s(Blocks.ACACIA_PLANKS), null, s(Blocks.ACACIA_PLANKS),
            s(Blocks.ACACIA_FENCE), s(Blocks.ACACIA_DOOR), s(Blocks.ACACIA_TRAPDOOR), Blocks.ACACIA_SIGN, Blocks.ACACIA_WALL_SIGN,
            s(Blocks.COARSE_DIRT));
    static final TownPalette SWAMP = new TownPalette(s(Blocks.MANGROVE_LOG), s(Blocks.MANGROVE_PLANKS), s(Blocks.MUD_BRICKS),
            s(Blocks.PACKED_MUD), s(Blocks.DARK_OAK_STAIRS), s(Blocks.DARK_OAK_PLANKS), null, s(Blocks.MANGROVE_PLANKS),
            s(Blocks.MANGROVE_FENCE), s(Blocks.MANGROVE_DOOR), s(Blocks.MANGROVE_TRAPDOOR), Blocks.MANGROVE_SIGN,
            Blocks.MANGROVE_WALL_SIGN, s(Blocks.PACKED_MUD));

    /** The palette for a town in the given biome. */
    static TownPalette of(Holder<Biome> biome) {
        if (biome.is(Tags.Biomes.IS_BADLANDS)) return BADLANDS;
        if (biome.is(Tags.Biomes.IS_DESERT) || biome.is(Tags.Biomes.IS_SANDY)) return DESERT;
        if (biome.is(Tags.Biomes.IS_JUNGLE)) return JUNGLE;
        if (biome.is(Tags.Biomes.IS_SAVANNA)) return SAVANNA;
        if (biome.is(Tags.Biomes.IS_SWAMP)) return SWAMP;
        if (biome.is(Tags.Biomes.IS_SNOWY) || biome.is(Tags.Biomes.IS_COLD) || biome.is(Tags.Biomes.IS_TAIGA)
                || biome.is(Tags.Biomes.IS_CONIFEROUS_TREE)) {
            return COLD;
        }
        return TEMPERATE;
    }

    private static BlockState s(Block block) {
        return block.defaultBlockState();
    }
}
