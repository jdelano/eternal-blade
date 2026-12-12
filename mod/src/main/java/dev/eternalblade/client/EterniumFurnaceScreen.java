package dev.eternalblade.client;

import dev.eternalblade.furnace.EterniumFurnaceMenu;
import ironfurnaces.gui.furnaces.BlockIronFurnaceScreenBase;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The Eternium Furnace's screen: Iron Furnaces' own, on its violet Unobtainium background. */
public class EterniumFurnaceScreen extends BlockIronFurnaceScreenBase<EterniumFurnaceMenu> {
    public EterniumFurnaceScreen(EterniumFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.GUI = GUI_UNOB;
    }
}
