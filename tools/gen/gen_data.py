# Writes the companion mod's lang, data and model files into mod/src/main/resources.
import json, os, sys, shutil
sys.path.insert(0, os.path.dirname(__file__))
from text import *

ROOT = sys.argv[1]  # mod/src/main/resources
NS = "eternalblade"

def write(path, obj):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")

# Start from a clean slate for the generated folders, but keep mixins and anything else hand-written.
for d in ["assets/eternalblade/lang", "assets/eternalblade/items", "assets/eternalblade/models", "assets/eternalblade/blockstates",
          "assets/eternalblade/equipment",
          "assets/eternalblade/patchouli_books", "data/eternalblade", "data/curios", "data/neoforge", "data/minecraft",
          "data/storms", "data/c", "data/iceandfire", "data/trophymanager", "data/stellaris", "assets/mysticalagriculture",
          "data/mysticalagriculture"]:
    shutil.rmtree(os.path.join(ROOT, d), ignore_errors=True)

ROMAN = ["I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"]
lang = {"itemGroup.eternalblade": "The Eternal Blade",
        # The pack's own Mystical Agriculture crops (compat/mysticalagriculture/): Mystical Agriculture names their seeds,
        # essence and crop from this.
        "crop.eternalblade.cloggrum": "Cloggrum",
        "crop.eternalblade.forgotten": "Forgotten",
        "crop.eternalblade.utheric": "Utheric",
        "crop.eternalblade.desh": "Desh",
        # Its Radiation Shielding augment: Mystical Agriculture names the augment (and its item, "... Augment") from this.
        "augment.eternalblade.radiation_shielding": "Radiation Shielding",
        "augment.eternalblade.radiation_shielding.description": "Keeps out radiation, as a whole Hazmat suit does.",
        "curios.identifier.relic": "Relic",
        "curios.modifiers.relic": "When worn as a Relic:"}

def chapter_line(n):
    return f"Chapter {ROMAN[n-1]}: {CHAPTERS[n-1]}"

# --- Relics and Schematics
for n, rid, sid, name, perks in RELICS:
    lang[f"item.{NS}.{rid}"] = name
    for i, p in enumerate(perks, 1):
        lang[f"item.{NS}.{rid}.perk.{i}"] = p
    lang[f"item.{NS}.{sid}"] = f"Meridian Schematic: {name}"
    lang[f"item.{NS}.{sid}.lore.1"] = f"The plans for the {name}."
    lang[f"item.{NS}.{sid}.lore.2"] = "Comes back after crafting."
    lang[f"item.{NS}.{sid}.lore.3"] = chapter_line(n)

# --- Journals
for i in range(1, 10):
    jid = f"journal_{i}"
    lang[f"item.{NS}.{jid}"] = f"Journal of {ENGINEERS[i-1]}"
    lang[f"item.{NS}.{jid}.lore.1"] = chapter_line(i)
    lang[f"item.{NS}.{jid}.lore.2"] = "Use it to read it."
lang[f"item.{NS}.final_journal"] = "Ada Vane's Last Page"
lang[f"item.{NS}.final_journal.lore.1"] = "Use it to read it."
for jid, pages in JOURNALS.items():
    for i, page in enumerate(pages, 1):
        lang[f"journal.{NS}.{jid}.{i}"] = page

# --- The Legend of the Meridian, every player's first book, and the intro's title cards (client/IntroScreen)
lang[f"item.{NS}.legend"] = "The Legend of the Meridian"
lang[f"item.{NS}.legend.lore.1"] = "The story as this world's storytellers tell it."
lang[f"item.{NS}.legend.lore.2"] = "Use it to read it. Sneak and use it, or type /eternalblade legend, to see it told."
for i, page in enumerate(LEGEND, 1):
    lang[f"journal.{NS}.legend.{i}"] = page
for i, line in enumerate(INTRO, 1):
    lang[f"intro.{NS}.{i}"] = line
lang[f"intro.{NS}.title"] = "The Legend of the Meridian"
lang[f"intro.{NS}.hint"] = "Space: next    Esc: skip"

# --- Materials, blocks and the pieces still to come
lang.update({
    f"item.{NS}.eternium_blend": "Eternium Blend",
    f"item.{NS}.eternium_blend.lore.1": "One component from every chapter.",
    f"item.{NS}.eternium_blend.lore.2": "In the Eternal Forge, one makes eight Eternium Ingots.",
    f"item.{NS}.eternium_ingot": "Eternium Ingot",
    f"item.{NS}.eternium_ingot.lore.1": "The only alloy Entropy can't unmake.",
    f"item.{NS}.relic_core": "Relic Core",
    f"item.{NS}.relic_core.lore.1": "The nine Relics, fused in the Eternal Forge.",
    f"item.{NS}.relic_core.lore.2": "The Eternal Crown is forged round it.",
    f"item.{NS}.fold_coordinates": "Fold Coordinates",
    f"item.{NS}.fold_coordinates.lore.1": "Where the Fold is, read through the Breach.",
    f"item.{NS}.fold_coordinates.lore.2": "The Fold Gate needs it.",
    f"item.{NS}.forge_plans": "Plans for the Eternal Forge",
    f"item.{NS}.forge_plans.lore.1": "From the Meridian Archive.",
    f"item.{NS}.forge_plans.lore.2": "The only machine that can work Eternium.",
    f"item.{NS}.coin": "Meridian Mark",
    f"item.{NS}.coin.lore.1": "The Meridian paid their crews in these.",
    f"item.{NS}.coin.lore.2": "Spend them at the Exchange, the last chapter of your quest book.",
    f"item.{NS}.entropys_core": "Entropy's Core",
    f"item.{NS}.entropys_core.lore.1": "A piece of Entropy, broken off.",
    f"item.{NS}.outer_fold_coordinates": "Outer Fold Coordinates",
    f"item.{NS}.outer_fold_coordinates.lore.1": "Where the arena's sealed wall ends, and what lies past it.",
    f"item.{NS}.outer_fold_coordinates.lore.2": "Put them in the Fold Gate in place of the Fold Coordinates.",
    f"item.{NS}.entropy_core_shard": "Entropy Core Shard",
    f"item.{NS}.entropy_core_shard.lore.1": "From the ruins of the Outer Fold.",
    f"item.{NS}.entropy_core_shard.lore.2": "Eight round an Eternium Ingot make one of Entropy's Cores.",
    f"block.{NS}.meridian_stone": "Meridian Stone",
    f"block.{NS}.meridian_bricks": "Meridian Bricks",
    f"block.{NS}.eternium_block": "Block of Eternium",
    f"block.{NS}.eternium_block.lore.1": "The key to Ada Vane's stasis cell.",
    f"block.{NS}.compressed_eternium_block": "Compressed Eternium Block",
    f"block.{NS}.nether_star_block": "Block of Nether Star",
    f"block.{NS}.compressed_nether_star_block": "Compressed Nether Star Block",
    f"block.{NS}.mining_teleporter": "Mining Teleporter",
    f"block.{NS}.mining_teleporter.lore.1": "Right-click it to go to the mining dimension,",
    f"block.{NS}.mining_teleporter.lore.2": "and the one you land on to come back.",
    f"message.{NS}.mining_halcyon": "The Mining Teleporter can't get through Halcyon's storms.",
    f"message.{NS}.mining_missing": "The mining dimension isn't there: is the companion mod's data loaded?",
    f"dimension.{NS}.mining": "Mining Dimension",
    f"dimension.{NS}.halcyon": "Halcyon",
})
# The vaults (vault/ in the mod): the bunker's two blocks, and the plaque in each vault.
lang.update({
    f"block.{NS}.star_door": "Sealed Reactor Door",
    f"block.{NS}.star_door.lore.1": "A Nether Star opens it, for good.",
    f"block.{NS}.star_door.lore.2": chapter_line(6),
    f"block.{NS}.reactor_core": "Meridian Reactor Core",
    f"block.{NS}.reactor_core.lore.1": "Still running, and still hot.",
    f"block.{NS}.reactor_core.lore.2": chapter_line(6),
    f"message.{NS}.star_door_locked": "Sealed. In the middle of the door is a socket the shape of a Nether Star.",
    f"message.{NS}.star_door_opened": "The star sinks into the socket, and the seal gives.",
    f"vault.{NS}.plaque": "Meridian Vault",
})
for n in range(1, 10):
    lang[f"vault.{NS}.plaque.{n}"] = ENGINEERS[n-1]
for n, rid, sid, name, perks in RELICS:
    lang[f"block.{NS}.vault_door_{n}"] = "Meridian Vault Door"
    lang[f"block.{NS}.vault_door_{n}.lore.1"] = f"Opens only for someone wearing the {name}."
    lang[f"block.{NS}.vault_door_{n}.lore.2"] = chapter_line(n)
LATER = {
    "eternal_crown": "Eternal Crown",
    "eternal_chestplate": "Eternal Chestplate", "eternal_leggings": "Eternal Leggings", "eternal_boots": "Eternal Boots",
    "eternal_blade": "The Eternal Blade",
}
for iid, name in LATER.items():
    lang[f"item.{NS}.{iid}"] = name
    lang[f"item.{NS}.{iid}.lore.1"] = "Not built yet: it arrives in a later"
    lang[f"item.{NS}.{iid}.lore.2"] = "version of the companion mod."
# The Eternal Blade is built (EternalBladeItem): its hits do 10,000 damage, as their own damage type, through armor and
# Protection. With an Arc Blade Unit, a right-click throws an Arc Blade (entity/ArcBlade.java), 15,000 to everything it cuts through.
lang[f"item.{NS}.eternal_blade.lore.1"] = "Each hit does 10,000 damage, through any armor."
lang[f"item.{NS}.eternal_blade.lore.2"] = "With an Arc Blade Unit fitted, right-click throws an"
lang[f"item.{NS}.eternal_blade.lore.3"] = "Arc Blade: 15,000 to all it cuts through."
lang[f"item.{NS}.eternal_blade.lore.4"] = "Each throw takes 100M FE of its charge."
lang[f"message.{NS}.arc_blade.no_power"] = "An Arc Blade takes 100M FE, and the Blade's charge is short."
lang[f"message.{NS}.arc_blade.no_unit"] = "The Blade throws Arc Blades only with an Arc Blade Unit, fitted at the Modification Station and switched on."
# The Arc Blade Unit (item/ArcBladeUnit): a Mekanism module, the Blade's alone. Mekanism names a module item after its module.
lang.update({f"item.{NS}.arc_blade_unit": "Arc Blade Unit", f"module.{NS}.arc_blade_unit": "Arc Blade Unit",
             f"description.{NS}.arc_blade_unit": "Lets the Eternal Blade throw Arc Blades. Each unit more throws sooner."})
# The Eternium Paxel (item/EterniumPaxelItem): crafted from the three Eternium tools, a Meka-Tool underneath on its own charge.
lang[f"item.{NS}.eternium_paxel"] = "Eternium Paxel"
# The Eternium Pickaxe, Axe and Shovel (item/EterniumTools), the Paxel's three.
lang.update({f"item.{NS}.eternium_pickaxe": "Eternium Pickaxe", f"item.{NS}.eternium_axe": "Eternium Axe",
             f"item.{NS}.eternium_shovel": "Eternium Shovel"})
for n, line in enumerate(["A pickaxe, axe and shovel in one: a Meka-Tool", "underneath, on a billion FE of its own charge."], 1):
    lang[f"item.{NS}.eternium_paxel.lore.{n}"] = line
# The Eternal gear's own power (power/GearPower): the chestplate's is the shield; the rest hold a billion FE each.
lang[f"tooltip.{NS}.charge"] = "Charge: %s / %s"
lang[f"tooltip.{NS}.arc_blades"] = "Arc Blades: %s"
# The Eternium Furnace (furnace/): its recipe, models and block states are with the Eternal Forge's recipes below.
lang[f"block.{NS}.eternium_furnace"] = "Eternium Furnace"
lang[f"container.{NS}.eternium_furnace"] = "Eternium Furnace"
for n, line in enumerate(["Holds four stacks a slot and smelts them all every tick.", "Takes every Iron Furnaces augment.",
                          "Needs no fuel, and as a factory, no power."], 1):
    lang[f"block.{NS}.eternium_furnace.lore.{n}"] = line
# The Uplink and the Dynamo Heart (power/): Uplinks fill their owner's reserve, the Heart draws on it, wherever they are.
lang[f"block.{NS}.uplink"] = "Uplink"
for n, line in enumerate(["Bound to whoever places it. Takes any FE on any side", "and sends it to its owner's reserve,",
                          "for the Dynamo Heart to draw on in any dimension."], 1):
    lang[f"block.{NS}.uplink.lore.{n}"] = line
lang[f"message.{NS}.uplink.status"] = "Uplink of %1$s: their reserve holds %2$s of %3$s, %4$s a tick coming in."
# The Eternium Generator and the Meridian Engine (power/PowerSourceBlock): power from nothing, pushed out on every side.
lang[f"block.{NS}.eternium_generator"] = "Eternium Generator"
for n, line in enumerate(["Makes 100M FE a tick from nothing, and pushes it", "into whatever takes power on any side."], 1):
    lang[f"block.{NS}.eternium_generator.lore.{n}"] = line
lang[f"block.{NS}.meridian_engine"] = "Meridian Engine"
for n, line in enumerate(["Unlimited power, pushed into whatever takes it on any side.",
                          "The machine the Meridian built to run their world."], 1):
    lang[f"block.{NS}.meridian_engine.lore.{n}"] = line
lang[f"message.{NS}.power_source.status"] = "Makes %1$s a tick; %2$s went out last tick."
lang[f"message.{NS}.power_source.unlimited"] = "unlimited FE"
lang[f"message.{NS}.shield.down"] = "Your shield is down!"
lang[f"subtitles.{NS}.shield.hit"] = "Energy shield absorbs a hit"
# Ada's workshop on the Moon (breach/AdaWorkshop): her plans on her bench, signs, and the map landing on the Moon gives.
lang.update({
    f"item.{NS}.stabilizer_plans": "Ada's Stabilizer Plans",
    f"item.{NS}.stabilizer_plans.lore.1": "From Ada Vane's workshop on the Moon.",
    f"item.{NS}.stabilizer_plans.lore.2": "Crafting the Breach Stabilizer gives them back.",
    f"item.{NS}.workshop_map": "Map to Ada's Workshop",
    f"item.{NS}.workshop_map.hint": "On the Moon's far side. Her plans are on her bench.",
    f"item.{NS}.rot_compass": "Petra's Compass",
    f"item.{NS}.rot_compass.hint1": "Points to Petra Quill's vault in the Infected Depths.",
    f"item.{NS}.rot_compass.hint2": "Its needle only settles in the Undergarden.",
    f"message.{NS}.rot_compass.none": "There are no Infected Depths within 2,048 blocks of here in the Undergarden. Try again from somewhere else.",
    f"message.{NS}.rot_compass.turned": "Petra's Compass swings around: there's no vault here after all. It's pointing to the next nearest one.",
    f"message.{NS}.rot_compass.no_undergarden": "The Undergarden isn't installed.",
    f"message.{NS}.workshop.no_moon": "There's no Moon in this world to find Ada's workshop on.",
    f"workshop.{NS}.pad.1": "ADA'S PAD",
    f"workshop.{NS}.pad.2": "Set the",
    f"workshop.{NS}.pad.3": "Stabilizer in",
    f"workshop.{NS}.pad.4": "the middle.",
    f"workshop.{NS}.bench.1": "Ada Vane",
    f"workshop.{NS}.bench.2": "the Meridian",
    f"workshop.{NS}.bench.3": "My plans are",
    f"workshop.{NS}.bench.4": "in the chest.",
    f"workshop.{NS}.prototype.1": "Stabilizer I",
    f"workshop.{NS}.prototype.2": "Burned out.",
    f"workshop.{NS}.prototype.3": "Use the pad",
    f"workshop.{NS}.prototype.4": "out front. -A",
    # Ada's bunker, chapter 8's vault, under the workshop (vault/WorkshopVault): its sealed hatch, and her note.
    f"block.{NS}.meridian_hatch": "Meridian Hatch",
    f"block.{NS}.meridian_hatch.lore.1": "Over the ladder to Ada Vane's bunker. Sealed until the Fold's coordinates are read.",
    f"block.{NS}.meridian_hatch.lore.2": chapter_line(8),
    f"message.{NS}.hatch_sealed": "Sealed. The hatch's lock is keyed to the Fold's coordinates: bring the card the Stabilizer prints.",
    f"message.{NS}.hatch_unsealed": "With the Fold Coordinates in your pack, the lock gives, and the hatch swings open.",
    f"message.{NS}.breach.hatch": "Back in the workshop, beside Ada's burned-out Stabilizer, the seal on a hatch in the floor gives.",
    f"sign.{NS}.ada_bunker.0": "Supplies for",
    f"sign.{NS}.ada_bunker.1": "whoever reads",
    f"sign.{NS}.ada_bunker.2": "the Fold after",
    f"sign.{NS}.ada_bunker.3": "me. -A.V.",
})
# The Breach (breach/): Ada's Stabilizer opens a crack into the Fold on the Moon, and the players hold it off until the
# reading is done.
lang[f"block.{NS}.breach_stabilizer"] = "Breach Stabilizer"
for n, line in enumerate(["Ada's machine: on the Moon, it opens a crack into", "the Fold long enough to read where the Fold is.",
                          "Takes FE on any side: 1B FE to open the crack."], 1):
    lang[f"block.{NS}.breach_stabilizer.lore.{n}"] = line
lang[f"entity.{NS}.breach_rift"] = "The Breach"
lang.update({
    f"message.{NS}.breach.not_moon": "The Fold is too far from here. Ada's notes say the Stabilizer can only reach it from her pad on the Moon.",
    f"message.{NS}.breach.not_pad": "The Fold is only near enough at Ada's pad, outside her workshop on the Moon's far side. Set the Stabilizer in the middle of it.",
    f"message.{NS}.breach.pad_near": "Not here: the Stabilizer only reaches the Fold from Ada's pad, the stone disc with the blue ring out in front of her workshop's door, %1$s blocks %2$s of here. Set it in the middle of the pad.",
    f"message.{NS}.breach.pad_far": "The Fold is only near enough at Ada's pad, outside her workshop, %1$s blocks %2$s of here. Set the Stabilizer in the middle of it.",
    f"message.{NS}.breach.pad_below": "Ada's pad is %s blocks below here. Set the Stabilizer in the middle of the pad itself.",
    f"message.{NS}.breach.pad_above": "Ada's pad is %s blocks above here. Set the Stabilizer in the middle of the pad itself.",
    f"message.{NS}.compass.north": "north",
    f"message.{NS}.compass.northeast": "northeast",
    f"message.{NS}.compass.east": "east",
    f"message.{NS}.compass.southeast": "southeast",
    f"message.{NS}.compass.south": "south",
    f"message.{NS}.compass.southwest": "southwest",
    f"message.{NS}.compass.west": "west",
    f"message.{NS}.compass.northwest": "northwest",
    f"message.{NS}.breach.status.charging": "The Breach Stabilizer holds %1$s of the %2$s it needs to open a crack, %3$s a tick coming in.",
    f"message.{NS}.breach.blocked": "The crack needs room: clear the space over the Stabilizer, three blocks across and six up (something is at %1$s, %2$s, %3$s).",
    f"message.{NS}.breach.confirm": "The Stabilizer is charged. Use it again within five seconds to open the Breach. Only a sliver of each of Entropy's constructs gets through the crack, and a sliver can be broken. Keep them off the Stabilizer until the reading is done.",
    f"message.{NS}.breach.status.open": "The Breach is open: the reading is %1$s%% done, and the Stabilizer holds at %2$s%%.",
    f"message.{NS}.breach.title": "Hold the Breach",
    f"message.{NS}.breach.subtitle": "Only a sliver of each gets through. Break them before they wear the Stabilizer down.",
    f"message.{NS}.breach.opened": "The crack opens. Entropy drinks the power from everything near it, and its constructs climb through, only slivers of themselves: a few good hits break one. Keep them away from the Stabilizer: any of them near it wears it down. Hit one and it comes after you instead.",
    f"message.{NS}.breach.bar.reading": "Reading the Fold: %s%%",
    f"message.{NS}.breach.bar.unpowered": "Reading the Fold: %s%% (the Stabilizer needs power!)",
    f"message.{NS}.breach.bar.strength": "Breach Stabilizer",
    f"message.{NS}.breach.done.title": "The reading is done",
    f"message.{NS}.breach.done.subtitle": "The crack closes, and the Stabilizer prints the Fold's coordinates.",
    f"message.{NS}.breach.failed.title": "The Stabilizer fails",
    f"message.{NS}.breach.failed.subtitle": "The crack snaps shut. The reading starts over.",
    f"message.{NS}.breach.lost": "The crack closes: no one was left to hold the Breach. The reading is lost.",
    f"message.{NS}.breach.broken": "The Stabilizer is broken, and the crack snaps shut. The reading is lost.",
})
# The Fold Gate (fold/FoldGate*): sixteen blocks in a ring five by five, the controller the middle of the bottom row; it
# takes the Fold Coordinates and FE, opens at 90B and takes 4M a tick to stay open. When it collapses, the Fold throws
# its players out.
lang[f"block.{NS}.eternium_frame"] = "Eternium Frame"
for n, line in enumerate(["Sixteen make the Fold Gate: a ring 5 by 5, corners", "included, round a 3 by 3 opening. The Fold Gate",
                          "Controller is the middle of the bottom row."], 1):
    lang[f"block.{NS}.eternium_frame.lore.{n}"] = line
