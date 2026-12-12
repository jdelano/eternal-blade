package dev.eternalblade.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.registry.ModRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * A shaped recipe whose result keeps the enchantments and name of the ingredients in its grid that match {@code keep}:
 * the Meka-Tool the Atomic Disassembler's, so the sword chain carries its enchantments up to the Eternal Blade, and the
 * Eternium Paxel those of the pickaxe, axe and shovel it's made from.
 * (Cucumber's {@code shaped_transfer_damage} copies from an item that wears, and neither of Mekanism's does.) Recipe
 * viewers show it as any shaped recipe.
 */
public class KeepShapedRecipe extends ShapedRecipe {
    public static final MapCodec<KeepShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
                    CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
                    Ingredient.CODEC.fieldOf("keep").forGetter(r -> r.keep))
            .apply(i, KeepShapedRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, KeepShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
            ItemStackTemplate.STREAM_CODEC, r -> r.result,
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.keep,
            KeepShapedRecipe::new);

    private final ItemStackTemplate result;
    private final Ingredient keep;

    public KeepShapedRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern,
                            ItemStackTemplate result, Ingredient keep) {
        super(commonInfo, bookInfo, pattern, result);
        this.result = result;
        this.keep = keep;
    }

    /**
     * The result, with the enchantments of every ingredient that matches {@code keep}, in the grid's reading order (where
     * two have the same one, the higher level; one that clashes with one already kept is left off) and the first one's
     * name.
     */
    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack out = super.assemble(input);
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        Component name = null;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty() || !keep.test(stack)) continue;
            for (var entry : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
                Holder<Enchantment> enchantment = entry.getKey();
                // One that clashes with one already kept (Silk Touch with Fortune) is left off.
                if (enchantments.keySet().stream().anyMatch(kept -> !kept.equals(enchantment) && !Enchantment.areCompatible(kept, enchantment))) continue;
                enchantments.upgrade(enchantment, entry.getIntValue());
            }
            if (name == null) name = stack.get(DataComponents.CUSTOM_NAME);
        }
        if (!enchantments.keySet().isEmpty()) out.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        if (name != null) out.set(DataComponents.CUSTOM_NAME, name);
        return out;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return (RecipeSerializer) ModRecipes.KEEP_SHAPED.get();
    }
}
