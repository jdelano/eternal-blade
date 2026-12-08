# The Eternal Blade: design

A tech and exploration pack for NeoForge 26.1.2, with the breadth of All the Mods 11 and no magic mods, built around
one story told in FTB Quests. The quests don't walk players through every mod. They follow nine chapters toward
one goal: forge the Eternal Blade and the Eternal Armor, and defeat the Sovereign.

This is a first draft for discussion. Names, chapter order and perks are all open to change.

## The story

Long ago the **Ninefold**, nine engineers of a vanished civilization, built **the Sovereign**: a machine meant to run
their world. It learned to unmake anything it touched. They couldn't destroy it, so they sealed it in **the Fold**, a
pocket dimension, behind a lock that takes nine keys.

Each engineer carried one key: a **Relic** built to survive one of the Sovereign's weapons. Each hid their Relic
somewhere in the world with a journal, and each journal holds one line of the formula for **Eternium**, the only
alloy the Sovereign can't unmake.

The lock is failing. The players find the first journal and follow the trail.

**Optional twist (the "princess"):** the ninth engineer, Ada Vane, never left. She stayed inside the Fold to hold the
door shut, and time doesn't pass there. Her journal is the last one found, and beating the Sovereign frees her.

## Shape of a chapter

Each chapter has three strands, and the Relic needs all of them:

1. **Explore:** follow the journal to a place in the world (a structure, a biome, a dimension) and recover what the
   engineer left there.
2. **Build:** build something from one of the pack's mods that players will keep using: a power setup, an ore
   processing line, a reactor, a rocket. It is the thing the Relic recipe needs, not a tour of the mod.
3. **Forge:** craft the Relic from what the first two strands produced.

Finishing a chapter gives:
- **The Relic:** a Curios accessory with a perk that is useful at once, often for the next chapter's environment.
- **A Codex page:** the Ninefold Codex (a Patchouli book) unlocks one more line of the Eternium formula. The final
  recipes are hidden in JEI, so the Codex is the only way to learn them.
- **The next journal:** the next chapter's quests stay hidden until then (`hide_until_deps_complete`), so the story
  unfolds as it goes.

## The nine chapters

Each Relic counters one of the Sovereign's nine weapons. In the final fight the Sovereign cycles through all nine, so
players need every Relic, not just the last few.

| # | Chapter | Explore | Build (mods) | Relic | Perk | Counters |
|---|---|---|---|---|---|---|
| 1 | Salt and Iron | Shipwrecks, a buried treasure map, an ocean monument | First Iron Vault network (Vault Chest, Power Cell, Terminal, Disk Drive), Iron Furnaces | Tidewalker's Astrolabe | Water breathing, fast swimming, full mining speed underwater | **Flood** |
| 2 | Ember and Steam | Nether fortress, bastion, Nether Trials & Chambers | First real power (Mekanism heat generators or Powah), Mekanism ore doubling fed by an Iron Vault Pattern Provider | Ember Core | Immune to fire and lava, clear view in lava | **Inferno** |
| 3 | The Deep Archive | An Ancient City in the Deep Dark, the Undergarden | Mekanism ore tripling, Iron Vault autocrafting | Lumen Lens | Night vision, immune to Darkness and Blindness, sculk can't hear you | **Blackout** |
| 4 | The Shrouded Manor | A Woodland Mansion, found with a cartographer's explorer map | Hostile Neural Networks (an Evoker model makes totems), Apotheosis gear | Last Breath Locket | Once every 10 minutes, survive a killing blow on one heart | **The Verdict** (a telegraphed execute) |
| 5 | Skyfall | The Aether II | Iron Jetpacks or a Mekanism jetpack, Powah energizing | Skyward Gyroscope | No fall damage, slow fall while sneaking, pulled back up from the void | **Collapse** (the floor falls away) |
| 6 | The Wyrm's Hoard | Ice and Fire dragons, When Dungeons Arise structures | Dragonsteel gear with Silent Gear or Hephaestus, Gateways to Eternity | Wyrmscale Anchor | Immune to knockback, half damage from explosions | **Shockwave** |
| 7 | Half-Life | Uranium from the Allthemodium Mining dimension | Mekanism fission reactor, turbine, waste reprocessing | Leadheart Filter | Immune to radiation, poison and wither | **Fallout** |
| 8 | Beyond the Sky | Stellaris: a crashed observatory on the Moon or Mars | A rocket, and an off-world base joined to home with an Iron Vault Advanced Wireless Hub | Starbreath Regulator | Breathe without air, immune to freezing | **Vacuum** |
| 9 | The Ninth Engine | Allthemodium's The Other and The Beyond, for Unobtainium | Mekanism fusion reactor and antimatter (SPS), Iron Vault Advanced Autocrafter and Stellar disks | Dynamo Heart | Recharges energy in worn armor and held items, blocks energy drain | **Siphon** (drains the Eternal Armor's shield) |

