package dev.eternalblade.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Takes every item in a tag out of a loot table's results. With no conditions it applies to every table, including the
 * pools other mods add to tables in code, so it reaches loot that a data file can't: the pack uses it for the items it
 * takes out of the game (the {@code eternalblade:removed} tag, in kubegroovy/data).
 */
public class RemoveItemsModifier extends LootModifier {
    public static final MapCodec<RemoveItemsModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i)
            .and(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(m -> m.tag))
            .apply(i, RemoveItemsModifier::new));

    private final TagKey<Item> tag;

    public RemoveItemsModifier(LootItemCondition[] conditions, int priority, TagKey<Item> tag) {
        super(conditions, priority);
        this.tag = tag;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.removeIf(stack -> stack.is(tag));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
