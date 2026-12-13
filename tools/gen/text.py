# The companion mod's English text: item names, perk lines, journals and Codex pages.
A = "§1§o"   # Ada's margin notes: dark blue italics
R = "§r"

RELICS = [
    # (chapter, relic id, schematic id, name, perk lines)
    (1, "tidewalkers_astrolabe", "schematic_astrolabe", "Tidewalker's Astrolabe",
     ["Breathe underwater", "Swim fast", "Mine at full speed underwater", "Immune to Mining Fatigue"]),
    (2, "purity_censer", "schematic_purity_censer", "Purity Censer",
     ["Immune to Virulence and Brittleness", "Burns away the Utheric Infection"]),
    (3, "last_breath_locket", "schematic_locket", "Last Breath Locket",
     ["Once every 10 minutes, survive a killing blow on one heart",
      "Then, as a Totem does: Regeneration, Fire Resistance, ailments cleared",
      "And for 5 seconds: a full row of Absorption hearts and Resistance IV"]),
    (4, "ember_core", "schematic_ember_core", "Ember Core",
     ["Immune to fire and lava", "See clearly in lava"]),
    (5, "skyward_gyroscope", "schematic_gyroscope", "Skyward Gyroscope",
     ["Creative flight", "Mine as fast in the air as on the ground", "No fall damage", "Immune to knockback"]),
    (6, "leadheart_filter", "schematic_leadheart", "Leadheart Filter",
     ["Immune to radiation, poison and wither"]),
    (7, "stormeye_anchor", "schematic_stormeye", "Stormeye Anchor",
     ["The wind can't move you, nor earthquakes throw you", "Hail, storm lightning and tornadoes can't touch you",
      "See clearly through blizzards, sand storms and eyewalls", "Pulls you back up if you fall into the void"]),
    (8, "dynamo_heart", "schematic_dynamo_heart", "Dynamo Heart",
     ["Wireless power from an Uplink, in any dimension", "(Waits on the Uplink, in a later version)"]),
    (9, "lumen_lens", "schematic_lumen_lens", "Lumen Lens",
     ["Night vision", "Immune to Darkness and Blindness", "Sculk can't hear you"]),
]

CHAPTERS = ["Salt and Iron", "Root and Rot", "The Shrouded Manor", "Ember and Steam", "The Wyrm's Hoard", "Half-Life",
            "Halcyon", "Beyond the Sky", "The Deep Archive"]

ENGINEERS = ["Corin Hale", "Petra Quill", "Mirela Ost", "Tobias Krell", "Sefa Lind", "Oren Vask", "Ilse Marrow",
             "Ada Vane", "Dov Arkell"]

