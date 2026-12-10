package dev.eternalblade.vault;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a vault's room is lined with, inside its unbreakable shell, so it looks like the place it's hidden in.
 *
 * @param hanging whether the lights hang from the ceiling (lanterns) rather than being set into it
 * @param accent  the block in the middle of the floor
 * @param sign    the wall sign the plaque is written on
 */
public record Palette(BlockState wall, BlockState floor, BlockState ceiling, BlockState pillar, BlockState light, boolean hanging,
               BlockState accent, Block sign) {
}