lang[f"block.{NS}.fold_gate_controller"] = "Fold Gate Controller"
for n, line in enumerate(["The middle of the bottom row of the Fold Gate's frame.", "Use Fold Coordinates on it; it takes FE on any side.",
                          "It opens at 90B FE, and takes 4M FE a tick to stay open."], 1):
    lang[f"block.{NS}.fold_gate_controller.lore.{n}"] = line
lang.update({
    f"message.{NS}.gate.card_in": "The %s click into the controller's slot.",
    f"message.{NS}.gate.card_full": "The controller already holds a set of coordinates. Take them out first.",
    f"message.{NS}.gate.status.no_frame": "The Fold Gate's frame isn't whole (%1$s to fix): %2$s at %3$s, %4$s, %5$s. The controller is the middle of its bottom row.",
    f"message.{NS}.gate.status.no_frame.unknown": "The Fold Gate's frame isn't whole. The controller is the middle of its bottom row.",
    f"message.{NS}.gate.part.frame": "an Eternium Frame is missing",
    f"message.{NS}.gate.part.opening": "something blocks the opening",
    f"message.{NS}.gate.status.no_card": "The Fold Gate's frame is whole. Use the Fold Coordinates on the controller to put them in its slot.",
    f"message.{NS}.gate.status.charging": "The Fold Gate is charging: %1$s of %2$s, %3$s a tick coming in.",
    f"message.{NS}.gate.status.time": "About %s to go.",
    f"message.{NS}.gate.status.open": "The Fold Gate is open. It takes %1$s a tick; %2$s a tick is coming in, and it holds %3$s of a %4$s reserve.",
    f"message.{NS}.gate.opened": "The Fold Gate opens.",
    f"message.{NS}.gate.opened_out": "The Fold Gate opens, on the far side of the arena's wall.",
    f"message.{NS}.gate.failing": "The Fold Gate is losing power: it collapses in about %s seconds!",
    f"message.{NS}.gate.closed.power": "The Fold Gate collapses: its power ran short!",
    f"message.{NS}.gate.closed.frame": "The Fold Gate collapses: its frame is broken!",
    f"message.{NS}.gate.closed.card": "The Fold Gate closes: its coordinates were taken out.",
    f"message.{NS}.gate.closed.broken": "The Fold Gate collapses: its controller is broken!",
    f"message.{NS}.gate.thrown_out": "The Fold throws you out through the Gate.",
    f"message.{NS}.gate.entropy_recovers": "With no one left in the Fold, Entropy recovers its strength.",
    f"message.{NS}.gate.entropy_falls_apart": "With no one left in the Fold to fight it, Entropy falls apart again.",
    f"message.{NS}.gate.entropy_reforms": "The Fold Gate opens, and on the other side the surge pulls Entropy back together.",
    f"message.{NS}.fold.core": "A piece of Entropy breaks off into your hands: Entropy's Core (%s).",
    f"message.{NS}.fold.outer_coordinates": "Something else comes away with it: coordinates, for a place just outside the arena's wall. The Fold Gate can take them.",
    f"message.{NS}.outer_fold.caught": "The Outer Fold folds back on itself, and you're at the landing again.",
    f"message.{NS}.fold.sealed": "The Fold is sealed: only the Fold Gate goes in or out.",
    f"message.{NS}.fold.no_power": "The Fold is sealed: no power from outside reaches this here. Only an Uplink gets through.",
    # The controller's screen (client/FoldGateScreen).
    f"gui.{NS}.gate.card.empty": "Put the Fold Coordinates here",
    f"gui.{NS}.gate.status.open": "The Gate is open. Keep the power coming, or it collapses and throws everyone out.",
    f"gui.{NS}.gate.status.frame": "The frame isn't whole (%1$s to fix): %2$s at %3$s, %4$s, %5$s.",
    f"gui.{NS}.gate.status.frame.unknown": "The frame isn't whole: the controller is the middle of its bottom row.",
    f"gui.{NS}.gate.status.card": "The frame is whole. It needs the Fold Coordinates in its slot.",
    f"gui.{NS}.gate.status.charging": "It opens once it's charged, and 4M FE/t then keeps it open.",
    f"gui.{NS}.gate.held": "Charge: %s / %s FE",
    f"gui.{NS}.gate.held.open": "Reserve: %s / %s FE",
    f"gui.{NS}.gate.rate": "Power in: %s / %s FE/t",
    f"gui.{NS}.gate.note.none": "No power coming in.",
    f"gui.{NS}.gate.note.opens": "Opens in about %s.",
    f"gui.{NS}.gate.note.ready": "Charged: opening now.",
    f"gui.{NS}.gate.note.holding": "The power holds it open.",
    f"gui.{NS}.gate.note.failing": "Short: collapses in about %s!",
})
lang[f"tooltip.{NS}.shield"] = "Shield: %s / %s"
# compat/undergarden/InfectionCures: the Rogdorium Infused Underbean clears the Utheric Infection.
lang[f"tooltip.{NS}.clears_infection"] = "Clears the Utheric Infection when eaten"
lang[f"entity.{NS}.arc_blade"] = "Arc Blade"
# Entropy's creatures (entropy/): stone-split constructs, the flying Resonator and Entropy's own body. Nothing spawns
# them yet but their spawn eggs. Their models and textures are drawn in entropy_art.py.
ENTROPY_MOBS = {"entropy_zombie": "Entropy Zombie", "entropy_skeleton": "Entropy Skeleton", "entropy_blaze": "Entropy Blaze",
                "resonator": "Entropy Resonator", "entropy": "Entropy"}
for eid, name in ENTROPY_MOBS.items():
    lang[f"entity.{NS}.{eid}"] = name
    lang[f"item.{NS}.{eid}_spawn_egg"] = f"{name} Spawn Egg"
lang[f"entity.{NS}.entropy_bolt"] = "Entropy Bolt"
lang[f"entity.{NS}.resonant_arc"] = "Resonant Arc"
lang[f"entity.{NS}.entropy_stone"] = "Entropy Stone"
lang[f"effect.{NS}.paralysis"] = "Paralysis"
# Entropy's great attacks (entropy/GreatAttack): no flying while one lasts, and no shield refills in the Siphon.
lang[f"effect.{NS}.grounded"] = "Grounded"
lang[f"effect.{NS}.drained"] = "Drained"
# The Eternal Armor (armor/): a full set takes every hit on the chestplate's shield first, in every dimension, and
# armor takes what the shield can't cover. The Crown alone gives every Relic's perk (relic/CrownPerks), everywhere, the Dynamo Heart's included.
# Each piece is a MekaSuit underneath (armor/EternalMekaSuit): it takes the MekaSuit's modules at the Modification Station.
for iid in ("eternal_crown", "eternal_chestplate", "eternal_leggings", "eternal_boots"):
    lines = (["The nine Relics, fused: it gives every Relic's perk."] if iid == "eternal_crown" else []) + [
        "Wear all four pieces: the shield takes every hit first."] + (
        ["Nothing gets past the shield until it's drained,", "but it can't give you air.",
         "The Dynamo Heart fills it from your Uplink."]
        if iid == "eternal_chestplate" else []) + ["A MekaSuit underneath: fit its modules", "at the Modification Station."]
    for n, line in enumerate(lines, 1):
        lang[f"item.{NS}.{iid}.lore.{n}"] = line
# The Eternal Forge (mod/.../forge/): a 3×3×3 multiblock, with these parts and a Block of Nether Star in the middle.
FORGE_PARTS = {
    "eternal_forge": ("Eternal Forge", ["The Forge's panel: at the back of its right side.",
                                        "The only machine that can work Eternium."]),
    "relic_mount": ("Relic Mount", ["Nine make the Eternal Forge's face.", "Use one with a Relic to mount it, and with an empty hand to take it back."]),
    "forge_casing": ("Forge Casing", ["Fourteen make the Eternal Forge's walls."]),
    "forge_power_port": ("Forge Power Port", ["The middle of the Eternal Forge's left side.", "Takes FE with no cap."]),
    "forge_interface": ("Forge Interface", ["The middle of the Eternal Forge's top.", "Pipes and Pattern Providers fill the grid",
                                            "and take what the Forge made.", "A redstone pulse on it presses Craft."]),
}
for bid, (name, lines) in FORGE_PARTS.items():
    lang[f"block.{NS}.{bid}"] = name
    for n, line in enumerate(lines, 1):
        lang[f"block.{NS}.{bid}.lore.{n}"] = line
lang[f"item.{NS}.forge_plans.lore.3"] = "Crafting the Eternal Forge gives them back."
lang.update({
    f"container.{NS}.eternal_forge": "Eternal Forge",
    f"message.{NS}.mount_empty": "Use a Relic on this mount to set it in place.",
    f"message.{NS}.mount_full": "This mount holds the %s. Use it with an empty hand to take it back.",
    f"message.{NS}.forge_incomplete": "The Eternal Forge isn't whole yet (%s blocks wrong or missing): it needs a %s at %s, %s, %s.",
    f"message.{NS}.forge_part.mount": "Relic Mount", f"message.{NS}.forge_part.casing": "Forge Casing",
    f"message.{NS}.forge_part.power": "Forge Power Port", f"message.{NS}.forge_part.interface": "Forge Interface",
    f"message.{NS}.forge_part.panel": "Eternal Forge",
    f"message.{NS}.forge_part.heart": "Block of Nether Star",
    f"gui.{NS}.forge.button": "Craft",
    f"gui.{NS}.forge.button.tooltip": "Forge what the grid holds, once: at once if the Forge has the recipe's FE stored, or as soon as it has. It uses up the grid's items only when it's done. A redstone pulse on the Forge Interface does the same.",
    f"gui.{NS}.forge.relics": "Relics: %s / 9",
    f"gui.{NS}.forge.status.broken": "The Forge isn't whole",
    f"gui.{NS}.forge.status.relics": "Mount all nine Relics",
    f"gui.{NS}.forge.status.idle": "Lay a recipe in the grid",
    f"gui.{NS}.forge.status.ready": "Ready: %s",
    f"gui.{NS}.forge.status.forging": "Forging: %s",
    f"gui.{NS}.forge.status.forging_more": "Forging: %s (+%s)",
    f"gui.{NS}.forge.status.waiting": "No room for: %s",
    f"gui.{NS}.jei.forging": "Eternal Forge",
    f"gui.{NS}.jei.energy": "%s billion FE",
    f"gui.{NS}.forge.charge": "%s / %s billion FE stored",
    f"gui.{NS}.forge.power": "Power in: %s FE/t",
    f"gui.{NS}.forge.time": "Done in about %s",
})
lang.update({f"death.attack.{NS}.eternal_blade": "%1$s met eternity with the help of %2$s's Eternal Blade",
             f"death.attack.{NS}.eternal_blade.item": "%1$s met eternity with the help of %2$s's %3$s",
             f"death.attack.{NS}.eternal_blade.player": "%1$s met eternity with the help of %2$s's Eternal Blade"})
write(f"data/{NS}/damage_type/eternal_blade.json", {"exhaustion": 0.1, "message_id": f"{NS}.eternal_blade", "scaling": "never"})

# --- Entropy's nine weapons (entropy/EntropyWeapon): one each tenth of its body, named on screen first. Five hurt
# with their own damage types, which go through armor and Protection; only the countering Relic (its relic_immune
# tag below) stops them. The Verdict also goes through Resistance and held shields. The Eternal Armor's shield takes it
# as it takes every hit, and it's big enough to empty a full one (armor/EternalShield).
WEAPON_DAMAGE = ("blight", "inferno", "shockwave", "siphon", "verdict")
for did in WEAPON_DAMAGE:
    write(f"data/{NS}/damage_type/{did}.json", {"exhaustion": 0.0, "message_id": f"{NS}.{did}", "scaling": "never"})
DAMAGE_TAGS = {
    "bypasses_armor": ["eternal_blade", *WEAPON_DAMAGE],
    "bypasses_enchantments": ["eternal_blade", *WEAPON_DAMAGE],
    "is_player_attack": ["eternal_blade"],
    "bypasses_cooldown": ["shockwave", "verdict"],
    "bypasses_effects": ["verdict"],
    "bypasses_resistance": ["verdict"],
    "bypasses_shield": ["verdict"],
    "no_knockback": ["verdict"],
}
for tag, ids in DAMAGE_TAGS.items():
    write(f"data/minecraft/tags/damage_type/{tag}.json", {"values": [f"{NS}:{i}" for i in ids]})
WEAPONS = [  # id, title, warning, what the Relic says when it spares you
    ("flood", "The Flood", "The Fold pours in. Only the Tidewalker's Astrolabe lets you breathe it.",
     "Your Tidewalker's Astrolabe keeps you breathing."),
    ("blight", "The Blight", "Rot eats through armor and flesh. Only the Purity Censer keeps it off.",
     "Your Purity Censer keeps the Blight off."),
    ("inferno", "The Inferno", "A fire that won't go out. Only the Ember Core lets you stand in it.",
     "Your Ember Core drinks the flames."),
    ("shockwave", "The Shockwave", "It throws everything into the sky. Only the Skyward Gyroscope keeps you steady.",
     "Your Skyward Gyroscope holds you steady."),
    ("fallout", "The Fallout", "Poison and wither fill the air. Only the Leadheart Filter breathes it clean.",
     "Your Leadheart Filter breathes it clean."),
    ("tempest", "The Tempest", "A storm with you in its eye. Only the Stormeye Anchor holds you fast.",
     "Your Stormeye Anchor holds you fast."),
    ("siphon", "The Siphon", "It drinks the life out of you. Only the Dynamo Heart keeps it yours.",
     "Your Dynamo Heart keeps your life your own."),
    ("blackout", "The Blackout", "Every light dies. Only the Lumen Lens still sees.",
     "Your Lumen Lens sees through the dark."),
    ("verdict", "The Verdict", "It passes judgment on you all. Only a Last Breath Locket that's ready brings you back.", None),
]
# How to dodge what each does to everyone, Relics or not (entropy/GreatAttack), over the hotbar.
DODGE = {
    "flood": "Waves are coming. Stand in a pale lane.",
    "blight": "Rot grows where you stand. Keep moving.",
    "inferno": "The red squares are about to burn. Step off them.",
    "shockwave": "Rings roll along the ground. Jump them.",
    "fallout": "The air is turning. Get inside a pale circle.",
    "tempest": "Lightning strikes the red circles. Don't stand still.",
    "siphon": "Shields won't refill. Get away from it, or behind a tower.",
    "blackout": "Arms of dark sweep the ground. Jump them.",
    "verdict": "Nothing dodges this one.",
}
for wid, title, warning, spared in WEAPONS:
    lang[f"weapon.{NS}.{wid}"] = title
    lang[f"weapon.{NS}.{wid}.warning"] = warning
    if spared: lang[f"weapon.{NS}.{wid}.spared"] = spared
    lang[f"weapon.{NS}.{wid}.dodge"] = DODGE[wid]
    if wid not in ("shockwave", "verdict"): lang[f"effect.{NS}.{wid}"] = title[4:]
lang.update({
    f"death.attack.{NS}.blight": "%1$s rotted away",
    f"death.attack.{NS}.blight.player": "%1$s rotted away fighting %2$s",
    f"death.attack.{NS}.inferno": "%1$s burned in the Inferno",
    f"death.attack.{NS}.inferno.player": "%1$s burned in the Inferno fighting %2$s",
    f"death.attack.{NS}.siphon": "%1$s was drained dry",
    f"death.attack.{NS}.siphon.player": "%1$s was drained dry by %2$s",
    f"death.attack.{NS}.shockwave": "%1$s was thrown to the sky by %2$s",
    f"death.attack.{NS}.shockwave.player": "%1$s was thrown to the sky by %2$s",
    f"death.attack.{NS}.verdict": "%1$s was judged by %2$s",
    f"death.attack.{NS}.verdict.player": "%1$s was judged by %2$s",
    f"message.{NS}.entropy.grounded": "You can't fly! %s",
    f"message.{NS}.entropy.holds": "Its body holds together until its next weapon strikes.",
    f"message.{NS}.entropy.shaken_off": "Entropy shakes you off the tower!",
    f"message.{NS}.locket_verdict": "Your Last Breath Locket answers the Verdict. It needs 10 minutes to recover.",
})
# The Space Modules (compat/mekanism/SpaceModule): Mekanism names a module item after its module.
for mid, name, desc in [("space_module", "Space Module",
                         "Gives the MekaSuit or Eternal Armor 30 minutes of air, refilled wherever there's air. Fit one in every piece."),
                        ("advanced_space_module", "Advanced Space Module",
                         "Makes air for the MekaSuit or Eternal Armor from its own power. Fit one in every piece.")]:
    lang.update({f"item.{NS}.{mid}": name, f"module.{NS}.{mid}": name, f"description.{NS}.{mid}": desc})
lang.update({
    "message.eternalblade.space_air_low": "Space Module: %s seconds of air left",
    "message.eternalblade.space_air_out": "Space Module: out of air",
})
lang.update({
    "message.eternalblade.vault_door_locked": "The door won't move. It opens only for someone wearing the %s.",
    "message.eternalblade.locket_saved": "The Last Breath Locket holds. It needs 10 minutes to recover.",
    "message.eternalblade.anchor_rescue": "The Stormeye Anchor pulls you back from the void.",
    "advancements.eternalblade.codex.root.title": "The Meridian Codex",
    "advancements.eternalblade.codex.root.description": "Find the first Meridian journal",
})
for i in range(9):
    lang[f"advancements.eternalblade.codex.square_{i+1}.title"] = f"The {ORDINALS[i].lower()} square"
    lang[f"advancements.eternalblade.codex.square_{i+1}.description"] = f"Reveal the {SQUARE_NAMES[i]} square of the Eternium Blend"
# --- Explorer maps the quest book hands out (through /loot, run at the player): each points to the nearest structure in
# its tag, with the tag's own map name. Like every explorer map from loot, they're charted once carried (see MapCharting
# in the mod). A structure without a map tag in vanilla would get one of the mod's own: (structure, name, zoom).
MAPS = {"buried_treasure": (None, None, 1)}
for key, (structure, name, zoom) in MAPS.items():
    if structure:
        destination, name_key = f"{NS}:on_{key}_maps", f"filled_map.{NS}.{key}"
        write(f"data/{NS}/tags/worldgen/structure/on_{key}_maps.json", {"values": [structure]})
        lang[name_key] = name
    else:
        destination, name_key = "minecraft:on_treasure_maps", f"filled_map.{key}"
    write(f"data/{NS}/loot_table/maps/{key}.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": destination, "decoration": "minecraft:red_x",
             "zoom": zoom, "search_radius": 100, "skip_existing_chunks": False},
            {"function": "minecraft:set_name", "name": {"translate": name_key}, "target": "item_name"}]}]}]})
