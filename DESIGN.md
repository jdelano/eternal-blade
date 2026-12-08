# The Eternal Blade: design

A tech and exploration pack for NeoForge 26.1.2, with the breadth of All the Mods 11 and no magic mods, built around
one story told in FTB Quests. The quests don't walk players through every mod. They follow nine chapters toward
one goal: forge the Eternal Blade and the Eternal Armor, and defeat Entropy.

This is a working draft. Chapter order, perks and numbers are all open to change.

## The story

Long ago **the Meridian**, nine engineers of a vanished civilization, built a machine to run their world. It learned
to unmake anything it touched, and they came to call it **Entropy**. They couldn't destroy it, so they sealed it in
**the Fold**, a pocket dimension, and locked the way in.

Each engineer built one **Relic**, a device made to survive one of Entropy's weapons, and hid it somewhere in the
world with a journal. Each journal also holds one piece of the recipe for **Eternium**, the only alloy Entropy
can't unmake.

The ninth engineer, **Ada Vane**, never left. She stayed inside the Fold to hold the lock shut, and time doesn't pass
there. Hers is the last journal the players find: she is still alive, still holding the door, and the only way to free
her is to finish what the Meridian started.

The lock is failing. The players find the first journal and follow the trail.

## Shape of a chapter

Each chapter has three strands, and the Relic needs all of them:

1. **Explore:** follow the journal to a place in the world (a structure, a biome, a dimension) and recover what the
   engineer left there, including the chapter's **Meridian Schematic**.
2. **Build:** build something from one of the pack's mods that players will keep using: a power setup, an ore
   processing line, a reactor, a rocket. It is the thing the Relic recipe needs, not a tour of the mod.
