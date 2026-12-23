package dev.eternalblade.fold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * A density function that keeps a round space clear in a dimension's terrain ({@code eternalblade:clearing}): {@link #EMPTY}
 * within {@code clear} blocks of ({@code x}, {@code z}), rising to 0 at {@code full} blocks and beyond. Added to a mask
 * of islands, there are none near the middle, and they come back whole. The Outer Fold's terrain uses it round the
 * landing (tools/gen/outer_fold.py).
 */
public record Clearing(int x, int z, int clear, int full) implements DensityFunction.SimpleFunction {
    /** Low enough to put any mask of islands under its threshold. */
    private static final double EMPTY = -4.0;
    public static final MapCodec<Clearing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("x").forGetter(Clearing::x),
            Codec.INT.fieldOf("z").forGetter(Clearing::z),
            Codec.INT.fieldOf("clear").forGetter(Clearing::clear),
            Codec.INT.fieldOf("full").forGetter(Clearing::full)
    ).apply(instance, Clearing::new));
    private static final KeyDispatchDataCodec<Clearing> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);

    @Override
    public double compute(DensityFunction.FunctionContext context) {
        double distance = Math.hypot(context.blockX() - x, context.blockZ() - z);
        return EMPTY * Mth.clamp((full - distance) / Math.max(1, full - clear), 0.0, 1.0);
    }

    @Override
    public double minValue() {
        return EMPTY;
    }

    @Override
    public double maxValue() {
        return 0.0;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KEY_CODEC;
    }
}
