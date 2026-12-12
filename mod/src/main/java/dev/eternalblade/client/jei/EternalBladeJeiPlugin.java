package dev.eternalblade.client.jei;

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
