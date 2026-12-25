# Mod list

The pack starts from **All the Mods 11** (26.1.2), keeps its tech, storage, exploration, building and quality-of-life
mods, and leaves out every magic mod and anything that would let players skip the intended weapons and armor. Every
mod here resolved to a NeoForge 26.1.2 file on CurseForge, and a check of every jar's own metadata found each
required dependency in the pack. The full list is the `mods/` folder; this page explains the choices.

## Added (not in ATM 11)

| Mod | Why |
|---|---|
| Iron Vault | Storage and autocrafting; it grows with the story from the prologue to the finale |
| Storms | Supercells and tornadoes, hurricanes, blizzards, sand storms and earthquakes: Halcyon's weather, the Stormeye Anchor's chapter and Entropy's Tempest |
| Modern Mekanism | Unofficial 26.1.2 port of Mekanism. ATM 11 has no Mekanism. |
| Modern Mekanism: Generators | Heat, wind, fission, fusion; chapters 1, 5 and 9 |
| Flux Network Recreated | Sends chapter 6's reactor power home from the mining dimension, then wireless power at fusion scale for the Forge, the Fold Gate and the Uplink. A port of Flux Networks, which has no 26.1.2 release; each Plug and Point has an "Unlimited" switch. Only a month old, so test it with a real fusion reactor. |
| Complementary Shaders (Reimagined and Unbound) | Shader packs, in `shaderpacks/`. Euphoria Patches patches exactly this release (r5.10.1); without it, Euphoria shows a "shader not found" popup on every launch and copies a download link to the clipboard. Shaders stay off until a player picks one in Video Settings > Shader Packs. When Euphoria Patches updates, update these to the release it names |
| Corail Tombstone | Graves in place of ATM 11's Epitaphs: a player who dies leaves their things in a grave, comes back as a ghost for two minutes (Ghostly Shape: mobs leave them alone and nothing hurts them, until they attack, open a chest or break a block) and gets a Grave's Key that points to the grave. Crafted with an ender pearl, the key teleports them to it, in any dimension. The pack keeps only that, Tombstone's enchantments (Soulbound keeps an item through death) and its decorative graves and marble; its magic is turned off (see [Turned off in the pack](#turned-off-in-the-pack)) |
| Hide Experimental Warning (and its library, Collective) | Minecraft calls any world whose dimensions or biomes come from mods "experimental" and warns about it each time the world is created or opened. The warning is harmless here, and ATM 11's fix, Yeetus Experimentus, has no 26.1.2 release |

**Why Modern Mekanism:** the other 26.1.2 port, *Mekanism: Version Locked*, has more downloads and was tested with
ATM 11, but its author has frozen it at 26.1.2 and won't fix a MekaSuit rendering bug. Modern Mekanism follows
upstream Mekanism (10.8.8) and is actively updated, but it is only days old, so watch it closely in play testing.

## Left out of ATM 11

