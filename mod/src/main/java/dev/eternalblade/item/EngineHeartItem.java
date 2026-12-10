package dev.eternalblade.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Heart of the Engine, torn out of the Maelstrom's wreck (see {@link dev.eternalblade.block.MaelstromHeartBlock}).
 * Ilse Marrow's vault opens only once it's set on the pedestal outside her door. There's only one, so dropped it never
 * despawns, and it doesn't burn.
 */
public class EngineHeartItem extends LoreItem {
    public EngineHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getEntityLifespan(ItemStack stack, Level level) {
        return Integer.MAX_VALUE;
    }
}
