package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.recipe.ForgingRecipe;
import dev.eternalblade.recipe.KeepShapedRecipe;
import dev.eternalblade.recipe.SecretShapedRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, EternalBlade.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SecretShapedRecipe>> SECRET_SHAPED = SERIALIZERS.register("secret_shaped",
            () -> new RecipeSerializer<>(SecretShapedRecipe.MAP_CODEC, SecretShapedRecipe.STREAM_CODEC));
    /** A shaped recipe that keeps an ingredient's enchantments and name: the Meka-Tool's, from the Atomic Disassembler. */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<KeepShapedRecipe>> KEEP_SHAPED = SERIALIZERS.register("keep_shaped",
            () -> new RecipeSerializer<>(KeepShapedRecipe.MAP_CODEC, KeepShapedRecipe.STREAM_CODEC));

    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, EternalBlade.MODID);
    /** The Eternal Forge's recipes. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<ForgingRecipe>> FORGING_TYPE = TYPES.register("forging",
            () -> RecipeType.simple(EternalBlade.id("forging")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ForgingRecipe>> FORGING = SERIALIZERS.register("forging",
            () -> new RecipeSerializer<>(ForgingRecipe.MAP_CODEC, ForgingRecipe.STREAM_CODEC));

    private ModRecipes() {}

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
        TYPES.register(modBus);
        // The client has the Forge's recipes too, for its screen's preview and JEI's page.
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> event.sendRecipes(FORGING_TYPE.get()));
    }
}
