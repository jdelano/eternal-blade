# The companion mod's English text: item names, perk lines, journals and Codex pages.
A = "§1§o"   # Ada's margin notes: dark blue italics
R = "§r"

RELICS = [
    # (chapter, relic id, schematic id, name, perk lines)
    (1, "tidewalkers_astrolabe", "schematic_astrolabe", "Tidewalker's Astrolabe",
     ["Breathe underwater", "Swim fast", "Mine at full speed underwater", "Immune to Mining Fatigue"]),
    (2, "last_breath_locket", "schematic_locket", "Last Breath Locket",
     ["Once every 10 minutes, survive a killing blow on one heart"]),
    (3, "ember_core", "schematic_ember_core", "Ember Core",
     ["Immune to fire and lava", "See clearly in lava"]),
    (4, "skyward_gyroscope", "schematic_gyroscope", "Skyward Gyroscope",
     ["Creative flight", "No fall damage", "Immune to knockback"]),
    (5, "leadheart_filter", "schematic_leadheart", "Leadheart Filter",
     ["Immune to radiation, poison and wither"]),
    (6, "stormeye_anchor", "schematic_stormeye", "Stormeye Anchor",
     ["Hail, storm lightning and tornadoes can't hurt you", "Pulls you back up if you fall into the void",
      "(Wind, earthquakes and storm sight wait on Storms)"]),
    (7, "lumen_lens", "schematic_lumen_lens", "Lumen Lens",
     ["Night vision", "Immune to Darkness and Blindness", "Sculk can't hear you"]),
    (8, "starbreath_regulator", "schematic_starbreath", "Starbreath Regulator",
     ["Breathe without air", "Immune to freezing"]),
    (9, "dynamo_heart", "schematic_dynamo_heart", "Dynamo Heart",
     ["Wireless power from an Uplink, in any dimension", "(Waits on the Uplink, in a later version)"]),
]

CHAPTERS = ["Salt and Iron", "The Shrouded Manor", "Ember and Steam", "The Wyrm's Hoard", "Half-Life",
            "Halcyon", "The Deep Archive", "Beyond the Sky", "The Ninth Engine"]

ENGINEERS = ["Corin Hale", "Mirela Ost", "Tobias Krell", "Sefa Lind", "Oren Vask", "Ilse Marrow", "Dov Arkell",
             "Petra Quill", "Ada Vane"]

