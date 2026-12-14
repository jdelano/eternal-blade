package dev.eternalblade.block;

import dev.eternalblade.compat.mekanism.Radiation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;

/**
 * The core of the reactor in Oren Vask's bunker, still running. It can't be broken, and while Mekanism is loaded it
 * keeps the air around it radioactive: {@link #SIEVERTS} at the core, falling off with the square of the distance (40
 * Sv/h five blocks away, 10 at the vault's door), which a Hazmat suit, the Radiation Shielding augment or the Leadheart Filter keeps out.
 * The radiation stays in the bunker: the dungeon above it and the surface never feel it ({@code compat.mekanism.ReactorCores}).
 */
public class ReactorCoreBlock extends Block {
    /** Sv/h at the core. */
    public static final double SIEVERTS = 1000.0;
    /** How often it tops its radiation back up: Mekanism's sources fade a little every tick. */
    private static final int INTERVAL = 100;

    public ReactorCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && !oldState.is(this)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (ModList.get().isLoaded("mekanism")) Radiation.topUp(level, pos, SIEVERTS);
        level.scheduleTick(pos, this, INTERVAL);
    }
}