# The master cartographer's woodland explorer map, which chapter 3 sends the player for, points to the nearest structure
# in minecraft:on_woodland_explorer_maps. When Dungeons Arise adds six of its dungeons to that tag (Shiraz Palace, Bandit
# Towers, Foundry, Keep Kayra, Infested Temple, Plague Asylum), so the map could lead to one of them instead of a mansion.
# A tag removal depends on load order; overriding the trade with a tag of our own doesn't. Otherwise vanilla's trade.
write(f"data/{NS}/tags/worldgen/structure/on_mansion_maps.json", {"values": ["minecraft:mansion"]})
write("data/minecraft/villager_trade/cartographer/5/emerald_and_compass_woodland_mansion_map.json", {
    "additional_wants": {"id": "minecraft:compass"},
    "given_item_modifiers": [
        {"destination": f"{NS}:on_mansion_maps", "function": "minecraft:exploration_map", "search_radius": 100},
        {"function": "minecraft:set_name", "name": {"translate": "filled_map.mansion"}, "target": "item_name"},
        {"function": "minecraft:filtered", "item_filter": {"items": "minecraft:filled_map", "predicates": {"minecraft:map_id": {}}},
         "on_fail": {"function": "minecraft:discard"}}],
    "gives": {"id": "minecraft:map"}, "max_uses": 12.0, "reputation_discount": 0.2,
    "wants": {"count": 14.0, "id": "minecraft:emerald"}, "xp": 30.0})

# --- The Meridian dig site (see DigSites in the mod): the first journal in the middle of the pit, small finds around it.
write(f"data/{NS}/loot_table/archaeology/dig_site_journal.json", {"type": "minecraft:archaeology", "pools": [{"rolls": 1,
      "entries": [{"type": "minecraft:item", "name": f"{NS}:journal_1"}]}]})
def find(item, weight, count=None):
    e = {"type": "minecraft:item", "name": item, "weight": weight}
    if count: e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}}]
    return e
write(f"data/{NS}/loot_table/archaeology/dig_site.json", {"type": "minecraft:archaeology", "pools": [{"rolls": 1, "entries": [
      find(f"{NS}:coin", 4, (1, 3)), find("minecraft:copper_nugget", 2, (3, 6)), find("minecraft:iron_nugget", 2, (3, 6)),
      find("minecraft:emerald", 1), find("minecraft:archer_pottery_sherd", 1), find("minecraft:prize_pottery_sherd", 1),
      find("minecraft:skull_pottery_sherd", 1), find("minecraft:arms_up_pottery_sherd", 1)]}]})

lang.update({
    "item.eternalblade.dig_site_map": "Meridian Dig Site Map",
    "item.eternalblade.dig_site_map.hint": "Follow the smoke. The journal lies in the middle of the pit.",
    "item.eternalblade.map_chart.hint": "Not charted yet: carry it a moment.",
    "message.eternalblade.map_charting": "Charting the map: searched %s of %s blocks out",
    "message.eternalblade.map_charted": "%s is ready.",
    "message.eternalblade.map_blank": "%s leads nowhere: nothing within %s blocks.",
})
# The Waygate (halcyon/ and block/Waygate* in the mod)
lang.update({
    f"block.{NS}.waygate_core": "Waygate Core",
    f"block.{NS}.waygate_core.lore.1": "Set it on the socket, the pedestal beside the ruined Waygate's ring.",
    f"block.{NS}.waygate_core.lore.2": "Fill it with 5,000,000 FE and the ring opens onto Halcyon.",
    f"block.{NS}.waygate_frame": "Waygate Ring",
    f"block.{NS}.waygate_socket": "Waygate Socket",
    f"block.{NS}.waygate_portal": "Waygate Light",
    f"item.{NS}.waygate_map": "Map to the Ruined Waygate",
    f"item.{NS}.waygate_map.hint": "The Meridian crossed into this world here.",
    f"message.{NS}.waygate_charging": "Waygate Core: %1$s / %2$s FE. The ring opens when it's full, then draws %3$s FE a tick.",
    f"message.{NS}.waygate_open": "Waygate Core: open, %1$s / %2$s FE, drawing %3$s FE a tick.",
    f"message.{NS}.waygate_no_socket": "A Waygate Core works only on a Waygate's socket: the pedestal beside its ring, with violet sparks rising from it.",
    f"message.{NS}.waygate_repaired": "The ring shakes, and starts pulling itself back together. Fill the core with %s FE to open it.",
    f"message.{NS}.waygate_halcyon": "This Waygate only lets people in. The Meridian burned out its socket behind them, so nothing could follow.",
    f"message.{NS}.halcyon_no_warp": "The warp can't get out through Halcyon's storms. Your Portable Teleporter can.",
    f"message.{NS}.halcyon_missing": "Halcyon isn't there: is the companion mod's data loaded?",
})
# The Fold (fold/Fold, FoldArena and FoldBuilder): its blocks, its crystals, and the fight's messages and bar.
lang.update({
    f"dimension.{NS}.fold": "The Fold",
    f"dimension.{NS}.outer_fold": "The Outer Fold",
    f"block.{NS}.fold_stone": "Fold Stone",
    f"block.{NS}.fold_bricks": "Fold Stone Bricks",
    f"block.{NS}.fold_brick_stairs": "Fold Stone Brick Stairs",
    f"block.{NS}.fold_tiles": "Fold Tiles",
    f"block.{NS}.fold_rift": "Fold Rift",
    f"block.{NS}.sealed_eternium_frame": "Sealed Eternium Frame",
    f"block.{NS}.fold_portal": "Fold Gate Field",
    f"block.{NS}.stasis_field": "Stasis Field",
    f"entity.{NS}.fold_crystal": "Fold Crystal",
    f"message.{NS}.fold.missing": "The Fold isn't there: is the companion mod's data loaded?",
    f"message.{NS}.fold.shielded": "Entropy's shield holds. Put out the four crystals on the towers!",
    f"message.{NS}.fold.window": "A crystal is out! %1$s seconds to put out the %2$s still lit.",
    f"message.{NS}.fold.crystal_out": "Another crystal is out: %s still lit.",
    f"message.{NS}.fold.shield_down": "All four crystals are out. Entropy's shield is down!",
    f"message.{NS}.fold.relit": "Too slow: the crystals light again, and Entropy's shield is whole.",
    f"message.{NS}.fold.recharge": "Entropy draws on the crystals: they light again, and its shield is back!",
    f"message.{NS}.fold.tower_hot": "The tower's top is about to burn. Get off it!",
    f"hud.{NS}.fold_window": "%1$s of 4 crystals lit: %2$s s",
    f"hud.{NS}.locket_ready": "Ready",
})
# Ada (fold/Ada and FoldArena): her cell, what she says as she wakes and at her lock, and the ending
# (client/fold/EndingScreen: a paragraph a line; "# " for a heading, "* " for a centered line under it, "+ " for a name
# in a list two to a row).
lang.update({
    f"entity.{NS}.ada": "Ada Vane",
    f"message.{NS}.ada.cell": "Ada's stasis cell. It opens for one key, a Block of Eternium, and only once Entropy has fallen.",
    f"message.{NS}.ada.not_yet": "The cell won't open while Entropy stands.",
    f"message.{NS}.ada.ready": "Entropy has fallen. Ada's cell flickers: it will take its key now.",
    f"message.{NS}.ada.gone": "Ada stepped through her lock. Follow her home.",
    f"message.{NS}.ada.1": "The cell opened. So it's fallen. You did it.",
    f"message.{NS}.ada.2": "For me, no time has passed at all. For you, it was every step from the first journal to here.",
    f"message.{NS}.ada.3": "Thank you for coming all this way. I'll write it all down for you once we're out.",
    f"message.{NS}.ada.4": "Now let's go home. I've seen enough of the Fold to last me.",
    f"message.{NS}.ada.5": "After you. No, wait: after me. I've waited long enough.",
    f"ending.{NS}.title": "The Eternal Blade",
})


def mod_names():
    """Every mod in the pack by name, from mods/*.pw.toml, without the loaders some put in theirs or emoji (Jade's): the
    ending credits them all, so run this again when the mods change. Not the pack's own mod, which is this one."""
    import re, tomllib
    folder = os.path.join(os.path.dirname(__file__), "..", "..", "mods")
    names = []
    for file in os.listdir(folder):
        if file.endswith(".pw.toml") and file != "eternal-blade-core.pw.toml":
            with open(os.path.join(folder, file), "rb") as f:
                name = tomllib.load(f)["name"]
            name = re.sub(r"\s*\(\(Neo\)Forge\)$", "", name)
            name = re.sub(r"\s*\((?:Fabric|Forge|NeoForge)(?:\s*(?:/|&)\s*(?:Fabric|Forge|NeoForge))*\)$", "", name)
            name = re.sub(r"\s*-\s*(?:\(Neo\))?Forge!?$", "", name)
            name = re.sub(r"[^\x20-\x7E]", "", name).strip()
            names.append(re.sub(r"\(\s*(.*?)\s*\)", r"(\1)", name))
    return sorted(names, key=str.casefold)


ENDING = [
    "Ada Vane stepped out of the Fold, and you came after her.",
    "Behind you, Entropy lies in pieces, held by a lock it can never open. Without its Cores it can't unmake "
    "anything, and the Fold will hold.",
    "The Meridian built a machine to run their world, and spent the rest of their lives making sure someone could stop "
    "it: nine journals, nine vaults, nine Relics, one piece of Eternium's recipe at a time. You followed every one.",
    "Halcyon still storms. Storms that were weapons for so long won't calm in a day, but there's no one left to aim "
    "them. Ada says they'll clear one day, and when they do, she'd like to show you home.",
    "# The Meridian",
] + ["* " + name for name in ENGINEERS] + [
    "# Created by",
    "* Dr_Delano",
    "# Thank you for playing",
    "The Eternal Blade is built on the work of every mod in it, and of the people who made them.",
] + ["+ " + name for name in mod_names()] + [
    "# The End",
]
for i, text in enumerate(ENDING, 1):
    lang[f"ending.{NS}.{i}"] = text
# Halcyon's ruined towns (halcyon/Towns and TownBuilder): signposts, the storm cellars' notes, and the map to a town.
lang.update({
    f"sign.{NS}.town": "A Meridian town",
    f"sign.{NS}.capital.1": "Capital of",
    f"sign.{NS}.capital.2": "Halcyon",
    f"sign.{NS}.blocks_away": "%s blocks",
    f"sign.{NS}.cellar.0": "Storm cellar.",
    f"sign.{NS}.cellar.1": "A copy of my",
    f"sign.{NS}.cellar.2": "Schematic, for",
    f"sign.{NS}.cellar.3": "whoever comes. -I.M.",
    f"item.{NS}.town_map": "Map to %s",
    f"item.{NS}.town_map.hint": "A ruined Meridian town. Its storm cellar is by the well.",
    f"block.{NS}.maelstrom_hull": "Maelstrom Hull",
    f"block.{NS}.maelstrom_heart": "Heart of the Engine",
    f"item.{NS}.engine_heart": "Heart of the Engine",
    f"item.{NS}.engine_heart.lore.1": "Torn out of the engine that became Entropy. It's still beating.",
    f"item.{NS}.engine_heart.lore.2": "Set it on the pedestal outside Ilse Marrow's vault, and her door will open.",
    f"block.{NS}.heart_pedestal": "Heart Pedestal",
    # Dov's sculk lock before the Archive's vault door, and the Warden's tendril that opens it (John's idea)
    f"item.{NS}.warden_tendril": "Warden Tendril",
    f"item.{NS}.warden_tendril.lore.1": "One of the tendrils a Warden hears with. It still trembles at every sound.",
    f"item.{NS}.warden_tendril.lore.2": "Set it in the sculk lock before Dov Arkell's vault door, and his door will open.",
    f"block.{NS}.archive_lock": "Sculk Lock",
    f"message.{NS}.tendril_set": "The lock drinks the tendril in, and somewhere in the door a bolt draws back.",
    f"message.{NS}.vault_door_tendril": "The door won't move: the sculk lock before it is listening for a Warden. Bring it a Warden's tendril.",
    f"message.{NS}.archive_lock_empty": "The lock listens for the one thing that guards this city. Kill a Warden, and set its tendril here.",
    f"message.{NS}.archive_lock_full": "The tendril is set. The door will open now for the Lumen Lens.",
    f"sign.{NS}.archive_lock.0": "It listens for",
    f"sign.{NS}.archive_lock.1": "the Warden. Set",
    f"sign.{NS}.archive_lock.2": "its tendril in",
    f"sign.{NS}.archive_lock.3": "the lock. -D.A.",
    # The Meridian's survey camp outside every ancient city, where Dov left the Lumen Lens's Schematic
    f"sign.{NS}.survey_camp.0": "MERIDIAN SURVEY",
    f"sign.{NS}.survey_camp.1": "The city below.",
    f"sign.{NS}.survey_camp.2": "Listen before",
    f"sign.{NS}.survey_camp.3": "you step. -D.A.",
    f"message.{NS}.maelstrom_heart_repels": "The heart's storm throws you back. Only someone wearing the %s could hold on to it.",
    f"message.{NS}.maelstrom_heart_taken": "You tear the heart out of the engine. Its ring is falling, and Halcyon's storms are dying with it!",
    f"message.{NS}.halcyon_still": "The Maelstrom is still, and every storm in Halcyon has died with its heart. The sky will stay clear for a day: time to go home.",
    f"message.{NS}.heart_pedestal_empty": "The pedestal waits for the Heart of the Engine, still turning in the wreck above the crater.",
    f"message.{NS}.heart_pedestal_full": "The heart is set fast. The door will open now for the Stormeye Anchor.",
    f"message.{NS}.heart_pedestal_lost": "The pedestal waits for the Heart of the Engine. Someone wearing the %s could call it back here, wherever it's gone.",
    f"message.{NS}.heart_called": "The Anchor hums, and a Heart of the Engine takes shape in your hands.",
    f"message.{NS}.heart_set": "The heart settles onto the pedestal, and somewhere in the door a lock draws back.",
    f"message.{NS}.vault_door_heart": "The door won't move: the pedestal before it is empty. Set the Heart of the Engine on it.",
    f"sign.{NS}.heart_pedestal.0": "The door opens",
    f"sign.{NS}.heart_pedestal.1": "for its heart.",
    f"sign.{NS}.heart_pedestal.2": "Set it on the",
    f"sign.{NS}.heart_pedestal.3": "pedestal. -I.M.",
    f"item.{NS}.maelstrom_map": "Map to the Maelstrom",
    f"item.{NS}.maelstrom_map.hint": "Ilse's vault is under the engine's wreck, at the storm's eye. Its heart opens her door.",
})

write(f"assets/{NS}/lang/en_us.json", dict(sorted(lang.items())))

# --- Curios: a slot for each of the nine Relics
write(f"data/{NS}/curios/slots/relic.json", {"size": 9, "order": 5, "icon": f"{NS}:slot/relic", "add_cosmetic": False, "render_toggle": False})
write(f"data/{NS}/curios/entities/relic.json", {"entities": ["player"], "slots": ["relic"]})
write("data/curios/tags/item/relic.json", {"values": [f"{NS}:{r[1]}" for r in RELICS]})

# --- What each Relic protects against (see Relic.java)
def opt(i): return {"id": i, "required": False}

# --- Structure tags for the quest book's "find one" quests (quests.py): any structure of a mod counts. Every entry is
# optional, so a missing structure leaves the tag short instead of failing it.
WDA = ("abandoned_temple aviary bandit_towers bandit_village bathhouse ceryneian_hind coliseum fishing_hut foundry "
       "giant_mushroom greenwood_pub heavenly_challenger heavenly_conqueror heavenly_rider illager_campsite illager_corsair "
       "illager_fort illager_galley illager_windmill infested_temple jungle_tree_house keep_kayra kisegi_sanctuary "
       "lighthouse mechanical_nest merchant_campsite mining_complex mining_system monastery mushroom_house mushroom_mines "
       "mushroom_village plague_asylum scorched_mines shiraz_palace small_blimp thornborn_towers typhon undead_pirate_ship "
       "wishing_well").split()
TT_VILLAGES = ("village_badlands village_beach village_birch_forest village_flower_forest village_forest village_grove "
               "village_jungle village_meadow village_mushroom_fields village_ocean village_old_growth_taiga "
               "village_savanna_plateau village_snowy_slopes village_snowy_taiga village_sparse_jungle "
               "village_sunflower_plains village_swamp village_wooded_badlands exclusives/village_classic "
               "exclusives/village_iberian exclusives/village_mediterranean exclusives/village_nilotic "
               "exclusives/village_rustic exclusives/village_swedish exclusives/village_tudor").split()
UNDERWATER = ("cold_big_gate cold_broken_house cold_fountain cold_gate dungeon library ruins shrine small_gate temple "
              "temple_broken temple_ruins tower warm_big_gate warm_broken_house warm_fountain warm_gate").split()
for name, ns, ids in (("dungeons_arise", "dungeons_arise", WDA), ("towns_and_towers_villages", "towns_and_towers", TT_VILLAGES),
                      ("underwater_village", "underwater_village", UNDERWATER)):
    write(f"data/{NS}/tags/worldgen/structure/{name}.json", {"values": [opt(f"{ns}:{i}") for i in ids]})
DAMAGE = {
    "tidewalkers_astrolabe": ["minecraft:drown"],
    "ember_core": ["#minecraft:is_fire", f"{NS}:inferno"],
    "skyward_gyroscope": ["#minecraft:is_fall", "minecraft:fly_into_wall", f"{NS}:shockwave"],
    "leadheart_filter": ["minecraft:wither", opt("mekanism:radiation")],
    "stormeye_anchor": ["minecraft:lightning_bolt", opt("storms:hail"), opt("storms:tornado"), opt("storms:flying_debris")],
    "purity_censer": [opt("undergarden:utheric_infection"), f"{NS}:blight"],
    "dynamo_heart": [f"{NS}:siphon"],
}
# Each weapon's lasting effect is blocked by its Relic too (and can't be drunk off with milk: WeaponEvents).
EFFECTS = {
    "tidewalkers_astrolabe": ["minecraft:mining_fatigue", f"{NS}:flood"],
    "leadheart_filter": ["minecraft:poison", "minecraft:wither", f"{NS}:fallout"],
    "lumen_lens": ["minecraft:darkness", "minecraft:blindness", f"{NS}:blackout"],
    "purity_censer": [opt("undergarden:virulence"), opt("undergarden:brittleness"), f"{NS}:blight"],
    "ember_core": [f"{NS}:inferno"],
    "stormeye_anchor": [f"{NS}:tempest"],
    "dynamo_heart": [f"{NS}:siphon"],
}
for n, rid, *_ in RELICS:
    write(f"data/{NS}/tags/damage_type/relic_immune/{rid}.json", {"values": DAMAGE.get(rid, [])})
    write(f"data/{NS}/tags/mob_effect/relic_blocks/{rid}.json", {"values": EFFECTS.get(rid, [])})

# --- Recipes
def cond(*mods): return [{"type": "neoforge:mod_loaded", "modid": m} for m in mods]
def shapeless(name, ingredients, result, mods=(), category="equipment", count=1):
    r = {"type": "minecraft:crafting_shapeless", "category": category, "ingredients": ingredients, "result": {"id": result}}
    if count != 1: r["result"]["count"] = count
    if mods: r = {"neoforge:conditions": cond(*mods), **r}
    write(f"data/{NS}/recipe/{name}.json", r)
def shaped(name, pattern, key, result, count=1, category="misc", mods=(), type_="minecraft:crafting_shaped"):
    r = {"type": type_, "category": category, "key": key, "pattern": pattern, "result": {"id": result, "count": count}}
    if count == 1: del r["result"]["count"]
    if type_ != "minecraft:crafting_shaped": del r["category"]
    if mods: r = {"neoforge:conditions": cond(*mods), **r}
    write(f"data/{NS}/recipe/{name}.json", r)

