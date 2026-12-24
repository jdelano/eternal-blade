package dev.eternalblade.mixin.compat.ironjetpacks;

import dev.eternalblade.entropy.Grounding;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iron Jetpacks' jetpacks give out while Entropy holds their wearer to the ground ({@link Grounding}): it finds none worn.
 * {@code require = 0} keeps the game starting should Iron Jetpacks change this.
 */
@Pseudo
@Mixin(targets = "com.blakebr0.ironjetpacks.util.JetpackUtils")
public abstract class JetpackUtilsMixin {
    @Inject(method = "getEquippedJetpack(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void eternalblade$grounded(Player player, CallbackInfoReturnable<ItemStack> cir) {
        if (Grounding.holds(player)) cir.setReturnValue(ItemStack.EMPTY);
    }
}
