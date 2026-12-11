package dev.eternalblade.armor;

import dev.eternalblade.item.LoreItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * A piece of the Eternal Armor. The chestplate carries the shield's charge ({@link EternalShield}): a pale blue bar
 * under its icon, like a powered item's, and a line in its tooltip.
 */
public class EternalArmorItem extends LoreItem {
    private final EquipmentSlot slot;

    public EternalArmorItem(EquipmentSlot slot, Properties properties) {
        super(properties);
        this.slot = slot;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return slot == EquipmentSlot.CHEST;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * EternalShield.charge(stack) / EternalShield.CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EternalShield.COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (slot != EquipmentSlot.CHEST) return;
        tooltip.accept(Component.translatable("tooltip.eternalblade.shield", (int) Math.floor(EternalShield.points(stack)),
                EternalShield.POINTS).withColor(EternalShield.COLOR));
    }
}
