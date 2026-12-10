# Corail Tombstone without its magic, written into kubegroovy/data. Run: python3 -I tombstone.py <pack repo root>
#
# The pack keeps Tombstone's graves, Ghostly Shape, the Grave's Key, its enchantments and its decorative blocks, and
# takes out the rest: scrolls, tablets, books, dusts, gemstones, rituals, familiars, the flying carpet, potions, the
# Grave Guardian, holiday events and village sieges. Most of that is set off in config/tombstone-common.toml and
# config/tombstone-server.toml; this script does what the configs can't:
# - turns off the recipes that have no config switch,
# - stops the abandoned graves (a structure whose graves hand out Ritual Flutes) from generating,
# - lists every magic item in eternalblade:removed, which hides it from JEI and (through the companion mod's
#   remove_items loot modifier) strips it from all loot, including the pools Tombstone adds to tables in code:
#   suspicious sand and gravel, undead drops, boss drops, fishing and cats' morning gifts.
import json, os, sys

ROOT = os.path.join(sys.argv[1], "kubegroovy/data")
written = []

def write(path, obj):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")
    written.append(path)

# Recipes with no config switch. (The scrolls', tablets', books' and the rest go off with their item's config switch.)
NEVER = {"neoforge:conditions": [{"type": "neoforge:never"}]}
for r in ["ankh_of_prayer", "bone_needle", "bone_scepter", "fishing_rod_of_misadventure", "impregnated_diamond",
          "receptacle_capturable_type", "strange_scroll", "strange_tablet"]:
    write(f"tombstone/recipe/{r}.json", NEVER)

# The abandoned graves generate only in the biomes these tags list.
for kind in ["land", "ocean"]:
    write(f"tombstone/tags/worldgen/biome/has_structure/abandoned_grave_{kind}.json", {"replace": True, "values": []})

SCROLLS = ["aquatic_life", "feather_fall", "frost_resistance", "knowledge", "lightning_resistance", "mercy", "preservation",
           "projectile_reflection", "purification", "reach", "true_sight", "unstable_intangibility"]
REMOVED = (["ankh_of_prayer", "bag_of_seeds", "bone_needle", "bone_scepter", "christmas_gift", "christmas_hat",
            "dust_of_frost", "dust_of_vanishing", "fishing_rod_of_misadventure", "flying_carpet", "impregnated_diamond",
            "lollipop", "lost_tablet", "magic_scroll", "readable_scroll", "receptacle_of_familiar", "receptacle_of_soul",
            "ritual_flute", "seeker_rod", "smoke_ball", "strange_scroll", "strange_tablet", "villager_gift",
            "voodoo_poppet"]
           + [f"book_of_{b}" for b in ["disenchantment", "magic_impregnation", "oblivion", "recycling", "repairing",
                                       "scribe", "soulbound"]]
           + [f"gemstone_of_{g}" for g in ["familiar", "guardian", "merchant", "prayer"]]
           + [f"scroll_of_{s}" for s in SCROLLS]
           + [f"tablet_of_{t}" for t in ["assistance", "cupidity", "guard", "home", "recall"]])
write("eternalblade/tags/item/removed.json", {"values": [{"id": f"tombstone:{i}", "required": False} for i in sorted(REMOVED)]})
write("eternalblade/loot_modifiers/remove_removed_items.json",
      {"type": "eternalblade:remove_items", "conditions": [], "tag": "eternalblade:removed"})

# JEI hides them too.
hidden_path = os.path.join(ROOT, "c/tags/item/hidden_from_recipe_viewers.json")
hidden = json.load(open(hidden_path))
entry = {"id": "#eternalblade:removed", "required": False}
if entry not in hidden["values"]:
    hidden["values"].append(entry)
with open(hidden_path, "w", encoding="utf-8") as f:
    json.dump(hidden, f, indent=2)
    f.write("\n")
print(len(written), "files written;", len(REMOVED), "items removed")
