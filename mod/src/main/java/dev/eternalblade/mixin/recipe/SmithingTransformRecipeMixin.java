package dev.eternalblade.mixin.recipe;

import dev.eternalblade.recipe.FreshUpgrade;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A smithing upgrade (diamond to netherite, cloggrum to forgotten) comes out unworn: see {@link FreshUpgrade}. */
@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingTransformRecipeMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void eternalblade$mend(SmithingRecipeInput input, CallbackInfoReturnable<ItemStack> cir) {
        FreshUpgrade.mend(cir.getReturnValue());
    }
}