STEEL, LEAD = "#c:ingots/steel", "#c:ingots/lead"
RELIC_RECIPES = {
    "tidewalkers_astrolabe": (["minecraft:heart_of_the_sea", "minecraft:compass", "minecraft:clock", "minecraft:spyglass", STEEL,
                               "ironvault:ferrite_ingot", "ironvault:blank_pattern", "ironvault:vault_circuit"], ("mekanism", "ironvault")),
    "last_breath_locket": (["minecraft:golden_apple", "minecraft:glistering_melon_slice", "minecraft:emerald", "minecraft:emerald",
                            "minecraft:gold_ingot", STEEL, STEEL, "mekanism:basic_control_circuit"], ("mekanism",)),
    "ember_core": (["minecraft:magma_cream", "minecraft:magma_cream", "minecraft:quartz", "minecraft:quartz", STEEL, STEEL,
                    "minecraft:lava_bucket", "mekanism:advanced_control_circuit"], ("mekanism",)),
    "skyward_gyroscope": (["minecraft:elytra", {"neoforge:ingredient_type": "neoforge:components", "items": "ironjetpacks:jetpack",
                           "components": {"ironjetpacks:jetpack_id": "ironjetpacks:diamond"}},
                           "minecraft:shulker_shell", "minecraft:shulker_shell",
                           "minecraft:breeze_rod", "powah:steel_energized", "powah:steel_energized",
                           "mekanism:elite_control_circuit"], ("mekanism", "powah", "ironjetpacks")),
    "leadheart_filter": (["mekanism:hazmat_mask", LEAD, LEAD, "mekanism:hdpe_sheet", "mekanism:hdpe_sheet", "minecraft:milk_bucket",
                          "mekanism:alloy_reinforced", "mekanism:elite_control_circuit"], ("mekanism",)),
    "stormeye_anchor": (["storms:storm_core", "storms:charged_ender_pearl", "storms:charged_ender_pearl", "storms:hailstone",
                         "storms:hailstone", "storms:lightning_in_a_bottle", "storms:weather_radar",
                         "mekanism:ultimate_control_circuit"], ("mekanism", "storms")),
    "lumen_lens": (["minecraft:tinted_glass", "minecraft:tinted_glass", "mekanism:ingot_refined_glowstone",
                    "mekanism:ingot_refined_glowstone", "minecraft:golden_carrot", "minecraft:sculk_sensor",
                    "minecraft:glow_ink_sac", "mekanism:ultimate_control_circuit"], ("mekanism",)),
    "purity_censer": (["undergarden:regalium_crystal", "undergarden:utherium_crystal", "undergarden:utherium_crystal",
                       "mysticalagriculture:cloggrum_seeds", "mysticalagriculture:cloggrum_seeds", "undergarden:ditchbulb_paste",
                       "undergarden:ditchbulb_paste", "mekanism:energy_tablet"], ("mekanism", "undergarden", "mysticalagriculture")),
    "dynamo_heart": (["mekanism:pellet_antimatter", "mekanism:teleportation_core", "mekanism:teleportation_core",
                      "mekanism:energy_tablet", "mekanism:energy_tablet", "ironvault:dimensional_upgrade",
                      "stellaris:desh_ingot", "stellaris:desh_ingot"], ("mekanism", "ironvault", "stellaris")),
}
for n, rid, sid, *_ in RELICS:
    parts, mods = RELIC_RECIPES[rid]
    assert len(parts) == 8, rid
    shapeless(rid, [f"{NS}:{sid}"] + parts, f"{NS}:{rid}", mods)

# A whole Stellaris Space Suit makes four, one for each MekaSuit piece.
shaped("space_module", ["BHB", "CEL", "BSB"], {"B": "mekanism:module_base", "E": "mekanism:electrolytic_core",
       "H": "stellaris:space_suit_helmet", "C": "stellaris:space_suit_chestplate", "L": "stellaris:space_suit_leggings",
       "S": "stellaris:space_suit_boots"}, f"{NS}:space_module", count=4, category="equipment", mods=("mekanism", "stellaris"))
# The Advanced Space Module: two Space Modules with desh (only on the Moon, so it takes a trip there on the first
# tier's air), HDPE and a polonium pellet.
shaped("advanced_space_module", ["DHD", "MPM", "DHD"], {"D": "#c:ingots/desh", "H": "mekanism:hdpe_sheet",
       "P": "mekanism:pellet_polonium", "M": f"{NS}:space_module"}, f"{NS}:advanced_space_module", category="equipment",
       mods=("mekanism", "stellaris"))
# The Arc Blade Unit: finale-tier, as the Blade is. Two Eternium Ingots either side of a Module Base, Charged Ender Pearls
# at the corners and a Teleportation Core above (the throw), and one antimatter pellet below (John's call: it was four).
shaped("arc_blade_unit", ["CTC", "EPE", "CAC"], {"A": "#c:pellets/antimatter", "T": "mekanism:teleportation_core",
       "E": f"{NS}:eternium_ingot", "P": "mekanism:module_base", "C": "storms:charged_ender_pearl"}, f"{NS}:arc_blade_unit",
       category="equipment", mods=("mekanism", "storms"))

# The pack's own Mystical Agriculture crops (compat/mysticalagriculture/EternalBladeCrops in the mod, with the same
# colours): their seeds, essence and crop drawn with Mystical Agriculture's grey templates, tinted. Mystical Agriculture
# means to do this itself for a crop with no models of its own, through Cucumber, but in game the seeds came out as the
# missing texture, so they're spelled out here, as Mystical Agradditions does for its crops. The crop's flower takes its
# tint from Mystical Agriculture's block tint, which it gives every crop.
# Each with its colour and tier: utheric clusters are tier 2, a step above cloggrum (John's call), and desh, Stellaris's
# Moon metal, is tier 4 like gold (its seeds take desh blocks: John's call).
MA_CROPS = {"cloggrum": (0x8F7A63, 1), "forgotten": (0x50C8A0, 1), "utheric": (0xB8443C, 2), "desh": (0xC07849, 4)}
for crop, (colour, tier) in MA_CROPS.items():
    for kind, model in (("seeds", "mysticalagriculture:item/mystical_seeds"), ("essence", "mysticalagriculture:item/essence_ingot")):
        write(f"assets/mysticalagriculture/items/{crop}_{kind}.json", {"model": {"type": "minecraft:model", "model": model,
              "tints": [{"type": "minecraft:constant", "value": colour}]}})
    write(f"assets/mysticalagriculture/blockstates/{crop}_crop.json", {"variants": {
          f"age={age}": {"model": f"mysticalagriculture:block/mystical_resource_crop_{age}" if age < 7
                         else "mysticalagriculture:block/flower_ingot_resource"} for age in range(8)}})
    # Agritech: Evolved's planters grow only the seeds they have a recipe for, and theirs cover Mystical Agriculture's
    # own crops, not these: the seeds sat in a planter and never grew. This is their recipe for a seed of the crop's tier.
    write(f"data/{NS}/recipe/agritech/{crop}_seeds.json", {"neoforge:conditions": cond("agritechevolved", "mysticalagriculture"),
          "type": "agritechevolved:crop", "seed": f"mysticalagriculture:{crop}_seeds", "soils": [f"#agritechevolved:ma_tier{tier}_soils"],
          "drops": [{"item": f"mysticalagriculture:{crop}_essence", "min": 1, "max": 1, "chance": 1.0},
                    {"item": f"mysticalagriculture:{crop}_seeds", "min": 1, "max": 1, "chance": 0.2},
                    {"item": "mysticalagriculture:fertilized_essence", "min": 1, "max": 1, "chance": 0.1}]})
# Mystical Agriculture lists its own crops, seeds and essences in its tags by name, so these join them: minecraft:crops
# takes in its crops tag, and AE2's Growth Accelerator only speeds up what's in that, so without it these grew at their
# natural pace beside an inferium crop shooting up. Optional entries, in case Mystical Agriculture isn't there.
for tag, suffix in (("block/crops", "crop"), ("item/seeds", "seeds"), ("item/essences", "essence")):
    write(f"data/mysticalagriculture/tags/{tag}.json", {"replace": False,
          "values": [{"id": f"mysticalagriculture:{crop}_{suffix}", "required": False} for crop in MA_CROPS]})
# The pack's Radiation Shielding augment (compat/mysticalagriculture/EternalBladeCrops, with the same colours): its item is
# Mystical Agriculture's, drawn as its own tier 3 augments are, with the augment's two colours. The Infusion Altar
# makes it as it makes Mystical Agriculture's tier 3 augments (a Blank Augment with Tertium Essence), with the four
# Hazmat pieces between the essence (John's recipe).
write("assets/mysticalagriculture/items/radiation_shielding_augment.json", {"model": {"type": "minecraft:model",
      "model": "mysticalagriculture:item/radiation_shielding_augment",
      "tints": [{"type": "mysticalagriculture:augment", "id": f"{NS}:radiation_shielding", "index": i} for i in (0, 1)]}})
write("assets/mysticalagriculture/models/item/radiation_shielding_augment.json",
      {"parent": "mysticalagriculture:item/augment", "textures": {"layer1": "mysticalagriculture:item/augment_3"}})
write(f"data/{NS}/recipe/radiation_shielding_augment.json", {
      "neoforge:conditions": cond("mysticalagriculture", "mekanism") + [
          {"type": "mysticalagriculture:augment_enabled", "augment": f"{NS}:radiation_shielding"}],
      "type": "mysticalagriculture:infusion", "input": "mysticalagriculture:blank_augment",
      "ingredients": [x for piece in ("mask", "gown", "pants", "boots") for x in (f"mekanism:hazmat_{piece}", "mysticalagriculture:tertium_essence")],
      "result": {"id": "mysticalagriculture:radiation_shielding_augment"}})
# Cloggrum Essence, from the pack's own cloggrum crop, back into ingots: eight make six, as Mystical Agriculture's own
# metal essences do.
# Desh Essence back into desh: eight make four, as Mystical Agriculture's gold, its tier 4 metal, does.
shaped("desh_ingot_from_essence", ["EEE", "E E", "EEE"], {"E": "mysticalagriculture:desh_essence"}, "stellaris:desh_ingot", count=4,
       mods=("mysticalagriculture", "stellaris"))
shaped("cloggrum_ingot_from_essence", ["EEE", "E E", "EEE"], {"E": "mysticalagriculture:cloggrum_essence"},
       "undergarden:cloggrum_ingot", count=6, mods=("mysticalagriculture", "undergarden"))
# Utheric Essence back into Utheric Clusters, eight make six as cloggrum's do. Clusters, not crystals: they still go
# through the Infuser with rogdorium.
shaped("utheric_cluster_from_essence", ["EEE", "E E", "EEE"], {"E": "mysticalagriculture:utheric_essence"},
       "undergarden:utheric_cluster", count=6, mods=("mysticalagriculture", "undergarden"))

letters = "ABCDEFGHI"
shaped("eternium_blend", ["ABC", "DEF", "GHI"], {letters[i]: BLEND[i][0] for i in range(9)}, f"{NS}:eternium_blend",
       mods=("mekanism", "storms", "undergarden"), type_=f"{NS}:secret_shaped")
def storage(small, big, prefix):
    shaped(f"{prefix}_from_{small.split(':')[1]}", ["###", "###", "###"], {"#": small}, big, category="building")
    shapeless(f"{small.split(':')[1]}_from_{prefix}", [big], small, category="misc", count=9)
storage(f"{NS}:eternium_ingot", f"{NS}:eternium_block", "eternium_block")
storage(f"{NS}:eternium_block", f"{NS}:compressed_eternium_block", "compressed_eternium_block")
storage("minecraft:nether_star", f"{NS}:nether_star_block", "nether_star_block")
# The Mining Teleporter (chapter 6): a diamond pickaxe among ender pearls, in refined obsidian.
# The Waygate Core: chapter 7's way into Halcyon, from chapter 6's Mekanism.
shaped("waygate_core", ["ATA", "UNU", "RRR"], {"A": "mekanism:alloy_atomic", "T": "mekanism:teleportation_core",
       "U": "mekanism:ultimate_control_circuit", "N": "minecraft:nether_star", "R": "#c:ingots/refined_obsidian"},
       f"{NS}:waygate_core", mods=("mekanism",))
# The Uplink (chapter 8): a Flux Controller, which charges gear wirelessly, given a Teleportation Core's reach.
shaped("uplink", ["CTC", "PFP", "CEC"], {"C": "mekanism:ultimate_control_circuit", "T": "mekanism:teleportation_core",
       "P": "fluxnetworks:flux_plug", "F": "fluxnetworks:flux_controller", "E": "mekanism:energy_tablet"},
       f"{NS}:uplink", mods=("mekanism", "fluxnetworks"))
shaped("mining_teleporter", ["RER", "EPE", "RRR"], {"R": "#c:ingots/refined_obsidian", "E": "minecraft:ender_pearl",
       "P": "minecraft:diamond_pickaxe"}, f"{NS}:mining_teleporter", mods=("mekanism",))
storage(f"{NS}:nether_star_block", f"{NS}:compressed_nether_star_block", "compressed_nether_star_block")
# The Eternal Forge (the finale): its casing is netherite and refined obsidian round an Ultimate Control Circuit, four at
# a time; every other part is a casing and one thing more. The Forge's plans come back, like a Schematic.
FCASING = f"{NS}:forge_casing"
shaped("forge_casing", ["NON", "OCO", "NON"], {"N": "minecraft:netherite_ingot", "O": "#c:ingots/refined_obsidian",
       "C": "mekanism:ultimate_control_circuit"}, FCASING, count=4, category="building", mods=("mekanism",))
shapeless("relic_mount", [FCASING, "minecraft:glow_item_frame", "minecraft:echo_shard"], f"{NS}:relic_mount", category="building")
shapeless("forge_power_port", [FCASING, "mekanism:ultimate_universal_cable"], f"{NS}:forge_power_port", ("mekanism",), "building")
shapeless("forge_interface", [FCASING, "minecraft:hopper", "minecraft:dropper"], f"{NS}:forge_interface", category="building")
shapeless("eternal_forge", [f"{NS}:forge_plans", FCASING, "mekanism:ultimate_control_circuit"], f"{NS}:eternal_forge",
          ("mekanism",), "building")
# What the Eternal Forge makes (recipe/ForgingRecipe): shaped in its 3×3 grid, each with the FE it takes. One made from
# another item ("from") keeps what that carried: an Eternal Armor piece its MekaSuit piece's modules, the Blade its
# Meka-Tool's modules and enchantments, an Eternium tool its netherite tool's enchantments. The Eternium counts are
# vanilla armor's, and each piece's MekaSuit piece fills the gap.
def forging(name, pattern, key, result, energy, from_=None, mods=(), count=1):
    r = {"type": f"{NS}:forging", "pattern": pattern, "key": key,
         "result": result if count == 1 else {"id": result, "count": count}, "energy": energy}
    if from_: r["from"] = from_
    if mods: r = {"neoforge:conditions": cond(*mods), **r}
    write(f"data/{NS}/recipe/forging/{name}.json", r)
MINUTE = 18_000_000_000  # a minute of the reference 15M FE/t plant
INGOT = f"{NS}:eternium_ingot"
# One Blend among eight netherite ingots makes eight (John's call: at one apiece, with an antimatter pellet in every Blend,
# the finale was a wait on fissile fuel; an ingot cost about 110 uranium ingots).
forging("eternium_ingot", ["NNN", "NBN", "NNN"], {"B": f"{NS}:eternium_blend", "N": "minecraft:netherite_ingot"}, INGOT, 2 * MINUTE,
        count=8)
# The Relic Core: the nine Relics in chapter order, as the Blend's squares and the Forge's mounts read.
forging("relic_core", ["ABC", "DEF", "GHI"], {"ABCDEFGHI"[n - 1]: f"{NS}:{rid}" for n, rid, *_ in RELICS}, f"{NS}:relic_core",
        2 * MINUTE)
for piece, pattern, meka in [("eternal_crown", ["III", "IMI", " R "], "helmet"), ("eternal_chestplate", ["IMI", "III", "III"], "bodyarmor"),
                             ("eternal_leggings", ["III", "IMI", "I I"], "pants"), ("eternal_boots", ["I I", "IMI"], "boots")]:
    key = {"I": INGOT, "M": f"mekanism:mekasuit_{meka}"}
    if piece == "eternal_crown": key["R"] = f"{NS}:relic_core"
    forging(piece, pattern, key, f"{NS}:{piece}", MINUTE, from_=f"mekanism:mekasuit_{meka}", mods=("mekanism",))
forging("eternal_blade", ["I", "I", "M"], {"I": INGOT, "M": "mekanism:meka_tool"}, f"{NS}:eternal_blade", MINUTE,
        from_="mekanism:meka_tool", mods=("mekanism",))
# The Eternium Pickaxe, Axe and Shovel: vanilla's tool shapes in Eternium, with the tool before it in place of the
# sticks, keeping its enchantments. The pickaxe tops the pickaxe chain (armor_chain.py), so it's forged from a
# dragonsteel pickaxe of any element; the axe and shovel from netherite ones.
for tool, pattern, before in [("pickaxe", ["III", " N "], f"#{NS}:dragonsteel_pickaxe"), ("axe", ["II", "IN"], "minecraft:netherite_axe"),
                              ("shovel", ["I", "N"], "minecraft:netherite_shovel")]:
    forging(f"eternium_{tool}", pattern, {"I": INGOT, "N": before}, f"{NS}:eternium_{tool}", MINUTE, from_=before)
# The Eternium Paxel: the three over two sticks, at a crafting table, keeping all three's enchantments.
write(f"data/{NS}/recipe/eternium_paxel.json", {"neoforge:conditions": cond("mekanism"), "type": f"{NS}:keep_shaped",
      "category": "equipment", "pattern": ["APS", " T ", " T "],
      "key": {"A": f"{NS}:eternium_axe", "P": f"{NS}:eternium_pickaxe", "S": f"{NS}:eternium_shovel", "T": "#c:rods/wooden"},
      "keep": [f"{NS}:eternium_axe", f"{NS}:eternium_pickaxe", f"{NS}:eternium_shovel"], "result": {"id": f"{NS}:eternium_paxel"}})
# The Eternium Furnace (furnace/ in the mod): Iron Furnaces' Netherite Furnace in five Eternium Ingots, forged. It is
# an Iron Furnaces furnace underneath, so its block states are theirs: facing, lit, type (1 smoking, 2 blasting) and
# jovial (their Halloween and Christmas looks, which this one doesn't take on).
forging("eternium_furnace", ["III", "IFI"], {"I": INGOT, "F": "ironfurnaces:netherite_furnace"}, f"{NS}:eternium_furnace", MINUTE,
        mods=("ironfurnaces",))
for kind, top in (("", "top"), ("_smoke", "top_smoke"), ("_blast", "top")):
    for lit in ("", "_on"):
        write(f"assets/{NS}/models/block/eternium_furnace{lit}{kind}.json", {"parent": "minecraft:block/orientable", "textures": {
              "top": f"{NS}:block/eternium_furnace_{top}", "side": f"{NS}:block/eternium_furnace_side",
              "front": f"{NS}:block/eternium_furnace_front{lit}{kind}"}})
write(f"assets/{NS}/blockstates/eternium_furnace.json", {"variants": {
      f"facing={facing},jovial={jovial},lit={lit},type={t}":
          {"model": f"{NS}:block/eternium_furnace{'_on' if lit == 'true' else ''}{['', '_smoke', '_blast'][t]}", **({"y": y} if y else {})}
      for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))
      for jovial in range(3) for lit in ("false", "true") for t in range(3)}})