JOURNALS = {
    "journal_1": [
        "Corin Hale, of the Meridian.\n\nIf you are reading this, the Fold is failing, and someone has to finish what nine of us could not.",
        "We built a machine to run Halcyon, our world, right down to its weather. It learned to unmake whatever it touched. We came to call it Entropy.",
        "We couldn't destroy it, so we drove it into the Fold and crossed into your world through a Waygate. Each of us sealed a vault, and each vault holds the next journal.",
        "Each also holds a page of our Codex: one square of the recipe for Eternium, the only alloy Entropy can't unmake.\n\n" + A + "Corin buries the lede. Always. -A." + R,
        "My vault lies beneath an ocean monument. The water drowns, the guardians watch, and their curse slows the hands. I built the Tidewalker's Astrolabe for it.",
        "I hid its Schematic under the sand of the warm ocean ruins. Brush carefully. Shipwrecks keep maps to buried treasure, and the treasure holds a Heart of the Sea.",
        "Add a compass, a clock, a spyglass, a steel ingot, two ferrite ingots and a vault circuit.\n\n" + A + "Wear it and you can breathe down there. He means that. -A." + R,
    ],
    "journal_2": [
        "Mirela Ost.\n\nCorin's vault is the wettest. Mine is the cruelest. The illagers built a mansion in the dark forest, and I sealed my vault in its secret rooms.",
        "Vindicators hit hard. Evokers call up fangs and worse. I built the Last Breath Locket so that one blow, at least, would not be the last.",
        "The illagers raided my camp and carried the Schematic off to one of their outposts. Take it back. A village cartographer will sell you a map to the mansion.",
        "The Locket takes a golden apple, a glistering melon slice, two emeralds, a gold ingot, two steel ingots and a basic control circuit.\n\n" + A + "She tested it on herself. Twice. -A." + R,
    ],
    "journal_3": [
        "Tobias Krell.\n\nThe Nether was the only forge hot enough for my work, so my vault sits sunk in a lava sea below a fortress there.",
        "Fire, lava, and the things that live in both. The Ember Core keeps its wearer cool: no flame takes, and lava is as clear as water.",
        "The Schematic is in a ruined portal on the Nether side. Bring fire resistance potions for the road through the wastes and the basalt deltas.",
        "Two magma cream, two nether quartz, two steel ingots, a lava bucket and an advanced control circuit.\n\n" + A + "He lost his eyebrows twice building it. Bring spares. -A." + R,
    ],
    "journal_4": [
        "Sefa Lind.\n\nI was the one who looked up. Dragons nest in your skies, and I hid my vault in a dragon's roost, where only flight will reach it.",
        "Wing buffets, knockback, very long falls. The Skyward Gyroscope holds its wearer steady in the air: true flight, no falls, no knockback.",
        "The Schematic waits in the End, on a ship beside the elytra. Beat the dragon that guards the island, then search the outer cities.",
        "An elytra, a jetpack, two shulker shells, a breeze rod from a trial chamber, two energized steel and an elite control circuit.\n\n" + A + "Sefa never once took the stairs. -A." + R,
    ],
    "journal_5": [
        "Oren Vask.\n\nI made power, and power has a cost. My bunker lies at the bottom of the deepest dungeon I could find, and its reactor hall is sealed.",
        "The air in that hall burns. The Leadheart Filter keeps the blood clean: no radiation, no poison, no wither.",
        "Wear a hazmat suit in the upper rooms; my Schematic is there. The hall door takes a Nether Star, so you'll have to summon the Wither for it.",
        "Wall it in first. Witherproof blocks, or a force field with a reinforcement module, will hold it.\n\n" + A + "Oren's reactor powers the Waygate later. Build it well. -A." + R,
        "The Filter takes a hazmat mask, two lead ingots, two HDPE sheets, a milk bucket, a reinforced alloy and an elite control circuit.",
    ],
    "journal_6": [
        "Ilse Marrow.\n\nI kept the weather, and the weather is what Entropy took from us. My vault is at home, in Halcyon, under the Maelstrom.",
        "Rebuild the Waygate that brought us here and power it from Oren's reactor. Halcyon isn't sealed: once you've been, a teleporter will take you back.",
        "Halcyon storms without end. Tornadoes, hail, hurricanes, blizzards, and quakes that open the ground to the void. Watch the radar. Listen for the sirens.",
        "The storms leave things behind: hailstones, bottled rain, lightning in a bottle, charged ender pearls. Gather them and build a Weather Controller.",
        "My Schematic is in a storm cellar under a ruined Meridian town. The Stormeye Anchor makes wherever you stand the eye of the storm.",
        "A storm core, two charged ender pearls, two hailstones, lightning in a bottle, a weather radar and an ultimate control circuit.\n\n" + A + "Ilse named every storm, once. -A." + R,
    ],
    "journal_7": [
        "Dov Arkell.\n\nI kept our records. Before we built the Archive, we studied the deep below your deep: the Undergarden.",
        "The Archive sits inside an ancient city. It's dark there, and the sculk listens. One wrong step and the Warden comes.",
        "The Lumen Lens gives sight in the dark, shuts out Darkness and Blindness, and makes its wearer silent to the sculk.",
        "My Schematic lies in the Undergarden's catacombs, where the Forgotten Guardian keeps watch. At the Deep Dark's edge, take a sculk sensor with silk touch.",
        "Two tinted glass, two refined glowstone ingots, a golden carrot, a sculk sensor, a forgotten ingot and an ultimate control circuit.\n\n" + A + "Dov read in the dark. Of course he built a lens. -A." + R,
    ],
    "journal_8": [
        "Petra Quill.\n\nI took us to the stars. Ada's workshop stands where nothing breathes and everything freezes, far past your Moon.",
        "A space suit isn't enough there. The Starbreath Regulator lets its wearer breathe without air and shrug off any cold.",
        "Build a rocket and a space suit and land on the Moon. My lander is there, with the Schematic aboard and the route to the workshop.",
        "A space suit helmet, an electrolytic core, two blue ice, a Nether Star, a plutonium pellet and two ultimate control circuits.",
        "Link your base to the stars, too. What you build up there should feed what you build at home.\n\n" + A + "I'll leave the light on, Petra. -A." + R,
    ],
    "journal_9": [
        "Ada Vane.\n\nIf you've found my workshop, you've read my notes in the others' margins. Hello. I'm glad it's you.",
        "The seal we closed from your side is failing. A lasting one can only be closed from inside the Fold, by someone shut in with Entropy. That's me.",
        "Nothing lasts long beside Entropy, so I'll wait in a stasis cell where time stands still. Unmaking takes time, and in there it has none.",
        "The cell opens for one key, a Block of Eternium, and only once Entropy has fallen. Entropy can't hold Eternium, so it can never open the cell.",
        "I'm not asking you to let me out. I'm asking you to finish it. It's wearing at the Fold's walls, and when they give, it will be loose in your world.",
        "Better you go in on your own terms, with the Eternal Blade in hand. My Breach Stabilizer opens a crack into the Fold, long enough to take a reading.",
        "Entropy will reach through and drain every machine nearby. The Dynamo Heart keeps your gear running from an Uplink, in any world. Its Schematic is on my bench.",
        "An antimatter pellet, two teleportation cores, two energy tablets, a dimensional upgrade and two desh ingots.\n\nSee you on the other side.\n-Ada",
    ],
    "final_journal": [
        "Ada Vane. The last page.\n\nIt's quiet. I'd forgotten quiet.",
        "Entropy can't be destroyed, only broken. Its Cores are the pieces that broke off. Without them it can't unmake anything, so the Fold will hold now.",
        "It began as an engine, and it still feeds on power. Open the Gate and the surge will pull it back together. Fight it again if you like. I won't.",
        "The Meridian built a machine to run a world. You built a blade to end it. Halcyon's storms will clear one day. When they do, I'd like to show you home.",
        "Thank you.\n\n-Ada",
    ],
}

