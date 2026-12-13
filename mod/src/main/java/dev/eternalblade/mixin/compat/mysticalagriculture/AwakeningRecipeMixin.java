package dev.eternalblade.mixin.compat.mysticalagriculture;

import dev.eternalblade.recipe.FreshUpgrade;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mystical Agriculture 9.0.12's awakening (Supremium gear to Awakened Supremium) comes out unworn: see {@link FreshUpgrade}. */
@Pseudo
@Mixin(targets = "com.blakebr0.mysticalagriculture.crafting.recipe.AwakeningRecipe")
public abstract class AwakeningRecipeMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void eternalblade$mend(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
        FreshUpgrade.mend(cir.getReturnValue());
    }
}
