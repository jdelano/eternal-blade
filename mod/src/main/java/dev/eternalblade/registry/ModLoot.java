package dev.eternalblade.registry;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.loot.AddItemModifier;
import dev.eternalblade.loot.ChapterLootModifier;
import dev.eternalblade.loot.RemoveItemsModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLoot {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EternalBlade.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemModifier>> ADD_ITEM =
            MODIFIERS.register("add_item", () -> AddItemModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<RemoveItemsModifier>> REMOVE_ITEMS =
            MODIFIERS.register("remove_items", () -> RemoveItemsModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ChapterLootModifier>> CHAPTER_LOOT =
            MODIFIERS.register("chapter_loot", () -> ChapterLootModifier.CODEC);

    private ModLoot() {}
}
