package dev.eternalblade;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * The Eternal Blade: the companion mod for the modpack of the same name. See DESIGN.md at the repo's root.
 */
@Mod(EternalBlade.MODID)
public final class EternalBlade {
    public static final String MODID = "eternalblade";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EternalBlade(IEventBus modBus, ModContainer container) {
        LOGGER.info("The Eternal Blade is loading");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
