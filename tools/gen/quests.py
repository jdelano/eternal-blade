# The Eternal Blade's quest book. Run: python3 quests.py <pack repo root>
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from quests_lib import *

EB = "eternalblade:"
ch = []

def relic_rewards(): return [levels(10)]

# ---------------------------------------------------------------- Prologue
p = Chapter("prologue", "prologue", "Prologue: The First Page", "Learn the basics, and find a journal nobody has read in a very long time.", "minecraft:brush", 0)
p.q("welcome", 0, 0, "The Eternal Blade", [
    "Long ago, nine engineers called the Meridian built a machine to run their world, Halcyon. It learned to unmake whatever it touched, and they came to call it Entropy.",
    "",
    "They sealed it away in a pocket dimension, the Fold, and crossed into this world. The Fold is failing.",
    "",
    "This book follows the trail they left: nine chapters, nine Relics, and one blade forged to finish what they started. It won't walk you through every mod in the pack; it points the way and leaves the rest to you."],
    [check("Begin")], shape="gear", size=1.5, subtitle="Nine engineers. Nine vaults. One blade.")
p.q("furnace", 2, -1.5, "Faster Fires", [
    "Iron Furnaces smelt faster than vanilla furnaces, and you can upgrade one in place later instead of breaking it."],
    [item("ironfurnaces:iron_furnace")], deps=["welcome"], rewards=[levels(2)])
p.q("brush", 2, 1.5, "A Steady Hand", [
    "Archaeology is slow, careful work. Craft a brush: you'll need it to dig through suspicious sand and gravel without destroying what's inside."],
    [item("minecraft:brush")], deps=["welcome"], rewards=[levels(2)])
p.q("journal_1", 4.5, 1.5, "The First Page", [
    "Somewhere in the world's oldest ruins lies a journal written by one of the Meridian.",
    "",
    "Brush the suspicious gravel of trail ruins (the rare finds are the likeliest) or the suspicious sand of a desert well. Use the journal once you have it: it's meant to be read.",
    "",
    "Corin Hale's journal is the first link in a chain. Every vault the Meridian sealed holds the next one."],
    [item(EB + "journal_1")], deps=["brush"], rewards=[CODEX, levels(5)], shape="rsquare", size=1.5,
    subtitle="Corin Hale's journal")
p.q("codex", 6.5, 3, "The Meridian Codex", [
    "The Codex came with the journal. Its pages are blank for now.",
    "",
    "Each Meridian vault reveals one square of the recipe for Eternium Blend, the only way to make Eternium. The recipe isn't shown anywhere else, so keep the Codex safe and check it after every vault."],
    [check("Read the Codex")], deps=["journal_1"], optional=True)
p.q("ferrite", 4.5, -1.5, "Ferrite", [
    "Iron Vault's ferrite ore turns up alongside iron. Smelt it into ferrite ingots: they're the backbone of everything Iron Vault makes, and the first Relic needs two."],
    [item("ironvault:ferrite_ingot", 4)], deps=["furnace"], rewards=[levels(2)])
p.q("vault_chest", 6.5, -1.5, "A Place for Everything", [
    "The Vault Chest is the heart of an Iron Vault network: every container you link to it becomes one searchable inventory."],
    [item("ironvault:vault_chest")], deps=["ferrite"], rewards=[levels(2)])
p.q("power", 8.5, -3, "Power Cell", [
    "An Iron Vault network runs on power. A Power Cell stores it; a Coal Generator or Solar Panel fills it."],
    [item("ironvault:power_cell"), item("ironvault:coal_generator", title="Coal Generator")], deps=["vault_chest"], rewards=[levels(2)])
p.q("terminal", 8.5, -1.5, "Terminal", ["A Terminal lets you reach the whole network from one screen."],
    [item("ironvault:terminal")], deps=["vault_chest"], rewards=[levels(2)])
p.q("disk_drive", 8.5, 0, "Disk Drive", ["Storage disks hold thousands of items in a single block. Put them in a Disk Drive to add them to the network."],
    [item("ironvault:disk_drive"), item("ironvault:copper_storage_disk")], deps=["vault_chest"], rewards=[levels(2)])
p.q("vault_circuit", 10.5, -1.5, "Vault Circuit", [
    "Vault Circuits go into Iron Vault's better machines, and into the first Relic. Make a spare."],
    [item("ironvault:vault_circuit", 2)], deps=["power", "terminal", "disk_drive"], rewards=[levels(3)])
ch.append(p)

def chapter(n, key, title, subtitle, icon):
    c = Chapter(key, key, f"{n}. {title}", subtitle, icon, n)
    c.hidden = True
    return c

def opening(c, n, prev, engineer, desc):
    """The chapter's first quest: the journal that leads into it. Hidden until the previous vault is done."""
    return c.q("journal", 0, 0, f"{engineer}'s Journal", desc, [item(EB + f"journal_{n}")], deps=[prev],
               shape="rsquare", size=1.5, hide=True)

def relic_quest(c, rid, name, x, y, desc, deps):
    return c.q("relic", x, y, name, desc + ["", "Wear it in one of your Relic slots (open your inventory and use the Curios button). Relics keep working in every chapter after this one."],
               [item(EB + rid)], deps=deps, rewards=relic_rewards(), shape="gear", size=2)

def vault_quest(c, n, x, y, title, desc, task, deps):
    rewards = [give(EB + f"journal_{n + 1}"), levels(15)] if n < 9 else [levels(15)]
    return c.q("vault", x, y, title, desc + ["", "Inside, take the next journal and check the Codex: one more square of the Eternium Blend is revealed."]
               if n < 9 else desc, task, deps=deps, rewards=rewards, shape="hexagon", size=2.5)

