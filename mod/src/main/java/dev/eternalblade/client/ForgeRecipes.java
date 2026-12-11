package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.recipe.ForgingRecipe;
import dev.eternalblade.registry.ModRecipes;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

/**
 * The Eternal Forge's recipes as the server sent them (ModRecipes asks it to), for JEI's page. JEI reads them when it
 * starts, which it does after this has heard of them.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ForgeRecipes {
    private static List<RecipeHolder<ForgingRecipe>> recipes = List.of();

    private ForgeRecipes() {}

    public static List<RecipeHolder<ForgingRecipe>> all() {
        return recipes;
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        recipes = List.copyOf(event.getRecipeMap().byType(ModRecipes.FORGING_TYPE.get()));
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        recipes = List.of();
    }
}
