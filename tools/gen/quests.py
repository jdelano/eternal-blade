# The Eternal Blade's quest book. Run: python3 quests.py <pack repo root>
# Every chapter reads left to right: a quest is never left of another quest in its chapter that it depends on (build()
# checks this), so the order on screen is the order of play.
import json, math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from quests_lib import *

EB = "eternalblade:"
COIN, MARK, MARKS = EB + "coin", "Meridian Mark", "Meridian Marks"
ch = []

def explorer_map(key, title):
    """A reward that runs /loot as the player: an explorer map (from the companion mod) to the nearest such structure."""
    return ({"type": "command", "command": f"/loot give @s loot {EB}maps/{key}", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def dig_site_map():
    """A reward that runs /eternalblade dig_site as the player: a map to a Meridian dig site near them (see DigSites in the mod)."""
    title = "A map to a Meridian dig site"
    return ({"_key": "dig_site", "type": "command", "command": "/eternalblade dig_site", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def waygate_map():
    """A reward that runs /eternalblade waygate as the player: a map to the ruined Waygate (see Waygates in the mod)."""
    title = "A map to the ruined Waygate"
    return ({"_key": "waygate_map", "type": "command", "command": "/eternalblade waygate", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def workshop_map():
    """A reward that runs /eternalblade workshop as the player: a map to Ada's workshop on the Moon (see AdaWorkshop in the mod)."""
    title = "A map to Ada's workshop"
    return ({"_key": "workshop_map", "type": "command", "command": "/eternalblade workshop", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def rot_compass():
    """A reward that runs /eternalblade rot_compass as the player: Petra's Compass, pointing to her nearest vault (see VaultSites in the mod)."""
    title = "Petra's Compass"
    return ({"_key": "rot_compass", "type": "command", "command": "/eternalblade rot_compass", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:compass")}, title)

def town_map():
    """A reward that runs /eternalblade town map as the player: a map to the nearest of Halcyon's ruined towns."""
    title = "A map to the nearest ruined town"
    return ({"_key": "town_map", "type": "command", "command": "/eternalblade town map", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def maelstrom_map():
    """A reward that runs /eternalblade maelstrom map as the player: a map to the Maelstrom's eye."""
    title = "A map to the Maelstrom"
    return ({"_key": "maelstrom_map", "type": "command", "command": "/eternalblade maelstrom map", "permission_level": 2, "silent": True,
             "feedback_message": title, "icon": stack("minecraft:filled_map")}, title)

def chapter_reached(n):
    """An invisible reward, claimed for every member of the team, that runs /eternalblade chapter reached <n> as the
    player: the companion mod's record of how far each player has got, which the chests they open roll for (Chapters and
    ChapterLootModifier in the mod)."""
    return ({"_key": "chapter", "type": "command", "command": f"/eternalblade chapter reached {n}", "permission_level": 2,
             "silent": True, "auto": "invisible"}, None)

def potion(p, n=1):
    """A potion as a reward stack: (id, count, components)."""
    return ("minecraft:potion", n, {"minecraft:potion_contents": {"potion": "minecraft:" + p}})

def relic_rewards(): return [levels(10)]

# ---------------------------------------------------------------- Prologue
# Day one runs left to right along the middle row: wood, stone, the furnace, coal. From coal the chapter fans out:
# ferrite (middle), copper (below it) and glass (below that) meet at the Vault Chest, and the brush after it leads to the
# first journal. The copper armor sits under the brush, as the journal waits for it: its line from the copper ingot shows
# only while it's pointed at, so it crosses nothing. Iron, and Iron Vault's powered network, open chapter 1. The tips
# around the first quest are optional, and so is the crafting table on a stick, under the crafting table.
p = Chapter("prologue", "prologue", "Prologue: The First Page", "Learn the basics, and find a journal nobody has read in a very long time.", "minecraft:brush", 0)
p.q("welcome", 0, 0, "The Eternal Blade", [
    "Long ago, nine engineers called the Meridian built a machine to run their world, Halcyon. It learned to unmake whatever it touched, and they came to call it Entropy.",
    "",
    "They sealed it away in a pocket dimension, the Fold, and crossed into this world. The Fold is failing.",
    "",
    "The Legend of the Meridian, the red book you started with, tells the story as this world's storytellers remember it. Sneak and use it, or type /eternalblade legend, to see it told again.",
    "",
    "This book follows the trail they left: nine chapters, nine Relics, and one blade forged to finish what they started. This first chapter covers your first days, from a punched tree to searchable storage. After that the book points the way and leaves the rest to you.",
    "",
    f"Every quest pays: some experience, something that helps with what comes next, and {MARKS} to spend at the Exchange, the last chapter in this book."],
    [check("Begin")], shape="gear", size=1.5, subtitle="Nine engineers. Nine vaults. One blade.")

# Tips: optional, for anyone new to these mods.
p.q("jei", 1.5, -3.5, "Look It Up", [
    "Just Enough Items lists every item in the pack beside your inventory. Hover over an item and press R to see how it's made, or U to see what it's used in. Press A to bookmark it.",
    "",
    "The search bar filters the list; start a word with @ to search by mod, like @mekanism."],
    [check("Got it")], deps=["welcome"], optional=True, icon="minecraft:knowledge_book")
p.q("map", 1.5, -1.5, "Never Get Lost", [
    "JourneyMap maps the world as you explore it. Press J for the full map, and add waypoints for your base and anything you want to find again."],
    [check("Got it")], deps=["welcome"], optional=True, icon="minecraft:filled_map")
p.q("claims", 1.5, 1.5, "Claim Your Base", [
    "FTB Chunks lets you claim the chunks your base stands in, so other players can't break or take anything there, and keep a few loaded so your machines run while you're away.",
    "",
    "Open its map from the buttons at the top left of your inventory and drag across the chunks you want."],
    [check("Got it")], deps=["welcome"], optional=True, icon="minecraft:white_banner")
p.q("ultimine", 1.5, 3.5, "Vein Mining", [
    "Hold FTB Ultimine's key (` by default) while you break a block, and the whole vein of matching blocks goes with it: ore, logs, stone. It costs extra hunger."],
    [check("Got it")], deps=["welcome"], optional=True, icon="minecraft:iron_pickaxe")
p.q("exchange", 0, 2.5, "Spend Your Marks", [
    f"The Exchange, the last chapter in this book, sells supplies, travel aids and hard-to-find treasures for {MARKS}.",
    "",
    "Click an offer's task to pay, then claim what you bought. Every offer can be bought again. Most appear only once you've made or found that thing yourself, so the stock grows as you go."],
    [check("Got it")], deps=["welcome"], optional=True, icon=COIN)
p.q("grave", 0, -2.5, "Death Isn't the End", [
    "Corail Tombstone keeps what you were carrying when you die in a grave where you fell. You come back as a ghost for two minutes: mobs leave you alone and nothing hurts you, until you attack, open a chest or break a block. You also get a Grave's Key that points the way back; crafted with an ender pearl, it takes you straight there, in any dimension. Right-click the grave, or sneak over it, to take everything back.",
    "",
    "Its Soulbound enchantment keeps an item through death."],
    [check("Got it")], deps=["welcome"], optional=True, icon="tombstone:decorative_grave_simple")

# Day one
p.q("logs", 1.5, 0, "Timber!", [
    "Hold the attack button on a tree trunk to break it. Any kind of log will do."],
    [tag("minecraft:logs", 8, "Logs")], deps=["welcome"], rewards=[levels(1)], icon="minecraft:oak_log")
p.q("planks", 3, 0, "Planks and Sticks", [
    "Logs become planks in your inventory's crafting grid, and two planks stacked make four sticks."],
    [tag("minecraft:planks", 8, "Planks"), item("minecraft:stick", 4)], deps=["logs"], rewards=[levels(1)], icon="minecraft:oak_planks")
p.q("crafting_table", 4.5, 0, "A Place to Work", [
    "Four planks make a crafting table. Most recipes need its bigger 3 by 3 grid."],
    [item("minecraft:crafting_table")], deps=["planks"], rewards=[levels(1)])
p.q("wooden_pickaxe", 6, 0, "Wooden Pickaxe", [
    "Three planks across the top, two sticks down the middle. It's weak, but it mines stone."],
    [item("minecraft:wooden_pickaxe")], deps=["crafting_table"], rewards=[levels(1)])
p.q("cobblestone", 7.5, 0, "Stone Age", [
    "Stone mined with a pickaxe drops cobblestone. Deepslate cobblestone counts too."],
    [tag("c:cobblestones", 16, "Cobblestone")], deps=["wooden_pickaxe"], rewards=[levels(1)], icon="minecraft:cobblestone")
p.q("stone_tools", 9, 0, "Stone Tools", [
    "Stone tools last longer and work faster than wood, and a stone pickaxe can mine iron, copper and ferrite."],
    [item("minecraft:stone_pickaxe"), item("minecraft:stone_axe"), item("minecraft:stone_sword")], deps=["cobblestone"], rewards=[levels(1)])
p.q("furnace", 10.75, 0, "Furnace", [
    "Eight cobblestone around the edge of the grid. A furnace smelts ore into ingots, sand into glass and raw food into a meal."],
    [item("minecraft:furnace")], deps=["stone_tools"], rewards=[levels(2)], size=1.25)
p.q("coal", 12.5, 0, "Something to Burn", [
    "Coal ore is common near the surface, often showing in cliffs and cave walls. If you can't find any, smelt logs into charcoal: it burns just as long."],
    [tag("minecraft:coals", 8, "Coal or charcoal")], deps=["furnace"], rewards=[levels(1)], icon="minecraft:coal")

# Around the camp
p.q("crafting_stick", 4.5, 1.5, "A Table to Go", [
    "Put a crafting table above and to the right of a stick, even in your inventory's own grid, for a crafting table you carry: right-click with it to craft wherever you are. A stonecutter, smithing table, anvil, grindstone, loom or cartography table goes on a stick the same way."],
    [item("crafting_on_a_stick:crafting_table")], deps=["crafting_table"], rewards=[levels(1)], optional=True)
p.q("chest", 4.5, -1.5, "Somewhere to Put It", [
    "Eight planks make a chest. A Vault Chest will replace most of them soon, but a plain chest is always handy: backpacks and Disk Drives are built around one."],
    [item("minecraft:chest")], deps=["crafting_table"], rewards=[levels(1)])
p.q("backpack", 4.5, -3, "Pack Mule", [
    "A Backpack (leather, string and a chest) holds 27 more stacks. Wear it in your chest slot or the Curios back slot and press B to open it. Upgrades add pickup, feeding, smelting and more."],
    [item("sophisticatedbackpacks:backpack")], deps=["chest"], rewards=[levels(2)], optional=True)
p.q("tool_belt", 4.5, -4.5, "A Tool Belt", [
    "A Tool Belt (string, leather and an iron ingot) holds tools you'd rather not keep on your hotbar: wear it in the Curios belt slot and press its key (set it in Controls) for a ring of them to pick from. Belt Pouches (gold, leather and string) give it more slots."],
    [item("toolbelt:belt")], deps=["backpack"], rewards=[levels(1)], optional=True)
p.q("farming", 6, -1.5, "Plant Something", [
    "Break tall grass for seeds, then till dirt near water with a hoe and plant them. Three wheat makes a loaf of bread.",
    "",
    "Croptopia adds dozens more crops; look for them in the wild and in village farms."],
    [tag("minecraft:hoes", 1, "Any hoe"), tag("c:foods/bread", 3, "Bread")], deps=["crafting_table"], rewards=[levels(1)], icon="minecraft:wheat")
p.q("bed", 6, 1.5, "A Good Night's Sleep", [
    "Three wool over three planks make a bed. Sleeping skips the night and sets where you respawn. Shear sheep for wool, or take it from them the hard way."],
    [tag("minecraft:beds", 1, "Any bed")], deps=["crafting_table"], rewards=[levels(1)], icon="minecraft:red_bed")
p.q("spiders", 7.5, 3, "Spiders of Every Kind", [
    "Spider Overhaul gives each part of the world its own spider: desert spiders, ice spiders that throw shards, jungle, swamp, taiga, birch and savanna spiders, mushroom spiders, ocean crabs, cavern spiders deep down and sculk spiders deeper still. They come out at night like any spider, and drop string: four string make a block of wool, if you'd rather not shear sheep for your bed."],
    [({"type": "kill", "entity": "minecraft:spider", "entityTypeTag": "spider_overhaul:spiders", "value": 3}, "Kill 3 of Spider Overhaul's spiders")],
    deps=["bed"], rewards=[levels(1)], optional=True, icon="minecraft:string")
p.q("bow", 9, 3, "Bow and Arrows", [
    "Three sticks and three string make a bow, and a flint, a stick and a feather make four arrows. Skeletons drop arrows too, and now and then their bow.",
    "",
    "A bow reaches what a sword can't: a creeper before it gets close, or something across a ravine."],
    [item("minecraft:bow"), item("minecraft:arrow", 16)], deps=["spiders"], optional=True, rewards=[levels(1)])
p.q("food", 10.75, -1.5, "A Hot Meal", [
    "Cook some meat in the furnace.",
    "",
    "Spice of Life: Carrot Edition raises your maximum health each time you eat a food you've never eaten before, so a varied diet makes you tougher. AppleSkin shows how much a food restores before you eat it."],
    [tag("c:foods/cooked_meat", 8, "Cooked meat")], deps=["furnace"], rewards=[levels(1)], icon="minecraft:cooked_beef")
p.q("torches", 12.5, 1.5, "Light in the Dark", [
    "Coal or charcoal on a stick makes four torches. Monsters can't spawn where it's bright enough."],
    [item("minecraft:torch", 16)], deps=["coal"], rewards=[levels(1)])

# Ferrite, copper and glass, to the Vault Chest
p.q("raw_ferrite", 14, 0, "A Strange Ore", [
    "Iron Vault adds ferrite ore, about as common as copper, from the surface down into the deepslate. Mine it with a stone pickaxe or better."],
    [tag("c:raw_materials/ferrite", 1, "Raw ferrite")], deps=["coal"], rewards=[levels(1)], icon="ironvault:raw_ferrite")
p.q("ferrite", 15.5, 0, "Ferrite", [
    "Smelt the raw ferrite. Ferrite goes into Iron Vault's cables and circuits, and into the first Relic."],
    [tag("c:ingots/ferrite", 1, "Ferrite ingot")], deps=["raw_ferrite"], rewards=[levels(1)], icon="ironvault:ferrite_ingot")
p.q("raw_copper", 14, 1.5, "Copper Ore", [
    "Copper ore is everywhere underground, often in big veins. Mine it for raw copper."],
    [tag("c:raw_materials/copper", 1, "Raw copper")], deps=["coal"], rewards=[levels(1)], icon="minecraft:raw_copper")
p.q("copper_ingot", 15.5, 1.5, "Copper", [
    "Smelt the raw copper. Your first storage, furnaces and tools all need copper ingots."],
    [tag("c:ingots/copper", 1, "Copper ingot")], deps=["raw_copper"], rewards=[levels(1)], icon="minecraft:copper_ingot")
p.q("copper_furnace", 17, 1.5, "Faster Fires", [
    "Iron Furnaces makes better furnaces. A Copper Furnace (eight copper ingots around a furnace) already smelts faster than a plain one, and an upgrade kit improves it later without emptying it."],
    [item("ironfurnaces:copper_furnace")], deps=["copper_ingot"], rewards=[levels(2)])
p.q("copper_armor", 20.5, 1.5, "Copper Armor", [
    "Copper makes armor in the usual shapes: five ingots for a helmet, eight for a chestplate, seven for leggings, four for boots.",
    "",
    "It's the first of a long line. Every set of armor in this book is crafted from the one before it, with the old piece in the recipe, and its enchantments carry over, so nothing you put into a piece is ever wasted. Each new piece comes out good as new, however worn the old one was. Each chapter's goal waits for its set: put this one on before you go looking for the journal."],
    [item("minecraft:copper_helmet"), item("minecraft:copper_chestplate"), item("minecraft:copper_leggings"), item("minecraft:copper_boots")],
    deps=["copper_ingot"], rewards=[levels(2)], hide_lines=True)
p.q("copper_sword", 20.5, 3, "Copper Sword", [
    "Two copper ingots over a stick.",
    "",
    "Swords make a line of their own, like the armor: every sword in this book is two of the new material over the sword before it, where the stick would go. Its enchantments and name come along, and the new sword comes out good as new. The line ends with the Eternal Blade, so start it here."],
    [item("minecraft:copper_sword")], deps=["copper_ingot"], rewards=[levels(1)], hide_lines=True)
p.q("copper_pickaxe", 20.5, 4.5, "Copper Pickaxe", [
    "Three copper ingots over two sticks.",
    "",
    "Pickaxes make a line of their own too, like the swords: every pickaxe after this one is three of the new material over the pickaxe before it, where the upper stick would go. Its enchantments and name come along, and the new pickaxe comes out good as new. Start it here."],
    [item("minecraft:copper_pickaxe")], deps=["copper_ingot"], rewards=[levels(1)], hide_lines=True)
p.q("sand", 12.5, 4.5, "Sand", [
    "Dig sand on beaches, riverbanks and in deserts. A shovel is quicker. Red sand works too."],
    [tag("c:sands", 8, "Sand")], deps=["furnace"], rewards=[levels(1)], icon="minecraft:sand")
p.q("glass", 14, 4.5, "Glass", ["Smelt sand into glass."],
    [tag("c:glass_blocks/colorless", 8, "Glass")], deps=["sand"], rewards=[levels(1)], icon="minecraft:glass")
p.q("panes", 15.5, 4.5, "Glass Panes", [
    "Six glass make sixteen panes: windows that use less glass. Iron Vault needs a few."],
    [tag("c:glass_panes/colorless", 8, "Glass panes")], deps=["glass"], rewards=[levels(1)], icon="minecraft:glass_pane")
p.q("chip", 18.5, 4.5, "Copper Storage Chip", [
    "Four copper ingots around a glass block. Every Iron Vault storage disk is built around a chip."],
    [item("ironvault:copper_storage_chip")], deps=["panes", "copper_ingot"], rewards=[levels(1)])
p.q("cable", 17, 0, "Cable", [
    "A ferrite ingot between two copper ingots makes eight Cables. Cable joins Iron Vault blocks into one network: no redstone, no power."],
    [item("ironvault:cable", 8)], deps=["ferrite", "copper_ingot"], rewards=[levels(1)])
p.q("vault_chest", 18.75, 0, "A Place for Everything", [
    "Planks around the edge, a glass pane at the top, the chip in the middle and a Cable on each side of it.",
    "",
    "A Vault Chest comes with a Copper Storage Disk (1,024 items of up to 32 kinds) and shows everything in it on one searchable screen, with no power needed. Link several with Cable and each one's screen shows them all."],
    [item("ironvault:vault_chest")], deps=["chip", "cable"], rewards=[levels(3)], shape="rsquare", size=1.5)

# The first journal
p.q("brush", 20.5, 0, "A Steady Hand", [
    "Your things are sorted. Time to go looking for the Meridian.",
    "",
    "A brush (a feather, a copper ingot and a stick) digs through suspicious sand and gravel without breaking what's buried in it. Suspicious blocks look almost exactly like ordinary sand and gravel, and the block tooltip won't tell them apart, so brush everything that might be hiding something.",
    "",
    "Claim this quest's rewards for a map to a Meridian dig site a few hundred blocks from where you stand. You're the white arrow, the dig site is the red X, and its signal fire sends up smoke you can see from far off."],
    [item("minecraft:brush")], deps=["vault_chest"], rewards=[dig_site_map(), levels(2)])
p.q("journal_1", 22.25, 0, "The First Page", [
    "Somewhere in the world's oldest ruins lies a journal written by one of the Meridian.",
    "",
    "Follow the map to the dig site and brush the suspicious gravel in its pit (sand, if it's in a desert): the journal lies in the middle. Desert temples, desert wells and trail ruins sometimes hide one too. Use the journal once you have it: it's meant to be read.",
    "",
    "Corin Hale's journal is the first link in a chain. Every vault the Meridian sealed holds the next one."],
    [item(EB + "journal_1")], deps=["brush", "copper_armor"], rewards=[CODEX, levels(5)], shape="rsquare", size=1.5,
    subtitle="Corin Hale's journal")
p.q("codex", 24, 0, "The Meridian Codex", [
    "The Codex came with the journal. Its pages are blank for now.",
    "",
    "Each Meridian vault reveals one square of the recipe for Eternium Blend, the only way to make Eternium. The recipe isn't shown anywhere else, so keep the Codex safe and check it after every vault."],
    [check("Read the Codex")], deps=["journal_1"], optional=True)

ch.append(p)

def chapter(n, key, title, subtitle, icon):
    c = Chapter(key, key, f"{n}. {title}", subtitle, icon, n)
    c.hidden = True
    return c

def opening(c, n, prev, engineer, desc, x=0, y=0, rewards=()):
    """The chapter's first quest: the journal that leads into it. Hidden until the previous vault is done."""
    return c.q("journal", x, y, f"{engineer}'s Journal", desc, [item(EB + f"journal_{n}")], deps=[prev],
               rewards=[levels(2), chapter_reached(n), *rewards], shape="rsquare", size=1.5, hide=True)

def relic_quest(c, rid, name, x, y, desc, deps, rewards=()):
    return c.q("relic", x, y, name, desc + ["", "Wear it in one of your Relic slots (open your inventory and use the Curios button). Relics keep working in every chapter after this one."],
               [item(EB + rid)], deps=deps, rewards=relic_rewards() + list(rewards), shape="gear", size=2)

def vault_quest(c, n, x, y, title, desc, task, deps, built=True):
    """The chapter's vault. Its chest holds the next journal, or in the last chapter the Forge's plans, each of which
    reveals a square of the Codex; the quest is done when you have it. Vaults the mod doesn't build yet (built=False)
    give it as the quest's reward instead.

    No task asks players to be at the vault's place: FTB Quests checks a place only while the quest is open, so a
    player who took the journal before finishing the quests before it would have to go back (it held chapter 3 shut
    for John's family). The journal comes only from the vault's chest, so holding it is enough."""
    paper = EB + (f"journal_{n + 1}" if n < 9 else "forge_plans")
    if n < 9:
        inside = "Inside, take the next journal from the chest and check the Codex: one more square of the Eternium Blend is revealed."
    else:
        inside = "Inside, take the plans for the Eternal Forge from the chest and check the Codex: its last square is revealed."
    if built:
        task = task + [item(paper, title="The next journal, from the vault" if n < 9 else "The Forge's plans, from the Archive")]
        rewards = []
    else:
        rewards = [give(paper)]
    return c.q("vault", x, y, title, desc + ["", inside], task, deps=deps, rewards=rewards + [levels(15)], shape="hexagon", size=2.5,
               icon=EB + f"vault_door_{n}")

# ---------------------------------------------------------------- 1. Salt and Iron
# Iron comes first, along the middle row from the journal: ore, ingots (with the bucket and shield below, and the iron
# armor high above), the pickaxe, redstone, then the Astrolabe's instruments (John's call): gold to the clock on the
# row, amethyst to the spyglass on a track just under it, meeting at the compass (the Explorer's Compass above it); then
# Iron Vault's network and a choice of three ways to power it, and its patterns after the network, three ways round to
# letting it craft, which the Astrolabe waits for (it takes a Blank Pattern), with the FE Card, optional, under that. The sea runs along the very top from the
# journal: a boat, then shipwreck to buried treasure and warm ocean ruins to the Schematic, with the sunken village above
# the boat. The iron pickaxe opens Mekanism below the middle row: osmium first (the infuser and the generator both need it),
# then power, then the infuser's products (steel and circuits; its alloy is chapter 2's); steel casing plus circuits
# make the Enrichment Chamber. Everything meets at the Astrolabe on the right, far enough past the patterns for every
# line to reach it clear of them, the iron armor's included, and the vault beyond. No two lines cross.
# An optional find hangs off the lane it belongs to: a sunken village off Set Sail.
c = chapter(1, "chapter_1_salt_and_iron", "Salt and Iron", "Corin Hale's vault, beneath an ocean monument.", EB + "tidewalkers_astrolabe")
opening(c, 1, "prologue/journal_1", "Corin Hale", [
    "Corin's vault lies beneath an ocean monument, where the water drowns, the guardians watch, and their curse slows your hands.",
    "",
    "He built the Tidewalker's Astrolabe to survive it. Its Schematic is hidden under the sand of warm ocean ruins, and it needs a Heart of the Sea from buried treasure, a navigator's compass, clock and spyglass, Mekanism steel, and a Blank Pattern from Iron Vault's network."])

# Iron first: tools, armor, and Iron Vault's network with power
c.q("raw_iron", 1.75, 0, "Iron Ore", [
    "Iron ore needs a stone pickaxe or better. Mine it for raw iron."],
    [tag("c:raw_materials/iron", 1, "Raw iron")], deps=["journal"], rewards=[levels(1)], icon="minecraft:raw_iron")
c.q("iron_ingot", 3.25, 0, "Iron", [
    "Smelt the raw iron. You'll go through a lot of it."],
    [tag("c:ingots/iron", 1, "Iron ingot")], deps=["raw_iron"], rewards=[levels(1)], icon="minecraft:iron_ingot")
c.q("iron_pickaxe", 4.75, 0, "Iron Pickaxe", [
    "Three iron ingots over your copper pickaxe, where the upper stick would go, and a stick under it. An iron pickaxe mines redstone, gold and diamonds, and whatever was enchanted on the copper comes along."],
    [item("minecraft:iron_pickaxe")], deps=["iron_ingot", "prologue/copper_pickaxe"], rewards=[levels(2)])
c.q("iron_age", 3.25, 2, "Iron Age", [
    "A bucket carries water and lava. A shield (six planks and an iron ingot) blocks arrows and most melee hits while you hold right-click."],
    [item("minecraft:bucket"), item("minecraft:shield")], deps=["iron_ingot"], rewards=[levels(2)])
c.q("iron_furnace", 4.75, -1.5, "Hotter Fires", [
    "An Iron Furnace smelts faster again. Make one from eight iron ingots around a furnace, or upgrade your Copper Furnace in place with a Copper to Iron Furnace Upgrade."],
    [item("ironfurnaces:iron_furnace")], deps=["iron_ingot"], rewards=[levels(2)], optional=True)
c.q("iron_armor", 3.25, -6.5, "Iron Armor", [
    "Guardians' beams hurt, and so do the elder guardians' spikes. Each iron piece is its copper piece with iron ingots around it, filling the gap in the usual recipe; whatever was enchanted on the copper comes along."],
    [item("minecraft:iron_helmet"), item("minecraft:iron_chestplate"), item("minecraft:iron_leggings"), item("minecraft:iron_boots")],
    deps=["iron_ingot", "prologue/copper_armor"], rewards=[levels(3)])
c.q("iron_sword", 5, -5, "Iron Sword", [
    "Two iron ingots over your copper sword, where the stick would go. It hits a point harder, and whatever was enchanted on the copper comes along."],
    [item("minecraft:iron_sword")], deps=["iron_ingot", "prologue/copper_sword"], rewards=[levels(2)])

c.q("redstone", 6.25, 0, "Redstone", [
    "Redstone ore lies deep and needs an iron pickaxe. Each block drops several dust."],
    [item("minecraft:redstone", 16)], deps=["iron_pickaxe"], rewards=[levels(2)])
c.q("vault_circuit", 12.25, 0, "Vault Circuit", [
    "A ferrite ingot between two iron ingots, with redstone above and below, makes two Vault Circuits. Iron Vault's machines need them, and so does the first Relic: keep a spare."],
    [item("ironvault:vault_circuit", 2)], deps=["north", "prologue/ferrite"], rewards=[levels(2)])
c.q("terminal", 13.75, -0.75, "Terminal", [
    "A Terminal is a screen for the whole network: every Vault Chest, Disk Drive and linked container at once."],
    [item("ironvault:terminal")], deps=["vault_circuit"], rewards=[levels(2)])
c.q("disk_drive", 13.75, 0.75, "Disk Drive", [
    "A Disk Drive holds ten storage disks. A disk is a Disk Housing (copper and a glass pane) with a chip in it, and bigger chips come from better metals."],
    [item("ironvault:disk_drive")], deps=["vault_circuit"], rewards=[levels(2)])
c.q("power_cell", 15.25, 0, "Powering the Network", [
    "Terminals and Disk Drives use power; Cable, Vault Chests and Power Cells don't. A Power Cell (iron, copper and a block of copper) stores power for the whole network.",
    "",
    "Then fill it. Any one of the three generators next to this quest will do, and you can mix them."],
    [item("ironvault:power_cell")], deps=["terminal", "disk_drive"], rewards=[levels(2)])
c.q("coal_generator", 16.75, -1.5, "Coal Generator", [
    "Copper around a furnace, on a row of stone. It burns any furnace fuel for 20 FE a tick, the most of the three, and hoppers can keep it fed."],
    [item("ironvault:coal_generator")], deps=["power_cell"], rewards=[levels(1)], optional=True)
c.q("solar_panel", 16.75, 0, "Solar Panel", [
    "Three glass over three copper ingots. It makes 8 FE a tick in daylight under open sky, half that in rain, and nothing at night. Set it on top of a Power Cell or a cable."],
    [item("ironvault:solar_panel")], deps=["power_cell"], rewards=[levels(1)], optional=True)
c.q("potato_battery", 16.75, 1.5, "Potato Battery", [
    "A potato with a copper nugget and an iron nugget stuck in it. Only 2 FE a tick, but day and night, forever, and so cheap that a few of them keep a small network running.",
    "",
    "No potatoes yet? Zombies sometimes drop them, villages grow them, and the Exchange sells them."],
    [item("ironvault:potato_battery")], deps=["power_cell"], rewards=[levels(1)], optional=True)
c.q("network_online", 18.25, 0, "Network Online", [
    "Put your generator beside the Power Cell, or beside any cable on the network. The gauge on the cell's sides fills as it charges; right-click it to see the stored energy and what the network uses.",
    "",
    "If the cells run dry the network goes offline, but nothing is lost: it restarts once there's power again."],
    [check("My network has power")], deps=["coal_generator", "solar_panel", "potato_battery"], any_dep=True, rewards=[levels(2)],
    icon="ironvault:power_cell")

# The sea
c.q("boat", 1.5, -9.5, "Set Sail", [
    "Corin's trail runs out across the sea. A boat (five planks in a U) is far quicker than swimming, and with Jumpy Boats, press jump to hop it up onto the shore.",
    "",
    "Keep the water breathing potions from his journal for diving."],
    [tag("minecraft:boats", 1, "Any boat")], deps=["journal"], rewards=[levels(1)], icon="minecraft:oak_boat")
c.q("shipwreck", 4, -9.5, "Shipwrecks", [
    "Wrecked ships carry treasure maps. A few seconds after you pick one up it charts the way: you're the white arrow, the treasure is the red X. Walk until the arrow sits on the X, then dig: the chest is a few blocks down, usually under sand. Once you've found a shipwreck, the Exchange sells treasure maps too.",
    "",
    "Loot chests here and in every other structure are Lootr's: each player who opens one gets their own loot, so a friend who got there first hasn't emptied it. Chests keep pace with you, too: unless a chest is the only place to find it, they never give you something a quest asks for until you've had one of your own."],
    [structure("minecraft:shipwreck", "Find a shipwreck")], deps=["boat"], rewards=[levels(2)], icon="minecraft:filled_map")
c.q("heart", 6.5, -9.5, "Buried Treasure", ["Every buried treasure chest holds a Heart of the Sea. Keep it for the Astrolabe."],
    [item("minecraft:heart_of_the_sea")], deps=["shipwreck"], rewards=[levels(3)])
c.q("ruins", 4, -8, "Warm Ocean Ruins", [
    "Corin hid his Schematic under the sand of the warm ocean ruins. Brush the sand in and around them: some of it is suspicious sand, which looks almost exactly like ordinary sand (even the block tooltip calls it Sand), and any of it might hold the plans."],
    [structure("minecraft:ocean_ruin_warm", "Find warm ocean ruins")], deps=["boat"], rewards=[levels(2)], icon="minecraft:suspicious_sand")
c.q("schematic", 6.5, -8, "The Astrolabe's Schematic", [
    "A Meridian Schematic is a recipe that comes back after crafting, like a bucket, so you'll only ever need one."],
    [item(EB + "schematic_astrolabe")], deps=["ruins"], rewards=[levels(3)], shape="diamond")
c.q("underwater_village", 1.5, -11, "A Sunken Village", [
    "Underwater Village scatters the ruins of a drowned town across the ocean floor: gates, fountains, broken houses, a library, a shrine, temples and towers. Bring the water breathing potions, and a light."],
    [structure("#eternalblade:underwater_village", "Find a piece of a sunken village")], deps=["boat"], optional=True, rewards=[levels(1)],
    icon="minecraft:prismarine_bricks")

# The navigator's kit
c.q("north", 10.75, 0, "True North", [
    "Four iron ingots around a redstone dust. A compass always points to where the world began, and it's the heart of both the Explorer's Compass and the Astrolabe."],
    [item("minecraft:compass")], deps=["clock", "spyglass"], rewards=[levels(1)])
c.q("compass", 10.75, -1.5, "Explorer's Compass", [
    "The sea is wide and you can't fly yet. An Explorer's Compass points to the nearest structure of whatever kind you pick: shipwrecks, warm ocean ruins, ocean monuments. Right-click it to choose.",
    "",
    "Four cobwebs (shear them in a mineshaft), four cracked stone bricks (smelt stone bricks) and a compass. It can't find the Meridian's own vaults: those you'll have to track down yourself."],
    [item("explorerscompass:explorerscompass")], deps=["north"], optional=True, rewards=[levels(2)])
c.q("gold", 7.75, 0, "Gold", [
    "Gold ore lies deep, mostly below Y 32, but in badlands it's common right up to the surface. It needs an iron pickaxe. Smelt the raw gold."],
    [tag("c:ingots/gold", 4, "Gold ingots")], deps=["redstone"], rewards=[levels(1)], icon="minecraft:gold_ingot")
c.q("clock", 9.25, 0, "Keeping Time", [
    "Four gold ingots around a redstone dust. A clock tells the time of day anywhere, even deep underground."],
    [item("minecraft:clock")], deps=["gold"], rewards=[levels(1)])
c.q("amethyst", 7.75, 1.5, "Amethyst", [
    "Amethyst geodes are balls of smooth basalt and calcite hidden underground, lined with purple crystal. Break the fully grown clusters for shards: with a pickaxe each one drops four."],
    [tag("c:gems/amethyst", 4, "Amethyst shards")], deps=["redstone"], rewards=[levels(1)], icon="minecraft:amethyst_shard")
c.q("spyglass", 9.25, 1.5, "Spyglass", [
    "An amethyst shard on top of two copper ingots. Look through it to zoom in: handy for spotting ruins and monuments across the water."],
    [item("minecraft:spyglass")], deps=["amethyst"], rewards=[levels(1)])

# Mekanism: osmium, power, the infuser, steel
c.q("raw_osmium", 4.75, 6.75, "A Blue-Gray Ore", [
    "Mekanism's machines start with osmium. Its ore is about as common as iron: high in the mountains, and from about Y 64 down into the deepslate. It looks like stone flecked with pale blue-gray. A stone pickaxe will do."],
    [tag("c:raw_materials/osmium", 1, "Raw osmium")], deps=["iron_pickaxe"], rewards=[levels(1)], icon="mekanism:raw_osmium")
c.q("osmium", 6.25, 6.75, "Osmium", [
    "Smelt the raw osmium. The Metallurgic Infuser, the Heat Generator, Steel Casings and every Basic Control Circuit take osmium ingots, so smelt plenty."],
    [tag("c:ingots/osmium", 4, "Osmium ingots")], deps=["raw_osmium"], rewards=[levels(1)], icon="mekanism:ingot_osmium")
c.q("infuser", 7.75, 6.75, "Metallurgic Infuser", [
    "Iron in the corners, a furnace above and below an osmium ingot, redstone on either side.",
    "",
    "The infuser soaks metals in carbon, redstone and more: steel, circuits and alloys all start here. It runs on power, so it needs a generator."],
    [item("mekanism:metallurgic_infuser")], deps=["osmium"], rewards=[levels(2)])
c.q("power", 7.75, 8.25, "First Power", [
    "Three iron ingots across the top; planks, an osmium ingot and planks across the middle; copper, a furnace and copper along the bottom.",
    "",
    "A Heat Generator burns anything a furnace burns, and makes a little power on its own from lava right next to it."],
    [item("mekanismgenerators:heat_generator")], deps=["osmium"], rewards=[levels(2)])
c.q("powered", 9.25, 7.5, "Power It Up", [
    "Universal Cable takes steel, and steel takes the infuser, so for now the generator has to touch the machine.",
    "",
    "A Heat Generator sends power out of its front only: the face that was toward you when you placed it. Set it down with its front against the infuser, give it fuel, and watch the infuser's power bar fill."],
    [check("The infuser has power")], deps=["infuser", "power"], rewards=[levels(1)], icon="mekanismgenerators:heat_generator")
c.q("enriched_iron", 10.75, 6.75, "Enriched Iron", [
    "Give the infuser carbon: each coal is worth 10, each charcoal 20. Then put an iron ingot in its input, and it comes out as Enriched Iron."],
    [item("mekanism:enriched_iron")], deps=["powered"], rewards=[levels(1)])
c.q("steel_dust", 12.25, 6.75, "Steel Dust", [
    "Infuse the Enriched Iron with carbon once more for Steel Dust. Each steel ingot takes 20 carbon in all: two coal, or one charcoal."],
    [item("mekanism:dust_steel")], deps=["enriched_iron"], rewards=[levels(1)])
c.q("steel", 13.75, 6.75, "Steel", [
    "Smelt the dust. Steel goes into casings, cables and the Astrolabe, and into most of what you'll build over the next few chapters, so make a stack."],
    [tag("c:ingots/steel", 8, "Steel ingots")], deps=["steel_dust"], rewards=[levels(3)], size=1.25, icon="mekanism:ingot_steel")
c.q("cable", 15.25, 6.75, "Universal Cable", [
    "A redstone dust between two steel ingots makes eight. Now the generator can stand anywhere: cable carries power to every machine it touches, and on to the next."],
    [item("mekanism:basic_universal_cable", 8)], deps=["steel"], rewards=[levels(1)])

# Mekanism: circuits, alloy, the Enrichment Chamber
c.q("circuit", 13, 9.75, "Basic Control Circuit", [
    "Infuse an osmium ingot with redstone: each dust is worth 10, and a circuit takes 20.",
    "",
    "Every Mekanism machine has a circuit inside, and every better circuit starts from this one."],
    [item("mekanism:basic_control_circuit", 2)], deps=["powered"], rewards=[levels(2)])
c.q("steel_casing", 13.75, 8.25, "Steel Casing", [
    "Steel in the corners, glass between them, an osmium ingot in the middle. Most of Mekanism's machines are built around one."],
    [item("mekanism:steel_casing")], deps=["steel"], rewards=[levels(2)])
c.q("enrichment", 15.25, 8.25, "Enrichment Chamber", [
    "Redstone in the corners, a Basic Control Circuit above and below a Steel Casing, an iron ingot on either side."],
    [item("mekanism:enrichment_chamber")], deps=["steel_casing", "circuit"], rewards=[levels(2)], size=1.25)
c.q("ore_doubling", 16.75, 8.25, "More from Every Ore", [
    "The Enrichment Chamber grinds ore into dust: three raw ore make four dust, and an ore block mined with Silk Touch makes two. Smelt the dust into ingots."],
    [tag("c:dusts/iron", 4, "Iron dust")], deps=["enrichment"], rewards=[levels(2)], icon="mekanism:dust_iron")
c.q("enriched_carbon", 16.75, 6.75, "Richer Carbon", [
    "Enrich coal or charcoal: one Enriched Carbon is worth 80 carbon in the infuser, eight coal's worth. Enriched Redstone does the same for redstone."],
    [item("mekanism:enriched_carbon", 8)], deps=["enrichment"], optional=True, rewards=[levels(1)])

# Iron Vault: let the network run the chamber
c.q("blank_patterns", 19.75, 0, "Blank Patterns", [
    "Iron Vault's autocrafting runs on patterns. Four paper around a Vault Circuit make four Blank Patterns. Paper comes from sugar cane, which grows at the water's edge."],
    [item("ironvault:blank_pattern", 4)], deps=["network_online"], rewards=[levels(1)])
c.q("pattern_terminal", 21.25, -1.5, "Pattern Encoding Terminal", [
    "A Terminal, a Blank Pattern and a Vault Circuit. Click items into its grid to write a pattern: nothing is used up. Crafting mode is for the Autocrafter; processing mode, with amounts, is for machines."],
    [item("ironvault:pattern_terminal")], deps=["blank_patterns"], rewards=[levels(2)])
c.q("provider", 21.25, 1.5, "Pattern Provider", [
    "Iron in the corners, a Vault Circuit above and below a hopper, a Blank Pattern on either side. It holds processing patterns and feeds the machine it stands against."],
    [item("ironvault:pattern_provider")], deps=["blank_patterns"], rewards=[levels(2)])
c.q("autocrafter", 21.25, 0, "Autocrafter", [
    "Iron in the corners, a Vault Circuit above and below a crafting table, redstone on either side. It holds crafting patterns, and every job needs one on the network, even a job that only uses machines."],
    [item("ironvault:autocrafter")], deps=["blank_patterns"], rewards=[levels(2)])
c.q("automate", 22.75, 0, "Let the Network Do It", [
    "Write a processing pattern: three raw iron in, four iron dust out. Put it in the Pattern Provider and set the provider against any face of the Enrichment Chamber, with both on the network.",
    "",
    "Now ask any Terminal for iron dust: the network sends the ore in and brings the dust back. Add a smelting pattern in a provider on a furnace, and you can ask for ingots straight from raw ore."],
    [check("My network enriches ore")], deps=["pattern_terminal", "provider", "autocrafter"], rewards=[levels(3)], icon="ironvault:pattern_provider")
c.q("fe_card", 22.75, 1.5, "Power from the Network", [
    "The network can power your machines too. An FE Disk stores power: an FE Disk Housing (seven copper, a glass pane and a block of redstone) with a Storage Chip in it. The copper one holds a million FE. Put it in your Disk Drive.",
    "",
    "Then make an FE Card (a Vault Circuit, two copper, four redstone and two redstone torches) and sneak and right-click the Pattern Provider on your Enrichment Chamber with it. The provider now powers the chamber from the disk, so the chamber needs no generator or cable of its own.",
    "",
    "Generators fill the Power Cells first, and the disk only charges once those are full. A chamber uses 20 FE a tick while it works, all that one Coal Generator makes, so add another generator or two."],
    [item("ironvault:copper_energy_disk"), item("ironvault:energy_card")], deps=["automate"], optional=True, rewards=[levels(2)],
    icon="ironvault:energy_card")

relic_quest(c, "tidewalkers_astrolabe", "Tidewalker's Astrolabe", 29.25, 0, [
    "Craft the Astrolabe from its Schematic, the Heart of the Sea, a compass, a clock, a spyglass, a steel ingot, a ferrite ingot, a Blank Pattern and a Vault Circuit.",
    "",
    "Wearing it you breathe underwater, swim fast, mine at full speed underwater, and shrug off the guardians' Mining Fatigue."],
    ["heart", "schematic", "steel", "iron_armor", "automate"])
vault_quest(c, 1, 32.25, 0, "Beneath the Monument", [
    "Find an ocean monument and go down to its core room, in the middle, where the gold is. A flooded shaft in the core room's floor drops to Corin's vault; guardians keep the room in front of its door.",
    "",
    "Monuments sit in deep ocean. An Explorer's Compass points the way, and so does an ocean explorer map from a village cartographer. Go down in your iron armor.",
    "",
    "Take a shield in your off hand. When a guardian's beam locks on and starts to brighten, face it and raise the shield: it stops most of the hit."],
    [], ["relic"])
c.q("guardian_farm", 32.25, 2.5, "Prismarine", [
    "Guardians drop prismarine crystals and shards, and the monument is full of them. A guardian farm there keeps them coming, for sea lanterns, prismarine blocks and conduits."],
    [item("minecraft:prismarine_crystals", 64)], deps=["vault"], optional=True, rewards=[levels(5)])
ch.append(c)

# ---------------------------------------------------------------- 2. Root and Rot
# The jetpack comes first: the Undergarden is cliffs and chasms, and the Catalyst waits for a copper jetpack. Its parts
# run along the middle from the journal (coil, cell, thrusters and capacitor), with the strap above; Mekanism's power
# storage runs below (Infused Alloy, Energy Tablets, an Energy Cube or a Wind Generator), either of which opens the
# charging step the jetpack also waits for. Pipez hangs off the cube. The iron jetpack follows on the
# middle row, its parts a step at a time, and the Catalyst waits for it (four iron capacitors make its corners). A Village Below hangs just above the journal, and above that,
# Mystical Agriculture's start: the ores to inferium seeds and an essence farm, and the seed base to the Infusion Altar,
# meeting in the first resource seeds.
# Then the Catalyst lights the portal, and from the Undergarden lanes run right. Cloggrum along the top, to cloggrum
# armor and on to utherium armor, which Petra's vault waits for. Utherium below it: clusters from the ore, then down into
# the Depths for dreadrock and rogdorium, the Infuser, and purified crystals. The Censer's own parts below that: regalium
# and ditchbulb paste. The catacombs run under them, to the Schematic and on to the Censer, with the Forgotten Pickaxe
# above it (the Depths wait for that) and the Forgotten Guardian below. Along the very bottom, the seeds: resource seeds
# to Cloggrum Seeds (which the Censer takes) and Forgotten Seeds, into the vault.
# The Censer's Energy Tablet needs no line of its own: the jetpack, and so the whole Undergarden, already waits for one.
c = chapter(2, "chapter_2_root_and_rot", "Root and Rot", "Petra Quill's vault, deep in the Undergarden's rot.", EB + "purity_censer")
opening(c, 2, "chapter_1_salt_and_iron/vault", "Petra Quill", [
    "Petra went down while the others looked up. Below the deepest caves lies the Undergarden, and her vault lies in its Depths, among the rotspawn. Her compass, which comes with the Censer, points the way.",
    "",
    "Down there Virulence poisons you, the Utheric Infection builds the longer you stay, and Brittleness turns your own armor against you. Her Purity Censer burns all three away. Its Schematic is in the Undergarden's catacombs."])

# Getting there
c.q("catalyst", 14, 0, "The Catalyst", [
    "Four iron Capacitors in the corners, stone between them, an ender pearl in the middle. It lights the way down.",
    "",
    "Endermen drop pearls. They wander the overworld at night and fight back if you look them in the eye. Once you've made the Catalyst, the Exchange sells pearls too."],
    [item("undergarden:catalyst")], deps=["iron_jetpack"], rewards=[levels(2)])
c.q("undergarden", 15.75, 0, "The Undergarden", [
    "Build a frame the shape of a Nether portal (four wide, five tall; the corners can be left out) from stone bricks, and use the Catalyst on it. Deepslate bricks and tiles, and most other brick, work too.",
    "",
    "The Undergarden is a whole world below your own: dark, damp, and full of things that bite. Bring torches, food and a bed, and note where your portal stands."],
    [dimension("undergarden:undergarden", "Enter the Undergarden")], deps=["catalyst"], rewards=[levels(3)], size=1.25,
    icon="undergarden:deepturf_block")

# Cloggrum, and the armor
c.q("cloggrum", 16.75, -3, "Cloggrum", [
    "The Undergarden's common metal. Its ore runs all through the depthrock and shiverstone. Smelt the raw cloggrum: a full set of armor takes 24 ingots, and the Censer's cloggrum seeds eight more."],
    [tag("c:ingots/cloggrum", 8, "Cloggrum ingots")], deps=["undergarden"], rewards=[levels(1)], icon="undergarden:cloggrum_ingot")
c.q("cloggrum_armor", 18.5, -3, "Cloggrum Armor", [
    "Each piece is the iron piece with cloggrum around it, filling the gap in the usual recipe. Whatever was enchanted on the iron comes along.",
    "",
    "Cloggrum boots also keep Scintling goo from slowing you down."],
    [item("undergarden:cloggrum_helmet"), item("undergarden:cloggrum_chestplate"), item("undergarden:cloggrum_leggings"), item("undergarden:cloggrum_boots")],
    deps=["cloggrum", "chapter_1_salt_and_iron/iron_armor"], rewards=[levels(3)])
c.q("cloggrum_sword", 18.5, -4.5, "Cloggrum Sword", [
    "Two cloggrum ingots over the iron sword. It hits harder than iron, and the enchantments come along."],
    [item("undergarden:cloggrum_sword")], deps=["cloggrum", "chapter_1_salt_and_iron/iron_sword"], rewards=[levels(2)])
c.q("cloggrum_tools", 16.75, -4.5, "Cloggrum Pickaxe", [
    "Three cloggrum ingots over your iron pickaxe, a stick under it. Cloggrum's axe, shovel, hoe and spear are the usual shapes, with sticks.",
    "",
    "The Forgotten Guardian's ingots upgrade cloggrum tools at a smithing table, and nothing else, so cloggrum is worth making them in. A forgotten pickaxe still goes on to utherium."],
    [item("undergarden:cloggrum_pickaxe")], deps=["cloggrum"], rewards=[levels(1)])
c.q("utherium_armor", 26.25, -3, "Utherium Armor", [
    "The cloggrum piece with Utherium Crystals around it. Utherium cuts deeper into rotspawn, and holds up better against them.",
    "",
    "The Censer burns away Brittleness, so wear the heaviest armor you can."],
    [item("undergarden:utherium_helmet"), item("undergarden:utherium_chestplate"), item("undergarden:utherium_leggings"), item("undergarden:utherium_boots")],
    deps=["cloggrum_armor", "utherium"], rewards=[levels(3)])
c.q("utherium_pickaxe", 26.25, -6, "Utherium Pickaxe", [
    "Three Utherium Crystals over your forgotten pickaxe, or over a cloggrum one, a stick under it. The diamond pickaxe is made from this one."],
    [item("undergarden:utherium_pickaxe")], deps=["utherium_sword"], rewards=[levels(2)])
c.q("utherium_sword", 26.25, -4.5, "Utherium Sword", [
    "Two Utherium Crystals over the cloggrum sword, or over a forgotten one. Utherium cuts deepest into rotspawn, so carry it into the rot."],
    [item("undergarden:utherium_sword")], deps=["utherium_armor", "cloggrum_sword"], rewards=[levels(2)])

# Utherium: clusters, the Depths, the Infuser
c.q("utheric", 17.5, -1.5, "Utherium Ore", [
    "Red crystal glints in the depthrock: utherium ore. It drops Utheric Clusters, which are no use until they're purified."],
    [item("undergarden:utheric_cluster", 4)], deps=["undergarden"], rewards=[levels(1)])
c.q("depths", 19.25, -1.5, "The Depths", [
    "Purifying takes rogdorium, and rogdorium lies below the Undergarden's floor. Dig down through the dreadrock at the bottom of the world into the Depths, and take your forgotten pickaxe: a lesser one breaks dreadrock and its ores, but gets nothing from them.",
    "",
    "The rotspawn are thickest there, their hits spread the Utheric Infection, and the air itself carries it: it builds the longer you stay, and once it builds far enough it starts to hurt. Get what you need and get out. The Infuser takes six dreadrock."],
    [item("undergarden:dreadrock", 6)], deps=["utheric", "forgotten_pickaxe"], rewards=[levels(2)], icon="undergarden:dreadrock")
c.q("rogdorium", 21, -1.5, "Rogdorium", ["Rogdorium ore grows in the Depths' dreadrock. One crystal makes four Utherium Crystals in the Infuser, and building the Infuser takes one more."],
    [item("undergarden:rogdorium", 4)], deps=["depths"], rewards=[levels(2)])
c.q("infuser", 22.75, -1.5, "The Infuser", [
    "A Utheric Cluster, six dreadrock and a rogdorium, in a U. It has two fuel slots, one for rogdorium and one for utherium: rogdorium purifies what goes in, and utherium corrupts it."],
    [item("undergarden:infuser")], deps=["rogdorium"], rewards=[levels(2)])
c.q("utherium", 24.5, -1.5, "Utherium Crystals", [
    "With rogdorium in its fuel slot, the Infuser purifies each Utheric Cluster into four Utherium Crystals, and uses up one rogdorium each time. A full set of armor takes 24, and the Censer two."],
    [item("undergarden:utherium_crystal", 4)], deps=["infuser"], rewards=[levels(2)])
c.q("underbeans", 24.5, 0, "Purified Beans", [
    "Underbeans grow on bushes all over the Undergarden. Purify them in the Infuser with rogdorium, each into four, and eating one clears the Utheric Infection, even on a full stomach. Carry some until the Censer is done."],
    [item("undergarden:rogdorium_infused_underbeans", 4)], deps=["infuser"], optional=True, rewards=[levels(1)])

# The Censer's parts
c.q("regalium", 17.5, 0, "Regalium", ["Regalium ore is rarer than the Undergarden's other ores, and drops a Regalium Crystal. The Censer takes one."],
    [item("undergarden:regalium_crystal")], deps=["undergarden"], rewards=[levels(2)])
c.q("paste", 17.5, 1.5, "Ditchbulb Paste", [
    "Ditchbulbs glow in the Undergarden's caves. Each one crafts into a Ditchbulb Paste; the Censer takes two, and a paste on a stick makes a torch."],
    [item("undergarden:ditchbulb_paste", 2)], deps=["undergarden"], rewards=[levels(1)])

# The seeds run along the bottom to the vault (John's layout): Mystical Agriculture's first resource seeds, then the
# pack's own Cloggrum Seeds, which the Censer takes two of, and Forgotten Seeds, which the vault waits for. Cloggrum
# comes before the seeds in play, as they take cloggrum ingots, and the Forgotten Guardian before Forgotten Seeds, which
# take its nuggets, but lines from either would cross the whole Undergarden.
c.q("cloggrum_seeds", 24.5, 7, "Cloggrum Seeds", [
    "Cloggrum grows too. A Prosperity Seed Base on the Infusion Altar, with four Inferium Essence and four cloggrum ingots on the pedestals, makes Cloggrum Seeds: a first-tier crop, planted and grown like the others. Eight Cloggrum Essence make six cloggrum ingots.",
    "",
    "The Purity Censer takes two of the seeds."],
    [item("mysticalagriculture:cloggrum_seeds", 2)], deps=["first_seeds"], rewards=[levels(2)])
# Utheric Seeds, the pack's own tier 2 crop (compat/mysticalagriculture/), on the side below Cloggrum Seeds. It grows
# the clusters, not crystals, so the Infuser and its rogdorium still come into it.
c.q("utheric_seeds", 24.5, 8.5, "Utheric Seeds", [
    "Utherium grows too, a tier above cloggrum. Its seeds take Prudentium Essence, made with an Inferium Crystal: an Inferium Gemstone (a Prosperity Gemstone and two Inferium Essence) with Prosperity Shards on its sides and Inferium Essence in its corners. Four Inferium Essence around the crystal make a Prudentium Essence, and it lasts for 256 of them.",
    "",
    "A Prosperity Seed Base on the Infusion Altar, with four Prudentium Essence and four Utheric Clusters on the pedestals, makes Utheric Seeds. Eight Utheric Essence in a ring make six Utheric Clusters, still to be purified in the Infuser.",
    "",
    "To grow them in a planter, use Prudentium Farmland or better: right-click the planter with a Prudentium Essence to upgrade the farmland inside."],
    [item("mysticalagriculture:utheric_seeds")], deps=["cloggrum_seeds"], optional=True, rewards=[levels(2)])

# The catacombs
c.q("catacombs", 16.5, 4.5, "The Catacombs", [
    "Crumbling tunnels in the Undergarden's forests, fields and seas. The Forgotten walk their halls, and chests lie in the side rooms."],
    [structure("undergarden:catacombs", "Find the catacombs")], deps=["undergarden"], rewards=[levels(3)],
    icon="undergarden:cracked_depthrock_bricks")
c.q("schematic", 18.5, 4.5, "The Censer's Schematic", ["Petra's plans are in one of the catacombs' chests. About half of them hold it; search them all."],
    [item(EB + "schematic_purity_censer")], deps=["catacombs"], rewards=[levels(3)], shape="diamond")
# The Guardian and the forgotten pickaxe open with the catacombs. The Guardian's quest can't wait for anything else: FTB
# Quests doesn't count a kill made before its quest opens, and a catacomb has only one Guardian. The pickaxe comes before
# the Depths, as dreadrock and rogdorium ore drop only for a forgotten or utherium pickaxe, and utherium takes rogdorium.
# It takes a cloggrum pickaxe too, but a line from that would cross half the Undergarden's quests.
c.q("guardian", 18.5, 6, "The Forgotten Guardian", [
    "A hulking guardian keeps watch in one of the catacombs' tunnels, and hits hard. It drops Forgotten Nuggets; nine make a Forgotten Ingot.",
    "",
    "At a smithing table, a Forgotten Tool Upgrade template and a Forgotten Ingot turn a cloggrum sword, axe, battleaxe, pickaxe, shovel, hoe or spear into its forgotten version. The Catacombs quest gives you a template, about one catacomb chest in four holds another, and seven diamonds around a template and a depthrock make two. A forgotten sword still goes on to utherium, as a cloggrum one does."],
    [kill("undergarden:forgotten_guardian")], deps=["catacombs"], rewards=[levels(5)], icon="undergarden:forgotten_ingot")
c.q("forgotten_pickaxe", 18.5, 3, "Forgotten Pickaxe", [
    "The Depths are dreadrock, and only a forgotten or utherium pickaxe gets anything from it. Utherium takes rogdorium, which lies in that same dreadrock, so the forgotten pickaxe comes first.",
    "",
    "The Forgotten Guardian in the catacombs drops Forgotten Nuggets, and nine make a Forgotten Ingot. At a smithing table, put the ingot with your cloggrum pickaxe and a Forgotten Tool Upgrade template, like the one The Catacombs quest gives you."],
    [item("undergarden:forgotten_pickaxe")], deps=["catacombs"], rewards=[levels(3)])

# Mekanism: storing power, a column in from the journal so its line down to Mystical Agriculture passes clear
c.q("alloy", 1.75, 3.25, "Infused Alloy", [
    "Infuse a copper ingot with 10 redstone in the Metallurgic Infuser. Energy tablets and cubes take a lot of it, and so do the machines and circuits after them."],
    [item("mekanism:alloy_infused", 2)], deps=["journal", "chapter_1_salt_and_iron/powered"], rewards=[levels(1)])
c.q("energy_tablet", 3.5, 3.25, "Energy Tablets", [
    "Three gold ingots down the middle, Infused Alloy on either side, redstone in the corners. A tablet stores power, and it charges in any machine's power slot."],
    [item("mekanism:energy_tablet", 2)], deps=["alloy", "chapter_1_salt_and_iron/gold"], rewards=[levels(1)])
c.q("energy_cube", 5.25, 4.5, "Energy Cube", [
    "Redstone in the corners, an Energy Tablet above and below a Steel Casing, an iron ingot on either side.",
    "",
    "A Basic Energy Cube stores what your generators make, so a furnace-load of fuel isn't wasted while the machines are idle."],
    [item("mekanism:basic_energy_cube")], deps=["energy_tablet", "chapter_1_salt_and_iron/steel_casing"], rewards=[levels(2)])
c.q("wind", 5.25, 3.25, "Wind Power", [
    "Three osmium ingots, an Infused Alloy, two Energy Tablets and a Basic Control Circuit. A Wind Generator needs no fuel and runs day and night, and the higher it stands the more it makes: put it on a tower or a mountaintop."],
    [item("mekanismgenerators:wind_generator")], deps=["energy_tablet", "chapter_1_salt_and_iron/circuit"], rewards=[levels(2)])

# Getting around: Iron Jetpacks, before the Undergarden. The pack turns the wooden and stone jetpacks off
# (config/ironjetpacks), so the copper jetpack is the only first one. The iron jetpack upgrades it, and the Catalyst
# waits for the iron jetpack.
c.q("coil", 1.75, 0, "Basic Coil", [
    "The Undergarden is all cliffs and chasms, so build a jetpack before you go down. Iron Jetpacks fly on power, and every part of one is crafted, starting with the coil.",
    "",
    "Four iron ingots around a stick, with redstone in two opposite corners. A copper jetpack takes eleven coils, 44 iron ingots in all: one in each of its five Energy Cells, and three more in each Thruster."],
    [item("ironjetpacks:basic_coil")], deps=["journal", "chapter_1_salt_and_iron/redstone"], rewards=[levels(1)])
c.q("cell", 3.5, 0, "Energy Cell", [
    "A coil between two copper ingots, with redstone above and below. Each part after the coil is made of its jetpack's material, so copper ingots make a copper cell. The Capacitor takes three cells and each Thruster one: five in all."],
    [item("ironjetpacks:cell", title="A copper Energy Cell", components={"ironjetpacks:jetpack_id": "ironjetpacks:copper"}, match="fuzzy")],
    deps=["coil"], rewards=[levels(1)])
c.q("thruster", 5.25, -0.75, "Thrusters", [
    "A cell in the middle, coils on three sides of it, copper ingots in the corners and a furnace below. A jetpack takes two."],
    [item("ironjetpacks:thruster", 2, title="Two copper Thrusters", components={"ironjetpacks:jetpack_id": "ironjetpacks:copper"}, match="fuzzy")],
    deps=["cell"], rewards=[levels(1)])
c.q("capacitor", 5.25, 0.75, "Capacitor", [
    "Three cells down the middle, with three copper ingots on either side."],
    [item("ironjetpacks:capacitor", title="A copper Capacitor", components={"ironjetpacks:jetpack_id": "ironjetpacks:copper"}, match="fuzzy")],
    deps=["cell"], rewards=[levels(1)])
c.q("strap", 5.25, -2.25, "Strap", [
    "Three leather across the middle, with an iron nugget above and below. The first jetpack is built around it."],
    [item("ironjetpacks:strap")], deps=["journal"], rewards=[levels(1)])
c.q("charging_station", 5.25, 2, "A Charging Station", [
    "Charging Gadgets' Charging Station burns coal, or any fuel, for power, and charges whatever sits in its top slot: a jetpack, an energy tablet, and later a gadget. A coal block, iron, lapis and redstone. It's the cheapest way to charge, if not the fastest."],
    [item("charginggadgets:charging_station")], deps=["journal"], rewards=[levels(1)])
c.q("charging", 7, 3.25, "Somewhere to Charge", [
    "A jetpack flies on power, so it needs somewhere to charge. A Wind Generator, a Basic Energy Cube or a Charging Station will do, whichever you made: each has a charge slot, and a jetpack in it fills. The Wind Generator charges it as it generates, the cube from what your generators have stored in it, and the Charging Station from the fuel it burns."],
    [check("I have somewhere to charge a jetpack")], deps=["wind", "energy_cube", "charging_station"], any_dep=True,
    rewards=[levels(1)], icon="mekanism:basic_energy_cube")
c.q("copper_jetpack", 7, 0, "Copper Jetpack", [
    "Copper ingots around the Capacitor and the Strap, with a Thruster under either side. A copper jetpack holds 250,000 FE, about two and a half minutes of thrust.",
    "",
    "Wear it on your chest or in a Curios back slot, and hold jump to fly. V turns the engine on and off, and H hovers.",
    "",
    "To charge it, put it in the charge slot of your Wind Generator, Energy Cube or Charging Station."],
    [item("ironjetpacks:jetpack", title="A copper jetpack", components={"ironjetpacks:jetpack_id": "ironjetpacks:copper"}, match="fuzzy")],
    deps=["charging", "thruster", "capacitor", "strap"], rewards=[levels(2)])
c.q("iron_cell", 8.75, 0, "Iron Energy Cell", [
    "The iron jetpack's parts are the copper ones with iron ingots in place of copper, Basic Coils and all: eleven more coils, and 72 iron ingots for the whole jetpack.",
    "",
    "A coil between two iron ingots, with redstone above and below. Five again: three for the Capacitor and one for each Thruster."],
    [item("ironjetpacks:cell", title="An iron Energy Cell", components={"ironjetpacks:jetpack_id": "ironjetpacks:iron"}, match="fuzzy")],
    deps=["copper_jetpack"], rewards=[levels(1)])
c.q("iron_thruster", 10.5, -0.75, "Iron Thrusters", [
    "An iron cell in the middle, coils on three sides of it, iron ingots in the corners and a furnace below. Two again."],
    [item("ironjetpacks:thruster", 2, title="Two iron Thrusters", components={"ironjetpacks:jetpack_id": "ironjetpacks:iron"}, match="fuzzy")],
    deps=["iron_cell"], rewards=[levels(1)])
c.q("iron_capacitor", 10.5, 0.75, "Iron Capacitor", [
    "Three iron cells down the middle, with three iron ingots on either side. The jetpack takes one, and the Catalyst that opens the Undergarden four more, so make five: fifteen cells in all, 120 iron ingots with their coils."],
    [item("ironjetpacks:capacitor", title="An iron Capacitor", components={"ironjetpacks:jetpack_id": "ironjetpacks:iron"}, match="fuzzy")],
    deps=["iron_cell"], rewards=[levels(1)])
c.q("iron_jetpack", 12.25, 0, "Iron Jetpack", [
    "Every jetpack after the copper one is an upgrade: the jetpack before it goes in the middle, where the strap went. Iron ingots around the iron Capacitor and the copper jetpack, with an iron Thruster under either side.",
    "",
    "An iron jetpack holds 800,000 FE, five and a half minutes of thrust, and climbs about 40% faster than a copper one. It charges in the same slots as the copper one, though a full charge takes a while. Hold on to it: every better jetpack is built from the one before."],
    [item("ironjetpacks:jetpack", title="An iron jetpack", components={"ironjetpacks:jetpack_id": "ironjetpacks:iron"}, match="fuzzy")],
    deps=["iron_thruster", "iron_capacitor"], rewards=[levels(3)])

relic_quest(c, "purity_censer", "Purity Censer", 28, 4.5, [
    "The Schematic, a Regalium Crystal, two Utherium Crystals, two Cloggrum Seeds, two Ditchbulb Paste and an Energy Tablet.",
    "",
    "Virulence and Brittleness can't touch you, and the Utheric Infection burns away while you wear it.",
    "",
    "Petra's Compass comes with it: it points to her vault, the one nearest where you claim it, and its needle only settles in the Undergarden. Maps are no use under its ceiling."],
    ["schematic", "regalium", "paste", "utherium", "cloggrum_seeds"], rewards=[rot_compass()])
vault_quest(c, 2, 31, 0, "Into the Rot", [
    "Petra's vault lies in the Infected Depths, where the rot runs thickest: every stretch of them has one, and Petra's Compass points to the nearest. Follow it, and look for four dreadrock pillars topped with lanterns around a stairway in the cave floor, in a patch of rot and utherium. Wear the Censer and go down."],
    [], ["relic", "utherium_armor", "forgotten_seeds"])
# Growing the Guardian's nuggets, as there's only one Forgotten Guardian to a catacomb. It comes before the vault, on the
# seeds' row (John's call, so they don't get forgotten), though the vault's journal is what reveals the Blend's Forgotten
# Nugget square. It gives its own reason and never names the Codex or the Blend. The crop is the companion mod's, in
# compat/mysticalagriculture/.
c.q("forgotten_seeds", 28.75, 7, "Forgotten Seeds", [
    "Forgotten metal upgrades cloggrum tools, and you'll find more uses for it before long. The Forgotten Guardian drops its nuggets and the catacombs' chests hold a few, but there's one Guardian to a catacomb, and it doesn't come back.",
    "",
    "So grow them. A Prosperity Seed Base on the Infusion Altar, with four Inferium Essence and four Forgotten Nuggets on the pedestals, makes Forgotten Seeds. Plant them on farmland like any resource seed: eight Forgotten Essence in a ring make four nuggets."],
    [item("mysticalagriculture:forgotten_seeds")], deps=["cloggrum_seeds"], rewards=[levels(3)])
# Mystical Agriculture's start, along the bottom (John's layout): the ores to inferium seeds and an essence farm, and the
# seed base to the Infusion Altar, which meet in the first resource seeds, and those lead on to Cloggrum Seeds by the
# Censer. The armor it leads to comes in chapter 5.
c.q("ma_ores", 1.75, 6.25, "Mystical Ores", [
    "Mystical Agriculture grows resources as crops, and it starts with two ores, about as common as iron: inferium ore drops Inferium Essence, and prosperity ore drops Prosperity Shards. Mobs drop essence now and then too."],
    [item("mysticalagriculture:inferium_essence", 16), item("mysticalagriculture:prosperity_shard", 16)], deps=["journal"], rewards=[levels(1)],
    icon="mysticalagriculture:inferium_essence")
c.q("seeds", 3.5, 6.25, "Inferium Seeds", [
    "Eight Inferium Essence around wheat seeds. Plant them on farmland: a ripe crop gives essence, and sometimes another seed."],
    [item("mysticalagriculture:inferium_seeds")], deps=["ma_ores"], rewards=[levels(1)])
c.q("farm", 5.25, 6.25, "An Essence Farm", [
    "You'll want a lot of essence: every resource seed takes it, and Mystical Agriculture's armor, later, far more.",
    "",
    "Essence crafted with farmland makes Inferium Farmland, and inferium crops on better farmland yield more. Bone meal grows them, and so does Mystical Fertilizer."],
    [item("mysticalagriculture:inferium_essence", 64)], deps=["seeds"], rewards=[levels(2)], icon="mysticalagriculture:inferium_farmland")
c.q("seed_base", 3.5, 7.75, "Prosperity Seed Base", [
    "Four Prosperity Shards around wheat seeds. Every resource seed starts from one, in the middle of the Infusion Altar."],
    [item("mysticalagriculture:prosperity_seed_base", 2)], deps=["ma_ores"], rewards=[levels(1)])
c.q("altar", 5.25, 7.75, "The Infusion Altar", [
    "Gold ingots, red wool and stone make an Infusion Altar and its eight Infusion Pedestals. Set the altar down and it shows where the pedestals go.",
    "",
    "Put a recipe's middle item on the altar and the rest on the pedestals, and a redstone signal starts it. Leave one on (a lever beside the altar, or a block of redstone under it) and the altar makes each recipe as soon as you've laid it out. A Wand starts it too, if you'd rather."],
    [item("mysticalagriculture:infusion_altar"), item("mysticalagriculture:infusion_pedestal", 8)],
    deps=["seed_base", "chapter_1_salt_and_iron/gold"], rewards=[levels(2)])
c.q("first_seeds", 7, 7, "Resource Seeds", [
    "A first-tier seed is a Prosperity Seed Base on the altar, with four Inferium Essence and four of what it grows on the pedestals: logs for wood seeds, stone for stone seeds. Dirt, ice and deepslate seeds are made the same way. Plant them on farmland, as the inferium seeds are."],
    [item("mysticalagriculture:wood_seeds"), item("mysticalagriculture:stone_seeds")], deps=["farm", "altar"], rewards=[levels(3)])
c.q("gloomgourds", 20.5, 3.25, "Gloomgourds", [
    "Gloomgourds grow wild across the Undergarden, and one crafts into four seeds. Plant them on farmland like pumpkins, with room beside the stem for the gourd."],
    [item("undergarden:gloomgourd", 64)], deps=["paste"], optional=True, rewards=[levels(5)])
# Pipez, for moving items, fluids and power. Optional.
c.q("pipez", 7, 4.5, "Pipes", [
    "Pipez moves items, fluids and power. Eight iron ingots and two droppers round a redstone dust make 16 Item Pipes; fluid and energy pipes are made the same way. Right-click where a pipe meets an inventory to choose whether it pulls from it; a Wrench (sticks and flint) cuts a connection, and upgrades (iron and redstone) make a pipe faster and give it filters."],
    [item("pipez:item_pipe", 16)], deps=["energy_cube"], optional=True, rewards=[levels(1)])
# A small extra: an underground village. Optional.
c.q("underground_village", 1.75, -1.75, "A Village Below", [
    "Not every village is out in the sun. Underground Villages builds whole villages in caverns deep under plains, deserts, savannas, meadows, taigas and snowy plains, with villagers who trade like any others."],
    [structure("underground_villages:underground_village", "Find an underground village")], deps=["journal"], optional=True, rewards=[levels(1)],
    icon="minecraft:lantern")
ch.append(c)

# ---------------------------------------------------------------- 3. The Shrouded Manor
# One main line across the middle (John's layout): diamonds, then the village, where Easy Villagers carries a villager
# home into a Trader, the emeralds it earns, and a cartographer worked up to master and the woodland explorer map, which
# leads to the mansion. The illagers wait for diamond armor: from it and the cartographer, a lane above runs to the
# pillager outpost, its Schematic, the fruit the Locket takes, and the Locket, which the vault also waits for.
# Under the main line, obsidian opens the workshop (John's layout): enchanting first, as the table takes obsidian (paper,
# books, the table, bookshelves), then the Deep Learner's evoker model, and ender pearls for the Simulation Chamber and
# its matrices, Iron Vault's wireless gear, a Dimensional Chest and Item Collectors. Mekanism's powered smelting runs along the bottom.
# Optional extras: a Towns and Towers village, a Market and a Breeder over the main line, the Mining Gadget off diamonds,
# Building Gadgets under it, a Quarry off obsidian, a Training Dummy after the Bookshelves, and When Dungeons Arise after
# the Evokers.
c = chapter(3, "chapter_3_shrouded_manor", "The Shrouded Manor", "Mirela Ost's vault, in a woodland mansion's secret rooms.", EB + "last_breath_locket")
opening(c, 3, "chapter_2_root_and_rot/vault", "Mirela Ost", [
    "Mirela sealed her vault in the secret rooms of a woodland mansion, among vindicators and evokers that hit hard.",
    "",
    "The illagers raided her camp and carried her Schematic off to one of their outposts. Only a master cartographer sells the map to the mansion, so you'll need a village, and plenty of emeralds."])

# Gold for the Locket
c.q("fruit", 15.75, -3, "Fruit for the Locket", [
    "The Locket takes a golden apple and a glistering melon slice.",
    "",
    "Apples drop now and then from oak and dark oak leaves, and an apprentice farmer sells four for an emerald. Melons grow wild in jungles: break one for slices, and craft a slice into seeds to plant on farmland. The stem grows melons on the block beside it."],
    [item("minecraft:apple"), item("minecraft:melon_slice")], deps=["schematic"], rewards=[levels(1)], icon="minecraft:melon_slice")
c.q("golden_apple", 17.5, -3.75, "Golden Apple", [
    "Eight gold ingots around an apple. Eaten, it heals you and gives you a few hearts of Absorption: worth carrying into the mansion as well as into the Locket."],
    [item("minecraft:golden_apple")], deps=["fruit", "chapter_1_salt_and_iron/gold"], rewards=[levels(1)])
c.q("glistering", 17.5, -2.25, "Glistering Melon", [
    "Eight gold nuggets around a melon slice. A gold ingot breaks into nine nuggets.",
    "",
    "A master farmer sells three for four emeralds, if you'd rather raise one."],
    [item("minecraft:glistering_melon_slice")], deps=["fruit", "chapter_1_salt_and_iron/gold"], rewards=[levels(1)])

# The outpost
c.q("outpost", 12.25, -3, "Pillager Outpost", [
    "The illagers took Mirela's Schematic to one of their outposts: a dark wooden watchtower on open ground or in the mountains, with pillagers all around and sometimes a caged iron golem.",
    "",
    "Pillagers shoot crossbows: hold up a shield (right-click) to block the bolts. An axe hit knocks a shield down for a few seconds, though, and vindicators carry axes, so don't lean on one in the mansion.",
    "",
    "The captain carries a banner. Killing it drops an Ominous Bottle: drinking one brings a raid down on the next village you enter, and the later waves bring evokers."],
    [structure("minecraft:pillager_outpost", "Find a pillager outpost")], deps=["diamond_sword", "cartographer"], rewards=[levels(2)], icon="minecraft:crossbow")
c.q("schematic", 14, -3, "The Locket's Schematic", ["Mirela's plans, in the chest at the top of the tower."],
    [item(EB + "schematic_locket")], deps=["outpost"], rewards=[levels(3)], shape="diamond")

# The village and the map
c.q("village", 3.5, 0, "Villagers", [
    "Find a village. Villagers trade for emeralds, and with enough trading one of them will sell you the woodland explorer map."],
    [structure("#minecraft:village", "Find a village")], deps=["diamonds"], rewards=[levels(2)], icon="minecraft:bell")
c.q("carry", 5.25, 0, "Carry a Villager", [
    "Easy Villagers lets you pick a villager up: sneak and right-click it, and it goes in your inventory like an item. Right-click a block with it to set it down again. A villager in your pocket is safe from zombies and can't wander off, so bring home the ones you want."],
    [item("easy_villagers:villager")], deps=["village"], rewards=[levels(1)])
c.q("trader", 7, 0, "A Trader", [
    "Glass panes around a redstone dust, over three iron ingots. Put a villager in it and its workstation in the other slot, and it trades through the glass as it would in a village, anywhere you like, and restocks every minute or two instead of twice a day. A villager with no job takes the job of the workstation you give it.",
    "",
    "Until you've traded with a villager, Cycle Trades on its trading screen rolls it new offers."],
    [item("easy_villagers:trader")], deps=["carry"], rewards=[levels(2)])
c.q("breeder", 8.75, -1.5, "A Breeder", [
    "Glass panes around a bed, over iron ingots and planks. Two villagers and food (bread, carrots, potatoes or beetroot) make a baby villager now and then: a new villager with no job, to grow up and give a workstation. An Incubator (white wool where the bed goes) grows babies up faster."],
    [item("easy_villagers:breeder")], deps=["trader"], optional=True, rewards=[levels(1)])
c.q("emeralds", 8.75, 0, "Emeralds", [
    "Every villager with a job buys something for an emerald: a farmer 20 wheat (or 26 potatoes, or 22 carrots), a fletcher 32 sticks, a librarian 24 paper. Emerald ore turns up in mountains too.",
    "",
    "The map costs 14, a cartographer's other trades take more, and the Locket needs two."],
    [item("minecraft:emerald", 16)], deps=["trader"], rewards=[levels(1)])
c.q("cartographer", 10.5, 0, "A Cartographer", [
    "A villager's job comes from its workstation. A cartographer's is the cartography table: two paper above four planks. Put one in your Trader with a villager in plain robes (no apron, hat or tools), or set one down near such a villager in a village, and it takes the job. Green-robed villagers never work.",
    "",
    "Trade with it once to fix it in the job: until then, taking the table away can send it back to looking for work."],
    [check("I have a cartographer")], deps=["emeralds"], rewards=[levels(1)], icon="minecraft:cartography_table")
c.q("master", 12.25, 0, "A Master Cartographer", [
    "The woodland explorer map is a master's trade, so your cartographer has to work up through all five levels. Every trade earns it experience; the bar at the top of its trading screen shows how close it is to the next level.",
    "",
    "Novice: buys 24 paper for an emerald, sells empty maps.",
    "Apprentice: buys 11 glass panes for an emerald, sells maps to other villages, jungle temples and swamp huts.",
    "Journeyman: buys compasses, sells ocean explorer and trial chamber maps.",
    "Expert: sells item frames and banners.",
    "Master: sells the woodland explorer map.",
    "",
    "In a Trader it restocks every minute or two; at a table in a village, only a couple of times a day."],
    [check("My cartographer is a master")], deps=["cartographer"], rewards=[levels(3)], icon="minecraft:filled_map")
c.q("map", 14, 0, "The Woodland Explorer Map", [
    "Fourteen emeralds and a compass buy the map. Mansions stand deep in dark forests, often a thousand blocks or more away, so pack for a long trip: food, a bed, and a way home."],
    [check("I know where a woodland mansion is")], deps=["master", "chapter_1_salt_and_iron/north"], rewards=[levels(2)],
    icon="minecraft:filled_map")

# Ready for the fight: enchanting
c.q("paper", 7, 2, "Paper", [
    "Sugar cane grows on sand or dirt beside water. Three cane make three paper. Books take three each, and novice librarians and cartographers buy 24 for an emerald."],
    [item("minecraft:paper", 24)], deps=["obsidian"], rewards=[levels(1)])
c.q("books", 8.75, 2, "Books", ["Three paper and a piece of leather (cows drop it) make a book. The enchanting table takes one, and every bookshelf three."],
    [item("minecraft:book", 4)], deps=["paper"], rewards=[levels(1)])
c.q("diamonds", 1.75, 0, "Diamonds!", [
    "Diamonds are most common near the bottom of the world, around Y -58, and the Undergarden's depthrock and shiverstone hold diamond ore too. You need an iron pickaxe to mine them.",
    "",
    "This chapter takes about thirty: three for a diamond pickaxe, the only pickaxe that mines obsidian, two for the enchanting table, and 24 for a set of armor."],
    [item("minecraft:diamond", 3)], deps=["journal"], rewards=[levels(3)])
c.q("diamond_pickaxe", 3.5, 2, "Diamond Pickaxe", [
    "Three diamonds over your utherium pickaxe, a stick under it. It mines obsidian, which nothing else does.",
    "",
    "Enchant it once the table is up, with Efficiency and Fortune: the better pickaxes later are made from a diamond one, and they keep its enchantments."],
    [item("minecraft:diamond_pickaxe")], deps=["diamonds", "chapter_2_root_and_rot/utherium_pickaxe"], rewards=[levels(2)])
c.q("obsidian", 5.25, 2, "Obsidian", [
    "Pour water over still lava and it sets into obsidian. Only a diamond pickaxe mines it, and slowly. The enchanting table takes four, and a Deep Learner four more."],
    [item("minecraft:obsidian", 8)], deps=["diamond_pickaxe"], rewards=[levels(1)])
c.q("table", 10.5, 2, "Enchanting Table", [
    "A book on top, a diamond on either side of an obsidian block, and three obsidian along the bottom.",
    "",
    "Enchanting costs experience levels and lapis lazuli. Lapis ore lies below about Y 64 and drops a handful per block; an apprentice cleric sells it too.",
    "",
    "Found enchanted gear you won't wear? Put it in a grindstone's top slot and a plain book in the bottom one: the book takes its enchantments, and an anvil puts them on your own."],
    [item("minecraft:enchanting_table"), tag("c:gems/lapis", 9, "Lapis lazuli")], deps=["books"], rewards=[levels(2)])
c.q("shelves", 12.25, 2, "Bookshelves", [
    "Six planks and three books. Fifteen bookshelves around the table, one block away with nothing in between, unlock level 30 enchantments, the best the table gives."],
    [item("minecraft:bookshelf", 15)], deps=["table"], rewards=[levels(2)])
c.q("dummy", 14, 2, "A Training Dummy", [
    "An armor stand on a hay bale makes a Training Dummy. Hit it and it shows the damage each blow does, so you can see what an enchantment or a new sword is worth before you meet an evoker. Right-click it with a stick to dress it in armor, and hit it with a stick to pick it back up."],
    [item("trainingdummy:dummy_spawner")], deps=["shelves"], optional=True, rewards=[levels(1)])
c.q("armor", 3.5, -3, "Dressed for the Manor", [
    "Vindicators' axes hit hard, and evokers' fangs bite up from the floor. Each diamond piece is its utherium piece with diamonds around it, filling the gap in the usual recipe: 24 diamonds for the set.",
    "",
    "Once the enchanting table is up, enchant it with Protection. Every set of armor from here to the end is crafted from this one, and the enchantments go all the way up."],
    [item("minecraft:diamond_helmet"), item("minecraft:diamond_chestplate"), item("minecraft:diamond_leggings"), item("minecraft:diamond_boots")],
    deps=["diamonds", "chapter_2_root_and_rot/utherium_armor"], rewards=[levels(3)])
c.q("diamond_sword", 5.25, -3, "Diamond Sword", [
    "Two diamonds over the utherium sword. Vindicators and evokers hit hard; hit back harder.",
    "",
    "Put Sharpness on it at the enchanting table. The enchantments go up the line with the sword, all the way."],
    [item("minecraft:diamond_sword")], deps=["armor", "chapter_2_root_and_rot/utherium_sword"], rewards=[levels(2)])

# Hostile Neural Networks
c.q("learner", 7, 3.5, "Deep Learner", [
    "Hostile Neural Networks learns from what you kill. A Deep Learner (four obsidian, three repeaters, a glass pane and redstone) holds data models and trains them while it's anywhere in your inventory.",
    "",
    "It shows its models' progress in the top left corner of the screen, where Ultimine's readout goes too. If they overlap, type /hnn_client set_hud_pos top_left 0 70 in chat to move it down. That only changes your own screen, and it's remembered."],
    [item("hostilenetworks:deep_learner")], deps=["obsidian"], optional=True, rewards=[levels(2)])
c.q("framework", 8.75, 3.5, "Model Framework", [
    "Four clay balls, two redstone, a gold ingot, a repeater and smooth stone make a Model Framework: a blank data model, waiting to be shown what to learn."],
    [item("hostilenetworks:blank_data_model")], deps=["learner"], optional=True, rewards=[levels(1)])
c.q("evoker_model", 10.5, 3.5, "An Evoker Model", [
    "Right-click an evoker with the Model Framework and it becomes an evoker data model. Evokers live in the mansion, and ride in with raids. Put the model in the Deep Learner and every evoker you kill trains it: two kills and it's ready to run.",
    "",
    "A trained model runs in a Simulation Chamber, which ender pearls make, and simulates the fight for you."],
    [item("hostilenetworks:data_model", title="An evoker data model")], deps=["framework"], optional=True, rewards=[levels(3)])

# Mekanism: smelting with power
c.q("smelter", 0, 6.5, "Energized Smelter", [
    "Redstone in the corners, a Basic Control Circuit above and below a Steel Casing, glass on either side. It smelts with power instead of fuel."],
    [item("mekanism:energized_smelter")], deps=["journal", "chapter_1_salt_and_iron/circuit", "chapter_1_salt_and_iron/steel_casing"], rewards=[levels(2)])
c.q("factory", 1.75, 7, "Three at Once", [
    "The Energized Smelter in the middle, redstone in the corners, Basic Control Circuits above and below, iron ingots on either side. A Basic Smelting Factory works three stacks side by side."],
    [item("mekanism:basic_smelting_factory")], deps=["smelter"], rewards=[levels(2)])
c.q("upgrades", 1.75, 8.5, "Upgrades", [
    "Two Infused Alloy and two glass around a dust: osmium dust for a Speed Upgrade, gold dust for an Energy Upgrade. The Enrichment Chamber makes the dusts from raw ore.",
    "",
    "A machine takes up to eight of each in the upgrade tab of its screen. Speed makes it work faster but use more power; Energy cuts the power it needs."],
    [item("mekanism:upgrade_speed"), item("mekanism:upgrade_energy")],
    deps=["smelter", "chapter_1_salt_and_iron/enrichment", "chapter_2_root_and_rot/alloy"], rewards=[levels(2)])
c.q("configurator", 0, 8.5, "Configurator", [
    "Two iron ingots, an osmium ingot and a steel ingot.",
    "",
    "Every Mekanism machine's screen has a side-configuration tab: set a side to output and turn on auto-eject, and results push themselves into whatever sits there. The Configurator does the same in the world, and can rotate and wrench machines."],
    [item("mekanism:configurator")], deps=["smelter", "chapter_1_salt_and_iron/steel"], rewards=[levels(1)])

# Ender pearls, from endermen at night: Hostile Neural Networks' Simulation Chamber (it runs the evoker model), Iron
# Vault's wireless gear, a Dimensional Chest and Item Collectors. The pearls' line from the journal shows on hover.
c.q("pearls", 7, 5, "Ender Pearls", [
    "Endermen drop ender pearls. They wander the overworld at night, tall and black, and they leave you alone unless you look one in the eye. Then it fights. Later, the Nether's blue warped forests are full of them, and piglins barter pearls too.",
    "",
    "Iron Vault's wireless gear takes a pearl or two in every recipe, and so does a Simulation Chamber."],
    [item("minecraft:ender_pearl", 6)], deps=["obsidian"], rewards=[levels(1)])
c.q("sim_chamber", 8.75, 5, "Simulation Chamber", [
    "A comparator, two ender pearls, a glass pane, two lapis and an obsidian block. Load it with your trained evoker model and Prediction Matrices and it simulates the fight. Each run uses a matrix and gives an Overworld Prediction, plus an evoker Prediction when it succeeds. A model has to be past Faulty to run: two evoker kills with it in your Deep Learner.",
    "",
    "It's hungry. An evoker simulation draws 1,024 FE every tick it runs. The chamber stores two million and waits whenever it runs short, so a small supply only slows it down."],
    [item("hostilenetworks:sim_chamber")], deps=["pearls"], optional=True, rewards=[levels(2)])
c.q("matrices", 10.5, 5, "Prediction Matrices", [
    "Clay, four glass panes, an iron ingot and a gold ingot make a Prediction Matrix. Every simulation uses one, so keep the chamber's input slot stocked."],
    [item("hostilenetworks:prediction_matrix", 8)], deps=["sim_chamber"], optional=True, rewards=[levels(1)])
c.q("antenna", 8.75, 6.5, "Wireless Antenna", [
    "An ender pearl over a Vault Circuit, four iron ingots around it and a gold ingot below. Cable it to your network: Wireless Terminals work within 64 blocks of it.",
    "",
    "A Range Upgrade (an ender pearl, two gold ingots, a Vault Circuit and redstone) in the Antenna adds 64 blocks. It takes four."],
    [item("ironvault:wireless_antenna")], deps=["pearls", "chapter_1_salt_and_iron/vault_circuit"], rewards=[levels(2)])
c.q("wireless", 10.5, 6.5, "Wireless Terminal", [
    "A Terminal with an ender pearl above it and three gold ingots around it. Sneak-use it on any block of your network to link it; from then on it opens your storage from anywhere near an Antenna.",
    "",
    "Add a crafting table and a Vault Circuit for a Wireless Crafting Terminal."],
    [item("ironvault:wireless_terminal")], deps=["antenna", "chapter_1_salt_and_iron/terminal"], rewards=[levels(2)])
c.q("magnet", 12.25, 6.5, "Magnet Card", [
    "Four iron ingots, two redstone, two ender pearls and a Vault Circuit. In one of the Wireless Terminal's card slots it pulls dropped items within 8 blocks to you, while the terminal is anywhere in your inventory. The button below the slots sends them straight into storage instead, while you're in range."],
    [item("ironvault:magnet_card")], deps=["wireless"], rewards=[levels(2)])
c.q("dim_chest", 8.75, 8, "A Dimensional Chest", [
    "DimStorage's Dimensional Chests share what's in them with every other one on the same frequency, in any dimension: one at home and one at a far-off outpost. Iron, redstone and an ender pearl make four Dimensional Walls; a diamond in iron and redstone makes a Dimensional Core, and eight iron around it a Solid Dimensional Core; eight walls around a solid core make the chest. Set the frequency in its screen, and lock it to keep it yours. A Dimensional Tank shares fluids the same way, and a Dimensional Tablet opens a chest from wherever you are."],
    [item("dimstorage:dimensional_chest")], deps=["pearls"], optional=True, rewards=[levels(2)])
c.q("collector", 7, 6.5, "Item Collectors", [
    "An Item Collector picks up dropped items within a few blocks and puts them into the chest or pipe it's placed against: fix one to a chest under a mob farm. An ender pearl over four obsidian makes a Basic Collector; an Eye of Ender over a Basic Collector, over three obsidian, makes an Advanced Collector, which reaches further and takes a filter. Right-click either to set its range."],
    [item("itemcollectors:basic_collector")], deps=["pearls"], optional=True, rewards=[levels(1)])

relic_quest(c, "last_breath_locket", "Last Breath Locket", 19.25, -3, [
    "The Schematic, a golden apple, a glistering melon slice, two emeralds, a gold ingot, two steel ingots and a Basic Control Circuit.",
    "",
    "Once every 10 minutes, a blow that would kill you leaves you on one heart instead, and brings you back as a Totem of Undying does: your harmful effects are cleared, and you get Regeneration II and Fire Resistance. For the first 5 seconds you also get a full row of Absorption hearts and Resistance IV, so the next blow doesn't finish you.",
    "",
    "A gold bar over your food shows how long until it's ready again. Dying doesn't make it any sooner."],
    ["golden_apple", "glistering", "chapter_1_salt_and_iron/circuit", "chapter_1_salt_and_iron/steel"])
vault_quest(c, 3, 21, 0, "The Secret Rooms", [
    "Find the woodland mansion and search its ground floor for Mirela's vault: a dark oak trapdoor in the floor of a room near the middle of the house. An evoker and its vindicators wait in the hidden gallery below, so go in wearing diamond."],
    [], ["relic", "map"])
# Evokers opens with the map, not the vault (John's catch): FTB Quests counts a kill only while the quest is open, and
# the mansion's evokers, the vault's own included, are dead by the time its journal is in hand. Below the vault, so the
# line from the map doesn't run through it.
c.q("evokers", 21, 2.5, "Evokers", [
    "Evokers summon rows of fangs from the ground and vexes that fly through walls. Close in fast: an evoker keeps its distance and casts. Every evoker drops a Totem of Undying, which saves you from one death while you hold it. Keep a few."],
    [kill("minecraft:evoker"), item("minecraft:totem_of_undying")], deps=["map"], rewards=[levels(5)], icon="minecraft:totem_of_undying")
# Modular Routers, to feed machines. Optional.
c.q("routers", 3.5, 8.5, "Modular Routers", [
    "A Modular Router does whatever its modules say. A Puller Module takes items out of the inventory in front of it, a Sender Module pushes them into one, and others break and place blocks, vacuum up drops or move fluids. Blank Modules are paper, redstone and gold nuggets; iron, iron bars and a Blank Module make four routers. One puller and one sender keep a factory fed."],
    [item("modularrouters:modular_router"), item("modularrouters:puller_module_1"), item("modularrouters:sender_module_1")], deps=["factory"],
    optional=True, rewards=[levels(1)])
# Mining Gadgets and Additional Enchanted Miner's quarry: digging with power. Optional.
c.q("mining_gadget", 1.75, -1.75, "Mining Gadget", [
    "Mining Gadgets digs with a laser, a whole area at a time, on power. Craft an Empty Upgrade (redstone, lapis, diamonds and a glass pane) into the gadget with diamonds, iron, gold and redstone, and charge it in any charger. A Modification Table takes upgrades in and out: size, range, Fortune or Silk Touch, a magnet, and more."],
    [item("mininggadgets:mininggadget"), item("mininggadgets:modificationtable")], deps=["diamonds"], optional=True, rewards=[levels(2)])
c.q("quarry", 5.25, 3.5, "A Quarry", [
    "Additional Enchanted Miner's Quarry digs out a whole area down to bedrock, on power. Set three Markers (glowstone, lapis and a redstone torch) at the corners of a rectangle and right-click one to join them, then put the Quarry beside it, with a chest and power. Enchant it like a pickaxe, with Efficiency, Fortune or Silk Touch."],
    [item("quarryplus:quarry"), item("quarryplus:marker", 3)], deps=["obsidian"], optional=True, rewards=[levels(3)])
# Farming for Blockheads' Market: emeralds for seeds. Optional.
c.q("market", 7, -1.5, "A Market", [
    "Farming for Blockheads' Market (planks and red wool over logs) sells seeds, saplings and bone meal for an emerald each, the currency villagers pay in: melon seeds for the Locket, pumpkin seeds, every kind of sapling. Its Chicken Nest, Feeding Trough and Fertilized Farmland help a farm along."],
    [item("farmingforblockheads:market")], deps=["trader"], optional=True, rewards=[levels(1)])
c.q("tt_village", 3.5, -1.5, "A Village Somewhere New", [
    "Towns and Towers builds villages where vanilla never puts them, each in its own style: forests, birch woods, beaches, jungles, swamps, badlands, mountain slopes, snowy taigas, even out on the ocean. Rarer still are its towns: Tudor, Swedish, Iberian, Mediterranean, Nilotic, rustic and classic."],
    [structure("#eternalblade:towns_and_towers_villages", "Find a Towns and Towers village")], deps=["village"], optional=True, rewards=[levels(1)],
    icon="minecraft:bell")
c.q("wda", 22.75, 2.5, "When Dungeons Arise", [
    "The mansion was only the start. When Dungeons Arise raises more places like it across the world: illager forts, camps, windmills and galleys, bandit towers and villages, monasteries, mines, a coliseum, a plague asylum, lighthouses, pirate ships at sea and airships in the sky. Each is a dungeon of its own, with loot to match. Find any one of them."],
    [structure("#eternalblade:dungeons_arise", "Find a When Dungeons Arise structure")], deps=["evokers"], optional=True, rewards=[levels(2)],
    icon="minecraft:mossy_stone_bricks")
# Building Gadgets and Charging Gadgets: building with power. Optional.
c.q("gadgets", 1.75, 2, "Building Gadgets", [
    "The Building Gadget places whole rows, walls and floors at once, from blocks in your inventory, on power. Sneak and right-click a block to choose it, then right-click to build; G opens its menu of modes and range, and U undoes the last build. The Exchanging Gadget swaps blocks already placed for the one you've chosen. Each is iron, redstone and lapis, with two diamonds."],
    [item("buildinggadgets2:gadget_building"), item("buildinggadgets2:gadget_exchanging")], deps=["diamonds"], optional=True, rewards=[levels(2)])
c.q("copy_paste", 3.5, 5, "Copy and Paste", [
    "The Copy Paste Gadget copies an area (right-click two corners, then copy) and builds it again elsewhere, from blocks in your inventory: an emerald on either side of the redstone. The Template Manager saves a copy on paper as a Template, to keep or share. The Cut Paste Gadget (shears for the emeralds) lifts a build up and sets it down somewhere else; the Destruction Gadget (ender pearls) clears an area."],
    [item("buildinggadgets2:gadget_copy_paste"), item("buildinggadgets2:template_manager")], deps=["gadgets"], optional=True, rewards=[levels(2)])
ch.append(c)

# ---------------------------------------------------------------- 4. Ember and Steam
# One Nether line across the top, every step on it (John's layout): flint and steel, the portal, the piglins (gold
# armor, with an optional Barterer) and bartering for fire resistance, which everything past the lava waits for; then the
# ruined portal and its Schematic, the quartz and the basalt deltas' magma cream the Core takes, ancient debris to
# netherite, a bastion remnant for the smithing template, netherite armor, and the Ember Core. The Loot Fabricator and
# its totems hang above netherite. One workshop chain underneath, in the order its recipes need: the Electrolytic Core,
# the Separator and its oxygen, the Purification Chamber (with the Advanced Control Circuit over it, whose line runs on up
# to the Core), clumps, the Crusher and ore tripling. After the fortress: blazes, brewing and wither skeletons, and an
# optional Ranged Pump. Also optional: a Fireproof Boat off Into the Nether, a witch village after the Brewing Stand, and
# a Nether Trial after the wither skeletons.
c = chapter(4, "chapter_4_ember_and_steam", "Ember and Steam", "Tobias Krell's vault, sunk in a lava sea below a Nether fortress.", EB + "ember_core")
opening(c, 4, "chapter_3_shrouded_manor/vault", "Tobias Krell", [
    "Tobias worked where the forge was hottest. His vault sits in a lava sea below a Nether fortress.",
    "",
    "His Schematic is in a ruined portal on the Nether side. Wear gold so the piglins leave you alone, and trade with them for fire resistance before you go looking for the fortress."])

# Into the Nether
c.q("flint_steel", 1.75, -3, "Flint and Steel", [
    "Gravel sometimes drops flint instead of itself. An iron ingot and a flint make flint and steel, which lights a Nether portal."],
    [item("minecraft:flint_and_steel")], deps=["journal"], rewards=[levels(1)])
c.q("nether", 3.5, -3, "Into the Nether", [
    "A portal frame is obsidian, four wide and five tall. The corners can be left out, so ten blocks do. Light the inside with flint and steel.",
    "",
    "Ghasts shoot fireballs across the wastes, lava lies everywhere, and a bed explodes if you try to sleep in one. Note your portal's coordinates before you wander off."],
    [dimension("minecraft:the_nether", "Enter the Nether")], deps=["flint_steel", "chapter_3_shrouded_manor/obsidian"], rewards=[levels(2)])

# Piglins
c.q("piglins", 5.25, -3, "Piglins", [
    "Piglins attack anyone who isn't wearing gold. One piece of gold armor is enough, and golden boots take only four ingots.",
    "",
    "Even in gold, don't open chests or break gold blocks near them. The brutes with axes in bastions attack regardless."],
    [item("minecraft:golden_boots")], deps=["nether", "chapter_1_salt_and_iron/gold"], rewards=[levels(1)])
c.q("barter", 7, -3, "Bartering", [
    "Feed the Barterer gold ingots, or throw them to piglins yourself. For each one, the piglin looks the gold over and gives something back: string, leather, quartz, obsidian, soul sand, ender pearls, and about one trade in thirty a Fire Resistance potion, drinkable or splash. Nether gold ore in the wastes drops gold nuggets, nine to an ingot.",
    "",
    "Fire resistance makes fire and lava harmless for three minutes. Bring back a drinkable one, and keep a few: ancient debris, quartz, the basalt deltas and Tobias's ruined portal all lie past the lava."],
    [item("minecraft:potion", title="A Fire Resistance potion", components={"minecraft:potion_contents": {"potion": "minecraft:fire_resistance"}},
          match="fuzzy")],
    deps=["piglins", "barterer"], any_dep=True, rewards=[levels(2)])


# Hostile Neural Networks: totems without the fight
c.q("fabricator", 17.5, -4.5, "Loot Fabricator", [
    "A comparator, two diamonds, a netherite ingot, two gold ingots and an obsidian block. It turns Predictions into the mob's drops, whichever you pick from its list, for 256 FE/t."],
    [item("hostilenetworks:loot_fabricator")], deps=["netherite"], optional=True, rewards=[levels(2)])
c.q("totems", 19.25, -4.5, "Totems on Demand", [
    "An evoker Prediction fabricates into eight Totems of Undying, or sixteen emeralds. Totems don't stack, so that's half the fabricator's output slots: pipe them out. The better the model, the more simulations succeed: about one in twenty at Basic, one in five at Advanced, two in three at Superior, and every time at Self Aware.",
    "",
    "Two ways to raise a model: keep killing evokers with it in your Deep Learner, or let the Simulation Chamber train it. Switch the chamber to Training Mode and each run adds to the model instead of making Predictions. Training only works once the model has reached Basic, the first tier past Faulty: two evoker kills."],
    [item("minecraft:totem_of_undying", 2)], deps=["fabricator", "chapter_3_shrouded_manor/sim_chamber"], optional=True, rewards=[levels(3)])

# Netherite
c.q("debris", 15.75, -3, "Ancient Debris", [
    "Ancient debris hides deep in the Nether, most of it around Y 15, and never touching air, so you have to dig for it. Only a diamond pickaxe breaks it, and explosions don't: a bed set off in a tunnel clears the netherrack around it. Smelt it into netherite scrap."],
    [item("minecraft:netherite_scrap", 4)], deps=["deltas", "chapter_3_shrouded_manor/diamonds"], rewards=[levels(2)], icon="minecraft:ancient_debris")
c.q("netherite", 17.5, -3, "Netherite", [
    "Four netherite scrap and four gold ingots make an ingot.",
    "",
    "Netherite goes into the Loot Fabricator, the Weather Controller, the Advanced Autocrafter, the Advanced Wireless Hub and the Forge's fuel, so it pays to start a stockpile. Netherite gear takes a smithing template from a bastion remnant; once you've been to one, the Exchange sells them too."],
    [item("minecraft:netherite_ingot")], deps=["debris", "chapter_1_salt_and_iron/gold"], rewards=[levels(3)])
c.q("bastion", 19.25, -3, "A Bastion Remnant", [
    "Bastion remnants are the piglins' ruined fortresses of blackstone, out in the wastes, the crimson and warped forests and the soul sand valleys (never the basalt deltas). Piglin brutes guard them with axes and attack even players in gold, and the gold blocks and chests set every piglin on you.",
    "",
    "The treasure room always holds a Netherite Upgrade smithing template, and other chests sometimes do. Seven diamonds and a netherrack around a template make another: netherite armor takes four."],
    [structure("minecraft:bastion_remnant", "Find a bastion remnant"), item("minecraft:netherite_upgrade_smithing_template")],
    deps=["netherite"], rewards=[levels(3)], icon="minecraft:gilded_blackstone")
c.q("netherite_armor", 21, -3, "Netherite Armor", [
    "Netherite armor is made at a smithing table: a Netherite Upgrade template, the diamond piece and a netherite ingot. The enchantments stay on, and netherite doesn't burn in lava.",
    "",
    "A full set takes four templates; the Exchange sells them too. Tobias's vault lies in a lava sea, so go down in it."],
    [item("minecraft:netherite_helmet"), item("minecraft:netherite_chestplate"), item("minecraft:netherite_leggings"), item("minecraft:netherite_boots")],
    deps=["bastion", "chapter_3_shrouded_manor/armor"], rewards=[levels(5)])
c.q("netherite_sword", 21, -4.5, "Netherite Sword", [
    "The same as the armor: a Netherite Upgrade template, the diamond sword and a netherite ingot, at a smithing table. That's a fifth template, so copy another.",
    "",
    "Your diamond tools go to netherite the same way, a template each, and it's worth it: they work faster, don't burn, and Mystical Agriculture's tools are made from netherite ones."],
    [item("minecraft:netherite_sword")], deps=["bastion", "chapter_3_shrouded_manor/diamond_sword"], rewards=[levels(2)])

# The Ember Core: quartz, magma cream and the Schematic
c.q("quartz", 12.25, -3, "Nether Quartz", [
    "Nether quartz ore is everywhere in the wastes, and pays out experience too. The Ember Core takes two, and plenty of machines take more, so mine extra."],
    [item("minecraft:quartz", 8)], deps=["schematic"], rewards=[levels(1)])
# The Energy Meter, optional, below the quartz: its comparator and observer both take nether quartz.
c.q("energy_meter", 12.25, -1.5, "Energy Meter", [
    "Put an Energy Meter in a line of pipes or cables, between a generator and what it powers, and it shows how much power flows through. Iron, redstone, a glass pane, a comparator and an observer make one; the comparator and the observer both take nether quartz. Four meters around an ender pearl make four External Monitors, which show a meter's reading somewhere else."],
    [item("energymeter:meter")], deps=["quartz"], optional=True, rewards=[levels(1)])
c.q("deltas", 14, -3, "Basalt Deltas", [
    "Gray ash, basalt columns, lava pools, and magma cubes that split when you hit them. Magma cubes drop magma cream, and the Ember Core takes two."],
    [biome("minecraft:basalt_deltas", "Visit the basalt deltas"), item("minecraft:magma_cream", 2)], deps=["quartz"], rewards=[levels(2)],
    icon="minecraft:basalt")
c.q("portal", 8.75, -3, "A Ruined Portal", [
    "Tobias hid his Schematic in a ruined portal on the Nether side: a broken obsidian frame, with gold blocks and a chest beside it. About half of them hold it; if yours doesn't, try another."],
    [structure("minecraft:ruined_portal_nether", "Find a ruined portal in the Nether")], deps=["barter"], rewards=[levels(2)],
    icon="minecraft:crying_obsidian")
c.q("schematic", 10.5, -3, "The Ember Core's Schematic", ["Singed at the edges, but whole."],
    [item(EB + "schematic_ember_core")], deps=["portal"], rewards=[levels(3)], shape="diamond")
c.q("circuit", 7, 1, "Advanced Control Circuit", [
    "A Basic Control Circuit between two Infused Alloy, or infuse the basic circuit with 60 redstone. The Ember Core takes one, and the Purification Chamber two."],
    [item("mekanism:advanced_control_circuit", 4)], deps=["journal", "chapter_1_salt_and_iron/circuit", "chapter_2_root_and_rot/alloy"],
    rewards=[levels(2)])

# Mekanism: ore tripling
c.q("purification", 7, 2.5, "Purification Chamber", [
    "Infused Alloy in the corners, an Advanced Control Circuit above and below an Enrichment Chamber, an osmium ingot on either side.",
    "",
    "It works ore with oxygen. Until you have an Electrolytic Separator, flint in its gas slot gives some (the Enrichment Chamber turns gravel into flint)."],
    [item("mekanism:purification_chamber")], deps=["oxygen", "circuit", "chapter_1_salt_and_iron/enrichment"], rewards=[levels(3)])
c.q("clumps", 8.75, 2.5, "Clumps", [
    "A raw ore purifies into two clumps, a block of raw ore into eighteen, and an ore block mined with Silk Touch into three. The Enrichment Chamber alone gets four dust from three raw ore, so this is half as much again."],
    [tag("mekanism:clumps", 8, "Clumps")], deps=["purification"], rewards=[levels(1)], icon="mekanism:clump_iron")
c.q("crusher", 10.5, 2.5, "Crusher", [
    "Redstone in the corners, a Basic Control Circuit above and below a Steel Casing, a lava bucket on either side.",
    "",
    "It grinds clumps into dirty dust, ingots into dust, and almost any plant into Bio Fuel."],
    [item("mekanism:crusher")], deps=["clumps", "chapter_1_salt_and_iron/circuit", "chapter_1_salt_and_iron/steel_casing"], rewards=[levels(2)])
c.q("tripling", 12.25, 2.5, "Ore Tripling", [
    "Crush the clumps into dirty dust, enrich the dirty dust into dust, and smelt it. An ore block mined with Silk Touch ends as three ingots, a raw ore as two.",
    "",
    "Chain the machines through their side-configuration tabs (output toward the next machine, auto-eject on), and ore goes in at one end and dust comes out at the other."],
    [tag("mekanism:dirty_dusts", 8, "Dirty dust")], deps=["crusher"], rewards=[levels(3)], icon="mekanism:dirty_dust_iron")

# Mekanism: splitting water
c.q("electrolytic_core", 1.75, 2.5, "Electrolytic Core", [
    "Five Infused Alloy, two osmium dust, an iron dust and a gold dust. The Enrichment Chamber makes the dusts from ore."],
    [item("mekanism:electrolytic_core")], deps=["journal", "chapter_1_salt_and_iron/enrichment", "chapter_2_root_and_rot/alloy"],
    rewards=[levels(2)])
c.q("separator", 3.5, 2.5, "Electrolytic Separator", [
    "Iron in the corners, redstone above and below the Electrolytic Core, Infused Alloy on either side.",
    "",
    "Powered and fed water (through a pipe, or a bucket in its slot), it splits it into hydrogen and oxygen. Oxygen feeds the Purification Chamber, and hydrogen is a fuel you'll find uses for."],
    [item("mekanism:electrolytic_separator")], deps=["electrolytic_core"], rewards=[levels(2)])
c.q("oxygen", 5.25, 2.5, "Oxygen on Tap", [
    "Pressurized Tubes carry gases: two steel ingots either side of a glass block make eight. Run one from the Separator's oxygen side to the Purification Chamber and it never needs flint again.",
    "",
    "The Separator stops once either tank is full, so send the hydrogen somewhere too, or set that tank to dump with the button beside it."],
    [item("mekanism:basic_pressurized_tube", 8)], deps=["separator", "chapter_1_salt_and_iron/steel"], rewards=[levels(2)])

# Powah: the first generator

relic_quest(c, "ember_core", "Ember Core", 23.25, -3, [
    "The Schematic, two magma cream, two nether quartz, two steel ingots, a lava bucket and an Advanced Control Circuit.",
    "",
    "Fire and lava can't hurt you, lava is as clear as water, and you swim through it as fast as through water."],
    ["netherite_armor", "circuit", "chapter_1_salt_and_iron/steel"])
vault_quest(c, 4, 26, -3, "The Lava Sea", [
    "Find a Nether fortress: dark brick bridges and halls over the lava. In the middle of its first crossing, a ring of red nether brick marks a hole in the floor. Tobias's vault is at the bottom of the lava below it: with the Ember Core on, dive in."],
    [], ["relic"])

# The fortress
c.q("blazes", 28.25, -4.5, "Blazes", [
    "Blazes spawn around the cages in a fortress, hover out of reach and throw fireballs. With the Ember Core on, the fireballs can't hurt you. Snowballs hurt blazes.",
    "",
    "A blaze rod crafts into two blaze powder."],
    [kill("minecraft:blaze"), item("minecraft:blaze_rod", 2)], deps=["vault"], rewards=[levels(3)], icon="minecraft:blaze_rod")
c.q("brewing", 29.75, -4.5, "Brewing Stand", ["A blaze rod over three cobblestone or blackstone. Blaze powder fuels it."],
    [item("minecraft:brewing_stand")], deps=["blazes"], rewards=[levels(1)])
c.q("ghast_tear", 28.25, -6, "Ghast Tears", [
    "Ghasts drift over the Nether's open wastes and soul sand valleys and spit fireballs; hit one back and it bursts on them. Each drops a ghast tear. Kill them over solid ground, or the tear falls into the lava.",
    "",
    "A ghast tear in a brewing stand makes Regeneration, and every End Crystal takes one."],
    [item("minecraft:ghast_tear", 2)], deps=["vault"], rewards=[levels(2)])
c.q("wart", 28.25, -3, "Nether Wart", [
    "Nether wart grows on soul sand in the fortress's stairwell gardens. Plant it on soul sand anywhere, even at home."],
    [item("minecraft:nether_wart", 4)], deps=["vault"], rewards=[levels(1)])
c.q("potions", 31.25, -3.75, "Potions", [
    "Water bottles and nether wart brew into Awkward Potions, the base of almost every potion. Add blaze powder for Strength, a glistering melon slice for Healing, a golden carrot for Night Vision.",
    "",
    "Redstone makes a potion last longer, glowstone makes it stronger, and gunpowder turns it into a splash potion."],
    [item("minecraft:potion", 3, title="Potions of Strength", components={"minecraft:potion_contents": {"potion": "minecraft:strength"}}, match="fuzzy")],
    deps=["brewing", "wart"], rewards=[levels(2)])
c.q("blaze_farm", 29.75, -6, "Blaze Farm", [
    "Every Eye of Ender takes blaze powder, and so does every brew. A farm around a fortress spawner keeps it coming, and so does a blaze data model in a Simulation Chamber."],
    [item("minecraft:blaze_rod", 32)], deps=["blazes"], optional=True, rewards=[levels(5)])
c.q("skulls", 28.25, -1.5, "Wither Skeletons", [
    "Wither skeletons patrol the fortress, and their hits wither you. Here every one drops a Wither Skull Fragment, and nine fragments make a skull. Skeletons that spawn anywhere in the Nether become wither skeletons, bows and all, so soul sand valleys are full of them.",
    "",
    "Three skulls and four soul sand summon the Wither. Save them for when you're ready for that fight."],
    [kill("minecraft:wither_skeleton"), item("minecraft:wither_skeleton_skull")], deps=["vault"], rewards=[levels(3)],
    icon="minecraft:wither_skeleton_skull")
c.q("red_canister", 29.75, -1.5, "Heart Canisters", [
    "Baubley Heart Canisters add hearts that stay. Hostile mobs sometimes drop a Miniature Red Heart, and wither skeletons drop Wither Bones.",
    "",
    "A Canister is four iron around a bone. A Red Heart Canister is a canister, a red heart, a Relic Apple (an apple, two diamonds and two emeralds) and a wither bone.",
    "",
    "Wear a Heart Amulet (string, glass and a heart) in its own Curios slot, right-click it, and put the canisters inside. Each one adds health. Bosses, dragons and the Warden drop the hearts for the other colors, later on."],
    [item("bhc:heart_amulet"), item("bhc:red_heart_canister")], deps=["skulls"], optional=True, rewards=[levels(3)])
# Integrated Dynamics: a logic network, which Integrated Tunnels' parts can also move things through. Optional.
# Storage and bartering: Easy Piglins and DimStorage. Optional.
c.q("witch_village", 31.25, -5.75, "A Witch Village", [
    "Villages&Pillages builds a village of witches in swamps and mangrove swamps, with witches all around it. They throw harmful potions, so bring milk to drink them off; they drop what the Brewing Stand needs, glowstone, redstone, sugar, spider eyes and gunpowder, and now and then a potion of their own."],
    [structure("villagesandpillages:village_witch", "Find a witch village")], deps=["brewing"], optional=True, rewards=[levels(2)],
    icon="minecraft:cauldron")
c.q("lava_boat", 3.5, -1.5, "A Boat for the Lava", [
    "Fireproof Boats makes boats of crimson and warped planks that float on lava as well as water, and don't burn: the quick way across a lava sea before the Ember Core lets you swim it."],
    [from_items(["fireproofboats:crimson_boat", "fireproofboats:warped_boat", "fireproofboats:crimson_chest_boat", "fireproofboats:warped_chest_boat"],
                title="A crimson or warped boat")], deps=["nether"], optional=True, rewards=[levels(1)], icon="fireproofboats:crimson_boat")
c.q("nether_trial", 29.75, 0, "A Nether Trial", [
    "Nether Trials & Chambers buries trial chambers in the Nether: halls of trial spawners that call up armored skeletons and wither skeletons, blazes, magma cubes, breezes and cave spiders in waves, and vaults that open with a trial key, or an ominous one for the ominous trials. Everything you learned in the overworld's chambers holds."],
    [structure("hellish_trials:nether_trial", "Find a Nether trial")], deps=["skulls"], optional=True, rewards=[levels(2)],
    icon="minecraft:trial_spawner")
c.q("barterer", 5.25, -4.5, "A Barterer", [
    "Easy Piglins does for piglins what Easy Villagers does for villagers. Sneak and right-click a calm piglin to pick it up: in gold you're no threat to it, though one that's busy looking over gold won't come. Put it in a Barterer (glass panes around a gold block, over iron ingots and nether bricks), feed it gold ingots, and it barters on its own and fills the output slots with what it gets. Take it home, and you need never stand among piglins throwing gold again."],
    [item("easy_piglins:piglin"), item("easy_piglins:barterer")], deps=["piglins"], optional=True, rewards=[levels(2)])
# Small utilities: Item Collectors and Ranged Pumps. Optional.
c.q("pump", 28.25, 0, "A Ranged Pump", [
    "A Ranged Pump drains a lake, a sea or a lava sea for you. Working outward from itself in widening squares, out to 64 blocks, it takes every source block of water or lava below it, down to the bottom of the world, and leaves stone in its place. What it drains goes into a tank or pipe beside it; once its own tank is full, it passes over what it can't hold. It runs on power, 100 FE a block.",
    "",
    "Obsidian, two iron pickaxes, a diamond block, and a bucket each of water and lava."],
    [item("rangedpumps:pump")], deps=["vault"], optional=True, rewards=[levels(2)])
ch.append(c)

# ---------------------------------------------------------------- 5. The Wyrm's Hoard
# One main line, left to right: gear up first (prosperity and inferium metal into the Inferium armor, then the diamond
# jetpack), then the trial chambers' breeze rod, eyes of ender, the stronghold, the dragon, the outer islands, the
# Schematic, shulker shells and the elytra, into the Gyroscope, the roost and Ice and Fire's dragons. Side quests sit above
# it. Under it: the bigger essence farm that feeds the inferium metal, with the Harvester, AE2's Growth Accelerators and
# planters off it; then Mekanism's Elite Control Circuit and Powah's lane to energized steel, the Gyroscope's other two
# ingredients, whose long lines run up to it.
c = chapter(5, "chapter_5_wyrms_hoard", "The Wyrm's Hoard", "Sefa Lind's vault, in a dragon's roost: only flight reaches it.", EB + "skyward_gyroscope")
opening(c, 5, "chapter_4_ember_and_steam/vault", "Sefa Lind", [
    "Sefa hid her vault in a dragon's roost, where wing buffets and long falls kill anyone who can't fly.",
    "",
    "Her Schematic is somewhere in the End cities, past the Ender Dragon. The Skyward Gyroscope she designed gives true flight."])

# The End
c.q("eyes", 12.25, 0, "Eyes of Ender", [
    "An ender pearl and blaze powder make an Eye of Ender. Throw one and it flies a few blocks toward the nearest stronghold, then drops back to you, or shatters, about one time in five. The End portal holds twelve, and usually has a few already."],
    [item("minecraft:ender_eye", 12)], deps=["breeze", "chapter_3_shrouded_manor/pearls", "chapter_4_ember_and_steam/blazes"], rewards=[levels(2)])
c.q("stronghold", 14, 0, "The Stronghold", [
    "Follow the eyes until one sinks into the ground, then dig. A stronghold is a maze of stone-brick corridors, cells and libraries, with silverfish in the walls. The portal room has a pool of lava under the frame and a silverfish spawner on the stairs."],
    [structure("minecraft:stronghold", "Find a stronghold")], deps=["eyes"], rewards=[levels(2)], icon="minecraft:end_portal_frame")
c.q("end", 15.75, 0, "The End", [
    "Fill the empty frames with eyes and the portal opens. The only ways home are beating the dragon or dying, so go in ready: your Inferium armor, a fully charged jetpack, food, a bow and plenty of arrows.",
    "",
    "Endermen are everywhere. A carved pumpkin on your head lets you look at them safely."],
    [dimension("minecraft:the_end", "Enter the End")], deps=["stronghold"], rewards=[levels(3)], icon="minecraft:end_stone")
c.q("dragon", 17.5, 0, "The Ender Dragon", [
    "The dragon heals from the End crystals on top of the obsidian towers, so shoot those out first. Two sit in iron cages; fly up and break them. When it perches on the portal in the middle, hit it hard, and stay out of its purple breath.",
    "",
    "Beds explode in the End too, and the dragon takes the blast."],
    [kill("minecraft:ender_dragon")], deps=["end"], rewards=[levels(10)], icon="minecraft:dragon_head")
c.q("breath", 19.25, -1.75, "Dragon's Breath", [
    "Hold an empty bottle in the purple cloud the dragon breathes while it perches. Dragon's breath turns splash potions into lingering ones."],
    [item("minecraft:dragon_breath", 3)], deps=["dragon"], optional=True, rewards=[levels(1)])
c.q("yellow_canister", 17.5, -1.75, "Yellow Heart Canister", [
    "Bosses drop a Miniature Yellow Heart, and the Ender Dragon is a boss. A Yellow Heart Canister is the red canister, a yellow heart and an enchanted golden apple; the Exchange sells the apple now.",
    "",
    "The dragon drops a green heart too. Keep it: another canister takes one later."],
    [item("bhc:yellow_heart_canister")], deps=["dragon", "chapter_4_ember_and_steam/red_canister"], optional=True, rewards=[levels(3)])
c.q("end_egg", 17.5, 1.75, "The Dragon Egg", [
    "The egg sits on top of the exit portal, and teleports away when you hit it. Push it with a piston, or break the block under it so it falls onto a torch, and it drops as an item.",
    "",
    "With More Dragon Eggs, every dragon leaves an egg, not just the first: four End crystals on the edges of the exit portal call another dragon."],
    [item("minecraft:dragon_egg")], deps=["dragon"], optional=True, rewards=[levels(3)])
c.q("end_crystal", 19.25, 1.75, "End Crystals", [
    "Seven glass around an Eye of Ender, with a ghast tear below. Set four on the edges of the exit portal, one on each side, and the dragon comes back to fight again; with More Dragon Eggs, every one leaves an egg.",
    "",
    "Make a few more than you need. They go into bigger things later."],
    [item("minecraft:end_crystal", 4)], deps=["dragon", "chapter_4_ember_and_steam/ghast_tear"], rewards=[levels(2)])
c.q("trophy", 19.25, -3.25, "A Trophy", [
    "Jonn's Trophies: now and then a mob drops a small figure of itself on a pedestal, to set on a shelf. The Ender Dragon always drops its own."],
    [item("trophymanager:trophy")], deps=["dragon"], optional=True, rewards=[levels(1)])
c.q("outer", 19.25, 0, "The Outer Islands", [
    "When the dragon dies, a gateway opens at the edge of the main island. Throw an ender pearl into it and you come out about a thousand blocks away, among the outer islands. End cities stand in the highlands.",
    "",
    "Nullscape has made the outer End stranger than it used to be: crystal peaks, shadowlands and void barrens, with long gaps between the islands. Your jetpack crosses them; keep it charged, and carry blocks in case it runs dry."],
    [biome("minecraft:end_highlands", "Reach the End highlands")], deps=["dragon"], rewards=[levels(2)], icon="minecraft:chorus_flower")
c.q("city", 21, 0, "End Cities", ["Purple towers out on the islands, guarded by shulkers. Some have a ship floating beside them."],
    [structure("minecraft:end_city", "Find an End city")], deps=["outer"], rewards=[levels(3)], icon="minecraft:purpur_block")
c.q("elytra", 26.25, 0, "Elytra", [
    "Every End ship carries a pair, in an item frame at its stern. Wear them in the chest slot and press jump while falling to glide. Phantom membranes mend them at an anvil."],
    [item("minecraft:elytra")], deps=["shulkers"], rewards=[levels(3)])
c.q("schematic", 22.75, 0, "The Gyroscope's Schematic", [
    "Sefa left it in an End city. About one treasure chest in four holds it, so search the towers and the ships until it turns up."],
    [item(EB + "schematic_gyroscope")], deps=["city"], rewards=[levels(3)], shape="diamond")
c.q("shulkers", 24.5, 0, "Shulker Shells", [
    "Shulkers hide in purpur shells on the towers and fire homing bullets that make you float. Fight them where a fall won't kill you, and drink milk to come down. Each drops its shell half the time; the Gyroscope takes two."],
    [item("minecraft:shulker_shell", 2)], deps=["schematic"], rewards=[levels(2)])
c.q("fireworks", 26.25, -1.75, "Firework Rockets", [
    "A paper and a gunpowder make three rockets. Use one while gliding for a burst of speed; up to three gunpowder makes each burst last longer."],
    [item("minecraft:firework_rocket", 16)], deps=["elytra"], rewards=[levels(1)])
c.q("shulker_box", 24.5, -1.75, "Shulker Box", ["Two shells around a chest: a chest that keeps what's in it when you break it and carry it off. Dye it any color."],
    [item("minecraft:shulker_box")], deps=["shulkers"], optional=True, rewards=[levels(1)])

# Trial chambers
c.q("trial", 8.75, 0, "Trial Chambers", [
    "Copper and tuff halls deep underground, usually between Y -40 and -20. A Trial Explorer map from a journeyman cartographer leads to one. Their spawners release a wave of mobs for every player nearby, and pay out when the wave is beaten."],
    [structure("minecraft:trial_chambers", "Find trial chambers")], deps=["diamond_jetpack"], rewards=[levels(2)], icon="minecraft:trial_spawner")
c.q("breeze", 10.5, 0, "Breezes", [
    "Breezes hop around, shrug off arrows, and fire gusts that knock you back, so close in with a sword. Each drops a breeze rod or two. The Gyroscope takes one, and a rod crafts into four wind charges, which launch you up when thrown at your feet."],
    [kill("minecraft:breeze"), item("minecraft:breeze_rod", 2)], deps=["trial"], rewards=[levels(3)], icon="minecraft:breeze_rod")
c.q("keys", 8.75, -1.75, "Trial Keys", [
    "A beaten trial spawner drops trial keys. Each opens one of the chambers' vaults once, for diamonds, emeralds, enchanted gear, golden apples, even a trident."],
    [item("minecraft:trial_key")], deps=["trial"], optional=True, rewards=[levels(2)])
c.q("mace", 10.5, -1.75, "The Mace", [
    "A Heavy Core and a breeze rod. The farther you fall before you hit, the harder it lands, and the hit cancels the fall.",
    "",
    "Heavy Cores come from ominous vaults. Drink an Ominous Bottle before you go into the chambers and the spawners turn ominous and drop ominous keys. Once you've made a mace, the Exchange sells cores too."],
    [item("minecraft:mace")], deps=["breeze"], optional=True, rewards=[levels(3)])

c.q("enriched", 1.75, 6.25, "Enriched Diamond", [
    "Diamonds don't go into the infuser as they are. Enrich one in the Enrichment Chamber: an Enriched Diamond is worth 80 diamond in the infuser."],
    [item("mekanism:enriched_diamond")], deps=["journal", "chapter_1_salt_and_iron/enrichment", "chapter_3_shrouded_manor/diamonds"], rewards=[levels(1)])
c.q("reinforced", 3.5, 6.25, "Reinforced Alloy", ["Infused Alloy soaked in 20 diamond becomes Reinforced Alloy."],
    [item("mekanism:alloy_reinforced", 2)], deps=["enriched", "chapter_2_root_and_rot/alloy"], rewards=[levels(2)])
c.q("circuit", 5.25, 6.25, "Elite Control Circuit", ["An Advanced Control Circuit between two Reinforced Alloy, or infuse it with 120 diamond."],
    [item("mekanism:elite_control_circuit", 2)], deps=["reinforced", "chapter_4_ember_and_steam/circuit"], rewards=[levels(2)])

# Powah: energizing
# Powah: its first generator, then energizing.
c.q("paste", 0, 7.75, "Dielectric Paste", [
    "Powah's machines start from dielectric paste: three coal or charcoal, two clay balls and a lava bucket make 24. Once you have blaze powder, two coal, a clay ball and a blaze powder make 16."],
    [item("powah:dielectric_paste", 24)], deps=["journal"], rewards=[levels(1)])
c.q("rods", 1.75, 7.75, "Dielectric Rods", [
    "Three iron bars down the middle and six paste either side make eight rods. Craft a rod on its own to turn it on its side, and back again: casings take both kinds."],
    [item("powah:dielectric_rod", 4)], deps=["paste"], rewards=[levels(1)])
c.q("casing", 3.5, 7.75, "Dielectric Casing", [
    "Two rods, two horizontal rods and four iron ingots. Every Powah machine is built around one."],
    [item("powah:dielectric_casing", 2)], deps=["rods"], rewards=[levels(1)])
c.q("capacitors", 1.75, 9.25, "Capacitors", [
    "Four iron ingots, two paste and a block of redstone make a Basic Capacitor. Craft it on its own to split it into two Tiny Capacitors, which the starter machines take."],
    [item("powah:capacitor_basic_tiny", 6)], deps=["paste"], rewards=[levels(1)])
c.q("generator", 3.5, 9.25, "Furnator", [
    "Two Tiny Capacitors, a casing, a furnace and five paste make a starter Furnator. It burns anything that burns for 20 FE/t. An Energy Cell (four Tiny Capacitors, a casing and four iron ingots) stores what it makes.",
    "",
    "Powah's cables carry it (six horizontal rods, two iron nuggets and a Tiny Capacitor make twelve), and so do Mekanism's Universal Cables."],
    [item("powah:furnator_starter"), item("powah:energy_cell_starter")], deps=["capacitors", "casing"], rewards=[levels(2)])
c.q("orb", 5.25, 7.75, "Energizing Orb", [
    "Three glass across the top, glass either side of a dielectric casing, three horizontal dielectric rods along the bottom.",
    "",
    "Put the ingredients of a recipe into the orb and Energizing Rods pour power into them until they become something new."],
    [item("powah:energizing_orb")], deps=["casing"], rewards=[levels(2)])
c.q("energizing_rods", 7, 7.75, "Energizing Rods", [
    "Two Tiny Capacitors, a casing, a dielectric rod and a nether quartz. Set rods within four blocks of the orb and power them by cable; each starter rod passes on 100 FE/t."],
    [item("powah:energizing_rod_starter", 2)], deps=["orb", "chapter_4_ember_and_steam/quartz"], rewards=[levels(2)])
c.q("energized", 8.75, 7.75, "Energized Steel", [
    "An iron ingot and a gold ingot in the orb become two energized steel, for 10,000 FE. The Gyroscope takes two, and Powah's hardened tier many more."],
    [item("powah:steel_energized", 4)], deps=["energizing_rods"], rewards=[levels(2)])
c.q("hardened", 10.5, 9.25, "Hardened Capacitors", [
    "Craft two Basic Capacitors together into a Large one, then set it among four energized steel and four dielectric paste."],
    [item("powah:capacitor_hardened", 2)], deps=["energized"], rewards=[levels(2)])
c.q("furnator", 12.25, 10.75, "A Stronger Furnator", [
    "Two Basic Capacitors, a casing, five iron ingots and your starter Furnator make a Basic Furnator: 80 FE/t. Two Hardened Capacitors, a casing, five energized steel and the Basic Furnator make a Hardened one: 200 FE/t.",
    "",
    "Every Powah machine climbs the tiers the same way."],
    [item("powah:furnator_basic"), item("powah:furnator_hardened")], deps=["hardened", "generator"], rewards=[levels(3)])

# Mystical Agriculture: the Inferium armor. Its start (the ores, inferium seeds and the first farm) is in chapter 2.
c.q("prosperity", 1.75, 0, "Prosperity Metal", [
    "Four Prosperity Shards around an iron ingot make a Prosperity Ingot; around a diamond, a Prosperity Gemstone. Every tier of Mystical Agriculture's armor is made from them, and a set takes eight of each."],
    [item("mysticalagriculture:prosperity_ingot", 8), item("mysticalagriculture:prosperity_gemstone", 8)], deps=["journal", "chapter_2_root_and_rot/ma_ores"], rewards=[levels(2)])
c.q("farm", 3.5, 1.75, "A Bigger Essence Farm", [
    "Time to grow the essence farm you started in the Undergarden chapter. The armor takes 32 essence, and every tier after it takes four times as much of the tier below.",
    "",
    "The machines below make it bigger and faster: a Harvester Pylon to harvest it, Growth Accelerators to speed it up, and planters to grow a crop in a box."],
    [item("mysticalagriculture:inferium_essence", 256)], deps=["prosperity", "chapter_2_root_and_rot/farm"], rewards=[levels(2)], icon="mysticalagriculture:inferium_farmland")
c.q("harvester", 5.25, 1.75, "Harvester Pylon", [
    "Three quartz slabs, iron bars either side of a hay bale, and three polished blackstone. Set it in the farm's water block, or level with the crops: it harvests ripe crops from 3 by 3 up to 9 by 9 around it into a chest above it, for 5 FE a crop."],
    [item("pylons:harvester_pylon")], deps=["farm"], optional=True, rewards=[levels(2)])
# Applied Energistics 2, for its Growth Accelerators: they make the essence farm grow faster.
c.q("ae_charger", 5.25, 3.25, "The Charger", [
    "Applied Energistics 2 is in the pack for its Growth Accelerators, which make crops grow faster, Mystical Agriculture's too. They start with a Charger: iron ingots around a copper ingot, in a C. Give it power and put in a compass: it becomes a Meteorite Compass, pointing to the nearest meteorite."],
    [item("ae2:charger"), item("ae2:meteorite_compass")], deps=["farm"], rewards=[levels(1)])
c.q("ae_certus", 7, 3.25, "Certus Quartz", [
    "Meteorites fell long ago: craters of Sky Stone, and at their heart, Certus Quartz growing on budding blocks. Break the fully grown clusters for Certus Quartz Crystals."],
    [item("ae2:certus_quartz_crystal", 16)], deps=["ae_charger"], rewards=[levels(2)])
c.q("ae_fluix", 8.75, 3.25, "Fluix", [
    "The Charger charges Certus Quartz too. Drop a Charged Certus Quartz Crystal, a redstone dust and a nether quartz into water together, and they make two Fluix Crystals."],
    [item("ae2:fluix_crystal", 16)], deps=["ae_certus"], rewards=[levels(2)])
c.q("ae_accelerator", 10.5, 3.25, "Growth Accelerators", [
    "Iron ingots, Quartz Glass, Fluix Glass Cable and a Fluix Block. Powered, a Growth Accelerator makes the crops and saplings beside it grow much faster, Mystical Agriculture's crops included, and certus quartz too. The next quest lays out a whole farm around them."],
    [item("ae2:growth_accelerator", 4)], deps=["ae_fluix"], rewards=[levels(3)])
# John's farm: a 9 by 9 square, the Harvester Pylon in water in the middle, forty accelerators on cables in a checkerboard
# between forty crops, and a cave under it for the cabling. First John's screenshot of the one he built, then
# farm_art.py's drawing from above and from the side.
c.q("accelerated_farm", 12.25, 1.75, "An Accelerated Farm", [
    picture("accelerated_farm_built"),
    "",
    picture("accelerated_farm"),
    "",
    "The fastest essence farm fits in a 9 by 9 square of dirt, with a Harvester Pylon in the middle and forty Growth Accelerators around it. Build it like this:",
    "",
    "1. Dig a hole in the middle, fill it with water, and set the Harvester Pylon in the water. A pylon standing in water harvests the layer above it: put a chest on top for the crops, and set its range to 9 by 9 in its screen.",
    "2. Dig out the four blocks at the pylon's corners, then every other block across the square, like a checkerboard: forty holes, with dirt between them.",
    "3. Lay a Mekanism cable in each hole. Then till the dirt and plant your seeds: the pylon's water keeps the whole square wet.",
    "4. Set a Growth Accelerator on every cable, clicking the top of the cable. An accelerator only takes power through its top and bottom, so one set on from the side gets none.",
    "5. From outside the square, dig down and open a cave three blocks tall under it. Along its ceiling, join every cable together and to the pylon (a whole 9 by 9 layer of cable is simplest), and run power into it.",
    "",
    "Every crop then grows beside up to four accelerators, and the pylon gathers them all, for 5 FE a crop."],
    [item("ae2:growth_accelerator", 40)], deps=["harvester", "ae_accelerator"], optional=True, rewards=[levels(3)], icon="ae2:growth_accelerator")
c.q("inferium_metal", 3.5, 0, "Inferium Metal", [
    "A Prosperity Ingot and two Inferium Essence make an Inferium Ingot; a Prosperity Gemstone and two essence, an Inferium Gemstone."],
    [item("mysticalagriculture:inferium_ingot", 8), item("mysticalagriculture:inferium_gemstone", 8)], deps=["prosperity", "farm"], rewards=[levels(2)])
c.q("inferium_armor", 5.25, 0, "Inferium Armor", [
    "Wear it into the End. An Inferium Ingot either side of the netherite piece, an Inferium Gemstone above and below it. The enchantments come along.",
    "",
    "From here the armor climbs Mystical Agriculture's tiers, Prudentium, Tertium, Imperium and Supremium, each made from the one before and better essence."],
    [item("mysticalagriculture:inferium_helmet"), item("mysticalagriculture:inferium_chestplate"), item("mysticalagriculture:inferium_leggings"),
     item("mysticalagriculture:inferium_boots")], deps=["inferium_metal", "chapter_4_ember_and_steam/netherite_armor"], rewards=[levels(5)])
c.q("inferium_sword", 5.25, -1.75, "Inferium Sword", [
    "An Inferium Ingot either side of the netherite sword, an Inferium Gemstone above and below it. Mystical Agriculture's swords climb its tiers from here, like the armor."],
    [item("mysticalagriculture:inferium_sword")], deps=["inferium_metal", "chapter_4_ember_and_steam/netherite_sword"], rewards=[levels(2)])
c.q("inferium_tools", 3.5, -1.75, "Inferium Tools", [
    "The same recipe round a netherite pickaxe, axe, shovel, hoe or spear makes its Inferium version, faster and tougher, and the enchantments come along. Mystical Agriculture's tools also take augments, and it has a sickle and a scythe that harvest a whole patch of crops at once: there's no netherite one, so the Inferium sickle and scythe take Mystical Agriculture's diamond one and a netherite ingot."],
    [item("mysticalagriculture:inferium_pickaxe")], deps=["inferium_metal", "chapter_4_ember_and_steam/netherite_sword"], optional=True, rewards=[levels(2)])
c.q("inferium_bow", 5.25, -3.25, "Inferium Bow", [
    "The same recipe round a bow: it draws faster, and its arrows hit harder. A crossbow goes up the same way.",
    "",
    "The End crystals sit on top of tall towers. A good bow saves the climb."],
    [item("mysticalagriculture:inferium_bow")], deps=["inferium_metal"], optional=True, rewards=[levels(2)])

relic_quest(c, "skyward_gyroscope", "Skyward Gyroscope", 28.5, 0.5, [
    "The Schematic, an elytra, a diamond jetpack, two shulker shells, a breeze rod, two energized steel and an Elite Control Circuit.",
    "",
    "Creative flight, and you mine as fast in the air as on the ground. No fall damage, and nothing knocks you back."],
    ["elytra", "circuit", "energized"])
vault_quest(c, 5, 31.25, 0, "The Roost", [
    "Find a dragon's roost (fire, ice or lightning). Sefa's vault is on an island floating high above it, scorched, frozen or crackled like the land below, and the only way up is through the dragon's air."],
    [], ["relic"])

# Ice and Fire's dragons
c.q("slayer", 33.5, 0, "Dragon Slayer", [
    "Every roost has its dragon. With the Gyroscope you can fight it in the air. Its body stays where it falls: right-click it to strip it for scales, bones and its heart, and use an empty bottle on it for blood. A female drops an egg."],
    [tag("iceandfire:dragon_hearts", 1, "A dragon heart")], deps=["vault"], optional=True, rewards=[levels(10)], icon="iceandfire:fire_dragon_heart")
c.q("hatch", 35.25, 0, "A Dragon of Your Own", [
    "Set the egg in an open flame if it's a fire dragon's, underwater if it's an ice dragon's, or out in the rain if it's a lightning dragon's, and wait a long time. The hatchling bonds with the nearest player. Feed it meat and it grows."],
    [check("My dragon has hatched")], deps=["slayer"], optional=True, rewards=[levels(5)], icon="iceandfire:dragonegg_red")
# The forge's shape and its firing are Ice and Fire CE's (DragonForgeBlockEntity.assembled, DragonForgeInputBlockEntity).
c.q("forge", 37, 0, "Dragonforge", [
    "A dragonforge is a 3 by 3 by 3 block: Dragonforge Bricks, with a Dragon Bone Block at each corner of its top and bottom, a Dragonforge Core in the middle, and an Aperture in one side. All but the bone blocks are made from your dragon's element, fire, ice or lightning, and must all match.",
    "",
    "The parts:",
    "- Scale blocks: nine of your dragon's scales each.",
    "- Dragonforge Bricks: five scale blocks and four stone bricks make four. The forge takes 29 in all (17 to build it, 8 for the Core and 4 for the Aperture): eight crafts, which is forty scale blocks, or 360 scales.",
    "- Dragon Bone Blocks: nine dragon bones each, and eight of them.",
    "- The Dragonforge Core: eight bricks around the dragon's heart.",
    "- The Aperture: four bricks in the corners and four iron ingots between them, with the middle empty.",
    "",
    "Build it a layer at a time:",
    "- Bottom: a bone block in each corner, bricks on the four sides and in the middle.",
    "- Middle: bricks in the corners, the Core in the middle, bricks on three sides and the Aperture on the fourth.",
    "- Top: the same as the bottom.",
    "",
    "Firing it: a dragon breathes into the Aperture by itself once it's out of the hatchling stage (25 days old), tame, awake, of the forge's element, within 50 blocks, and able to see the Aperture with nothing in the way. Keep it sitting nearby facing that side, right-click the Core and put in what you want made."],
    [check("My dragonforge is built")], deps=["hatch"], optional=True, rewards=[levels(5)], icon="iceandfire:dragonforge_fire_brick")
c.q("dragonsteel", 38.75, 0, "Dragonsteel", [
    "In the forge, dragon scales and a glass bottle make dragon blood, and dragon blood and an iron ingot make dragonsteel, the best gear Ice and Fire has. A bottle of blood takes under four seconds of your dragon's breath and an ingot five; while the dragon pauses, the forge slowly loses what it had done."],
    [tag("iceandfire:dragon_steels", 1, "Any dragonsteel ingot")], deps=["forge"], optional=True, rewards=[levels(5)], icon="iceandfire:dragonsteel_fire_ingot")
c.q("shulker_farm", 26.25, -3.25, "Shulker Farm", [
    "Every shulker box takes two shells, and an End city has only a few shulkers. A farm, or a Shulker data model in a Simulation Chamber, keeps them coming."],
    [item("minecraft:shulker_shell", 32)], deps=["shulkers"], optional=True, rewards=[levels(5)])
# Iron Jetpacks: the diamond jetpack, for the End's long drops, which the Gyroscope is built around too.
c.q("diamond_jetpack", 7, 0, "A Diamond Jetpack", [
    "Before the End, build a diamond jetpack. The End is islands over the void, and a jetpack gets you back up when you fall. It goes on from your iron jetpack: each better jetpack is the one before in the middle, with its own capacitor and two thrusters made from the next material: gold or steel, then diamond. Gold parts take Advanced Coils, of gold ingots, and diamond parts Elite Coils, of diamonds.",
    "",
    "A diamond jetpack holds 30 million FE, about 40 minutes of steady thrust, and climbs three times as fast as a copper one. Emerald, with emerald coils, is the last. The Gyroscope is built around a diamond one, too."],
    [item("ironjetpacks:jetpack", title="A diamond jetpack", components={"ironjetpacks:jetpack_id": "ironjetpacks:diamond"}, match="fuzzy")],
    deps=["inferium_armor", "chapter_2_root_and_rot/iron_jetpack"], rewards=[levels(2)])
# Agritech: Evolved's planters, for growing one crop at a time without a farm. Optional.
c.q("planter", 5.25, 4.75, "A Planter", [
    "Agritech: Evolved's Planter grows a crop in a box: planks round a hopper. Put in soil and a seed, Mystical Agriculture's included, and it grows and harvests into its own slots, ready to pipe out.",
    "",
    "Better soil grows it faster. Inferium Farmland (an essence and farmland) beats plain farmland, and every tier of essence farmland after it is faster again. An essence seed needs farmland of its own tier or better. Agritech's own Mulch and Infused Farmland are quick too, and a Cloche on top speeds up any soil.",
    "",
    "An Advanced Planter (four Growth Accelerators and three iron blocks around a planter) runs on power, at twice the speed, and takes two modules for more speed or a bigger harvest."],
    [tag("agritechevolved:basic_planter_items", 1, "Any planter")], deps=["farm"], optional=True, rewards=[levels(1)], icon="agritechevolved:basic_planter")
ch.append(c)

# Oren's fuel program: the disk the Factory Manager quest (chapter 6) gives. Super Factory Manager keeps a disk's program
# as text in its sfm:program component. Its labels and steps follow the chapter's fuel quests.
FISSILE_PROGRAM = (
    'NAME "Fissile Fuel"\n'
    '\n'
    "-- Oren Vask's fuel line. Hold the Label Gun's pull key and click this\n"
    '-- Factory Manager to load these names, then click each block with its own.\n'
    "--   water              Water Tanks (Super Factory Manager's), each beside two water sources\n"
    '--   power              an Energy Cube or Energy Cell: the program shares its power out to every machine\n'
    '--   supplies_sulfur    a chest of sulfur dust\n'
    '--   supplies_fluorite  a chest of fluorite\n'
    '--   supplies_uranium   a chest of uranium ingots (yellowcake works too)\n'
    '--   separator          Electrolytic Separator\n'
    '--   vapor              Rotary Condensentrator, set to decondense\n'
    '--   sulfur             Chemical Oxidizer: sulfur dust into sulfur dioxide\n'
    '--   trioxide           Chemical Infuser: sulfur dioxide and oxygen\n'
    '--   acid               Chemical Infuser: sulfur trioxide and water vapor\n'
    '--   dissolver          Chemical Dissolution Chamber\n'
    '--   enrichment         Enrichment Chamber: uranium ingots into yellowcake\n'
    '--   uranium            Chemical Oxidizer: yellowcake into uranium oxide\n'
    '--   hexafluoride       Chemical Infuser: uranium oxide and hydrofluoric acid\n'
    '--   centrifuge         Isotopic Centrifuge\n'
    '--   fuel               a chemical tank for the fissile fuel\n'
    "--   hydrogen           a chemical tank for the separator's spare hydrogen\n"
    "-- The three supplies chests are kept apart, so a full one (say, a farm's crops landing in it) never keeps the others out.\n"
    "-- Every block is reached on every side, so the machines' own side settings can stay as they are.\n"
    '\n'
    '-- power, every tick, from the power block to every machine\n'
    'EVERY TICK DO\n'
    '    INPUT fe:: FROM power EACH SIDE\n'
    '    OUTPUT fe:: TO separator, vapor, sulfur, trioxide, acid, dissolver, enrichment, uranium, hexafluoride, centrifuge EACH SIDE\n'
    'END\n'
    '\n'
    'EVERY 20 TICKS DO\n'
    '    -- water, for the separator and the condensentrator\n'
    '    INPUT fluid::water FROM water EACH SIDE\n'
    '    OUTPUT fluid::water TO separator, vapor EACH SIDE\n'
    '\n'
    '    -- the separator: oxygen for the trioxide, hydrogen to its tank\n'
    '    INPUT chemical:mekanism:oxygen FROM separator EACH SIDE\n'
    '    OUTPUT chemical:mekanism:oxygen TO trioxide EACH SIDE\n'
    '    INPUT chemical:mekanism:hydrogen FROM separator EACH SIDE\n'
    '    OUTPUT chemical:mekanism:hydrogen TO hydrogen EACH SIDE\n'
    '\n'
    '    -- sulfur dust into sulfur dioxide, then sulfur trioxide\n'
    '    INPUT dust_sulfur FROM supplies_sulfur EACH SIDE\n'
    '    OUTPUT dust_sulfur TO sulfur EACH SIDE\n'
    '    INPUT chemical:mekanism:sulfur_dioxide FROM sulfur EACH SIDE\n'
    '    OUTPUT chemical:mekanism:sulfur_dioxide TO trioxide EACH SIDE\n'
    '\n'
    '    -- sulfur trioxide and water vapor into sulfuric acid\n'
    '    INPUT chemical:mekanism:sulfur_trioxide FROM trioxide EACH SIDE\n'
    '    OUTPUT chemical:mekanism:sulfur_trioxide TO acid EACH SIDE\n'
    '    INPUT chemical:mekanism:water_vapor FROM vapor EACH SIDE\n'
    '    OUTPUT chemical:mekanism:water_vapor TO acid EACH SIDE\n'
    '\n'
    '    -- fluorite dissolved in the acid: hydrofluoric acid\n'
    '    INPUT chemical:mekanism:sulfuric_acid FROM acid EACH SIDE\n'
    '    OUTPUT chemical:mekanism:sulfuric_acid TO dissolver EACH SIDE\n'
    '    INPUT fluorite_gem FROM supplies_fluorite EACH SIDE\n'
    '    OUTPUT fluorite_gem TO dissolver EACH SIDE\n'
    '\n'
    '    -- uranium ingots enriched into yellowcake (any yellowcake left in the chest goes too)\n'
    '    INPUT ingot_uranium FROM supplies_uranium EACH SIDE\n'
    '    OUTPUT ingot_uranium TO enrichment EACH SIDE\n'
    '    INPUT yellow_cake_uranium FROM enrichment, supplies_uranium EACH SIDE\n'
    '    OUTPUT yellow_cake_uranium TO uranium EACH SIDE\n'
    '\n'
    '    -- yellowcake into uranium oxide, and with the hydrofluoric acid, uranium hexafluoride\n'
    '    INPUT chemical:mekanism:uranium_oxide FROM uranium EACH SIDE\n'
    '    OUTPUT chemical:mekanism:uranium_oxide TO hexafluoride EACH SIDE\n'
    '    INPUT chemical:mekanism:hydrofluoric_acid FROM dissolver EACH SIDE\n'
    '    OUTPUT chemical:mekanism:hydrofluoric_acid TO hexafluoride EACH SIDE\n'
    '\n'
    '    -- the centrifuge spins out the fissile fuel\n'
    '    INPUT chemical:mekanism:uranium_hexafluoride FROM hexafluoride EACH SIDE\n'
    '    OUTPUT chemical:mekanism:uranium_hexafluoride TO centrifuge EACH SIDE\n'
    '    INPUT chemical:mekanism:fissile_fuel FROM centrifuge EACH SIDE\n'
    '    OUTPUT chemical:mekanism:fissile_fuel TO fuel EACH SIDE\n'
    'END\n'
)

# Oren's plastics program: the disk the Rotary Condensentrator quest (chapter 6) gives, for the Plastics quest after it.
# Mekanism's recipes: Bio Fuel, water and hydrogen make Substrate and twice the ethene the pellets need (the rest goes to a
# tank, or the substrate chamber fills up and stops); Substrate, liquid ethene and oxygen make pellets; three pellets
# enrich into a sheet. The pellets use little oxygen, so the separator dumps its excess.
HDPE_PROGRAM = (
    'NAME "HDPE Sheets"\n'
    '\n'
    "-- Oren Vask's plastics line. Hold the Label Gun's pull key and click this\n"
    '-- Factory Manager to load these names, then click each block with its own.\n'
    '--   power              an Energy Cube or Energy Cell: the program shares its power out to every machine\n'
    "--   water              Water Tanks (Super Factory Manager's), each beside two water sources\n"
    '--   plants             a chest of seeds, saplings, crops or kelp for the Crusher (Bio Fuel works too)\n'
    '--   crusher            Crusher: plants into Bio Fuel\n'
    '--   separator          Electrolytic Separator: water into hydrogen and oxygen\n'
    '--   substrate_chamber  Pressurized Reaction Chamber: Bio Fuel, water and hydrogen into Substrate and ethene\n'
    '--   condenser          Rotary Condensentrator, its screen set to Condensing: ethene into liquid ethene\n'
    '--   pellet_chamber     Pressurized Reaction Chamber: Substrate, liquid ethene and oxygen into HDPE pellets\n'
    '--   enricher           Enrichment Chamber: three pellets into a sheet\n'
    '--   sheets             a chest for the HDPE sheets\n'
    '--   ethene             a chemical tank for the spare ethene\n'
    '-- The substrate comes with twice the ethene the pellets use: the rest waits in its tank, which tops\n'
    '-- the condenser back up whenever it has room. Set the tank to Dumping Excess, so it never fills up.\n'
    "-- The pellets use little oxygen: in the separator's screen, set its oxygen to Dumping Excess,\n"
    '-- or it fills up and stops making hydrogen.\n'
    "-- Every block is reached on every side, so the machines' own side settings can stay as they are.\n"
    '\n'
    '-- power, every tick, from the power block to every machine\n'
    'EVERY TICK DO\n'
    '    INPUT fe:: FROM power EACH SIDE\n'
    '    OUTPUT fe:: TO crusher, separator, substrate_chamber, condenser, pellet_chamber, enricher EACH SIDE\n'
    'END\n'
    '\n'
    'EVERY 20 TICKS DO\n'
    '    -- water, for the separator and the substrate\n'
    '    INPUT fluid::water FROM water EACH SIDE\n'
    '    OUTPUT fluid::water TO separator, substrate_chamber EACH SIDE\n'
    '\n'
    '    -- hydrogen for the substrate, oxygen for the pellets\n'
    '    INPUT chemical:mekanism:hydrogen FROM separator EACH SIDE\n'
    '    OUTPUT chemical:mekanism:hydrogen TO substrate_chamber EACH SIDE\n'
    '    INPUT chemical:mekanism:oxygen FROM separator EACH SIDE\n'
    '    OUTPUT chemical:mekanism:oxygen TO pellet_chamber EACH SIDE\n'
    '\n'
    '    -- plants crushed into Bio Fuel, and the Bio Fuel into the substrate chamber\n'
    '    INPUT FROM plants EACH SIDE\n'
    '    OUTPUT TO crusher EACH SIDE\n'
    '    INPUT bio_fuel FROM crusher, plants EACH SIDE\n'
    '    OUTPUT bio_fuel TO substrate_chamber EACH SIDE\n'
    '\n'
    "    -- Substrate on to the pellets; its ethene through the condenser (topped up from the tank), and what's spare to the tank\n"
    '    INPUT substrate FROM substrate_chamber EACH SIDE\n'
    '    OUTPUT substrate TO pellet_chamber EACH SIDE\n'
    '    INPUT chemical:mekanism:ethene FROM substrate_chamber EACH SIDE\n'
    '    OUTPUT chemical:mekanism:ethene TO condenser EACH SIDE\n'
    '    INPUT chemical:mekanism:ethene FROM ethene EACH SIDE\n'
    '    OUTPUT chemical:mekanism:ethene TO condenser EACH SIDE\n'
    '    INPUT chemical:mekanism:ethene FROM substrate_chamber EACH SIDE\n'
    '    OUTPUT chemical:mekanism:ethene TO ethene EACH SIDE\n'
    '    INPUT fluid::ethene FROM condenser EACH SIDE\n'
    '    OUTPUT fluid::ethene TO pellet_chamber EACH SIDE\n'
    '\n'
    '    -- the pellets, three at a time, into sheets\n'
    '    INPUT hdpe_pellet FROM pellet_chamber EACH SIDE\n'
    '    OUTPUT hdpe_pellet TO enricher EACH SIDE\n'
    '    INPUT hdpe_sheet FROM enricher EACH SIDE\n'
    '    OUTPUT hdpe_sheet TO sheets EACH SIDE\n'
    'END\n'
)

# ---------------------------------------------------------------- 6. Half-Life
# One story line across the middle (John's call): the Inferium Crystal, Prudentium and Tertium essence and armor, the
# Hazmat suit and the Radiation Shielding augment made from it (the pack's own), the dungeon, the Schematic, the Filter,
# the cage, the Wither (whose withering the Filter keeps off) and the reactor hall, whose door takes the Wither's Nether
# Star. The swords sit above the armor, Mystical Agriculture's extras below it.
# Above: the reaction chamber, substrate and the condensentrator's ethene make plastics for the Filter; over them,
# sulfur turns into sulfuric acid through the oxidizer and infuser, run by Oren's Factory Manager disk, and fluorite
# comes down right of the vault. Below: MFFS builds up to the Wither-proof field for the cage, and under it refined
# obsidian makes Ultimate circuits and the compressor's ingots. Right of the vault, the fuel and the reactor: the
# dissolution chamber and centrifuge, hydrofluoric acid and yellowcake into fissile fuel, then the casing, the reactor
# (which waits for the augment, its line hidden: John's call) and turbine in the mining dimension, then Flux Networks
# sending its power home (dust, cores, a network, a Plug and a Point, John's call over the Quantum Entangloporter), waste
# reprocessing, and Integrated Dynamics (optional) off the reactor. Lead sits under the suit.
P = {
    "lead": (10.5, 1.5),
    "geiger": (12.25, 1.5),
    "hazmat": (10.5, 0),
    "dungeon": (14, 0),
    "schematic": (15.75, 0),
    "dynamic_tank": (1.75, -3),
    "prc": (3.5, -3),
    "bio_fuel": (1.75, -1.5),
    "substrate": (5.25, -3),
    "condensentrator": (7, -3),
    "plastics": (12.25, -1.5),
    "sulfur": (5.25, -4.5),
    "oxidizer": (7, -4.5),
    "chem_infuser": (8.75, -4.5),
    "acid": (14, -4.5),
    "refined_obsidian": (1.75, 4.5),
    "atomic": (3.5, 4.5),
    "ultimate": (5.25, 4.5),
    "compressor": (3.5, 6),
    "ro_ingots": (5.25, 6),
    "dissolution": (25, 3.25),
    "fluorite": (26.75, -4.5),
    "hf": (26.75, 1.75),
    "uranium": (26.75, 6.25),
    "yellowcake": (28.5, 4.75),
    "centrifuge": (25, 4.75),
    "fissile": (28.5, 3.25),
    "reactor_casing": (30.25, 3.25),
    "fission": (37.25, 3.25),
    "turbine_shell": (37.25, 4.75),
    "turbine": (39, 4.75),
    "barrel": (39, 1.75),
    "bronze": (39, -1.5),
    "activator": (40.75, -1.5),
    "waste": (40.75, 1.75),
    "focus_matrix": (1.75, 3),
    "deriver": (3.5, 3),
    "capacitor": (5.25, 3),
    "projector": (7, 3),
    "reinforced_field": (17.5, 1.75),
    "cage": (20.25, 0),
    "wither": (22, 0),
    "wither_model": (22, -1.75),
    "green_canister": (22, 1.75),
    "mining": (28.5, 1.75),
    "flux_dust": (40.75, 4.75),
    "flux_core": (42.5, 4.75),
    "flux_network": (44.25, 4.75),
    "power_home": (46, 4.75),
    "flux_storage": (46, 6.25),
    "crystal": (1.75, 0),
    "altar": (3.5, 1.5),
    "prudentium": (3.5, 0),
    "prudentium_armor": (5.25, 0),
    "tertium": (7, 0),
    "tertium_armor": (8.75, 0),
    "relic": (18, 0),
    "vault": (24.5, 0),
}
c = chapter(6, "chapter_6_half_life", "Half-Life", "Oren Vask's bunker, at the bottom of a dungeon, and its sealed reactor hall.", EB + "leadheart_filter")
opening(c, 6, "chapter_5_wyrms_hoard/vault", "Oren Vask", [
    "Oren's bunker lies at the bottom of the deepest dungeon he could find. Its reactor hall is sealed, and the air inside burns with radiation.",
    "",
    "The hall door takes a Nether Star, so you'll have to summon the Wither. Oren also left the plans for the reactor he built down there. Build one of your own: what comes after this takes more power than anything before."])
C1, C2, C3, C4, C5 = ("chapter_1_salt_and_iron/", "chapter_2_root_and_rot/", "chapter_3_shrouded_manor/", "chapter_4_ember_and_steam/",
                      "chapter_5_wyrms_hoard/")

# The Filter's own lane: lead, the suit and the bunker
c.q("lead", *P["lead"], "Lead", [
    "Lead ore is common underground, from deep in the deepslate up to about sea level. Smelt it, or enrich it for twice as much. The suit, the Filter, the reactor and the centrifuge all take lead, so keep digging."],
    [tag("c:ingots/lead", 32, "Lead ingots")], deps=["journal"], rewards=[levels(1)], hide_lines=True, icon="mekanism:ingot_lead")
c.q("geiger", *P["geiger"], "Measuring Radiation", [
    "A Geiger Counter (four lead around a Basic Control Circuit) reads the radiation where you stand. A Dosimeter (four lead around redstone) reads how much you've taken in.",
    "",
    "Radioactive gas or waste that escapes a pipe or tank leaves the ground around it radioactive for a long time. Keep both in your pocket once you start working with uranium."],
    [item("mekanism:geiger_counter"), item("mekanism:dosimeter")], deps=["lead", C1 + "circuit"], rewards=[levels(1)])
c.q("hazmat", *P["hazmat"], "Hazmat Suit", [
    "Five lead and an orange dye make the mask, eight the gown, seven the pants; the boots take four lead and a black dye. Radiation goes straight through ordinary armor. A full hazmat suit keeps you safe around a reactor and its fuel. Its four pieces also make the Radiation Shielding augment, which does the same from one piece of your Tertium armor."],
    [item("mekanism:hazmat_mask"), item("mekanism:hazmat_gown"), item("mekanism:hazmat_pants"), item("mekanism:hazmat_boots")],
    deps=["tertium_armor", "lead"], rewards=[levels(3)])
# Radiation Shielding, the pack's own Mystical Agriculture augment (John's): Tertium armor that keeps out the bunker's radiation
c.q("shielding", 12.25, 0, "Radiation Shielding", [
    "Oren's reactor is still running, and its radiation reaches up into his bunker. Ordinary armor doesn't stop it, but Mystical Agriculture's can, with the pack's own augment.",
    "",
    "In the Infusion Altar, put a Blank Augment (prosperity shards and iron ingots) in the middle, and your four Hazmat pieces and four Tertium Essence on the pedestals. Fit the augment to any piece of your Tertium armor at a Tinkering Table, and that one piece keeps out as much as a whole Hazmat suit."],
    [item("mysticalagriculture:radiation_shielding_augment")], deps=["hazmat"], rewards=[levels(3)], hide_dependents=True)
c.q("dungeon", *P["dungeon"], "Into the Deep", [
    "Find a Dungeon Crawl dungeon: a stone stairway down from the surface. Each floor is harder than the last, and Oren's bunker is under the deepest one: a ladder down from somewhere on its lowest floor.",
    "",
    "His reactor is still running, and its radiation reaches the bunker's upper rooms: go down with the Radiation Shielding augment on your armor, or in a Hazmat suit."],
    [structure("dungeoncrawl:dungeon", "Find a Dungeon Crawl dungeon")], deps=["hazmat", "shielding"], rewards=[levels(3)], icon="minecraft:spawner")
c.q("schematic", *P["schematic"], "The Filter's Schematic", ["Oren left it in his bunker's lab, off the corridor past the entry room. Keep your shielding on: the reactor is still running, and the radiation reaches every room."],
    [item(EB + "schematic_leadheart")], deps=["dungeon"], rewards=[levels(3)], shape="diamond")

# A chemical tank, which the reaction chamber and the machines after it are built around; its line from the journal shows on hover
c.q("tank", 3.5, -4.5, "Basic Chemical Tank", ["Four redstone and four osmium ingots. It holds a gas, and Mekanism's chemical machines are built around one."],
    [item("mekanism:basic_chemical_tank")], deps=["journal", "chapter_1_salt_and_iron/osmium"], rewards=[levels(1)], hide_lines=True)

# Plastics
c.q("dynamic_tank", *P["dynamic_tank"], "Dynamic Tank", [
    "A bucket in four steel. Stacked into a hollow box, these make a tank as big as you like; one on its own is a part in two of this chapter's machines."],
    [item("mekanism:dynamic_tank", 2)], deps=["journal", C1 + "steel"], rewards=[levels(1)])
c.q("prc", *P["prc"], "Pressurized Reaction Chamber", [
    "An Enrichment Chamber, a Dynamic Tank, two Basic Chemical Tanks, two steel ingots, two Basic Control Circuits and an Infused Alloy. It works an item, a fluid and a gas together into something new."],
    [item("mekanism:pressurized_reaction_chamber")],
    deps=["dynamic_tank", "tank", C1 + "enrichment", C1 + "circuit", C2 + "alloy"], rewards=[levels(2)])
c.q("bio_fuel", *P["bio_fuel"], "Bio Fuel", ["The Crusher grinds seeds, saplings, crops, kelp, almost anything that grows, into Bio Fuel."],
    [item("mekanism:bio_fuel", 16)], deps=["journal", C4 + "crusher"], rewards=[levels(1)])
c.q("substrate", *P["substrate"], "Substrate", [
    "In the reaction chamber, two Bio Fuel, a little water and hydrogen from the Electrolytic Separator make Substrate, with ethene gas besides. Keep the ethene: the plastic needs it."],
    [item("mekanism:substrate", 4)], deps=["bio_fuel", "prc", C4 + "separator"], rewards=[levels(2)])
c.q("condensentrator", *P["condensentrator"], "Rotary Condensentrator", [
    "A Basic Fluid Tank (redstone and iron), two Basic Control Circuits, an Energy Tablet, four glass and a Basic Chemical Tank. It turns a gas into a liquid and back again, and the button in its screen switches which. For your ethene the screen must say Condensing: set to Decondensing, it won't take the gas at all.",
    "",
    "This quest's disk is Oren's program for the whole plastics line, from Bio Fuel to HDPE sheets, power included, for a Factory Manager: A Factory Manager, next, shows how a disk runs a line. Open it in the manager to see which blocks to label."],
    [item("mekanism:rotary_condensentrator")], deps=["substrate", C2 + "energy_tablet"],
    rewards=[give("sfm:disk", components={"sfm:program": HDPE_PROGRAM}, title="Oren's plastics program"), levels(2)])
c.q("plastics", *P["plastics"], "Plastics", [
    "Substrate, liquid ethene and oxygen make HDPE pellets in the reaction chamber; enrich three pellets into a sheet. The Filter takes two, and so does the Solar Neutron Activator.",
    "",
    "Oren's plastics program, the Rotary Condensentrator quest's disk, runs it all from one Factory Manager. The Rotary Condensentrator's screen must say Condensing, not Decondensing, or no ethene reaches the pellets. Set the Electrolytic Separator's oxygen to Dumping Excess in its screen (the pellets use little, and a full oxygen tank stops the hydrogen too), and the spare ethene tank the same way."],
    [item("mekanism:hdpe_sheet", 2)], deps=["condensentrator", C4 + "oxygen"], rewards=[levels(3)])

# Sulfuric acid
c.q("sulfur", *P["sulfur"], "Sulfur", [
    "Coal, water and oxygen in the reaction chamber give sulfur dust, and hydrogen besides. Charcoal and coal blocks work too."],
    [tag("c:dusts/sulfur", 16, "Sulfur dust")], deps=["prc", C4 + "oxygen"], rewards=[levels(1)], icon="mekanism:dust_sulfur")
c.q("oxidizer", *P["oxidizer"], "Chemical Oxidizer", [
    "A Dynamic Tank, four Infused Alloy, two Basic Control Circuits, a Basic Chemical Tank and a Personal Chest (five steel, glass, two chests and a Basic Control Circuit). It burns a solid into a gas: sulfur dust into sulfur dioxide, and later, yellowcake into uranium oxide."],
    [item("mekanism:chemical_oxidizer")], deps=["sulfur"], rewards=[levels(2)])
c.q("chem_infuser", *P["chem_infuser"], "Chemical Infuser", [
    "Four Infused Alloy, two Basic Control Circuits, two Basic Chemical Tanks and a Steel Casing. It mixes two gases into a third. You'll want three: two for the acid's two steps, and one for the uranium later."],
    [item("mekanism:chemical_infuser")], deps=["oxidizer", C1 + "steel_casing"], rewards=[levels(2)])
c.q("sfm", 8.75, -3, "A Factory Manager", [
    "Oren ran his fuel line from one Factory Manager, and left its program behind: this quest's disk. A manager (chests and Inventory Cables around a repeater) moves items, fluids and Mekanism's gases between every block its Inventory Cables touch, as its disk says. The Label Gun (signs, dyes and sticks) names the blocks.",
    "",
    "The line: an Electrolytic Separator; a Rotary Condensentrator set to decondense; two Chemical Oxidizers, one for sulfur and one for yellowcake; three Chemical Infusers, for sulfur trioxide, sulfuric acid and uranium hexafluoride; the Dissolution Chamber, an Enrichment Chamber for the uranium and the Isotopic Centrifuge. Add Water Tanks (Super Factory Manager's: iron bars, water buckets and a pressure plate), each beside two water sources, three chests, one each for sulfur dust, fluorite and uranium ingots (so a full one never blocks the others), two chemical tanks, for the fuel and the spare hydrogen, and an Energy Cube or Energy Cell to power it all.",
    "",
    "Run Inventory Cables so every block touches them, feed power into the Energy Cube or Cell (the program shares it out to every machine each tick), and put the disk in the manager. Hold the Label Gun's pull key and click the manager to load the disk's names, then click each block with its own: the disk's program, open in the manager, says which is which. The program reaches every machine on every side, so their side settings can stay as they are."],
    [item("sfm:manager"), item("sfm:cable", 32), item("sfm:labelgun")], deps=["condensentrator"],
    rewards=[give("sfm:disk", components={"sfm:program": FISSILE_PROGRAM}, title="Oren's fuel program"), levels(3)])
c.q("acid", *P["acid"], "Sulfuric Acid", [
    "Three steps, all gas. In a Chemical Infuser, sulfur dioxide and oxygen make sulfur trioxide. A Rotary Condensentrator set to decondense turns water into water vapor. Then sulfur trioxide and water vapor, in an infuser, make sulfuric acid.",
    "",
    "Each sulfur dust comes out as 100 mB of acid. With Oren's disk running, the Factory Manager carries every gas from step to step."],
    [check("Sulfuric acid is flowing")], deps=["chem_infuser", "sfm"], rewards=[levels(3)], icon="mekanism:basic_chemical_tank")

# Refined obsidian and Ultimate circuits
c.q("refined_obsidian", *P["refined_obsidian"], "Refined Obsidian", [
    "Crush obsidian into dust, then infuse the dust with 10 diamond for Refined Obsidian Dust. In the infuser each dust is worth 10 refined obsidian, or 80 once enriched."],
    [item("mekanism:dust_refined_obsidian", 16)], deps=["journal", C4 + "crusher", C5 + "enriched"], rewards=[levels(2)])
c.q("atomic", *P["atomic"], "Atomic Alloy", ["Reinforced Alloy infused with 40 refined obsidian."],
    [item("mekanism:alloy_atomic", 8)], deps=["refined_obsidian", C5 + "reinforced"], rewards=[levels(2)])
c.q("ultimate", *P["ultimate"], "Ultimate Control Circuit", [
    "An Elite Control Circuit between two Atomic Alloy. Infusing the elite circuit with 240 refined obsidian works too, at three times the cost.",
    "",
    "The centrifuge and the dissolution chamber take two each, and the next two relics one each, so make extra."],
    [item("mekanism:ultimate_control_circuit", 4)], deps=["atomic", C5 + "circuit"], rewards=[levels(3)])
c.q("compressor", *P["compressor"], "Osmium Compressor", [
    "Infused Alloy in the corners, an Advanced Control Circuit above and below a Steel Casing, a bucket on either side. It presses dusts into ingots with liquid osmium: put osmium ingots in its lower slot for that."],
    [item("mekanism:osmium_compressor")], deps=["refined_obsidian", C4 + "circuit", C1 + "steel_casing"], rewards=[levels(2)])
c.q("ro_ingots", *P["ro_ingots"], "Refined Obsidian Ingots", ["Refined Obsidian Dust in the Osmium Compressor. The dissolution chamber takes four."],
    [item("mekanism:ingot_refined_obsidian", 4)], deps=["compressor"], rewards=[levels(2)])
c.q("dissolution", *P["dissolution"], "Chemical Dissolution Chamber", [
    "Two Ultimate Control Circuits, four Refined Obsidian Ingots, two Basic Chemical Tanks and a Steel Casing. It dissolves solids in sulfuric acid."],
    [item("mekanism:chemical_dissolution_chamber")], deps=["ultimate", "ro_ingots"], rewards=[levels(3)])

# Fuel
c.q("fluorite", *P["fluorite"], "Fluorite", [
    "Fluorite ore lies below Y 23, most of it in the deepslate and much of it buried, out of sight from any cave. Enrich it into gems."],
    [item("mekanism:fluorite_gem", 8)], deps=["acid"], rewards=[levels(1)])
c.q("hf", *P["hf"], "Hydrofluoric Acid", [
    "A fluorite gem dissolved in sulfuric acid gives a thousand mB of hydrofluoric acid: enough for four yellowcake."],
    [check("Hydrofluoric acid is flowing")], deps=["fluorite", "dissolution"], rewards=[levels(3)], icon="mekanism:fluorite_gem")
c.q("uranium", *P["uranium"], "Uranium", [
    "Uranium ore is deep, below Y 8, and most of it is buried, out of sight from any cave. Smelt the raw uranium, or process it, into ingots."],
    [tag("c:raw_materials/uranium", 16, "Raw uranium")], deps=["journal"], rewards=[levels(1)], hide_lines=True, icon="mekanism:raw_uranium")
c.q("yellowcake", *P["yellowcake"], "Yellowcake", ["Enrich a uranium ingot into two yellowcake."],
    [item("mekanism:yellow_cake_uranium", 8)], deps=["uranium", C1 + "enrichment"], rewards=[levels(1)])
c.q("centrifuge", *P["centrifuge"], "Isotopic Centrifuge", [
    "Two Ultimate Control Circuits, six lead and a Basic Chemical Tank. It spins one isotope out of a gas: fissile fuel from uranium hexafluoride, and plutonium from nuclear waste."],
    [item("mekanism:isotopic_centrifuge")], deps=["dissolution"], rewards=[levels(3)])
c.q("fissile", *P["fissile"], "Fissile Fuel", [
    "Oxidize yellowcake into uranium oxide. In a Chemical Infuser, uranium oxide and hydrofluoric acid make twice as much uranium hexafluoride, and the centrifuge turns that into fissile fuel, one for one. One yellowcake comes out as 500 mB of fuel.",
    "",
    "All of these gases are radioactive. Pipe them, don't spill them."],
    [check("I have fissile fuel")], deps=["hf", "yellowcake", "centrifuge"], rewards=[levels(3)], icon="mekanism:yellow_cake_uranium")

# The reactor and turbine
c.q("reactor_casing", *P["reactor_casing"], "Reactor Casing", [
    "Four lead around a Steel Casing. The smallest reactor that forms is a box 3 wide, 3 deep and 4 tall: 31 casings for the shell, and 12 more for its three ports."],
    [item("mekanismgenerators:fission_reactor_casing", 31)], deps=["fissile", C1 + "steel_casing"], rewards=[levels(2)])
# Water for the reactor (John's call: before its ports): a sink that never runs dry, and a logic network to carry it
c.q("sink", 32, 3.25, "A Kitchen Sink", [
    "A fission reactor boils water faster than a pump can draw it. Cooking for Blockheads' Sink never runs dry: three iron ingots over terracotta round a water bucket, with terracotta below. Set one beside the reactor and pull water from it as fast as you like."],
    [tag("cookingforblockheads:sinks", 1, "Any sink")], deps=["reactor_casing"], rewards=[levels(1)], icon="cookingforblockheads:sink")
c.q("id_menril", 33.75, 3.25, "Menril", [
    "Integrated Tunnels' cables can carry the sink's water to the reactor, and they run on Integrated Dynamics' Menril, from the blue-gray Menril trees that grow all over the Overworld. Jump on Menril logs in a Squeezer (sticks, an iron block, an iron ingot and planks) to press out Menril Resin, and dry the resin in a Drying Basin into Crystallized Menril. The book On the Dynamics of Integration explains the mod as you go."],
    [item("integrateddynamics:crystalized_menril_chunk", 18)], deps=["sink"], rewards=[levels(1)])
c.q("id_logic", 35.5, 3.25, "Water to the Reactor", [
    "Logic Cables join Integrated Tunnels' parts into one network. Put a Fluid Importer on the sink and a Fluid Interface on the reactor's input port, cabled together: the importer pulls the sink's water into the network, and the interface lets it into the reactor. An empty Variable Card (menril chunks around paper) in the importer tells it to move every fluid it can, so nothing needs programming.",
    "",
    "Have the water flowing before the reactor's first burn: without it, a reactor heats up fast."],
    [item("integrateddynamics:cable", 8), item("integratedtunnels:part_importer_fluid"), item("integratedtunnels:part_interface_fluid"),
     item("integrateddynamics:variable")], deps=["id_menril"], rewards=[levels(2)])
c.q("mining", *P["mining"], "Somewhere Else", [
    "A reactor that overheats melts down: it blows a crater and leaves the ground around it radioactive for a very long time. Build it where that can't touch your home.",
    "",
    "A Mining Teleporter takes you to the mining dimension and back: solid stone from bedrock to the sky, every ore you'd find at home, and a sun that never sets. Build the reactor and turbine there.",
    "",
    "Make one from a diamond pickaxe in four ender pearls, with five Refined Obsidian Ingots in the corners and along the bottom. Right-click it and you land on a teleporter at the same spot in the mining dimension; right-click that one to come back to yours. A solar panel there makes power around the clock."],
    [item(EB + "mining_teleporter"), dimension(EB + "mining", "Enter the mining dimension")], deps=["fissile"], rewards=[levels(3)])
c.q("fission", *P["fission"], "Fission", [
    "Inside the box goes a Fission Fuel Assembly (six lead, two steel and a Basic Chemical Tank) with a Control Rod Assembly (an Elite Control Circuit, four lead and four steel) on top. The edges must be casing; the three ports (an Elite Control Circuit in four casings) go in the faces. With a Configurator, set one port to input (fuel and water), one to output waste and one to output steam.",
    "",
    "Keep your Radiation Shielding on while you work on it. A leak of fuel or waste, or a meltdown, leaves everything around it radioactive.",
    "",
    "Start the burn rate low and watch the temperature. At a high burn rate it boils water very fast: check the sink's water is reaching the input port before you raise it."],
    [item("mekanismgenerators:fission_fuel_assembly"), item("mekanismgenerators:control_rod_assembly"), item("mekanismgenerators:fission_reactor_port", 3)],
    deps=["id_logic", "shielding", C5 + "circuit"], rewards=[levels(5)])
c.q("turbine_shell", *P["turbine_shell"], "Turbine Casing", [
    "Turbine Casing is four steel around an osmium ingot, and makes four. A valve is four casings around an Advanced Control Circuit; a vent, four casings around iron bars. Each makes two.",
    "",
    "The smallest turbine that forms is 5 by 5 by 5. Its shell takes 87 casings, 2 valves low in the walls, and 9 vents across the top.",
    "",
    "Glass lets you watch the rotor spin. The box's edges, where two sides meet, must be casing, but anywhere else in the walls, floor and roof can be glass: Structural Glass (four steel around a glass block) or Reactor Glass (lead and enriched iron around a glass block), four to a craft. Plain glass won't do. Each glass block takes a casing's place."],
    [item("mekanismgenerators:turbine_casing", 87), item("mekanismgenerators:turbine_valve", 2), item("mekanismgenerators:turbine_vent", 9)],
    deps=["fission", C4 + "circuit"], rewards=[levels(3)])
c.q("turbine", *P["turbine"], "Turbine", [
    "Build it a layer at a time from the floor up, each layer 5 by 5. In every layer the four corners are casing, and the rest of the outer ring is casing or glass.",
    "",
    "Layer 1, the floor: casing.",
    "Layer 2: the ring, with the two valves in its sides. In the middle, a Turbine Rotor standing on the floor, with air around it. Right-click the rotor with two Turbine Blades.",
    "Layer 3: the ring. The Rotational Complex sits on the rotor, and eight Pressure Dispersers fill the rest of the layer around it.",
    "Layer 4: the ring. An Electromagnetic Coil sits on the complex, with air around it.",
    "Layer 5, the roof: casing around the edge, and the nine vents filling the middle.",
    "",
    "If it won't form, right-click a casing with an empty hand: it says what's wrong, and where. Pipe the reactor's steam into one valve, and run cable from the other for the power.",
    "",
    "Blade: an Infused Alloy in four steel. Rotor: three Infused Alloy and six steel. Complex: three Infused Alloy, two Advanced Control Circuits and four steel. Disperser: an Infused Alloy, four steel and four iron bars. Coil: an Energy Tablet, four gold and four steel.",
    "",
    "The power comes from the blades, so a taller turbine makes more from the same steam. A turbine 5 wide holds up to five rotors (ten blades), 7 wide nine, 9 wide thirteen, and 11 wide or more fourteen, the most. Stack them in one column from the floor, blades on each, with the complex on top. The dispersers fill the complex's whole layer, whatever its size. Each coil drives four blades: set more next to the first, each touching another coil. Vents can go in the walls too, at the dispersers' layer or higher."],
    [item("mekanismgenerators:turbine_rotor"), item("mekanismgenerators:turbine_blade", 2), item("mekanismgenerators:rotational_complex"),
     item("mekanism:pressure_disperser", 8), item("mekanismgenerators:electromagnetic_coil")],
    deps=["turbine_shell", C2 + "energy_tablet"], rewards=[levels(5)])
# Flux Networks, to send the turbine's power home from the mining dimension.
c.q("flux_dust", *P["flux_dust"], "Flux Dust", [
    "The turbine is a dimension away from home, and Flux Networks will carry its power there. It starts with flux dust.",
    "",
    "Drop redstone on bedrock, set a block of obsidian two above it with the gap left empty, and hit the obsidian: up to 512 redstone turns into flux dust at once, and the obsidian is used up. A Flux Block does as well as bedrock, once you have one."],
    [item("fluxnetworks:flux_dust", 32)], deps=["turbine"], rewards=[levels(1)])
c.q("flux_core", *P["flux_core"], "Flux Cores", [
    "Four flux dust in the corners, obsidian between them and an Eye of Ender in the middle make four Flux Cores. Four cores and five flux dust make a Flux Block."],
    [item("fluxnetworks:flux_core", 8), item("fluxnetworks:flux_block", 2)], deps=["flux_dust"], rewards=[levels(2)])
c.q("flux_network", *P["flux_network"], "A Flux Network", [
    "A Flux Controller (five Flux Blocks, a Flux Core and two flux dust) runs a network. Open it to make one and give it a name; every Plug and Point you join to that network shares its power, anywhere, between dimensions too. It also charges the gear of everyone on the network."],
    [item("fluxnetworks:flux_controller")], deps=["flux_core"], rewards=[levels(3)])
c.q("power_home", *P["power_home"], "Power Home", [
    "A Flux Plug (four cores round a Flux Block) takes power in from what's beside it; a Flux Point (four cores round a block of redstone) gives it out. Set a Plug against the turbine's output in the mining dimension, a Point at home, and join both to your network.",
    "",
    "Open each and switch on Unlimited, or the transfer limit holds back the turbine's power. Switch on Chunk loading on the Plug, so the turbine keeps running while you're home."],
    [item("fluxnetworks:flux_plug"), item("fluxnetworks:flux_point")], deps=["flux_network"], rewards=[levels(5)])
c.q("flux_storage", *P["flux_storage"], "Flux Storage", [
    "Basic Flux Storage (six Flux Blocks round two glass panes) holds the network's spare power for when the turbine can't keep up. Two of them make a Herculean, and two of those a Gargantuan."],
    [item("fluxnetworks:basic_flux_storage")], deps=["flux_network"], optional=True, rewards=[levels(2)])

# Waste
c.q("barrel", *P["barrel"], "Radioactive Waste", [
    "Every mB of fuel burned leaves a mB of nuclear waste. A Radioactive Waste Barrel (four lead, four steel) holds it safely while it decays. Better still, reprocess it."],
    [item("mekanism:radioactive_waste_barrel", 2)], deps=["fission"], rewards=[levels(2)])
# Tin, for the bronze; its line from the journal shows on hover
c.q("tin", 37.25, -1.5, "Tin", [
    "Tin ore is common underground, from the deepslate up into the hills. Smelt it, or double it in the Enrichment Chamber."],
    [tag("c:ingots/tin", 3, "Tin ingots")], deps=["journal"], rewards=[levels(1)], hide_lines=True, icon="mekanism:ingot_tin")
c.q("bronze", *P["bronze"], "Bronze", ["Infuse copper with tin: three copper ingots and 10 tin make four bronze."],
    [tag("c:ingots/bronze", 3, "Bronze ingots")], deps=["tin"], rewards=[levels(1)], icon="mekanism:ingot_bronze")
c.q("activator", *P["activator"], "Solar Neutron Activator", [
    "An HDPE sheet, two Reinforced Alloy, two Elite Control Circuits, three bronze and a Steel Casing. It needs open sky and daylight: in the sun it turns nuclear waste into polonium, ten to one."],
    [item("mekanism:solar_neutron_activator")], deps=["bronze", C5 + "reinforced", C5 + "circuit"], rewards=[levels(2)])
c.q("waste", *P["waste"], "Waste Reprocessing", [
    "The centrifuge turns nuclear waste into plutonium, ten to one; the activator, into polonium. In the reaction chamber, 1000 mB of either with fluorite dust (a crushed gem) and water makes a pellet, and leaves spent waste for the barrel.",
    "",
    "Keep both pellets coming: you'll need plenty of each before long."],
    [item("mekanism:pellet_plutonium"), item("mekanism:pellet_polonium")], deps=["barrel", "activator"], rewards=[levels(5)])

# MFFS builds up to a Wither-proof force field, the cage for the Wither
c.q("focus_matrix", *P["focus_matrix"], "Focus Matrix", [
    "MFFS (Modular Force Field System) projects force fields: walls, domes and cages you shape with modules. Every part of it starts from a Focus Matrix.",
    "",
    "Four redstone, four steel ingots and a diamond make nine."],
    [item("mffs:focus_matrix", 9)], deps=["journal", C1 + "steel"], rewards=[levels(1)])
c.q("deriver", *P["deriver"], "Coercion Deriver", [
    "Force fields run on Fortron, and a Coercion Deriver makes it from FE. Five steel, a Focus Matrix and an MFFS Battery (copper, iron, redstone and coal)."],
    [item("mffs:coercion_deriver")], deps=["focus_matrix"], rewards=[levels(2)])
c.q("capacitor", *P["capacitor"], "Fortron Capacitor", [
    "Four steel, four Focus Matrices and a battery. It stores the Deriver's Fortron and passes it to projectors in range."],
    [item("mffs:fortron_capacitor")], deps=["deriver"], rewards=[levels(2)])
c.q("projector", *P["projector"], "Force Field Projector", [
    "A diamond, three Focus Matrices, two steel and a battery. A mode sets the field's shape (Cube takes nine Focus Matrices, Sphere five), Scale Modules set its size, and a Dome Module drops the bottom half."],
    [item("mffs:projector")], deps=["capacitor"], rewards=[levels(2)])
c.q("reinforced_field", *P["reinforced_field"], "Wither-Proof Field", [
    "Four iron bars, two obsidian, a Focus Matrix and two Ultimate Control Circuits make a Reinforcement Module. In a projector it makes the field immune to the Wither."],
    [item("mffs:reinforcement_module")], deps=["projector", "ultimate"], rewards=[levels(3)])

# The Wither
c.q("cage", *P["cage"], "A Cage for the Wither", [
    "Industrial Foregoing isn't in this pack, so there's no Wither Builder. Summon the Wither by hand, inside a cage: it breaks almost anything it touches.",
    "",
    "Wear the Leadheart Filter for the fight: the Wither's withering can't touch you.",
    "",
    "Put the Reinforcement Module in your projector with a Cube or Sphere mode and enough Scale Modules to close the field around your arena. Keep the Deriver powered for the whole fight: a field without Fortron drops.",
    "",
    "Mystical Agriculture's witherproof blocks hold the Wither too (they take wither skeleton essence, from that mod's crops)."],
    [check("My arena is ready")], deps=["relic", "reinforced_field"], rewards=[levels(2)], icon="mffs:reinforcement_module")
c.q("wither", *P["wither"], "The Wither", [
    "Four soul sand in a T with three wither skeleton skulls on top. Beat it: the Nether Star is your key to the reactor hall."],
    [kill("minecraft:wither"), item("minecraft:nether_star")], deps=["cage", C4 + "skulls"], rewards=[levels(10)], icon="minecraft:nether_star")
c.q("wither_model", *P["wither_model"], "Stars on Demand", ["After the first kill, a Wither data model makes Nether Stars without the fight. You'll want a great many by the end."],
    [item("minecraft:nether_star", 4)], deps=["wither", C4 + "totems"], optional=True, rewards=[levels(5)])
c.q("green_canister", *P["green_canister"], "Green Heart Canister", [
    "The yellow canister, a Miniature Green Heart, a Nether Star and a shulker shell. The Ender Dragon drops the green heart; if you didn't keep it, set four End Crystals around the exit portal's edge and fight it again."],
    [item("bhc:green_heart_canister")], deps=["wither", C5 + "yellow_canister"], optional=True, rewards=[levels(3)])

# Mystical Agriculture: Prudentium and Tertium
# Mystical Agriculture Tiered Crystals turns off Mystical Agriculture's own Infusion Crystal and gives each tier a
# crystal of its own: a tier's essence takes the crystal of the tier below, and each crystal is the next tier's essence
# and Prosperity Shards round the one before (the Inferium Crystal round an Inferium Gemstone).
c.q("crystal", *P["crystal"], "Inferium Crystal", [
    "An Inferium Gemstone in the middle (a Prosperity Gemstone and two Inferium Essence), Prosperity Shards on its sides, Inferium Essence in its corners. Four Inferium Essence around it make a Prudentium Essence; it wears down as it works, 256 crafts in all. Every tier has a crystal of its own, and a tier's essence is made with the crystal of the tier below it."],
    [item("matc:inferium_crystal")], deps=["journal", C5 + "inferium_metal"], rewards=[levels(2)])
c.q("altar", *P["altar"], "Better Resource Seeds", [
    "With better essence, the Infusion Altar you built in the Undergarden makes seeds for real resources. The rarer the resource, the better the essence its seed takes: Prudentium for coal, Tertium for iron, copper and redstone, Imperium for gold and lapis, and on up. Look them up in JEI."],
    [item("mysticalagriculture:coal_seeds")], deps=["crystal"], optional=True, rewards=[levels(2)])
c.q("prudentium", *P["prudentium"], "Prudentium", [
    "Four Inferium Essence around the Inferium Crystal make a Prudentium Essence. A Prosperity Ingot or Gemstone and two Prudentium Essence make a Prudentium Ingot or Gemstone. Prudentium Farmland grows more."],
    [item("mysticalagriculture:prudentium_essence", 32)], deps=["crystal"], rewards=[levels(2)])
c.q("prudentium_armor", *P["prudentium_armor"], "Prudentium Armor", [
    "An ingot either side of the Inferium piece, a gemstone above and below. A set takes eight Prudentium Ingots and eight Gemstones."],
    [item("mysticalagriculture:prudentium_helmet"), item("mysticalagriculture:prudentium_chestplate"), item("mysticalagriculture:prudentium_leggings"),
     item("mysticalagriculture:prudentium_boots")], deps=["prudentium", C5 + "inferium_armor"], rewards=[levels(3)])
c.q("tertium", *P["tertium"], "Tertium", [
    "Four Prudentium Essence around a Prudentium Crystal make a Tertium Essence, and Tertium Ingots and Gemstones come the same way. A Harvester Pylon on the farm saves a lot of walking."],
    [item("mysticalagriculture:tertium_essence", 32)], deps=["prudentium_armor"], rewards=[levels(3)])
c.q("tertium_armor", *P["tertium_armor"], "Tertium Armor", [
    "The Prudentium piece between two Tertium Ingots, with two Tertium Gemstones."],
    [item("mysticalagriculture:tertium_helmet"), item("mysticalagriculture:tertium_chestplate"), item("mysticalagriculture:tertium_leggings"),
     item("mysticalagriculture:tertium_boots")], deps=["tertium"], rewards=[levels(5)])
c.q("prudentium_sword", 5.25, -1.5, "Prudentium Sword", [
    "A Prudentium Ingot either side of the Inferium sword, a Prudentium Gemstone above and below."],
    [item("mysticalagriculture:prudentium_sword")], deps=["prudentium", C5 + "inferium_sword"], rewards=[levels(2)])
c.q("tertium_sword", 7, -1.5, "Tertium Sword", [
    "The Prudentium sword between two Tertium Ingots, with two Tertium Gemstones."],
    [item("mysticalagriculture:tertium_sword")], deps=["tertium", "prudentium_sword"], rewards=[levels(3)])

relic_quest(c, "leadheart_filter", "Leadheart Filter", *P["relic"], [
    "The Schematic, a hazmat mask, two lead ingots, two HDPE sheets, a milk bucket, a Reinforced Alloy and an Elite Control Circuit.",
    "",
    "Radiation, poison and wither can't hurt you."],
    ["schematic", "plastics", C5 + "reinforced", C5 + "circuit"])
vault_quest(c, 6, *P["vault"], "The Reactor Hall", [
    "Go back down to Oren's bunker. At the end of its corridor, the reactor hall's sealed door takes a Nether Star (right-click it with one), and it stays open after. The reactor is still running: the hall is hot enough to need the Filter, and the vault is at its far end."],
    [], ["wither"])
# Mystical Agriculture's add-ons: crystals that last, and machines that run it. Optional.
c.q("tiered_crystals", 1.75, 1.5, "Prudentium Crystal", [
    "Prudentium Essence in the corners and Prosperity Shards on the sides, round the Inferium Crystal: the Prudentium Crystal, which Tertium Essence takes. Each crystal after it is made the same way, the next tier's essence round the one before, and lasts twice as long, up to 4,096 crafts for the Supremium Crystal."],
    [item("matc:prudentium_crystal")], deps=["crystal"], optional=True, rewards=[levels(1)])
c.q("ma_automation", 5.25, 1.5, "Mystical Automation", [
    "Mystical Automation's machines run Mystical Agriculture for you. The Farmer grows a seed on its own soil, more on better farmland, and the Altarnators do the infusion and awakening altars' crafts. They take Soulium Ingots. Its section in Mystical Agriculture's guide book covers the rest: the Fertilizer, Infuser, Crafter and Enchanternator."],
    [item("mysticalautomation:farmer")], deps=["altar"], optional=True, rewards=[levels(2)])
ch.append(c)

# ---------------------------------------------------------------- 7. Halcyon
# One line, every step in a row (John's call): Mystical Agriculture's last two tiers of essence and armor, a
# Teleporter at home and the Portable Teleporter that comes back to it (the Waygate goes one way: also his call), the
# Waygate, Halcyon, the radar, the ruined towns and the cellar's Schematic, then a column of what the storms leave behind
# (hail, rain, lightning, twisted wood and shaken sand) into the Storm Core, charged endermen for their pearls, the
# Weather Controller (its End Crystal comes from chapter 5), the Anchor, the engine's heart and Ilse's vault. The swords
# sit above the armor; the siren and a primer on the storms below the radar.
P = {
    "teleporter": (8.75, 0),
    "portable": (10.5, 0),
    "waygate": (12.25, 0),
    "halcyon": (14, 0),
    "radar": (15.75, 0),
    "siren": (15.75, 1.5),
    "weathering": (17.5, 1.5),
    "endermen": (24.5, 0),
    "hail": (21, -3),
    "rain": (21, -1.5),
    "lightning": (21, 0),
    "twisted": (21, 1.5),
    "shaken": (21, 3),
    "towns": (17.5, 0),
    "storm_core": (22.75, 0),
    "controller": (26.25, 0),
    "harbor": (26.25, -1.75),
    "cellar": (19.25, 0),
    "relic": (28.5, 0),
    "heart": (30.75, 0),
    "vault": (33.25, 0),
    "charged_farm": (28, -2.25),
    "imperium": (1.75, 0),
    "imperium_armor": (3.5, 0),
    "supremium": (5.25, 0),
    "supremium_armor": (7, 0),
    "master_crystal": (5.25, 1.5),
}
c = chapter(7, "chapter_7_halcyon", "Halcyon", "Ilse Marrow's vault, at home, under the Maelstrom.", EB + "stormeye_anchor")
opening(c, 7, "chapter_6_half_life/vault", "Ilse Marrow", [
    "Ilse's vault is in Halcyon, the Meridian's own world, under the Maelstrom: a storm that never ends over the engine that became Entropy.",
    "",
    "Rebuild the Waygate that brought them here and power it from Oren's reactor. Ilse marked where its ruins stand."],
    rewards=[waygate_map()])
C1, C4, C5, C6 = "chapter_1_salt_and_iron/", "chapter_4_ember_and_steam/", "chapter_5_wyrms_hoard/", "chapter_6_half_life/"

# The way back, before the way in
c.q("teleporter", *P["teleporter"], "A Way Back", [
    "The Waygate lets you into Halcyon, but it won't let you out: when the Meridian fled, they took their side's core with them and burned out its socket, so nothing could follow. Build your way home before you go.",
    "",
    "Eight Refined Obsidian Ingots around a Refined Glowstone Ingot make nine Teleporter Frames. The Teleporter is a Teleportation Core (ender pearls, Atomic Alloy, gold and a diamond) in steel casings and Basic Control Circuits. At home, stand the frames and the Teleporter up as a doorway around a gap one block wide and two tall.",
    "",
    "Open the Teleporter, choose Public so everyone can use it, name a frequency and set it. Then give it an Anchor Upgrade (a Diamond Dust, two Infused Alloys and two blocks of glass), which keeps it running while nobody's near. Without one, you can't get back to it once everyone's in Halcyon."],
    [item("mekanism:teleporter"), item("mekanism:teleporter_frame", 9), item("mekanism:upgrade_anchor")],
    deps=["supremium_armor", C6 + "atomic", C6 + "ro_ingots"], rewards=[levels(3)], icon="mekanism:teleporter")
c.q("portable", *P["portable"], "Portable Teleporter", [
    "A Teleportation Core between two Basic Control Circuits, with an Energy Tablet above and below. Use it, choose your Teleporter's frequency, and it takes you there from wherever you are, Halcyon included.",
    "",
    "Everyone who goes to Halcyon needs one of their own. The rewards of this quest and the last make another, with two Basic Control Circuits.",
    "",
    "Charge it in an Energy Cube before you go. A full charge lasts many trips, and it pays for the whole trip: the Teleporter at home needs no power."],
    [item("mekanism:portable_teleporter")], deps=["teleporter"], rewards=[levels(2)])

# The way in
c.q("waygate", *P["waygate"], "The Waygate", [
    "The Meridian crossed into this world through a Waygate, and its ruins are still where Ilse's map shows: a round platform of Meridian stone, its ring half fallen, and an empty socket beside it.",
    "",
    "The Waygate Core is Atomic Alloy and a Teleportation Core over Ultimate Control Circuits and a Nether Star, on Refined Obsidian. Set it on the socket, the pedestal beside the ring with violet sparks rising from it, and the ring pulls itself back together. Then fill the core with 5,000,000 FE and the ring opens. It draws 50,000 FE a tick while it's open, so feed it from your reactor: the Flux Network that brings the turbine's power home can bring it to the gate too: set a Flux Point beside the core. Right-click the core to see its charge. Take it off the socket and the ring falls apart again.",
    "",
    "It only goes one way, so have your Portable Teleporter on you, charged. Take a trident with Channeling too: you'll want it in Halcyon's thunderstorms."],
    [item(EB + "waygate_core")], deps=["portable", C6 + "power_home"], rewards=[levels(5)])
c.q("halcyon", *P["halcyon"], "Halcyon", [
    "Step through. Halcyon is a second overworld, every climate in it, with ruined Meridian towns and islands of rock floating overhead, and it storms without end: tornadoes, hail, hurricanes, blizzards, sand storms, and earthquakes that open the ground to the void.",
    "",
    "The sun never rises here. It's always dusk, light enough to see by and dark enough to sleep, so solar panels make nothing; bring your power with you or make it here.",
    "",
    "Home stays calm. Only here do the storms leave things behind.",
    "",
    "The ring goes dark behind you. Your Portable Teleporter is the way home: /home, /back, Warp Stones and the Mining Teleporter don't work here. If you sleep in a bed here, this is where you'll wake up if you die."],
    [dimension(EB + "halcyon", "Enter Halcyon")], deps=["waygate"], rewards=[levels(5)], size=1.25, icon="storms:storm_core")

# Seeing it coming
c.q("radar", *P["radar"], "Weather Radar", [
    "A lightning rod over glass panes and a compass, on iron and redstone. It shows every storm around it, which way each is heading and how fast, long before it arrives.",
    "",
    "Bright red right beside bright green on its wind view means the storm is spinning there: watch for a tornado. While one is near, the radar gives a redstone signal."],
    [item("storms:weather_radar")], deps=["halcyon"], rewards=[levels(2)])
c.q("siren", *P["siren"], "Tornado Siren", [
    "The radar between note blocks, on iron and redstone. It wails while a tornado is near, or while it has a redstone signal, so everyone in earshot knows to take shelter. Use it to silence it; then only redstone sounds it."],
    [item("storms:tornado_siren")], deps=["radar"], rewards=[levels(2)])
c.q("weathering", *P["weathering"], "Weathering the Storm", [
    "Tornadoes tear blocks loose and throw them: get underground or out of the path. A supercell's hail core hurts anything out in it. Storm lightning strikes the tallest thing around, so put up lightning rods.",
    "",
    "Hurricanes push storm surge up the coast. Blizzards drift snow deep and hide everything a few blocks away; sand storms do the same in the desert. Earthquakes from magnitude 7 split the ground open, down to the void, and big ones near the sea send tsunamis inland. Storm wind shoves anyone flying.",
    "",
    "You can still sleep in Halcyon, except while a tornado is on the ground nearby."],
    [check("Got it")], deps=["siren"], rewards=[levels(2)], icon="storms:tornado_siren")

# What the storms leave behind
c.q("endermen", *P["endermen"], "Charged Endermen", [
    "Lightning that strikes an enderman charges it, and charged endermen wander out of thunderstorms on their own. Unlike ordinary endermen they don't mind the rain. They have 60 health, hit for 10, and drop a Charged Ender Pearl when a player kills them, and one more for each level of Looting, at best.",
    "",
    "Powah's Energizing Orb charges ordinary ender pearls too, for 500,000 FE each, and takes them from pipes, so you can make the rest at home.",
    "",
    "The Weather Controller takes two pearls and the Anchor two more."],
    [kill("storms:charged_enderman"), item("storms:charged_ender_pearl", 4)], deps=["storm_core"], rewards=[levels(3)],
    icon="storms:charged_ender_pearl")
c.q("hail", *P["hail"], "Hailstones", [
    "Hail falls from a supercell's hail core, the darkest part of the storm. Pick the stones up quickly: they melt within a few minutes, and none land in water. Wear a helmet; big hail hurts.",
    "",
    "Each Storm Core takes two, and the Anchor two more."],
    [item("storms:hailstone", 6)], deps=["cellar"], rewards=[levels(2)])
c.q("rain", *P["rain"], "Bottled Rain", [
    "Hold up an empty glass bottle out in a storm's rain (a supercell's rain core, or a thunderstorm) and use it. Plain rain doesn't count, and a bottle dipped in water is still just water."],
    [item("storms:bottled_rain", 2)], deps=["cellar"], rewards=[levels(2)])
c.q("lightning", *P["lightning"], "Lightning in a Bottle", [
    "Lightning that strikes a creeper charges it. Use an empty glass bottle on a charged creeper to take the charge away from it: it won't thank you, so step back.",
    "",
    "A trident with Channeling, thrown at a creeper in a thunderstorm, calls the lightning down for you. Each Storm Core takes one, and the Anchor one more."],
    [item("storms:lightning_in_a_bottle", 3)], deps=["cellar"], rewards=[levels(3)])
c.q("twisted", *P["twisted"], "Twisted Wood", [
    "When a tornado tears wood away, the logs and planks it was fixed to can be left twisted where they stand: logs into Twisted Logs, planks into Twisted Timber. The ruined towns' wooden houses are full of it after a tornado passes, or build a wooden shack in one's path.",
    "",
    "Mine Twisted Timber for Twisted Planks, or craft a Twisted Log into four. Each Storm Core takes two."],
    [item("storms:twisted_planks", 4)], deps=["cellar"], rewards=[levels(2)])
c.q("shaken", *P["shaken"], "Shaken Sand", [
    "Every earthquake you feel settles some of the sand around you into Shaken Sand (red sand into Shaken Red Sand), so be on a beach or in a desert when the ground shakes. Each Storm Core takes two."],
    [tag(EB + "shaken_sand", 4, "Shaken sand")], deps=["cellar"], rewards=[levels(2)], icon="storms:shaken_sand")
c.q("towns", *P["towns"], "Ruined Towns", [
    "The Meridian's towns stand in ruins across Halcyon, battered by a hundred years of storms. The Waygate stands in the middle of their capital, and the signposts on its platform point the way to the nearest.",
    "",
    "The people who lived there dug storm cellars beside their wells, and Ilse left something in every one of them. Here's a map to the nearest town."],
    [check("Got it")], deps=["radar"], rewards=[levels(2), town_map()], icon="minecraft:cracked_stone_bricks")

# The Storm Core and the Weather Controller
c.q("storm_core", *P["storm_core"], "Storm Core", [
    "Two hailstones, bottled rain, two twisted planks, a Nether Star, lightning in a bottle and two shaken sand: a tiny storm sealed in an orb. The Anchor is built around one, and the Weather Controller around another, so make two."],
    [item("storms:storm_core", 2)], deps=["hail", "rain", "lightning", "twisted", "shaken", C6 + "wither"], rewards=[levels(5)])
c.q("controller", *P["controller"], "Weather Controller", [
    "A Storm Core, four netherite ingots, an End Crystal, two charged ender pearls and a Heart of the Sea.",
    "",
    "It sets the weather in the chunk it stands in: clear, rain, thunderstorm or snowstorm. In Halcyon it can also call a storm (a tornado to watch, a supercell, a hurricane, an earthquake or a tsunami), so you can make your own hail and shaken sand. Back home it can keep your base dry, water your crops, or hold a thunderstorm for charged endermen."],
    [item("storms:weather_controller")], deps=["endermen", C5 + "end_crystal", C4 + "netherite", C1 + "heart"], rewards=[levels(5)], size=1.25)
c.q("harbor", *P["harbor"], "A Safe Harbor", [
    "Set a Weather Controller to clear skies and its chunk is shielded: tornadoes, hail and storm lightning can't touch it. Put one under your Halcyon base, or under the Waygate, and you'll have somewhere safe to stand."],
    [check("Got it")], deps=["controller"], optional=True, rewards=[levels(2)], icon="storms:weather_controller")

# The Anchor and the Maelstrom
c.q("cellar", *P["cellar"], "The Storm Cellar", [
    "Every ruined town but the capital has a storm cellar under its plaza: a hatch beside the well, and a ladder down into a room the Meridian built to outlast any storm. Ilse left a copy of her Schematic in the chest in every one, for whoever came."],
    [item(EB + "schematic_stormeye")], deps=["towns"], rewards=[levels(3)], shape="diamond")
relic_quest(c, "stormeye_anchor", "Stormeye Anchor", *P["relic"], [
    "The Schematic, a Storm Core, two charged ender pearls, two hailstones, lightning in a bottle, a Weather Radar and an Ultimate Control Circuit.",
    "",
    "Wherever you stand is the eye of the storm: wind, hail, storm lightning and earthquakes can't touch you, storms can't blind you, and it pulls you back if you fall into the void.",
    "",
    "Here's a map to the Maelstrom."],
    ["controller", C6 + "ultimate"], rewards=[maelstrom_map()])
c.q("heart", *P["heart"], "The Heart of the Engine", [
    "Walk into the Maelstrom: a hurricane's eyewall and supercells that never end, putting down tornadoes of EF3 and up one after another. You'll see it from far off, under the storm: the hull of the engine that became Entropy, floating over its eye with the broken ring of its plates still circling it.",
    "",
    "The engine's heart is still turning inside that hull, nearly sixty blocks over the crater. Get up to it (fly, or build your way up) and climb in through one of its broken corners. Wearing the Stormeye Anchor you can take the heart bare-handed; anyone else, its storm throws back.",
    "",
    "Once it's out, nothing holds the ring up, so don't be standing under it. And Halcyon's storms die with the heart: the Maelstrom's, and every other one. The sky clears for a day, long enough to open Ilse's vault and get home.",
    "",
    "If another team took the heart before you, or you've lost yours, wear the Anchor and right-click the pedestal in the hall under the crater: a heart will come to you."],
    [item(EB + "engine_heart")], deps=["relic"], rewards=[levels(5)], shape="diamond", size=1.5)
vault_quest(c, 7, *P["vault"], "The Maelstrom", [
    "Ilse's vault is under the wreck. In the scorched crater beneath the hull, stairs between two Meridian pillars lead down to a hall with a pedestal in the middle. Set the Heart of the Engine on it, and the vault's door opens for the Stormeye Anchor."],
    [], ["heart"])
c.q("charged_farm", *P["charged_farm"], "Charged Pearls", [
    "A Weather Controller holding a thunderstorm makes a farm of charged ender pearls possible: charged endermen spawn out in the open there, and drop their pearls only to a player's kill."],
    [item("storms:charged_ender_pearl", 16)], deps=["controller"], optional=True, rewards=[levels(5)])

# Mystical Agriculture's last tiers
c.q("imperium", *P["imperium"], "Imperium", [
    "Four Tertium Essence around a Tertium Crystal (Tertium Essence and Prosperity Shards round the Prudentium Crystal) make an Imperium Essence, and a Prosperity Ingot or Gemstone with two Imperium Essence makes an Imperium Ingot or Gemstone."],
    [item("mysticalagriculture:imperium_essence", 32)], deps=["journal", C6 + "tertium"], rewards=[levels(3)])
c.q("imperium_armor", *P["imperium_armor"], "Imperium Armor", ["The Tertium piece between two Imperium Ingots, with two Imperium Gemstones."],
    [item("mysticalagriculture:imperium_helmet"), item("mysticalagriculture:imperium_chestplate"), item("mysticalagriculture:imperium_leggings"),
     item("mysticalagriculture:imperium_boots")], deps=["imperium", C6 + "tertium_armor"], rewards=[levels(5)])
c.q("supremium", *P["supremium"], "Supremium", [
    "Four Imperium Essence around an Imperium Crystal (Imperium Essence and Prosperity Shards round the Tertium Crystal) make a Supremium Essence, the best there is."],
    [item("mysticalagriculture:supremium_essence", 32)], deps=["imperium_armor"], rewards=[levels(3)])
c.q("supremium_armor", *P["supremium_armor"], "Supremium Armor", [
    "The Imperium piece between two Supremium Ingots, with two Supremium Gemstones. The last of Mystical Agriculture's tiers: dragonsteel comes next."],
    [item("mysticalagriculture:supremium_helmet"), item("mysticalagriculture:supremium_chestplate"), item("mysticalagriculture:supremium_leggings"),
     item("mysticalagriculture:supremium_boots")], deps=["supremium"], rewards=[levels(5)])
c.q("imperium_sword", 3.5, -1.5, "Imperium Sword", [
    "The Tertium sword between two Imperium Ingots, with two Imperium Gemstones."],
    [item("mysticalagriculture:imperium_sword")], deps=["imperium", C6 + "tertium_sword"], rewards=[levels(3)])
c.q("supremium_sword", 7, -1.5, "Supremium Sword", [
    "The Imperium sword between two Supremium Ingots, with two Supremium Gemstones. The last of Mystical Agriculture's swords, and a big step: 24 a hit."],
    [item("mysticalagriculture:supremium_sword")], deps=["supremium", "imperium_sword"], rewards=[levels(3)])
c.q("master_crystal", *P["master_crystal"], "Master Infusion Crystal", [
    "Insanium Essence (see Insanium) and Prosperity Shards round a Supremium Crystal, which is Supremium Essence and Prosperity Shards round the Imperium Crystal. Unlike the tiered crystals it never wears out, and it works for every tier."],
    [item("mysticalagriculture:master_infusion_crystal")], deps=["supremium"], optional=True, rewards=[levels(3)])
# Mystical Agradditions' sixth tier. Optional.
c.q("insanium", 7, 1.5, "Insanium", [
    "Mystical Agradditions adds a sixth tier. Four Supremium Essence round a Supremium Crystal (Supremium Essence and Prosperity Shards round the Imperium Crystal) make Insanium Essence, and two of it with a Prosperity Ingot an Insanium Ingot. Insanium Farmland grows the most of all, and it's the fastest essence farmland for a planter, though a farm of Growth Accelerators is still faster. Its cruxes, set under the farmland, let special seeds grow nether stars, dragon eggs and more."],
    [item("mysticalagradditions:insanium_essence", 16)], deps=["supremium"], optional=True, rewards=[levels(2)])
ch.append(c)

# ---------------------------------------------------------------- 8. Beyond the Sky
# One line, every step in a row (John's call): the dragonsteel armor, the space program (titanium, the suit and its
# modules, the rocket), the Moon, the Meridian lander's Schematic, desh, Ada's workshop and her plans, the fusion
# reactor her Stabilizer's billion FE needs, antimatter, the MekaSuit and its modules, the link home, the Heart's parts,
# the Dynamo Heart, the Stabilizer and the Breach. Above: silicon and the Engineering Station to the rocket, oil and fuel
# to the Moon, and the Moon's sights (air, the infection and its bosses, the autopilot). Below: the dragonsteel weapons
# to the Meka-Tool, the fusion reactor's fuel, frames and lasers from the left, and the Uplink the Heart draws on, off
# the link home (its Flux Controller and Plugs come from chapter 6's Flux Networks).
P = {
    "journal": (0, 0),
    "tablet": (3.5, -1.75),
    "titanium": (3.5, 0),
    "silicon": (5.25, -1.75),
    "suit": (5.25, 0),
    "rocket_parts": (8.75, 0),
    "station": (7, -1.75),
    "oil": (7, -3.25),
    "suit_modules": (7, 0),
    "suit_air": (8.75, 1.75),
    "rocket": (10.5, 0),
    "fuel": (8.75, -3.25),
    "moon": (12.5, 0),
    "desh": (16.25, 0),
    "wireless": (33, 0),
    "lander": (14.5, 0),
    "air": (12.5, -1.75),
    "infection": (14.5, -1.75),
    "heart_of_luna": (14.5, -3.25),
    "autopilot": (16.25, -1.75),
    "cores": (34.75, 0),
    "space_farm": (12.5, -3.25),
    "laboratory": (16.25, -3.25),
    "crawler": (16.25, -4.75),
    "vaccine": (18, -4),
    "relic": (37, 0),
    "vault": (42, 0),
    "uplink": (37, 2),
    "workshop": (18, 0),
    "stabilizer": (39.25, 0),
    "deuterium": (1.75, 3.5),
    "lithium": (1.75, 5.25),
    "polonium": (1.25, 6.75),
    "laser": (0, 8.25),
    "dt_fuel": (3.5, 4.375),
    "fusion": (20, 0),
    "matrix": (20, 1.75),
    "sps": (22, 0),
    "antimatter": (24, 0),
    "nucleosynthesizer": (24, 1.75),
    "dragonsteel_armor": (1.75, 0),
    "mekasuit": (25.75, 0),
    "modules": (27.75, 0),
    "space_modules": (29.5, 0),
    "advanced_space_modules": (31.25, 0),
    "dragonsteel_sword": (1.75, 1.75),
    "disassembler": (3.5, 1.75),
    "meka_tool": (5.25, 1.75),
}
c = chapter(8, "chapter_8_beyond_the_sky", "Beyond the Sky", "Ada Vane's workshop, on the far side of the Moon, and the Breach.", EB + "dynamo_heart")
opening(c, 8, "chapter_7_halcyon/vault", "Ada Vane", [
    "Ada Vane, at last. She closed the lasting seal from inside the Fold, and waits in a stasis cell where time stands still. She isn't asking to be let out. She's asking you to finish Entropy.",
    "",
    "Her workshop is on the far side of the Moon, and her Breach Stabilizer there can open a crack into the Fold, long enough to take a reading of where it is. The Meridian's lander, on the near side, holds the Dynamo Heart's Schematic."], *P["journal"])
C2, C4, C5, C6, C7 = ("chapter_2_root_and_rot/", "chapter_4_ember_and_steam/", "chapter_5_wyrms_hoard/", "chapter_6_half_life/",
                      "chapter_7_halcyon/")

# The space program
c.q("titanium", *P["titanium"], "Titanium", [
    "Stellaris's rockets, suits and machines are titanium. Its ore lies below Y 32, in stone and deepslate, and on the Moon too. Smelt the raw titanium; nine nuggets make an ingot. A titanium tool set sits between iron and diamond."],
    [tag("c:ingots/titanium", 32, "Titanium ingots")], deps=["dragonsteel_armor"], rewards=[levels(1)], icon="stellaris:titanium_ingot")
c.q("silicon", *P["silicon"], "Silicon", [
    "The Crusher turns sand into silicon. Stellaris's Blender (titanium, iron and glass around an Engine Fan) also blends two quartz and a coal into three, and certus quartz dust smelts into it. Any silicon will do."],
    [tag("c:silicon", 8, "Silicon")], deps=["titanium", C4 + "crusher"], rewards=[levels(1)], icon="stellaris:silicon")
c.q("tablet", *P["tablet"], "The Tablet", [
    "Titanium nuggets around a glass pane, over a titanium ingot. It's Stellaris's own guide: every machine, item, mob and rocket part has a page, and the Planets app lists each world's gravity and air. Sneak-use it on a block to open that block's page.",
    "",
    "It also reads the SD Cards hidden in the Moon's ruins. Read in order, they tell what happened up there."],
    [item("stellaris:tablet")], deps=["titanium"], optional=True, rewards=[levels(1)])
c.q("suit", *P["suit"], "Space Suit", [
    "Copper and titanium in every piece; the helmet takes a glass block too.",
    "",
    "Off Earth there's no air, and anything that breathes takes damage every second. Wear all four pieces, with air in the helmet: three protect you from nothing. Your other armor can't hold air (the MekaSuit can, once it has Space Modules), so outside on the Moon you wear this. On its own the suit is life support, not armor: its modules do the rest."],
    [item("stellaris:space_suit_helmet"), item("stellaris:space_suit_chestplate"), item("stellaris:space_suit_leggings"), item("stellaris:space_suit_boots")],
    deps=["titanium"], rewards=[levels(3)])
c.q("station", *P["station"], "Engineering Station", [
    "Two diamonds, four titanium ingots, a crafting table and two silicon. It builds rockets, fits modules to rockets and space suits (the only way to fit them), and plans space stations."],
    [item("stellaris:engineering_station")], deps=["silicon"], rewards=[levels(2)])
c.q("suit_modules", *P["suit_modules"], "Suit Modules", [
    "Fit them in the Engineering Station's Engine Upgrader tab: the suit piece in the left slot and the module in the middle, then take the upgraded piece from the right-hand slot. A piece takes one module of each kind: to add another kind, put the upgraded piece back in the left slot.",
    "",
    "An Oxygen Module (iron and titanium nuggets around glass) goes in the helmet and gives it a 1,200 mB air tank, empty to start: the next quest fills it. You breathe 1 mB a second, twice that sprinting or swimming. A Damage Protection Module (titanium around iron) fits any piece and armors that piece only: one in each of the four makes the whole suit armor. Better tiers take desh."],
    [item("stellaris:space_suit_oxygen_module_tier_1"), item("stellaris:space_suit_damage_protection_module_tier_1")], deps=["suit"], rewards=[levels(2)])
# Filling the helmet, before the first flight: nothing fills it by itself, and only the Electrolyzer makes oxygen
# (Stellaris's ElectrolyzerBlockEntity: water in slot 1, hydrogen out to slot 2 on the left, oxygen to slot 3 on the right).
c.q("suit_air", *P["suit_air"], "Air for the Suit", [
    "Nothing fills the helmet by itself, not even on Earth: you fill it with oxygen, and only an Electrolyzer makes oxygen. Two Cables, two iron ingots, two buckets and three titanium make one. It splits water into hydrogen and oxygen on power.",
    "",
    "1. Power it, and give it water: a bucket or Fluid Cell of water in the second slot from the left along the bottom of its screen, or a Water Pump (a pipe over a bucket over titanium) on a water source next to it.",
    "2. Put the helmet, with its Oxygen Module, in the right-hand slot, and it fills with oxygen (the left-hand slot fills with hydrogen). Every 10 mB of water makes 5 mB of oxygen, so a full helmet takes 2,400 mB.",
    "3. Wear all four pieces. The oxygen bar on your screen shows how much is left.",
    "",
    "Carry more for the trip: a Fluid Cell (titanium and three buckets) fills in the same slot. Holding a full one, right-click the air, and it empties into the helmet you're wearing."],
    [item("stellaris:electrolyzer")], deps=["suit_modules"], rewards=[levels(2)])
c.q("rocket_parts", *P["rocket_parts"], "Rocket Parts", [
    "A Rocket Nose Cone (titanium under redstone), four Rocket Fins (five titanium each) and a Rocket Engine (two iron blocks, redstone and titanium)."],
    [item("stellaris:rocket_nose_cone"), item("stellaris:rocket_fin", 4), item("stellaris:rocket_engine")], deps=["suit_modules"], rewards=[levels(2)])
c.q("rocket", *P["rocket"], "Rocket", [
    "Lay the parts out in the station's Rocket Station tab: the nose cone on top, eight titanium ingots for the hull, the fins at the sides and the engine at the bottom.",
    "",
    "Eight Titanium Plating Blocks in a ring make a launch pad, and placing it builds the whole 3 by 3 platform. Use the rocket on its center. An Antenna (titanium, silicon, redstone and a lightning rod) set into a pad makes it a landing point you can fly back to."],
    [item("stellaris:rocket"), item("stellaris:rocket_launch_pad")], deps=["rocket_parts", "station", "suit_air"], rewards=[levels(5)])
c.q("oil", *P["oil"], "Striking Oil", [
    "Oil isn't a block you dig: it's a reserve hidden in the chunk itself, in about one chunk in 32, anywhere from 10 to 50,000 mB, and it runs dry. The Oil Finder (silicon and titanium nuggets under a redstone torch) shows what's under the chunk you stand in: green is rich, orange small, red nothing.",
    "",
    "A Pumpjack (titanium, iron, a piston and silicon) anywhere in a good chunk pumps it up on power. Place it with care: breaking it gives back everything but the drill.",
    "",
    "It stands three blocks long and two tall, but only the middle block of its bottom row takes power and gives up its oil. Run your cable, Flux Point or pipe to one of that block's two long sides, or up into it from underneath: nothing connects at its ends or on top."],
    [item("stellaris:oil_finder"), item("stellaris:pumpjack")], deps=["silicon"], rewards=[levels(2)])
c.q("fuel", *P["fuel"], "Rocket Fuel", [
    "The Fuel Refinery (titanium, iron, two buckets and a furnace) splits oil into fuel and diesel, half each: fuel comes out of its right side, diesel its left. Diesel runs Stellaris's generators and rover.",
    "",
    "A launch burns 1,000 mB of fuel and the rocket's tank holds 3,000. Fill it, and bring fuel for the trip home. A Fluid Cell (titanium and three buckets) carries 3,000 mB."],
    [item("stellaris:fuel_refinery"), item("stellaris:fuel_bucket")], deps=["oil"], rewards=[levels(3)])
c.q("moon", *P["moon"], "The Moon", [
    "Put the rocket on the pad, climb in, fuel it and start the engine: ten seconds later it lifts off. Above 400 blocks, pick the Moon.",
    "",
    "A lander takes you down with the rocket and your cargo, and it explodes when it lands, hard enough to hurt: come in at full health and away from anything you care about. Take your rocket out of the lander. It's your way home.",
    "",
    "Gravity is a sixth of Earth's. Without air, fire won't burn and crops won't grow. Moon villages hold Aliens, who trade and don't mind the vacuum."],
    [dimension("stellaris:moon", "Land on the Moon")], deps=["rocket", "fuel"], rewards=[levels(5), workshop_map()], size=1.25,
    icon="stellaris:moon_globe")

# On the Moon
c.q("desh", *P["desh"], "Desh", [
    "Desh ore is found only on the Moon, below Y 32. Smelt the raw desh. The Dynamo Heart, Ada's Breach Stabilizer and the suit's better modules all take it."],
    [item("stellaris:desh_ingot", 8)], deps=["lander"], rewards=[levels(3)])
c.q("autopilot", *P["autopilot"], "Soft Landing", [
    "Desh and titanium around a compass. Use it to pick a destination, then fit it to the rocket at the Engineering Station: the rocket flies straight there, and the lander comes down gently instead of exploding. A Cargo Module (desh and titanium around a chest) gives it three rows of hold."],
    [item("stellaris:autopilot_module")], deps=["desh"], optional=True, rewards=[levels(2)])
c.q("desh_seeds", 18, -1.75, "Desh Seeds", [
    "Desh grows too, once you've brought enough home. A Prosperity Seed Base on the Infusion Altar, with four Imperium Essence and four desh blocks on the pedestals, makes Desh Seeds, a fourth-tier crop. Eight Desh Essence make four desh ingots, and every Advanced Space Module takes two."],
    [item("mysticalagriculture:desh_seeds")], deps=["desh"], optional=True, rewards=[levels(3)])
c.q("wireless", *P["wireless"], "A Link to Home", [
    "An Advanced Wireless Hub with a Dimensional Upgrade joins an off-world base to your network at home. The hub takes four netherite ingots, two Dimensional Upgrades, two Eyes of Ender and a Wireless Hub. A Dimensional Upgrade is a Range Upgrade with diamonds, Eyes of Ender and two Advanced Vault Circuits (two Vault Circuits, a diamond, gold and nether quartz make two). What you build up there should feed what you build down here."],
    [item("ironvault:advanced_wireless_hub"), item("ironvault:dimensional_upgrade")], deps=["advanced_space_modules", C4 + "netherite"], rewards=[levels(5)])
c.q("lander", *P["lander"], "The Meridian Lander", [
    "Not the lander you rode down in: the Meridian's own, standing on the Moon's near side, with the Dynamo Heart's Schematic aboard.",
    "",
    "The Meridian lander isn't built yet. Until it is, the Schematic turns up in the chests of Stellaris's lunar outposts: about half of them hold it."],
    [item(EB + "schematic_dynamo_heart")], deps=["moon"], rewards=[levels(3)], shape="diamond")
c.q("air", *P["air"], "Air to Breathe", [
    "An Oxygen Distributor (titanium and silicon around an Engine Fan) fills a sealed room with air, so you can take the helmet off. The room must be closed to the sky (a glass roof counts), fit within 3 by 3 chunks, and hold no more than 50,000 blocks of air. Oxygen Propagators carry it further.",
    "",
    "It needs power and oxygen. Set it beside your Electrolyzer, which pushes its oxygen into machines next to it, or pipe the oxygen over, or empty a Fluid Cell of oxygen into its top slot. Its bottom slot fills a helmet or Fluid Cell from its tank, so it's a refilling station too."],
    [item("stellaris:oxygen_distributor")], deps=["moon"], rewards=[levels(3)])
c.q("space_farm", *P["space_farm"], "Space Farm", [
    "Titanium, silicon and a flower pot. Use dirt on one Space Farm and water on another beside it, and the dirt turns to farmland that grows crops in vacuum. Plant, then harvest with a hoe: they replant themselves, no air needed."],
    [item("stellaris:space_farm", 2)], deps=["air"], optional=True, rewards=[levels(1)])
c.q("infection", *P["infection"], "The Infection", [
    "Most of what lives on the Moon carries an infection. Lunar Parasites latch on and pass it to you, and so do the Parasite Villagers. It takes a point of health at random every few seconds for as long as it lasts, and milk won't clear it. Treat it as a reason to turn back.",
    "",
    "Parasites are far more common underground. Kill one yourself and it drops a Parasite, which the Laboratory needs. Don't carry them long: after five minutes in your inventory a Parasite starts infecting you, and keeps at it until you put it away. Load them into a Pathogen Storage Cell or keep them in a chest."],
    [kill("stellaris:lunar_parasite"), item("stellaris:parasite")], deps=["moon"], rewards=[levels(2)], icon="stellaris:parasite")
c.q("laboratory", *P["laboratory"], "The Laboratory", [
    "Titanium, glass bottles, glass and a crafting table. A Pathogen Storage Cell is four titanium and four amethyst: right-click with it to load every Parasite you carry, up to 500, and they're safe in it. Put the cell in the Laboratory and research it: a run takes 30 seconds and empties the cell whether it works or not.",
    "",
    "Your first run always works. After that, each stage takes 100 parasites more than the last to be sure of (100, then 200, 300 and 400), and fewer give that share of a chance: 150 parasites at the 200 stage is three in four. Each stage reached gives an SD Card and shows one more of the vaccine's four ingredients in the Laboratory's Vaccine tab.",
    "",
    "The research only shows the recipe. The vaccine works without it, if you already know what goes in."],
    [item("stellaris:laboratory"), item("stellaris:pathogen_storage_cell")], deps=["infection"], optional=True, rewards=[levels(2)])
c.q("crawler", *P["crawler"], "Star Crawler Mother", [
    "A plated beast circles the old sphere on the Moon, where Aliens trade. It has 400 health and heavy armor, so a slow weapon swung hard beats a fast one. Close in it smashes the ground, at range it charges, and sooner or later it leaps and comes down on top of you. It drops the Lunar Crawler Spike Clusters the vaccine needs."],
    [kill("stellaris:star_crawler_boss")], deps=["infection"], optional=True, rewards=[levels(5)], icon="stellaris:star_crawler_boss_trophy")
c.q("heart_of_luna", *P["heart_of_luna"], "Heart of Luna", [
    "Something feeds at the bottom of the Moon's deep lab, and the parasites answer to it. It has 550 health, a ray a shield barely slows, and a roar that leaves an infecting cloud behind: don't stand in it. It turns aside blows aimed at its face, so strike from behind, and twice in the fight it refuses all damage until it has answered."],
    [kill("stellaris:heart_of_luna")], deps=["infection"], optional=True, rewards=[levels(5)], icon="stellaris:heart_of_luna_trophy")
c.q("vaccine", *P["vaccine"], "Vaccine", [
    "In the Laboratory's Vaccine tab: a honey bottle, a Blue Plasma (from the Blue Fish in the Moon's blue lakes), a Lunar Parasite Tooth and a Lunar Crawler Spike Cluster. The tab hides the ingredients you haven't researched yet, but it makes the vaccine from the right four whatever your research. Use it: it clears the infection and makes you immune for good."],
    [item("stellaris:vaccine")], deps=["laboratory", "crawler"], optional=True, rewards=[levels(3)])

# Fusion, antimatter and the MekaSuit
c.q("deuterium", *P["deuterium"], "Heavy Water", [
    "An Electric Pump (a bucket over Infused Alloy and a Steel Casing, on osmium) with a Filter Upgrade (Infused Alloy and tin dust between glass) pumps heavy water from any water. The Electrolytic Separator splits it into deuterium and oxygen: in its screen, set the oxygen to Dumping, so the oxygen never fills it up and stops the deuterium."],
    [item("mekanism:electric_pump"), item("mekanism:upgrade_filter")], deps=["journal", C4 + "separator"], rewards=[levels(2)])
c.q("lithium", *P["lithium"], "Lithium and Tritium", [
    "A Thermal Evaporation Plant: a hollow tower of Thermal Evaporation Blocks (steel and copper), four wide and three to eighteen tall, with a Controller and Valves in its walls. Water in, brine out; brine in, liquid lithium out. The hotter it runs, the faster: an Advanced Solar Generator on each of its four top corners heats it while the sun is up.",
    "",
    picture("thermal_evaporation"),
    "",
    "Three plants at full height, each crowned with four solar generators. The lines are chunk borders: the whole set sits inside one chunk, so it always loads as one. Each plant's floor is solid and the rest of its inside is open all the way up: a stray floor partway up keeps a plant from forming. If one won't form, right-click it with a Configurator and it says why.",
    "",
    "The Rotary Condensentrator turns the lithium into gas, and the Solar Neutron Activator turns that into tritium."],
    [item("mekanism:thermal_evaporation_controller"), item("mekanism:thermal_evaporation_valve", 2), item("mekanism:thermal_evaporation_block", 16)],
    deps=["journal", C6 + "condensentrator", C6 + "activator"], rewards=[levels(3)])
c.q("polonium", *P["polonium"], "Polonium Pellets", [
    "Each fusion reactor frame takes a polonium pellet: four pellets, four Atomic Alloy and a Steel Casing make four frames, and the reactor wants a great many. Each pellet is 1,000 mB of polonium, which the activator makes from 10,000 mB of nuclear waste. Keep the fission reactor running."],
    [item("mekanism:pellet_polonium", 16)], deps=["journal", C6 + "waste"], rewards=[levels(3)])
c.q("laser", *P["laser"], "Lasers", [
    "A Laser takes Reinforced Alloy, two Energy Tablets, a Steel Casing and a diamond. Aim lasers into a Laser Amplifier (steel around an Energy Cube and a diamond), which stores their charge and fires it on a redstone signal.",
    "",
    "It fires into the reactor through a Laser Focus Matrix (Reactor Glass around a redstone block) set in the reactor's wall. Reactor Glass is lead, enriched iron and glass."],
    [item("mekanism:laser", 3), item("mekanism:laser_amplifier"), item("mekanismgenerators:laser_focus_matrix")],
    deps=["journal", C2 + "energy_cube", C5 + "reinforced"], rewards=[levels(3)])
c.q("dt_fuel", *P["dt_fuel"], "D-T Fuel", [
    "The Chemical Infuser combines deuterium and tritium into D-T fuel. A Hohlraum (four gold dust infused with carbon), filled with D-T fuel and set in the reactor controller, lights the reactor when the laser fires into it. Once it's burning, keep the fuel coming."],
    [item("mekanismgenerators:hohlraum")], deps=["deuterium", "lithium"], rewards=[levels(2)])
# Pictures: John's screenshot of his reactor and its fuel plant in one chunk, then fusion_art.py's layers.
c.q("fusion", *P["fusion"], "Fusion", [
    picture("fusion_built"),
    "A finished reactor, and the plant that fuels it, all in a single chunk.",
    "",
    "A fusion reactor, ignited by a laser. This is the power plant the rest of the story runs on.",
    "",
    "It fills a 5 by 5 by 5 space, but it isn't a box: every side is a diamond. On each side, the middle five blocks, in a plus shape, take the parts below; the eight blocks in a ring round them must be Fusion Reactor Frames; the corners stay empty. So does the inside, 3 by 3 by 3. Built a layer at a time:",
    "",
    picture("fusion_layers"),
    "",
    "- The Reactor Controller (frames, two Ultimate Control Circuits, glass panes and a chemical tank) goes in the very middle of the top.",
    "- Reactor Ports (frames around an Ultimate Control Circuit), which take the fuel in and send the power out, go in any of the plus-shaped spots, and so does the Laser Focus Matrix your laser fires through.",
    "- Fill the other plus-shaped spots with Reactor Glass, far cheaper than frames. Structural Glass won't join a reactor.",
    "",
    "The rings take 36 frames (four Atomic Alloy and four polonium pellets round a Steel Casing make four). Bring 28: this quest gives you the other 8. Then charge the amplifier, put the filled Hohlraum in the controller and fire.",
    "",
    "Keeping it fed. At its top injection rate, 98, the reactor burns 49 mB of deuterium and 49 mB of tritium every tick. Pipe each into a Reactor Port and it mixes them itself: D-T fuel is only for the Hohlraum.",
    "",
    "- Deuterium: Electric Pumps over water, each with a Filter Upgrade, without which it pumps plain water. A pump makes 10 mB of heavy water each time it runs; fully upgraded it runs every tick, so five pumps keep up. Pipe the heavy water into Electrolytic Separators: two heavy water make two deuterium and one oxygen.",
    "- Set up each separator in its screen: the button beside the oxygen gauge to Dumping, so the oxygen is thrown away and never fills it up and stops it, and in its side configuration, the face your Pressurized Tube touches to put out deuterium, with Eject on.",
    "- Tritium: the evaporation plants' liquid lithium, made a gas in a Rotary Condensentrator, then tritium in Solar Neutron Activators. They only work under open sky by day, so keep a tank of tritium to carry the reactor through the night.",
    "",
    "Every machine in the plant that takes upgrades, the pumps, separators and condensentrators, needs all eight Speed Upgrades and all eight Energy Upgrades: anything less can't keep up with 98. (With seven Speed Upgrades a pump runs only every other tick.)"],
    [item("mekanismgenerators:fusion_reactor_controller"), item("mekanismgenerators:fusion_reactor_frame", 28), item("mekanismgenerators:fusion_reactor_port", 2)],
    deps=["workshop", "dt_fuel", "polonium", "laser", C6 + "ultimate"], rewards=[levels(10)], size=1.25)
c.q("matrix", *P["matrix"], "The Induction Matrix", [
    "Mekanism's biggest battery. A fusion reactor makes far more power than you'll use between big jobs, and this keeps it until you need it.",
    "",
    picture("matrix_layers"),
    "",
    "It's a box, from 3 to 18 blocks on a side, and it doesn't have to be a cube. Its edges are Induction Casing (four steel round an Energy Tablet make four), and its faces are glass or more casing.",
    "",
    "- Induction Ports (four casings round an Elite Control Circuit make two) go anywhere in the faces, but not on the edges, and power only passes through them. One takes power in. Sneak and right-click the other with a Configurator to set it to output.",
    "- Induction Cells, inside, are how much it holds: 3.2 billion FE for a Basic one, 26 billion for an Advanced, 205 billion for an Elite and 1,600 billion for an Ultimate.",
    "- Induction Providers, inside with them, are how fast it fills and drains, however much room it has left: 0.1M FE/t for a Basic one, 0.8M for an Advanced, 6.6M for an Elite and 52.4M for an Ultimate.",
    "",
    "It needs at least one of each. They go in any order, gaps are fine, and what you add counts together: two Ultimate Providers move 105M FE/t.",
    "",
    "Both start from lithium dust, which a Chemical Crystallizer makes from your lithium gas, and each tier takes four of the one below. That's steep, so make one Ultimate Provider and this quest gives you two more: enough, with your own, for 157M FE/t. The matrix in the picture has room for all three."],
    [item("mekanism:induction_casing", 32), item("mekanism:induction_port", 2), item("mekanism:basic_induction_cell"), item("mekanism:ultimate_induction_provider")],
    deps=["fusion"], optional=True, rewards=[levels(5)], icon="mekanism:induction_port")
c.q("sps", *P["sps"], "The Supercritical Phase Shifter", [
    "The SPS turns polonium into antimatter. Its casings take plutonium, polonium and HDPE; its coil, a Laser.",
    "",
    "It fills a 7 by 7 by 7 space, and every side is a rounded square: a ring of SPS Casing round a 5 by 5 of open spots, with the corners cut off. The inside stays empty, but for the coil. Fill the open spots with glass (Structural or Reactor Glass, far cheaper than casing), but for three SPS Ports, all on the front:",
    "",
    picture("sps_layers"),
    "",
    "- Power: the port in the very middle of the front, with the Supercharged Coil right behind it, inside. Only a port with a coil passes power on.",
    "- Polonium: a port low in the front's corner, where pipes along the ground reach it.",
    "- Antimatter: a port on the same bottom row, with a block between them, so their tubes don't join. Sneak and right-click it with a Configurator to set it to output.",
    "",
    "The rings take 60 casings. Bring 40, two ports and the coil: this quest gives you the other 20 casings and the third port."],
    [item("mekanism:sps_casing", 40), item("mekanism:sps_port", 2), item("mekanism:supercharged_coil")],
    deps=["fusion", C6 + "plastics"], rewards=[levels(5)], icon="mekanism:sps_casing")
c.q("antimatter", *P["antimatter"], "Antimatter", [
    "Pipe polonium into the SPS's polonium port and power into the port with the coil, and antimatter gathers inside, coming out of the output port. A Chemical Crystallizer turns 1,000 mB of antimatter into a pellet.",
    "",
    "A pellet's worth takes 10,000 mB of polonium, as much as ten polonium pellets hold, and 100 billion FE: about four minutes of a fusion reactor's whole output.",
    "",
    "Each MekaSuit piece takes an antimatter pellet. Make one and this quest gives you three more: enough for a whole suit."],
    [item("mekanism:pellet_antimatter")], deps=["sps"], rewards=[levels(5)])
c.q("nucleosynthesizer", *P["nucleosynthesizer"], "Antiprotonic Nucleosynthesizer", [
    "Four Atomic Alloy, two antimatter pellets, two Ultimate Control Circuits and a Steel Casing. Fed antimatter and a great deal of power, it turns common things into rare ones: diamonds, echo shards, Hearts of the Sea, Wither skeleton skulls, even a dragon egg."],
    [item("mekanism:antiprotonic_nucleosynthesizer")], deps=["antimatter"], optional=True, rewards=[levels(3)])
c.q("dragonsteel_armor", *P["dragonsteel_armor"], "Dragonsteel Armor", [
    "Each piece is the Supremium piece with dragonsteel ingots around it, filling the gap in the usual recipe. Fire, ice or lightning: any element will do, and you can mix them. The enchantments come along.",
    "",
    "Dragonsteel takes a dragonforge and a dragon to fire it (the Wyrm's Hoard shows how)."],
    [tag(EB + "dragonsteel_helmet", 1, "A dragonsteel helmet"), tag(EB + "dragonsteel_chestplate", 1, "A dragonsteel chestplate"),
     tag(EB + "dragonsteel_leggings", 1, "Dragonsteel leggings"), tag(EB + "dragonsteel_boots", 1, "Dragonsteel boots")],
    deps=["journal", C7 + "supremium_armor", C5 + "dragonsteel"], rewards=[levels(5)], icon="iceandfire:dragonsteel_fire_chestplate")
c.q("dragonsteel_sword", *P["dragonsteel_sword"], "Dragonsteel Sword", [
    "Two dragonsteel ingots over the Supremium sword, where the hilt goes. Each element adds its own: fire sets what it hits alight, ice freezes it, lightning shocks it."],
    [tag(EB + "dragonsteel_sword", 1, "A dragonsteel sword")], deps=["dragonsteel_armor", C7 + "supremium_sword"], rewards=[levels(3)],
    icon="iceandfire:dragonsteel_fire_sword")
c.q("disassembler", *P["disassembler"], "Atomic Disassembler", [
    "Mekanism's recipe, with your dragonsteel sword in the middle: four Infused Alloy, an Energy Tablet, two Atomic Alloy and a Refined Obsidian Ingot around it. It keeps the sword's enchantments and name.",
    "",
    "It runs on power. Empty, it hits for 4; charged, for 32. It digs too, and Mekanism won't let it take enchantments at a table, but an anvil puts sword enchantment books on it."],
    [item("mekanism:atomic_disassembler")], deps=["dragonsteel_sword"], rewards=[levels(3)])
c.q("mekasuit", *P["mekasuit"], "The MekaSuit", [
    "Each piece is the dragonsteel piece in the middle, HDPE sheets around it, an Ultimate Control Circuit, polonium pellets and an antimatter pellet. The enchantments come along.",
    "",
    "Powered, the suit blocks the damage itself. It can't hold air until it has Space Modules, one in every piece. Keep it charged: the Dynamo Heart will help."],
    [item("mekanism:mekasuit_helmet"), item("mekanism:mekasuit_bodyarmor"), item("mekanism:mekasuit_pants"), item("mekanism:mekasuit_boots")],
    deps=["antimatter"], rewards=[levels(10)], size=1.25)
c.q("meka_tool", *P["meka_tool"], "The Meka-Tool", [
    "The next step of the sword chain: Mekanism's recipe, with your Atomic Disassembler in the middle (polonium pellets, Ultimate Control Circuits, HDPE sheets, a Configurator and a Basic Induction Cell around it). It keeps the Disassembler's enchantments and name, and an anvil puts sword enchantments on it as it does on the Disassembler.",
    "",
    "Charged, it hits as hard as the Disassembler, 32; Attack Amplification Units take it to 64. It digs anything, and takes modules at the Modification Station. At the end, the Eternal Forge makes the Eternal Blade from it."],
    [item("mekanism:meka_tool")], deps=["disassembler"], rewards=[levels(5)])
c.q("modules", *P["modules"], "MekaSuit Modules", [
    "The Modification Station (HDPE, a chest, two Ultimate Control Circuits, a Steel Casing and a polonium pellet) fits modules to the MekaSuit. Every module starts from a Module Base (HDPE, tin and bronze nuggets). The Gravitational Modulating Unit gives flight; the Hydraulic Propulsion Unit, big jumps; the Magnetic Attraction Unit pulls in what you drop."],
    [item("mekanism:modification_station"), item("mekanism:module_base", 4)], deps=["mekasuit"], rewards=[levels(3)])
c.q("space_modules", *P["space_modules"], "Space Modules", [
    "A whole space suit makes four: the helmet over an Electrolytic Core, the chestplate and leggings either side, the boots below and a Module Base in each corner. The suit needs no modules of its own. Fit one Space Module in every MekaSuit piece at the Modification Station.",
    "",
    "With all four in, the helmet holds 30 minutes of air, half that sprinting. It fills again in half a minute anywhere there's air: on Earth, or in a room an Oxygen Distributor fills. The MekaSuit's HUD shows how much is left."],
    [item(EB + "space_module", 4)], deps=["modules"], rewards=[levels(5)])
c.q("advanced_space_modules", *P["advanced_space_modules"], "Advanced Space Modules", [
    "Each takes two Space Modules side by side, with desh in the corners, HDPE sheets above and below and a polonium pellet in the middle: eight Space Modules for a whole suit, two space suits' worth. Desh is found only on the Moon, so you'll make the first trip on the Space Modules' air. Take the Space Modules out at the Modification Station and fit these instead, one in every piece.",
    "",
    "With all four in, the suit makes its own air from power: 4,000 J a breath, one breath a second, twice that sprinting, from whichever piece holds the most. A full suit with no Energy Units makes about four and a half hours of air, and with the Dynamo Heart topping it up, as long as you like. When the power runs out, so does the air: in the Breach, Entropy drains it."],
    [item(EB + "advanced_space_module", 4)], deps=["space_modules"], rewards=[levels(5)])

# The Uplink and the Stabilizer
c.q("uplink", *P["uplink"], "The Uplink", ["It's yours once you place it. It takes any power fed into it, on any side and with no cap, into your reserve (twenty billion FE at most), and the Dynamo Heart draws on that reserve wherever you are, in any dimension. Every Uplink you place feeds the same reserve. Use one to see your reserve and how much is coming in.",
    "",
    "Keep its chunk loaded while you're away, or nothing reaches it."],
    [item(EB + "uplink")], deps=["wireless", C6 + "flux_network"], rewards=[levels(5)])
c.q("workshop", *P["workshop"], "Ada's Workshop", [
    "Ada's workshop stands on the Moon's far side, where the map from your landing shows: a plated hall, and in front of it a round pad open to the sky. Her plans for the Breach Stabilizer are in the chest on her bench.",
    "",
    "The pad is the one place the Stabilizer can reach the Fold from. Come back to it with the Stabilizer and the power to run it."],
    [item(EB + "stabilizer_plans")], deps=["desh"], rewards=[levels(3)], shape="diamond")
c.q("stabilizer", *P["stabilizer"], "Breach Stabilizer", ["Ada's machine for opening a crack into the Fold, long enough to read where it is: her plans (they come back), desh, two Teleportation Cores, an antimatter pellet and an Ultimate Control Circuit. It needs a billion FE to open the crack, and it only reaches the Fold from her pad."],
    [item(EB + "breach_stabilizer")], deps=["relic"], rewards=[levels(5)])

# The Dynamo Heart and the Breach
c.q("cores", *P["cores"], "The Heart's Parts", [
    "An antimatter pellet, two Teleportation Cores, two Energy Tablets, a Dimensional Upgrade and two desh ingots."],
    [item("mekanism:pellet_antimatter"), item("mekanism:teleportation_core", 2), item("mekanism:energy_tablet", 2), item("ironvault:dimensional_upgrade"),
     item("stellaris:desh_ingot", 2)], deps=["wireless"], rewards=[levels(3)])
relic_quest(c, "dynamo_heart", "Dynamo Heart", *P["relic"], [
    "The Schematic, an antimatter pellet, two Teleportation Cores, two Energy Tablets, a Dimensional Upgrade and two desh ingots.",
    "",
    "It draws power from your Uplink into your worn armor and held items, in any dimension."],
    ["cores", "uplink"])
vault_quest(c, 8, *P["vault"], "The Breach", [
    "Take the Stabilizer to Ada's workshop, set it in the middle of her pad and charge it: a billion FE, and room over it for the crack, three blocks across and six up. Use it, and use it again to confirm, and the Breach opens. Hold it for five minutes while the reading completes, and keep the Stabilizer fed: the reading takes 250k FE a tick, and stops while it's short. Entropy drains every machine, battery and worn item nearby and sends its constructs through; only the Dynamo Heart keeps your gear running, and Advanced Space Modules make no air without power.",
    "",
    "The crack is narrow, and only a sliver of each of Entropy's constructs squeezes through: a few good hits break one. What waits in the Fold is whole, and nothing you carry now will break that. They go for the Stabilizer, and any of them within four blocks of it wears it down. Hit one and it comes after you instead for ten seconds. Their hits are as hard as ever, so keep the MekaSuit charged. If the Stabilizer gives out, the crack snaps shut and the reading starts over. When the reading completes, the crack closes, they crumble, and the Stabilizer prints the card.",
    "",
    "Through the crack you'll see Ada's stasis cell, whole and lit. The reading gives you the Fold's coordinates, and unseals the hatch in the workshop's floor beside her burned-out Stabilizer. Her bunker is down the ladder, and her vault at the end of it."],
    [item(EB + "fold_coordinates")], ["stabilizer"])
ch.append(c)

# ---------------------------------------------------------------- 9. The Deep Archive
# One line, every step in a row (John's call): the Deep Dark, how to move unheard, the survey camp's Schematic, a
# column of the Lens's parts (refined glowstone, tinted glass, a sculk sensor, golden carrots, glow ink), the Lens,
# the Warden (its tendril opens the sculk lock before the vault door: John's idea), and the Archive. The last heart
# canisters sit above the Warden. After the Archive: echo shards and the recovery compass, the Stellar Disk off them
# (its Netherite Chips beside it), the sculk farm and the trims. Under the journal, the Advanced Autocrafter.
P = {
    "deep_dark": (1.75, 0),
    "camp": (5.25, 0),
    "sensor": (7, 0),
    "softly": (3.5, 0),
    "glowstone": (7, -3),
    "tinted": (7, -1.5),
    "carrot": (7, 1.5),
    "glow_ink": (7, 3),
    "relic": (9.25, 0),
    "vault": (14, 0),
    "warden": (11.5, 0),
    "blue_canister": (11.5, -2),
    "soul_canister": (13.25, -2.5),
    "echo": (16.75, 0),
    "recovery": (18.5, 0),
    "sculk": (16.75, 3.25),
    "trims": (16.75, 4.75),
    "netherite_disk": (16.75, 1.75),
    "stellar_disk": (18.5, 1.75),
    "advanced_autocrafter": (1.75, 4.75),
    "upgrades": (3.5, 4.75),
    "job_requester": (3.5, 6.25),
}
c = chapter(9, "chapter_9_deep_archive", "The Deep Archive", "Dov Arkell's Archive, inside an ancient city.", EB + "lumen_lens")
opening(c, 9, "chapter_8_beyond_the_sky/vault", "Dov Arkell", [
    "Dov kept the Meridian's records in the Archive, inside an ancient city, where the sculk listens and the Warden comes for anyone who makes a sound. The plans for the Eternal Forge are there, and the last page of the Codex.",
    "",
    "His Schematic is at the Meridian's survey camp on the Deep Dark's edge. The Lumen Lens he built lets you see in the dark and walk unheard."])
C1, C4, C6, C7 = "chapter_1_salt_and_iron/", "chapter_4_ember_and_steam/", "chapter_6_half_life/", "chapter_7_halcyon/"

# The Deep Dark
c.q("deep_dark", *P["deep_dark"], "The Deep Dark", [
    "The Deep Dark lies far below the mountains, under Y 0, carpeted in sculk, and the ancient cities are in it. An Explorer's Compass set to ancient cities points the way."],
    [biome("minecraft:deep_dark", "Find the Deep Dark")], deps=["journal"], rewards=[levels(3)],
    icon="minecraft:sculk_shrieker")
c.q("camp", *P["camp"], "The Survey Camp", [
    "The Meridian surveyed every ancient city from a camp just outside it, on the cave floor where nothing of the city stands: a gray canvas tent, a cold campfire, supply barrels and a surveyor's tripod, with soul lanterns on posts. Dov left his Schematic in the chest at the back of the tent when they pulled out.",
    "",
    "Find an ancient city, and look around its edges for the lanterns."],
    [item(EB + "schematic_lumen_lens")], deps=["softly"], rewards=[levels(2)], shape="diamond")
c.q("sensor", *P["sensor"], "Sculk Sensors", [
    "A sculk sensor hears every vibration nearby (a footstep, a door, an arrow landing) and gives a redstone signal. It only drops whole to a Silk Touch tool. The Lens takes one."],
    [item("minecraft:sculk_sensor")], deps=["camp"], rewards=[levels(2)])
c.q("softly", *P["softly"], "Treading Softly", [
    "Sneaking makes no vibrations, and wool soaks them up: walk on carpet and nothing hears you. A sculk shrieker that hears you sends out a warning and covers you in Darkness, and at the fourth warning the Warden digs its way up.",
    "",
    "Ancient city chests hold Swift Sneak, an enchantment for leggings that lets you sneak at nearly a walk."],
    [check("Got it")], deps=["deep_dark"], rewards=[levels(1)], icon="minecraft:sculk_shrieker")

# Light in the dark
c.q("glowstone", *P["glowstone"], "Refined Glowstone", [
    "Glowstone dust, from the Nether's ceilings, pressed with osmium in the Osmium Compressor makes Refined Glowstone. The Lens takes two."],
    [item("mekanism:ingot_refined_glowstone", 2)], deps=["camp", C6 + "compressor"], rewards=[levels(2)])
c.q("tinted", *P["tinted"], "Tinted Glass", ["A glass block in four amethyst shards makes two tinted glass, which lets no light through. The Lens takes two."],
    [item("minecraft:tinted_glass", 2)], deps=["camp", C1 + "amethyst"], rewards=[levels(1)])
c.q("carrot", *P["carrot"], "Golden Carrots", [
    "A carrot in eight gold nuggets. Brewed into an Awkward Potion it makes a Potion of Night Vision. The Lens takes one."],
    [item("minecraft:golden_carrot", 2)], deps=["camp"], rewards=[levels(1)])
c.q("glow_ink", *P["glow_ink"], "Glow Ink", ["Glow squids live in dark water deep underground, and drop glow ink sacs. The Lens takes one."],
    [item("minecraft:glow_ink_sac")], deps=["camp"], rewards=[levels(1)])
relic_quest(c, "lumen_lens", "Lumen Lens", *P["relic"], [
    "The Schematic, two tinted glass, two Refined Glowstone ingots, a golden carrot, a sculk sensor, a glow ink sac and an Ultimate Control Circuit.",
    "",
    "Night vision, no Darkness or Blindness, and the sculk can't hear you."],
    ["sensor", "glowstone", "tinted", "carrot", "glow_ink", C6 + "ultimate"])
vault_quest(c, 9, *P["vault"], "The Archive", [
    "Find an ancient city. In its middle, near the great portal, deepslate stairs lead down into the Archive's reading room. The sculk has got into it: its shriekers can still call the Warden. Set the Warden's tendril in the sculk lock before the vault door, and the door opens for the Lumen Lens."],
    [], ["warden"])

# The city
c.q("warden", *P["warden"], "The Warden", [
    "The Warden is blind and hunts by sound and smell. It has 500 health, hits through any armor, and its sonic boom goes through walls and shields alike. Even a MekaSuit only softens it.",
    "",
    "To bring one up, take the Lens off by a shrieker: at its fourth warning a Warden digs its way out of the ground. Put the Lens back on, and it can't hear you coming.",
    "",
    "Dov sealed the Archive with a lock that listens for the Warden: every Warden a player kills drops a tendril, and the lock before his vault door opens for nothing else. It drops a Miniature Blue Heart too."],
    [kill("minecraft:warden"), item(EB + "warden_tendril")], deps=["relic"], rewards=[levels(10)], icon="minecraft:sculk_catalyst")
c.q("blue_canister", *P["blue_canister"], "Blue Heart Canister", [
    "The green canister, a Miniature Blue Heart, a block of netherite and an amethyst shard."],
    [item("bhc:blue_heart_canister")], deps=["warden", C6 + "green_canister"], optional=True, rewards=[levels(3)])
c.q("soul_canister", *P["soul_canister"], "Soul Heart Canister", [
    "At a smithing table: a heart as the template, the blue canister, and a Totem of Undying. The last canister there is."],
    [item("bhc:soul_heart_canister")], deps=["blue_canister"], optional=True, rewards=[levels(3)])
c.q("echo", *P["echo"], "Echo Shards", ["Echo shards turn up only in ancient city chests. Eight around a compass make a Recovery Compass."],
    [item("minecraft:echo_shard", 8)], deps=["vault"], rewards=[levels(2)])
c.q("recovery", *P["recovery"], "Recovery Compass", ["It points to where you last died. Down here, that's worth a lot."],
    [item("minecraft:recovery_compass")], deps=["echo"], rewards=[levels(2)])
c.q("sculk", *P["sculk"], "Sculk", [
    "A sculk catalyst (mine it with Silk Touch) spreads sculk whenever something dies nearby, and the sculk soaks up the experience. Set one by your mob farm."],
    [item("minecraft:sculk_catalyst"), item("minecraft:sculk", 64)], deps=["vault"], optional=True, rewards=[levels(5)])
c.q("trims", *P["trims"], "Ward and Silence", [
    "Ancient city chests hold the Ward armor trim, and very rarely Silence, the rarest of them all. Seven diamonds and cobbled deepslate copy a template."],
    [item("minecraft:ward_armor_trim_smithing_template")], deps=["vault"], optional=True, rewards=[levels(2)])

# The records
c.q("netherite_disk", *P["netherite_disk"], "Bigger Disks", [
    "Each storage chip is three chips of the tier below with a circuit, redstone and the tier's material: iron, gold, diamond, then netherite (diamonds and a netherite ingot). Iron takes a Vault Circuit; the rest take an Advanced Vault Circuit (two Vault Circuits, a diamond, gold and nether quartz make two). A Netherite Storage Disk holds 262,144 items of 256 kinds. Sneak-use an empty disk in the air to get its parts back."],
    [item("ironvault:netherite_storage_disk")], deps=["journal", C4 + "netherite"], rewards=[levels(3)], hide_lines=True)
c.q("stellar_disk", *P["stellar_disk"], "Stellar Disks", [
    "Three Netherite Chips, four End Crystals, a Nether Star and a Stellar Vault Circuit (two Advanced Vault Circuits, two of the city's Echo Shards and netherite scrap) make a Stellar Chip, and its disk holds 1,048,576 items of 512 kinds. Galactic and Cosmic chips go further still. A Fluid Disk Housing (copper, a glass pane and a bucket) makes a fluid disk from the same chip instead."],
    [item("ironvault:stellar_storage_disk")], deps=["echo", "netherite_disk", C6 + "wither", "chapter_5_wyrms_hoard/end_crystal"], rewards=[levels(5)])
c.q("advanced_autocrafter", *P["advanced_autocrafter"], "Advanced Autocrafter", [
    "Its upgrade kit takes four netherite ingots, an End Crystal, a Nether Star, two Advanced Vault Circuits and an Autocrafter; sneak-use it on a placed Autocrafter. It crafts four times as fast, works on up to four steps of a job at once, and queues 32 jobs."],
    [item("ironvault:advanced_autocrafter")], deps=["journal", C4 + "netherite"], rewards=[levels(3)])
c.q("upgrades", *P["upgrades"], "Speed and Stacks", [
    "Up to four Speed Upgrades (redstone and sugar around a Vault Circuit) make the Advanced Autocrafter up to five times as fast. Up to four Stack Upgrades (redstone, iron and chests around a Vault Circuit) each open another row of patterns, up to 45."],
    [item("ironvault:speed_upgrade"), item("ironvault:stack_upgrade")], deps=["advanced_autocrafter"], rewards=[levels(2)])
c.q("job_requester", *P["job_requester"], "Keeping Stock", [
    "A Job Requester (ferrite, a comparator, Vault Circuits, a Terminal and a clock) keeps items in stock by asking the Autocrafters for jobs. It crafts nothing itself, so the network needs patterns for everything it asks for. Keep circuits, alloys and pellets on hand for the Forge."],
    [item("ironvault:job_requester")], deps=["advanced_autocrafter"], optional=True, rewards=[levels(2)])
ch.append(c)

# ---------------------------------------------------------------- Finale
c = Chapter("finale_the_fold", "finale_the_fold", "The Fold", "Forge the Eternal Blade, open the Gate, and finish Entropy.", EB + "eternal_blade", 10)
c.hidden = True
c.q("coordinates", 0, 0, "Where the Fold Is", [
    "You have the Fold's coordinates from the Breach and the Forge's plans from the Archive, and the Codex is complete. Everything from here is a production goal: Eternium, the armor, the Blade and the Gate."],
    [item(EB + "fold_coordinates"), item(EB + "forge_plans")], deps=["chapter_9_deep_archive/vault"], rewards=[chapter_reached(10)],
    shape="rsquare", size=1.5, hide=True)
c.q("second_set", 2.5, -2.5, "The Forge's Key", [
    "The Eternal Forge only works with a full set of Relics mounted in it, and stops whenever one comes off. Keep wearing your first set; make a second one for the Forge. The Schematics came back, so nobody replays a chapter."],
    [item(EB + r) for r in ("tidewalkers_astrolabe", "purity_censer", "last_breath_locket", "ember_core", "skyward_gyroscope",
                            "leadheart_filter", "stormeye_anchor", "dynamo_heart", "lumen_lens")],
    deps=["coordinates"], rewards=[levels(10)])
c.q("blend", 2.5, 0, "Eternium Blend", ["Craft the Blend from the pattern in the Codex. Then automate it."],
    [item(EB + "eternium_blend")], deps=["coordinates"], rewards=[levels(5)])
c.q("forge", 5, -1, "The Eternal Forge", [
    "A 3 by 3 by 3 cube. Its front is nine Relic Mounts. Behind them, Forge Casing all round a Block of Nether Star, with a Power Port in the middle of the left side, the Forge Interface in the middle of the top, and the Eternal Forge itself at the back of the right side. Casing is netherite and refined obsidian round an Ultimate Control Circuit, four at a time; every other part is a casing and one thing more, and the plans come back.",
    "",
    "Use the Forge to see what's missing. Once the cube is whole its seams light up. Set your second set of Relics on the mounts, one each. Use a mount with an empty hand to take its Relic back.",
    "",
    "Inside it's a 3 by 3 crafting grid that runs on FE. Power goes in through the Power Port on the left, with no cap, and the Forge stores up to 36 billion FE, enough for anything it makes, so keep it fed like any machine. Lay a recipe in the grid and press Craft: if the power is stored it's done at once, and if not, the arrow fills as the power comes in. Then take out what it made. Nothing is used up until you press Craft, so a misplaced ingot is safe. JEI shows every recipe, and its + button lays one in the grid.",
    "",
    "Lay a Blend in the middle of the grid with eight netherite ingots round it, and it makes eight Eternium Ingots, for 36 billion FE. To automate it, put a Pattern Provider on the Forge Interface with Blocking and Redstone pulse ticked, and encode a pattern laid out the same way (JEI's + button keeps the layout): it lays each batch in the grid, presses Craft with the pulse, and takes the ingots back."],
    [item(EB + "eternal_forge"), item(EB + "relic_mount", 9), item(EB + "forge_casing", 14), item(EB + "forge_power_port"),
     item(EB + "forge_interface"), item(EB + "nether_star_block")],
    deps=["second_set", "blend"], rewards=[levels(10)])
c.q("eternium", 7.5, -1, "Eternium", ["The only alloy Entropy can't unmake. Each Blend makes eight ingots. The armor and the Blade take 26 for every player, and the team will need 32 more later on, and a Block of Eternium besides."],
    [item(EB + "eternium_ingot", 9), item(EB + "eternium_block")], deps=["forge"], rewards=[levels(10)])
c.q("generator", 7.5, 1.5, "The Eternium Generator", [
    "Optional, and steep: 100M FE/t with no fuel, for a team that wants spare power before the fight. It takes four Blocks of Eternium, a Compressed Nether Star Block, two Compressed Netherite Blocks and two antimatter pellets.",
    "",
    "Right-click it to see how much of that is getting out. If it's less, whatever it feeds can't take it any faster. Mekanism's Induction Matrix, the biggest battery there is, fills only as fast as the Induction Providers inside it allow, however empty it is: 52.4M FE/t for each Ultimate one. That's two for this generator, or three with a fusion reactor feeding it too. Through a Flux Network, give the generator a Flux Plug of its own: two sources on one plug can hold each other back."],
    [item(EB + "eternium_generator")], deps=["eternium"], optional=True, rewards=[levels(10)])
c.q("crown", 10, -3, "The Eternal Crown", ["Lay the Relics you've been wearing in the Forge's grid in chapter order, the way the Blend's squares read, and press Craft: they fuse into the Relic Core, for 36 billion FE (two minutes of a 15M FE/t plant). The set on its mounts stays where it is.",
    "",
    "Then five Eternium Ingots across the top and down the sides, your MekaSuit helmet in the middle and the Relic Core below it make the Crown, for 18 billion FE. It keeps all nine perks, and the helmet's modules, enchantments and power."],
    [item(EB + "eternal_crown")], deps=["eternium"], rewards=[levels(10)])
c.q("armor", 10, -1, "The Eternal Armor", [
    "Forge each piece from its MekaSuit piece, laid in the Forge's grid in the armor's own shape with the MekaSuit piece in its gap: 8 Eternium Ingots round the bodyarmor for the chestplate, 7 round the pants for the leggings, 4 round the boots for the boots. Each takes 18 billion FE, a minute of a 15M FE/t plant, and keeps its MekaSuit piece's modules, enchantments and power. Energy Units don't fit an Eternal piece, so they come back into the grid.",
    "",
    "Wear all four pieces, Crown included, for an energy shield charged through the Uplink. It takes every hit before you do, anywhere, and nothing gets past it until it's drained: a thousand points of damage, five billion FE when full. Nothing in the Overworld comes close to draining it, but Entropy does it in a handful of hits. The Dynamo Heart in the Crown refills the shield from your Uplink reserve, but never faster than 25 points a second (6.25 million FE a tick), so keep at least that much power flowing, and get clear of Entropy when the shield runs low.",
    "",
    "Each piece is a MekaSuit underneath. Fit more at the Modification Station: any module its MekaSuit piece takes, but Energy Units: the modules run on the piece's own power, a billion FE, and on the chestplate the shield's. The shield can't give you air. Off Earth, fit a Space Module in every piece, or you suffocate however full the shield is. The Crown gives creative flight."],
    [item(EB + "eternal_chestplate"), item(EB + "eternal_leggings"), item(EB + "eternal_boots")], deps=["eternium"], rewards=[levels(10)])
c.q("blade", 10, 1, "The Eternal Blade", ["The only weapon that can hurt Entropy, and the top of the sword chain: lay two Eternium Ingots on a Meka-Tool in the Forge's grid, like a sword, and press Craft. It keeps the enchantments your swords have carried up from the first, the Meka-Tool's power, and its modules but those for digging, Energy Units and Attack Amplification, which come back into the grid.",
    "",
    "It holds a billion FE of its own, which the Dynamo Heart refills from your Uplink while it's in your hand, and takes modules at the Modification Station. An Arc Blade Unit lets it strike from a distance: fit one before you face Entropy. With a Teleportation Unit, a sneaking right-click teleports."],
    [item(EB + "eternal_blade")], deps=["eternium"], rewards=[levels(10)], shape="gear", size=2)
c.q("arc_blade_units", 11.25, 1.5, "Arc Blade Units", [
    "The Blade comes without one. Fit an Arc Blade Unit at the Modification Station, and a right-click throws an Arc Blade: 15,000 damage to everything it cuts through, for 100M FE of the Blade's own charge, so ten throws when it's full.",
    "",
    "The Blade takes up to four units, and each one more shortens the rest between throws: a second and a half with one, three quarters of a second with two, half a second with three, and two fifths with four. Each throw still takes 100M FE.",
    "",
    "A unit is a Module Base with two Eternium Ingots beside it, four Charged Ender Pearls at the corners, a Teleportation Core above and an antimatter pellet below."],
    [item(EB + "arc_blade_unit")], deps=["blade"], optional=True, rewards=[levels(5)])
c.q("eternium_furnace", 7.5, -3, "The Eternium Furnace", [
    "Optional, and a luxury: a Netherite Furnace from Iron Furnaces under five Eternium Ingots, forged. It is an Iron Furnaces furnace in every way but these: each slot holds four stacks (256 of most things), and every tick it smelts all of them at once, in every slot, six slots with a Factory Augment; it needs no fuel, and as a factory no power; and as a generator it makes 10,000 FE a tick. It takes every augment the others do, though Speed and Fuel no longer change how fast it cooks.",
    "",
    "Like every Iron Furnaces furnace, it keeps the experience from what it smelts and pays it out when you take from the output. Nothing caps that or waits on it: the only thing that stops a furnace is a full output slot, so pipe the output away, or set a side to push it out."],
    [item(EB + "eternium_furnace")], deps=["eternium"], optional=True, rewards=[levels(5)])
c.q("eternium_tools", 9, -3.75, "Eternium Tools", [
    "Forge each in the Forge's grid in the vanilla tool's shape, with the tool before it where the sticks would go: three Eternium Ingots over a dragonsteel pickaxe of any element (three dragonsteel ingots over your Supremium pickaxe, a wither bone under it), three round a netherite axe, one over a netherite shovel. Each takes 18 billion FE and keeps the old tool's enchantments.",
    "",
    "They dig what netherite does, over twice as fast, and they never wear out."],
    [item(EB + "eternium_pickaxe"), item(EB + "eternium_axe"), item(EB + "eternium_shovel")], deps=["eternium"], optional=True, rewards=[levels(5)])
c.q("paxel", 10, -5, "The Eternium Paxel", [
    "A pickaxe, axe and shovel in one: the Eternium Axe, Pickaxe and Shovel across the top of a crafting grid, two sticks down the middle below. It keeps all three's enchantments.",
    "",
    "It digs, strips logs and makes paths as the three do, and it's a Meka-Tool underneath: at the Modification Station it takes every module the Meka-Tool takes but Energy Units. Charged, it digs as a Meka-Tool does, anything, with its Excavation Escalation, Vein Mining, Silk Touch or Fortune Units. Its power is its own, a billion FE that the Dynamo Heart refills from your Uplink while it's in your hand."],
    [item(EB + "eternium_paxel")], deps=["eternium_tools"], optional=True, rewards=[levels(5)])
c.q("gate", 9, 3.25, "The Fold Gate", [
    "Sixteen blocks in a ring 5 by 5, corners included, standing on end round an opening 3 by 3, like Botania's portal to Alfheim with its corners filled. Fifteen are Eternium Frames; the middle of the bottom row is the Gate Controller. Right-click the Controller to open it: put the Fold Coordinates in its slot, and feed it power on any side. Its screen shows what's wrong with the frame, the charge and the power coming in.",
    "",
    "Opening it takes 90 billion FE. Keeping it open takes 4 million FE every tick. It holds five seconds of that and warns you when it runs low; if the power runs short, the Gate collapses, the Fold throws everyone out, and Entropy recovers. An open Gate keeps its own chunk loaded, but your power plant and your Uplink have to stay loaded too."],
    [item(EB + "eternium_frame", 15), item(EB + "fold_gate_controller")], deps=["eternium"], rewards=[levels(10)])
c.q("fold", 15, 0, "The Fold", [
    "Go through. The Fold is sealed: nothing but the Gate gets you in or out. Ada's lock, behind you when you arrive, takes you back out in front of the Gate.",
    "",
    "Power stops at the seal too, wireless charging included. Only your Uplink reaches through it, to the Dynamo Heart in your Crown, so keep it fed and its chunk loaded, and fill your reserve before you go: 20 billion FE, for your shield first and then the rest of your gear."],
    [dimension(EB + "fold", "Enter the Fold")], deps=["crown", "armor", "blade", "gate"], rewards=[levels(5)], icon=EB + "fold_stone")
c.q("entropy", 17.5, 0, "Entropy", [
    "Step into the arena. Entropy cycles through all nine of its weapons as its health drops, and four crystals on the towers shield it: put them all out within the window, or they light again. At half its health it lights them once more. The more of you there are, the stronger it is.",
    "",
    "Don't stay up on a tower: its top burns anyone who lingers there, and Entropy will punch the tower to shake you off. The beam from its chest crosses the whole arena and then sweeps back, so put a tower between you and it.",
    "",
    "The Crown keeps you safe from what its weapons do to anyone else, but not from standing in their way. Each time one strikes, nobody can fly until it's over (the fall won't hurt), and the ground shows you where not to be: red is about to hurt, pale light is safe. Entropy goes on fighting meanwhile, and so do its Resonators, at least one for each of you. Break yours before you go back to swinging at the big one.",
    "",
    "The last weapon, the Verdict, strikes when it has a tenth of its health left. It kills everyone, however full their shield, and only the Crown's Last Breath Locket brings you back. If yours has already saved you, stop short of that last tenth and stay alive until the gold bar over your food says it's ready.",
    "",
    "When it falls, each player who hit it with the Blade gets one of its Cores."],
    [item(EB + "entropys_core")], deps=["fold"], rewards=[levels(30)], shape="hexagon", size=3)
c.q("ada", 20.5, 0, "Ada Vane", [
    "Her stasis cell opens for one key: a Block of Eternium, offered to its walls once Entropy has fallen.",
    "",
    "Then follow her out. Her last page is waiting on the other side."],
    [item(EB + "final_journal")], deps=["entropy"], rewards=[levels(30)], shape="heart", size=2)
ch.append(c)

# ---------------------------------------------------------------- Epilogue
# After the story: Entropy can be fought again (each time a Gate opens, once Ada is out), and each fall gives every
# player who hit it with the Blade one Core. A Core and an Insanium Block make Creative Essence; Creative Essence and the
# best survival version of the same thing make each creative item, at a crafting table (gen_data.py's CREATIVE_RECIPES).
# The hub leads to Creative Essence, which fans out to two rings: power sources on the inner ring, the rest on the
# outer, each outer line passing between two inner quests. The last quest, behind all sixteen (its lines hidden),
# gives the three creative items that copy items, which nothing makes.
e = Chapter("epilogue", "epilogue", "Epilogue: Pieces of Entropy", "Break Entropy again, and turn its Cores into creative items.",
            EB + "entropys_core", 11)
e.hidden = True
e.q("hub", 0, 0, "Pieces of Entropy", [
    "Entropy can't be destroyed, only broken apart, and its Cores are the pieces that break off. Every time it falls, each player who hit it with the Blade in that fight gets one; anyone who isn't on then gets theirs when they next come on.",
    "",
    "Once Ada is out, Entropy can be fought again. It still feeds on power: the surge that opens a Fold Gate pulls its pieces back together, so every time you open the Gate with the Fold Coordinates in it (a full 90 billion FE charge, then 4 million FE a tick) Entropy is waiting in the arena, whole. If the Gate collapses with no one left fighting it, it falls apart again, with no Cores.",
    "",
    "Each Core becomes one creative item, at a crafting table."],
    [check("Show me")], deps=["finale_the_fold/entropy"], hide=True, shape="hexagon", size=2, icon=EB + "entropys_core")
e.q("essence", 2.5, 0, "Creative Essence", [
    "A Core and an Insanium Block, at a crafting table, make Creative Essence: Mystical Agradditions' last essence, and the start of every creative item.",
    "",
    "Each creative item is Creative Essence and the best survival version of the same thing, at a crafting table. JEI shows them all."],
    [item("mysticalagradditions:creative_essence")], deps=["hub"], shape="diamond", size=1.5, rewards=[levels(10)])
# The Outer Fold (fold/OuterFold in the mod): another way to come by Cores, off to one side.
e.q("outer_coordinates", 0, 2.5, "The Other Side of the Wall", [
    "Once, Entropy leaves each player who hit it with the Blade something more than a Core: the Outer Fold Coordinates. If you don't have yours yet, they come the next time you have a hand in its fall.",
    "",
    "They go in the Fold Gate in place of the Fold Coordinates, at the same cost in power, and open it just outside the arena's sealed wall. Entropy stays in pieces while you're there."],
    [item(EB + "outer_fold_coordinates")], deps=["hub"], optional=True, rewards=[levels(5)])
e.q("outer_fold", 1.25, 3.5, "The Outer Fold", [
    "Islands hang in the void in every direction, with ruins on some of them. The bigger a ruin is, the better its chests, and the more of Entropy's creatures stand guard. Each player finds their own things in every chest.",
    "",
    "- Bring a jetpack or the Eternal Crown, and keep your armor's shield charged. The ruins and islands can't be mined, so carry blocks if you want to build.",
    "- The largest ruins have spawners, which keep sending more creatures, Resonators above all, until you break them. A pickaxe does it.",
    "- If you fall, you land back where you came in, with everything you carry.",
    "- The way home is the lock in the wall behind you as you arrive. The largest ruins have a doorway back to it.",
    "- The Gate has to stay powered. If it fails, it throws everyone out in front of it, unhurt."],
    [dimension(EB + "outer_fold", "Enter the Outer Fold")], deps=["outer_coordinates"], optional=True, rewards=[levels(5)], icon=EB + "fold_rift")
e.q("core_shards", 2.5, 4.5, "Splinters", [
    "The chest at the heart of a ruin can hold Entropy Core Shards: one about half the time in a small ruin, one or two in a mid-sized one, three or four in a large one. Eight of them round an Eternium Ingot, at a crafting table, make a Core like any other."],
    [item(EB + "entropy_core_shard", 8)], deps=["outer_fold"], optional=True, rewards=[levels(10)])
EPILOGUE_INNER = [  # (key, title, what it's made from and what it does, task item, task components)
    ("energy_cube", "Creative Energy Cube", "Mekanism's, from an Ultimate Energy Cube. It comes full, never runs down, and pushes power out of every side.",
     "mekanism:creative_energy_cube", None),
    ("powah_cell", "Energy Cell (Creative)", "Powah's, from an Energy Cell (Nitro). It never runs down.",
     "powah:energy_cell_creative", None),
    ("energy_battery", "Creative Energy Battery", "Integrated Dynamics', from an Energy Battery. It never runs down.",
     "integrateddynamics:energy_battery_creative", None),
    ("engine", "The Meridian Engine", "From the Eternium Generator. Unlimited power, pushed into whatever takes it on any side, as much as each side takes a tick (NeoForge caps one transfer at about 2.1 billion FE). The machine the Meridian built to run their world, finally doing its job.",
     EB + "meridian_engine", None),
    ("power_cell", "Creative Power Cell", "Iron Vault's, from a Power Cell. It powers the network it touches, however much the network uses, and never runs down.",
     "ironvault:creative_power_cell", None),
    ("me_energy_cell", "Creative Energy Cell", "Applied Energistics 2's, from a Dense Energy Cell. It powers an ME network with no FE at all.",
     "ae2:creative_energy_cell", None),
    ("quarry_generator", "Creative Generator", "QuarryPlus's. It has no survival version, so it takes Powah's Reactor (Nitro). It powers QuarryPlus's machines, and only theirs.",
     "quarryplus:creative_generator", None),
]
EPILOGUE_OUTER = [
    ("fluid_tank", "Creative Fluid Tank", "Mekanism's, from an Ultimate Fluid Tank. Put a bucket of any fluid in its slot, and it holds an endless supply of it. Pipes can't set it: whatever they pour into an empty one is gone.",
     "mekanism:creative_fluid_tank", None),
    ("chemical_tank", "Creative Chemical Tank", "Mekanism's, from an Ultimate Chemical Tank. Pipes can't set it: whatever they pour into an empty one is gone. Put any chemical, antimatter included, in an ordinary Chemical Tank, and put that in the Creative Tank's lower slot, the one marked with a minus. From then on it's full of that chemical and never runs out.",
     "mekanism:creative_chemical_tank", None),
    ("power_card", "Infinite Power Card", "MFFS's, from a Fortron Capacitor. In a capacitor's slot, it gives a force field all the power it wants.",
     "mffs:infinite_power_card", None),
    ("gadget_battery", "Upgrade: Creative Battery", "Mining Gadgets', from an Upgrade: Battery, Tier 3. Fitted to a Mining Gadget, it never needs charging.",
     "mininggadgets:upgrade_battery_creative", None),
    ("rocket", "Creative Rocket", "Stellaris's, from a Rocket. It never needs fuel, and it comes back a Creative Rocket wherever it lands.",
     "stellaris:creative_rocket", None),
    ("helmet", "Creative Space Suit Helmet", "Stellaris's, from a Space Suit Helmet. Its oxygen and power never run out.",
     "stellaris:creative_space_suit_helmet", None),
    ("jetpack", "Creative Jetpack", "Iron Jetpacks', from an Emerald Jetpack. It flies on no power at all.",
     "ironjetpacks:jetpack", {"ironjetpacks:jetpack_id": "ironjetpacks:creative"}),
    ("dragon_meal", "Creative Dragon Meal", "Ice and Fire's, from a Dragon Meal. Fed to any dragon, it tames it at once.",
     "iceandfire:creative_dragon_meal", None),
]
for ring, radius, angles in ((EPILOGUE_INNER, 5, range(-60, 61, 20)), (EPILOGUE_OUTER, 7.5, range(-70, 71, 20))):
    for (key, title, text, iid, components), angle in zip(ring, angles, strict=True):
        a = math.radians(angle)
        task = item(iid, title=title, components=components, match="fuzzy" if components else None)
        big = {"shape": "gear", "size": 1.25} if key == "engine" else {}
        e.q(key, round(2.5 + radius * math.cos(a), 2), round(radius * math.sin(a), 2), title, [text], [task], deps=["essence"],
            rewards=[levels(10)], **big)
e.q("everything", 12.5, 0, "Everything, Without End", [
    "Every creative item in the pack but three, each made from a piece of Entropy.",
    "",
    "The last three come with this page: Mekanism's Creative Bin, Applied Energistics 2's Creative ME Storage Cell and Modular Routers' Creative Module. Each copies whatever you give it, without end."],
    [check("Claim them")], deps=[k for k, *_ in EPILOGUE_INNER + EPILOGUE_OUTER], hide_lines=True, shape="octagon", size=2,
    rewards=[levels(30)], icon="mekanism:creative_bin")
ch.append(e)

# ---------------------------------------------------------------- Hearth and Home
# An optional side chapter for building: no story, no Relic, every quest optional. Lanes run right from the hub, one
# family of building mods each: Macaw's (furniture, then doors and windows, then roofs, stairs, fences and bridges, then
# paths and lights), MrCrayfish's furniture, FramedBlocks and Camol (blocks that copy others), Chisel 3, Crystalix and
# Luminax (new looks), Construction Sticks, Utilitarian's building tools and AllTheCompressed (building in bulk), and
# Dyenamics' colors.
h = Chapter("hearth_and_home", "hearth_and_home", "Hearth and Home", "Build a base worth coming back to.", "minecraft:campfire", 12)
h.q("hub", 0, 0, "Hearth and Home", [
    "The Meridian left you a world to save, not a house to live in. This chapter is for the house: the furniture, doors, roofs, glass, lights and tools this pack carries for building, one family at a time.",
    "",
    "Nothing in the story needs any of it, and every quest here is optional. Each pays a little, like everything in this book."],
    [check("Show me")], shape="gear", size=1.5, optional=True, icon="minecraft:campfire")
# Macaw's
h.q("mcw_furniture", 2, -3.75, "Furniture", [
    "Macaw's Furniture makes chairs, tables, desks, wardrobes, drawers, cabinets, bookshelves and kitchen counters in every wood and in stone, most of them working storage. Craft any of it at a crafting table."],
    [from_mods(["mcwfurnitures"], title="Any of Macaw's furniture")], deps=["hub"], optional=True, rewards=[levels(1)], icon="mcwfurnitures:oak_chair")
h.q("mcw_doors", 3.75, -3.75, "Doors and Windows", [
    "Macaw's Doors, Trapdoors and Windows add dozens of each in every wood: barn doors, glass doors, stable doors, Japanese doors, and windows with shutters, curtains and blinds, plus four-pane windows that join up into big ones."],
    [from_mods(["mcwdoors"], title="Any of Macaw's doors"), from_mods(["mcwtrpdoors"], title="Any of Macaw's trapdoors"),
     from_mods(["mcwwindows"], title="Any of Macaw's windows")], deps=["mcw_furniture"], optional=True, rewards=[levels(1)], icon="mcwdoors:oak_barn_door")
h.q("mcw_roofs", 5.5, -3.75, "A Roof Over Your Head", [
    "Macaw's Roofs makes roof pieces that meet at proper angles: steep and shallow, attic roofs, gutters and lower roofs, in wood, stone, brick, terracotta and concrete. Macaw's Stairs adds stairs with railings and balconies, Macaw's Fences and Walls fences, hedges and railings, and Macaw's Bridges bridges in rope, wood and stone."],
    [from_mods(["mcwroofs"], title="Any of Macaw's roofs"), from_mods(["mcwstairs", "mcwfences", "mcwbridges"], title="Any of Macaw's stairs, fences or bridges")],
    deps=["mcw_doors"], optional=True, rewards=[levels(1)], icon="mcwroofs:oak_roof")
h.q("mcw_paths", 7.25, -3.75, "Paths and Lights", [
    "Macaw's Paths and Pavings lays paths, pavings and cobbled roads; Macaw's Lights and Lamps adds lamps, lanterns, chandeliers and street lights, in every wood and metal."],
    [from_mods(["mcwpaths"], title="Any of Macaw's paths"), from_mods(["mcwlights"], title="Any of Macaw's lights")],
    deps=["mcw_roofs"], optional=True, rewards=[levels(1)], icon="mcwlights:chain_lantern")
# MrCrayfish
h.q("refurbished", 2, -2.25, "Refurbished", [
    "MrCrayfish's Furniture: Refurbished builds its furniture at a Workbench (wooden slabs, a stonecutter, planks, a redstone block and iron ingots): kitchens with working fridges, stoves, sinks and toasters, lamps, ceiling fans, mailboxes that other players can post to, and more."],
    [item("refurbished_furniture:workbench")], deps=["hub"], optional=True, rewards=[levels(1)])
# Blocks that copy other blocks
h.q("framed", 2, -0.75, "Framed Blocks", [
    "FramedBlocks makes shapes (slopes, panels, pillars, posts, stairs, doors and over a hundred more) that take the look of any block you right-click into them. Sticks and planks make four Framed Cubes; the Framing Saw cuts them into the other shapes, and the Framed Hammer takes a block back out."],
    [item("framedblocks:framed_cube", 4), item("framedblocks:framing_saw")], deps=["hub"], optional=True, rewards=[levels(1)])
h.q("camo", 3.75, -0.75, "Camouflage", [
    "Camol's Camo Blocks (five dyes make four) disguise one block as another. Craft one with the block whose look you want, then right-click a chest, a machine or a door with it to hide it in a wall; right-click it again to take the disguise off. A plain Camo Block keeps the hidden block's shape, and a Shape Retaining one takes the shape of the block it copies."],
    [item("camol:camo_item")], deps=["framed"], optional=True, rewards=[levels(1)])
# New looks
h.q("chisel", 2, 0.75, "A Chisel", [
    "Chisel 3 carves a block into other versions of itself: bricks into tiles, planks into panels, stone into a dozen patterns. Right-click with the Chisel to open it, put blocks in, and take out the look you want."],
    [item("chisel:chisel_iron")], deps=["hub"], optional=True, rewards=[levels(1)])
h.q("crystalix", 3.75, 0.75, "Clear Glass", [
    "Crystalix Glass (glass and nether quartz) joins up with its neighbors without frames, so a wall of it is one clear pane. The Crystalix Wand changes its color, makes it give light, or lets you walk through it."],
    [item("crystalix:crystalix_glass", 4)], deps=["chisel"], optional=True, rewards=[levels(1)])
h.q("luminax", 5.5, 0.75, "Blocks That Glow", [
    "Luminax Blocks (stone, glowstone dust and white dye) come in any color and glow, with slabs, stairs, walls, buttons and pressure plates to match. The Luminax Wand recolors them and turns the glow on and off."],
    [item("luminax:luminax_block", 4)], deps=["crystalix"], optional=True, rewards=[levels(1)])
# Building in bulk
h.q("construction_stick", 2, 2.25, "A Construction Stick", [
    "A Construction Stick extends the face you click with blocks from your inventory: a whole floor or wall in a few clicks. Sticks and a wooden button make a Stick Template; at a smithing table, the template, a stick and copper, iron, diamond or netherite make a stick, each reaching further than the last."],
    [from_items(["constructionstick:copper_stick", "constructionstick:iron_stick", "constructionstick:diamond_stick", "constructionstick:netherite_stick"],
                title="Any Construction Stick")], deps=["hub"], optional=True, rewards=[levels(1)], icon="constructionstick:iron_stick")
h.q("angel", 3.75, 2.25, "Building in Thin Air", [
    "Utilitarian's Angel Block (gold, feathers and obsidian) can be placed in mid-air, with nothing next to it, to start a bridge or a tower from. Its Trowel places a random block from your hotbar each time you use it (sneak and right-click to draw from your whole inventory), for floors and walls that don't look painted on."],
    [item("utilitarian:angel_block"), item("utilitarian:trowel")], deps=["construction_stick"], optional=True, rewards=[levels(1)])
h.q("compressed", 5.5, 2.25, "Compressed Blocks", [
    "AllTheCompressed packs nine blocks into one, and nine of those into one again, up to nine times: cobblestone, dirt, sand, logs, ores and more. Craft one back into nine whenever you need them."],
    [item("allthecompressed:cobblestone_1x")], deps=["angel"], optional=True, rewards=[levels(1)])
# Colors
h.q("dyes", 2, 3.75, "More Colors", [
    "Dyenamics adds eighteen new dyes, from peach and amber to navy, wine and the glowing cherenkov, each mixed from vanilla dyes, with wool, carpet, concrete, terracotta, glass, candles, beds and shulker boxes to match."],
    [from_mods(["dyenamics"], title="Anything from Dyenamics")], deps=["hub"], optional=True, rewards=[levels(1)], icon="dyenamics:peach_dye")
h.q("transmog", 5.5, -0.75, "Transmogrification", [
    "Transmog's table makes one item look like another and changes nothing else: a netherite sword dressed as a wooden one, diamond armor that looks like leather. It burns amethyst shards. A Void Fragment (obsidian, an amethyst shard and an ender pearl) over glass and amethyst blocks makes the table."],
    [item("transmog:transmogrification_table")], deps=["camo"], optional=True, rewards=[levels(1)])
ch.append(h)

# ---------------------------------------------------------------- The Exchange
# A shop in the quest book: every offer is a repeatable quest whose task takes Meridian Marks (click it to pay). Offers
# with a dependency stay hidden until it's done, so the stock grows as the story goes on.
x = Chapter("the_exchange", "the_exchange", "The Exchange", f"Spend your {MARKS}.", COIN, 13)
x.q("intro", 0, 0, "The Exchange", [
    f"The Meridian paid their crews in {MARKS}, and the supply caches they left behind still honor them. Every quest in this book pays a few.",
    "",
    "Click an offer's task to pay (you can pay a little at a time), then claim what you bought. Every offer can be bought again. Most appear only once you've made or found that thing yourself, so the stock grows as you go.",
    "",
    "The caches are a gamble: each gives one thing from the list in its tooltip."],
    [check("Got it")], shape="gear", size=1.5, icon=COIN)
def offer(key, x_, y_, title, price, rewards, desc=(), after=None, icon=None):
    """A repeatable quest that sells rewards for price Marks. after: a quest (chapter/key) that must be done first."""
    x.q(key, x_, y_, title, list(desc), [item(COIN, price, consume=True, title=f"Pay {price} {MARKS}")],
        deps=[after] if after else [], hide=bool(after), rewards=rewards, optional=True, repeat=True,
        subtitle=f"{price} {MARK if price == 1 else MARKS}", icon=icon)
# Supplies
offer("torches", 2, -3, "Torches", 3, [give("minecraft:torch", 32)], after="prologue/torches", icon="minecraft:torch")
offer("bread", 3.5, -3, "Bread", 3, [give("minecraft:bread", 16)], after="prologue/farming", icon="minecraft:bread")
offer("potatoes", 5, -3, "Potatoes", 1, [give("minecraft:potato", 4)],
      ["One, a copper nugget and an iron nugget make a Potato Battery. Plant the rest."], icon="minecraft:potato")
offer("iron", 6.5, -3, "Iron", 8, [give("minecraft:iron_ingot", 16)],
      after="chapter_1_salt_and_iron/iron_ingot", icon="minecraft:iron_ingot")
offer("emeralds", 8, -3, "Emeralds", 10, [give("minecraft:emerald", 16)], ["For trading with villagers."],
      after="chapter_3_shrouded_manor/emeralds", icon="minecraft:emerald")
offer("pearls", 9.5, -3, "Ender Pearls", 8, [give("minecraft:ender_pearl", 4)],
      after="chapter_2_root_and_rot/catalyst", icon="minecraft:ender_pearl")
offer("name_tag", 11, -3, "Name Tag", 5, [give("minecraft:name_tag")], ["A named mob never despawns."],
      after="chapter_1_salt_and_iron/iron_ingot", icon="minecraft:name_tag")
offer("saddle", 12.5, -3, "Saddle", 6, [give("minecraft:saddle")],
      after="chapter_1_salt_and_iron/iron_ingot", icon="minecraft:saddle")
offer("xp", 14, -3, "Bottled Experience", 10, [give("minecraft:experience_bottle", 16)],
      after="chapter_3_shrouded_manor/village", icon="minecraft:experience_bottle")
# Getting around
offer("nature_compass", 2, -1.5, "Nature's Compass", 15, [give("naturescompass:naturescompass")],
      ["Points the way to any biome you pick."], after="chapter_1_salt_and_iron/north", icon="naturescompass:naturescompass")
offer("explorer_compass", 3.5, -1.5, "Explorer's Compass", 30, [give("explorerscompass:explorerscompass")],
      ["Points the way to any structure you pick, except the Meridian's vaults."], after="chapter_1_salt_and_iron/north",
      icon="explorerscompass:explorerscompass")
offer("warp_scrolls", 5, -1.5, "Warp Scrolls", 10, [give("waystones:warp_scroll", 3)],
      ["Each one takes you once to any waystone you've activated."],
      after="chapter_1_salt_and_iron/north", icon="waystones:warp_scroll")
offer("treasure_map", 8, -1.5, "Buried Treasure Map", 8, [explorer_map("buried_treasure", "A map to the nearest buried treasure")],
      ["Drawn from wherever you stand when you claim it, so stand on a beach: buried treasure is only ever under a beach."],
      after="chapter_1_salt_and_iron/shipwreck", icon="minecraft:filled_map")
offer("warp_stone", 6.5, -1.5, "Warp Stone", 40, [give("waystones:warp_stone")],
      ["A Warp Scroll that never runs out; it needs a short rest between uses."],
      after="chapter_2_root_and_rot/catalyst", icon="waystones:warp_stone")
# Caches
offer("miners_cache", 2, 0, "Miner's Cache", 6, [random_from("miners_cache")], ["One stack of ore, ingots or gems."],
      after="chapter_3_shrouded_manor/diamonds", icon="minecraft:raw_iron")
offer("explorers_cache", 3.5, 0, "Explorer's Cache", 20, [random_from("explorers_cache")],
      ["One find from the kind of chests explorers dream about."], after="chapter_5_wyrms_hoard/trial", icon="minecraft:chest")
# Rare finds. Every offer but potatoes stays hidden until you've made or found the thing yourself.
offer("heart", 2, 1.5, "Heart of the Sea", 30, [give("minecraft:heart_of_the_sea")],
      ["The heart of a Conduit, with eight Nautilus Shells around it."],
      after="chapter_1_salt_and_iron/heart", icon="minecraft:heart_of_the_sea")
offer("nautilus", 3.5, 1.5, "Nautilus Shells", 12, [give("minecraft:nautilus_shell", 4)], ["Eight and a Heart of the Sea make a Conduit."],
      after="chapter_1_salt_and_iron/heart", icon="minecraft:nautilus_shell")
offer("trident", 5, 1.5, "Trident", 40, [give("minecraft:trident")],
      after="chapter_1_salt_and_iron/vault", icon="minecraft:trident")
offer("totem", 6.5, 1.5, "Totem of Undying", 40, [give("minecraft:totem_of_undying")], after="chapter_3_shrouded_manor/evokers",
      icon="minecraft:totem_of_undying")
offer("blaze_rods", 8, 1.5, "Blaze Rods", 10, [give("minecraft:blaze_rod", 8)],
      after="chapter_4_ember_and_steam/blazes", icon="minecraft:blaze_rod")
offer("netherite_template", 9.5, 1.5, "Netherite Upgrade", 40, [give("minecraft:netherite_upgrade_smithing_template")],
      ["The smithing template that turns diamond gear into netherite."], after="chapter_4_ember_and_steam/bastion",
      icon="minecraft:netherite_upgrade_smithing_template")
offer("wither_skull", 11, 1.5, "Wither Skeleton Skull", 25, [give("minecraft:wither_skeleton_skull")], ["You'll need three for the Wither."],
      after="chapter_4_ember_and_steam/skulls", icon="minecraft:wither_skeleton_skull")
offer("elytra", 2, 3, "Elytra", 120, [give("minecraft:elytra")], ["A spare pair, or a pair for a friend."],
      after="chapter_5_wyrms_hoard/elytra", icon="minecraft:elytra")
offer("shulker_shells", 3.5, 3, "Shulker Shells", 30, [give("minecraft:shulker_shell", 4)],
      after="chapter_5_wyrms_hoard/shulkers", icon="minecraft:shulker_shell")
offer("heavy_core", 5, 3, "Heavy Core", 60, [give("minecraft:heavy_core")], ["The heart of a mace."],
      after="chapter_5_wyrms_hoard/mace", icon="minecraft:heavy_core")
offer("notch_apple", 6.5, 3, "Enchanted Golden Apple", 60, [give("minecraft:enchanted_golden_apple")],
      after="chapter_5_wyrms_hoard/journal", icon="minecraft:enchanted_golden_apple")
offer("nether_star", 8, 3, "Nether Star", 150, [give("minecraft:nether_star")],
      after="chapter_6_half_life/wither", icon="minecraft:nether_star")
offer("echo_shards", 9.5, 3, "Echo Shards", 25, [give("minecraft:echo_shard", 4)], ["Eight and a compass make a Recovery Compass."],
      after="chapter_9_deep_archive/echo", icon="minecraft:echo_shard")
ch.append(x)

TABLES = [
    Table("miners_cache", "Miner's Cache", [
        (give("minecraft:raw_iron", 16), 20), (give("minecraft:raw_copper", 24), 20), (give("ironvault:raw_ferrite", 16), 15),
        (give("minecraft:coal", 32), 15), (give("minecraft:raw_gold", 8), 12), (give("minecraft:redstone", 32), 12),
        (give("minecraft:lapis_lazuli", 16), 10), (give("minecraft:emerald", 4), 6), (give("minecraft:diamond", 2), 4)]),
    Table("explorers_cache", "Explorer's Cache", [
        (give("minecraft:emerald", 12), 10), (give("minecraft:ender_pearl", 8), 10), (give("minecraft:experience_bottle", 16), 10),
        (give("minecraft:golden_apple", 3), 8), (give("minecraft:diamond", 4), 8), (give("minecraft:name_tag"), 8),
        (give("minecraft:saddle"), 8), (give("minecraft:nautilus_shell", 2), 6), (give("minecraft:trial_key", 2), 6),
        (give("minecraft:totem_of_undying"), 3), (give("minecraft:heart_of_the_sea"), 2),
        (give("minecraft:netherite_scrap"), 2), (give("minecraft:sniffer_egg"), 2), (give("minecraft:trident"), 1),
        (give("minecraft:enchanted_golden_apple"), 1)]),
]

# ---------------------------------------------------------------- What every quest pays
# Each quest's rewards: something that helps with what comes next (usually a little more of what the quest asked for, or
# the next thing you'll want), Meridian Marks, and the experience levels set where the quest is written.
# key: (marks, gift, ...); a gift is an item id, or (id, count) or (id, count, components).
# Gifts added since the pack's release go in ADDED_GIFTS, after a quest's other rewards: reward IDs go by position, so
# anywhere else a new one would take the ID of one that players in a running world have already claimed.
ADDED_GIFTS = {
    ("chapter_2_root_and_rot", "catacombs"): ["undergarden:forgotten_upgrade_smithing_template"],
}
REWARDS = {
    "prologue": {
        "copper_sword": (2, ("minecraft:copper_ingot", 4)), "copper_pickaxe": (1, ("minecraft:torch", 8)), "bow": (1, ("minecraft:arrow", 16)),
        "grave": (1, ("minecraft:ender_pearl", 1)), "tool_belt": (1, ("minecraft:leather", 4)),
        "spiders": (1, ("minecraft:string", 8)),
       
        "welcome": (5, ("minecraft:baked_potato", 4)),  # not bread: with the hoe from Stone Tools it would finish Plant Something
        "jei": (1, ("minecraft:apple", 3)), "map": (1, "minecraft:compass"), "claims": (1, "minecraft:campfire"),
        "ultimine": (1, ("minecraft:baked_potato", 4)), "exchange": (5,),
        "logs": (1, ("minecraft:oak_log", 4)), "planks": (1, ("minecraft:oak_planks", 8)), "crafting_table": (1, "minecraft:wooden_axe"), "crafting_stick": (1, ("minecraft:stick", 8)),
        "wooden_pickaxe": (1, ("minecraft:torch", 4)), "cobblestone": (1, "minecraft:stone_shovel"), "stone_tools": (1, "minecraft:stone_hoe"),
        "furnace": (2, ("minecraft:coal", 4)), "coal": (1, ("minecraft:coal", 8)),
        "chest": (1, "minecraft:chest"), "backpack": (2, "sophisticatedbackpacks:pickup_upgrade"), "farming": (1, ("minecraft:bone_meal", 8)),
        "bed": (2, "comforts:sleeping_bag_white"), "food": (2, ("minecraft:pumpkin_pie", 2)), "torches": (1, ("minecraft:lantern", 2)),
        "raw_ferrite": (1, ("ironvault:raw_ferrite", 2)), "ferrite": (1, ("ironvault:ferrite_ingot", 2)),
        "raw_copper": (1, ("minecraft:raw_copper", 2)), "copper_ingot": (1, ("minecraft:copper_ingot", 2)),
        "copper_furnace": (2, "minecraft:coal_block"), "copper_armor": (3, ("minecraft:iron_ingot", 8)),
        "sand": (1, ("minecraft:sand", 8)), "glass": (1, ("minecraft:glass", 4)), "panes": (1, ("minecraft:glass_pane", 8)),
        "chip": (2, ("minecraft:copper_ingot", 4)), "cable": (1, ("ironvault:cable", 8)),
        "vault_chest": (5, "ironvault:copper_storage_chip"),
        "brush": (2,), "journal_1": (10,), "codex": (2, ("minecraft:experience_bottle", 4)),
    },
    "chapter_1_salt_and_iron": {
        "iron_sword": (3, ("minecraft:iron_ingot", 4)),
        "underwater_village": (1, potion("water_breathing", 2)),
        "raw_iron": (1, ("minecraft:raw_iron", 2)), "iron_ingot": (1, ("minecraft:iron_ingot", 2)), "iron_pickaxe": (2, ("minecraft:torch", 16)),
        "iron_age": (2, ("minecraft:iron_ingot", 3)), "iron_furnace": (2, ("minecraft:coal_block", 2)),
        "redstone": (1, ("minecraft:redstone", 8)), "vault_circuit": (2, ("minecraft:iron_ingot", 4)),
        "terminal": (2, ("ironvault:cable", 8)), "disk_drive": (2, "ironvault:copper_storage_disk"),
        "power_cell": (2, ("minecraft:copper_ingot", 4)), "coal_generator": (2, ("minecraft:coal_block", 2)),
        "solar_panel": (2, ("minecraft:glass", 3)),
        "potato_battery": (2, ("minecraft:potato", 3), ("minecraft:copper_nugget", 3), ("minecraft:iron_nugget", 3)),
        "network_online": (5, "ironvault:importer"),
        "journal": (5, potion("water_breathing", 2), ("minecraft:cooked_cod", 8)),
        "boat": (2, ("minecraft:cooked_salmon", 8)), "shipwreck": (3, "minecraft:iron_shovel"),
        "heart": (5, ("minecraft:nautilus_shell", 4)), "ruins": (3, "minecraft:turtle_helmet"),
        "schematic": (5, ("ironvault:ferrite_ingot", 2)),
        "north": (2, ("minecraft:map", 2)), "compass": (3, ("minecraft:experience_bottle", 4)),
        "gold": (2, ("minecraft:raw_gold", 3)), "clock": (2, ("minecraft:gold_ingot", 2)),
        "amethyst": (2, ("minecraft:amethyst_shard", 4)), "spyglass": (2, ("minecraft:copper_ingot", 4)),
        "raw_osmium": (1, ("mekanism:raw_osmium", 2)), "osmium": (2, ("mekanism:ingot_osmium", 2)),
        "infuser": (3, ("minecraft:coal_block", 2)), "power": (3, "minecraft:lava_bucket"),
        "powered": (2, ("minecraft:charcoal", 16)), "enriched_iron": (2, ("minecraft:iron_ingot", 4)),
        "steel_dust": (2, ("minecraft:coal", 8)), "steel": (4, ("mekanism:ingot_steel", 4)),
        "cable": (2, ("mekanism:basic_universal_cable", 8)), "circuit": (3, "mekanism:basic_control_circuit"),
        "steel_casing": (3, ("mekanism:ingot_osmium", 2)),
        "enrichment": (3, "mekanism:upgrade_speed"), "ore_doubling": (3, ("minecraft:raw_iron", 6)),
        "enriched_carbon": (2, ("mekanism:enriched_carbon", 8)),
        "blank_patterns": (2, ("minecraft:paper", 16)), "pattern_terminal": (3, ("ironvault:blank_pattern", 4)),
        "provider": (3, "minecraft:hopper"), "autocrafter": (3, ("ironvault:cable", 8)),
        "automate": (5, ("ironvault:blank_pattern", 8)), "fe_card": (3, "ironvault:energy_card"),
        "relic": (20, ("minecraft:sea_lantern", 4)), "vault": (25,), "guardian_farm": (5, ("minecraft:sponge", 4)),
        "iron_armor": (4, potion("water_breathing", 2)),
    },
    "chapter_2_root_and_rot": {
        "cloggrum_sword": (3, ("undergarden:cloggrum_ingot", 2)), "cloggrum_tools": (2, ("undergarden:cloggrum_ingot", 3)),
        "utherium_sword": (3, ("undergarden:utherium_crystal", 2)), "utherium_pickaxe": (2, ("undergarden:utherium_crystal", 2)),
        "underground_village": (1, ("minecraft:lantern", 4)),
        "coil": (1, ("minecraft:copper_ingot", 8)), "cell": (1, ("minecraft:redstone", 8)), "thruster": (2, ("minecraft:copper_ingot", 8)),
        "capacitor": (1, ("minecraft:redstone", 8)), "strap": (1, ("minecraft:leather", 3)),
        "copper_jetpack": (2, ("minecraft:redstone", 16)), "iron_cell": (1, ("minecraft:iron_ingot", 8)),
        "iron_thruster": (2, ("minecraft:iron_ingot", 8)), "iron_capacitor": (1, ("minecraft:iron_ingot", 8)),
        "iron_jetpack": (3, ("minecraft:gold_ingot", 4)),
        "ma_ores": (2, ("mysticalagriculture:prosperity_shard", 4)), "seeds": (1, ("minecraft:bone_meal", 16)),
        "farm": (3, "mysticalagriculture:inferium_seeds"), "seed_base": (1, ("mysticalagriculture:prosperity_shard", 4)),
        "altar": (2, ("mysticalagriculture:prosperity_seed_base", 2)), "first_seeds": (3, ("mysticalagriculture:inferium_essence", 32)),
        "charging": (1, ("minecraft:redstone", 8)), "charging_station": (1, ("minecraft:coal_block", 4)),
        "pipez": (1, ("minecraft:dropper", 2)),
        "alloy": (2, ("minecraft:redstone", 16)),
        "journal": (5, ("minecraft:ender_pearl", 2)), "catalyst": (2, ("minecraft:stone_bricks", 16)), "undergarden": (4, ("minecraft:torch", 32)),
        "cloggrum": (2, ("undergarden:raw_cloggrum", 4)), "cloggrum_armor": (4, ("undergarden:cloggrum_ingot", 4)),
        "cloggrum_seeds": (2, ("mysticalagriculture:inferium_essence", 16)),
        "utheric_seeds": (2, ("undergarden:rogdorium", 4)),
        "utherium_armor": (5, ("minecraft:diamond", 2)),
        "utheric": (2, ("minecraft:cooked_beef", 8)), "depths": (3, potion("healing", 2)), "rogdorium": (3, ("undergarden:rogdorium", 2)),
        "infuser": (3, ("undergarden:utheric_cluster", 4)), "utherium": (3, ("undergarden:rogdorium", 4)),
        "underbeans": (2, ("undergarden:rogdorium_infused_underbeans", 4)),
        "regalium": (3, ("minecraft:gold_ingot", 3)), "paste": (2, ("undergarden:ditchbulb_paste", 2)),
        "catacombs": (5, potion("healing", 2)), "forgotten_pickaxe": (3, ("minecraft:torch", 32)), "schematic": (5, ("undergarden:cloggrum_ingot", 2)), "guardian": (5, ("undergarden:forgotten_nugget", 4)),
        "energy_tablet": (2, ("minecraft:gold_ingot", 3)), "energy_cube": (3, ("mekanism:basic_universal_cable", 8)),
        "wind": (2, ("mekanism:ingot_osmium", 3)),
        "relic": (20, ("minecraft:golden_apple", 2)), "vault": (25,), "gloomgourds": (5, ("minecraft:bone_meal", 16)),
        "forgotten_seeds": (5, ("mysticalagriculture:inferium_essence", 32)),
    },
    "chapter_3_shrouded_manor": {
        "diamond_pickaxe": (3, ("minecraft:diamond", 2)), "diamond_sword": (3, ("minecraft:lapis_lazuli", 16)),
        "dummy": (1, ("minecraft:hay_block", 2)),
        "tt_village": (1, ("minecraft:emerald", 4)), "wda": (2, ("minecraft:golden_apple", 1)),
        "market": (1, ("minecraft:emerald", 4)),
        "mining_gadget": (2, ("minecraft:lapis_lazuli", 8)), "quarry": (3, ("minecraft:glowstone_dust", 8)),
        "gadgets": (1, ("minecraft:lapis_lazuli", 16)),
        "copy_paste": (2, ("minecraft:emerald", 4)),
        "routers": (1, ("minecraft:gold_nugget", 9)),
        "journal": (5, ("minecraft:emerald", 4)),
        "fruit": (1, ("minecraft:melon_seeds", 4)), "golden_apple": (2, ("minecraft:apple", 2)),
        "glistering": (2, ("minecraft:gold_nugget", 9)),
        "outpost": (4, "minecraft:crossbow"), "schematic": (5, ("minecraft:gold_ingot", 2)),
        "village": (3, ("minecraft:emerald", 4)), "emeralds": (2, ("minecraft:paper", 24)),
        "carry": (1, ("minecraft:glass_pane", 6)), "trader": (2, "minecraft:cartography_table"), "breeder": (1, ("minecraft:bread", 12)),
        "cartographer": (2, ("minecraft:glass_pane", 22)), "master": (3, "minecraft:compass"), "map": (3, "minecraft:saddle"),
        "paper": (1, ("minecraft:sugar_cane", 8)), "books": (1, ("minecraft:leather", 4)), "diamonds": (3, "minecraft:diamond"), "obsidian": (2, ("minecraft:obsidian", 4)),
        "table": (2, ("minecraft:lapis_lazuli", 16)), "shelves": (3, ("minecraft:experience_bottle", 8)),
        "armor": (3, potion("healing", 2)),
        "learner": (3, ("hostilenetworks:prediction_matrix", 4)), "framework": (2, ("minecraft:clay_ball", 8)),
        "evoker_model": (5, ("hostilenetworks:prediction_matrix", 8)),
        "smelter": (2, ("minecraft:raw_iron", 8)), "factory": (3, "mekanism:upgrade_speed"),
        "upgrades": (3, ("mekanism:alloy_infused", 4)), "configurator": (2, ("mekanism:ingot_steel", 2)),
        "relic": (20, ("minecraft:golden_apple", 2)), "vault": (25,), "evokers": (5, ("minecraft:emerald", 8)),
        "pearls": (2, ("minecraft:ender_pearl", 2)), "antenna": (3, "ironvault:range_upgrade"), "wireless": (3, ("ironvault:vault_circuit", 2)),
        "magnet": (3, ("minecraft:ender_pearl", 2)), "sim_chamber": (3, ("hostilenetworks:prediction_matrix", 8)),
        "matrices": (1, ("minecraft:clay_ball", 8)), "dim_chest": (2, ("minecraft:ender_pearl", 4)), "collector": (1, ("minecraft:obsidian", 4)),
    },
    "chapter_4_ember_and_steam": {
        "ghast_tear": (2, potion("regeneration")),
        "netherite_sword": (4, ("minecraft:diamond", 4)),
        "lava_boat": (1, ("minecraft:crimson_planks", 8)),
        "witch_village": (2, ("minecraft:milk_bucket", 1)),
        "nether_trial": (2, ("minecraft:trial_key", 2)),
        "barterer": (2, ("minecraft:gold_ingot", 8)), "pump": (2, ("minecraft:bucket", 2)),
        "bastion": (3, ("minecraft:diamond", 7)),
        "journal": (5, ("minecraft:gold_ingot", 8)), "flint_steel": (1, ("minecraft:flint", 4)), "nether": (3, "minecraft:golden_helmet"),
        "piglins": (1, ("minecraft:gold_ingot", 4)), "barter": (3, potion("fire_resistance", 2)),
        "fabricator": (3, ("minecraft:redstone", 16)),
        "totems": (5, ("minecraft:experience_bottle", 8)),
        "debris": (3, ("minecraft:golden_carrot", 8)), "netherite": (4, ("minecraft:gold_ingot", 4)),
        "quartz": (2, ("minecraft:quartz", 8)), "energy_meter": (1, ("minecraft:comparator", 1)), "deltas": (3, ("minecraft:magma_cream", 2)), "portal": (3, ("minecraft:obsidian", 4)),
        "schematic": (5, ("mekanism:ingot_steel", 2)),
        "circuit": (3, "mekanism:advanced_control_circuit"), "purification": (4, ("minecraft:flint", 16)),
        "clumps": (2, ("minecraft:raw_iron", 9)), "crusher": (3, ("minecraft:redstone", 8)), "tripling": (4, "mekanism:upgrade_speed"),
        "electrolytic_core": (2, ("mekanism:alloy_infused", 4)), "separator": (3, "mekanism:basic_chemical_tank"),
        "oxygen": (2, ("mekanism:basic_pressurized_tube", 8)),
        "relic": (20, ("minecraft:netherite_scrap", 2)), "vault": (25,),
        "blazes": (3, ("minecraft:snowball", 16)), "brewing": (2, ("minecraft:glass_bottle", 6)), "wart": (2, ("minecraft:soul_sand", 8)),
        "potions": (3, ("minecraft:glowstone_dust", 8)), "blaze_farm": (5, ("minecraft:blaze_rod", 8)),
        "skulls": (4, ("wstweaks:fragment", 4)),
        "netherite_armor": (5, "minecraft:netherite_upgrade_smithing_template"), "red_canister": (3, ("minecraft:bone", 8)),
    },
    "hearth_and_home": {
        "hub": (1,), "mcw_furniture": (1, ("minecraft:oak_planks", 32)), "mcw_doors": (1, ("minecraft:glass_pane", 16)),
        "mcw_roofs": (1, ("minecraft:bricks", 32)), "mcw_paths": (1, ("minecraft:lantern", 4)),
        "refurbished": (1, ("minecraft:redstone_block", 1)), "framed": (1, ("minecraft:stick", 32)),
        "camo": (1, ("minecraft:green_dye", 4)), "transmog": (1, ("minecraft:amethyst_shard", 16)),
        "chisel": (1, ("minecraft:stone_bricks", 32)), "crystalix": (1, ("minecraft:glass", 16)),
        "luminax": (1, ("minecraft:glowstone_dust", 8)), "construction_stick": (1, ("minecraft:cobblestone", 64)),
        "angel": (1, ("minecraft:feather", 8)), "compressed": (1, ("minecraft:cobblestone", 64)),
        "dyes": (1, ("minecraft:white_dye", 8)),
    },
    "chapter_5_wyrms_hoard": {
        "end_crystal": (2, ("minecraft:ghast_tear", 2)),
        "inferium_sword": (4, ("mysticalagriculture:inferium_essence", 16)), "inferium_tools": (3, ("mysticalagriculture:inferium_essence", 16)),
        "inferium_bow": (3, ("minecraft:arrow", 32)),
        "paste": (1, ("minecraft:clay_ball", 8)), "rods": (1, ("minecraft:iron_bars", 6)), "casing": (2, ("minecraft:iron_ingot", 4)),
        "capacitors": (2, "minecraft:redstone_block"), "generator": (3, ("minecraft:coal_block", 4)),
        "trophy": (1, ("minecraft:experience_bottle", 8)),
        "diamond_jetpack": (2, ("minecraft:diamond", 4)),
        "planter": (1, ("minecraft:hopper", 1)),
        "ae_charger": (2, ("minecraft:copper_ingot", 6)), "ae_certus": (2, ("minecraft:quartz", 16)), "ae_fluix": (2, ("minecraft:glass", 8)),
        "ae_accelerator": (3, ("mysticalagriculture:inferium_essence", 32)), "accelerated_farm": (3, ("mekanism:basic_universal_cable", 32)),
        "journal": (5, ("minecraft:ender_eye", 4)), "eyes": (3, ("minecraft:ender_pearl", 4)), "stronghold": (3, ("minecraft:arrow", 32)),
        "end": (5, "minecraft:carved_pumpkin"), "dragon": (15, ("minecraft:ender_pearl", 8)), "breath": (2, ("minecraft:glass_bottle", 6)),
        "end_egg": (3, ("minecraft:experience_bottle", 8)), "outer": (3, ("minecraft:ender_pearl", 4)), "city": (5, potion("slow_falling", 2)),
        "elytra": (5, ("minecraft:phantom_membrane", 4)), "schematic": (5, ("mekanism:ingot_steel", 2)), "shulkers": (3, "minecraft:milk_bucket"),
        "fireworks": (2, ("minecraft:gunpowder", 8)), "shulker_box": (2, ("minecraft:chest", 2)),
        "trial": (4, ("minecraft:golden_carrot", 8)), "breeze": (4, ("minecraft:wind_charge", 8)), "keys": (3, "minecraft:ominous_bottle"),
        "mace": (4, ("minecraft:experience_bottle", 8)),
        "enriched": (2, "minecraft:diamond"), "reinforced": (3, ("minecraft:diamond", 2)),
        "circuit": (3, "mekanism:elite_control_circuit"),
        "orb": (3, ("minecraft:glass", 8)), "energizing_rods": (3, ("minecraft:quartz", 8)), "energized": (3, ("minecraft:gold_ingot", 4)),
        "hardened": (3, ("powah:dielectric_paste", 16)), "furnator": (4, ("minecraft:coal_block", 8)),
        "relic": (20, ("minecraft:wind_charge", 16)), "vault": (25,),
        "slayer": (10, ("minecraft:glass_bottle", 4)), "hatch": (5, ("minecraft:cooked_beef", 16)), "forge": (5, ("minecraft:stone_bricks", 32)),
        "dragonsteel": (5, "iceandfire:dragonsteel_fire_ingot"), "shulker_farm": (5, "minecraft:shulker_box"),
        "yellow_canister": (3, "minecraft:golden_apple"),
        "prosperity": (2, ("mysticalagriculture:inferium_essence", 8)),
        "farm": (3, ("mysticalagriculture:mystical_fertilizer", 8)), "harvester": (2, ("minecraft:hay_block", 2)),
        "inferium_metal": (3, ("mysticalagriculture:prosperity_shard", 8)), "inferium_armor": (5, ("mysticalagriculture:inferium_essence", 16)),
    },
    "chapter_6_half_life": {
        "sink": (1, ("minecraft:terracotta", 8)),
        "shielding": (3, ("mysticalagriculture:tertium_essence", 8)),
        "prudentium_sword": (4, ("mysticalagriculture:prudentium_essence", 8)), "tertium_sword": (4, ("mysticalagriculture:tertium_essence", 4)),
        "tin": (2, ("mekanism:ingot_tin", 3)), "tank": (2, ("mekanism:ingot_osmium", 4)),
        "sfm": (3, ("sfm:cable", 16)), "id_menril": (1, ("integrateddynamics:menril_sapling", 4)), "id_logic": (2, ("integrateddynamics:variable", 4)),
        "tiered_crystals": (1, ("mysticalagriculture:prosperity_shard", 16)), "ma_automation": (2, ("mysticalagriculture:inferium_essence", 32)),
        "journal": (5, "minecraft:milk_bucket"), "lead": (2, ("mekanism:ingot_lead", 8)), "geiger": (2, ("minecraft:orange_dye", 3)),
        "hazmat": (4, potion("night_vision", 2)), "dungeon": (4, ("minecraft:golden_apple", 2)), "schematic": (5, ("mekanism:ingot_lead", 2)),
        "dynamic_tank": (2, ("mekanism:ingot_steel", 4)), "prc": (3, "mekanism:basic_chemical_tank"), "bio_fuel": (2, ("minecraft:kelp", 16)),
        "substrate": (3, ("mekanism:substrate", 4)), "condensentrator": (3, ("minecraft:glass", 8)), "plastics": (4, ("mekanism:hdpe_sheet", 2)),
        "sulfur": (2, ("minecraft:coal_block", 4)), "oxidizer": (3, ("mekanism:alloy_infused", 4)), "chem_infuser": (3, "mekanism:basic_chemical_tank"),
        "acid": (4, ("mekanism:ingot_osmium", 8)),
        "refined_obsidian": (3, ("mekanism:enriched_diamond", 4)), "atomic": (3, ("mekanism:alloy_reinforced", 2)),
        "ultimate": (4, "mekanism:ultimate_control_circuit"), "compressor": (3, ("mekanism:ingot_osmium", 8)),
        "ro_ingots": (3, ("mekanism:ingot_refined_obsidian", 2)), "dissolution": (4, ("minecraft:obsidian", 16)),
        "fluorite": (2, ("mekanism:fluorite_gem", 4)), "hf": (4, ("mekanism:ingot_lead", 8)), "uranium": (2, ("mekanism:ingot_uranium", 2)),
        "yellowcake": (2, ("mekanism:yellow_cake_uranium", 4)), "centrifuge": (4, ("mekanism:ingot_lead", 12)),
        "fissile": (5, ("mekanismgenerators:fission_reactor_casing", 8)), "reactor_casing": (3, ("mekanism:ingot_lead", 16)),
        "fission": (8, "mekanismgenerators:fission_reactor_logic_adapter"), "turbine_shell": (4, ("mekanism:ingot_steel", 16)),
        "turbine": (6, ("mekanism:advanced_universal_cable", 8)), "barrel": (3, ("mekanism:ingot_lead", 8)),
        "bronze": (2, ("mekanism:ingot_tin", 8)), "activator": (4, ("mekanism:alloy_reinforced", 2)), "waste": (6, "mekanism:pellet_plutonium"),
        "cage": (3, ("mysticalagriculture:witherproof_glass", 8)), "wither": (15, "minecraft:beacon"),
        "wither_model": (5, ("minecraft:iron_block", 9)), "relic": (20, ("minecraft:golden_apple", 4)), "vault": (25,),
        "focus_matrix": (2, ("mekanism:ingot_steel", 8)), "deriver": (2, ("minecraft:redstone", 16)),
        "capacitor": (2, ("mffs:focus_matrix", 4)), "projector": (3, ("mffs:scale_module", 4)), "reinforced_field": (5, ("mffs:scale_module", 4)),
        "green_canister": (3, "minecraft:shulker_shell"), "mining": (4, ("mekanism:ingot_lead", 16)),
        "flux_dust": (1, ("minecraft:redstone", 32)), "flux_core": (2, ("minecraft:obsidian", 8)),
        "flux_network": (3, ("fluxnetworks:flux_dust", 32)), "power_home": (5, ("fluxnetworks:flux_core", 4)),
        "flux_storage": (2, ("minecraft:glass_pane", 16)),
        "crystal": (2, ("mysticalagriculture:inferium_essence", 16)), "altar": (2, ("minecraft:red_wool", 4)),
        "prudentium": (3, ("mysticalagriculture:prosperity_shard", 16)), "prudentium_armor": (4, ("mysticalagriculture:prudentium_essence", 8)),
        "tertium": (3, "matc:tertium_crystal"), "tertium_armor": (5, ("mysticalagriculture:tertium_essence", 8)),
    },
    "chapter_7_halcyon": {
        "imperium_sword": (5, ("mysticalagriculture:imperium_essence", 4)), "supremium_sword": (5, ("mysticalagriculture:supremium_essence", 2)),
        "insanium": (2, ("mysticalagriculture:supremium_essence", 8)),
        "journal": (5, ("minecraft:lightning_rod", 4)),
        "waygate": (5, ("minecraft:trident", 1, {"minecraft:enchantments": {"minecraft:channeling": 1}})),
        "teleporter": (4, "mekanism:teleportation_core"), "portable": (2, ("mekanism:energy_tablet", 2)),
        "halcyon": (5, "minecraft:totem_of_undying"),
        "radar": (3, ("minecraft:redstone", 16)), "siren": (2, ("minecraft:iron_ingot", 8)), "weathering": (2, ("minecraft:glass_bottle", 8)),
        "endermen": (4, ("minecraft:ender_pearl", 8)), "hail": (3, ("storms:hailstone", 2)), "rain": (2, "storms:bottled_rain"),
        "lightning": (4, "storms:lightning_in_a_bottle"), "twisted": (3, ("storms:twisted_planks", 4)), "shaken": (3, ("storms:shaken_sand", 4)),
        "towns": (2, ("minecraft:torch", 32)), "storm_core": (5, ("storms:bottled_rain", 2)),
        "controller": (6, "storms:lightning_in_a_bottle"), "harbor": (2, ("minecraft:lightning_rod", 4)),
        "cellar": (5, ("storms:charged_ender_pearl", 2)), "relic": (20, ("mekanism:ultimate_control_circuit", 2)),
        "heart": (10, ("minecraft:golden_apple", 2)), "vault": (25,), "charged_farm": (5, "minecraft:ender_chest"),
        "imperium": (3, "matc:imperium_crystal"), "imperium_armor": (5, ("mysticalagriculture:imperium_essence", 4)),
        "supremium": (4, ("mysticalagriculture:imperium_essence", 8)), "supremium_armor": (5, ("iceandfire:dragonsteel_fire_ingot", 2)),
        "master_crystal": (2, ("mysticalagriculture:supremium_essence", 8)),
    },
    "chapter_8_beyond_the_sky": {
        "dragonsteel_sword": (5, ("mekanism:alloy_atomic", 2)), "disassembler": (5, ("mekanism:ultimate_control_circuit", 1)),
        "journal": (5, ("mekanism:ultimate_control_circuit", 2)), "titanium": (2, ("stellaris:titanium_ingot", 4)), "silicon": (2, ("minecraft:quartz", 8)),
        "tablet": (1, ("stellaris:titanium_nugget", 9)), "suit": (4, "stellaris:space_suit_night_vision_module"), "suit_air": (2, "stellaris:fluid_cell"), "station": (3, ("stellaris:titanium_ingot", 8)),
        "suit_modules": (3, "stellaris:fluid_cell"), "rocket_parts": (2, ("stellaris:titanium_ingot", 8)), "rocket": (5, "stellaris:space_suit_oxygen_module_tier_1"),
        "oil": (3, ("stellaris:titanium_ingot", 4)), "fuel": (4, "stellaris:fuel_bucket"), "moon": (5, ("stellaris:coal_torch", 16)),
        "desh": (5, ("stellaris:desh_ingot", 4)), "autopilot": (2, "stellaris:cargo_module"), "desh_seeds": (3, ("mysticalagriculture:imperium_essence", 4)), "wireless": (5, "ironvault:dimensional_upgrade"),
        "lander": (5, ("mekanism:energy_tablet", 2)), "air": (3, "stellaris:oxygen_propagator"), "space_farm": (1, ("minecraft:wheat_seeds", 16)),
        "infection": (3, ("minecraft:honey_bottle", 2)), "laboratory": (2, "stellaris:pathogen_storage_cell"), "crawler": (5, ("minecraft:golden_apple", 2)),
        "heart_of_luna": (5, ("minecraft:golden_apple", 2)), "vaccine": (3, ("minecraft:honey_bottle", 4)),
        "deuterium": (2, ("mekanism:alloy_infused", 4)), "lithium": (3, ("mekanism:thermal_evaporation_block", 8)), "polonium": (3, ("mekanism:pellet_polonium", 2)),
        "laser": (3, "mekanism:energy_tablet"), "dt_fuel": (2, ("mekanism:dust_gold", 4)),
        "fusion": (10, ("mekanismgenerators:fusion_reactor_frame", 8)), "matrix": (5, ("mekanism:ultimate_induction_provider", 2)), "sps": (5, ("mekanism:sps_casing", 20), "mekanism:sps_port"), "antimatter": (5, ("mekanism:pellet_antimatter", 3)), "nucleosynthesizer": (3, ("mekanism:pellet_antimatter", 1)),
        "dragonsteel_armor": (5, ("mekanism:hdpe_sheet", 8)), "mekasuit": (10, ("mekanism:ultimate_control_circuit", 2)), "modules": (3, ("mekanism:module_base", 4)),
        "space_modules": (5, ("stellaris:desh_ingot", 4)), "advanced_space_modules": (5, "mekanism:module_energy_unit"),
        "meka_tool": (5, "mekanism:module_attack_amplification_unit"),
        "uplink": (5, ("minecraft:redstone_block", 8)),
        "workshop": (5, ("stellaris:desh_ingot", 2)), "stabilizer": (5, "minecraft:netherite_ingot"), "cores": (5, ("stellaris:desh_ingot", 2)),
        "relic": (20, ("mekanism:energy_tablet", 2)), "vault": (25, ("minecraft:netherite_ingot", 2)),
    },
    "chapter_9_deep_archive": {
        "journal": (5, potion("night_vision", 2)), "deep_dark": (4, ("minecraft:white_wool", 16)), "camp": (3, ("minecraft:white_carpet", 16)),
        "sensor": (2, ("minecraft:amethyst_shard", 4)), "softly": (1, ("minecraft:white_wool", 16)), "glowstone": (2, ("minecraft:glowstone", 8)),
        "tinted": (1, ("minecraft:amethyst_shard", 8)), "carrot": (1, ("minecraft:golden_carrot", 8)), "glow_ink": (1, ("minecraft:glow_ink_sac", 2)),
        "relic": (20, ("minecraft:golden_apple", 4)), "vault": (25,),
        "warden": (10, ("minecraft:echo_shard", 4)), "blue_canister": (3, "minecraft:totem_of_undying"), "soul_canister": (3, ("minecraft:golden_apple", 4)),
        "echo": (3, "minecraft:compass"), "recovery": (2, ("minecraft:echo_shard", 2)), "sculk": (5, ("minecraft:experience_bottle", 16)),
        "trims": (2, ("minecraft:diamond", 7)),
        "netherite_disk": (3, "ironvault:disk_housing"), "stellar_disk": (5, "ironvault:fluid_disk_housing"),
        "advanced_autocrafter": (5, ("ironvault:blank_pattern", 16)), "upgrades": (3, "ironvault:speed_upgrade"), "job_requester": (2, ("ironvault:vault_circuit", 4)),
    },
    "finale_the_fold": {
        "eternium_furnace": (5, ("minecraft:raw_iron", 64)),
        "coordinates": (10, ("minecraft:netherite_ingot", 2)), "second_set": (25, ("minecraft:netherite_ingot", 4)),
        "blend": (10, EB + "eternium_blend"), "forge": (25, "minecraft:netherite_block"), "eternium": (25, ("minecraft:netherite_ingot", 4)),
        "generator": (25, "mekanism:pellet_antimatter"), "crown": (25, ("minecraft:totem_of_undying", 2)),
        "armor": (25, ("minecraft:golden_apple", 8)), "blade": (25, "minecraft:enchanted_golden_apple"),
        "arc_blade_units": (10, ("mekanism:pellet_antimatter", 4)), "paxel": (10, "mekanism:module_excavation_escalation_unit"),
        "eternium_tools": (10, ("minecraft:netherite_ingot", 2)),
        "gate": (25, ("minecraft:experience_bottle", 32)), "fold": (25, ("minecraft:enchanted_golden_apple", 2)),
        "entropy": (100, ("minecraft:nether_star", 4)), "ada": (100, "minecraft:cake"),
    },
    "epilogue": {
        "hub": (10, ("minecraft:experience_bottle", 16)), "essence": (25, ("mysticalagradditions:insanium_block", 2)),
        **{k: (25,) for k in ("energy_cube", "powah_cell", "energy_battery", "power_cell", "me_energy_cell", "quarry_generator",
                              "gadget_battery", "fluid_tank", "chemical_tank", "power_card", "rocket", "helmet",
                              "jetpack", "dragon_meal")},
        "engine": (50, ("minecraft:firework_rocket", 64)),
        "outer_coordinates": (10, ("storms:charged_ender_pearl", 4)), "outer_fold": (25, ("minecraft:golden_apple", 8)),
        "core_shards": (25, EB + "eternium_ingot"),
        "everything": (100, "mekanism:creative_bin", "ae2:creative_storage_cell", "modularrouters:creative_module"),
    },
}
def pay_out():
    """Add each quest's gifts and Marks, and order its rewards: items first, then Marks, then experience."""
    total = 0
    for c in ch:
        if c.key == "the_exchange": continue
        table = REWARDS[c.key]
        assert set(table) == {q["key"] for q in c.quests}, (c.key, set(table) ^ {q["key"] for q in c.quests})
        for q in c.quests:
            marks, *gifts = table[q["key"]]
            extra = [give(g) if isinstance(g, str) else give(*g) for g in gifts] + [give(COIN, marks)]
            xp = [r for r in q["rewards"] if r[0]["type"] == "xp_levels"]
            added = [give(g) if isinstance(g, str) else give(*g) for g in ADDED_GIFTS.get((c.key, q["key"]), [])]
            q["rewards"] = [r for r in q["rewards"] if r[0]["type"] != "xp_levels"] + extra + xp + added
            total += marks
    return total

# Every quest in a chapter comes after the chapter's first quest (its journal; the finale's, Where the Fold Is), so
# nothing in a chapter shows before the chapter opens. A quest whose only dependencies are in earlier chapters would
# (chapter 5's essence farm once showed up as soon as chapter 2's was done), so this stops the build.
def check_openings(chapters):
    quests = {f"{c.key}/{q['key']}": q for c in chapters for q in c.quests}
    def deps_of(chapter, q):
        return [d if "/" in d else f"{chapter}/{d}" for d in q["deps"]]
    owner = {f"{c.key}/{q['key']}": c.key for c in chapters for q in c.quests}
    memo = {}
    def behind(qid, opening):
        key = (qid, opening)
        if key not in memo:
            memo[key] = False
            if qid == opening:
                memo[key] = True
            elif qid in quests and quests[qid]["deps"]:
                ds = deps_of(owner[qid], quests[qid])
                memo[key] = (all if quests[qid]["any_dep"] else any)(behind(d, opening) for d in ds)
        return memo[key]
    for c in chapters:
        if c.key.startswith("chapter_"):
            opening = f"{c.key}/journal"
        elif c.key == "finale_the_fold":
            opening = f"{c.key}/coordinates"
        else:
            continue
        early = [q["key"] for q in c.quests if not behind(f"{c.key}/{q['key']}", opening)]
        assert not early, f"{c.key}: these can show before the chapter opens: {early}"
check_openings(ch)

# John's own wording, which wins over the text above (see the file's header).
apply_text_overrides(ch, os.path.join(os.path.dirname(os.path.abspath(__file__)), "quest_text.toml"))
marks_total = pay_out()
out = sys.argv[1]
qdir = os.path.join(out, "config/ftbquests/quests")
import shutil
shutil.rmtree(qdir, ignore_errors=True)
build(ch, out, TABLES)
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

# The chapter each item belongs to, for the chests (loot/ChapterLootModifier in the mod: a chest never gives a player
# anything from a chapter after theirs, John's call): an item tag per chapter, eternalblade:chapter/1 to /10, of what
# its quests are the first to ask for, written into the pack's own data. The finale and the epilogue are 10. Left out:
# the mod's own items (a journal or Schematic in a chest is always meant to be there), and everyday things a later quest
# happens to ask for, which chests may give any time.
EVERYDAY = {"minecraft:apple", "minecraft:paper", "minecraft:book", "minecraft:bucket", "#minecraft:boats", "minecraft:melon_slice",
            "minecraft:glistering_melon_slice", "minecraft:golden_carrot", "minecraft:potion", "minecraft:flint_and_steel"}
# Things found only in chests (or, for the elytra, a frame Lootr can turn into one). A chest holds back anything on these
# lists until the player has held one (story/Unlocks in the mod), so on them nobody could ever get their first. The
# forgotten pickaxe can be made, but the Undergarden's depleted mines give one to whoever hasn't yet, so it's left out too.
CHEST_ONLY = {"minecraft:heart_of_the_sea", "minecraft:netherite_upgrade_smithing_template", "minecraft:elytra",
              "minecraft:ward_armor_trim_smithing_template", "undergarden:forgotten_pickaxe"}
# Things no quest asks for that the Exchange also keeps back (see its offers).
LATER_FINDS = {5: ["minecraft:enchanted_golden_apple"]}
def story_chapter(c):
    if c.key == "prologue": return 0
    if c.key.startswith("chapter_"): return int(c.key.split("_")[1])
    if c.key in ("finale_the_fold", "epilogue"): return 10
    return None
def asked_for(task):
    """The items and #tags an item task asks for (through FTB Filter System's smart filter too)."""
    if task.get("type") != "item": return []
    it = task["item"]
    if it["id"] != "ftbfiltersystem:smart_filter": return [it["id"]]
    f = it.get("components", {}).get("ftbfiltersystem:filter", "")
    return ["#" + t for t in re.findall(r"item_tag\(([^)]*)\)", f)] + re.findall(r"(?<![_a-z])item\(([^)]*)\)", f)
first = {}
for c in sorted((c for c in ch if story_chapter(c) is not None), key=story_chapter):
    for q in c.quests:
        for task, _ in q["tasks"]:
            for entry in asked_for(task):
                first.setdefault(entry, story_chapter(c))
for n, extra in LATER_FINDS.items():
    for entry in extra: first.setdefault(entry, n)
tag_dir = os.path.join(out, "kubegroovy/data/eternalblade/tags/item/chapter")
shutil.rmtree(tag_dir, ignore_errors=True)
os.makedirs(tag_dir)
for n in range(1, 11):
    entries = sorted(e for e, at in first.items() if at == n and e not in EVERYDAY | CHEST_ONLY and not e.startswith(EB))
    with open(os.path.join(tag_dir, f"{n}.json"), "w") as f:
        json.dump({"values": [{"id": e, "required": False} for e in entries]}, f, indent=2)
        f.write("\n")
print(sum(len(c.quests) for c in ch), "quests in", len(ch), "chapters;", marks_total, "Marks from the story quests")