# ---------------------------------------------------------------- 1. Salt and Iron
c = chapter(1, "chapter_1_salt_and_iron", "Salt and Iron", "Corin Hale's vault, beneath an ocean monument.", EB + "tidewalkers_astrolabe")
opening(c, 1, "prologue/journal_1", "Corin Hale", [
    "Corin's vault lies beneath an ocean monument, where the water drowns, the guardians watch, and their curse slows your hands.",
    "",
    "He built the Tidewalker's Astrolabe to survive it. Its Schematic is hidden under the sand of warm ocean ruins, and it needs a Heart of the Sea from buried treasure."])
c.q("shipwreck", 2.5, -2, "Shipwrecks", [
    "Wrecked ships carry treasure maps. Follow one to the X and dig."],
    [structure("minecraft:shipwreck", "Find a shipwreck")], deps=["journal"], rewards=[levels(2)])
c.q("heart", 4.5, -2, "Buried Treasure", ["Every buried treasure chest holds a Heart of the Sea."],
    [item("minecraft:heart_of_the_sea")], deps=["shipwreck"], rewards=[levels(3)])
c.q("ruins", 2.5, 0, "Warm Ocean Ruins", [
    "Corin hid his Schematic in the warm ocean ruins. Brush their suspicious sand; any of it might hold the plans."],
    [structure("minecraft:ocean_ruin_warm", "Find warm ocean ruins")], deps=["journal"], rewards=[levels(2)])
c.q("schematic", 4.5, 0, "The Astrolabe's Schematic", [
    "A Meridian Schematic is a recipe that comes back after crafting, like a bucket, so you'll only ever need one."],
    [item(EB + "schematic_astrolabe")], deps=["ruins"], rewards=[levels(3)], shape="diamond")
c.q("navigation", 4.5, 2, "Navigator's Kit", ["A compass, a clock and a spyglass: Corin never went anywhere without them."],
    [item("minecraft:compass"), item("minecraft:clock"), item("minecraft:spyglass")], deps=["journal"], rewards=[levels(2)])
c.q("power", 2.5, 4, "First Power", [
    "Mekanism's machines run on power. A Heat Generator burns fuel or sits by lava; Universal Cables carry the power to your machines."],
    [item("mekanismgenerators:heat_generator"), item("mekanism:basic_universal_cable", 8)], deps=["journal"], rewards=[levels(2)])
c.q("infuser", 4.5, 4, "Metallurgic Infuser", ["Infuse iron with carbon to make steel, the metal half of Mekanism is built from."],
    [item("mekanism:metallurgic_infuser")], deps=["power"], rewards=[levels(2)])
c.q("steel", 6.5, 4, "Steel", ["Make steel ingots. You'll need a lot of them over the next few chapters."],
    [item("mekanism:ingot_steel", 8)], deps=["infuser"], rewards=[levels(3)])
c.q("enrichment", 4.5, 6, "Ore Doubling", ["An Enrichment Chamber turns one ore into two dusts."],
    [item("mekanism:enrichment_chamber")], deps=["power"], rewards=[levels(2)])
c.q("provider", 6.5, 6, "Let the Network Do It", [
    "Put a Pattern Provider next to the Enrichment Chamber and your Iron Vault network will feed it raw ore and collect the dust."],
    [item("ironvault:pattern_provider"), item("ironvault:pattern_terminal")], deps=["enrichment", "prologue/vault_circuit"], rewards=[levels(3)])
relic_quest(c, "tidewalkers_astrolabe", "Tidewalker's Astrolabe", 8.5, 1, [
    "Craft the Astrolabe from its Schematic, the Heart of the Sea, the navigator's kit, steel, two ferrite ingots and a vault circuit.",
    "",
    "Wearing it you breathe underwater, swim fast, mine at full speed underwater, and shrug off the guardians' Mining Fatigue."],
    ["heart", "schematic", "navigation", "steel"])
vault_quest(c, 1, 11.5, 1, "Beneath the Monument", [
    "Find an ocean monument and go down. Corin's vault is sealed beneath it."],
    [structure("minecraft:monument", "Enter an ocean monument")], ["relic"])
