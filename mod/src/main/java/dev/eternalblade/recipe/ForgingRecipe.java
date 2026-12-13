package dev.eternalblade.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.armor.EternalArmorItem;
import dev.eternalblade.armor.EternalMekaSuit;
import dev.eternalblade.item.EternalBladeItem;
import dev.eternalblade.item.EternalMekaTool;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.registry.ModRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

/**
 * A recipe of the Eternal Forge (DESIGN.md, "The Eternal Forge"): a shaped 3×3 pattern laid in the Forge's grid, the FE
 * it takes ({@code energy}), and what it makes. A recipe with a {@code from} ingredient makes its result from that item,
 * keeping what it carries: an Eternal Armor piece from its MekaSuit piece ({@link EternalMekaSuit#forge}), the Eternal
 * Blade from a Meka-Tool ({@link EternalMekaTool#forge}), an Eternium tool from the tool before it (its enchantments and
 * name, but not its wear). The Forge starts one only when told to, with
 * its Craft button or a redstone pulse on its Interface, so nothing laid in the grid is used up by accident.
 *
 * <pre>{@code
 * {"type": "eternalblade:forging", "pattern": ["IBI", "III", "III"], "key": {"I": ..., "B": ...},
 *  "from": "mekanism:mekasuit_bodyarmor", "result": "eternalblade:eternal_chestplate", "energy": 18000000000}
 * }</pre>
 */
public class ForgingRecipe implements Recipe<CraftingInput> {
    public static final MapCodec<ForgingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    Ingredient.CODEC.optionalFieldOf("from").forGetter(r -> r.from),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
                    Codec.LONG.fieldOf("energy").forGetter(r -> r.energy))
            .apply(i, ForgingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ForgingRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
            Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, r -> r.from,
            ItemStackTemplate.STREAM_CODEC, r -> r.result,
            ByteBufCodecs.VAR_LONG, r -> r.energy,
            ForgingRecipe::new);

    private final ShapedRecipePattern pattern;
    private final Optional<Ingredient> from;
    private final ItemStackTemplate result;
    private final long energy;

    public ForgingRecipe(ShapedRecipePattern pattern, Optional<Ingredient> from, ItemStackTemplate result, long energy) {
        this.pattern = pattern;
        this.from = from;
        this.result = result;
        this.energy = energy;
    }

    public ShapedRecipePattern pattern() {
        return pattern;
    }

    /** The FE it takes. */
    public long energy() {
        return energy;
    }

    /** What it makes, as a new item: what the Forge makes from a {@code from} item also keeps what that carried. */
    public ItemStack result() {
        return result.create();
    }

    /** What it makes and what comes back: modules a MekaSuit piece or Meka-Tool had that what it makes doesn't take. */
    public record Forged(ItemStack result, List<ItemStack> returned) {}

    /** Which of the grid's items the result is made from, or -1 if it isn't made from one. */
    public int fromIndex(List<ItemStack> grid) {
        if (from.isEmpty()) return -1;
        for (int i = 0; i < grid.size(); i++) {
            if (!grid.get(i).isEmpty() && from.get().test(grid.get(i))) return i;
        }
        return -1;
    }

    /** What forging this grid makes. The grid has to match. */
    public Forged forge(List<ItemStack> grid, HolderLookup.Provider registries) {
        int at = fromIndex(grid);
        ItemStack made = result.create();
        if (at < 0) return new Forged(made, List.of());
        ItemStack source = grid.get(at).copyWithCount(1);
        if (made.getItem() instanceof EternalArmorItem piece) {
            EternalMekaSuit.Forged forged = EternalMekaSuit.forge(source, piece.slot(), registries);
            return new Forged(forged.piece(), forged.returned());
        }
        if (made.getItem() instanceof EternalBladeItem) {
            EternalMekaTool.Forged forged = EternalMekaTool.forge(source, made.getItem(), registries);
            return new Forged(forged.tool(), forged.returned());
        }
        made.applyComponents(source.getComponentsPatch());
        // A new tool: what it's made from has worn, but it hasn't.
        if (made.has(DataComponents.DAMAGE)) made.setDamageValue(0);
        return new Forged(made, List.of());
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return pattern.matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return result.create();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<ForgingRecipe> getSerializer() {
        return ModRecipes.FORGING.get();
    }

    @Override
    public RecipeType<ForgingRecipe> getType() {
        return ModRecipes.FORGING_TYPE.get();
    }

    /** It has no recipe book: the Forge's grid is filled by hand, from JEI or by a Pattern Provider. */
    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