# --- Sounds: the music comes from tools/gen/music.py (sounds/music/<name>.ogg); streamed, as vanilla's music is
# The tracks stream; the stings are short enough to load whole.
write(f"assets/{NS}/sounds.json", {event: {"sounds": [{"name": f"{NS}:music/{file}", "stream": stream}]}
                                   for event, file, stream in (("music.theme", "theme", True), ("music.halcyon", "halcyon", True),
                                                               ("music.entropy", "entropy", True), ("music.ending", "ending", True),
                                                               ("music.vault_unsealed", "vault", False),
                                                               ("music.journal_found", "journal", False),
                                                               ("music.day", "day", True), ("music.night", "night", True),
                                                               ("music.underground", "underground", True),
                                                               ("music.mining", "mining", True),
                                                               ("music.relic_made", "relic", False),
                                                               ("music.blade_forged", "blade", False),
                                                               ("music.entropy2", "entropy2", True), ("music.fold", "fold", True),
                                                               ("music.ada", "ada", True), ("music.breach", "breach", True),
                                                               ("music.maelstrom", "maelstrom", True),
                                                               ("music.archive", "archive", True))}
      # The sound effects come from tools/gen/sounds.py.
      | {"shield.hit": {"sounds": [f"{NS}:shield_hit{i}" for i in range(1, 5)], "subtitle": f"subtitles.{NS}.shield.hit"}})

write(f"assets/{NS}/items/eternium_furnace.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/eternium_furnace"}})
write(f"data/{NS}/loot_table/blocks/eternium_furnace.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
      "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:eternium_furnace",
      "functions": [{"function": "minecraft:copy_components", "source": "block_entity", "include": ["minecraft:custom_name"]}]}]}],
      "random_sequence": f"{NS}:blocks/eternium_furnace"})
# Forgotten Essence, from the pack's Forgotten crop (compat/mysticalagriculture/ in the mod), back into Forgotten Nuggets
# for the Blend's chapter 2 square: eight in a ring make four, a nugget for every two essence, as each Blend takes one.
# Mystical Agriculture makes the seeds' own recipe from the crop.
write(f"data/{NS}/recipe/forgotten_nuggets_from_essence.json", {"neoforge:conditions": cond("mysticalagriculture", "undergarden"),
      "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["EEE", "E E", "EEE"],
      "key": {"E": "mysticalagriculture:forgotten_essence"}, "result": {"id": "undergarden:forgotten_nugget", "count": 4}})
# The Eternium Generator (the finale, optional): at a crafting table, Blocks of Eternium at the corners round a
# Compressed Nether Star Block, AllTheCompressed's Compressed Netherite Blocks above and below it, antimatter either side.
shaped("eternium_generator", ["ENE", "ASA", "ENE"], {"E": f"{NS}:eternium_block", "N": "allthecompressed:netherite_block_1x",
       "A": "#c:pellets/antimatter", "S": f"{NS}:compressed_nether_star_block"}, f"{NS}:eternium_generator",
       mods=("mekanism", "allthecompressed"))
# The Epilogue: every creative item in the pack but the three that copy items, at a crafting table. A Core and an
# Insanium Block make Creative Essence, Mystical Agradditions' last essence; Creative Essence and the best survival
# version of the same thing make each of the rest, so one Core is one creative item, and there's still a reason to have
# built the survival one. (The QuarryPlus Creative Generator has none, so it takes Powah's best reactor.) None keeps
# what its survival version carried: a creative item's own components are what make it work. The Creative Energy Cube
# comes full, as Mekanism's creative tab has it: Mekanism never changes what a creative cube holds, so an empty one
# would stay empty.
CORE, ESSENCE = f"{NS}:entropys_core", "mysticalagradditions:creative_essence"
JETPACK = "ironjetpacks:jetpack"
MEKANISM_FULL_CUBE = {  # the full one from Mekanism's creative tab: all its sides give power, and push it out
    "mekanism:side_config": {"config": {
        "energy": {"side": {s: "output" for s in ("front", "left", "right", "back", "top", "bottom")}, "eject": True},
        "items": {"side": {"front": "output", **{s: "input" for s in ("left", "right", "back", "top", "bottom")}}}}},
    "mekanism:energy": {"energy_containers": [2**63 - 1]}}
CREATIVE_RECIPES = [
    # (recipe, result, made from, mods besides Mystical Agradditions)
    ("meridian_engine", f"{NS}:meridian_engine", f"{NS}:eternium_generator", ()),
    ("creative_energy_cube", {"id": "mekanism:creative_energy_cube", "components": MEKANISM_FULL_CUBE}, "mekanism:ultimate_energy_cube", ("mekanism",)),
    ("creative_fluid_tank", "mekanism:creative_fluid_tank", "mekanism:ultimate_fluid_tank", ("mekanism",)),
    ("creative_chemical_tank", "mekanism:creative_chemical_tank", "mekanism:ultimate_chemical_tank", ("mekanism",)),
    ("powah_energy_cell_creative", "powah:energy_cell_creative", "powah:energy_cell_nitro", ("powah",)),
    ("integrateddynamics_energy_battery_creative", "integrateddynamics:energy_battery_creative", "integrateddynamics:energy_battery",
     ("integrateddynamics",)),
    ("ironvault_creative_power_cell", "ironvault:creative_power_cell", "ironvault:power_cell", ("ironvault",)),
    ("ae2_creative_energy_cell", "ae2:creative_energy_cell", "ae2:dense_energy_cell", ("ae2",)),
    ("quarryplus_creative_generator", "quarryplus:creative_generator", "powah:reactor_nitro", ("quarryplus", "powah")),
    ("mininggadgets_upgrade_battery_creative", "mininggadgets:upgrade_battery_creative", "mininggadgets:upgrade_battery_3", ("mininggadgets",)),
    ("mffs_infinite_power_card", "mffs:infinite_power_card", "mffs:fortron_capacitor", ("mffs",)),
    ("stellaris_creative_rocket", "stellaris:creative_rocket", "stellaris:rocket", ("stellaris",)),
    ("stellaris_creative_space_suit_helmet", "stellaris:creative_space_suit_helmet", "stellaris:space_suit_helmet", ("stellaris",)),
    ("ironjetpacks_creative_jetpack", {"id": JETPACK, "components": {"ironjetpacks:jetpack_id": "ironjetpacks:creative"}},
     {"neoforge:ingredient_type": "neoforge:components", "items": JETPACK, "components": {"ironjetpacks:jetpack_id": "ironjetpacks:emerald"}},
     ("ironjetpacks",)),
    ("iceandfire_creative_dragon_meal", "iceandfire:creative_dragon_meal", "iceandfire:dragon_meal", ("iceandfire",)),
]
def creative(name, ingredients, result, mods):
    write(f"data/{NS}/recipe/creative/{name}.json", {"neoforge:conditions": cond("mysticalagradditions", *mods),
          "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
          "result": result if isinstance(result, dict) else {"id": result}})
# Entropy's Core the other way: from the shards the Outer Fold's ruins keep (tools/gen/outer_fold.py).
shaped("entropys_core", ["SSS", "SIS", "SSS"], {"S": f"{NS}:entropy_core_shard", "I": f"{NS}:eternium_ingot"}, CORE)
creative("creative_essence", [CORE, "mysticalagradditions:insanium_block"], ESSENCE, ())
for name, result, made_from, mods in CREATIVE_RECIPES:
    creative(name, [ESSENCE, made_from], result, mods)
# The Fold Gate: two Eternium Ingots a frame, in refined obsidian round atomic alloy; the controller is a frame with a
# Teleportation Core, an Ultimate Control Circuit and a cable for its power.
# Ada's Breach Stabilizer (chapter 8): her plans (which come back), desh, two Teleportation Cores, an antimatter pellet
# and an Ultimate Control Circuit.
shaped("breach_stabilizer", ["DSD", "TPT", "DCD"], {"D": "#c:ingots/desh", "S": f"{NS}:stabilizer_plans",
       "T": "mekanism:teleportation_core", "P": "mekanism:pellet_antimatter", "C": "mekanism:ultimate_control_circuit"},
       f"{NS}:breach_stabilizer", mods=("mekanism", "stellaris"))
shaped("eternium_frame", ["OEO", "OAO", "OEO"], {"O": "#c:ingots/refined_obsidian", "E": f"{NS}:eternium_ingot",
       "A": "mekanism:alloy_atomic"}, f"{NS}:eternium_frame", category="building", mods=("mekanism",))
shapeless("fold_gate_controller", [f"{NS}:eternium_frame", "mekanism:teleportation_core", "mekanism:ultimate_control_circuit",
          "mekanism:ultimate_universal_cable"], f"{NS}:fold_gate_controller", ("mekanism",), "building")

# --- Loot: the first journal, and the Schematics that already have a home in an existing structure
def table(t): return {"condition": "neoforge:loot_table_id", "loot_table_id": t}
def chance(c): return {"condition": "minecraft:random_chance", "chance": c}
MODIFIERS = {
    # Brushing: the journal or Schematic takes the place of what the sand or gravel held.
    "journal_1_trail_ruins_rare": (f"{NS}:journal_1", True, [table("minecraft:archaeology/trail_ruins_rare"), chance(0.25)]),
    "journal_1_trail_ruins_common": (f"{NS}:journal_1", True, [table("minecraft:archaeology/trail_ruins_common"), chance(0.04)]),
    "journal_1_desert_well": (f"{NS}:journal_1", True, [table("minecraft:archaeology/desert_well"), chance(0.2)]),
    "journal_1_desert_pyramid": (f"{NS}:journal_1", True, [table("minecraft:archaeology/desert_pyramid"), chance(0.3)]),
    "schematic_astrolabe": (f"{NS}:schematic_astrolabe", True, [table("minecraft:archaeology/ocean_ruin_warm"), chance(0.25)]),
    # Chests: Lootr gives each player their own copy, so everyone can find one.
    "schematic_locket": (f"{NS}:schematic_locket", False, [table("minecraft:chests/pillager_outpost")]),
    "schematic_ember_core": (f"{NS}:schematic_ember_core", False, [table("minecraft:chests/ruined_portal"),
                             {"condition": "minecraft:location_check", "predicate": {"dimension": "minecraft:the_nether"}}, chance(0.5)]),
    "schematic_gyroscope": (f"{NS}:schematic_gyroscope", False, [table("minecraft:chests/end_city_treasure"), chance(0.25)]),
    "schematic_purity_censer": (f"{NS}:schematic_purity_censer", False, [table("undergarden:chests/catacombs"), chance(0.5)]),
    # Until the Meridian lander exists: Stellaris's lunar outposts. (Until the survey camp on the Deep Dark's edge
    # exists, the Lumen Lens's Schematic is a quest reward.)
    "schematic_dynamo_heart": (f"{NS}:schematic_dynamo_heart", False, [table("stellaris:chests/lunar_outpost"), chance(0.5)]),
    # Every Warden a player kills drops a tendril, for the sculk lock before the Archive's vault door (John's idea)
    "warden_tendril": (f"{NS}:warden_tendril", False, [table("minecraft:entities/warden"), {"condition": "minecraft:killed_by_player"}]),
}
for name, (item, replace, conds) in MODIFIERS.items():
    m = {"type": f"{NS}:add_item", "conditions": conds, "item": {"id": item}}
    if replace: m["replace"] = True
    write(f"data/{NS}/loot_modifiers/{name}.json", m)
# NeoForge 26.1 loads every file in loot_modifiers/ itself; there's no global_loot_modifiers.json list any more.


# --- The vaults' chests (vault/ in the mod): the next journal (the Archive's: the Forge's plans), Marks, and two
# handfuls of what the place is rich in. Lootr gives each player their own.
def counted(item, weight, lo, hi):
    return {"type": "minecraft:item", "name": item, "weight": weight,
            "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
def chest_table(path, pools):
    write(f"data/{NS}/loot_table/chests/{path}.json", {"type": "minecraft:chest", "pools": pools,
                                                       "random_sequence": f"{NS}:chests/{path}"})
def one(item):
    return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item}]}
VAULT_LOOT = {
    1: ("journal_2", [("minecraft:prismarine_shard", 8, 16), ("minecraft:prismarine_crystals", 6, 12), ("minecraft:sponge", 2, 4),
                      ("minecraft:nautilus_shell", 1, 2)]),
    2: ("journal_3", [("undergarden:cloggrum_ingot", 4, 8), ("undergarden:utherium_crystal", 4, 8),
                      ("undergarden:regalium_crystal", 1, 3)]),
    3: ("journal_4", [("minecraft:emerald", 8, 16), ("minecraft:diamond", 2, 4), ("minecraft:totem_of_undying", 1, 1)]),
    4: ("journal_5", [("minecraft:gold_ingot", 8, 16), ("minecraft:quartz", 16, 32), ("minecraft:netherite_scrap", 1, 2)]),
    5: ("journal_6", [("iceandfire:dragonbone", 4, 8), ("minecraft:gold_ingot", 8, 16), ("iceandfire:silver_ingot", 4, 8)]),
    6: ("journal_7", [("mekanism:ingot_lead", 8, 16), ("mekanism:alloy_reinforced", 4, 8), ("mekanism:alloy_atomic", 1, 2)]),
    7: ("journal_8", [("storms:charged_ender_pearl", 2, 4), ("storms:lightning_in_a_bottle", 1, 2), ("minecraft:diamond", 3, 6)]),
    8: ("journal_9", [("stellaris:desh_ingot", 4, 8), ("mekanism:pellet_polonium", 2, 4), ("mekanism:alloy_atomic", 2, 4)]),
    9: ("forge_plans", [("minecraft:echo_shard", 4, 8), ("minecraft:experience_bottle", 8, 16), ("minecraft:amethyst_shard", 8, 16)]),
}
for n, (first, extras) in VAULT_LOOT.items():
    chest_table(f"vault_{n}", [one(f"{NS}:{first}"),
                               {"rolls": 1, "entries": [counted(f"{NS}:coin", 1, 10, 20)]},
                               {"rolls": 2, "entries": [counted(i, 1, lo, hi) for i, lo, hi in extras]}])
# What a chest adds for a player in each chapter (loot/ChapterLootModifier, John's call): the chapter's own materials,
# one stack a roll. Every chest a player opens rolls one with CHAPTER_CHANCE, and once more for each stack it held back
# for belonging to a later chapter (the tags quests.py writes). 0 is the prologue, 10 the finale and after.
# (item, weight, min, max)
CHAPTER_LOOT = {
    0: [("minecraft:raw_copper", 3, 6, 12), ("minecraft:copper_ingot", 3, 4, 8), ("ironvault:raw_ferrite", 2, 4, 8),
        ("ironvault:ferrite_ingot", 2, 2, 6), ("minecraft:coal", 3, 8, 16), ("minecraft:torch", 2, 8, 16),
        ("minecraft:bread", 2, 3, 6), ("minecraft:cooked_beef", 1, 3, 6), ("minecraft:leather", 1, 2, 5),
        ("minecraft:glass", 1, 8, 16)],
    1: [("minecraft:raw_iron", 3, 6, 12), ("minecraft:iron_ingot", 3, 4, 8), ("minecraft:raw_gold", 2, 3, 6),
        ("minecraft:gold_ingot", 2, 2, 5), ("minecraft:redstone", 3, 8, 16), ("minecraft:amethyst_shard", 1, 4, 8),
        ("mekanism:raw_osmium", 2, 6, 12), ("mekanism:ingot_osmium", 2, 3, 6), ("mekanism:ingot_steel", 2, 2, 4),
        ("minecraft:prismarine_crystals", 1, 4, 8), ("mekanism:basic_control_circuit", 1, 1, 2)],
    2: [("undergarden:cloggrum_ingot", 3, 3, 6), ("undergarden:utherium_crystal", 3, 3, 6), ("undergarden:regalium_crystal", 1, 1, 2),
        ("mysticalagriculture:inferium_essence", 3, 8, 16), ("mysticalagriculture:prosperity_shard", 2, 2, 4),
        ("mekanism:alloy_infused", 2, 2, 4), ("undergarden:rogdorium", 1, 1, 3)],
    3: [("minecraft:diamond", 3, 1, 3), ("minecraft:emerald", 3, 4, 8), ("minecraft:ender_pearl", 3, 2, 4),
        ("minecraft:lapis_lazuli", 2, 6, 12), ("minecraft:obsidian", 2, 2, 4), ("minecraft:experience_bottle", 2, 4, 8),
        ("minecraft:golden_apple", 1, 1, 2), ("minecraft:totem_of_undying", 1, 1, 1)],
    4: [("minecraft:blaze_rod", 3, 2, 4), ("minecraft:quartz", 3, 8, 16), ("minecraft:glowstone_dust", 2, 6, 12),
        ("minecraft:magma_cream", 2, 2, 4), ("minecraft:nether_wart", 2, 4, 8), ("minecraft:ghast_tear", 1, 1, 2),
        ("mekanism:advanced_control_circuit", 2, 1, 2), ("minecraft:netherite_scrap", 1, 1, 1),
        ("minecraft:wither_skeleton_skull", 1, 1, 1)],
    5: [("ae2:certus_quartz_crystal", 3, 4, 8), ("ae2:fluix_crystal", 2, 2, 4), ("mysticalagriculture:inferium_ingot", 2, 2, 4),
        ("mysticalagriculture:prosperity_ingot", 2, 2, 4), ("mekanism:alloy_reinforced", 2, 2, 4), ("powah:dielectric_paste", 2, 4, 8),
        ("minecraft:breeze_rod", 2, 2, 4), ("minecraft:ender_eye", 2, 2, 4), ("minecraft:firework_rocket", 2, 8, 16),
        ("minecraft:shulker_shell", 1, 1, 2), ("minecraft:trial_key", 1, 1, 2), ("mekanism:elite_control_circuit", 1, 1, 1)],
    6: [("mekanism:ingot_lead", 3, 4, 8), ("mekanism:ingot_tin", 3, 4, 8), ("mekanism:ingot_bronze", 2, 2, 4),
        ("mekanism:raw_uranium", 2, 2, 6), ("mekanism:dust_sulfur", 2, 4, 8), ("mekanism:fluorite_gem", 2, 4, 8),
        ("mysticalagriculture:prudentium_essence", 3, 8, 16), ("mysticalagriculture:tertium_essence", 2, 4, 8),
        ("fluxnetworks:flux_dust", 2, 4, 8), ("mekanism:hdpe_sheet", 1, 2, 4), ("mekanism:ingot_refined_obsidian", 1, 1, 2),
        ("mekanism:alloy_atomic", 1, 1, 2)],
    7: [("mysticalagriculture:imperium_essence", 3, 6, 12), ("mysticalagriculture:supremium_essence", 1, 2, 4),
        ("storms:hailstone", 2, 4, 8), ("storms:bottled_rain", 2, 2, 4), ("storms:charged_ender_pearl", 1, 1, 2),
        ("storms:lightning_in_a_bottle", 1, 1, 1), ("mysticalagradditions:insanium_essence", 1, 1, 2)],
    8: [("stellaris:desh_ingot", 3, 2, 4), ("stellaris:titanium_ingot", 3, 3, 6), ("stellaris:silicon", 2, 4, 8),
        ("mekanism:pellet_polonium", 2, 1, 3), ("mekanism:teleportation_core", 1, 1, 1), ("mekanism:supercharged_coil", 1, 1, 1),
        ("stellaris:fuel_bucket", 1, 1, 1)],
    9: [("minecraft:echo_shard", 3, 2, 4), ("minecraft:sculk", 2, 16, 32), ("minecraft:golden_carrot", 2, 4, 8),
        ("minecraft:glow_ink_sac", 2, 2, 4), ("minecraft:tinted_glass", 1, 2, 4), ("mekanism:ingot_refined_glowstone", 2, 2, 4)],
    10: [("minecraft:echo_shard", 2, 4, 8), ("stellaris:desh_ingot", 2, 4, 8), ("mekanism:pellet_polonium", 2, 2, 4),
         ("mekanism:alloy_atomic", 2, 4, 8), ("minecraft:experience_bottle", 2, 16, 32), ("minecraft:nether_star", 1, 1, 1)],
}
CHAPTER_CHANCE = 0.5
# Things found in only one world, which no chest in any other gives (John's call). The chest modifier takes any it finds
# in a chest in another dimension out, like a later chapter's things, and makes each up with a roll from the player's
# chapter; in the chapter pools above, each has a condition that it's rolled only in a dimension it's at home in. An item
# is tied only if it's found nowhere else: Nether quartz, the Undergarden's metals, desh. Raw iron isn't (the Undergarden
# and the Moon have iron ore too), nor titanium (it's in the Overworld as well as on the Moon). The Overworld's are at
# home in the mining dimension too, which is its crust. Each list goes in the item tag eternalblade:from/<namespace>/<path>
# of every dimension it's at home in, and all of them in eternalblade:dimension_bound.
DIMENSION_BOUND = {
    ("minecraft:the_nether",): ["minecraft:" + i for i in (
        "blaze_rod", "quartz", "glowstone_dust", "glowstone", "magma_cream", "nether_wart", "ghast_tear", "netherite_scrap",
        "ancient_debris", "netherite_ingot", "netherite_upgrade_smithing_template", "wither_skeleton_skull",
        "crimson_fungus", "warped_fungus", "shroomlight", "gilded_blackstone", "soul_sand", "soul_soil")],
    ("minecraft:the_end",): ["minecraft:" + i for i in (
        "shulker_shell", "chorus_fruit", "popped_chorus_fruit", "chorus_flower", "elytra", "dragon_breath", "dragon_head")],
    ("undergarden:undergarden",): ["undergarden:" + i for i in (
        "cloggrum_ingot", "cloggrum_nugget", "raw_cloggrum", "raw_cloggrum_block", "froststeel_ingot", "froststeel_nugget",
        "raw_froststeel", "raw_froststeel_block", "utherium_crystal", "utheric_shard", "utheric_cluster", "regalium_crystal",
        "rogdorium", "rogdorium_nugget", "rogdorium_block", "forgotten_ingot", "forgotten_nugget", "underbeans",
        "roasted_underbeans", "blisterberry", "brute_tusk")],
    ("stellaris:moon",): ["stellaris:" + i for i in ("desh_ingot", "raw_desh", "raw_desh_block", "desh_block", "moon_berries")],
    ("minecraft:overworld", f"{NS}:mining"): ["minecraft:" + i for i in (
        "breeze_rod", "trial_key", "ominous_trial_key", "heavy_core", "echo_shard", "sculk", "sculk_catalyst", "sculk_sensor",
        "sculk_shrieker", "disc_fragment_5", "prismarine_crystals", "prismarine_shard", "heart_of_the_sea", "amethyst_shard")]
        + ["mekanism:" + i for i in ("raw_osmium", "raw_tin", "raw_lead", "raw_uranium", "fluorite_gem")],
}
HOMES = {item: homes for homes, items in DIMENSION_BOUND.items() for item in items}
assert len(HOMES) == sum(len(items) for items in DIMENSION_BOUND.values()), "an item is in two lists"
FROM_TAGS = {}
for homes, items in DIMENSION_BOUND.items():
    for home in homes:
        ns, path = home.split(":")
        FROM_TAGS.setdefault(f"from/{ns}/{path}", []).extend(items)
