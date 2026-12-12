package dev.eternalblade.furnace;

import dev.eternalblade.registry.ModBlockEntities;
import ironfurnaces.blocks.furnaces.BlockIronFurnaceBase;
import ironfurnaces.items.augments.ItemAugmentBlasting;
import ironfurnaces.items.augments.ItemAugmentSmoking;
import ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The Eternium Furnace's block: Iron Furnaces' furnace block, with its own block entity and ticker. */
public class EterniumFurnaceBlock extends BlockIronFurnaceBase {
    public EterniumFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EterniumFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.ETERNIUM_FURNACE.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<EterniumFurnaceBlockEntity>) EterniumFurnaceBlockEntity::tick;
    }

    /** Its fire is violet-blue: soul flames at the mouth, as the Netherite Furnace's, with the crackle. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BlockStateProperties.LIT)) return;
        if (level.getBlockEntity(pos) instanceof BlockIronFurnaceTileBase furnace
                && (furnace.getItem(3).getItem() instanceof ItemAugmentSmoking || furnace.getItem(3).getItem() instanceof ItemAugmentBlasting)) {
            super.animateTick(state, level, pos, random);
            return;
        }
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        if (random.nextDouble() < 0.1) {
            level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        double across = random.nextDouble() * 0.6 - 0.3;
        double dx = facing.getAxis() == Direction.Axis.X ? facing.getStepX() * 0.52 : across;
        double dy = random.nextDouble() * 6.0 / 16.0;
        double dz = facing.getAxis() == Direction.Axis.Z ? facing.getStepZ() * 0.52 : across;
        level.addParticle(ParticleTypes.SMOKE, x + dx, y + dy, z + dz, 0, 0, 0);
        level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + dx, y + dy, z + dz, 0, 0, 0);
    }
}
