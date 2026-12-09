package dev.eternalblade.relic;

import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;

/** Answers whether someone is wearing a Relic. Relics only work from a Curios slot, not from the inventory. */
public final class Relics {
    private Relics() {}

    public static boolean isWearing(LivingEntity entity, Relic relic) {
        if (entity == null) return false;
        var curios = CuriosApi.getCuriosInventoryOrNull(entity);
        return curios != null && curios.isEquipped(relic.item());
    }
}