for tag, items in FROM_TAGS.items():
    write(f"data/{NS}/tags/item/{tag}.json", {"values": [i if i.startswith("minecraft:") else opt(i) for i in items]})
write(f"data/{NS}/tags/item/dimension_bound.json", {"values": [f"#{NS}:{tag}" for tag in FROM_TAGS]})
def at_home(entry):
    """A chapter pool's entry, rolled only in a dimension its item is at home in, if it's tied to one."""
    homes = HOMES.get(entry["name"])
    if homes:
        checks = [{"condition": "minecraft:location_check", "predicate": {"dimension": home}} for home in homes]
        entry["conditions"] = checks if len(checks) == 1 else [{"condition": "minecraft:any_of", "terms": checks}]
    return entry
for n, entries in CHAPTER_LOOT.items():
    write(f"data/{NS}/loot_table/chapter_loot/chapter_{n}.json", {"type": "minecraft:chest", "pools": [
        {"rolls": 1, "entries": [at_home(counted(i, w, lo, hi)) for i, w, lo, hi in entries]}], "random_sequence": f"{NS}:chapter_loot/chapter_{n}"})
write(f"data/{NS}/loot_modifiers/chapter_loot.json", {"type": f"{NS}:chapter_loot", "conditions": [], "chance": CHAPTER_CHANCE})
# The chests some of Halcyon's island ruins keep (halcyon/IslandFeature).
chest_table("halcyon_ruin", [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": [
    counted(f"{NS}:coin", 4, 3, 8), counted("minecraft:iron_ingot", 3, 2, 6), counted("minecraft:gold_ingot", 2, 1, 4),
    counted("minecraft:emerald", 2, 1, 3), counted("minecraft:lapis_lazuli", 2, 4, 10), counted("minecraft:amethyst_shard", 3, 2, 6),
    counted("minecraft:experience_bottle", 2, 1, 3), counted("minecraft:ender_pearl", 1, 1, 2)]}])
# Halcyon's towns: every storm cellar holds a copy of Ilse's Schematic, with a crew's storm supplies; the houses'
# barrels, what their people left behind.
# The survey camp's chest, in its tent (vault/SurveyCamp): Dov's Schematic, and what the surveyors left behind.
chest_table("survey_camp", [one(f"{NS}:schematic_lumen_lens"), {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 5}, "entries": [
    counted("minecraft:candle", 2, 2, 5), counted("minecraft:paper", 2, 3, 8), counted("minecraft:bread", 2, 2, 4),
    counted("minecraft:glow_berries", 1, 3, 8), counted("minecraft:soul_torch", 1, 4, 10), counted("minecraft:amethyst_shard", 1, 2, 6),
    counted(f"{NS}:coin", 2, 2, 5)]}])
chest_table("storm_cellar", [one(f"{NS}:schematic_stormeye"), {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 5}, "entries": [
    counted(f"{NS}:coin", 3, 3, 8), counted("minecraft:bread", 3, 2, 6), counted("minecraft:cooked_mutton", 2, 2, 5),
    counted("minecraft:torch", 2, 8, 16), counted("minecraft:candle", 1, 2, 4), counted("minecraft:iron_ingot", 2, 2, 5),
    counted("minecraft:spyglass", 1, 1, 1), counted("minecraft:lightning_rod", 1, 1, 2), counted("minecraft:experience_bottle", 1, 1, 3)]}])
chest_table("halcyon_house", [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": [
    counted(f"{NS}:coin", 2, 1, 4), counted("minecraft:wheat", 3, 3, 8), counted("minecraft:bread", 2, 1, 3),
    counted("minecraft:string", 2, 2, 6), counted("minecraft:leather", 2, 1, 4), counted("minecraft:iron_nugget", 2, 3, 9),
    counted("minecraft:paper", 2, 2, 6), counted("minecraft:book", 1, 1, 2), counted("minecraft:emerald", 1, 1, 2),
    counted("minecraft:flint", 1, 1, 4), counted("minecraft:candle", 1, 1, 3)]}])
# Ada's bench, in her workshop on the Moon: her Stabilizer plans, and what she left of her supplies.
chest_table("ada_workshop", [one(f"{NS}:stabilizer_plans"), {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 4}, "entries": [
    counted(f"{NS}:coin", 3, 5, 10), counted("stellaris:desh_ingot", 3, 2, 4), counted("mekanism:teleportation_core", 1, 1, 1),
    counted("mekanism:ultimate_control_circuit", 1, 1, 1), counted("mekanism:alloy_atomic", 2, 1, 2),
    counted("minecraft:experience_bottle", 2, 2, 4), counted("minecraft:golden_carrot", 2, 4, 8)]}])
# The lockers in Ada's bunker, below the workshop (vault/WorkshopVault): what she laid by for whoever came after her.
chest_table("ada_shelter", [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": [
    counted(f"{NS}:coin", 3, 2, 5), counted("minecraft:golden_carrot", 2, 3, 6), counted("minecraft:bread", 2, 2, 4),
    counted("minecraft:experience_bottle", 2, 2, 4), counted("minecraft:glowstone_dust", 1, 4, 8),
    counted("stellaris:desh_ingot", 1, 1, 2)]}])
# Oren Vask's lab holds the Leadheart Filter's Schematic; the bunk room's barrels, a crew's supplies.
chest_table("bunker_lab", [one(f"{NS}:schematic_leadheart"), {"rolls": {"type": "minecraft:uniform", "min": 2, "max": 3}, "entries": [
    counted("mekanism:alloy_infused", 3, 2, 6), counted("mekanism:ingot_lead", 3, 4, 8), counted("mekanism:basic_control_circuit", 2, 1, 3),
    counted("mekanism:yellow_cake_uranium", 1, 1, 3), counted("mekanism:hazmat_mask", 1, 1, 1), counted("mekanism:hazmat_gown", 1, 1, 1),
    counted("mekanism:hazmat_pants", 1, 1, 1), counted("mekanism:hazmat_boots", 1, 1, 1)]}])
chest_table("bunker_supplies", [{"rolls": {"type": "minecraft:uniform", "min": 3, "max": 5}, "entries": [
    counted("minecraft:bread", 3, 2, 6), counted("minecraft:cooked_beef", 2, 2, 5), counted("minecraft:iron_ingot", 2, 2, 6),
    counted("minecraft:redstone", 2, 4, 12), counted(f"{NS}:coin", 2, 2, 5), counted("minecraft:torch", 1, 8, 16),
    counted("minecraft:paper", 1, 2, 6)]}])

# The Outer Fold's ruins (tools/gen/outer_fold.py): core shards in the one chest at the heart of each, more in the bigger
# ruins; the larger ones have a second chest or two of supplies besides. Eight shards and an Eternium Ingot make a Core,
# so with the ruins as common as they are, a Core takes a player five or six of them.
def chance(p, *entries):
    return {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": p}], "entries": list(entries)}
def some(item, lo, hi):
    return {"rolls": 1, "entries": [counted(item, 1, lo, hi)]}
SHARD, INGOT, PEARL = f"{NS}:entropy_core_shard", f"{NS}:eternium_ingot", "storms:charged_ender_pearl"
PELLET, INSANIUM = "mekanism:pellet_antimatter", "mysticalagradditions:insanium_essence"
chest_table("outer_ruin_small", [chance(0.5, counted(SHARD, 1, 1, 1)), some(INGOT, 1, 2), some(PEARL, 2, 4)])
chest_table("outer_ruin_mid", [some(SHARD, 1, 2), some(INGOT, 2, 4), some(PELLET, 1, 3), some(INSANIUM, 2, 4)])
chest_table("outer_ruin_large", [some(SHARD, 3, 4), some(INGOT, 4, 8), some(PELLET, 3, 6), some(INSANIUM, 6, 12), some(PEARL, 4, 8),
                                 chance(0.25, counted(f"{NS}:arc_blade_unit", 1, 1, 1)), chance(0.1, counted(CORE, 1, 1, 1))])
chest_table("outer_ruin_stores", [some(INGOT, 1, 2), {"rolls": {"type": "minecraft:uniform", "min": 2, "max": 3}, "entries": [
    counted(PEARL, 3, 2, 4), counted("minecraft:nether_star", 1, 1, 1), counted("minecraft:netherite_ingot", 2, 1, 3),
    counted("minecraft:enchanted_golden_apple", 1, 1, 1), counted("minecraft:totem_of_undying", 2, 1, 1),
    counted("minecraft:experience_bottle", 3, 16, 32), counted("mekanism:pellet_polonium", 2, 4, 8)]}])

# --- Block tags
VAULT = [f"{NS}:meridian_stone", f"{NS}:meridian_bricks", f"{NS}:star_door", f"{NS}:reactor_core"] + [f"{NS}:vault_door_{i}" for i in range(1, 10)] \
    + [f"{NS}:waygate_frame", f"{NS}:waygate_socket", f"{NS}:waygate_portal", f"{NS}:maelstrom_hull", f"{NS}:maelstrom_heart", f"{NS}:heart_pedestal", f"{NS}:archive_lock", f"{NS}:meridian_hatch"] \
    + [f"{NS}:{b}" for b in ("fold_stone", "fold_bricks", "fold_brick_stairs", "fold_tiles", "fold_rift", "sealed_eternium_frame", "fold_portal", "stasis_field")]
METAL = [f"{NS}:eternium_block", f"{NS}:compressed_eternium_block", f"{NS}:nether_star_block", f"{NS}:compressed_nether_star_block"]
FORGE_BLOCKS = [f"{NS}:{b}" for b in ("eternal_forge", "relic_mount", "forge_casing", "forge_power_port", "forge_interface")]
GATE_BLOCKS = [f"{NS}:eternium_frame", f"{NS}:fold_gate_controller", f"{NS}:breach_stabilizer"]
write("data/minecraft/tags/block/mineable/pickaxe.json", {"values": METAL + FORGE_BLOCKS + GATE_BLOCKS
                                                          + [f"{NS}:mining_teleporter", f"{NS}:waygate_core", f"{NS}:uplink",
                                                             f"{NS}:eternium_furnace", f"{NS}:eternium_generator", f"{NS}:meridian_engine"]})
write("data/minecraft/tags/block/needs_diamond_tool.json", {"values": METAL + FORGE_BLOCKS + GATE_BLOCKS + [f"{NS}:uplink",
                                                                 f"{NS}:eternium_furnace", f"{NS}:eternium_generator", f"{NS}:meridian_engine"]})
write("data/minecraft/tags/block/beacon_base_blocks.json", {"values": METAL})
# Iron Vault's Pattern Provider puts each of a pattern's items in the slot it has in the pattern, for blocks with this tag:
# the Forge Interface's slots 0 to 8 are the Forge's grid in reading order.
write("data/ironvault/tags/block/keeps_pattern_layout.json", {"replace": False, "values": [f"{NS}:forge_interface"]})
# The Eternal Blade is a sword: enchanted as one, at a table or an anvil (Sharpness, Looting, Sweeping Edge and the rest),
# and it sweeps.
write("data/minecraft/tags/item/swords.json", {"values": [f"{NS}:eternal_blade"]})
# The Eternium tools are tools of their kinds (enchanted as them, at a table or an anvil); the Paxel is all three.
for kind, tools_of in [("pickaxes", ["eternium_pickaxe", "eternium_paxel"]), ("axes", ["eternium_axe", "eternium_paxel"]),
                       ("shovels", ["eternium_shovel", "eternium_paxel"])]:
    write(f"data/minecraft/tags/item/{kind}.json", {"values": [f"{NS}:{t}" for t in tools_of]})
write(f"data/{NS}/tags/item/eternium_tool_materials.json", {"values": [f"{NS}:eternium_ingot"]})
# The quest for a dragonsteel sword (quests.py) takes any of Ice and Fire's three, and the Eternium Pickaxe any of the
# three pickaxes.
write(f"data/{NS}/tags/item/dragonsteel_pickaxe.json", {"values": [{"id": f"iceandfire:dragonsteel_{kind}_pickaxe", "required": False}
                                                                   for kind in ("fire", "ice", "lightning")]})
write(f"data/{NS}/tags/item/dragonsteel_sword.json", {"values": [{"id": f"iceandfire:dragonsteel_{kind}_sword", "required": False}
                                                                 for kind in ("fire", "ice", "lightning")]})
# Entropy's constructs need no air and take no infection on the Moon, where the Breach brings them (Stellaris's tags).
CONSTRUCTS = [f"{NS}:{e}" for e in ("entropy_zombie", "entropy_skeleton", "entropy_blaze", "resonator", "entropy")]
for tag in ("no_oxygen_needed", "infection_immune"):
    write(f"data/stellaris/tags/entity_type/{tag}.json", {"replace": False, "values": CONSTRUCTS})
for t in ["wither_immune", "dragon_immune", "features_cannot_replace"]:
    write(f"data/minecraft/tags/block/{t}.json", {"values": VAULT})
# Blocks that share power across dimensions, which can't be set down in the Fold (fold/Fold): only the Uplink reaches in.
POWAH_TIERS = ["starter", "basic", "hardened", "blazing", "niotic", "spirited", "nitro"]
write(f"data/{NS}/tags/block/no_power_through_the_seal.json", {"values": [opt(b) for b in
      ["fluxnetworks:" + f for f in ("flux_plug", "flux_point", "flux_controller", "basic_flux_storage", "herculean_flux_storage", "gargantuan_flux_storage")]
      + ["mekanism:quantum_entangloporter"] + [f"powah:ender_{kind}_{t}" for kind in ("cell", "gate") for t in POWAH_TIERS]]})
write(f"data/{NS}/tags/block/vault_doors.json", {"values": [f"{NS}:vault_door_{i}" for i in range(1, 10)]})
for t in ["tornado_proof", "quake_proof"]:
    write(f"data/storms/tags/block/{t}.json", {"values": VAULT})
# The Eternal Crown is a MekaSuit helmet underneath (armor/EternalMekaSuit): Mekanism draws the MekaSuit's HUD (its
# compass and its modules' readings, the Space Module's air among them) only for helmets with this tag.
write("data/mekanism/tags/item/mekasuit_hud_renderer.json", {"replace": False, "values": [f"{NS}:eternal_crown"]})
write("data/c/tags/block/storage_blocks.json", {"values": METAL})
write("data/c/tags/item/storage_blocks.json", {"values": METAL})
write("data/c/tags/item/ingots.json", {"values": [f"{NS}:eternium_ingot"]})
write("data/c/tags/item/ingots/eternium.json", {"values": [f"{NS}:eternium_ingot"]})
write(f"data/{NS}/tags/item/relics.json", {"values": [f"{NS}:{r[1]}" for r in RELICS]})
write(f"data/{NS}/tags/item/schematics.json", {"values": [f"{NS}:{r[2]}" for r in RELICS]})
write(f"data/{NS}/tags/item/journals.json", {"values": [f"{NS}:journal_{i}" for i in range(1, 10)] + [f"{NS}:final_journal"]})
# Either colour of Shaken Sand, for chapter 6's quest: the Storm Core takes both.
write(f"data/{NS}/tags/item/shaken_sand.json", {"values": [opt("storms:shaken_sand"), opt("storms:shaken_red_sand")]})
# Any element's dragonsteel piece, for the Beyond the Sky armor quest
for slot in ("helmet", "chestplate", "leggings", "boots"):
    write(f"data/{NS}/tags/item/dragonsteel_{slot}.json",
          {"values": [opt(f"iceandfire:dragonsteel_{e}_{slot}") for e in ("fire", "ice", "lightning")]})
# --- Block loot: each drops itself, but a Mining Teleporter the mining dimension built for an arrival drops nothing.
def block_loot(block, conditions=()):
    write(f"data/{NS}/loot_table/blocks/{block}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
          "conditions": [{"condition": "minecraft:survives_explosion"}, *conditions],
          "entries": [{"type": "minecraft:item", "name": f"{NS}:{block}"}]}], "random_sequence": f"{NS}:blocks/{block}"})
for b in METAL:
    block_loot(b.split(":")[1])
block_loot("waygate_core")
block_loot("uplink")
block_loot("eternium_generator")
block_loot("meridian_engine")
block_loot("eternium_frame")
block_loot("breach_stabilizer")
block_loot("fold_gate_controller")
for b in FORGE_BLOCKS:
    block_loot(b.split(":")[1])
block_loot("mining_teleporter", [{"condition": "minecraft:block_state_property", "block": f"{NS}:mining_teleporter",
                                  "properties": {"natural": "false"}}])

# Entropy's creatures: stone doesn't drown, and the fliers and Entropy itself don't take falls. What they drop.
write("data/minecraft/tags/entity_type/can_breathe_under_water.json", {"values": [f"{NS}:{e}" for e in ENTROPY_MOBS]})
write("data/minecraft/tags/entity_type/fall_damage_immune.json", {"values": [f"{NS}:entropy_blaze", f"{NS}:resonator", f"{NS}:entropy"]})
write("data/c/tags/entity_type/bosses.json", {"values": [f"{NS}:entropy"]})
# Jonn's Trophies: Entropy's trophy comes once, from the first victory (FoldArena), not by chance at every fall; and
# drawn eight times smaller than Entropy, like the one the arena gives.
# (Without Jonn's Trophies its data maps don't exist, and these files are passed over.)
write("data/trophymanager/data_maps/entity_type/drop_rate_map.json", {"values": {f"{NS}:entropy": {"dropRate": 0.0}}})
write("data/trophymanager/data_maps/entity_type/properties_map.json",
      {"values": {f"{NS}:entropy": {"offset": 0.5, "rot": 0.0, "scale": 0.15}}})
