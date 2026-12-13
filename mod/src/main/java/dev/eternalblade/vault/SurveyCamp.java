package dev.eternalblade.vault;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.jspecify.annotations.Nullable;

/**
 * The Meridian's survey camp, where Dov Arkell left the Lumen Lens's Schematic: built with each Archive, on the cave
 * floor of the Deep Dark just outside its ancient city, where nothing of the city stands. It was abandoned long ago:
 * a canvas tent with Dov's chest at the back (the Schematic and supplies; Lootr gives each player their own), a cold
 * campfire, supply barrels, a surveyor's tripod, soul lanterns on posts, and a note from Dov. The camp is 9 by 9;
 * where the cave floor dips under it, deepslate fills it, and whatever is over it, up to four blocks, is cleared.
 */
public final class SurveyCamp {
    private static final int SIZE = 9;
    /** How far past the city's middle piece to look: inside what's loaded for the Archive (its reach is 48). */
    private static final int MIN_OUT = 6, MAX_OUT = 40;

    private SurveyCamp() {}

    /**
     * Builds a camp outside the ancient city whose middle piece is middle, if there's cave floor for one; returns its
     * middle, or null if there's nowhere.
     */
    static @Nullable BlockPos nearCity(ServerLevel level, StructureStart start, BoundingBox middle, RandomSource random) {
        BlockPos center = new BlockPos(middle.getCenter().getX(), middle.minY() + 2, middle.getCenter().getZ());
        int half = Math.max(middle.getXSpan(), middle.getZSpan()) / 2;
        int minY = middle.minY() - 8, maxY = middle.minY() + 16;
        // Roomy cave floor first; failing that, any floor clear of the city, which the camp is cut into.
        for (int need : new int[] {60, 25, 1}) {
            Spots.Spot spot = Spots.find(level, center, half + MIN_OUT, half + MAX_OUT, minY, maxY, random,
                    (pos, direction) -> clearOf(start, pos) && roomy(level, pos) >= need);
            if (spot != null) return build(level, spot.pos(), spot.back(), random);
        }
        EternalBlade.LOGGER.warn("No room for a survey camp outside the ancient city at {}", center.toShortString());
        return null;
    }

    /** Builds a camp near pos (within two dozen blocks), for the vault and survey_camp commands; returns its middle. */
    public static @Nullable BlockPos near(ServerLevel level, BlockPos pos, RandomSource random) {
        for (int need : new int[] {60, 25, 1}) {
            Spots.Spot spot = Spots.find(level, pos, 0, 24, pos.getY() - 6, pos.getY() + 6, random,
                    (at, direction) -> roomy(level, at) >= need);
            if (spot != null) return build(level, spot.pos(), spot.back(), random);
        }
        return null;
    }

    /** Whether the camp around pos stays clear of every piece of the city (with a block to spare). */
    private static boolean clearOf(StructureStart start, BlockPos pos) {
        int r = SIZE / 2 + 1;
        BoundingBox camp = new BoundingBox(pos.getX() - r, pos.getY() - 1, pos.getZ() - r, pos.getX() + r, pos.getY() + 5, pos.getZ() + r);
        for (StructurePiece piece : start.getPieces()) {
            if (piece.getBoundingBox().intersects(camp)) return false;
        }
        return true;
    }

    /** How many of the 81 spots of the camp around pos are already floor with headroom at pos's height. */
    private static int roomy(ServerLevel level, BlockPos pos) {
        int count = 0, r = SIZE / 2;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (Spots.standable(level, pos.offset(dx, 0, dz))) count++;
            }
        }
        return count;
    }

    /** The camp, with pos (a floor block) in its middle and its tent toward back. */
    private static BlockPos build(ServerLevel level, BlockPos pos, Direction back, RandomSource random) {
        Canvas c = Canvas.at(level, pos, back, SIZE / 2, 0, SIZE / 2);
        BlockState deepslate = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        // The ground: filled where it dips, cleared overhead, and trodden into gravel and tuff here and there.
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                if (!Spots.floor(level, c.pos(x, 0, z))) c.set(x, 0, z, deepslate);
                else if (random.nextInt(4) == 0) c.set(x, 0, z, random.nextBoolean() ? gravel : tuff);
                for (int y = 1; y <= 4; y++) c.air(x, y, z);
            }
        }

        // The tent at the back: grey canvas over an A-frame, closed at the back, open toward the camp.
        BlockState canvas = Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
        for (int z = 5; z <= 8; z++) {
            c.set(1, 1, z, canvas);
            c.set(2, 2, z, canvas);
            c.set(3, 3, z, canvas);
            c.set(4, 2, z, canvas);
            c.set(5, 1, z, canvas);
        }
        c.fill(2, 1, 8, 4, 1, 8, canvas);
        c.set(3, 2, 8, canvas);
        BlockState carpet = Blocks.WHITE_CARPET.defaultBlockState();
        c.set(2, 1, 5, carpet);
        c.set(2, 1, 6, carpet);
        Rooms.container(c, 3, 1, 7, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, c.front), Rooms.loot("chests/survey_camp"), random);
        c.set(4, 1, 7, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2));

        // The camp in front of it: a cold campfire with log seats, the supplies, the tripod and the lanterns.
        c.set(4, 1, 2, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        BlockState seat = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, c.right.getAxis());
        c.set(3, 1, 1, seat);
        c.set(5, 1, 3, seat);
        BlockState barrel = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        c.set(0, 1, 2, barrel);
        c.set(0, 1, 3, barrel);
        c.set(0, 2, 2, barrel);
        c.set(7, 1, 4, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        // A surveyor's tripod: a post with a copper sighting rod on it.
        c.set(7, 1, 6, Blocks.SPRUCE_FENCE.defaultBlockState());
        c.set(7, 2, 6, Blocks.LIGHTNING_ROD.defaultBlockState());
        BlockState post = Blocks.SPRUCE_FENCE.defaultBlockState();
        BlockState lantern = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        for (int[] at : new int[][] {{0, 0}, {8, 0}, {8, 8}}) {
            c.set(at[0], 1, at[1], post);
            c.set(at[0], 2, at[1], lantern);
        }

        // Dov's note, standing at the way in, facing whoever comes up to the camp (as if they'd placed it walking in).
        float yaw = c.back.toYRot();
        c.set(6, 1, 0, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(yaw + 180.0f)));
        if (level.getBlockEntity(c.pos(6, 1, 0)) instanceof SignBlockEntity sign) {
            SignText text = sign.getFrontText();
            for (int line = 0; line < 4; line++) text = text.setMessage(line, Component.translatable("sign.eternalblade.survey_camp." + line));
            sign.setText(text, true);
            sign.setWaxed(true);
        }
        return c.pos(4, 1, 4);
    }
}
