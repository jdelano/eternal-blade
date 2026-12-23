# The armor, sword and pickaxe chains' recipes, diamond armor's removal from trades and loot, and Froststeel's removal, written
# into kubegroovy/data. Run: python3 -I armor_chain.py <pack repo root>
#
# Every tier is crafted from the tier before it: the old piece goes in the hole where it sits on a player (a sword's in
# its hilt, where the stick goes), and Cucumber's shaped_transfer_damage recipe (the one Mystical Agriculture uses for
# its own gear) copies its enchantments and name onto the new piece; the companion mod mends what it makes, so an
# upgrade comes out unworn (recipe/FreshUpgrade, John's call). Netherite stays vanilla's smithing upgrade;
# prudentium to supremium stay Mystical Agriculture's own; the MekaSuit's recipes are hand-written in
# kubegroovy/data/mekanism. The sword chain goes on to Mekanism's Atomic Disassembler, made here from a dragonsteel sword,
# and its Meka-Tool; the Eternal Forge forges the Eternal Blade from that (the companion mod's EternalForgeBlockEntity).
import json, os, sys

ROOT = os.path.join(sys.argv[1], "kubegroovy/data")
SLOTS = ["helmet", "chestplate", "leggings", "boots"]
# The old piece (S) sits where the armor's hole is: under the helmet, at the chestplate's neck, between the legs, and
# between the boots.
PATTERNS = {"helmet": ["###", "#S#"], "chestplate": ["#S#", "###", "###"], "leggings": ["###", "#S#", "# #"], "boots": ["#S#", "# #"]}
written = []

def write(path, obj):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")
    written.append(path)

def upgrade(path, pattern, key, result):
    write(path, {"type": "cucumber:shaped_transfer_damage", "transfer_components": True, "category": "equipment",
                 "pattern": pattern, "key": key, "result": {"id": result}})

def tier(file_ns, file_prefix, material, old, new):
    """Four recipes: each `new` piece from the `old` piece of the same slot and `material` around it."""
    for slot in SLOTS:
        upgrade(f"{file_ns}/recipe/{file_prefix}{slot}.json", PATTERNS[slot], {"#": material, "S": old.format(slot=slot)},
                new.format(slot=slot))

tier("minecraft", "iron_", "#c:ingots/iron", "minecraft:copper_{slot}", "minecraft:iron_{slot}")
tier("undergarden", "cloggrum_", "undergarden:cloggrum_ingot", "minecraft:iron_{slot}", "undergarden:cloggrum_{slot}")
tier("undergarden", "utherium_", "undergarden:utherium_crystal", "undergarden:cloggrum_{slot}", "undergarden:utherium_{slot}")
tier("minecraft", "diamond_", "#c:gems/diamond", "undergarden:utherium_{slot}", "minecraft:diamond_{slot}")
for element in ["fire", "ice", "lightning"]:
    tier("iceandfire", f"dragonsteel_{element}_", f"iceandfire:dragonsteel_{element}_ingot", "mysticalagriculture:supremium_{slot}",
         f"iceandfire:dragonsteel_{element}_{{slot}}")
# Inferium: Mystical Agriculture's own recipe, with the netherite piece where it takes the diamond one.
for slot in SLOTS:
    upgrade(f"mysticalagriculture/recipe/gear/inferium_{slot}.json", [" G ", "ISI", " G "],
            {"G": "mysticalagriculture:inferium_gemstone", "I": "mysticalagriculture:inferium_ingot", "S": f"minecraft:netherite_{slot}"},
            f"mysticalagriculture:inferium_{slot}")

# The sword chain: copper, iron, cloggrum, utherium, diamond, netherite, the five Mystical Agriculture tiers, dragonsteel,
# then the Atomic Disassembler. Each sword is two of its material over the sword before it.
SWORD = ["#", "#", "S"]
def sword(file_ns, name, material, old, new):
    upgrade(f"{file_ns}/recipe/{name}.json", SWORD, {"#": material, "S": old}, new)
sword("minecraft", "iron_sword", "#c:ingots/iron", "minecraft:copper_sword", "minecraft:iron_sword")
sword("undergarden", "cloggrum_sword", "undergarden:cloggrum_ingot", "minecraft:iron_sword", "undergarden:cloggrum_sword")
# The utherium sword takes a forgotten sword too: the Forgotten Guardian's ingot upgrades a cloggrum sword at a smithing
# table, and that shouldn't end the chain.
sword("undergarden", "utherium_sword", "undergarden:utherium_crystal", ["undergarden:cloggrum_sword", "undergarden:forgotten_sword"],
      "undergarden:utherium_sword")