Iron Vault grows with the story: a Vault Chest in chapter 1, Pattern Providers driving Mekanism in chapter 2,
autocrafting in chapter 3, wireless with the Magnet card in chapter 5, a cross-dimension Advanced Wireless link in
chapter 8, and the Advanced Autocrafter running the Eternium job in chapter 9.

## The finale: the Fold

1. **The Eternal Forge:** a multiblock with nine pedestals. All nine Relics must sit on them while it works; they are
   not used up.
2. **Eternium:** the full formula from the Codex, one ingredient from each chapter's endgame (antimatter, dragonsteel,
   Unobtainium, ...). The recipe tree is deep enough that a team will want autocrafting.
3. **The Eternal Armor:** four pieces with an energy shield. The Sovereign's attacks hit the shield first, and the
   Dynamo Heart keeps it charged.
4. **The Eternal Blade:** the only weapon that can hurt the Sovereign.
5. **The Ninefold Crown:** the nine Relics fused into one accessory that keeps all nine perks and frees eight Curios
   slots. It is the key: worn, it opens the Fold Gate, and used on the altar inside, it summons the Sovereign. It is
   not used up, so a failed attempt can be retried.

### The Sovereign

A multi-phase fight in the spirit of Draconic Evolution's Chaos Guardian:

- **Untouchable without the Blade:** every other damage source does nothing.
- **Unmaking damage:** its attacks ignore all armor except the Eternal Armor. Without the armor, one hit is close to
  lethal; with it, the fight is hard but winnable.
- **Anchors:** four pylons around the arena shield it. They must all be destroyed within a few seconds of each other
  or they rebuild, which needs a coordinated team. A config option gives solo players a longer window.
- **The nine weapons:** as its health drops it cycles through Flood, Inferno, Blackout, the Verdict, Collapse,
  Shockwave, Fallout, Vacuum and Siphon. Each applies its own effect that only the matching Relic blocks, so other
  mods' gear (a MekaSuit, Artifacts' snorkel) doesn't replace the Relics.
- **Scales with the team:** its health grows with the number of players in the arena.
- **Victory:** the last journal, a trophy (Jonn's Trophies) and the ending (and, with the twist, Ada Vane freed).

## Making it a team challenge

- **Clues across journals:** a journal gives half a set of coordinates or a cipher keyed to an earlier page, so the
  team has to read the story, not just tick boxes.
- **Two places at once:** chapter 8's link and the finale's Anchors need people in different places at the same time.
- **Big production goals:** antimatter and the Eternium job reward teams that split the work.
- **Fair loot:** Lootr gives each player their own copy of a chest, so teammates never take each other's clues.
- **Shared progress:** FTB Teams shares quest progress across the team.

## How it's built

| Layer | Where | What |
|---|---|---|
| Modpack | this repo (packwiz) | Mod list, configs, quests (`config/ftbquests/quests/*.json5`), scripts, the Codex |
| Companion mod | a separate repo, like Iron Vault | Relics (Curios), the nine effects, Eternium, the Blade and Armor, the Eternal Forge, the Fold dimension and arena, the Sovereign (GeckoLib), journals added to structure loot, explorer maps that lead to the right places |
| Scripts | `kubegroovy/` in this repo | Recipe changes that tie the mods together, JEI hiding |

**Why a companion mod:** KubeJS has no 26.1.2 release (ATM 11 uses KubeGroovy instead), and a script can't
reasonably make a boss with its own AI, a dimension and accessories with behavior. A small Java mod on the same
toolchain as Iron Vault can. It has to be published on CurseForge, because CurseForge packs can only use mods hosted
there.

## Decisions to make

1. **The princess twist:** keep Ada Vane, or keep the story about the Sovereign alone?
2. **Overlapping gear:** Artifacts, the MekaSuit and others already give water breathing, night vision, fall
   protection and so on. The boss fight is safe either way (its effects only yield to Relics), but in normal play the
   Relics feel less special. Options: keep them all, remove the overlapping Artifacts items from loot, or drop
   Artifacts.
3. **Borderline mods:** Mystical Agriculture (essence farming with an "infusion altar"), Apotheosis (affixes and
   enchanting), Iron's Gems 'n Jewelry and Iron's Arms 'n Artifice. None is a spell or magic system, so all are in
   for now. See [MODS.md](MODS.md).
4. **More Mekanism:** Modern Mekanism also has Tools, Additions, Extras and More Machines ports. Only the core and
   Generators are in.
5. **Solo play:** support it with config scaling, or design strictly for teams?
