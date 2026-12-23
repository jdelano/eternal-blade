package dev.eternalblade.fold;

import com.mojang.serialization.Codec;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

/** The Outer Fold's landing ({@link LandingShape}), put in the world the first time anyone comes, and kept with it. */
final class OuterLanding extends SavedData {
    /** Bumped when the shape changes, so it's built again the next time anyone comes. */
    private static final int LAYOUT = 1;
    /** Where players arrive: on the paving in front of Ada's lock, looking out over the island, south. */
    static final Vec3 ARRIVAL = new Vec3(LandingShape.LOCK_X + 2.5, LandingShape.FLOOR + 1, LandingShape.LOCK_Z + 4.5);
    static final float ARRIVAL_YAW = 0.0F;
    private static final BlockPos LOCK = new BlockPos(LandingShape.LOCK_X + 2, LandingShape.FLOOR + 2, LandingShape.LOCK_Z);
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private static final Codec<OuterLanding> CODEC = Codec.INT.optionalFieldOf("built", 0).codec().xmap(OuterLanding::new, l -> l.built);
    private static final SavedDataType<OuterLanding> TYPE = new SavedDataType<>(EternalBlade.id("outer_landing"), OuterLanding::new, CODEC);

    /** The layout it was last built with; 0 before it's built. */
    private int built;

    private OuterLanding() {}

    private OuterLanding(int built) {
        this.built = built;
    }

    /** Whether the field at {@code pos} is Ada's lock, the way home, and not a ruin's doorway. */
    static boolean isLock(BlockPos pos) {
        return pos.closerThan(LOCK, 8.0);
    }

    static void ensureBuilt(ServerLevel level) {
        OuterLanding landing = level.getDataStorage().computeIfAbsent(TYPE);
        if (landing.built >= LAYOUT) return;
        BlockState stone = ModBlocks.FOLD_STONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.FOLD_BRICKS.get().defaultBlockState();
        BlockState rift = ModBlocks.FOLD_RIFT.get().defaultBlockState();
        BlockState frame = ModBlocks.SEALED_ETERNIUM_FRAME.get().defaultBlockState();
        BlockState field = ModBlocks.FOLD_PORTAL.get().defaultBlockState().setValue(WaygatePortalBlock.AXIS, Direction.Axis.X);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        LandingShape.draw((x, y, z, part) -> {
            BlockState state = switch (part) {
                case STONE -> stone;
                case BRICKS -> bricks;
                case RIFT -> rift;
                case FRAME -> frame;
                case FIELD -> field;
            };
            if (level.getBlockState(at.set(x, y, z)) != state) level.setBlock(at, state, FLAGS);
        });
        landing.built = LAYOUT;
        landing.setDirty();
    }
}
