package dev.eternalblade.compat.mekanism;

import mekanism.api.radiation.IRadiationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Mekanism's radiation, for the bunker's reactor core. Only touched while Mekanism is loaded. */
public final class Radiation {
    private Radiation() {}

    /** Raises the radiation at pos to sieverts (Sv/h), if it's lower and Mekanism's radiation is on. */
    public static void topUp(ServerLevel level, BlockPos pos, double sieverts) {
        IRadiationManager manager = IRadiationManager.INSTANCE;
        if (!manager.isRadiationEnabled()) return;
        double now = manager.getRadiationLevel(level, pos);
        if (now < sieverts) manager.radiate(level, pos, sieverts - now);
    }
}
