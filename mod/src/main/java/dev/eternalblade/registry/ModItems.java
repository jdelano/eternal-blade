package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalArmor;
import dev.eternalblade.armor.EternalArmorItem;
import dev.eternalblade.item.EngineHeartItem;
import dev.eternalblade.item.EternalBladeItem;
import dev.eternalblade.item.EterniumPaxelItem;
import dev.eternalblade.item.EterniumTools;
import dev.eternalblade.item.JournalItem;
import dev.eternalblade.item.LegendItem;
import dev.eternalblade.item.LoreBlockItem;
import dev.eternalblade.item.LoreItem;
import dev.eternalblade.item.SchematicItem;
import dev.eternalblade.item.VaultDoorItem;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.RelicItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EternalBlade.MODID);

    public static final Map<Relic, DeferredItem<RelicItem>> RELICS = new EnumMap<>(Relic.class);
    public static final Map<Relic, DeferredItem<SchematicItem>> SCHEMATICS = new EnumMap<>(Relic.class);

    /** journal_1 to journal_9 (journal_8 is Ada Vane's), then final_journal. */
    public static final List<DeferredItem<JournalItem>> JOURNALS = new ArrayList<>();
    public static final DeferredItem<JournalItem> FINAL_JOURNAL;
    /** The Legend of the Meridian: every player's first book, the story as this world tells it. */
    public static final DeferredItem<LegendItem> LEGEND;

    public static final DeferredItem<LoreItem> ETERNIUM_BLEND = lore("eternium_blend", Rarity.RARE, 64);
    public static final DeferredItem<LoreItem> ETERNIUM_INGOT = lore("eternium_ingot", Rarity.EPIC, 64);
    /** The nine Relics fused in the Eternal Forge: the heart of the Eternal Crown. */
    public static final DeferredItem<LoreItem> RELIC_CORE = lore("relic_core", Rarity.EPIC, 1);
    public static final DeferredItem<LoreItem> FOLD_COORDINATES = lore("fold_coordinates", Rarity.EPIC, 1);
    /**
     * From the Archive's vault, the last in the story: picking it up reveals the Blend's last square. Like a Schematic,
     * it comes back after crafting the Eternal Forge, so a team can share it.
     */
    public static final DeferredItem<SchematicItem> FORGE_PLANS = ITEMS.registerItem("forge_plans", SchematicItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    /** Ada's plans for the Breach Stabilizer, on her bench in her workshop on the Moon; like a Schematic, they come back after crafting. */
    public static final DeferredItem<SchematicItem> STABILIZER_PLANS = ITEMS.registerItem("stabilizer_plans", SchematicItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    /** The other card the Fold Gate takes: it opens to the Outer Fold. Entropy leaves each player one, once. */
    public static final DeferredItem<LoreItem> OUTER_FOLD_COORDINATES = lore("outer_fold_coordinates", Rarity.EPIC, 1);
    public static final DeferredItem<LoreItem> ENTROPYS_CORE = lore("entropys_core", Rarity.EPIC, 64);
    /** From the Outer Fold's chests: eight round an Eternium Ingot make a Core. */
    public static final DeferredItem<LoreItem> ENTROPY_CORE_SHARD = lore("entropy_core_shard", Rarity.EPIC, 64);
    /** Torn out of the Maelstrom's wreck: Ilse Marrow's vault opens once it's set on the pedestal outside her door. */
    public static final DeferredItem<EngineHeartItem> ENGINE_HEART = ITEMS.registerItem("engine_heart", EngineHeartItem::new,
            () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    /** Dropped by a Warden a player kills: set in the Archive's sculk lock, it lets Dov Arkell's vault door open. */
    public static final DeferredItem<LoreItem> WARDEN_TENDRIL = lore("warden_tendril", Rarity.EPIC, 16);
    /** The Meridian Mark: what quests pay, and what the quest book's Exchange chapter takes. */
    public static final DeferredItem<LoreItem> COIN = lore("coin", Rarity.UNCOMMON, 64);

    public static final DeferredItem<BlockItem> MERIDIAN_STONE = ITEMS.registerSimpleBlockItem(ModBlocks.MERIDIAN_STONE);
    public static final DeferredItem<BlockItem> MERIDIAN_BRICKS = ITEMS.registerSimpleBlockItem(ModBlocks.MERIDIAN_BRICKS);
    public static final DeferredItem<BlockItem> ETERNIUM_BLOCK = blockItem("eternium_block", ModBlocks.ETERNIUM_BLOCK, Rarity.EPIC);
    public static final DeferredItem<BlockItem> COMPRESSED_ETERNIUM_BLOCK =
            blockItem("compressed_eternium_block", ModBlocks.COMPRESSED_ETERNIUM_BLOCK, Rarity.EPIC);
    public static final DeferredItem<BlockItem> NETHER_STAR_BLOCK = blockItem("nether_star_block", ModBlocks.NETHER_STAR_BLOCK, Rarity.RARE);
    public static final DeferredItem<BlockItem> COMPRESSED_NETHER_STAR_BLOCK =
            blockItem("compressed_nether_star_block", ModBlocks.COMPRESSED_NETHER_STAR_BLOCK, Rarity.EPIC);
    public static final DeferredItem<LoreBlockItem> MINING_TELEPORTER = ITEMS.registerItem("mining_teleporter",
            props -> new LoreBlockItem(ModBlocks.MINING_TELEPORTER.get(), props),
            () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.UNCOMMON));

    /**
     * The endgame pieces the quests already name. They work in later versions of the mod; for now they are plain items
     * with no recipe, so the quest book can refer to them.
     */
    public static final List<DeferredItem<LoreItem>> NOT_BUILT_YET = new ArrayList<>();
    /** For testing Entropy's creatures, until they spawn on their own. */
    public static final List<DeferredItem<SpawnEggItem>> SPAWN_EGGS = new ArrayList<>();
    /** How the Eternal Armor looks worn (assets/eternalblade/equipment/eternium.json). */
    public static final ResourceKey<EquipmentAsset> ETERNIUM_ARMOR = ResourceKey.create(EquipmentAssets.ROOT_ID, EternalBlade.id("eternium"));
    /** The Eternal Armor's pieces by slot: a full set takes hits on the chestplate's shield first (armor/EternalShield). */
    public static final Map<EquipmentSlot, DeferredItem<EternalArmorItem>> ETERNAL_ARMOR = new EnumMap<>(EquipmentSlot.class);
    /** The Eternal Blade (item/EternalBladeItem): set where the finale's items are registered, below. */
    public static DeferredItem<EternalBladeItem> ETERNAL_BLADE;
    /** The Eternium Pickaxe, Axe and Shovel (item/EterniumTools). */
    public static final DeferredItem<Item> ETERNIUM_PICKAXE;
    public static final DeferredItem<AxeItem> ETERNIUM_AXE;
    public static final DeferredItem<ShovelItem> ETERNIUM_SHOVEL;
    /** The Eternium Paxel (item/EterniumPaxelItem), crafted from the three. */
    public static final DeferredItem<EterniumPaxelItem> ETERNIUM_PAXEL;
    private static final Map<String, EquipmentSlot> WORN = Map.of("eternal_crown", EquipmentSlot.HEAD,
            "eternal_chestplate", EquipmentSlot.CHEST, "eternal_leggings", EquipmentSlot.LEGS, "eternal_boots", EquipmentSlot.FEET);

    static {
        for (Relic relic : Relic.values()) {
            var item = ITEMS.registerItem(relic.id(), props -> new RelicItem(relic, props),
                    () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
            var schematic = ITEMS.registerItem(relic.schematicId(), SchematicItem::new,
                    () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
            RELICS.put(relic, item);
            SCHEMATICS.put(relic, schematic);
            relic.bind(item, schematic);
        }
        for (int i = 1; i <= 9; i++) {
            JOURNALS.add(journal("journal_" + i));
        }
        FINAL_JOURNAL = journal("final_journal");
        LEGEND = ITEMS.registerItem("legend", LegendItem::new,
                () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
        ITEMS.registerItem("star_door", props -> new VaultDoorItem(ModBlocks.STAR_DOOR.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("reactor_core", props -> new LoreBlockItem(ModBlocks.REACTOR_CORE.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        for (Relic relic : Relic.values()) {
            var door = ModBlocks.VAULT_DOORS.get(relic);
            ITEMS.registerItem("vault_door_" + relic.chapter(), props -> new VaultDoorItem(door.get(), props),
                    () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        }
        ITEMS.registerItem("waygate_core", props -> new LoreBlockItem(ModBlocks.WAYGATE_CORE.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        ITEMS.registerItem("waygate_frame", props -> new BlockItem(ModBlocks.WAYGATE_FRAME.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("waygate_socket", props -> new BlockItem(ModBlocks.WAYGATE_SOCKET.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("maelstrom_hull", props -> new BlockItem(ModBlocks.MAELSTROM_HULL.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("heart_pedestal", props -> new BlockItem(ModBlocks.HEART_PEDESTAL.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("archive_lock", props -> new BlockItem(ModBlocks.ARCHIVE_LOCK.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        ITEMS.registerItem("meridian_hatch", props -> new BlockItem(ModBlocks.MERIDIAN_HATCH.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        for (var block : List.of(ModBlocks.FOLD_STONE, ModBlocks.FOLD_BRICKS, ModBlocks.FOLD_BRICK_STAIRS, ModBlocks.FOLD_TILES,
                ModBlocks.FOLD_RIFT, ModBlocks.SEALED_ETERNIUM_FRAME, ModBlocks.STASIS_FIELD)) {
            ITEMS.registerItem(block.getId().getPath(), props -> new BlockItem(block.get(), props),
                    () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
        }
        for (var block : List.of(ModBlocks.ETERNAL_FORGE, ModBlocks.RELIC_MOUNT, ModBlocks.FORGE_CASING, ModBlocks.FORGE_POWER_PORT,
                ModBlocks.FORGE_INTERFACE)) {
            ITEMS.registerItem(block.getId().getPath(), props -> new LoreBlockItem(block.get(), props),
                    () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        }
        ITEMS.registerItem("eternium_furnace", props -> new LoreBlockItem(ModBlocks.ETERNIUM_FURNACE.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        ITEMS.registerItem("uplink", props -> new LoreBlockItem(ModBlocks.UPLINK.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        for (var block : List.of(ModBlocks.BREACH_STABILIZER, ModBlocks.ETERNIUM_FRAME, ModBlocks.FOLD_GATE_CONTROLLER)) {
            ITEMS.registerItem(block.getId().getPath(), props -> new LoreBlockItem(block.get(), props),
                    () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        }
        for (var block : List.of(ModBlocks.ETERNIUM_GENERATOR, ModBlocks.MERIDIAN_ENGINE)) {
            ITEMS.registerItem(block.getId().getPath(), props -> new LoreBlockItem(block.get(), props),
                    () -> new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC).fireResistant());
        }
        for (String id : List.of("eternal_crown", "eternal_chestplate", "eternal_leggings", "eternal_boots", "eternal_blade")) {
            if (id.equals("eternal_blade")) { // built: 10,000 damage a hit, and the Arc Blade
                ETERNAL_BLADE = ITEMS.registerItem(id, EternalBladeItem::new, EternalBladeItem::properties);
                continue;
            }
            EquipmentSlot slot = WORN.get(id);
            if (slot != null) { // built: its defense, and the shield on the chestplate
                ETERNAL_ARMOR.put(slot, ITEMS.registerItem(id, props -> new EternalArmorItem(slot, props), () -> EternalArmor.properties(slot)));
                continue;
            }
            NOT_BUILT_YET.add(lore(id, Rarity.EPIC, 1));
        }
        ETERNIUM_PICKAXE = ITEMS.registerItem("eternium_pickaxe", Item::new, EterniumTools::pickaxe);
        ETERNIUM_AXE = ITEMS.registerItem("eternium_axe", EterniumTools::axe, EterniumTools::common);
        ETERNIUM_SHOVEL = ITEMS.registerItem("eternium_shovel", EterniumTools::shovel, EterniumTools::common);
        ETERNIUM_PAXEL = ITEMS.registerItem("eternium_paxel", EterniumPaxelItem::new, EterniumPaxelItem::properties);
        for (var type : List.of(ModEntities.ENTROPY_ZOMBIE, ModEntities.ENTROPY_SKELETON, ModEntities.ENTROPY_BLAZE,
                ModEntities.RESONATOR, ModEntities.ENTROPY)) {
            SPAWN_EGGS.add(ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new,
                    () -> new Item.Properties().spawnEgg(type.get())));
        }
    }

    private ModItems() {}

    private static DeferredItem<JournalItem> journal(String id) {
        return ITEMS.registerItem(id, props -> new JournalItem(id, props),
                () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
    }

    private static DeferredItem<LoreItem> lore(String id, Rarity rarity, int stack) {
        return ITEMS.registerItem(id, LoreItem::new, () -> new Item.Properties().stacksTo(stack).rarity(rarity).fireResistant());
    }

    private static DeferredItem<BlockItem> blockItem(String id, Supplier<? extends Block> block, Rarity rarity) {
        return ITEMS.registerItem(id, props -> new BlockItem(block.get(), props),
                () -> new Item.Properties().useBlockDescriptionPrefix().rarity(rarity).fireResistant());
    }
}
