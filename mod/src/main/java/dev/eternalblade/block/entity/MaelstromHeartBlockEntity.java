package dev.eternalblade.block.entity;

import dev.eternalblade.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The Maelstrom's heart: it holds no data, and is there so the client can draw the hull's ring circling it. */
public class MaelstromHeartBlockEntity extends BlockEntity {
    public MaelstromHeartBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAELSTROM_HEART.get(), pos, state);
    }
}
