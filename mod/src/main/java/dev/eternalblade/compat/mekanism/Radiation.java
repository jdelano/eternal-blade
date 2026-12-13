package dev.eternalblade.compat.mekanism;

import dev.eternalblade.relic.Relic;
import mekanism.api.radiation.IRadiationManager;
import mekanism.api.radiation.capability.IRadiationShielding;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mekanism's radiation: the bunker's reactor core, and the Leadheart Filter's shielding. Only touched while Mekanism is
 * loaded.
 */
public final class Radiation {
    private static final IRadiationShielding FULL = () -> 1.0;

    private Radiation() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(Radiation::onRegisterCapabilities);
    }

    /**
     * The Leadheart Filter keeps all radiation out, as a whole Hazmat suit does: Mekanism looks through Curios slots for
     * shielding when the armor's comes short of 1, so the worn Filter stops a dose building at all. Its relic_immune tag
     * only stopped radiation's damage, and the dose's hunger (Mekanism's food exhaustion) went on, fast beside the
     * bunker's core.
     */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.RADIATION_SHIELDING, (stack, context) -> FULL, Relic.LEADHEART_FILTER.item());
    }

    /**
     * Raises the radiation of the reactor core at pos to sieverts (Sv/h), if it's lower and Mekanism's radiation is on.
     * It reaches only the core's bunker ({@link ReactorCores}).
     */
    public static void topUp(ServerLevel level, BlockPos pos, double sieverts) {
        IRadiationManager manager = IRadiationManager.INSTANCE;
        if (!manager.isRadiationEnabled()) return;
        ReactorCores.note(level, pos);
        double now = manager.getRadiationLevel(level, pos);
        if (now < sieverts) manager.radiate(level, pos, sieverts - now);
    }
}
