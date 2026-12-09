package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.recipe.SecretShapedRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, EternalBlade.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SecretShapedRecipe>> SECRET_SHAPED = SERIALIZERS.register("secret_shaped",
            () -> new RecipeSerializer<>(SecretShapedRecipe.MAP_CODEC, SecretShapedRecipe.STREAM_CODEC));

    private ModRecipes() {}
}