sword("minecraft", "diamond_sword", "#c:gems/diamond", "undergarden:utherium_sword", "minecraft:diamond_sword")
# Inferium: Mystical Agriculture's own recipe, with the netherite sword where it takes the diamond one.
upgrade("mysticalagriculture/recipe/gear/inferium_sword.json", [" G ", "ISI", " G "],
        {"G": "mysticalagriculture:inferium_gemstone", "I": "mysticalagriculture:inferium_ingot", "S": "minecraft:netherite_sword"},
        "mysticalagriculture:inferium_sword")
# The Inferium tools go on from netherite too (John's call): the netherite tool where the recipe takes the diamond one.
INFERIUM = {"G": "mysticalagriculture:inferium_gemstone", "I": "mysticalagriculture:inferium_ingot"}
for tool in ["pickaxe", "axe", "shovel", "hoe", "spear"]:
    upgrade(f"mysticalagriculture/recipe/gear/inferium_{tool}.json", [" G ", "ISI", " G "], {**INFERIUM, "S": f"minecraft:netherite_{tool}"},
            f"mysticalagriculture:inferium_{tool}")
# There's no netherite sickle or scythe, so those keep Mystical Agriculture's diamond one and take a netherite ingot as
# well, in the corner by the handle.
for tool in ["sickle", "scythe"]:
    upgrade(f"mysticalagriculture/recipe/gear/inferium_{tool}.json", [" G ", "ISI", "NG "],
            {**INFERIUM, "S": f"mysticalagriculture:diamond_{tool}", "N": "#c:ingots/netherite"}, f"mysticalagriculture:inferium_{tool}")
for element in ["fire", "ice", "lightning"]:
    sword("iceandfire", f"dragonsteel_{element}_sword", f"iceandfire:dragonsteel_{element}_ingot", "mysticalagriculture:supremium_sword",
          f"iceandfire:dragonsteel_{element}_sword")
# The pickaxe chain (John's call), like the swords': copper, iron, cloggrum, utherium, diamond, netherite, the five
# Mystical Agriculture tiers, dragonsteel, then the Eternium Pickaxe in the Eternal Forge (gen_data.py). Each pickaxe is
# three of its material over the pickaxe before it, which takes the upper stick's place in the handle, with the lower
# stick (dragonsteel's: a wither bone) under it. Netherite stays vanilla's smithing upgrade, Inferium is above, and
# prudentium to supremium are Mystical Agriculture's own, each from the one before.
PICKAXE = ["###", " S ", " / "]
def pickaxe(file_ns, name, material, old, new, handle="#c:rods/wooden"):
    upgrade(f"{file_ns}/recipe/{name}.json", PICKAXE, {"#": material, "S": old, "/": handle}, new)
pickaxe("minecraft", "iron_pickaxe", "#c:ingots/iron", "minecraft:copper_pickaxe", "minecraft:iron_pickaxe")
pickaxe("undergarden", "cloggrum_pickaxe", "undergarden:cloggrum_ingot", "minecraft:iron_pickaxe", "undergarden:cloggrum_pickaxe")
# Like the utherium sword, from a forgotten pickaxe too (the Forgotten Guardian's ingot upgrades a cloggrum one).
pickaxe("undergarden", "utherium_pickaxe", "undergarden:utherium_crystal", ["undergarden:cloggrum_pickaxe", "undergarden:forgotten_pickaxe"],
        "undergarden:utherium_pickaxe")
pickaxe("minecraft", "diamond_pickaxe", "#c:gems/diamond", "undergarden:utherium_pickaxe", "minecraft:diamond_pickaxe")
for element in ["fire", "ice", "lightning"]:
    pickaxe("iceandfire", f"dragonsteel_{element}_pickaxe", f"iceandfire:dragonsteel_{element}_ingot", "mysticalagriculture:supremium_pickaxe",
            f"iceandfire:dragonsteel_{element}_pickaxe", handle="#c:bones/wither")
# The Atomic Disassembler: Mekanism's recipe, with a dragonsteel sword of any element in the middle where the atomic alloy
# was (the alloy moves to the corners beside the handle). Cucumber copies from the sword, the grid's one item that wears.
upgrade("mekanism/recipe/atomic_disassembler.json", ["AEA", "ASA", "#I#"],
        {"A": "#mekanism:alloys/infused", "E": "mekanism:energy_tablet", "#": "#mekanism:alloys/atomic", "I": "#c:ingots/refined_obsidian",
         "S": [f"iceandfire:dragonsteel_{e}_sword" for e in ["fire", "ice", "lightning"]]},
        "mekanism:atomic_disassembler")
# The Meka-Tool: Mekanism's own recipe, but keeping the Disassembler's enchantments and name (eternalblade:keep_shaped:
# Cucumber's copies only from an item that wears). The Eternal Forge forges the Blade from it.
write("mekanism/recipe/meka_tool.json", {"type": "eternalblade:keep_shaped", "category": "equipment", "pattern": ["CoC", "P#P", "AEA"],
      "key": {"#": "mekanism:atomic_disassembler", "A": "#c:pellets/polonium", "C": "#c:circuits/ultimate", "E": "mekanism:basic_induction_cell",
              "P": "mekanism:hdpe_sheet", "o": "mekanism:configurator"},
      "keep": "mekanism:atomic_disassembler", "result": {"id": "mekanism:meka_tool"}})

