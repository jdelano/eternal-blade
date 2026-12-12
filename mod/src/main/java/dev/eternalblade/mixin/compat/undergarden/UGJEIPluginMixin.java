package dev.eternalblade.mixin.compat.undergarden;

import java.util.List;

import com.mojang.logging.LogUtils;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Undergarden 0.9.8 hands JEI every recipe of its {@code undergarden:infusing} type as an Infuser conversion
 * recipe, but the type also holds {@code armor_infusing}, a special recipe of another class (armor in, the same armor
 * out). JEI refuses the whole list over that one recipe, so the Infuser's page shows none of its conversions. This
 * passes JEI only the recipes its recipe type takes. {@code require = 0} keeps the game starting once The Undergarden
 * fixes it.
 */
@Pseudo
@Mixin(targets = "quek.undergarden.compat.jei.UGJEIPlugin")
public abstract class UGJEIPluginMixin {
    @Unique
    private static final Logger eternalblade$LOGGER = LogUtils.getLogger();

    @Redirect(
            method = "registerRecipes",
            at = @At(value = "INVOKE",
                    target = "Lmezz/jei/api/registration/IRecipeRegistration;addRecipes(Lmezz/jei/api/recipe/types/IRecipeType;Ljava/util/List;)V"),
            require = 0)
    private <T> void eternalblade$addOnlyMatchingRecipes(IRecipeRegistration registration, IRecipeType<T> type, List<T> recipes) {
        List<T> matching = recipes.stream().filter(type.getRecipeClass()::isInstance).toList();
        if (matching.size() < recipes.size()) {
            eternalblade$LOGGER.debug("Left {} recipe(s) of another class out of JEI's {} page",
                    recipes.size() - matching.size(), type.getUid());
        }
        registration.addRecipes(type, matching);
    }
}
