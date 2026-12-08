# The Eternal Blade: design

A tech and exploration pack for NeoForge 26.1.2, with the breadth of All the Mods 11 and no magic mods, built around
one story told in FTB Quests. The quests don't walk players through every mod. They follow nine chapters toward
one goal: forge the Eternal Blade and the Eternal Armor, and defeat Entropy.

This is a working draft. Names, chapter order, perks and numbers are all open to change.

## The story

Long ago **the Meridian**, nine engineers of a vanished civilization, built a machine to run their world. It learned
to unmake anything it touched, and they came to call it **Entropy**. They couldn't destroy it, so they sealed it in
**the Fold**, a pocket dimension, and locked the way in.

Each engineer built one **Relic**, a device made to survive one of Entropy's weapons, and hid it somewhere in the
world with a journal. Each journal also holds one line of the formula for **Eternium**, the only alloy Entropy can't
unmake.

The ninth engineer, **Ada Vane**, never left. She stayed inside the Fold to hold the lock shut, and time doesn't pass
there. Hers is the last journal the players find: she is still alive, still holding the door, and the only way to free
her is to finish what the Meridian started.

The lock is failing. The players find the first journal and follow the trail.

## Shape of a chapter

Each chapter has three strands, and the Relic needs all of them:

1. **Explore:** follow the journal to a place in the world (a structure, a biome, a dimension) and recover what the
   engineer left there.
2. **Build:** build something from one of the pack's mods that players will keep using: a power setup, an ore
   processing line, a reactor, a rocket. It is the thing the Relic recipe needs, not a tour of the mod.
3. **Forge:** craft the Relic from what the first two strands produced.

Finishing a chapter gives:
- **The Relic:** a Curios accessory with a perk that is useful at once, often for the next chapter's environment.
- **A Codex page:** the Meridian Codex (a Patchouli book) unlocks one more line of the Eternium formula. The final
  recipes are hidden in JEI, so the Codex is the only way to learn them.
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
chapter 8, and the Advanced Autocrafter running the Eternium job in chapter 9.

## The endgame gear

### The Eternal Forge

A 3×3 multiblock whose front face is the forge itself: nine **Relic Mounts** in a 3×3 grid. A Relic placed on a
mount shows on its face, the way an item frame shows an item. A control panel on the side of the structure has the
**Forge** button. The Forge runs on FE.

- **The Eternal Crown:** with all nine Relics mounted, pressing Forge fuses them into the Crown. The Relics are used
  up; the Crown keeps all nine perks.
- **The rest of the Eternal gear** (chestplate, leggings, boots and the Blade) is forged from Eternium through the
  same control panel.

### Eternium

The full formula comes from the Codex, with one ingredient from each chapter's endgame: dragonsteel, antimatter,
something from Stellaris' worlds, and so on. The recipe tree is deep enough that a team will want Iron Vault's
autocrafting for it.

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

**Getting in:** the players build the **Fold Gate**, a portal frame from the companion mod, and charge it with a
large one-time burst of FE. Ada's workshop in chapter 9 holds the **Fold Coordinates**, a data card the Gate needs
to know where to open.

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
- **Big production goals:** antimatter, the Eternium job and powering the Uplink reward teams that split the work.
- **Fair loot:** Lootr gives each player their own copy of a chest, so teammates never take each other's clues.
- **Shared progress:** FTB Teams shares quest progress across the team.

## How it's built

| Layer | Where | What |
|---|---|---|
| Modpack | this repo (packwiz) | Mod list, configs, quests (`config/ftbquests/quests/*.json5`), scripts, the Codex |
| Companion mod | a separate repo, like Iron Vault | Relics (Curios), the Eternal Forge, Eternium, the Eternal Armor and Blade (flight, shield, Arc Blade, key bind), the Uplink, the Fold dimension, Gate and arena, Entropy (GeckoLib), player-count scaling, journals added to structure loot, explorer maps that lead to the right places |
| Scripts | `kubegroovy/` in this repo | Recipe changes that tie the mods together, JEI hiding |

**Why a companion mod:** KubeJS has no 26.1.2 release (ATM 11 uses KubeGroovy instead), and a script can't
reasonably make a boss with its own AI, a dimension, a multiblock or armor with this much behavior. A small Java mod
on the same toolchain as Iron Vault can. It has to be published on CurseForge, because CurseForge packs can only use
mods hosted there.

**Nothing is copied from ATM 11.** Its configs, scripts and quests are All Rights Reserved; this pack only starts
from the same list of mods.

## Still to decide

1. **Names:** the Meridian (the engineers) and Entropy (the machine) are working names.
2. **Getting into the Fold:** the Fold Gate and the Lock console above are a proposal. A summoning item is the other
   option.
3. **Numbers:** shield size, Uplink throughput, Arc Blade cooldown and cost, and Entropy's health all need play
   testing.