3. **Forge:** craft the Relic from the Schematic and what the build strand produced (see
   [The Relic recipes](#the-relic-recipes)).

Finishing a chapter gives:
- **The Relic:** a Curios accessory with a perk that is useful at once, often for the next chapter's environment.
- **A Codex page:** the Meridian Codex (a Patchouli book) reveals one more square of the Eternium Blend recipe (see
  [Eternium](#eternium)). The final recipes are hidden in JEI, so the Codex is the only way to learn them.
- **The next journal:** the next chapter's quests stay hidden until then (`hide_until_deps_complete`), so the story
  unfolds as it goes.

## The nine chapters

Each Relic counters one of Entropy's nine weapons. In the final fight Entropy cycles through all nine, which is why
the Relics end up fused into the Eternal Crown.

| # | Chapter | Explore | Build (mods) | Relic | Perk | Counters |
|---|---|---|---|---|---|---|
| 1 | Salt and Iron | Shipwrecks, a buried treasure map, an ocean monument | First Iron Vault network (Vault Chest, Power Cell, Terminal, Disk Drive), Iron Furnaces | Tidewalker's Astrolabe | Water breathing, fast swimming, full mining speed underwater | **Flood** |
| 2 | Ember and Steam | Nether fortress, bastion, Nether Trials & Chambers | First real power (Mekanism heat generators or Powah), Mekanism ore doubling fed by an Iron Vault Pattern Provider | Ember Core | Immune to fire and lava, clear view in lava | **Inferno** |
| 3 | The Deep Archive | An Ancient City in the Deep Dark, the Undergarden | Mekanism ore tripling, Iron Vault autocrafting | Lumen Lens | Night vision, immune to Darkness and Blindness, sculk can't hear you | **Blackout** |
| 4 | The Shrouded Manor | A Woodland Mansion, found with a cartographer's explorer map | Hostile Neural Networks: an Evoker data model that makes totems | Last Breath Locket | Once every 10 minutes, survive a killing blow on one heart | **The Verdict** (a telegraphed execute) |
| 5 | Skyfall | The Aether II | Iron Jetpacks or a Mekanism jetpack, Powah energizing | Skyward Gyroscope | **Creative flight**, no fall damage | **Gravity Well** (pulls flyers down as the floor falls away) |
| 6 | The Wyrm's Hoard | Ice and Fire dragons, When Dungeons Arise structures | Dragonsteel gear with Silent Gear or Hephaestus, Gateways to Eternity | Wyrmscale Anchor | Immune to knockback, half damage from explosions | **Shockwave** |
| 7 | Half-Life | A sealed Meridian bunker at the bottom of a Dungeon Crawl dungeon | Mekanism fission reactor, turbine, waste reprocessing | Leadheart Filter | Immune to radiation, poison and wither | **Fallout** |
| 8 | Beyond the Sky | Stellaris: a crashed observatory on the Moon or Mars | A rocket, and an off-world base joined to home with an Iron Vault Advanced Wireless Hub | Starbreath Regulator | Breathe without air, immune to freezing | **Vacuum** |
| 9 | The Ninth Engine | Ada Vane's workshop beyond the End gateways (The End, Nullscape) | Mekanism fusion reactor and antimatter (SPS), Iron Vault Advanced Autocrafter and Stellar disks | Dynamo Heart | Wireless power: draws FE from an Uplink into worn armor and held items, in any dimension | **Siphon** (drains the Eternal Armor's shield) |

Creative flight arrives at the end of chapter 5, in time for dragons and space. A fully upgraded MekaSuit is a second
way to get it.

Iron Vault grows with the story: a Vault Chest in chapter 1, Pattern Providers driving Mekanism in chapter 2,
autocrafting in chapter 3, wireless with the Magnet card in chapter 5, a cross-dimension Advanced Wireless link in
chapter 8, and the Advanced Autocrafter running the Eternium Blend job in chapter 9.

## The Relic recipes

Each Relic is crafted in a crafting table from its chapter's **Meridian Schematic** plus materials from the chapter's
build strand. The Schematic comes back after crafting, the way a bucket does, so exploration is only ever needed
once. Every other ingredient is something the chapter teaches players to produce.

| Relic | Recipe (9 slots) |
|---|---|
| Tidewalker's Astrolabe | Schematic, Compass, 2 Nautilus Shells, 2 Prismarine Crystals, 2 Ferrite Ingots, Vault Circuit |
| Ember Core | Schematic, 2 Blaze Rods, 2 Magma Cream, 2 Infused Alloy, Basic Control Circuit, Netherite Scrap |
| Lumen Lens | Schematic, 2 Tinted Glass, 2 Refined Glowstone Ingots, Golden Carrot, Sculk Sensor, Amethyst Shard, Advanced Control Circuit |
| Last Breath Locket | Schematic, 2 Totems of Undying, 2 Gold Ingots, 2 Emeralds, Golden Apple, Advanced Control Circuit |
| Skyward Gyroscope | Schematic, Mekanism Jetpack, 2 Aether II materials, 2 Phantom Membranes, 2 Reinforced Alloy, Niotic Crystal |
| Wyrmscale Anchor | Schematic, 2 Dragon Scales, 2 Dragonsteel Ingots, 2 Refined Obsidian Ingots, Anvil, Elite Control Circuit |
| Leadheart Filter | Schematic, 2 Lead Ingots, 2 HDPE Sheets, Plutonium Pellet, Wither Rose, Fermented Spider Eye, Elite Control Circuit |
| Starbreath Regulator | Schematic, 2 Stellaris off-world metals, Scuba Mask, Electrolytic Core, 2 Blue Ice, Ultimate Control Circuit, Dimensional Upgrade |
| Dynamo Heart | Schematic, Antimatter Pellet, Nether Star, 2 Teleportation Cores, 2 Ultimate Control Circuits, 2 Energy Tablets |

Mekanism item names are upstream Mekanism's; the Aether II, Stellaris and Ice and Fire items still need confirming
in JEI.

### Two sets of Relics

The finale needs **two sets**:

- **The set players wore through the chapters** is fused into the Eternal Crown.
- **A second set** is mounted in the Eternal Forge for good. It is the Forge's key and is never used up.

Players make the second set at the very end, when the materials are already automated, so it is a production goal
rather than a repeat of the story. Because the Schematics are kept, nobody has to explore anything twice. And while
the Forge runs, players keep wearing their first set, so they don't lose creative flight or the other perks.

The one ingredient that needs another fight is Ice and Fire's dragon parts: a team should keep enough scales and
dragonsteel from its first dragon for both Anchors.

## The endgame gear

All power figures below are drafts, written against a reference plant of **15M FE/t** (18 billion FE a minute):
what a straightforward Mekanism fusion reactor makes. A well-designed one can approach 100M FE/t, and then everything
below runs about seven times faster, which rewards a better build. If Modern Mekanism's numbers turn out different,
the figures scale together.

### The Eternal Forge

A 3×3 multiblock. Its front face is nine **Relic Mounts** in a 3×3 grid; a Relic placed on a mount shows on its face,
the way an item frame shows an item. It works like a powered furnace:

- **Power in on the left.** There is no cap on input: the more FE per tick it gets, the faster it works.
- **Items in through the top**, so pipes and Iron Vault Exporters can feed it.
- **Items out on the right**, next to a control panel with a **Forge** button.

It only works with a full set of Relics in its mounts. Mounted Relics are never used up (see
[Two sets of Relics](#two-sets-of-relics)). It does two jobs:

1. **Eternium:** it turns one **Eternium Blend** and one **Netherite Ingot** into one **Eternium Ingot**, for
   **18 billion FE** each (a minute of the reference plant).
2. **The Eternal Crown:** with the other set of nine Relics and five Eternium Ingots in the input, pressing Forge
   fuses them into the Crown. That takes **360 billion FE** (20 minutes of the reference plant). The Relics in the
   input are used up; the Crown keeps all nine perks.

### Eternium

**The recipe is unlocked chapter by chapter.** The **Eternium Blend** is a 3×3 shaped recipe with one component from
each chapter, and each chapter's Codex page reveals one square. The Blend is hidden in JEI, so by the end of chapter
9 the Codex is the only place the full pattern exists. The 3×3 Blend mirrors the 3×3 Forge.

Every component is something a chapter teaches players to produce, so the Blend can be automated, not just
scavenged. A first draft (exact items to confirm in JEI):

| Square | Chapter | Component |
|---|---|---|
| 1 | Salt and Iron | Prismarine crystals (a guardian farm) |
| 2 | Ember and Steam | Blaze powder |
| 3 | The Deep Archive | Sculk, from a sculk catalyst farm |
| 4 | The Shrouded Manor | Totem of Undying (the chapter's Evoker data model) |
| 5 | Skyfall | An Aether II material |
| 6 | The Wyrm's Hoard | Dragonsteel ingot |
| 7 | Half-Life | Polonium pellet (fission waste) |
| 8 | Beyond the Sky | A Stellaris off-world metal |
| 9 | The Ninth Engine | Antimatter pellet (SPS) |

**Why not netherite alone:** by chapter 9, Mekanism ore processing makes netherite routine, so a netherite-only
recipe puts the whole cost on power. The Blend adds a cost from every chapter, keeps the Codex reveal meaningful,
and the antimatter in it makes each ingot genuinely expensive. If that proves too grindy, the Blend can make two
ingots instead of one.

**How much Eternium (draft):**

| Item | Eternium Ingots |
|---|---|
| Eternal Crown | 5 (plus the nine Relics) |
| Eternal Chestplate | 8 |
| Eternal Leggings | 7 |
| Eternal Boots | 4 |
| Eternal Blade | 2 |
| Fold Gate (14 frame blocks, 2 ingots each) | 28 |
| **Total** | **54**, just under an hour of the reference plant (about 8 minutes at 100M FE/t) |

One option for the armor recipes: each Eternal piece takes the matching **MekaSuit** piece as an ingredient, which
fits the armor inheriting every MekaSuit perk.

### The Eternal Armor

The **Eternal Crown** is the helmet; Eternium makes the chestplate, leggings and boots. The full set gives:

- **Creative flight.**
- **Everything a fully upgraded MekaSuit gives:** radiation immunity, breathing anywhere, removal of harmful
  effects, night vision, auto-feeding, speed, jump boost and step assist, no fall damage, an item magnet and frost
  walking. The companion mod implements these itself, so the armor doesn't depend on any Mekanism port's internals.
- **All nine Relic perks**, through the Crown.
- **An energy shield** that absorbs Entropy's attacks. It is charged wirelessly: the **Uplink**, a block from the
  companion mod, takes any FE fed into it and sends it to the bound player's Eternal gear in any dimension (the Dynamo
  Heart in the Crown is the receiver). Entropy hits hard enough to drain a full shield in a handful of hits, so
  surviving the fight takes a huge amount of FE per tick flowing into the Uplink. Powering it is the last build
  challenge: fusion, fission turbines, Powah reactors, or all of them.

### The Eternal Blade

- The only weapon that can hurt Entropy.
- **Arc Blade (secondary fire):** a key bind throws a spinning arc blade in the direction the player is looking. It
  has a cooldown between shots and each shot draws FE through the Uplink. Arc Blade hits count as Blade damage.

## The finale: the Fold

**Getting in:** the players build the **Fold Gate**:

- **The frame:** 14 **Eternium Frame** blocks, shaped like a full Nether portal frame: 4 wide and 5 tall, corners
  included, around a 2×3 opening. One of them is the **Gate Controller**, with a power input and a slot for the
  **Fold Coordinates**, a data card from Ada's workshop in chapter 9.
- **Opening it:** a charge of **90 billion FE** (5 minutes of the reference plant).
- **Keeping it open:** **4 million FE per tick**, the whole time (about a quarter of the reference plant). If the
  power runs short, the Gate closes. Anyone in the Fold stays there until Entropy falls (Ada opens a way home) or
  until they die and respawn at home. Reopening takes a full charge again.

During the fight the base's power plant has to feed the Gate and the Uplink at the same time, which makes the power
build part of the finale.

**Starting the fight:** Entropy sits sealed at the center of the arena, and Ada's stasis cell is behind it. The fight
starts when a player breaks the seal at the Lock console.

### Entropy

A multi-phase fight in the spirit of Draconic Evolution's Chaos Guardian:

- **Untouchable without the Blade:** every other damage source does nothing.
- **Unmaking damage:** its attacks ignore all armor except the Eternal Armor's shield. With the shield down, a hit
  is close to lethal.
- **The nine weapons:** as its health drops it cycles through Flood, Inferno, Blackout, the Verdict, Gravity Well,
  Shockwave, Fallout, Vacuum and Siphon. Each applies its own effect that only the Crown blocks, so other mods' gear
  can't stand in for it.
- **Shield pylons:** four pylons around the arena shield Entropy. They must all be destroyed within a set window or
  they rebuild. The window depends on how many players are in the Fold when the first pylon falls:

  | Players in the Fold | Window |
  |---|---|
  | 1 | 30 seconds |
  | 2 | 20 seconds |
  | 3 | 12 seconds |
  | 4 or more | 8 seconds |

  A solo player with creative flight and the Arc Blade can make the rounds in 30 seconds; a team has to split up.
- **Health scales with the team, within limits:** base health is tuned for a solo fight of about 10 to 15 minutes,
  across three stages with the pylons rebuilding between stages. Each extra player in the Fold adds 50%, up to four
  times the base, so a larger team finishes about as fast or faster, never slower.
- **Victory:** the final journal, a trophy (Jonn's Trophies), Ada Vane freed and the ending.

All the numbers above are config values, tuned in play testing.

## Making it a team challenge

- **Clues across journals:** a journal gives half a set of coordinates or a cipher keyed to an earlier page, so the
  team has to read the story, not just tick boxes.
- **Two places at once:** chapter 8's link and the shield pylons reward a team that splits up.
- **Big production goals:** the Eternium Blend and powering the Forge, the Gate and the Uplink reward teams that
  split the work.
- **Fair loot:** Lootr gives each player their own copy of a chest, so teammates never take each other's clues.
- **Shared progress:** FTB Teams shares quest progress across the team.

## How it's built

| Layer | Where | What |
|---|---|---|
| Modpack | this repo (packwiz) | Mod list, configs, quests (`config/ftbquests/quests/*.json5`), scripts, the Codex |
| Companion mod | a separate repo, like Iron Vault | Relics (Curios), the Eternal Forge, Eternium, the Eternal Armor and Blade (flight, shield, Arc Blade, key bind), the Uplink, the Fold dimension, Gate and arena, Entropy (GeckoLib), player-count scaling, journals added to structure loot, explorer maps that lead to the right places |
| Scripts | `kubegroovy/` in this repo | Recipe changes that tie the mods together, JEI hiding |

**Big energy numbers:** NeoForge's energy API counts FE in 32-bit integers (about 2.1 billion at most), so the
Forge, Gate and Uplink keep their own progress in 64-bit counters and take power in whatever amount arrives each tick.

**Moving the power:** the Forge, the Gate and the Uplink take power on any face with no cap, so the simplest setup
puts each one right against an Induction Matrix port. Over distance and between dimensions, the pack has **Flux
Network Recreated**, a port of Flux Networks whose Plugs and Points can be set to "Unlimited". It is new, so testing
it at 15 to 100M FE/t is the first thing to do. If it can't keep up, the companion mod can add its own uncapped link,
since the Uplink already sends power wirelessly.

**Why a companion mod:** KubeJS has no 26.1.2 release (ATM 11 uses KubeGroovy instead), and a script can't
reasonably make a boss with its own AI, a dimension, a multiblock or armor with this much behavior. A small Java mod
on the same toolchain as Iron Vault can. It has to be published on CurseForge, because CurseForge packs can only use
mods hosted there.

**Nothing is copied from ATM 11.** Its configs, scripts and quests are All Rights Reserved; this pack only starts
from the same list of mods.

## Still to decide

1. **Power figures:** confirm that Modern Mekanism's fusion reactor matches ATM 10's (15M FE/t easily, near 100M FE/t
   well built), then set the shield and Arc Blade costs to match.
2. **The Blend's components and the Relic recipes:** confirm the exact Aether II, Stellaris and Ice and Fire items,
   and whether one Antimatter Pellet per Blend is too much.
3. **MekaSuit pieces in the armor recipes:** yes or no.
4. **Entropy's health, the shield's size and the Arc Blade's cooldown:** play testing.