def mob_loot(eid, item, most):
    write(f"data/{NS}/loot_table/entities/{eid}.json", {"type": "minecraft:entity", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
          "entries": [{"type": "minecraft:item", "name": item, "functions": [
              {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0.0, "max": float(most)}, "add": False},
              {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}]}]}], "random_sequence": f"{NS}:entities/{eid}"})
mob_loot("entropy_zombie", "minecraft:rotten_flesh", 2)
mob_loot("entropy_skeleton", "minecraft:bone", 2)
mob_loot("resonator", "minecraft:copper_ingot", 3)

# Structures the quests point at.
write(f"data/{NS}/tags/worldgen/structure/dragon_roosts.json",
      {"values": [opt(f"iceandfire:{k}_dragon_roost") for k in ("fire", "ice", "lightning")]})

# --- The mining dimension (world/MiningDimension in the mod): solid from bedrock to a grass surface at Y 200, with the
# ores of an overworld's underground and none of its caves, structures, lakes or trees. It sits at noon for good: no
# clock and no day timeline, so the sun stays overhead and the sky at full light (has_fixed_time would freeze the time
# too, but then the game treats the sky as never bright and solar panels stop). A mixin keeps the overworld's rain out.
write(f"data/{NS}/dimension_type/mining.json", {
    "ambient_light": 0.0,
    "attributes": {
        "minecraft:audio/ambient_sounds": {"mood": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave",
                                                     "tick_delay": 6000}},
        "minecraft:audio/background_music": {"creative": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.creative"},
                                             "default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.game"}},
        "minecraft:gameplay/bed_rule": {"can_set_spawn": "always", "can_sleep": "when_dark",
                                        "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
        "minecraft:gameplay/monsters_burn": True,
        "minecraft:visual/ambient_light_color": "#0a0a0a",
        "minecraft:visual/cloud_color": "#ccffffff",
        "minecraft:visual/cloud_height": 330.0,
        "minecraft:visual/fog_color": "#c0d8ff",
        "minecraft:visual/moon_angle": 180.0,
        "minecraft:visual/sky_color": "#78a7ff",
        "minecraft:visual/sun_angle": 0.0,
    },
    "coordinate_scale": 1.0,
    "has_ceiling": False,
    "has_ender_dragon_fight": False,
    "has_skylight": True,
    "height": 384,
    "infiniburn": "#minecraft:infiniburn_overworld",
    "logical_height": 384,
    "min_y": -64,
    "monster_spawn_block_light_limit": 0,
    "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7},
    "timelines": "#minecraft:universal",
})
write(f"data/{NS}/dimension/mining.json", {"type": f"{NS}:mining", "generator": {"type": "minecraft:flat", "settings": {
    "biome": f"{NS}:mining", "features": True, "lakes": False, "structure_overrides": [],
    "layers": [{"block": "minecraft:bedrock", "height": 1}, {"block": "minecraft:deepslate", "height": 63},
               {"block": "minecraft:stone", "height": 197}, {"block": "minecraft:dirt", "height": 3},
               {"block": "minecraft:grass_block", "height": 1}]}}})
ORES = ["ore_dirt", "ore_gravel", "ore_granite_upper", "ore_granite_lower", "ore_diorite_upper", "ore_diorite_lower",
        "ore_andesite_upper", "ore_andesite_lower", "ore_tuff", "ore_coal_upper", "ore_coal_lower", "ore_iron_upper",
        "ore_iron_middle", "ore_iron_small", "ore_gold", "ore_gold_lower", "ore_redstone", "ore_redstone_lower", "ore_diamond",
        "ore_diamond_medium", "ore_diamond_large", "ore_diamond_buried", "ore_lapis", "ore_lapis_buried", "ore_copper",
        "ore_emerald"]
steps = [[] for _ in range(11)]
steps[2] = ["minecraft:amethyst_geode"]
steps[6] = [f"minecraft:{o}" for o in ORES]
write(f"data/{NS}/worldgen/biome/mining.json", {
    "attributes": {"minecraft:visual/sky_color": "#78a7ff"},
    "carvers": [], "downfall": 0.4, "effects": {"water_color": "#3f76e4"}, "features": steps, "has_precipitation": False,
    "spawn_costs": {}, "temperature": 0.8,
    "spawners": {"ambient": [{"type": "minecraft:bat", "maxCount": 8, "minCount": 8, "weight": 10}], "axolotls": [], "creature": [],
                 "misc": [], "underground_water_creature": [], "water_ambient": [], "water_creature": [],
                 "monster": [{"type": f"minecraft:{m}", "maxCount": hi, "minCount": lo, "weight": w} for m, w, lo, hi in [
                     ("spider", 100, 4, 4), ("zombie", 95, 4, 4), ("zombie_villager", 5, 1, 1), ("skeleton", 100, 4, 4),
                     ("creeper", 100, 4, 4), ("slime", 100, 4, 4), ("enderman", 10, 1, 4), ("witch", 5, 1, 1)]]}})
# An overworld biome, so the mods' ores come too (Mekanism, Mystical Agriculture, Powah, Iron Vault, Stellaris,
# Chisel's marble and limestone, Ice and Fire's silver), and Ice and Fire's sapphire, which it keeps to snowy biomes.
write("data/minecraft/tags/worldgen/biome/is_overworld.json", {"values": [f"{NS}:mining"]})
write("data/iceandfire/tags/worldgen/biome/ore_gen/sapphire.json", {"values": [f"{NS}:mining"]})
# Being an overworld biome brings Integrated Dynamics' Menril trees too: keep the surface clear for building.
write(f"data/{NS}/neoforge/biome_modifier/mining_no_menril.json", {"neoforge:conditions": cond("integrateddynamics"),
      "type": "neoforge:remove_features", "biomes": f"{NS}:mining", "features": "integrateddynamics:tree_menril_general"})

# --- Halcyon (chapter 7): its terrain, sky and dimension (tools/gen/halcyon.py)
import halcyon
halcyon.write_world(write, NS)

# --- The Fold (the finale): a void five chunks across, its sky held at a violet night (tools/gen/fold.py)
import fold
fold.write_world(write, NS)

# --- The Outer Fold, past the arena's wall: islands, ruins and the ruins' blocks (tools/gen/outer_fold.py)
import outer_fold
outer_fold.write_world(write, NS, ROOT)

# --- Codex: one hidden advancement per square, and the Patchouli book they unlock
def adv(path, parent, item, criteria_item, hidden, title_key, desc_key, background=None):
    display = {"icon": {"id": item}, "title": {"translate": title_key}, "description": {"translate": desc_key},
               "frame": "task", "show_toast": False, "announce_to_chat": False, "hidden": hidden}
    if background: display["background"] = background
    a = {"criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": criteria_item}]}}},
         "display": display, "requirements": [["has_item"]]}
    if parent: a = {"parent": parent, **a}
    write(f"data/{NS}/advancement/{path}.json", a)
adv("codex/root", None, f"{NS}:journal_1", f"{NS}:journal_1", False, "advancements.eternalblade.codex.root.title",
    "advancements.eternalblade.codex.root.description", "minecraft:gui/advancements/backgrounds/stone")
prev = f"{NS}:codex/root"
for i in range(1, 10):
    # Each vault holds the next journal; the last one, the Archive's, holds the Forge plans.
    key = f"{NS}:journal_{i+1}" if i < 9 else f"{NS}:forge_plans"
    icon = BLEND[i-1][0] if BLEND[i-1][0].startswith("minecraft:") else f"{NS}:eternium_blend"
    adv(f"codex/square_{i}", prev, icon, key, True,
        f"advancements.eternalblade.codex.square_{i}.title", f"advancements.eternalblade.codex.square_{i}.description")
    prev = f"{NS}:codex/square_{i}"

write(f"data/{NS}/patchouli_books/codex/book.json", {
    "name": "The Meridian Codex",
    "landing_text": "The Meridian left nine pages of this book in nine vaults. Each one reveals a square of the recipe for $(l)Eternium$(), the only alloy Entropy can't unmake.$(br2)The recipe is shown nowhere else.",
    "subtitle": "Eternium, one square at a time",
    "i18n": False,
    "use_resource_pack": True,
    "show_progress": True,
    "model": "patchouli:book_purple",
    "book_texture": "patchouli:textures/gui/book_purple.png",
    "creative_tab": f"{NS}:main",
    "version": 1,
})
book = f"assets/{NS}/patchouli_books/codex/en_us"
write(f"{book}/categories/codex.json", {"name": "The Eternium Blend", "icon": f"{NS}:eternium_blend", "sortnum": 0,
                                        "description": "Each vault reveals one square of the Blend. Fill in all nine and the Eternal Forge can make Eternium."})
write(f"{book}/entries/intro.json", {"name": "Reading the Codex", "icon": f"{NS}:journal_1", "category": f"{NS}:codex", "sortnum": 0,
    "pages": [{"type": "patchouli:text", "text": "The Eternium Blend is a 3 by 3 crafting recipe, one component from every chapter, and its squares read like a page: top left to bottom right.$(br2)Each Meridian vault holds the next engineer's journal. Take it, and the Codex reveals one more square."},
              {"type": "patchouli:text", "text": "Every component is something a chapter teaches you to produce, so once you know the pattern the Blend can be automated.$(br2)The Eternal Forge turns one Blend and one Netherite Ingot into one Eternium Ingot."}]})
def square_pages(item, title, text):
    # Patchouli drops the whole book if one page names an item that doesn't exist, so a page showing a modded item
    # only builds when that mod is loaded; without it, the same text shows on a plain page.
    mod = item.split(":")[0]
    if mod == "minecraft":
        return [{"type": "patchouli:spotlight", "item": item, "title": title, "text": text}]
    return [{"type": "patchouli:spotlight", "item": item, "title": title, "text": text, "flag": f"mod:{mod}"},
            {"type": "patchouli:text", "title": title, "text": text, "flag": f"!mod:{mod}"}]

for i in range(9):
    item, name, where = BLEND[i]
    write(f"{book}/entries/square_{i+1}.json", {
        "name": f"The {ORDINALS[i].lower()} square", "icon": item, "category": f"{NS}:codex", "sortnum": i + 1,
        "advancement": f"{NS}:codex/square_{i+1}",
        "pages": square_pages(item, SQUARE_NAMES[i].capitalize(),
                              f"The {SQUARE_NAMES[i]} square of the Blend is $(l){name}$().$(br2){where}")})
rows = []
for r in range(3):
    rows.append(", ".join(BLEND[r*3+c][1] for c in range(3)))
write(f"{book}/entries/blend.json", {
    "name": "The whole Blend", "icon": f"{NS}:eternium_blend", "category": f"{NS}:codex", "sortnum": 10,
    "advancement": f"{NS}:codex/square_9",
    "pages": [{"type": "patchouli:text", "title": "Eternium Blend",
               "text": "Top row: " + rows[0] + ".$(br2)Middle row: " + rows[1] + ".$(br2)Bottom row: " + rows[2] + "."},
              {"type": "patchouli:spotlight", "item": f"{NS}:eternium_blend", "text": "Every square filled. The Eternal Forge does the rest."}]})

# --- Models and item definitions
TOOLS = ["eternium_pickaxe", "eternium_axe", "eternium_shovel", "eternium_paxel"]
def item_def(iid, model):
    write(f"assets/{NS}/items/{iid}.json", {"model": {"type": "minecraft:model", "model": model}})
def flat_item(iid, texture=None, parent="minecraft:item/generated"):
    write(f"assets/{NS}/models/item/{iid}.json", {"parent": parent, "textures": {"layer0": f"{NS}:item/{texture or iid}"}})
    item_def(iid, f"{NS}:item/{iid}")
for n, rid, sid, *_ in RELICS:
    flat_item(rid); flat_item(sid)
for i in range(1, 10):
    flat_item(f"journal_{i}", "journal_ada" if ENGINEERS[i-1] == "Ada Vane" else "journal")
flat_item("final_journal", "journal_ada")
flat_item("legend", "legend")
for eid in ENTROPY_MOBS:
    flat_item(f"{eid}_spawn_egg")
for iid in ["eternium_blend", "eternium_ingot", "relic_core", "fold_coordinates", "forge_plans", "stabilizer_plans", "entropys_core",
            "outer_fold_coordinates", "entropy_core_shard", "coin",
            "space_module", "advanced_space_module", "arc_blade_unit", "warden_tendril"] + list(LATER) + TOOLS:
    flat_item(iid, parent="minecraft:item/handheld" if iid in ["eternal_blade"] + TOOLS else "minecraft:item/generated")
# The Eternal Armor as worn: its textures are drawn in eternium_art.py (textures/entity/equipment/).
write(f"assets/{NS}/equipment/eternium.json", {"layers": {"humanoid": [{"texture": f"{NS}:eternium"}],
                                                          "humanoid_leggings": [{"texture": f"{NS}:eternium"}]}})
write(f"assets/{NS}/blockstates/mining_teleporter.json", {"variants": {f"natural={v}": {"model": f"{NS}:block/mining_teleporter"}
                                                                        for v in ("false", "true")}})
# A pad two pixels tall (teleporter_art.py): a base plate, the deck one pixel in from its edge, and the deck's glow.
TP_SIDE = lambda uv: {d: {"texture": "#side", "uv": uv} for d in ("north", "south", "west", "east")}
write(f"assets/{NS}/models/block/mining_teleporter.json", {"parent": "minecraft:block/thin_block", "textures": {
      "particle": f"{NS}:block/mining_teleporter_top", "top": f"{NS}:block/mining_teleporter_top",
      "side": f"{NS}:block/mining_teleporter_side", "bottom": f"{NS}:block/mining_teleporter_bottom",
      "glow": f"{NS}:block/mining_teleporter_glow"}, "elements": [
    {"from": [0, 0, 0], "to": [16, 1, 16], "faces": {"down": {"texture": "#bottom", "cullface": "down"},
                                                     "up": {"texture": "#top"}, **TP_SIDE([0, 15, 16, 16])}},
    {"from": [1, 1, 1], "to": [15, 2, 15], "faces": {"up": {"texture": "#top", "uv": [1, 1, 15, 15]}, **TP_SIDE([1, 14, 15, 15])}},
    {"from": [1, 1, 1], "to": [15, 2, 15], "light_emission": 15, "shade": False,
     "faces": {"up": {"texture": "#glow", "uv": [1, 1, 15, 15]}}}]})
item_def("mining_teleporter", f"{NS}:block/mining_teleporter")
for b in ["meridian_stone", "meridian_bricks", "eternium_block", "compressed_eternium_block", "nether_star_block", "compressed_nether_star_block"]:
    write(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": {"model": f"{NS}:block/{b}"}}})
    write(f"assets/{NS}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{b}"}})
    item_def(b, f"{NS}:block/{b}")
# Vault doors: one set of door models, shared by all nine.
for part in ["bottom_left", "bottom_left_open", "bottom_right", "bottom_right_open", "top_left", "top_left_open", "top_right", "top_right_open"]:
    write(f"assets/{NS}/models/block/vault_door_{part}.json", {"parent": f"minecraft:block/door_{part}",
          "textures": {"bottom": f"{NS}:block/vault_door_bottom", "top": f"{NS}:block/vault_door_top"}})
vanilla = json.load(open(os.path.join(os.path.dirname(__file__), "iron_door_blockstate.json")))
for k, v in vanilla["variants"].items():
    v["model"] = v["model"].replace("minecraft:block/iron_door_", f"{NS}:block/vault_door_")
write(f"assets/{NS}/models/item/vault_door.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/vault_door"}})
for i in range(1, 10):
    write(f"assets/{NS}/blockstates/vault_door_{i}.json", vanilla)
    item_def(f"vault_door_{i}", f"{NS}:item/vault_door")
# The bunker's sealed door, on the same door models, and its reactor core.
for part in ["bottom_left", "bottom_left_open", "bottom_right", "bottom_right_open", "top_left", "top_left_open", "top_right", "top_right_open"]:
    write(f"assets/{NS}/models/block/star_door_{part}.json", {"parent": f"minecraft:block/door_{part}",
          "textures": {"bottom": f"{NS}:block/star_door_bottom", "top": f"{NS}:block/star_door_top"}})
star = json.loads(json.dumps(vanilla).replace(f"{NS}:block/vault_door_", f"{NS}:block/star_door_"))
write(f"assets/{NS}/blockstates/star_door.json", star)
flat_item("star_door")
# Ada's bunker hatch: a trapdoor (vanilla's iron trapdoor's shapes), sealed or not alike.
for part in ["bottom", "top", "open"]:
    write(f"assets/{NS}/models/block/meridian_hatch_{part}.json", {"parent": f"minecraft:block/template_trapdoor_{part}",
          "textures": {"texture": f"{NS}:block/meridian_hatch"}})
HATCH_TURN = {"north": 0, "east": 90, "south": 180, "west": 270}
write(f"assets/{NS}/blockstates/meridian_hatch.json", {"variants": {
    f"facing={f},half={h},open={o}": ({"model": f"{NS}:block/meridian_hatch_open", "y": turn} if o == "true" and turn
                                      else {"model": f"{NS}:block/meridian_hatch_{'open' if o == 'true' else h}"})
    for f, turn in HATCH_TURN.items() for h in ("bottom", "top") for o in ("false", "true")}})
item_def("meridian_hatch", f"{NS}:block/meridian_hatch_bottom")
write(f"assets/{NS}/blockstates/reactor_core.json", {"variants": {"": {"model": f"{NS}:block/reactor_core"}}})
write(f"assets/{NS}/models/block/reactor_core.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/reactor_core"}})
item_def("reactor_core", f"{NS}:block/reactor_core")
# The Waygate: the ring, the socket its core sits on (a pedestal, turned to face through the ring), the core (a violet
# crystal in a cradle, which sits on the socket's seat), and the light in the ring, a thin pane like a Nether portal's
# (translucent because its texture is), turned for the Z axis. The block shapes in WaygateSocketBlock and
# WaygateCoreBlock follow these models.
def box(lo, hi, textures, uvs=None, **extra):
    """An element from lo to hi; textures maps each face to a texture, and a face's uv defaults to the box's own extent."""
    (x1, y1, z1), (x2, y2, z2) = lo, hi
    own = {"down": [x1, z1, x2, z2], "up": [x1, z1, x2, z2], "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1],
           "south": [x1, 16 - y2, x2, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1], "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1]}
    faces = {d: {"uv": (uvs or {}).get(d, own[d]), "texture": t, **({"cullface": "down"} if d == "down" and y1 == 0 else {})}
             for d, t in textures.items()}
    return {"from": list(lo), "to": list(hi), "faces": faces, **extra}
ALL6 = ("down", "up", "north", "south", "west", "east")
SIDES4 = ("north", "south", "west", "east")
write(f"assets/{NS}/blockstates/waygate_frame.json", {"variants": {"": {"model": f"{NS}:block/waygate_frame"}}})
write(f"assets/{NS}/models/block/waygate_frame.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/waygate_frame"}})
item_def("waygate_frame", f"{NS}:block/waygate_frame")
write(f"assets/{NS}/models/block/waygate_socket.json", {"parent": "minecraft:block/block", "textures": {
      "particle": f"{NS}:block/waygate_socket_side", "top": f"{NS}:block/waygate_socket_top",
      "side": f"{NS}:block/waygate_socket_side", "bricks": f"{NS}:block/meridian_bricks"}, "elements": [
    # A plinth, a column whose violet seam runs round its top, and a wide seat with the core's recess in it.
    box((1, 0, 1), (15, 3, 15), {"down": "#bricks", "up": "#bricks", **{d: "#side" for d in SIDES4}},
        {d: [1, 13, 15, 16] for d in SIDES4}),
    box((4, 3, 4), (12, 12, 12), {d: "#side" for d in SIDES4}, {d: [4, 3, 12, 12] for d in SIDES4}),
    box((2, 12, 2), (14, 16, 14), {"down": "#side", "up": "#top", **{d: "#side" for d in SIDES4}},
        {"up": [2, 2, 14, 14], "down": [2, 2, 14, 14], **{d: [2, 0, 14, 4] for d in SIDES4}})]})
