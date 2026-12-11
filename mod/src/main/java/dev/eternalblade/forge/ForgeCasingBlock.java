package dev.eternalblade.forge;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** The Eternal Forge's walls: plain until the Forge is whole, when the violet seams across them light up. */
public class ForgeCasingBlock extends Block {
    public static final MapCodec<ForgeCasingBlock> CODEC = simpleCodec(ForgeCasingBlock::new);

    public ForgeCasingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ForgeStructure.FORMED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ForgeStructure.FORMED);
    }
}
