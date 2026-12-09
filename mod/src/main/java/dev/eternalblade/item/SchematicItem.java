package dev.eternalblade.item;

import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * A Meridian Schematic: the plans for one Relic. It comes back after crafting, the way a bucket does, so the chapter's
 * exploration only ever has to be done once.
 */
public class SchematicItem extends LoreItem {
    public SchematicItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return new ItemStackTemplate(this);
    }
}
