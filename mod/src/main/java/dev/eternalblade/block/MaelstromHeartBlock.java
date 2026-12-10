package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The heart of the engine that became Entropy, still turning inside its broken hull over the Maelstrom's eye. It does
 * nothing but keep the shattered ring of the engine's hull circling it (see the client's MaelstromHeartRenderer).
 */
public class MaelstromHeartBlock extends BaseEntityBlock {
    public static final MapCodec<MaelstromHeartBlock> CODEC = simpleCodec(MaelstromHeartBlock::new);

    public MaelstromHeartBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MaelstromHeartBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
