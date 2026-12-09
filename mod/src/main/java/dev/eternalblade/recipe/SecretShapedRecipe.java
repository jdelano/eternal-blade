package dev.eternalblade.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

/**
 * A shaped crafting recipe that recipe viewers and the recipe book don't show: they skip "special" recipes, the kind
 * vanilla uses for map cloning and firework stars. The Eternium Blend uses it, because the Meridian Codex is meant to
 * be the only place its pattern can be learned.
 */
public class SecretShapedRecipe extends CustomRecipe {
    public static final MapCodec<SecretShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result))
            .apply(i, SecretShapedRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, SecretShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
            ItemStackTemplate.STREAM_CODEC, r -> r.result,
            SecretShapedRecipe::new);

    private final ShapedRecipePattern pattern;
    private final ItemStackTemplate result;

    public SecretShapedRecipe(ShapedRecipePattern pattern, ItemStackTemplate result) {
        this.pattern = pattern;
        this.result = result;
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
    public RecipeSerializer<SecretShapedRecipe> getSerializer() {
        return ModRecipes.SECRET_SHAPED.get();
    }
}
