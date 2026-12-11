package dev.eternalblade.armor;

import dev.eternalblade.power.GearPower;
import dev.eternalblade.item.LoreItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * A piece of the Eternal Armor, with its power shown as a pale blue bar under its icon and a line in its tooltip
 * ({@link GearPower}): on the chestplate, the shield's charge ({@link EternalShield}); on the others, what they hold.
 */
public class EternalArmorItem extends LoreItem {
    private final EquipmentSlot slot;

    public EternalArmorItem(EquipmentSlot slot, Properties properties) {
        super(properties);
        this.slot = slot;
    }

    private boolean chest() {
        return slot == EquipmentSlot.CHEST;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return chest() ? GearPower.barWidth(EternalShield.charge(stack), EternalShield.CAPACITY)
                : GearPower.barWidth(GearPower.charge(stack), GearPower.CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EternalShield.COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (!chest()) {
            GearPower.tooltip(tooltip, GearPower.charge(stack), GearPower.CAPACITY);
            return;
        }
        tooltip.accept(Component.translatable("tooltip.eternalblade.shield", (int) Math.floor(EternalShield.points(stack)),
                EternalShield.POINTS).withColor(EternalShield.COLOR));
        GearPower.tooltip(tooltip, EternalShield.charge(stack), EternalShield.CAPACITY);
    }
}
