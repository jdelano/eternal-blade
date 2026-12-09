package dev.eternalblade.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Puts one of the companion mod's items into a loot table's results. With {@code "replace": true} it takes the place of
 * what the table rolled instead: brushing suspicious sand or gravel only ever gives the first item, so adding to it
 * wouldn't work. Which tables it applies to, and how often, is up to its conditions.
 */
public class AddItemModifier extends LootModifier {
    public static final MapCodec<AddItemModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i)
            .and(ItemStackTemplate.CODEC.fieldOf("item").forGetter(m -> m.item))
            .and(Codec.BOOL.optionalFieldOf("replace", false).forGetter(m -> m.replace))
            .apply(i, AddItemModifier::new));

    private final ItemStackTemplate item;
    private final boolean replace;

    public AddItemModifier(LootItemCondition[] conditions, int priority, ItemStackTemplate item, boolean replace) {
        super(conditions, priority);
        this.item = item;
        this.replace = replace;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (replace) loot.clear();
        loot.add(item.create());
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