| Mod | Reason |
|---|---|
| Ars Magica: Legacy, EvilCraft, Forbidden and Arcanus, ForceCraft, Just Another Witchery Remake, Mahou Tsukai, Neo Vitae, Occultism, Reliquary Reincarnations, Roots Classic, Thaumaturge, Theurgy, Applied Thaumaturge, Auroral | Magic, or magic-flavored |
| Potions Master | Potions and alchemy |
| Apotheosis, Apothic Enchanting, Apothic Spawners | Affix loot and very high enchantments make gear too strong; players should rely on the intended weapons and armor |
| Apothic Attributes, Gateways to Eternity | Removed by choice. Gateways needed Apothic Attributes, and Apothic Attributes' Potion of Flying gave creative flight |
| Iron's Gems 'n Jewelry, Iron's Arms 'n Artifice (and Iron's Lib) | Removed by choice |
| Artifacts | About 40 accessories from chests (a snorkel, night-vision goggles, a double-jump bottle, fire immunity) that duplicate the Relics' perks and add power outside the intended gear |
| Hephaestus Tools, Hephaestus: Metalworks (and Player Animation Library) | Removed by choice: the pack's gear follows the story's own armor and weapon tiers |
| Just Dire Things | Its tools and armor give creative flight, lava immunity, water breathing, night vision, death protection and invulnerability, and two abilities (Phase and Eclipse Gate) go straight through walls, vault doors included |
| Oritech (and Athena) | Removed by choice. Its player augments also gave creative flight, night vision, water breathing and a portal home |
| Ender IO, Ender IO: Endergy | Removed by choice. Pipez, Modular Routers, Super Factory Manager, Integrated Tunnels and Mekanism move items, fluids and power |
| Refined Storage and its add-ons: Refined Types, Refined Construction Sticks, Refined Flow Analytics, Refined Fluid Substitution, RS Curios Integration, RS JEI Integration, RS Quartz Arsenal, Cable Tiers, Extra Disks, Universal Grid, Interdimensional Wireless Transmitter, Step Crafter | Iron Vault and AE2 already cover storage (and Iron Vault takes AE2 disks) |
| Enderthing | DimStorage does shared chests, and tanks too |
| Sophisticated Storage, Sophisticated Storage in Motion | Removed by choice: only Sophisticated Backpacks (and the Sophisticated Core it needs) stays. Iron Vault and DimStorage cover storage, and nothing else in the pack needed either mod |
| Cobblegen Galore | Removed by choice: no recipe in the pack takes more than 8 cobblestone, nothing uses compressed stone, and mining (Ultimine, the Mining Gadget, the quarry) or a plain cobblestone generator gives more than enough |
| wd's Selling Bin | Removed by choice: it ships with no prices and no currency, so it did nothing, and paying Meridian Marks would make them endless. Farming for Blockheads' Shipping Bin already buys crops for emeralds |
| AE2's add-ons: Applied Energistics 2 Wireless Terminals, ExtendedAE, ME Requester, AE2 Import Export Card, AE2 Network Analyser, Applied Flow Analytics, AEInfinityBooster, Applied Construction Sticks (and Glodium) | Removed by choice: AE2 is in the pack for its Growth Accelerators beside Mystical Agriculture, not as a storage network (Iron Vault is that). Base AE2 still has its own Wireless Terminal. ExtendedAE also crashed Macs at startup |
| GeOre | Removed by choice: ore geodes add another source of the same ores, and nothing in the pack needed them |
| Functional Storage (and Titanium) | Removed by choice: Iron Vault's network covers storage. Titanium was a library only Functional Storage needed |
| Integrated Terminals, Integrated Crafting | Removed by choice: Iron Vault is the storage network. Integrated Dynamics and Integrated Tunnels stay, and need neither |
| Classic Pipes, BBL Routers, Logistics Network | Pipez, Modular Routers, Super Factory Manager, Integrated Tunnels and Mekanism already move items |
| Generator Galore | Mekanism and Powah make the power |
| Simple Magnets | Iron Vault, Sophisticated Backpacks, Utilitarian and the MekaSuit all have magnets |
| Kotlin for Forge, Valhelsia Core, Deimos, Atlas API, Forge Config API Port, wd's Tooltips Library | Libraries nothing in the pack uses: they served ATM 11 mods that were left out |
| Starcatcher | Removed by choice. Its fishing minigame isn't part of the story, and it gave every player a guidebook and rod on first join |
| All the Ores | Removed by choice. Nothing in the pack needs it: Mekanism, Ice and Fire and Croptopia add the shared ores (tin, lead, osmium, uranium, silver, sapphire, fluorite, salt). Aluminum, platinum, iridium, nickel, zinc, cinnabar, ruby and peridot have no ore now; only optional recipes used them (Mystical Agriculture seeds, GeOre geodes), and those switch themselves off |
| Railcraft Reborn | Removed by choice: no chapter uses trains. Its guide book recipe also had no result, which stopped JEI from starting and crashed the first screen opened in a world |
| The Aether II | A whole dimension the story doesn't use, now that Halcyon has taken its chapter |
| Aquaculture 2 | Removed by choice: nothing in the story uses it, and its Neptunium armor is a long fishing grind |
| Silent Gear, Silent Gear Metalworks, Silent's Gems (and Silent Lib) | Removed by choice: the pack's armor follows its own tiers, from copper to the MekaSuit, and Silent Gear filled every new player's inventory with blueprints |
| Advanced AE | Removed by choice: its Quantum Armor is another top-tier armor outside the story's progression |
| Productive Bees, Productive Trees, Productive Farming, Productive Metalworks | Removed by choice: bees and trees make almost every resource, which competes with Mystical Agriculture, the backbone of the middle chapters |
| Energized Power | Removed by choice: a third power and machine mod next to Mekanism and Powah |
| LaserIO | Removed by choice: Super Factory Manager (with its programmed fuel disk), Pipez and Modular Routers move everything, and nothing else in the pack used it |
| More Red | Removed by choice: its logic gates and red alloy wire were only an optional side quest; nothing in the story or in any other mod used them. Worlds played with it keep its data on their chunks: the companion mod notes once that it's skipped, rather than an error per chunk (`mixin/world/AttachmentHolderMixin`, for any mod that leaves) |
| BBL Strainers | Removed by choice: a slow, passive way to sift ores out of blocks, with no part in the story. BBL Core stays: In World Recipes uses its code without listing it as a dependency |
| Allthemodium | ATM's own metals and dimensions; they would compete with Eternium as the ultimate metal and with the Fold as the special dimension |
| All The Tweaks, ATM: Compat, Mystical Customization | Specific to the ATM packs |
| No Chat Reports, Yeetus Experimentus | No NeoForge 26.1.2 file on CurseForge |
| Epitaphs | Replaced by Corail Tombstone, whose Grave's Key and ghostly respawn the pack prefers to Epitaphs' soul bottle |
| Resource packs and other shader packs | Players can add their own |

## Turned off in the pack

Files in `kubegroovy/data/` override the mods' own data files. Each one below turns a recipe off with a
`neoforge:conditions` entry of type `neoforge:never` (NeoForge 26.1 renamed `neoforge:false`, and a file with the old
name fails to load). Creative flight is the Skyward Gyroscope's perk, so nothing else gives
it during the chapters.

| What | File |
|---|---|
| Mystical Agriculture's Flight augment | `kubegroovy/data/mysticalagriculture/recipe/augment/flight.json` |
| Mekanism's Jetpack and Armored Jetpack: Iron Jetpacks covers jetpacks, and the Skyward Gyroscope takes a diamond one | `kubegroovy/data/mekanism/recipe/jetpack.json`, `jetpack_armored.json`. Both are hidden from JEI by `kubegroovy/data/c/tags/item/hidden_from_recipe_viewers.json` |
| Every pylon but the Harvester Pylon (Expulsion, Infusion, Interdiction, Protection), and the filters they take | `kubegroovy/data/pylons/recipe/*.json`. They're also hidden from JEI by `kubegroovy/data/c/tags/item/hidden_from_recipe_viewers.json`. The Infusion Pylon gives permanent potion effects, which would undercut the armor progression |
| Corail Tombstone's magic: scrolls, tablets, books, dusts, gemstones, rituals and their Ritual Flute and lore scrolls, familiars, undead minions, the Flying Carpet (a mount that flies wherever you look), the Receptacle of Soul and Voodoo Poppet (both stop a death), the Ankh of Prayer and the Fishing Rod of Misadventure. 52 items in all | Most go off in its configs (see [Set in the pack's configs](#set-in-the-packs-configs)), which also drop their recipes, trades and loot. The rest: `kubegroovy/data/tombstone/recipe/*.json` turns off the 8 recipes with no config switch; `kubegroovy/data/tombstone/tags/worldgen/biome/has_structure/*.json` empties the biome lists of its abandoned graves, whose graves hand out Ritual Flutes; `kubegroovy/data/eternalblade/tags/item/removed.json` lists all 52, which JEI hides (the tag is in `hidden_from_recipe_viewers`) and which the companion mod's `remove_items` loot modifier (`kubegroovy/data/eternalblade/loot_modifiers/remove_removed_items.json`) strips from every loot table, including the pools Tombstone adds in code to suspicious sand and gravel, undead and boss drops, fishing and cats' gifts. Tombstone also hands undead mobs extra drops in code, straight into their drops (Strange Scrolls and Tablets, scroll buffs, "Nights of Nour" lore scrolls from husks), and adds its scrolls' ancient, enchanted and engraved kinds to JEI after JEI has started, where the hiding tag doesn't reach; the companion mod's `loot/RemovedItems.java` takes the tagged items out of mobs' drops and any item landing in the world, clears any a player already holds when they log in, and its JEI plugin removes them from JEI's list. `tools/gen/tombstone.py` writes these files. Kept: the graves, Ghostly Shape, the Grave's Key, the enchantments, decorative graves, marble and memorial plaques |
| The Undergarden's Froststeel: all 22 recipes (ingot, nuggets, block, tools and armor) | `kubegroovy/data/undergarden/recipe/froststeel_*.json`. Its ore is turned off too, by `kubegroovy/data/undergarden/worldgen/placed_feature/froststeel_ore.json` (a count of 0), and its items are hidden from JEI by the same tag as the pylons. The armor chain goes from iron to cloggrum and utherium, and Froststeel would sit beside them. `tools/gen/armor_chain.py` writes these files |

Checked in game: `/recipe give` reports the Flight augment's recipe as unknown. The pylon recipes still need the same
check.

**Wandering traders** are vanilla's, and a game rule, not a data file, turns them off: the companion mod sets
`spawn_wandering_traders` (26.1's name for `doTraderSpawning`) to false the first time a world starts with it, and
never again, so `/gamerule spawn_wandering_traders true` brings them back for good. Nothing in the story needs them.

## Changed recipes

These replace a mod's recipe with one in `kubegroovy/data/` under the same name. Armor upgrades use Cucumber's
`cucumber:shaped_transfer_damage` recipe (the one Mystical Agriculture uses for its own armor), which copies the old
piece's enchantments, name and wear onto the new one, so players enchant once and keep it all the way up.

| What | Change | File |
|---|---|---|
| MFFS Reinforcement Module | Two Ultimate Control Circuits instead of two Nether Stars, so a force field can cage the first Wither. After that, Hostile Neural Networks makes the stars and nobody needs a cage | `kubegroovy/data/mffs/recipe/reinforcement_module.json` |
| MekaSuit (all four pieces) | A dragonsteel piece of the same slot, any element, in the middle instead of netherite, and an antimatter pellet instead of the Basic Induction Cell | `kubegroovy/data/mekanism/recipe/mekasuit_*.json` |
| Iron and diamond armor | The copper piece (for iron) or the utherium piece (for diamond) in the armor's gap, with the usual ingots or diamonds around it | `kubegroovy/data/minecraft/recipe/iron_*.json`, `diamond_*.json` |
| Cloggrum and utherium armor (the Undergarden) | The iron piece (for cloggrum) or the cloggrum piece (for utherium) in the armor's gap | `kubegroovy/data/undergarden/recipe/cloggrum_*.json`, `utherium_*.json` |
| Inferium armor | Mystical Agriculture's recipe with the netherite piece instead of the diamond one | `kubegroovy/data/mysticalagriculture/recipe/gear/inferium_*.json` |
| Dragonsteel armor (fire, ice and lightning) | The supremium piece in the armor's gap | `kubegroovy/data/iceandfire/recipe/dragonsteel_*.json` |
| Iron, cloggrum, utherium and diamond swords | Two of the tier's material over the sword before it (copper, iron, cloggrum, utherium), in the hilt | `kubegroovy/data/minecraft/recipe/iron_sword.json`, `diamond_sword.json`, `kubegroovy/data/undergarden/recipe/cloggrum_sword.json`, `utherium_sword.json` |
| Inferium sword | Mystical Agriculture's recipe with the netherite sword instead of the diamond one | `kubegroovy/data/mysticalagriculture/recipe/gear/inferium_sword.json` |
| Inferium pickaxe, axe, shovel, hoe and spear | Mystical Agriculture's recipe with the netherite tool instead of the diamond one | `kubegroovy/data/mysticalagriculture/recipe/gear/inferium_<tool>.json` |
| Inferium sickle and scythe | Mystical Agriculture's recipe, still round its diamond sickle or scythe (there's no netherite one), and a netherite ingot in the corner by the handle | `kubegroovy/data/mysticalagriculture/recipe/gear/inferium_sickle.json`, `inferium_scythe.json` |
| Dragonsteel swords (fire, ice and lightning) | The supremium sword in place of the wither bone hilt | `kubegroovy/data/iceandfire/recipe/dragonsteel_*_sword.json` |
| Atomic Disassembler | A dragonsteel sword of any element in the middle, the atomic alloy moved beside the handle | `kubegroovy/data/mekanism/recipe/atomic_disassembler.json` |
| Utherium Crystals and Rogdorium Infused Underbeans, in the Undergarden's Infuser | Four from each cluster or underbean instead of one, so a rogdorium goes four times as far | `kubegroovy/data/undergarden/recipe/utheric_cluster_to_utherium_crystal_infusing.json`, `rogdorium_infused_underbeans.json` |
| The Undergarden's Catalyst | Four iron capacitors (Iron Jetpacks) in the corners in place of copper ingots, so the iron jetpack's parts come before the Undergarden | `kubegroovy/data/undergarden/recipe/catalyst.json` |
| MekaSuit Jetpack Unit | A diamond jetpack (Iron Jetpacks) in place of Mekanism's jetpack, which is turned off | `kubegroovy/data/mekanism/recipe/module_jetpack_unit.json` |
| Meka-Tool | Mekanism's own recipe, but keeping the Disassembler's enchantments and name (the companion mod's `eternalblade:keep_shaped`); the Eternal Forge forges the Eternal Blade from it | `kubegroovy/data/mekanism/recipe/meka_tool.json` |

`tools/gen/armor_chain.py` writes the armor and sword rows above (all but the MekaSuit). Copper armor and swords, the
netherite smithing upgrades and Mystical Agriculture's prudentium to supremium recipes are the mods' own.

## Set in the pack's configs

| Mod | File | Setting |
|---|---|---|
| Better Compatibility Checker | `config/bcc-common.json` | The pack's name and version. They go into crash reports, and the server list marks a server that runs this mod with a different pack or version. `tools/set_version.py` sets the version (see the README's "Releasing") |
| Construction Sticks | `config/constructionstick-startup.toml`, `kubegroovy/data/constructionstick/tags/block/non_placable.json` | Out of the box the sticks won't place any Mekanism block with a block entity: `BEList` names the whole mod, so thermal evaporation blocks, structural glass, casings, pipes and cables were all refused. The pack drops `mekanism` from `BEList` and puts only the 121 Mekanism and Mekanism Generators blocks that keep contents on their item (bins, tanks, energy cubes, machines, factories, the personal chest; every block whose loot table copies components) in the `non_placable` tag. A stick places a blank block and uses up the matching item from the inventory, so those would lose what they held. The file holds only these settings; NeoForge fills in the rest |
| Curios API | `kubegroovy/data/eternalblade/curios/entities/curio.json` | Gives every player Curios' general "curio" slot (one), which nothing in the pack gave them, so the items that mods mark for it have somewhere to go: AE2's wireless terminals and portable cells (AE2's Open Wireless Terminal key finds a terminal there), Integrated Terminals' portable terminal, Powah's batteries (which charge your gear from it) and Utilitarian's restraining order. Iron Vault's wireless terminal doesn't use Curios: its Open Wireless Terminal key finds it anywhere in the main inventory |
| Corail Tombstone | `config/tombstone-common.toml`, `config/tombstone-server.toml` | Its magic off: every magic item but the Grave's Key (`allowedMagicItems`), its potions, the Grave Guardian, Grave Souls (`soul_chance = 0`: they enchant magic items and teach rituals), holiday events and its undead village sieges (`handle_village_siege = false`). It also saves a copy of each player as they die (`backup_on_death = true`), besides the one it takes every 40 minutes, and keeps the last 15: `/tbrecovery load_player <player> <copy>` puts one back, replacing their inventory, XP, ender chest and position. See [Turned off in the pack](#turned-off-in-the-pack) for the rest. NeoForge reads server configs from `config/`; a world's `serverconfig` folder overrides one only with a copy of its own. The files hold only these settings; NeoForge fills in the rest |
| Explorer's Compass | `config/explorerscompass-common.toml` | `structureBlacklist = ["eternalblade:*", "minecraft:mansion"]` hides any structure the companion mod adds, so players find its places through the story, and the woodland mansion, whose map chapter 3 has players buy from a master cartographer. It has none yet: the Waygate, Halcyon's ruined towns and the Maelstrom are built by its code, and the Meridian vaults under the vanilla and modded structures the compass still finds. Everything else is the default |
| FancyMenu | `config/fancymenu/options.txt`, `customizablemenus.txt`, `customization/eternal_blade_*.txt` | `show_welcome_screen = 'false'` skips the welcome window FancyMenu shows on the first launch, which is meant for pack makers. The title screen layout puts the pack's art (the loading screen's image) behind the menu and hides the Minecraft logo and splash text, so the art's own title shows. It also writes the pack's name and version in the top left corner, from `tools/set_version.py`. The other three put the same art behind the screens a world loads and closes through: "Preparing Resources..." (and "Saving world", the same screen, when leaving a single-player world), "Loading terrain...", and the blank progress screen shown when leaving a server, in place of the blurred panorama or world. Seven more put it, blurred and darkened as vanilla does its panorama, behind the menus off the title screen: the world list, Create New World, Edit World, the server list, Add Server, Direct Connection and the online-play warning. In-game menus (pause, options) keep the blurred world. `customizablemenus.txt` turns customization on for each of these screens, which a layout needs. Every other screen shown with no world loaded (the options and their pages, the accessibility screen that offers the Narrator on the very first launch, the mod list) gets the same art from the companion mod (`client/MenuArt`), drawn where Minecraft would draw its panorama and blurred and darkened the same way |
| Hostile Neural Networks | `kubegroovy/data/hostilenetworks/hostilenetworks/data_models/evoker.json` | An evoker Prediction makes eight Totems of Undying, not two; the rest of the file is the mod's own (7.1.0). John's call, to match a Blend making eight ingots. If the mod's file changes, update this copy |
| Hostile Neural Networks | `kubegroovy/data/hostilenetworks/hostilenetworks/model_tiers/basic.json` | A data model reaches Basic, the first tier a Simulation Chamber will run, after two kills instead of six (`required_data`), whatever the mob. John's call: evokers are few. The later tiers are as they were (54, 354 and 1,254) |
| Ice and Fire | `config/iceandfire/iaf-client.json` | `customMainMenu = false` turns off Ice and Fire's book-style title screen, so the pack's own shows |
| Ice and Fire | `config/iceandfire/iaf-common.json` | `seaSerpent.spawnChance = 0.0` stops sea serpents from spawning: they hit far too hard for the armor players have when they first go to sea. Dragonsteel armor is 5, 15, 11 and 5 armor with 5 toughness a piece (36 and 20 for a set, DESIGN.md's armor chain); the companion mod sets the same numbers. Dragon scale armor is 2, 4, 3 and 1 armor (helmet to boots) with no toughness, 10 for a set, copper's (it was 26 armor and 8 toughness; DESIGN.md's armor chain); the companion mod sets these too. Every other setting is Ice and Fire's default, but for dragon griefing (next row) |
| Ice and Fire | `config/iceandfire/iaf-common.json` | `dragon.griefing`, `dragon.tamedGriefing` and `dragon.digWhenStuck` off (`dragon.softBlockGriefing` was already): dragons, wild or tamed, break no blocks, with their bodies, breath or fire charges, and don't dig out when stuck. They used to plough through hills and buildings; now they bump into them like other mobs (John's call). The check is Ice and Fire's `DragonUtils.canGrief`, which `breakBlocks`, the breath and the charges all ask |
| Ice and Fire | `kubegroovy/data/iceandfire/recipe/dragonforge/*.json` (written by `tools/gen/armor_chain.py`) | The dragonforge's six recipes with a tenth of their time: 100 ticks of breath for a dragonsteel ingot (1,000 by default) and 75 for a bottle of dragon blood (750). The forge loses a tick's progress for each tick without breath, so at the default a dragon's bursts kept undoing it. John's call: it was a grind |
| Powah | `kubegroovy/data/eternalblade/recipe/energizing/charged_ender_pearl.json` | An Energizing Orb recipe: an ender pearl and 500,000 FE (a charged snowball's cost) make Storms' Charged Ender Pearl, which only charged endermen dropped. John's call: getting them was a grind |
| Jade | `config/jade/disabled_plugins.json` | Switches off The Undergarden's own Jade plugin, which can't load (see the bugs below); the companion mod's takes its place |
| Pylons | `config/pylons-server.toml` | `harvesterRequiresPower = true`: the Harvester Pylon runs on FE (5 FE per crop) instead of wearing down a hoe. NeoForge reads server configs from `config/`; a world's `serverconfig` folder overrides one only with a copy of its own. Every other setting is the default |
| Modern Mekanism | `config/Mekanism/general.toml` | The SPS's `inputPerAntimatter = 10` (default 1000) and `energyPerInput = 10000000` (default 1000000): an antimatter pellet takes 10,000 mB of polonium and 100 billion FE, where Mekanism's defaults take a million mB (a thousand polonium pellets' worth, from ten million mB of waste) and a trillion FE. John's call: the default was the one grind in the pack. Only these two settings are in the file; NeoForge fills in the rest |
| Storms | `kubegroovy/data/storms/loot_table/entities/charged_enderman.json` | Storms' own loot table (unchanged through 1.11.1), but Looting adds up to one Charged Ender Pearl a level to the one a player's kill drops. If Storms' table changes, update this copy |
| NeoForge loading screen | `config/fml/theme-default.json`, `theme-darkmode.json`, `eternal-blade-loading.png` | The pack's art as the background of the early loading screen, with the Mojang logo hidden so the Blade shows. The theme extends NeoForge's built-in one, so the progress bars and memory readout stay. The image must be a PNG |

## Bugs the pack fixes

| Mod | Bug | Fix |
|---|---|---|
| Utilitarian 0.24.1 | When a world-data file can't be written, it logs "File … not saved" and then throws, where vanilla only logs. The game writes saved data as a chain of saves, each waiting for the one before, so one failure skips every save after it for the rest of the session, silently, while the data counts as saved. On Windows a file can be locked for a moment while Simple Backups copies the world: that cost John's family two Tidewalker's Astrolabes and a Schematic stored in Iron Vault after one such failure (a Lootr file, at a backup) | The companion mod catches the failure around each file's write, so the other files still save, and writes that file again at the next save (`mixin/world/SavedDataStorageMixin`) |
| Super Factory Manager 4.34.0 | Built against a Mekanism whose `ChemicalStack` has `amount()` and `tags()`; the pack's Modern Mekanism 10.8.8 has `getAmount()` and keeps the tags on the chemical's holder (every other Mekanism call SFM makes matches). So the first time a Factory Manager's program moves a chemical, the server crashes: "NoSuchMethodError: 'long mekanism.api.chemical.ChemicalStack.amount()'". It took down John's family's world at chapter 6's fuel line | A mixin in the companion mod points the two calls at Modern Mekanism's (`mixin/compat/sfm/ChemicalResourceTypeMixin`) |
| Pylons 6.0.1 | With power on, as the pack sets it (`harvesterRequiresPower`), the Harvester Pylon never harvests: it shows "Not enough power." with a full 1,000 RF buffer. Its energy store lets nothing out, so cables can't drain it, but the harvester takes its own 5 RF a block through that same way out and gets nothing. 6.0.1 is the newest Pylons for 26.1 | A mixin in the companion mod lets the harvester's own draw take what's stored (`mixin/compat/pylons/HarvesterPylonTileMixin`); cables still can't drain it |
| The Undergarden 0.9.9 | Its Jade plugin was written for an older Jade: it builds on two harvest classes (`ToolHandler`, `SimpleToolHandler`) that Jade 26.1 no longer has, so the class can't load ("Failed to load plugin from The Undergarden" in the log). Without it, Jade gives away a Mysterious Pot lying in wait, and shows no tool for the blocks only a forgotten tool mines (dreadrock and its kin, rogdoric ancient root) | `config/jade/disabled_plugins.json` switches the broken plugin off, and the companion mod's own Jade plugin (`compat/undergarden/`) does both jobs on Jade's current API: the pot passes for a Depthrock Pot, and those blocks show the forgotten tool that mines them |
| The Undergarden 0.9.9 | Its JEI plugin hands JEI every Infuser recipe as a conversion recipe, but one of them, `armor_infusing` (armor in, the same armor out), is another kind, so JEI throws the whole list away and the Infuser's page is empty, the utherium crystal recipe included. The log shows "Caught an error from mod plugin: class quek.undergarden.compat.jei.UGJEIPlugin" | A mixin in the companion mod passes JEI only the conversion recipes, so the page shows all five again |
| Dungeons Arise 2.1.71 | Its `ignores_ensnaring` entity tag names `minecraft:potion`, which Minecraft split into splash and lingering potions, so the whole tag fails to load, and with it the predicate that keeps the Ensnaring enchantment's fangs off players, items, arrows and the like. The log shows "Missing tag: 'dungeons_arise:ignores_ensnaring'" | `kubegroovy/data/dungeons_arise/tags/entity_type/ignores_ensnaring.json` replaces it with the same list, naming both potions |
| Dungeons Arise 2.1.71 | Five of its advancements give their icon as `{"item": ...}`, where Minecraft now wants `{"id": ...}`, so they fail to load ("No key id in MapLike" in the log). Two others, the fishing hut and Thornborn Towers, hang from a Small Prairie House advancement that the mod no longer ships, along with the structure, so they don't load either | `kubegroovy/data/dungeons_arise/advancement/`: the five with the icon key fixed, and the fishing hut and Thornborn Towers moved under the mod's root advancement, as 18 of its others are |
| Hostile Neural Networks 7.1.0 | The Loot Fabricator's screen shows "Air" for a drop of more than the item stacks to: the evoker's Totems of Undying (two in the mod, eight in the pack) and the snow golem's 32 snowballs. It builds the pictures with vanilla's strict `ItemStackTemplate.create`, which refuses such a stack; the machine and the mod's JEI page use a helper that allows it, so picking the "Air" does make the totems | A mixin in the companion mod makes the screen's pictures the way the machine makes the drop |
| FTB Library 26.1.2.13 | Its jar marks Ice and Fire's stone statue and The Undergarden's gwibling as having no face icon in the quest book with `.invisible` files, a format it has since replaced, and logs an error for each: "Entity ... is using legacy invisible texture, please update it to use the new system!" The icons work as meant, and a resource pack can't take a file away | A mixin in the companion mod logs that one message at debug level instead; FTB Library's other messages are untouched |
| Super Factory Manager 4.34.0 | It registers its Buffer block only in its developers' own test runs, but ships the Buffer's loot table, which names an item that doesn't exist: "Unknown registry key ... sfm:buffer" | `kubegroovy/data/sfm/loot_table/blocks/buffer.json`, an empty table for the block that isn't there |
| Iron Furnaces 4.4.2 | The Heater's loot table drops `minecraft:air` (the block drops itself in code, keeping its power and name), which Minecraft now refuses: "Item must not be minecraft:air" | `kubegroovy/data/ironfurnaces/loot_table/blocks/heater.json`, an empty table: the Heater still drops itself as before |
| Towns and Towers 1.13.11 | Its sparse jungle (Polynesian) village's meeting point asks for a template pool, `kaisyn:village/sparse_jungle_polynesian/villager_village_chief`, that it doesn't ship, so the village chief never spawns there: "Couldn't find template pool reference" in the log. The chief's piece itself is in the jar | `kubegroovy/data/kaisyn/worldgen/template_pool/village/sparse_jungle_polynesian/villager_village_chief.json`, the missing pool, holding the chief's piece as the mod's other villager pools do. Villages already generated keep their missing chief |
| Wither Skeleton Tweaks 11.0.1 | It still ships NeoForge's old list of loot modifiers, `data/neoforge/loot_modifiers/global_loot_modifiers.json`. NeoForge 26.1 loads every file in that folder as a loot modifier of its own, so it tries to read the list as one and fails: "Couldn't parse data file 'neoforge:global_loot_modifiers'". Its real modifier, `wstweaks:wstmodifier`, loads either way | `kubegroovy/data/neoforge/loot_modifiers/global_loot_modifiers.json`, with a `neoforge:never` condition, so NeoForge skips the file |

## Known issues

Not fixed yet; worth coming back to.

| Issue | What we know | To try |
|---|---|---|
| A couple of seconds of white noise in the audio when a world loads | Not confirmed, but it most likely falls in the few seconds after joining when the game's main thread is busy and the processor is close to fully loaded: JEI builds its index on the main thread ("Starting JEI took 5.040 seconds" in one player's log), and then Sodium starts its chunk builders (10 threads on that machine) while the world's own chunk work runs. No sound in the pack should be playing then (Storms' wind and hail stay silent with no storm near), so the likely cause is the audio mixer falling behind | Lower Sodium's Chunk Builder Threads (Video Settings, Performance) to 4 to 6 and see whether it goes; mute Music, Weather and Ambient one at a time to rule out a particular sound. If the threads help, ship Sodium's options in `config/`. JEI's low-memory search setting shortens its startup, at the cost of slower searches |
| Euphoria Patches crashes a dedicated server at startup | It's a client-only mod (it patches shader packs), but packwiz lists it for both sides, so a server built from the pack loads it and fails: "NoClassDefFoundError: net/minecraft/client/multiplayer/ClientLevel" | Set `side = "client"` in `mods/euphoria-patches.pw.toml`, and check the other client-only mods (Iris, Sodium Extra, the shader packs) the same way, before anyone hosts the pack on a server |

## Pinned versions

| Mod | Pinned at | Why |
|---|---|---|
| Sodium | 0.9.2 | Sodium 0.9.4 refuses to load with Iris older than 1.11.5, and the newest Iris on CurseForge is 1.11.4 |
| Sodium Extra | 0.9.5 | The release built for Sodium 0.9.2 |

When Iris 1.11.5 or newer reaches CurseForge, unpin both (`packwiz unpin sodium`, `packwiz unpin sodium-extra`),
update, and run the dependency check (see the README).

**Kept despite the name:** AllTheCompressed comes from the ATM team but is a general utility (compressed blocks)
that works in any pack. The Eternium Generator's recipe uses its Compressed Netherite Blocks. Its compressed nether
star blocks need All The Tweaks, which isn't in the pack, so the companion mod adds its own.

**Gear to keep an eye on:** Ice and Fire's dragonsteel and Baubley Heart Canisters still make
players stronger during the chapters. That's fine for the story, and Entropy ignores all of it: only the Eternal
Blade hurts it and only the Eternal Armor's shield stops its attacks.

## Everything in the pack

- Additional Enchanted Miner
- Agritech: Evolved (ATE)
- AllTheCompressed
- AppleSkin
- Applied Energistics 2
- Architectury API
- AttributeFix
- Balm
- Baubley Heart Canisters
- BBL Core
- Better Advanced Tooltips
- Better Advancements
- Better Compatibility Checker
- Building Gadgets
- Camol
- Charging Gadgets
- Chisel 3
- Clean Swing Through Grass
- Clickable advancements
- Cloth Config API (Fabric/Forge/NeoForge)
- Clumps
- Collective
- Comforts
- Common Capabilities
- Configured
- Construction Sticks
- Corail Tombstone
- Controlling
- Cooking for Blockheads
- Crafting on a stick
- Crafting Tweaks
- Crash Assistant
- Crash Utilities
- Cristel Lib
- Croptopia
- Crystalix
- CTM Lib
- Cucumber Library
- Cupboard
- Curios API
- Cyclops Core
- Default Options
- DimStorage
- Drippy Loading Screen
- Dungeon Crawl
- Dyenamics
- Easy Piglins
- Easy Villagers
- EdivadLib
- Enchantment Descriptions
- Energy Meter
- EpheroLib
- Euphoria Patches
- ExoConfig
- Explorer's Compass
- Extreme sound muffler - (Neo)Forge
- Fancy Tab Sections
- FancyMenu
- Farming for Blockheads
- FastFurnace
- FastSuite
- FastWorkbench
- FerriteCore ((Neo)Forge)
- Fireproof Boats
- FlickerFix
- Flux Network Recreated
- FramedBlocks
- Framework
- FTB Chunks (NeoForge)
- FTB Essentials (Forge & Fabric)
- FTB Filter System
- FTB Library (NeoForge)
- FTB Quests (NeoForge)
- FTB Ranks (NeoForge)
- FTB Teams (NeoForge)
- FTB Ultimine (NeoForge)
- FTB XMod Compat
- GeckoLib
- Get It Together, Drops!
- GuideME
- Hide Experimental Warning
- Hostile Neural Networks
- I'm Fast
- IceAndFire Community Edition
- ImmediatelyFast
- In World Recipes
- Integrated Dynamics
- Integrated Tunnels
- Inventory Essentials
- Iris & Oculus Search
- Iris Shaders
- Iron Furnaces
- Iron Jetpacks
- Iron Vault
- Item Collectors
- Jade 🔍
- JEI Stuff
- Jonn's Trophies
- JourneyMap
- Jumpy Boats
- Jupiter
- Just Enough Archaeology
- Just Enough Items (JEI)
- Just Enough Professions (JEP)
- Just Enough Recipe Sharing (JERS)
- Just Zoom
- KeyBind Bundles
- KeybindsPurger
- Konkrete
- KubeGroovy
- Lithostitched
- Lootr (Forge & NeoForge)
- Luminax
- Macaw's Bridges
- Macaw's Doors
- Macaw's Fences and Walls
- Macaw's Furniture
- Macaw's Lights and Lamps
- Macaw's Paths and Pavings
- Macaw's Roofs
- Macaw's Stairs
- Macaw's Trapdoors
- Macaw's Windows
- Max Health Fix
- Measurements
- Melody
- MezzConfig
- Mining Gadgets
- Modern Mekanism
- Modern Mekanism: Generators
- ModernFix
- Modonomicon
- Modular Force Field Systems (MFFS)
- Modular Routers
- More Dragon Eggs
- More Overlays Updated
- Mouse Tweaks
- MrCrayfish's Furniture Mod: Refurbished
- Mystical Agradditions
- Mystical Agriculture
- Mystical Agriculture Tiered Crystals
- Mystical Automation
- Nature's Compass
- Nether Trials & Chambers
- NetherPortalFix
- NoMoreCraters
- Nullscape
- OpenBlocks Elevator
- Oracle Index
- Patchouli
- Pipe Connector
- Pipez
- Placebo
- Potentials
- Powah! (Rearchitected)
- Prickle
- Pylons
- Ranged Pumps
- Regions Unexplored
- Scalable Cat's Force
- Searchables
- Shogi
- Simple Backups
- Sky Aesthetics
- Sodium
- Sodium Extra
- Sophisticated Backpacks
- Sophisticated Core
- spark
- Spice of Life: Carrot Edition
- Spider Overhaul
- Stellaris
- Super Factory Manager ( SFM )
- SuperMartijn642's Config Lib
- SuperMartijn642's Core Lib
- Tectonic
- Terralith
- The Undergarden
- Toast Control
- Tool Belt
- Towns and Towers
- Training Dummy
- Transmog
- Trash Cans
- TrashSlot
- Underground Villages
- Underwater Village - Oceanic Structures
- Uranus
- Utilitarian
- Villages&Pillages
- Waystones
- When Dungeons Arise - Forge!
- Wither Skeleton Tweaks
- WITS (What Is This Structure?)
