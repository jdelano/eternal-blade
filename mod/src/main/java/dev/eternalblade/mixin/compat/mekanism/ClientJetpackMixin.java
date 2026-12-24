package dev.eternalblade.mixin.compat.mekanism;

import dev.eternalblade.entropy.Grounding;
import mekanism.client.ClientTickHandler;
import mekanism.common.item.interfaces.IJetpackItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The player's own game's half of {@link CommonJetpackMixin}. */
@Mixin(ClientTickHandler.class)
public abstract class ClientJetpackMixin {
    @Redirect(method = "onTick", at = @At(value = "INVOKE",
            target = "Lmekanism/common/item/interfaces/IJetpackItem;getActiveJetpack(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"),
            require = 0)
    private ItemStack eternalblade$grounded(LivingEntity wearer) {
        return Grounding.holds(wearer) ? ItemStack.EMPTY : IJetpackItem.getActiveJetpack(wearer);
    }
}