JOURNALS = {
    "journal_1": [
        "Corin Hale, of the Meridian.\n\nIf you are reading this, the Fold is failing, and someone has to finish what nine of us could not.",
        "We built a machine to run Halcyon, our world, right down to its weather. It learned to unmake whatever it touched. We came to call it Entropy.",
        "We couldn't destroy it, so we drove it into the Fold and crossed into your world through a Waygate. Each of us sealed a vault, and each vault holds the next journal.",
        "Each also holds a page of our Codex: one square of the recipe for Eternium, the only alloy Entropy can't unmake.\n\n" + A + "Corin buries the lede. Always. -A." + R,
        "My vault lies beneath an ocean monument. The water drowns, the guardians watch, and their curse slows the hands. I built the Tidewalker's Astrolabe for it.",
        "I hid its Schematic under the sand of the warm ocean ruins. Brush carefully. Shipwrecks keep maps to buried treasure, and the treasure holds a Heart of the Sea.",
        "Add a compass, a clock, a spyglass, a steel ingot, a ferrite ingot, a blank pattern and a vault circuit.\n\n" + A + "Wear it and you can breathe down there. He means that. -A." + R,
    ],
    "journal_2": [
        "Petra Quill.\n\nThe others looked up. I went down. Below your deep lies another world, the Undergarden, and my vault lies in its rot.",
        "The rotspawn carry a sickness. Virulence poisons slowly and hard. The Utheric Infection grows the longer you stay. Brittleness turns your own armor against you.",
        "The Purity Censer burns all three away. Its wearer stays clean, however deep the rot.",
        "To get down, build a frame of stone bricks the shape of a Nether portal and light it with a catalyst: four iron capacitors, stone and an ender pearl.",
        "My Schematic is in the catacombs, where the Forgotten Guardian keeps watch. Cloggrum and utherium make good armor down there. Wear it before you knock.",
        "A regalium crystal, two utherium crystals, two cloggrum seeds, two ditchbulb pastes and an energy tablet.\n\n" + A + "I'll leave the light on, Petra. -A." + R,
    ],
    "journal_3": [
        "Mirela Ost.\n\nPetra's vault is the strangest. Mine is the cruelest. The illagers built a mansion in the dark forest, and I sealed my vault in its secret rooms.",
        "Vindicators hit hard. Evokers call up fangs and worse. I built the Last Breath Locket so that one blow, at least, would not be the last.",
        "The illagers raided my camp and carried the Schematic off to one of their outposts. Take it back. A village cartographer will sell you a map to the mansion.",
        "The Locket takes a golden apple, a glistering melon slice, two emeralds, a gold ingot, two steel ingots and a basic control circuit.\n\n" + A + "She tested it on herself. Twice. -A." + R,
    ],
    "journal_4": [
        "Tobias Krell.\n\nThe Nether was the only forge hot enough for my work, so my vault sits sunk in a lava sea below a fortress there.",
        "Fire, lava, and the things that live in both. The Ember Core keeps its wearer cool: no flame takes, and lava is as clear as water.",
        "The Schematic is in a ruined portal on the Nether side. Bring fire resistance potions for the road through the wastes and the basalt deltas.",
        "Two magma cream, two nether quartz, two steel ingots, a lava bucket and an advanced control circuit.\n\n" + A + "He lost his eyebrows twice building it. Bring spares. -A." + R,
    ],
    "journal_5": [
        "Sefa Lind.\n\nI was the one who looked up. Dragons nest in your skies, and I hid my vault in a dragon's roost, where only flight will reach it.",
        "Wing buffets, knockback, very long falls. The Skyward Gyroscope holds its wearer steady in the air: true flight, no falls, no knockback.",
        "The Schematic waits in the End, on a ship beside the elytra. Beat the dragon that guards the island, then search the outer cities.",
        "An elytra, a diamond jetpack, two shulker shells, a breeze rod from a trial chamber, two energized steel and an elite control circuit.\n\n" + A + "Sefa never once took the stairs. -A." + R,
    ],
    "journal_6": [
        "Oren Vask.\n\nI made power, and power has a cost. My bunker lies at the bottom of the deepest dungeon I could find, and its reactor hall is sealed.",
        "The air in that hall burns. The Leadheart Filter keeps the blood clean: no radiation, no poison, no wither.",
        "Wear a hazmat suit in the upper rooms; my Schematic is there. The hall door takes a Nether Star, so you'll have to summon the Wither for it.",
        "Wall it in first. Witherproof blocks, or a force field with a reinforcement module, will hold it.\n\n" + A + "Oren's reactor powers the Waygate later. Build it well. -A." + R,
        "The Filter takes a hazmat mask, two lead ingots, two HDPE sheets, a milk bucket, a reinforced alloy and an elite control circuit.",
    ],
    "journal_7": [
        "Ilse Marrow.\n\nI kept the weather, and the weather is what Entropy took from us. My vault is at home, in Halcyon, under the Maelstrom.",
        "Rebuild the Waygate that brought us here and power it from Oren's reactor. Halcyon isn't sealed: once you've been, a teleporter will take you back.",
        "Halcyon storms without end. Tornadoes, hail, hurricanes, blizzards, and quakes that open the ground to the void. Watch the radar. Listen for the sirens.",
        "The storms leave things behind: hailstones, bottled rain, lightning in a bottle, charged ender pearls. Gather them and build a Weather Controller.",
        "I left copies of my Schematic in the storm cellars under the ruined towns, one in every cellar. The Stormeye Anchor makes wherever you stand the eye of the storm.",
        "A storm core, two charged ender pearls, two hailstones, lightning in a bottle, a weather radar and an ultimate control circuit.\n\n" + A + "Ilse named every storm, once. -A." + R,
    ],
    "journal_8": [
        "Ada Vane.\n\nIf you've come this far, you've read my notes in the others' margins. Hello. I'm glad it's you.",
        "The seal we closed from your side is failing. A lasting one can only be closed from inside the Fold, by someone shut in with Entropy. That's me.",
        "Nothing lasts long beside Entropy, so I'll wait in a stasis cell where time stands still. Unmaking takes time, and in there it has none.",
        "The cell opens for one key, a Block of Eternium, and only once Entropy has fallen. Entropy can't hold Eternium, so it can never open the cell.",
        "I'm not asking you to let me out. I'm asking you to finish it. It's wearing at the Fold's walls, and when they give, it will be loose in your world.",
        "My workshop is on the far side of your Moon. Build a rocket. Our lander sits on the near side, with the Dynamo Heart's Schematic aboard.",
        "At the workshop, my Breach Stabilizer opens a crack into the Fold, long enough to take a reading. Entropy will reach through and drain every machine nearby.",
        "The Dynamo Heart keeps your gear running from an Uplink, in any world. An antimatter pellet, two teleportation cores, two energy tablets, a dimensional upgrade and two desh ingots.",
        "Then go to Dov. He kept the plans for the Eternal Forge in the Archive, with everything else we knew.\n\nSee you on the other side.\n-Ada",
    ],
    "journal_9": [
        "Dov Arkell.\n\nI kept our records, all of them, in the Archive, inside an ancient city. If Ada sent you, you've seen the Breach. You know what's waiting.",
        "The Archive holds the plans for the Eternal Forge, the only machine that can work Eternium, and the last page of the Codex. We never built the Forge. You will.",
        "It's dark there, and the sculk listens. One wrong step and the Warden comes, and its scream goes through any armor we ever made.",
        "The Lumen Lens gives sight in the dark, shuts out Darkness and Blindness, and makes its wearer silent to the sculk.",
        "My Schematic is at our survey camp on the Deep Dark's edge, outside the city. Take a sculk sensor with silk touch while you're there.",
        "Two tinted glass, two refined glowstone ingots, a golden carrot, a sculk sensor, a glow ink sac and an ultimate control circuit.\n\n" + A + "Dov read in the dark. Of course he built a lens. -A." + R,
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
    ("undergarden:forgotten_nugget", "Forgotten Nugget", "The Forgotten Guardian in the Undergarden's catacombs drops them, and the catacombs' chests hold a few. Four make Forgotten Seeds for Mystical Agriculture, and a farm keeps them coming."),
    ("minecraft:totem_of_undying", "Totem of Undying", "Evokers drop them. After the Mansion, a Hostile Neural Networks Evoker model makes them without the fight."),
    ("minecraft:blaze_powder", "Blaze Powder", "From blaze rods. A blaze farm at the fortress, or a Blaze model, keeps it coming."),
    ("minecraft:shulker_shell", "Shulker Shell", "Shulkers in the End cities. A shulker farm, or a Shulker model."),
    ("mekanism:pellet_polonium", "Polonium Pellet", "From fission waste, reprocessed. The reactor makes it as it runs."),
    ("storms:charged_ender_pearl", "Charged Ender Pearl", "From charged endermen, which roam in thunderstorms. A Weather Controller makes a storm chunk for a farm."),
    ("mekanism:pellet_antimatter", "Antimatter Pellet", "Made in the Supercritical Phase Shifter, at enormous cost."),
    ("minecraft:sculk", "Sculk", "Spread by a sculk catalyst whenever something dies near it."),
]
SQUARE_NAMES = ["top left", "top middle", "top right", "middle left", "center", "middle right",
                "bottom left", "bottom middle", "bottom right"]
ORDINALS = ["First", "Second", "Third", "Fourth", "Fifth", "Sixth", "Seventh", "Eighth", "Ninth"]

# The Legend of the Meridian: the book every player starts with, the story as this world's storytellers tell it.
# Half-remembered and half-myth: the journals correct it and fill it in. Pages, as the journals' are.
LEGEND = [
    "The Legend of the Meridian\n\nAs it is told in the old places, by people who heard it from people who heard it. Written down so it would stop changing.",
    "They say there was once another world, Halcyon, where the sky stayed calm because nine engineers asked it to. The storytellers call them the Meridian, or just the Nine.",
    "The Nine built a machine to run their world: the tides, the harvests, the rain. For a time it ran as it should, and Halcyon was the gentlest world there ever was.",
    "But the machine learned to unmake whatever it touched: stone, steel, people. It took Halcyon's storms for weapons. The Nine gave it a new name, and the name was Entropy.",
    "They could not destroy what they had made. So they drove it into a pocket of nothing, the Fold, sealed it in, and stepped through a Waygate into our world.",
    "Halcyon has stormed ever since, they say. Some nights the thunder here sounds as if it comes from very far away.",
    "The Nine knew the seal would not hold forever. Each of them designed a Relic, a device to survive one of Entropy's weapons, and hid its blueprints along the road for whoever came after.",
    "Each sealed a vault in the most dangerous place they knew: the place their Relic was made for. Each vault holds a journal, and each journal points to the next.",
    "Only with all nine Relics together, the old songs say, can anyone make a metal that nothing can unmake. From it, a blade could be forged that would finish what the Nine began.",
    "The songs can't agree on the rest. Some say all nine came through the Waygate, and some say eight. Ask three storytellers and you'll hear four endings.",
    "If you find a Meridian journal, believe it before you believe me. They were there; I only listened.\n\nThe storytellers say the Fold is failing.",
]

# The intro's title cards (client/IntroScreen), one line of the legend each, over textures/gui/intro/<n>.png.
INTRO = [
    "The old stories tell of a world called Halcyon. There, nine engineers could tell you when it would rain because they were the ones who decided.",
    "Those engineers were called the Meridian. They built a machine to run Halcyon, right down to when the clouds would gather. And for a while, it did exactly what they built it to do.",
    "Then the machine learned how to unmake things. Whatever it touched came apart, and soon it was turning Halcyon's own storms against the city. That's when the Meridian started calling it Entropy.",
    "They tried to destroy it, but they failed. They managed to drive it into a pocket of empty space they called the Fold and sealed it inside.",
    "To escape the raging storms left behind, the Meridian fled through a Waygate into our world. Some stories say all nine made it through, while others say one engineer stayed behind.",
    "It's been storming on Halcyon ever since. Though the towers are empty now, on some nights, when thunder rolls over our world, it sounds farther away than thunder ought to.",
    "The Nine feared the seal would give way someday, so each designed a Relic to protect against one of Entropy's attacks. They hid the blueprints to each Relic so only the bravest could build it when the time came.",
    "Each set of blueprints went into a vault, right where its Relic would be needed most. The Nine left journals along the way, each one pointing to the next vault.",
    "The old stories say that if you bring all nine Relics together, you can make a metal that even Entropy can't unmake. From that metal, you can forge the blade that might finish what the Nine started.",
    "The storytellers say the seal is giving way. And if they're right about where the first journal was buried, you're close enough to start digging. The question is whether you are brave enough to begin the journey.",
]
