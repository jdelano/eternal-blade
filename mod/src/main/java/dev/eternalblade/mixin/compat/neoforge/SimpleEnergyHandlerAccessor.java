package dev.eternalblade.mixin.compat.neoforge;

import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How much a NeoForge energy store lets out per call, for {@code compat.pylons.HarvesterPylonTileMixin}. */
@Mixin(SimpleEnergyHandler.class)
public interface SimpleEnergyHandlerAccessor {
    @Accessor("maxExtract")
    int eternalblade$getMaxExtract();

    @Accessor("maxExtract")
    void eternalblade$setMaxExtract(int maxExtract);
}
