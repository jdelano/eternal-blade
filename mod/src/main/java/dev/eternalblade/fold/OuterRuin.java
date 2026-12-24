package dev.eternalblade.fold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModWorldgen;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * A ruin in the Outer Fold: one of a kind's templates (small, middling or large), drawn in tools/gen/outer_fold.py with
 * its chests, its guards and a piece of ground of its own.
 *
 * <p>It looks for an island near its chunk's middle to stand on, and sets its ground into the island's top, with
 * whatever rock stood over it cut away. With no island there, its own ground hangs in the void, so there's a ruin
 * either way. None comes near the landing.
 */
public final class OuterRuin extends Structure {
    /** One template, and how many layers of ground it has under the top one. */
    public record Plan(Identifier template, int depth) {
        static final Codec<Plan> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("template").forGetter(Plan::template),
                Codec.intRange(0, 128).fieldOf("depth").forGetter(Plan::depth)
        ).apply(instance, Plan::new));
    }

    public static final MapCodec<OuterRuin> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Plan.CODEC.listOf(1, 64).fieldOf("ruins").forGetter(r -> r.ruins),
            Codec.INT.fieldOf("clear_x").forGetter(r -> r.clearX),
            Codec.INT.fieldOf("clear_z").forGetter(r -> r.clearZ),
            Codec.INT.fieldOf("clear").forGetter(r -> r.clear)
    ).apply(instance, OuterRuin::new));

    /** How far it moves from its chunk's middle for an island. The structure set keeps ruins farther apart than two of these. */
    private static final int REACH = 12;
    /** How much an island's top may rise or fall under a ruin, from its middle, and still count as ground for it. */
    private static final int SLOPE = 8;
    /** Where a ruin with no island hangs: its ground's height, and how much higher it can be. */
    private static final int VOID_LOW = 85, VOID_SPREAD = 60;

    private final List<Plan> ruins;
    private final int clearX, clearZ, clear;

    private OuterRuin(StructureSettings settings, List<Plan> ruins, int clearX, int clearZ, int clear) {
        super(settings);
        this.ruins = ruins;
        this.clearX = clearX;
        this.clearZ = clearZ;
        this.clear = clear;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int midX = chunk.getMiddleBlockX(), midZ = chunk.getMiddleBlockZ();
        if (Math.hypot(midX - clearX, midZ - clearZ) < clear) return Optional.empty();
        WorldgenRandom random = context.random();
        Plan plan = ruins.get(random.nextInt(ruins.size()));
        Rotation rotation = Rotation.getRandom(random);
        int y = VOID_LOW + random.nextInt(VOID_SPREAD);
        Vec3i size = context.structureTemplateManager().getOrCreate(plan.template()).getSize();
        int radius = size.getX() / 2, rise = size.getY() - 1 - plan.depth();

        // The best ground within reach: where the most of the ruin has an island's top under it.
        int x = midX, z = midZ, best = 1;
        for (int dx = -REACH; dx <= REACH; dx += REACH) {
            for (int dz = -REACH; dz <= REACH; dz += REACH) {
                int middle = top(context, midX + dx, midZ + dz);
                if (middle < 0) continue;
                int held = 0, highest = middle, out = Math.max(4, radius * 2 / 3);
                for (int side = 0; side < 4; side++) {
                    int at = top(context, midX + dx + (side == 0 ? out : side == 1 ? -out : 0), midZ + dz + (side == 2 ? out : side == 3 ? -out : 0));
                    if (at < 0 || Math.abs(at - middle) > SLOPE) continue;
                    held++;
                    highest = Math.max(highest, at);
                }
                if (held > best) {
                    best = held;
                    x = midX + dx;
                    z = midZ + dz;
                    y = highest;
                }
            }
        }
        y = Mth.clamp(y, context.heightAccessor().getMinY() + plan.depth() + 1, context.heightAccessor().getMaxY() - rise - 4);
        BlockPos corner = new BlockPos(x - radius, y - plan.depth(), z - radius);
        return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> builder.addPiece(
                new Piece(context.structureTemplateManager(), plan.template(), corner, rotation, plan.depth()))));
    }

    /** The y of the highest solid block at (x, z), or -1 over the void. */
    private static int top(GenerationContext context, int x, int z) {
        int y = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        return y < context.heightAccessor().getMinY() ? -1 : y;
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.OUTER_RUIN.get();
    }

    /** The ruin itself: its template, turned about its middle. */
    public static final class Piece extends TemplateStructurePiece {
        private final int depth;

        Piece(StructureTemplateManager manager, Identifier template, BlockPos corner, Rotation rotation, int depth) {
            super(ModWorldgen.OUTER_RUIN_PIECE.get(), 0, manager, template, template.toString(), settings(manager, template, rotation), corner);
            this.depth = depth;
        }

        public Piece(StructureTemplateManager manager, CompoundTag tag) {
            super(ModWorldgen.OUTER_RUIN_PIECE.get(), tag, manager,
                    template -> settings(manager, template, tag.read("Rot", Rotation.LEGACY_CODEC).orElse(Rotation.NONE)));
            this.depth = tag.getIntOr("Depth", 0);
        }

        private static StructurePlaceSettings settings(StructureTemplateManager manager, Identifier template, Rotation rotation) {
            Vec3i size = manager.getOrCreate(template).getSize();
            return new StructurePlaceSettings().setRotation(rotation).setRotationPivot(new BlockPos(size.getX() / 2, 0, size.getZ() / 2))
                    .setKnownShape(true).setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, placeSettings.getRotation());
            tag.putInt("Depth", depth);
        }

        @Override
        protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBox) {}

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                BoundingBox chunkBox, ChunkPos chunk, BlockPos reference) {
            clearRock(level, chunkBox);
            super.postProcess(level, structures, generator, random, chunkBox, chunk, reference);
        }

        /**
         * Brings the part of an older ruin in {@code chunk} up to date with how it's drawn now: its floors tiled and its
         * steps made stairs. Only the cut stone and the bare stone they took the place of are changed, and since nobody
         * can break those, everything else is as its players left it. Returns how many blocks it changed.
         */
        int touchUp(ServerLevel level, ChunkPos chunk) {
            BoundingBox box = getBoundingBox();
            StructurePlaceSettings within = settings(level.getStructureManager(), makeTemplateLocation(), placeSettings.getRotation())
                    .setBoundingBox(new BoundingBox(chunk.getMinBlockX(), box.minY(), chunk.getMinBlockZ(), chunk.getMaxBlockX(), box.maxY(), chunk.getMaxBlockZ()));
            int changed = 0;
            for (Block block : List.of(ModBlocks.FOLD_TILES.get(), ModBlocks.FOLD_BRICK_STAIRS.get())) {
                for (StructureTemplate.StructureBlockInfo drawn : template.filterBlocks(templatePosition, within, block)) {
                    BlockState old = level.getBlockState(drawn.pos());
                    if (!old.is(ModBlocks.FOLD_BRICKS.get()) && !old.is(ModBlocks.FOLD_STONE.get())) continue;
                    level.setBlock(drawn.pos(), drawn.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    changed++;
                }
            }
            return changed;
        }

        /** Cuts away the island's own rock over the ruin's ground, in a dome, so none of it stands in the ruin. */
        private void clearRock(WorldGenLevel level, BoundingBox chunkBox) {
            BoundingBox box = getBoundingBox();
            int ground = box.minY() + depth;
            double midX = (box.minX() + box.maxX()) / 2.0, midZ = (box.minZ() + box.maxZ()) / 2.0;
            double radius = (box.maxX() - box.minX()) / 2.0 + 0.5, rise = Math.max(6, box.maxY() - ground + 4);
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            for (int x = Math.max(box.minX(), chunkBox.minX()); x <= Math.min(box.maxX(), chunkBox.maxX()); x++) {
                for (int z = Math.max(box.minZ(), chunkBox.minZ()); z <= Math.min(box.maxZ(), chunkBox.maxZ()); z++) {
                    double out = (Mth.square(x - midX) + Mth.square(z - midZ)) / (radius * radius);
                    if (out > 1.0) continue;
                    int top = Math.min(box.maxY(), ground + (int) (rise * Math.sqrt(1.0 - out)));
                    for (int y = ground + 1; y <= top; y++) {
                        BlockState state = level.getBlockState(at.set(x, y, z));
                        if (state.is(ModBlocks.FOLD_STONE.get()) || state.is(ModBlocks.FOLD_RIFT.get())) {
                            level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }
}
