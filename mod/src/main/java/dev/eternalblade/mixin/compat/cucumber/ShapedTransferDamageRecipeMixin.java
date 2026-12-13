package dev.eternalblade.mixin.compat.cucumber;

import dev.eternalblade.recipe.FreshUpgrade;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cucumber 9.0.8's {@code shaped_transfer_damage}, which every armor, sword and pickaxe upgrade in the pack uses (and
 * every one of Mystical Agriculture's own tiers): the new piece keeps the old one's enchantments and the rest, but comes
 * out unworn ({@link FreshUpgrade}).
 */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.crafting.recipe.ShapedTransferDamageRecipe")
public abstract class ShapedTransferDamageRecipeMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void eternalblade$mend(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
        FreshUpgrade.mend(cir.getReturnValue());
    }
}
