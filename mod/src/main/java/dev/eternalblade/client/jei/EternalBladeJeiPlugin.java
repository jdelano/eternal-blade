package dev.eternalblade.client.jei;

import dev.eternalblade.loot.RemovedItems;
import java.util.Collection;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.client.ForgeRecipes;
import dev.eternalblade.forge.EternalForgeBlockEntity;
import dev.eternalblade.forge.EternalForgeMenu;
import dev.eternalblade.recipe.ForgingRecipe;
import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModMenus;
import java.util.Locale;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * JEI's page for the Eternal Forge: each recipe's 3×3 pattern, what it makes and the FE it takes, with the Forge's
 * panel as the place it's made, and JEI's transfer button laying a recipe in the Forge's grid. Its slots are added in
 * the grid's reading order, the order the Forge Interface's slots 0 to 8 take, for anything (such as Iron Vault's
 * pattern encoding) that copies a recipe from JEI by slot.
 */
@JeiPlugin
public class EternalBladeJeiPlugin implements IModPlugin {
    /** The Eternal Forge's recipe category. */
    public static final IRecipeHolderType<ForgingRecipe> FORGING = IRecipeHolderType.create(EternalBlade.id("forging"));

    @Override
    public Identifier getPluginUid() {
        return EternalBlade.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ForgingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(FORGING, ForgeRecipes.all());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(FORGING, ModBlocks.ETERNAL_FORGE.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.SMELTING, ModBlocks.ETERNIUM_FURNACE.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.BLASTING, ModBlocks.ETERNIUM_FURNACE.get());
        registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.SMOKING, ModBlocks.ETERNIUM_FURNACE.get());
    }

    /**
     * Keeps the items the pack took out of the game ({@link RemovedItems#TAG}) out of JEI's list. The tag that hides them
     * ({@code c:hidden_from_recipe_viewers}) works only on what JEI lists as it starts, and Corail Tombstone adds its
     * scrolls' and tablets' "ancient", "enchanted" and "engraved" kinds afterwards; so they're taken out once every
     * plugin has started, and again whenever more are added.
     */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IIngredientManager ingredients = runtime.getIngredientManager();
        Minecraft.getInstance().schedule(() -> removeRemoved(ingredients));
        ingredients.registerIngredientListener(new IIngredientManager.IIngredientListener() {
            @Override
            public <V> void onIngredientsAdded(IIngredientHelper<V> helper, Collection<ITypedIngredient<V>> added) {
                if (added.stream().anyMatch(ingredient -> ingredient.getItemStack().filter(RemovedItems::removed).isPresent())) {
                    Minecraft.getInstance().schedule(() -> removeRemoved(ingredients));
                }
            }

            @Override
            public <V> void onIngredientsRemoved(IIngredientHelper<V> helper, Collection<ITypedIngredient<V>> removed) {}
        });
    }

    private static void removeRemoved(IIngredientManager ingredients) {
        List<ItemStack> removed = ingredients.getAllItemStacks().stream().filter(RemovedItems::removed).toList();
        if (!removed.isEmpty()) ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, removed);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(EternalForgeMenu.class, ModMenus.ETERNAL_FORGE.get(), FORGING, 0,
                EternalForgeBlockEntity.GRID, EternalForgeBlockEntity.SLOTS, 36);
    }

    private static final class ForgingCategory extends AbstractRecipeCategory<RecipeHolder<ForgingRecipe>> {
        ForgingCategory(IGuiHelper gui) {
            super(FORGING, Component.translatable("gui.eternalblade.jei.forging"), gui.createDrawableItemLike(ModBlocks.ETERNAL_FORGE.get()),
                    116, 66);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ForgingRecipe> holder, IFocusGroup focuses) {
            ForgingRecipe recipe = holder.value();
            ShapedRecipePattern pattern = recipe.pattern();
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    IRecipeSlotBuilder slot = builder.addInputSlot(1 + col * 18, 1 + row * 18).setStandardSlotBackground();
                    if (col >= pattern.width() || row >= pattern.height()) continue;
                    Optional<Ingredient> ingredient = pattern.ingredients().get(row * pattern.width() + col);
                    ingredient.ifPresent(slot::add);
                }
            }
            builder.addOutputSlot(95, 19).setStandardSlotBackground().add(recipe.result());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<ForgingRecipe> holder, IFocusGroup focuses) {
            builder.addRecipeArrowWidget().setPosition(61, 19);
            String fe = String.format(Locale.ROOT, "%.0f", holder.value().energy() / 1e9);
            builder.addText(Component.translatable("gui.eternalblade.jei.energy", fe), 116, 10).setPosition(0, 57).setColor(0xFF7E7E7E);
        }
    }
}