# Froststeel: the Undergarden has no setting for it. Its recipes are turned off and its ore never generates; the raw
# froststeel and nuggets its loot still holds can't be made into anything.
NEVER = {"neoforge:conditions": [{"type": "neoforge:never"}]}
for r in ["blast_froststeel_item", "blast_raw_froststeel", "blast_shiverstone_froststeel_ore", "froststeel_axe", "froststeel_block",
          "froststeel_block_to_ingot", "froststeel_boots", "froststeel_chestplate", "froststeel_helmet", "froststeel_hoe",
          "froststeel_ingot_to_nugget", "froststeel_leggings", "froststeel_nugget_to_ingot", "froststeel_pickaxe", "froststeel_shovel",
          "froststeel_spear", "froststeel_sword", "raw_froststeel_block", "raw_froststeel_from_block", "smelt_froststeel_item",
          "smelt_raw_froststeel", "smelt_shiverstone_froststeel_ore"]:
    write(f"undergarden/recipe/{r}.json", NEVER)
write("undergarden/worldgen/placed_feature/froststeel_ore.json", {"feature": "undergarden:froststeel_ore",
      "placement": [{"type": "minecraft:count", "count": 0}, {"type": "minecraft:in_square"}, {"type": "minecraft:biome"}]})

# Diamond armor comes only from the chain (John's call), never ready-made. Armorers' level 4 and 5 trades were nothing but
# The dragonforge, ten times faster (John's call: it was a grind). Ice and Fire CE's forge gains a point a tick while its
# dragon breathes into it and loses one a tick while it doesn't, and makes the item at the recipe's cookTime: 1,000 for
# a dragonsteel ingot and 750 for a bottle of dragon blood, which a dragon's bursts of breath kept draining. These are
# its own recipes (data/iceandfire/recipe/dragonforge/) with a tenth of the time.
for element in ["fire", "ice", "lightning"]:
    write(f"iceandfire/recipe/dragonforge/dragonsteel_{element}_ingot.json",
          {"type": "iceandfire:dragonforge", "dragonType": element, "cookTime": 100, "input": "minecraft:iron_ingot",
           "blood": f"iceandfire:{element}_dragon_blood", "result": {"id": f"iceandfire:dragonsteel_{element}_ingot"}})
    write(f"iceandfire/recipe/dragonforge/{element}_dragon_blood.json",
          {"type": "iceandfire:dragonforge", "dragonType": element, "cookTime": 75, "input": f"#iceandfire:scales/dragon/{element}",
           "blood": "minecraft:glass_bottle", "result": {"id": f"iceandfire:{element}_dragon_blood"}})

# enchanted diamond armor, so those levels now add no trades; the tags keep #common_smith (empty in vanilla) for anything
# a mod adds there. The companion mod's remove_items loot modifier takes it out of every loot table: chests (Lootr's
# too), mobs' gear, fishing and archaeology.
for level in [4, 5]:
    write(f"minecraft/tags/villager_trade/armorer/level_{level}.json",
          {"replace": True, "values": [f"#minecraft:common_smith/level_{level}"]})
write("eternalblade/tags/item/not_in_loot.json", {"values": [f"minecraft:diamond_{slot}" for slot in SLOTS]})
write("eternalblade/loot_modifiers/remove_not_in_loot.json",
      {"type": "eternalblade:remove_items", "conditions": [], "tag": "eternalblade:not_in_loot"})

# JEI hides what can't be had.
FROSTSTEEL_ITEMS = [f"undergarden:{i}" for i in ["froststeel_ingot", "froststeel_nugget", "raw_froststeel", "froststeel_block",
                    "raw_froststeel_block", "shiverstone_froststeel_ore", "froststeel_helmet", "froststeel_chestplate",
                    "froststeel_leggings", "froststeel_boots", "froststeel_axe", "froststeel_hoe", "froststeel_pickaxe",
                    "froststeel_shovel", "froststeel_spear", "froststeel_sword"]]
hidden_path = os.path.join(ROOT, "c/tags/item/hidden_from_recipe_viewers.json")
hidden = json.load(open(hidden_path))
values = [v for v in hidden["values"] if not (isinstance(v, dict) and v.get("id", "").startswith("undergarden:"))]
values += [{"id": i, "required": False} for i in FROSTSTEEL_ITEMS]
hidden["values"] = values
with open(hidden_path, "w", encoding="utf-8") as f:
    json.dump(hidden, f, indent=2)
    f.write("\n")
print(len(written), "files written")