# The Eternium Blend, square by square in reading order: (item id, name, where it comes from)
BLEND = [
    ("minecraft:prismarine_crystals", "Prismarine Crystals", "Guardians drop them. A guardian farm at the monument keeps them coming."),
    ("minecraft:totem_of_undying", "Totem of Undying", "Evokers drop them. After the Mansion, a Hostile Neural Networks Evoker model makes them without the fight."),
    ("minecraft:blaze_powder", "Blaze Powder", "From blaze rods. A blaze farm at the fortress, or a Blaze model, keeps it coming."),
    ("minecraft:shulker_shell", "Shulker Shell", "Shulkers in the End cities. A shulker farm, or a Shulker model."),
    ("mekanism:pellet_polonium", "Polonium Pellet", "From fission waste, reprocessed. The reactor makes it as it runs."),
    ("storms:charged_ender_pearl", "Charged Ender Pearl", "From charged endermen, which roam in thunderstorms. A Weather Controller makes a storm chunk for a farm."),
    ("minecraft:sculk", "Sculk", "Spread by a sculk catalyst whenever something dies near it."),
    ("stellaris:desh_ingot", "Desh Ingot", "Desh ore is found only on the Moon."),
    ("mekanism:pellet_antimatter", "Antimatter Pellet", "Made in the Supercritical Phase Shifter, at enormous cost."),
]
SQUARE_NAMES = ["top left", "top middle", "top right", "middle left", "center", "middle right",
                "bottom left", "bottom middle", "bottom right"]
ORDINALS = ["First", "Second", "Third", "Fourth", "Fifth", "Sixth", "Seventh", "Eighth", "Ninth"]