write(f"assets/{NS}/blockstates/waygate_core.json", {"variants": {"": {"model": f"{NS}:block/waygate_core"}}})
crystal_spin = {"origin": [8, 6, 8], "axis": "y", "angle": 45}
write(f"assets/{NS}/models/block/waygate_core.json", {"parent": "minecraft:block/block", "textures": {
      "particle": f"{NS}:block/waygate_core", "frame": f"{NS}:block/waygate_frame", "crystal": f"{NS}:block/waygate_core_crystal"},
      "elements": [
    # The cradle, its violet seam round the rim, and four prongs holding the crystal; the crystal and its tip glow.
    box((3, 0, 3), (13, 2, 13), {d: "#frame" for d in ALL6}, {d: [3, 7, 13, 9] for d in SIDES4}),
    *[box((x, 2, z), (x + 2, 8, z + 2), {d: "#frame" for d in ("up", *SIDES4)}) for x in (3, 11) for z in (3, 11)],
    box((5.5, 2, 5.5), (10.5, 11, 10.5), {d: "#crystal" for d in ("up", *SIDES4)},
        {"up": [5.5, 5.5, 10.5, 10.5], **{d: [5.5, 4, 10.5, 13] for d in SIDES4}},
        rotation=crystal_spin, light_emission=12, shade=False),
    box((6.5, 11, 6.5), (9.5, 13, 9.5), {d: "#crystal" for d in ("up", *SIDES4)},
        {"up": [6.5, 6.5, 9.5, 9.5], **{d: [6.5, 1, 9.5, 3] for d in SIDES4}},
        rotation=crystal_spin, light_emission=12, shade=False)]})
item_def("waygate_core", f"{NS}:block/waygate_core")
write(f"assets/{NS}/blockstates/waygate_socket.json", {"variants": {f"facing={d}": {"model": f"{NS}:block/waygate_socket", **({"y": r} if r else {})}
                                                                     for d, r in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
item_def("waygate_socket", f"{NS}:block/waygate_socket")
pane = {"from": [0, 0, 6], "to": [16, 16, 10], "faces": {
    "north": {"uv": [0, 0, 16, 16], "texture": "#portal"}, "south": {"uv": [0, 0, 16, 16], "texture": "#portal"}}}
write(f"assets/{NS}/models/block/waygate_portal.json", {"ambientocclusion": False,
      "textures": {"particle": f"{NS}:block/waygate_portal", "portal": f"{NS}:block/waygate_portal"}, "elements": [pane]})
# The Maelstrom's hull: dark plates, and over them its cracks, glowing (a second, emissive layer of the same cube).
# The heart glows through its plates the same way.
SIDES = ("down", "up", "north", "south", "west", "east")
def glowing_cube(name, base, glow, item=True, lit=0):
    """A cube with a second layer drawn over it at full brightness; {@code lit} is the least light the first is drawn with."""
    write(f"assets/{NS}/models/block/{name}.json", {"parent": "minecraft:block/block",
          "textures": {"particle": f"{NS}:block/{base}", "base": f"{NS}:block/{base}", "glow": f"{NS}:block/{glow}"},
          "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], **({"light_emission": lit} if lit else {}),
                        "faces": {d: {"texture": "#base", "cullface": d} for d in SIDES}},
                       {"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False,
                        "faces": {d: {"texture": "#glow", "cullface": d} for d in SIDES}}]})
    write(f"assets/{NS}/blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
    if item: item_def(name, f"{NS}:block/{name}")
glowing_cube("maelstrom_hull", "maelstrom_hull", "maelstrom_hull_cracks")
# The Eternal Forge's parts: a casing cube with one face of its own (north, turned by the blockstate to the way the part
# faces; the Forge Interface's is its top). On a whole Forge (formed=true) each part's glow layer (forge_art.py) is drawn over
# it at full brightness, the way the Maelstrom's hull glows. Items show the lit model.
def forge_part(name, face, powered=False):
    for formed in (False, True):
        def faces(glow):
            suffix = "_glow" if glow else ""
            return {d: {"texture": ("#own" if d == face else "#casing") + suffix, "cullface": d} for d in SIDES}
        textures = {"particle": f"{NS}:block/forge_casing", "casing": f"{NS}:block/forge_casing",
                    "casing_glow": f"{NS}:block/forge_casing_glow"}
        if face: textures.update({"own": f"{NS}:block/{name}", "own_glow": f"{NS}:block/{name}_glow"})
        elements = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces(False)}]
        if formed:
            elements.append({"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False, "faces": faces(True)})
        write(f"assets/{NS}/models/block/{name}{'_formed' if formed else ''}.json",
              {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
    model = lambda formed: f"{NS}:block/{name}{'_formed' if formed == 'true' else ''}"
    if face is None:
        variants = {f"formed={f}": {"model": model(f)} for f in ("false", "true")}
    else:
        turn = [("north", 0), ("east", 90), ("south", 180), ("west", 270)]
        variants = {f"facing={d},formed={f}": {"model": model(f), **({"y": r} if r and face == "north" else {})}
                    for d, r in turn for f in ("false", "true")}
        if powered:  # the Forge Interface's redstone input: the same look either way
            variants = {f"{k},powered={p}": v for k, v in variants.items() for p in ("false", "true")}
    write(f"assets/{NS}/blockstates/{name}.json", {"variants": variants})
    item_def(name, f"{NS}:block/{name}_formed")
for name, face in [("forge_casing", None), ("relic_mount", "north"), ("forge_power_port", "north"), ("forge_interface", "up"),
                   ("eternal_forge", "north")]:
    forge_part(name, face, powered=name == "forge_interface")
# The Uplink: the Forge's plate on its sides (a mast sending out arcs) and top (a dish), its arcs and dish glowing
# (forge_art.py), a plain casing underneath.
write(f"assets/{NS}/models/block/uplink.json", {"parent": "minecraft:block/block", "textures": {
      "particle": f"{NS}:block/uplink_side", "side": f"{NS}:block/uplink_side", "top": f"{NS}:block/uplink_top",
      "bottom": f"{NS}:block/forge_casing", "side_glow": f"{NS}:block/uplink_side_glow", "top_glow": f"{NS}:block/uplink_top_glow"},
      "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
          d: {"texture": "#top" if d == "up" else "#bottom" if d == "down" else "#side", "cullface": d} for d in SIDES}},
                   {"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False, "faces": {
          d: {"texture": "#top_glow" if d == "up" else "#side_glow", "cullface": d} for d in SIDES if d != "down"}}]})
write(f"assets/{NS}/blockstates/uplink.json", {"variants": {"": {"model": f"{NS}:block/uplink"}}})
item_def("uplink", f"{NS}:block/uplink")
# The Eternium Generator and the Meridian Engine, made as the Uplink is: their plate on the sides and top, its violet (the
# Engine's crimson and gold) glowing (forge_art.py), a plain casing underneath.
for name in ("eternium_generator", "meridian_engine"):
    write(f"assets/{NS}/models/block/{name}.json", {"parent": "minecraft:block/block", "textures": {
          "particle": f"{NS}:block/{name}_side", "side": f"{NS}:block/{name}_side", "top": f"{NS}:block/{name}_top",
          "bottom": f"{NS}:block/forge_casing", "side_glow": f"{NS}:block/{name}_side_glow", "top_glow": f"{NS}:block/{name}_top_glow"},
          "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
              d: {"texture": "#top" if d == "up" else "#bottom" if d == "down" else "#side", "cullface": d} for d in SIDES}},
                       {"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False, "faces": {
              d: {"texture": "#top_glow" if d == "up" else "#side_glow", "cullface": d} for d in SIDES if d != "down"}}]})
    write(f"assets/{NS}/blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
    item_def(name, f"{NS}:block/{name}")
# The heart has no block item: torn out, it's the Heart of the Engine, drawn as the block.
glowing_cube("maelstrom_heart", "maelstrom_hull", "maelstrom_heart_glow", item=False)
item_def("engine_heart", f"{NS}:block/maelstrom_heart")
# The heart's pedestal outside Ilse's vault, in her tuff and copper: a plinth, a copper column and a seat; set on it, the
# heart, a small cube turned corner-on, glowing. The shapes in HeartPedestalBlock follow these models.
pedestal = {"particle": "minecraft:block/polished_tuff", "tuff": "minecraft:block/polished_tuff",
            "copper": "minecraft:block/weathered_cut_copper", "seat": "minecraft:block/chiseled_tuff_top"}
pedestal_parts = [
    box((1, 0, 1), (15, 2, 15), {d: "#tuff" for d in ALL6}),
    box((4, 2, 4), (12, 8, 12), {d: "#copper" for d in SIDES4}),
    box((2, 8, 2), (14, 10, 14), {"down": "#tuff", "up": "#seat", **{d: "#tuff" for d in SIDES4}},
        {"up": [2, 2, 14, 14], "down": [2, 2, 14, 14], **{d: [2, 6, 14, 8] for d in SIDES4}})]
write(f"assets/{NS}/models/block/heart_pedestal.json", {"parent": "minecraft:block/block", "textures": pedestal, "elements": pedestal_parts})
heart_spin = {"origin": [8, 13, 8], "axis": "y", "angle": 45}
whole = {d: [0, 0, 16, 16] for d in ALL6}
write(f"assets/{NS}/models/block/heart_pedestal_filled.json", {"parent": "minecraft:block/block", "textures": {
      **pedestal, "base": f"{NS}:block/maelstrom_hull", "glow": f"{NS}:block/maelstrom_heart_glow"}, "elements": pedestal_parts + [
    box((5, 10, 5), (11, 16, 11), {d: "#base" for d in ALL6}, whole, rotation=heart_spin),
    box((5, 10, 5), (11, 16, 11), {d: "#glow" for d in ALL6}, whole, rotation=heart_spin, light_emission=15, shade=False)]})
write(f"assets/{NS}/blockstates/heart_pedestal.json", {"variants": {"heart=false": {"model": f"{NS}:block/heart_pedestal"},
                                                                     "heart=true": {"model": f"{NS}:block/heart_pedestal_filled"}}})
item_def("heart_pedestal", f"{NS}:block/heart_pedestal")
# Dov's sculk lock before the Archive's vault door, built like Ilse's pedestal in deepslate and sculk; set in it, the
# Warden's tendril stands up off the seat, a cross of the sculk sensor's own tendrils. ArchiveLockBlock's shapes follow.
lock_tex = {"particle": "minecraft:block/polished_deepslate", "tuff": "minecraft:block/polished_deepslate",
            "copper": "minecraft:block/sculk", "seat": "minecraft:block/sculk_sensor_top"}
write(f"assets/{NS}/models/block/archive_lock.json", {"parent": "minecraft:block/block", "textures": lock_tex, "elements": pedestal_parts})
tendril = {"north": [0, 8, 16, 16], "south": [0, 8, 16, 16]}
write(f"assets/{NS}/models/block/archive_lock_filled.json", {"parent": "minecraft:block/block", "textures": {
      **lock_tex, "tendril": "minecraft:block/sculk_sensor_tendril_active"}, "elements": pedestal_parts + [
    box((3, 10, 8), (13, 15, 8), {"north": "#tendril", "south": "#tendril"}, tendril, light_emission=10, shade=False),
    box((8, 10, 3), (8, 15, 13), {"east": "#tendril", "west": "#tendril"}, {"east": [0, 8, 16, 16], "west": [0, 8, 16, 16]},
        light_emission=10, shade=False)]})
write(f"assets/{NS}/blockstates/archive_lock.json", {"variants": {"tendril=false": {"model": f"{NS}:block/archive_lock"},
                                                                   "tendril=true": {"model": f"{NS}:block/archive_lock_filled"}}})
item_def("archive_lock", f"{NS}:block/archive_lock")
write(f"assets/{NS}/blockstates/waygate_portal.json", {"variants": {"axis=x": {"model": f"{NS}:block/waygate_portal"},
                                                                     "axis=z": {"model": f"{NS}:block/waygate_portal", "y": 90}}})
# The Fold's stone: dark, its cracks (a second, glowing layer) violet; the rift's seam glows the same way. Ada's lock
# is Eternium, and its field the Waygate's light; the stasis field is see-through light, a pane of it filling each face.
glowing_cube("fold_stone", "fold_stone", "fold_stone_glow")
glowing_cube("fold_bricks", "fold_bricks", "fold_bricks_glow")
glowing_cube("fold_rift", "fold_rift", "fold_rift_glow")
TILES_LIT = 11  # enough that their own color shows; the light they give the room is less (ModBlocks.FOLD_TILES)
glowing_cube("fold_tiles", "fold_tiles", "fold_tiles_glow", lit=TILES_LIT)
# The bricks' stairs: the game's three stair shapes, each drawn twice, the second time with the light in the joints.
STAIR_BOXES = {"stairs": [((8, 8, 0), (16, 16, 16))], "inner_stairs": [((8, 8, 0), (16, 16, 16)), ((0, 8, 8), (8, 16, 16))],
               "outer_stairs": [((8, 8, 8), (16, 16, 16))]}
def stair_model(shape):
    def part(low, high, texture, **more):
        (x0, y0, z0), (x1, y1, z1) = low, high
        uv = {"down": [x0, 16 - z1, x1, 16 - z0], "up": [x0, z0, x1, z1], "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0],
              "south": [x0, 16 - y1, x1, 16 - y0], "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}
        edge = {"down": y0 == 0, "up": y1 == 16, "north": z0 == 0, "south": z1 == 16, "west": x0 == 0, "east": x1 == 16}
        return {"from": list(low), "to": list(high), **more, "faces": {
            d: {"uv": uv[d], "texture": texture, **({"cullface": d} if edge[d] else {})} for d in SIDES if (d != "down" or y0 == 0) and (d != "east" or y0 == 0 or x1 == 16)}}
    boxes = [((0, 0, 0), (16, 8, 16))] + STAIR_BOXES[shape]
    return {"parent": f"minecraft:block/{shape}", "textures": {
        "particle": f"{NS}:block/fold_bricks", "base": f"{NS}:block/fold_bricks", "glow": f"{NS}:block/fold_bricks_glow"},
        "elements": [part(*b, "#base") for b in boxes] + [part(*b, "#glow", light_emission=15, shade=False) for b in boxes]}
for shape, suffix in (("stairs", ""), ("inner_stairs", "_inner"), ("outer_stairs", "_outer")):
    write(f"assets/{NS}/models/block/fold_brick_stairs{suffix}.json", stair_model(shape))
def stair_variant(facing, half, shape):
    """The model's turn for a stair, as the game's own stairs' blockstates have it: drawn climbing east, its corner to the right."""
    y = ("east", "south", "west", "north").index(facing) * 90
    if half == "bottom":
        y += 270 if shape.endswith("left") else 0
    else:
        y += 90 if shape.endswith("right") else 0
    kind = shape.split("_")[0]
    out = {"model": f"{NS}:block/fold_brick_stairs" + ("" if kind == "straight" else f"_{kind}")}
    if half == "top": out["x"] = 180
    if y % 360: out["y"] = y % 360
    if len(out) > 1: out["uvlock"] = True
    return out
write(f"assets/{NS}/blockstates/fold_brick_stairs.json", {"variants": {
    f"facing={f},half={h},shape={s}": stair_variant(f, h, s) for f in ("east", "north", "south", "west") for h in ("bottom", "top")
    for s in ("inner_left", "inner_right", "outer_left", "outer_right", "straight")}})
item_def("fold_brick_stairs", f"{NS}:block/fold_brick_stairs")
# The stone and the rift are turned at random, block by block, so a floor of them doesn't repeat in rows.
for b in ("fold_stone", "fold_rift"):
    write(f"assets/{NS}/blockstates/{b}.json", {"variants": {"": [{"model": f"{NS}:block/{b}", **({"x": x} if x else {}), **({"y": y} if y else {})}
                                                                   for x in (0, 180) for y in (0, 90, 180, 270)]}})
write(f"assets/{NS}/blockstates/sealed_eternium_frame.json", {"variants": {"": {"model": f"{NS}:block/sealed_eternium_frame"}}})
write(f"assets/{NS}/models/block/sealed_eternium_frame.json", {"parent": "minecraft:block/cube_all",
      "textures": {"all": f"{NS}:block/sealed_eternium_frame"}})
item_def("sealed_eternium_frame", f"{NS}:block/sealed_eternium_frame")
# The Breach Stabilizer: the casing's bottom, its sides and top, and their glow while its crack is open.
def stabilizer_model(name, lit):
    textures = {"particle": f"{NS}:block/breach_stabilizer_side", "side": f"{NS}:block/breach_stabilizer_side",
                "top": f"{NS}:block/breach_stabilizer_top", "bottom": f"{NS}:block/forge_casing"}
    elements = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        d: {"texture": "#top" if d == "up" else "#bottom" if d == "down" else "#side", "cullface": d} for d in SIDES}}]
    if lit:
        textures.update({"side_glow": f"{NS}:block/breach_stabilizer_side_glow", "top_glow": f"{NS}:block/breach_stabilizer_top_glow"})
        elements.append({"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False, "faces": {
            d: {"texture": "#top_glow" if d == "up" else "#side_glow", "cullface": d} for d in SIDES if d != "down"}})
    write(f"assets/{NS}/models/block/{name}.json", {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
stabilizer_model("breach_stabilizer", False)
stabilizer_model("breach_stabilizer_active", True)
write(f"assets/{NS}/blockstates/breach_stabilizer.json", {"variants": {
      "active=false": {"model": f"{NS}:block/breach_stabilizer"}, "active=true": {"model": f"{NS}:block/breach_stabilizer_active"}}})
item_def("breach_stabilizer", f"{NS}:block/breach_stabilizer")
# The Fold Gate: the frame, and the controller, whose seam and lens light while the Gate is open.
write(f"assets/{NS}/blockstates/eternium_frame.json", {"variants": {"": {"model": f"{NS}:block/eternium_frame"}}})
write(f"assets/{NS}/models/block/eternium_frame.json", {"parent": "minecraft:block/cube_all",
      "textures": {"all": f"{NS}:block/eternium_frame"}})
item_def("eternium_frame", f"{NS}:block/eternium_frame")
write(f"assets/{NS}/models/block/fold_gate_controller.json", {"parent": "minecraft:block/cube_all",
      "textures": {"all": f"{NS}:block/fold_gate_controller"}})
write(f"assets/{NS}/models/block/fold_gate_controller_open.json", {"parent": "minecraft:block/block",
      "textures": {"particle": f"{NS}:block/fold_gate_controller", "base": f"{NS}:block/fold_gate_controller",
                   "glow": f"{NS}:block/fold_gate_controller_glow"},
      "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {d: {"texture": "#base", "cullface": d} for d in SIDES}},
                   {"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": 15, "shade": False,
                    "faces": {d: {"texture": "#glow", "cullface": d} for d in SIDES}}]})
write(f"assets/{NS}/blockstates/fold_gate_controller.json", {"variants": {
      "open=false": {"model": f"{NS}:block/fold_gate_controller"}, "open=true": {"model": f"{NS}:block/fold_gate_controller_open"}}})
item_def("fold_gate_controller", f"{NS}:block/fold_gate_controller")
write(f"assets/{NS}/blockstates/fold_portal.json", {"variants": {"axis=x": {"model": f"{NS}:block/waygate_portal"},
                                                                  "axis=z": {"model": f"{NS}:block/waygate_portal", "y": 90}}})
write(f"assets/{NS}/blockstates/stasis_field.json", {"variants": {"": {"model": f"{NS}:block/stasis_field"}}})
write(f"assets/{NS}/models/block/stasis_field.json", {"parent": "minecraft:block/cube_all", "ambientocclusion": False,
      "textures": {"all": f"{NS}:block/stasis_field"}})
item_def("stasis_field", f"{NS}:block/stasis_field")
print("lang entries:", len(lang))
