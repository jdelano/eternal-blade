package dev.eternalblade.mixin.compat.mekanism;

import dev.eternalblade.entropy.Grounding;
import mekanism.common.CommonPlayerTickHandler;
import mekanism.common.item.interfaces.IJetpackItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mekanism's jetpacks, the Jetpack Unit on an Eternal Chestplate among them, give out while Entropy holds their wearer to
 * the ground ({@link Grounding}). A player's own game moves them, so {@link ClientJetpackMixin} does the same there.
 */
@Mixin(CommonPlayerTickHandler.class)
public abstract class CommonJetpackMixin {
    @Redirect(method = "tickEnd", at = @At(value = "INVOKE",
            target = "Lmekanism/common/item/interfaces/IJetpackItem;getActiveJetpack(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"),
            require = 0)
    private ItemStack eternalblade$grounded(LivingEntity wearer) {
        return Grounding.holds(wearer) ? ItemStack.EMPTY : IJetpackItem.getActiveJetpack(wearer);
    }
}
