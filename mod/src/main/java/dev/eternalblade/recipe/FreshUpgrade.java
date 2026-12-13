package dev.eternalblade.recipe;

import net.minecraft.world.item.ItemStack;

/**
 * An upgrade comes out new (John's call): when a piece of armor, a weapon or a tool goes up a tier, the new one keeps the
 * old one's enchantments, name, trim and augments but not its wear. Applied to every recipe that makes the next tier
 * from the one before: Cucumber's {@code shaped_transfer_damage} (the pack's armor, sword and pickaxe chains, and
 * Mystical Agriculture's own tiers), vanilla's smithing upgrades (diamond to netherite, and the Undergarden's
 * forgotten upgrade), and Mystical Agriculture's awakening; the mixins in {@code mixin.recipe} and
 * {@code mixin.compat.cucumber} / {@code .mysticalagriculture} call it. The Eternal Forge and the pack's
 * {@code keep_shaped} recipes already copy only enchantments and the name.
 */
public final class FreshUpgrade {
    private FreshUpgrade() {}

    /** Mends {@code stack} fully, if it's something that wears; returns it. */
    public static ItemStack mend(ItemStack stack) {
        if (stack.isDamageableItem() && stack.getDamageValue() != 0) stack.setDamageValue(0);
        return stack;
    }
}
