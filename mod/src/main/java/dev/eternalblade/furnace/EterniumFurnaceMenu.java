package dev.eternalblade.furnace;

import dev.eternalblade.registry.ModMenus;
import ironfurnaces.container.furnaces.BlockIronFurnaceContainerBase;
import ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The Eternium Furnace's screen handler: Iron Furnaces' own, slots, augments and settings included. */
public class EterniumFurnaceMenu extends BlockIronFurnaceContainerBase {
    public EterniumFurnaceMenu(int id, Level level, BlockPos pos, Inventory inventory, Player player) {
        super(ModMenus.ETERNIUM_FURNACE.get(), id, level, pos, inventory, player);
        this.te = (BlockIronFurnaceTileBase) level.getBlockEntity(pos);
    }
}
