package dev.eternalblade.item;

import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.power.GearPower;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mekanism.api.text.EnumColor;
import mekanism.client.key.MekKeyHandler;
import mekanism.client.key.MekanismKeyHandler;
import mekanism.common.MekanismLang;
import mekanism.common.content.gear.IModuleContainerItem;
import mekanism.common.item.gear.ItemMekaTool;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * The Eternium Paxel: pickaxe, axe and shovel in one, forged in the Eternal Forge from a Meka-Tool and the three
 * netherite tools (DESIGN.md, "The Eternium Paxel"). It's a Meka-Tool underneath ({@link EternalMekaTool}) and digs as
 * one: anything, as fast as its Excavation Escalation Unit lets it, with every module the Meka-Tool takes but the Energy
 * Unit. What's its own is its power, a billion FE of its own charge ({@link GearPower}) that the Dynamo Heart tops up
 * from the Uplink while it's in hand, which nothing but its own digging draws on; and the Eternium look. A charged one
 * hits as a charged Meka-Tool does ({@link SwordStats}).
 */
public class EterniumPaxelItem extends ItemMekaTool {
    public EterniumPaxelItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties properties() {
        return new Item.Properties().fireResistant();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return GearPower.barWidth(GearPower.charge(stack), GearPower.CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EternalShield.COLOR;
    }

    /** The lore, the charge, then its modules while the details key is held. */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        LoreItem.addLore(getDescriptionId(), tooltip);
        GearPower.tooltip(tooltip, GearPower.charge(stack), GearPower.CAPACITY);
        moduleLines(this, stack, tooltip);
    }

    /** A Meka-Tool's module lines: its modules while the details key is held, else how to see them. */
    static void moduleLines(IModuleContainerItem item, ItemStack stack, Consumer<Component> tooltip) {
        List<Component> lines = new ArrayList<>();
        if (MekKeyHandler.isKeyPressed(MekanismKeyHandler.detailsKey)) {
            item.addModuleDetails(stack, lines);
        } else {
            lines.add(MekanismLang.HOLD_FOR_MODULES.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                    MekanismKeyHandler.detailsKey.getTranslatedKeyMessage()));
        }
        lines.forEach(tooltip);
    }
}