c.q("guardian_farm", 11.5, 4, "Prismarine", [
    "The Codex's first square calls for prismarine crystals. A guardian farm at the monument will keep them coming."],
    [item("minecraft:prismarine_crystals", 64)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 2. The Shrouded Manor
c = chapter(2, "chapter_2_shrouded_manor", "The Shrouded Manor", "Mirela Ost's vault, in a woodland mansion's secret rooms.", EB + "last_breath_locket")
opening(c, 2, "chapter_1_salt_and_iron/vault", "Mirela Ost", [
    "Mirela sealed her vault in the secret rooms of a woodland mansion, among vindicators and evokers that hit hard.",
    "",
    "The illagers raided her camp and carried her Schematic off to one of their outposts. A village cartographer will sell you a map to the mansion."])
c.q("village", 2.5, -2, "Villagers", ["Find a village. A cartographer there sells the woodland explorer map."],
    [structure("#minecraft:village", "Find a village")], deps=["journal"], rewards=[levels(2)])
c.q("map", 4.5, -2, "The Woodland Explorer Map", ["Trade with a cartographer for the map that leads to a woodland mansion."],
    [check("I have the map")], deps=["village"], rewards=[levels(2)])
c.q("outpost", 2.5, 0, "Pillager Outpost", ["The illagers took Mirela's Schematic to an outpost. Take it back."],
    [structure("minecraft:pillager_outpost", "Find a pillager outpost")], deps=["journal"], rewards=[levels(2)])
c.q("schematic", 4.5, 0, "The Locket's Schematic", ["Mirela's plans, recovered."],
    [item(EB + "schematic_locket")], deps=["outpost"], rewards=[levels(3)], shape="diamond")
c.q("gifts", 4.5, 2, "Gold and Green", ["A golden apple, a glistering melon slice, two emeralds and a gold ingot."],
    [item("minecraft:golden_apple"), item("minecraft:glistering_melon_slice"), item("minecraft:emerald", 2), item("minecraft:gold_ingot")],
    deps=["journal"], rewards=[levels(2)])
c.q("purification", 2.5, 4, "Ore Tripling", [
    "A Purification Chamber, fed oxygen from an Electrolytic Separator, turns one ore into three clumps."],
    [item("mekanism:purification_chamber"), item("mekanism:electrolytic_separator")], deps=["journal"], rewards=[levels(3)])
c.q("circuit", 4.5, 4, "Basic Control Circuit", ["The first of Mekanism's circuits. Every tier after it starts here."],
    [item("mekanism:basic_control_circuit", 4)], deps=["purification"], rewards=[levels(2)])
relic_quest(c, "last_breath_locket", "Last Breath Locket", 7, 1, [
    "The Schematic, a golden apple, a glistering melon slice, two emeralds, a gold ingot, two steel ingots and a basic control circuit.",
    "",
    "Once every 10 minutes, a blow that would kill you leaves you on one heart instead."],
    ["schematic", "gifts", "circuit"])
vault_quest(c, 2, 10, 1, "The Secret Rooms", ["Find the woodland mansion and search it for Mirela's vault."],
    [structure("minecraft:mansion", "Enter a woodland mansion")], ["relic", "map"])
c.q("learner", 10, 4, "Hostile Neural Networks", [
    "Evokers drop Totems of Undying. Once you've fought them, a Deep Learner can study them, and a Simulation Chamber and Loot Fabricator make totems without the fight. The Codex will want them."],
    [item("hostilenetworks:deep_learner"), item("hostilenetworks:sim_chamber"), item("hostilenetworks:loot_fabricator")],
    deps=["vault"], rewards=[levels(5)])
c.q("totems", 12, 4, "Totems on Demand", ["Make Totems of Undying without fighting for them."],
    [item("minecraft:totem_of_undying", 4)], deps=["learner"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 3. Ember and Steam
c = chapter(3, "chapter_3_ember_and_steam", "Ember and Steam", "Tobias Krell's vault, sunk in a lava sea below a Nether fortress.", EB + "ember_core")
opening(c, 3, "chapter_2_shrouded_manor/vault", "Tobias Krell", [
    "Tobias worked where the forge was hottest. His vault sits in a lava sea below a Nether fortress.",
    "",
    "His Schematic is in a ruined portal on the Nether side. Bring fire resistance potions for the road through the wastes and the basalt deltas."])
c.q("nether", 2.5, -2, "Into the Nether", ["Build a portal and step through."],
    [dimension("minecraft:the_nether", "Enter the Nether")], deps=["journal"], rewards=[levels(2)])
c.q("deltas", 4.5, -3, "Basalt Deltas", ["Ash, basalt and magma cubes. Their magma cream is part of the Ember Core."],
    [biome("minecraft:basalt_deltas", "Visit the basalt deltas"), item("minecraft:magma_cream", 2)], deps=["nether"], rewards=[levels(2)])
c.q("quartz", 4.5, -1, "Nether Quartz", ["Nether quartz ore is everywhere in the wastes."],
    [item("minecraft:quartz", 2)], deps=["nether"], rewards=[levels(1)])
c.q("portal", 6.5, -2, "A Ruined Portal", ["Search the ruined portals on the Nether side for Tobias's Schematic."],
    [structure("minecraft:ruined_portal_nether", "Find a ruined portal in the Nether")], deps=["nether"], rewards=[levels(2)])
c.q("schematic", 8.5, -2, "The Ember Core's Schematic", ["Singed at the edges, but whole."],
    [item(EB + "schematic_ember_core")], deps=["portal"], rewards=[levels(3)], shape="diamond")
c.q("powah", 2.5, 2, "Powah", [
    "Powah's generators are simple and strong. A Furnator burns anything that burns, and Energy Cells hold what it makes."],
    [item("powah:furnator_starter"), item("powah:energy_cell_starter")], deps=["journal"], rewards=[levels(2)])
c.q("circuit", 4.5, 2, "Advanced Control Circuit", ["The next tier of circuit."],
    [item("mekanism:advanced_control_circuit", 2)], deps=["powah"], rewards=[levels(2)])
c.q("autocrafting", 4.5, 4, "Autocrafting", [
    "Iron Vault can craft for you. Encode patterns at a Pattern Encoding Terminal and an Autocrafter makes what you ask for."],
    [item("ironvault:autocrafter"), item("ironvault:blank_pattern", 8)], deps=["journal"], rewards=[levels(3)])
relic_quest(c, "ember_core", "Ember Core", 9, 1, [
    "The Schematic, two magma cream, two nether quartz, two steel ingots, a lava bucket and an advanced control circuit.",
    "",
    "Fire and lava can't hurt you, and lava is as clear as water."],
    ["schematic", "deltas", "quartz", "circuit"])
vault_quest(c, 3, 12, 1, "The Lava Sea", ["Find a Nether fortress. Tobias's vault is sunk in the lava below it."],
    [structure("minecraft:fortress", "Enter a Nether fortress")], ["relic"])
c.q("blaze_farm", 12, 4, "Blaze Farm", ["Blaze powder is one of the Codex's squares. A blaze farm at the fortress keeps it coming."],
    [item("minecraft:blaze_rod", 32)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 4. The Wyrm's Hoard
c = chapter(4, "chapter_4_wyrms_hoard", "The Wyrm's Hoard", "Sefa Lind's vault, in a dragon's roost: only flight reaches it.", EB + "skyward_gyroscope")
opening(c, 4, "chapter_3_ember_and_steam/vault", "Sefa Lind", [
    "Sefa hid her vault in a dragon's roost, where wing buffets and long falls kill anyone who can't fly.",
    "",
    "Her Schematic waits in the End, on a ship beside the elytra. The Skyward Gyroscope she designed gives true flight."])
c.q("end", 2.5, -2, "The End", ["Find a stronghold, fill the portal and go through."],
    [dimension("minecraft:the_end", "Enter the End")], deps=["journal"], rewards=[levels(3)])
c.q("dragon", 4.5, -2, "The Ender Dragon", ["The dragon guards the island. Beat it to open the way to the outer islands."],
    [kill("minecraft:ender_dragon")], deps=["end"], rewards=[levels(10)])
c.q("city", 6.5, -2, "End Cities", ["The outer islands are dotted with End cities. Some have a ship."],
    [structure("minecraft:end_city", "Find an End city"), item("minecraft:shulker_shell", 2)], deps=["dragon"], rewards=[levels(3)])
c.q("elytra", 8.5, -3, "Elytra", ["Every End ship carries a pair of elytra."], [item("minecraft:elytra")], deps=["city"], rewards=[levels(3)])
c.q("schematic", 8.5, -1, "The Gyroscope's Schematic", ["On the ship, beside the elytra."],
    [item(EB + "schematic_gyroscope")], deps=["city"], rewards=[levels(3)], shape="diamond")
c.q("trial", 2.5, 1, "Trial Chambers", ["Breezes guard the trial chambers. One breeze rod is enough."],
    [structure("minecraft:trial_chambers", "Find trial chambers"), item("minecraft:breeze_rod")], deps=["journal"], rewards=[levels(3)])
c.q("energizing", 2.5, 3, "Energizing", [
    "Powah's Energizing Orb, surrounded by Energizing Rods, charges items with power: iron and gold become energized steel."],
    [item("powah:energizing_orb"), item("powah:energizing_rod_basic", 2), item("powah:steel_energized", 2)], deps=["journal"], rewards=[levels(3)])
c.q("jetpack", 4.5, 3, "Jetpack", ["Mekanism's jetpack runs on hydrogen. It's no replacement for flight, but it's a start."],
    [item("mekanism:jetpack")], deps=["journal"], rewards=[levels(2)])
c.q("circuit", 6.5, 3, "Elite Control Circuit", ["The third tier."], [item("mekanism:elite_control_circuit", 2)], deps=["jetpack"], rewards=[levels(2)])
relic_quest(c, "skyward_gyroscope", "Skyward Gyroscope", 11, 1, [
    "The Schematic, an elytra, a jetpack, two shulker shells, a breeze rod, two energized steel and an elite control circuit.",
    "",
    "Creative flight, no fall damage, and nothing knocks you back."],
    ["elytra", "schematic", "trial", "energizing", "circuit"])
vault_quest(c, 4, 14, 1, "The Roost", ["Find a dragon's roost (fire, ice or lightning) and get inside."],
    [structure("#eternalblade:dragon_roosts", "Find a dragon roost")], ["relic"])
c.q("dragonsteel", 14, 4, "Dragonsteel", ["Dragon blood and iron make dragonsteel, the best gear Ice and Fire has."],
    [item("iceandfire:dragonsteel_fire_ingot", title="Any dragonsteel ingot")], deps=["vault"], optional=True, rewards=[levels(5)])
c.q("shulker_farm", 16, 4, "Shulker Farm", ["Shulker shells are one of the Codex's squares. A farm, or a Shulker data model, keeps them coming."],
    [item("minecraft:shulker_shell", 32)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 5. Half-Life
c = chapter(5, "chapter_5_half_life", "Half-Life", "Oren Vask's bunker, at the bottom of a dungeon, and its sealed reactor hall.", EB + "leadheart_filter")
opening(c, 5, "chapter_4_wyrms_hoard/vault", "Oren Vask", [
    "Oren's bunker lies at the bottom of the deepest dungeon he could find. Its reactor hall is sealed, and the air inside burns with radiation.",
    "",
    "The hall door takes a Nether Star, so you'll have to summon the Wither."])
c.q("hazmat", 2.5, -2, "Hazmat Suit", ["Radiation goes straight through ordinary armor. A full hazmat suit keeps you safe in the upper rooms."],
    [item("mekanism:hazmat_mask"), item("mekanism:hazmat_gown"), item("mekanism:hazmat_pants"), item("mekanism:hazmat_boots")],
    deps=["journal"], rewards=[levels(3)])
c.q("dungeon", 4.5, -2, "Into the Deep", ["Find a Dungeon Crawl dungeon and go all the way down."],
    [structure("dungeoncrawl:dungeon", "Find a Dungeon Crawl dungeon")], deps=["hazmat"], rewards=[levels(3)])
c.q("schematic", 6.5, -2, "The Filter's Schematic", ["Oren left it in the upper rooms of his bunker."],
    [item(EB + "schematic_leadheart")], deps=["dungeon"], rewards=[levels(3)], shape="diamond")
c.q("plastics", 2.5, 1, "Plastics", ["HDPE comes from ethylene, and ethylene from substrate. Two sheets, two lead ingots and a reinforced alloy."],
    [item("mekanism:hdpe_sheet", 2), item("mekanism:ingot_lead", 2), item("mekanism:alloy_reinforced")], deps=["journal"], rewards=[levels(3)])
c.q("cage", 2.5, 3, "A Cage for the Wither", [
    "Industrial Foregoing isn't in this pack, so there's no Wither Builder. Summon it by hand, and wall it in first: Mystical Agriculture's witherproof blocks hold it, and so does an MFFS force field with a Reinforcement Module."],
    [item("mysticalagriculture:witherproof_block", 16)], deps=["journal"], optional=True, rewards=[levels(2)])
c.q("wither", 4.5, 3, "The Wither", ["Summon the Wither and beat it. The Nether Star is your key to the reactor hall."],
    [kill("minecraft:wither"), item("minecraft:nether_star")], deps=["journal"], rewards=[levels(10)])
c.q("wither_model", 6.5, 4.5, "Stars on Demand", ["After the first kill, a Wither data model makes Nether Stars without the fight. You'll want a great many by the end."],
    [item("minecraft:nether_star", 4)], deps=["wither"], optional=True, rewards=[levels(5)])
c.q("fission", 2.5, 6, "Fission", [
    "A fission reactor: casing, fuel assemblies and a port, fed fissile fuel. Keep it cooled, and watch its temperature.",
    "",
    "At a high burn rate it boils water faster than pumps can keep up. A Cooking for Blockheads Sink, or Integrated Tunnels' World Fluid Importer, supplies water as fast as pipes can pull it."],
    [item("mekanismgenerators:fission_reactor_casing", 32), item("mekanismgenerators:fission_fuel_assembly", 4), item("mekanismgenerators:fission_reactor_port", 2)],
    deps=["plastics"], rewards=[levels(5)])
c.q("turbine", 4.5, 6, "Turbine", ["Steam from the reactor spins an industrial turbine."],
    [item("mekanismgenerators:turbine_casing", 32), item("mekanismgenerators:turbine_rotor", 4), item("mekanismgenerators:turbine_blade", 8),
     item("mekanismgenerators:rotational_complex"), item("mekanismgenerators:electromagnetic_coil")], deps=["fission"], rewards=[levels(5)])
c.q("waste", 6.5, 6, "Waste Reprocessing", [
    "Fission makes nuclear waste. Process it into plutonium and polonium pellets: the next chapters need both, and polonium is one of the Codex's squares."],
    [item("mekanism:pellet_plutonium"), item("mekanism:pellet_polonium")], deps=["turbine"], rewards=[levels(5)])
relic_quest(c, "leadheart_filter", "Leadheart Filter", 9, 1, [
    "The Schematic, a hazmat mask, two lead ingots, two HDPE sheets, a milk bucket, a reinforced alloy and an elite control circuit.",
    "",
    "Radiation, poison and wither can't hurt you."],
    ["schematic", "plastics"])
vault_quest(c, 5, 12, 1, "The Reactor Hall", [
    "Go back down to Oren's bunker. The hall door takes a Nether Star."],
    [structure("dungeoncrawl:dungeon", "Return to the dungeon"), item("minecraft:nether_star", consume=True, title="A Nether Star for the door")], ["relic", "wither"])
ch.append(c)

# ---------------------------------------------------------------- 6. Halcyon
c = chapter(6, "chapter_6_halcyon", "Halcyon", "Ilse Marrow's vault, at home, under the Maelstrom.", EB + "stormeye_anchor")
opening(c, 6, "chapter_5_half_life/vault", "Ilse Marrow", [
    "Ilse's vault is in Halcyon, the Meridian's own world, under the Maelstrom: a storm that never ends over the engine that became Entropy.",
    "",
    "Rebuild the Waygate that brought them here and power it from Oren's reactor."])
c.q("waygate", 2.5, -1, "The Waygate", [
    "The Meridian crossed into this world through a Waygate. Rebuild it, and power it from your fission plant."],
    [item(EB + "waygate_core")], deps=["journal"], rewards=[levels(5)])
c.q("halcyon", 4.5, -1, "Halcyon", [
    "Step through. Halcyon isn't sealed: once you've been there, a Mekanism teleporter will take you back.",
    "",
    "It storms without end: tornadoes, hail, hurricanes, blizzards, and earthquakes that open the ground to the void."],
    [dimension(EB + "halcyon", "Enter Halcyon")], deps=["waygate"], rewards=[levels(5)])
c.q("radar", 2.5, 2, "Weather Radar", ["The radar shows what's coming; the siren warns everyone nearby."],
    [item("storms:weather_radar"), item("storms:tornado_siren")], deps=["journal"], rewards=[levels(3)])
c.q("remnants", 6.5, -2, "Storm Remnants", [
    "Halcyon's storms leave things behind that can't be found anywhere else.",
    "",
    "Hailstones fall from a supercell's hail core. Bottle rain as it falls. Catch lightning in a bottle from a charged creeper. Charged endermen roam in thunderstorms."],
    [item("storms:hailstone", 2), item("storms:bottled_rain"), item("storms:lightning_in_a_bottle"), item("storms:charged_ender_pearl", 2)],
    deps=["halcyon"], rewards=[levels(5)])
c.q("twisted", 8.5, -3, "Twisted Planks", ["Wood a tornado has twisted makes Twisted Planks."],
    [item("storms:twisted_planks", 4)], deps=["remnants"], optional=True, rewards=[levels(2)])
c.q("controller", 8.5, -1, "Weather Controller", [
    "The Storm Core is the first step. The Weather Controller sets a chunk's weather: back home it can keep your base clear, water your crops, or make a thunderstorm for a charged enderman farm."],
    [item("storms:storm_core"), item("storms:weather_controller")], deps=["remnants"], rewards=[levels(5)])
c.q("cellar", 6.5, 0.5, "The Storm Cellar", ["Ilse's Schematic is in a storm cellar under a ruined Meridian town."],
    [item(EB + "schematic_stormeye")], deps=["halcyon"], rewards=[levels(3)], shape="diamond")
c.q("circuit", 4.5, 2, "Ultimate Control Circuit", ["The last tier of circuit. Make a few: the next chapters need them too."],
    [item("mekanism:ultimate_control_circuit", 4)], deps=["journal"], rewards=[levels(3)])
relic_quest(c, "stormeye_anchor", "Stormeye Anchor", 11, 0.5, [
    "The Schematic, a storm core, two charged ender pearls, two hailstones, lightning in a bottle, a weather radar and an ultimate control circuit.",
    "",
    "Wherever you stand is the eye of the storm: wind, hail, storm lightning and earthquakes can't touch you, and it pulls you back if you fall into the void."],
    ["cellar", "controller", "radar", "circuit"])
vault_quest(c, 6, 14, 0.5, "The Maelstrom", ["Walk into the Maelstrom. Ilse's vault is at its eye."],
    [structure(EB + "maelstrom", "Reach the Maelstrom's vault")], ["relic"])
c.q("charged_farm", 14, 3.5, "Charged Pearls", ["Charged ender pearls are one of the Codex's squares. A thunderstorm chunk from the Weather Controller makes a farm possible."],
    [item("storms:charged_ender_pearl", 16)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 7. The Deep Archive
c = chapter(7, "chapter_7_deep_archive", "The Deep Archive", "Dov Arkell's Archive, inside an ancient city.", EB + "lumen_lens")
opening(c, 7, "chapter_6_halcyon/vault", "Dov Arkell", [
    "Dov kept the Meridian's records. Before they built the Archive, they studied the Undergarden, the deep below the deep.",
    "",
    "The Archive sits inside an ancient city, where the sculk listens and the Warden comes for anyone who makes a sound."])
c.q("undergarden", 2.5, -2, "The Undergarden", ["Build a portal frame of stone bricks and light it with a Catalyst."],
    [item("undergarden:catalyst"), dimension("undergarden:undergarden", "Enter the Undergarden")], deps=["journal"], rewards=[levels(3)])
c.q("catacombs", 4.5, -2, "The Catacombs", ["The Forgotten Guardian keeps watch over the catacombs. Dov's Schematic lies behind it."],
    [structure("undergarden:catacombs", "Find the catacombs"), kill("undergarden:forgotten_guardian")], deps=["undergarden"], rewards=[levels(8)])
c.q("schematic", 6.5, -3, "The Lens's Schematic", ["Dusty, and exactly where Dov said."],
    [item(EB + "schematic_lumen_lens")], deps=["catacombs"], rewards=[levels(3)], shape="diamond")
c.q("forgotten", 6.5, -1, "Forgotten Metal", ["The Forgotten Guardian's metal."], [item("undergarden:forgotten_ingot")], deps=["catacombs"], rewards=[levels(2)])
c.q("deep_dark", 2.5, 1, "The Deep Dark's Edge", ["At the edge of the Deep Dark, take a sculk sensor with a silk touch tool. Tread softly."],
    [biome("minecraft:deep_dark", "Find the Deep Dark"), item("minecraft:sculk_sensor")], deps=["journal"], rewards=[levels(3)])
c.q("glow", 2.5, 3, "Light in the Dark", ["Refined glowstone ingots, tinted glass and a golden carrot."],
    [item("mekanism:ingot_refined_glowstone", 2), item("minecraft:tinted_glass", 2), item("minecraft:golden_carrot")], deps=["journal"], rewards=[levels(3)])
c.q("advanced_autocrafter", 4.5, 3, "Advanced Autocrafter", ["Iron Vault's Advanced Autocrafter runs bigger jobs, faster."],
    [item("ironvault:advanced_autocrafter")], deps=["journal"], rewards=[levels(3)])
relic_quest(c, "lumen_lens", "Lumen Lens", 9, 0, [
    "The Schematic, two tinted glass, two refined glowstone ingots, a golden carrot, a sculk sensor, a forgotten ingot and an ultimate control circuit.",
    "",
    "Night vision, no Darkness or Blindness, and the sculk can't hear you."],
    ["schematic", "forgotten", "deep_dark", "glow"])
vault_quest(c, 7, 12, 0, "The Archive", ["Find an ancient city. The Archive is inside."],
    [structure("minecraft:ancient_city", "Enter an ancient city")], ["relic"])
c.q("sculk", 12, 3, "Sculk", ["Sculk is one of the Codex's squares. A sculk catalyst spreads it whenever something dies nearby."],
    [item("minecraft:sculk", 64)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 8. Beyond the Sky
c = chapter(8, "chapter_8_beyond_the_sky", "Beyond the Sky", "Ada Vane's workshop, where nothing breathes and everything freezes.", EB + "starbreath_regulator")
opening(c, 8, "chapter_7_deep_archive/vault", "Petra Quill", [
    "Petra took the Meridian to the stars. Ada Vane's workshop stands far past the Moon, colder and emptier than a space suit can handle.",
    "",
    "Petra's lander is on the Moon, with her Schematic aboard and the route to the workshop."])
c.q("suit", 2.5, -2, "Space Suit", ["A full Stellaris space suit and oxygen to fill it."],
    [item("stellaris:space_suit_helmet"), item("stellaris:space_suit_chestplate"), item("stellaris:space_suit_leggings"), item("stellaris:space_suit_boots")],
    deps=["journal"], rewards=[levels(3)])
c.q("rocket", 2.5, 0, "Rocket", ["Build a rocket and a launch pad, and refine fuel for it."],
    [item("stellaris:rocket"), item("stellaris:rocket_launch_pad"), item("stellaris:fuel_refinery")], deps=["journal"], rewards=[levels(5)])
c.q("moon", 4.5, -1, "The Moon", ["Launch."], [dimension("stellaris:moon", "Land on the Moon")], deps=["suit", "rocket"], rewards=[levels(5)])
c.q("lander", 6.5, -2, "The Lander", ["Petra's lander is on the Moon. The Schematic is aboard."],
    [item(EB + "schematic_starbreath")], deps=["moon"], rewards=[levels(3)], shape="diamond")
c.q("desh", 6.5, 0, "Desh", ["Desh ore is found only on the Moon. The last Relic and the Codex both need it."],
    [item("stellaris:desh_ingot", 4)], deps=["moon"], rewards=[levels(3)])
c.q("wireless", 8.5, 1.5, "A Link to Home", [
    "An Advanced Wireless Hub with a Dimensional Upgrade joins an off-world base to your network at home. What you build up there should feed what you build down here."],
    [item("ironvault:advanced_wireless_hub"), item("ironvault:dimensional_upgrade")], deps=["moon"], rewards=[levels(5)])
c.q("parts", 2.5, 3, "Cold and Clean", ["An electrolytic core, two blue ice, a Nether Star, a plutonium pellet and two ultimate control circuits."],
    [item("mekanism:electrolytic_core"), item("minecraft:blue_ice", 2), item("minecraft:nether_star"), item("mekanism:pellet_plutonium"),
     item("mekanism:ultimate_control_circuit", 2)], deps=["journal"], rewards=[levels(3)])
relic_quest(c, "starbreath_regulator", "Starbreath Regulator", 9, -1, [
    "The Schematic, a space suit helmet, an electrolytic core, two blue ice, a Nether Star, a plutonium pellet and two ultimate control circuits.",
    "",
    "Breathe without air, and no cold can freeze you."],
    ["lander", "parts"])
vault_quest(c, 8, 12, -1, "Ada's Workshop", ["Follow the lander's route to Ada Vane's workshop."],
    [structure(EB + "ada_workshop", "Reach Ada's workshop")], ["relic"])
ch.append(c)

# ---------------------------------------------------------------- 9. The Ninth Engine
c = chapter(9, "chapter_9_ninth_engine", "The Ninth Engine", "Ada Vane's Breach: a crack into the Fold.", EB + "dynamo_heart")
opening(c, 9, "chapter_8_beyond_the_sky/vault", "Ada Vane", [
    "Ada closed the lasting seal from inside the Fold, and waits in a stasis cell where time stands still. She isn't asking to be let out. She's asking you to finish Entropy.",
    "",
    "Her Breach Stabilizer opens a crack into the Fold, long enough to take a reading of where it is. Entropy will reach through and drain every machine nearby."])
c.q("schematic", 2.5, -3, "The Heart's Schematic", ["On Ada's bench."], [item(EB + "schematic_dynamo_heart")], deps=["journal"], rewards=[levels(3)], shape="diamond")
c.q("fusion", 2.5, -1, "Fusion", ["A fusion reactor, ignited by a laser. This is the power plant the rest of the story runs on."],
    [item("mekanismgenerators:fusion_reactor_controller"), item("mekanismgenerators:fusion_reactor_frame", 32), item("mekanismgenerators:fusion_reactor_port", 2),
     item("mekanism:laser", 3), item("mekanism:laser_amplifier")], deps=["journal"], rewards=[levels(10)])
c.q("sps", 4.5, -1, "Antimatter", ["The Supercritical Phase Shifter turns polonium into antimatter, at enormous cost."],
    [item("mekanism:sps_casing", 32), item("mekanism:sps_port", 2), item("mekanism:supercharged_coil"), item("mekanism:pellet_antimatter")],
    deps=["fusion"], rewards=[levels(10)])
c.q("cores", 4.5, 1, "Cores and Tablets", ["Two teleportation cores, two energy tablets, a dimensional upgrade and two desh ingots."],
    [item("mekanism:teleportation_core", 2), item("mekanism:energy_tablet", 2), item("ironvault:dimensional_upgrade"), item("stellaris:desh_ingot", 2)],
    deps=["journal"], rewards=[levels(3)])
c.q("flux", 2.5, 3, "Flux Networks", ["Flux Plugs and Points move power anywhere, between dimensions too. Set them to Unlimited."],
    [item("fluxnetworks:flux_controller"), item("fluxnetworks:flux_plug"), item("fluxnetworks:flux_point")], deps=["journal"], rewards=[levels(3)])
c.q("uplink", 4.5, 3, "The Uplink", ["The Uplink takes any power fed into it and sends it to its owner's gear, in any dimension."],
    [item(EB + "uplink")], deps=["flux"], rewards=[levels(5)])
relic_quest(c, "dynamo_heart", "Dynamo Heart", 7.5, -1, [
    "The Schematic, an antimatter pellet, two teleportation cores, two energy tablets, a dimensional upgrade and two desh ingots.",
    "",
    "It draws power from your Uplink into your worn armor and held items, in any dimension."],
    ["schematic", "sps", "cores"])
c.q("stabilizer", 7.5, 2, "Breach Stabilizer", ["Build Ada's Breach Stabilizer and keep it powered."],
    [item(EB + "breach_stabilizer")], deps=["uplink"], rewards=[levels(5)])
vault_quest(c, 9, 10.5, 0.5, "The Breach", [
    "Open the Breach and hold it until the reading completes. Entropy drains every machine, battery and worn item nearby and sends its constructs through; only the Dynamo Heart keeps your gear running.",
    "",
    "Through the crack you'll see Ada's stasis cell, whole and lit. The reading gives you the Fold's coordinates, the plans for the Eternal Forge and the last square of the Codex."],
    [item(EB + "fold_coordinates")], ["relic", "stabilizer"])
ch.append(c)

# ---------------------------------------------------------------- Finale
c = Chapter("finale_the_fold", "finale_the_fold", "The Fold", "Forge the Eternal Blade, open the Gate, and finish Entropy.", EB + "eternal_blade", 10)
c.hidden = True
c.q("coordinates", 0, 0, "Where the Fold Is", [
    "You have the Fold's coordinates and the Codex is complete. Everything from here is a production goal: Eternium, the armor, the Blade and the Gate."],
    [item(EB + "fold_coordinates")], deps=["chapter_9_ninth_engine/vault"], shape="rsquare", size=1.5, hide=True)
c.q("second_set", 2.5, -2.5, "The Forge's Key", [
    "The Eternal Forge only works with a full set of Relics mounted in it, and they stay there for good. Keep wearing your first set; make a second one for the Forge. The Schematics came back, so nobody replays a chapter."],
    [item(EB + r) for r in ("tidewalkers_astrolabe", "last_breath_locket", "ember_core", "skyward_gyroscope", "leadheart_filter",
                            "stormeye_anchor", "lumen_lens", "starbreath_regulator", "dynamo_heart")],
    deps=["coordinates"], rewards=[levels(10)])
c.q("blend", 2.5, 0, "Eternium Blend", ["Craft the Blend from the pattern in the Codex. Then automate it."],
    [item(EB + "eternium_blend")], deps=["coordinates"], rewards=[levels(5)])
c.q("forge", 5, -1, "The Eternal Forge", [
    "A 3 by 3 multiblock with nine Relic mounts on its face. Power in on the left, items in through the top, Eternium out on the right.",
    "",
    "Each ingot takes one Blend, one netherite ingot and 18 billion FE."],
    [item(EB + "eternal_forge")], deps=["second_set", "blend"], rewards=[levels(10)])
c.q("eternium", 7.5, -1, "Eternium", ["The only alloy Entropy can't unmake. You'll need about 54 ingots, and a Block of Eternium besides."],
    [item(EB + "eternium_ingot", 9), item(EB + "eternium_block")], deps=["forge"], rewards=[levels(10)])
c.q("generator", 7.5, 2, "The Eternium Generator", [
    "Optional, and steep: 100M FE/t with no fuel, for a team that wants spare power before the fight. It takes four Compressed Eternium Blocks, a Compressed Nether Star Block, two Compressed Netherite Blocks and two antimatter pellets."],
    [item(EB + "eternium_generator")], deps=["eternium"], optional=True, rewards=[levels(10)])
c.q("crown", 10, -3, "The Eternal Crown", ["The Forge fuses your second set of Relics and five Eternium Ingots into the Crown, which keeps all nine perks."],
    [item(EB + "eternal_crown")], deps=["eternium"], rewards=[levels(10)])
c.q("armor", 10, -1, "The Eternal Armor", [
    "Everything a fully upgraded MekaSuit gives, and creative flight, and an energy shield charged through the Uplink. Entropy drains a full shield in a handful of hits, so keep the power flowing."],
    [item(EB + "eternal_chestplate"), item(EB + "eternal_leggings"), item(EB + "eternal_boots")], deps=["eternium"], rewards=[levels(10)])
c.q("blade", 10, 1, "The Eternal Blade", ["The only weapon that can hurt Entropy. A key bind throws an Arc Blade; each throw draws power through the Uplink."],
    [item(EB + "eternal_blade")], deps=["eternium"], rewards=[levels(10)], shape="gear", size=2)
c.q("gate", 12.5, 1, "The Fold Gate", [
    "Fourteen Eternium Frame blocks, shaped like a full Nether portal frame, one of them the Gate Controller with the Fold Coordinates in its slot.",
    "",
    "Opening it takes 90 billion FE. Keeping it open takes 4 million FE every tick; if the power runs short, the Gate collapses and throws everyone out."],
    [item(EB + "eternium_frame", 13), item(EB + "fold_gate_controller")], deps=["eternium"], rewards=[levels(10)])
c.q("fold", 15, 0, "The Fold", [
    "Go through. The Fold is sealed: nothing but the Gate gets you in or out."],
    [dimension(EB + "fold", "Enter the Fold")], deps=["crown", "armor", "blade", "gate"], rewards=[levels(5)])
c.q("entropy", 17.5, 0, "Entropy", [
    "Step into the arena. Entropy cycles through all nine of its weapons as its health drops, and four pylons shield it; destroy them all within the window or they rebuild.",
    "",
    "When it falls, each player who hit it with the Blade gets one of its Cores."],
    [item(EB + "entropys_core")], deps=["fold"], rewards=[levels(30)], shape="hexagon", size=3)
c.q("ada", 20.5, 0, "Ada Vane", [
    "Her stasis cell opens for one key: a Block of Eternium, offered once Entropy has fallen.",
    "",
    "Walk out through the Gate together."],
    [item(EB + "eternium_block")], deps=["entropy"], rewards=[give(EB + "final_journal"), levels(30)], shape="heart", size=2)
c.q("engine", 17.5, 3, "The Meridian Engine", [
    "Entropy can be broken again whenever you open the Gate. Each Core becomes one creative item; the Meridian Engine gives unlimited power, the machine the Meridian built, finally doing its job."],
    [item(EB + "meridian_engine")], deps=["entropy"], optional=True, rewards=[levels(10)])
ch.append(c)

out = sys.argv[1]
qdir = os.path.join(out, "config/ftbquests/quests")
import shutil
shutil.rmtree(qdir, ignore_errors=True)
build(ch, out)
with open(os.path.join(qdir, "data.json5"), "w") as f:
    f.write(j5({"version": 13, "default_reward_team": False, "default_consume_items": False, "default_autoclaim_rewards": "disabled",
                "default_quest_shape": "circle", "default_quest_disable_jei": False, "emergency_items_cooldown": 300,
                "drop_loot_crates": False, "disable_gui": False, "grid_scale": 0.5, "pause_game": False,
                "lock_message": "", "progression_mode": "linear", "detection_delay": 20, "show_lock_icons": True,
                "drop_book_on_death": False, "fallback_locale": "en_us", "icon": {"id": EB + "skyward_gyroscope", "count": 1}}) + "\n")
with open(os.path.join(qdir, "chapter_groups.json5"), "w") as f:
    f.write(j5({"chapter_groups": []}) + "\n")
with open(os.path.join(qdir, "lang/en_us/file.json5"), "w") as f:
    f.write(j5({"file.0000000000000001.title": "The Eternal Blade"}) + "\n")
print(sum(len(c.quests) for c in ch), "quests in", len(ch), "chapters")
