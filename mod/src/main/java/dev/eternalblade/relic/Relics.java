package dev.eternalblade.relic;

import dev.eternalblade.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Answers whether someone has a Relic's perk: a Relic only works from a Curios slot, not from the inventory, and a
 * player wearing the Eternal Crown, the nine Relics fused, has every Relic's perk.
 */
public final class Relics {
    private Relics() {}

    public static boolean isWearing(LivingEntity entity, Relic relic) {
        return entity != null && (wearsCrown(entity) || inCurioSlot(entity, relic));
    }

    /** The Relic itself, in a Curios slot. */
    public static boolean inCurioSlot(LivingEntity entity, Relic relic) {
        var curios = CuriosApi.getCuriosInventoryOrNull(entity);
        return curios != null && curios.isEquipped(relic.item());
    }

    /** A player with the Eternal Crown on. Only players: a mob that picks it up wears it as a helmet. */
    public static boolean wearsCrown(LivingEntity entity) {
        return entity instanceof Player && isCrown(entity.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static boolean isCrown(ItemStack stack) {
        var crown = ModItems.ETERNAL_ARMOR.get(EquipmentSlot.HEAD);
        return crown != null && crown.isBound() && stack.is(crown.get());
    }
}
