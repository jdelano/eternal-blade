package dev.eternalblade.compat.mekanism;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import dev.eternalblade.compat.mysticalagriculture.EternalBladeCrops;
import mekanism.api.radiation.capability.IRadiationShielding;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mekanism's radiation shielding for Mystical Agriculture gear carrying the pack's Radiation Shielding augment
 * ({@link EternalBladeCrops#radiationShielding()}). Mekanism adds up the shielding of whatever is worn in the four armor
 * slots, and a whole Hazmat suit comes to 1, which keeps out all radiation; a piece with the augment gives the whole 1
 * on its own, so one augmented piece is as good as the suit. Only touched while Mekanism and Mystical Agriculture are
 * both loaded.
 */
public final class RadiationShielding {
    private static final IRadiationShielding FULL = () -> 1.0;

    private RadiationShielding() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RadiationShielding::onRegisterCapabilities);
    }

    /** Every item that takes augments, armor or not: Mekanism only asks about what's worn. */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        Item[] tinkerables = BuiltInRegistries.ITEM.stream().filter(item -> item instanceof ITinkerable).toArray(Item[]::new);
        if (tinkerables.length == 0) return;
        event.registerItem(Capabilities.RADIATION_SHIELDING, (stack, context) -> shielded(stack) ? FULL : null, tinkerables);
    }

    private static boolean shielded(ItemStack stack) {
        Augment augment = EternalBladeCrops.radiationShielding();
        if (augment == null) return false;
        for (Augment carried : AugmentUtils.getAugments(stack)) {
            if (carried == augment) return true;
        }
        return false;
    }
}
