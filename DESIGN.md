# The Eternal Blade: design

A tech and exploration pack for NeoForge 26.1.2, with the breadth of All the Mods 11 and no magic mods, built around
one story told in FTB Quests. The quests don't walk players through every mod. They follow nine chapters toward
one goal: forge the Eternal Blade and the Eternal Armor, and defeat Entropy.

This is a working draft. Chapter order, perks and numbers are all open to change.

## The story

Long ago **the Meridian**, nine engineers of a vanished civilization, built a machine to run their world,
**Halcyon**, right down to its weather. It learned to unmake anything it touched and turned Halcyon's storms into
weapons, and they came to call it **Entropy**. They couldn't destroy it, so they drove it into **the Fold**, a pocket
dimension, and crossed into this world through a **Waygate**. Halcyon has stormed ever since.

They knew the Fold wouldn't hold it forever, so they left a way for someone to finish the job. Each engineer designed
one **Relic**, a device made to survive one of Entropy's weapons, and sealed a **Meridian vault** in the most dangerous
place they knew: the place their Relic was made for. They hid the Relic's plans, a **Meridian Schematic**, on the
road to that vault, so whoever followed could build the Relic before they needed it. Each vault holds the next
engineer's journal, so the trail can only be followed in order, and one piece of the recipe for **Eternium**, the
only alloy Entropy can't unmake.

One engineer, **Ada Vane**, designed the lock on the way into the Fold. The first seal, closed from this side,
was failing, and a lasting one could only be closed from the Fold's side, by someone who would be shut in with
Entropy. Ada went in and closed it behind her. Nothing lasts long beside Entropy, so she sealed herself in a **stasis
cell** where time stands still: unmaking takes time, so Entropy can't touch anything inside. She built the cell to
open for one key, a **Block of Eternium**, and only once Entropy has fallen. Entropy and its constructs can't hold
Eternium, so they can never open it, and nothing can wake her while Entropy could still unmake her.

So Ada isn't holding a door, and she isn't asking anyone to let her out. Her journal asks for one thing: finish
Entropy. It can't get past her lock, but it has been wearing away the Fold's walls, and when they give way it will be
loose in this world. Better that someone opens a way in on their own terms, with the Eternal Blade in hand, than wait
for Entropy to choose its moment. Freeing her is the last step, not the reason for the trip.

Hers is the eighth journal. It leads to her workshop and the Breach, and from there to the last of the Meridian's
places: Dov Arkell's Archive, which holds the plans for the Eternal Forge. She also wrote notes in the margins of the
other eight journals (hints, warnings, the odd joke), so players get to know her long before they meet her. At [the Breach](#the-breach) they see her cell for the first time: still whole, its light still on.

The Fold is failing. The players find the first journal and follow the trail.

They've heard of it before they find it. Every player starts with **The Legend of the Meridian**, the story as this
world's storytellers tell it, half-remembered and half-myth (the songs can't agree whether all nine came through the
Waygate), and sees it told as a short run of title cards the first time they join. The journals correct it.

## Shape of a chapter

Each chapter is a journey to one Meridian vault, and players build the chapter's Relic on the way:

1. **The approach:** the journal points players toward the vault. Getting close takes ordinary gear and the Relics
   they already have. Along the way they find the chapter's **Meridian Schematic** and gather what the Relic needs.
2. **The build:** something from one of the pack's mods that players will keep using: a power setup, an ore
   processing line, a reactor, a rocket. It makes the parts the Relic recipe needs, so it isn't a tour of the mod.
3. **The Relic:** a Curios accessory, crafted from the Schematic, the approach's finds and the build's output (see
   [The Relic recipes](#the-relic-recipes)). Every ingredient comes from the approach, the build or an earlier
   chapter, never from the danger the Relic is made for.
4. **The core:** the vault itself, inside the chapter's most dangerous place. The new Relic is what makes it
   survivable, and it keeps helping in every chapter after.

So players uncover what they need for a chapter in that chapter, and the story never has to hand it to them.

The vault door (a block from the companion mod) opens only for a player wearing that chapter's Relic, so a
well-geared team can't skip the Relic and force its way through. Inside the vault:
- **A Codex page:** the Meridian Codex (a Patchouli book) reveals one more square of the Eternium Blend recipe (see
  [Eternium](#eternium)). The final recipes are hidden in JEI, so the Codex is the only way to learn them.
- **The next journal:** the next chapter's quests stay hidden until then (`hide_until_deps_complete`), so the story
  unfolds as it goes.

## The nine chapters

A short prologue teaches the basics before the first Relic. After that the chapters get harder in an order players
can handle: the Woodland Mansion early, the Wither (which players summon when they're ready, and can cage) in the
middle, Halcyon's storms once players can fly, and the Warden last. It has the most health of anything before the
finale, and even a MekaSuit lets a quarter of its sonic boom through, so players meet it with their best armor and
come back later to see what the Eternal Armor makes of it.

| # | Chapter | The approach, and where the Schematic is | The core, and the danger its Relic handles | Build (mods) | Relic |
|---|---|---|---|---|---|
| | Prologue: The First Page | A Meridian dig site in the nearest unexplored land, which the brush quest hands out a map to: the middle of its pit always holds the first journal. Trail ruins, desert temples and desert wells sometimes hold one too | None | Day one step by step (wood, stone, furnace, smelting), copper (a Copper Furnace, copper armor), and Iron Vault's first storage, a Vault Chest | |
| 1 | Salt and Iron | Shipwrecks, their treasure maps and the buried treasure (a Heart of the Sea). Schematic: under suspicious sand in warm ocean ruins | A vault beneath an ocean monument: drowning, guardians and Mining Fatigue | Iron first (tools, armor, an Iron Furnace), then a powered Iron Vault network (Terminal, Disk Drive, a Power Cell and a choice of Coal Generator, Solar Panel or Potato Battery); first Mekanism power, steel, ore doubling fed by an Iron Vault Pattern Provider | Tidewalker's Astrolabe |
| 2 | Root and Rot | The Undergarden, through a portal lit with a Catalyst (four iron capacitors, stone and an ender pearl; once it's made, the Exchange sells pearls), where cloggrum and utherium make the next two tiers of armor. Schematic: in the Undergarden's catacombs, guarded by the Forgotten Guardian | Petra Quill's vault, deep among the Undergarden's rotspawn: Virulence, Utheric Infection and Brittleness (the more armor you wear, the more it hurts) | Iron Jetpacks to get about (copper, then iron); Mystical Agriculture's start (inferium seeds, an essence farm, the Infusion Altar, the first resource seeds, the pack's own cloggrum seeds for the Censer, and its utheric seeds on the side); Mekanism power storage (Energy Tablets, an Energy Cube, a Wind Generator); cloggrum and utherium armor | Purity Censer |
| 3 | The Shrouded Manor | Villages, where a cartographer raised to master sells the woodland explorer map; Easy Villagers carries one home into a Trader, which restocks in minutes. Schematic: in a pillager outpost, where the illagers carried it off | A Woodland Mansion's secret rooms, full of vindicators and evokers that hit hard | Powered smelting (Energized Smelter, Smelting Factory, upgrades); diamond armor, and an enchanting table for the fight; Hostile Neural Networks with an Evoker data model and the Simulation Chamber for totems; ender pearls for Iron Vault's Wireless Terminal and Magnet Card | Last Breath Locket |
| 4 | Ember and Steam | The Nether's wastes and basalt deltas, in gold armor among the piglins, on fire resistance potions bartered from them. Schematic: in a ruined portal on the Nether side (about half of them) | A vault sunk in a lava sea below a Nether fortress: fire and lava | One line through the Nether, every step in a row (John's call): bartering for fire resistance, then the ruined portal and its Schematic, quartz, the basalt deltas, ancient debris, netherite, a bastion's smithing template and netherite armor, which the Ember Core waits for; one workshop chain under it (the Electrolytic Separator's oxygen, Advanced Control Circuits, the Purification Chamber, the Crusher, ore tripling); Hostile Neural Networks' Loot Fabricator for totems; after the fortress, blazes, brewing, ghast tears and wither skull fragments | Ember Core |
| 5 | The Wyrm's Hoard | One line, every step in a row (John's call): Inferium armor and a diamond jetpack first, then trial chambers for a breeze rod, and the End: a stronghold, the Ender Dragon, then the outer islands' End cities for elytra and shulker shells, and End Crystals (from chapter 4's ghast tears) to call the dragon back. Schematic: in an End city's treasure chests (about one in four) | An Ice and Fire dragon's roost, fought in the air: wing buffets, knockback and long falls | Powah from its first generator (a starter Furnator and Energy Cell) to energizing (energized steel, then the hardened tier and a Hardened Furnator), Mystical Agriculture's Inferium armor and a bigger essence farm (with AE2's Growth Accelerators), a Diamond Jetpack (Iron Jetpacks), Elite Control Circuits; after the roost, Ice and Fire's dragons: a heart, a hatchling, a dragonforge and dragonsteel | Skyward Gyroscope |
| 6 | Half-Life | One line, every step in a row (John's call): Prudentium and Tertium armor, then a Meridian bunker at the bottom of a Dungeon Crawl dungeon, explored in Tertium armor with the Radiation Shielding augment, made from a Hazmat suit (see [Half-Life notes](#half-life-notes)), the Filter, the Wither caged in a force field (the Filter keeps its withering off), and the reactor hall. The reactor's quest waits for the augment too, with its line hidden (John's call). Schematic: in the bunker's upper rooms | The bunker's sealed reactor hall: radiation, and a door that takes a Nether Star, so players summon the Wither for it | Mekanism tin and chemical tanks, plastics; refined obsidian, Ultimate Control Circuits and the Osmium Compressor, which the fuel line's Isotopic Centrifuge and Chemical Dissolution Chamber need; sulfuric and hydrofluoric acid and fissile fuel, the line run by a Super Factory Manager from a programmed disk the quest gives (John's call); a fission reactor and turbine in the mining dimension, which opens here, with Flux Networks (flux dust, cores, a Controller, a Plug and a Point) to send the power home (John's call, over the Quantum Entangloporter; see [Half-Life notes](#half-life-notes)); waste reprocessing; MFFS force fields to cage the Wither | Leadheart Filter |
| 7 | Halcyon | One line, every step in a row (John's call): Imperium and Supremium armor first, then through a Meridian Waygate, rebuilt and powered by chapter 6's reactor, to the Meridian's own world, where the storms never stop. Players gather storm remnants and build a Weather Controller (see [Halcyon](#halcyon)). Schematic: in a storm cellar under a ruined Meridian town | The Maelstrom, a storm that never ends over the ruins of the engine that became Entropy: EF5 tornadoes, a hurricane's eyewall and earthquakes that open the ground to the void | Storms' Weather Radar, Tornado Siren and Weather Controller | Stormeye Anchor |
| 8 | Beyond the Sky | One line, every step in a row (John's call): dragonsteel armor first, then a Stellaris rocket and space suit, the Moon, Ada's workshop, fusion and antimatter for the MekaSuit, and the Dynamo Heart. Schematic: at a Meridian lander on the Moon | Ada Vane's workshop on the far side of the Moon, and [the Breach](#the-breach): Entropy drains the power from everything nearby | Dragonsteel armor; a fusion reactor, antimatter (SPS) and the MekaSuit; the Uplink (its Flux Controller and Plugs from chapter 6's Flux Networks), and an off-world base joined to home with an Iron Vault Advanced Wireless Hub | Dynamo Heart |
| 9 | The Deep Archive | The edge of the Deep Dark, where sculk sensors can be taken with silk touch. Schematic: at a Meridian survey camp on the cave floor just outside each ancient city (a tent with Dov's chest, a cold campfire, a surveyor's tripod) | Dov Arkell's Archive inside an Ancient City: darkness, sculk shriekers and the Warden, whose sonic boom gets through even a MekaSuit. The Warden has to die first: Dov's sculk lock before the vault door opens only for a Warden Tendril, which every Warden a player kills drops (John's idea) | Refined glowstone, Iron Vault's Advanced Autocrafter | Lumen Lens |
| | The finale | The Fold | Entropy, and keeping the Eternal Armor's shield charged | The Eternal Forge, Eternium, the Fold Gate | |

Relics keep working after their chapter, so they stack: by the Deep Archive a player can fly, can't burn and survives
one killing blow every 10 minutes.

Each Relic also counters one of Entropy's nine weapons. In the final fight Entropy uses all nine, which is why the
Relics end up fused into the Eternal Crown.

| Relic | Perk | Counters in the fight |
|---|---|---|
| Tidewalker's Astrolabe | Water breathing, fast swimming, immune to Mining Fatigue, full mining speed underwater | **Flood** |
| Purity Censer | Immune to Virulence, Utheric Infection and Brittleness | **Blight** (rot that halves armor and toughness, so the heaviest armor suffers most) |
| Last Breath Locket | Once every 10 minutes, survive a killing blow on one heart, brought back as a Totem of Undying brings you back (harmful effects cleared, Regeneration II for 45 seconds, Fire Resistance for 40), with a full row of Absorption hearts (Absorption V) and Resistance IV for the first 5 seconds; the Locket flashes up on screen as a Totem does | **The Verdict** (a telegraphed execute; the Locket has to be ready for it, as for any other blow) |
| Ember Core | Immune to fire and lava; under lava you see as far as under water, and lava still looks like lava from above; you swim lava as fast as water with Depth Strider III (John's call; `relic/LavaSwimming`, where lava otherwise halves a player's speed every tick) | **Inferno** |
| Skyward Gyroscope | **Creative flight**, mining in the air as fast as on the ground, no fall damage, immune to knockback | **Shockwave** |
| Leadheart Filter | Immune to radiation, poison and wither | **Fallout** |
| Stormeye Anchor | The wind can't move you; hail and storm lightning can't hit you; earthquakes can't throw you; you see clearly through blizzards, sand storms and eyewalls; you're pulled back up if you fall into the void | **Tempest** (tornadoes, an eyewall and earthquakes called up in the arena) |
| Dynamo Heart | Wireless power: draws FE from an Uplink into worn armor and held items, in any dimension | **Siphon** (drains the Eternal Armor's shield) |
| Lumen Lens | Night vision, immune to Darkness and Blindness, sculk can't hear you | **Blackout** |

Creative flight arrives in the middle of chapter 5, for the dragon fight, and stays for the rest of the story. A fully
upgraded MekaSuit is a second way to get it.

Iron Vault grows with the story: a Vault Chest in the prologue, a first powered network, Pattern Providers and
autocrafting driving Mekanism in chapter 1, a Wireless Terminal in chapter 4, a cross-dimension Advanced Wireless link
in chapter 8, the Advanced Autocrafter in chapter 9, and in the finale the Eternium Blend, and the Eternal Forge
turning Blends into ingots through its Interface (see [Automating the Forge](#automating-the-forge)).

### Half-Life notes

**The fuel line runs from a disk** (John's call). The Factory Manager quest gives a Super Factory Manager disk whose
program (`FISSILE_PROGRAM` in `tools/gen/quests.py`, in the disk's `sfm:program` component) moves everything: water
from Super Factory Manager's Water Tanks to the Electrolytic Separator and a decondensing Rotary Condensentrator, the
separator's oxygen to the first Chemical Infuser (its hydrogen to a tank), sulfur dust through an oxidizer to sulfur
dioxide, sulfur trioxide, then sulfuric acid with the water vapor; fluorite dissolved in it to hydrofluoric acid;
yellowcake through the second oxidizer, uranium hexafluoride from the third infuser, and the centrifuge's fissile fuel
to a tank. The sulfur dust, fluorite and uranium each have their own chest (John's fix: one shared chest filled up,
with a farm's crops say, and kept the rest out). The player labels the blocks with the Label Gun, pulling the names
from the manager. Every block is
reached `EACH SIDE`, so Mekanism's default side settings should do: inserts only land on input faces and extracts only
come from output faces. Not yet tried in game. If a machine turns out to need other settings, a Mekanism
Configuration Card (it copies one machine type's sides, ejection and redstone settings) could be handed out
pre-filled.

**So do the plastics** (John's call). The Rotary Condensentrator quest, just before Plastics, gives a second disk
(`HDPE_PROGRAM`): every tick it shares power from an Energy Cube to the six machines, and every second it moves water to
the Electrolytic Separator and a reaction chamber, plants from a chest through a Crusher into Bio Fuel, the separator's
hydrogen into Substrate (with ethene), the ethene through a condensing Rotary Condensentrator, Substrate, liquid ethene
and oxygen into pellets in a second reaction chamber, and the pellets through an Enrichment Chamber into sheets. Substrate
comes with twice the ethene the pellets use, so the rest waits in a tank that tops the condensentrator back up; and the separator's oxygen is set to Dumping
Excess, since the pellets use little and a full oxygen tank would stop the hydrogen.

**The Radiation Shielding augment** (John's idea) is the pack's own Mystical Agriculture augment, tier 3, for armor: it
lets Tertium armor go down into Oren's bunker, whose reactor core keeps the radiation up (see the vaults, below). The
Infusion Altar makes it from a Blank Augment, with the four Hazmat pieces and four Tertium Essence on the pedestals, and
the Tinkering Table fits it to any piece. Mekanism adds up the radiation shielding of what's worn in the armor slots,
and a whole Hazmat suit comes to 1; a piece carrying the augment gives the whole 1 on its own
(`compat/mekanism/RadiationShielding`, which gives Mekanism's shielding capability to every item that takes augments;
the augment is registered in `compat/mysticalagriculture/EternalBladeCrops`, its item model and recipe written by
`tools/gen/gen_data.py`). On the main line the Hazmat Suit quest comes after the Tertium armor, and the augment's after it, before the
dungeon. The Fission quest waits for the augment too, unseen: FTB Quests can't hide one line alone, so the augment
hides all its lines to what depends on it (`hide_dependents` in `tools/gen/quests_lib.py`, FTB's `hide_dependent_lines`),
and the dungeon also depends on the suit, whose line runs straight on behind the augment. Not yet tried in game.

**Water for the reactor.** At a high burn rate a fission reactor boils water faster than pumps keep up. Between the
Reactor Casing and the Fission quest (John's call, so a player has the water running before the reactor can burn),
the quests ask for a Kitchen Sink, then Menril, then Integrated Tunnels' Fluid Importer (on the sink) and Fluid
Interface (on the reactor's input port) with an empty Variable Card: an empty card in an importer moves every fluid, so
no Logic Programmer is needed, and an importer moves what it takes into the network's interfaces. Two blocks in the
pack supply water as fast as pipes can pull it:

- **Cooking for Blockheads' Sink** provides infinite water (its `sinkRequiresWater` setting is off by default).
  Pull from it with Mekanism's fastest pipes.
- **Integrated Tunnels' World Fluid Importer**, part of the Integrated Dynamics family (the mod with the Menril
  trees), picks water up from the world.

Saturating Condensers on the turbine can return some water, but they are hard to size: if the turbine's energy
buffer fills, it stops taking steam and the loop stalls. They stay optional. The fission settings have no "water per
tick" value; lowering the heat per mB of fuel would cut the water needed, but it cuts the power along with it.

**Where the reactor goes.** The mining dimension opens in this chapter, and the quests send players there to build
the reactor, where a meltdown or leaked radiation can't touch their base. Flux Networks carry the power home across
dimensions (John's call, over Mekanism's Quantum Entangloporter): flux dust (redstone dropped on bedrock, under obsidian
that's hit), Flux Cores and Blocks, a Controller to run the network, then a Flux Plug against the turbine and a Flux
Point at home, both switched to Unlimited, with Chunk loading on the Plug so the turbine runs while players are home.
Basic Flux Storage is optional. The same network feeds the Waygate in chapter 7, and chapter 8's Uplink is built from
its Controller and Plugs.

**The Wither.** Industrial Foregoing isn't in the pack: it has no 26.1.2 release (its newest is for 1.21.1), so
there's no Wither Builder. Players summon the Wither by hand, and can wall it in first with blocks it can't break:

- **Mystical Agriculture:** Witherproof Block, Witherproof Bricks and Witherproof Glass.
- **MFFS:** a force field with a Reinforcement Module is the cage for the first Wither, and Half-Life's quests build
  up to it. The pack's module recipe takes two Ultimate Control Circuits instead of MFFS's two Nether Stars: after the
  first kill, Hostile Neural Networks' Wither model makes the stars, so a cage that cost stars would never be needed.

After the first kill, Hostile Neural Networks' Wither data model makes Nether Stars without more fights. The same mod
has Evoker, Guardian, Blaze, Shulker and Warden models, which cover several Eternium Blend components.

### Halcyon

Halcyon is the Meridian's own world, half unmade when they sealed Entropy away. It is a second overworld from the
companion mod, with every climate the **Storms** mod (jdelano/storms) needs: snowy land for blizzards, deserts and
badlands for sand storms, warm ocean for hurricanes, and plains and forests for supercells and tornadoes.

**How it looks** (after the purple world in the loading screen's corner):

- **Ground and islands.** The ground is vanilla's overworld terrain, every climate in it. The pack's Tectonic and
  Terralith rewrite the overworld in place, so Halcyon uses its own copy of vanilla's terrain files and looks
  different from home.
- **Floating islands** hang over the ground, 20 to 80 blocks across, their tops around y 170 to 225. Their undersides
  hang down in ragged cones, trailing cave vines, hanging roots and glow lichen. Some island tops (one island chunk in
  seven) hold the ruin of something the Meridian built: an arch, a colonnade, a ring of pillars or the stump of a
  tower, in weathered stone brick with a glint of amethyst. A ring or a tower may keep a chest.
- **Endless dusk,** like the Twilight Forest's: a dark blue sky going to violet, a violet haze, lavender clouds and a
  pink glow in the west where the sun has just gone down. The stars are out and the moon is low in the east. No clock
  moves any of it.
- **Light and sleep.** The sky gives light 8 of 15. That is enough to see by and too bright for monsters to spawn in
  the open, so they spawn in the shade of forests and islands, in caves and under roofs. It counts as dark, so beds
  work, but sleeping only passes the storms.
- **Solar panels make nothing in Halcyon,** since it is never day.
- **Structures.** Halcyon keeps only a forgotten world's leftovers: mineshafts, buried treasure, shipwrecks, ocean and
  trail ruins, and ruined portals. It has no villages, temples, monuments, or other mods' dungeons
  (`mixin/world/ChunkGeneratorMixin` and the `eternalblade:in_halcyon` structure tag).

**The capital and the towns:**

- **The capital.** Halcyon's Waygate stands near the middle of the world, on the ground and never on an island. The
  ruined **capital** is built around it: ten to thirteen houses and a signpost by the gate reading "Capital of
  Halcyon". At the platform's edge a signpost for each of the nearest towns gives its name, its distance and a row of
  arrows (`>>>` or `<<<`). Each sign stands edge-on to its town, so the arrows point the way from either side.
  `/eternalblade town signs` turns and rewrites the signposts of a capital built before the arrows.
- **The towns.** Halcyon is cut into regions 512 blocks across, and three regions in four hold a ruined **town**. Each
  sits on dry, level ground nobody has seen yet, with a plaza and well, a name signpost, and five to eight houses with
  broken walls and roofs.
- **Built to fit the climate.** The houses are built in the local wood and stone: spruce and stone brick in the cold,
  sandstone with flat roofs in deserts, terracotta and red sandstone in badlands, mangrove and mud brick in swamps,
  and so on. They are thick with moss, vines and cobwebs.
- **Storm cellars.** Every town but the capital has a storm cellar: a hatch beside the well and a ladder down to a
  room of Meridian brick. Its chest holds the Stormeye Anchor's Schematic and supplies.

**Storms run only here** (and in the Fold, for Entropy), much more often than Storms' defaults: supercells and
tornadoes, rain storms, blizzards, sand storms, hurricanes with storm surge, and earthquakes with tsunamis. Home stays
calm: `config/storms-server.toml` lists only `eternalblade:halcyon` and `eternalblade:fold` (the Fold's assumed ID) in
Storms' `dimensions` setting. Its `dimensionFrequencies` setting brings natural weather to Halcyon three times as
often as Storms' defaults and never to the Fold, where Entropy calls up its own. Three is a first guess; tune it once
Halcyon can be played.

**The approach:** players arrive through a Meridian Waygate in the overworld, rebuilt and powered by chapter 6's
reactor. It goes one way (John's call, so that the Mekanism Teleporter quests have a point): when the Meridian fled they
took Halcyon's core with them and burned out its socket, so nothing could follow.

- **The way home** is a Mekanism Teleporter at home, on a public frequency, and a Portable Teleporter on each player. Both
  are quests before the Waygate. The one at home needs an **Anchor Upgrade**: a Teleporter leaves its frequency when its
  chunk unloads, so without one nobody could get back once everyone is in Halcyon. The two quests' rewards (a
  Teleportation Core, two Energy Tablets) and two Basic Control Circuits make a second Portable for each player.
- **What doesn't lead out of Halcyon:** FTB Essentials' teleport commands (`config/ftbessentials.json5`, which also keeps
  them out of the Fold and the Outer Fold, and exempts nobody), Waystones' warps
  (`compat/waystones/HalcyonWarps`; warping within Halcyon still works), and the Mining Teleporter, which would be a way
  round the rest. Players in creative can warp. Dying still sends a player home, unless they've slept in Halcyon.
- **Halcyon's ring** stands dark. It lights up for three seconds as someone arrives, and goes dark behind them
  (`Waygates.darken`, which also puts out the light in worlds from before 0.3.0). Its socket takes no core.

- **Finding the ruin.** Claiming chapter 7's first quest gives a map to the ruined gate. It stands in unexplored land
  500 to 2,500 blocks from spawn: a platform with a broken ring of Waygate Frame and, beside it, an empty socket: a
  pedestal with violet sparks rising from it.
- **Powering the gate.** A **Waygate Core** (Mekanism parts), a violet crystal in a cradle, goes on the socket. It
  holds 5,000,000 FE, so the reactor fills it fast.
- **Rebuilding the ring.** As soon as the core is set on the socket, the ring pulls itself back together
  (`halcyon/WaygateAssembly`). The fallen pieces shake and rattle where they lie, and lost ones rise out of the
  platform. Then one by one, lowest place first, they lift, tumble through the air and settle into the ring with a
  chime. It takes about six seconds. The moving pieces are block displays that are never saved: if the game stops
  partway, the ring is finished at once.
- **Falling apart again** (John's ask). Take the core off its socket and the ring goes dark, shudders, and loses about two
  pieces in five from two blocks up, as the ruin has it (`halcyon/WaygateCollapse`). Half of them come to rest on the
  platform and the rest shatter. Set the core back and it all pulls itself together again.
- **Opening the ring.** Once the ring is whole and the core is full, the ring opens. It burns 50,000 FE a tick while
  open, and closes when the core runs dry.
- **The other side.** Halcyon's gate is always open, and leads back to the home gate, open or not (or to world spawn,
  if no home gate has been built, as when an operator goes there by command).

Halcyon's storms leave things behind that can't be found anywhere else, and players collect them to build Storms'
**Weather Controller**:

- **Hailstones** from a supercell's hail core.
- **Bottled Rain** from a storm's rain.
- **Lightning in a Bottle** from a charged creeper.
- **Charged Ender Pearls** from charged endermen, which roam in thunderstorms (Looting adds up to one a level), or from
  an ordinary pearl and 500,000 FE in Powah's Energizing Orb (John's call: the endermen alone were a grind).
- **Twisted Planks** from wood a tornado has twisted.
- **Shaken Sand,** which an earthquake settles out of the sand around players who feel it.

The Weather Radar and Tornado Siren warn players of what's coming, and the Weather Controller is a reward in its own
right: back home it sets a chunk's weather, so it can keep the base clear, water the crops, or make a thunderstorm
chunk for a charged enderman farm.

**The core:** the Maelstrom, a storm that never ends over the ruins of the engine that became Entropy. Its vault
needs the **Stormeye Anchor**: wherever its wearer stands is the eye of the storm. It also needs the engine's heart,
torn out of the wreck and set on a pedestal outside the vault door.

The Maelstrom, as built (the dark, cracked cube in the loading screen's corner, with its ring of blocks):

- **Where it is.** There is one Maelstrom, 1,500 to 2,400 blocks from the capital, on dry, level ground. The site is
  chosen when the capital is founded, and its storms start then.
- **The hull.** The engine hangs 58 blocks over a scorched crater 26 blocks across. Its hull is a broken cube, 11
  blocks a side, of **Maelstrom Hull**: black plates with glowing purple cracks. Its corners and edges are knocked
  out, and fragments drift around it.
- **The heart.** The **Heart of the Engine** still turns at the hull's middle. Two tilted rings of tumbling hull
  pieces circle it, turning opposite ways, with gaps where pieces have broken away. The rings are drawn by the client
  (`client/MaelstromHeartRenderer`), glow through the storm and show from 320 blocks.
- **The crater.** The crater floor is strewn with what fell: plates half buried, arcs of the ring standing on end,
  copper columns with lightning rods, and pipes of copper grate.
- **Taking the heart.** A player wearing the Stormeye Anchor takes the heart bare-handed (right-click). It comes away
  as the **Heart of the Engine** item; anyone else is thrown back. Getting to it means flying or building 58 blocks
  up and climbing in through a broken corner of the hull.
- **The ring falls.** With the heart gone, the ring stops dead and shudders, then gives way a piece at a time, round
  from where it first breaks (`halcyon/MaelstromCollapse`). The plates hanging round the hull fall with it.
  - Each piece is flung outward and on the way it was turning, and tumbles down onto the crater, where it bursts.
  - The bigger pieces that land on the crater's floor stay there as hull blocks, at least 7 blocks from the middle.
  - Lightning (for show only) strikes the hull as the heart comes out, and a few of the pieces as they land.
  - The falling pieces are block displays, never saved. The ring's shape is shared with the client's renderer in
    `halcyon/MaelstromRing`, so the pieces fall from exactly where they were drawn.
- **The storms die.** Halcyon's storms die with the heart (`Maelstrom.heartTaken`), so the vault and the way
  home are safe:
  - At once, every tornado ropes out (`/storms dissipate`) and the sky starts to clear. It stays clear for a day
    (24,000 ticks). Weather is shared by every dimension, so it's clear at home too.
  - Seven seconds later, once the ring is down, every storm, earthquake and tsunami still in Halcyon is gone
    (`/storms clear`), the Maelstrom's pinned storms with them, for good. Everyone in Halcyon is told.
  - Natural storms can still form afterwards, but rarely under a clear sky. `/eternalblade maelstrom storms` pins the
    Maelstrom's storms again.
- **The heart item.** There's one, and it never despawns or burns. If it's lost, an operator can give another with
  `/eternalblade maelstrom heart`.
- **A heart for everyone** (1.0.0, not yet seen in game). The hull holds only one, so once it's been taken, a player wearing
  the Anchor can call one to them by right-clicking the pedestal outside the vault: if they've never had one (another
  team, on a server), or while the pedestal stands empty (the first was lost). `Maelstrom.mayCallHeart` decides.
- **Ilse Marrow's vault.** Stairs at the crater's middle, between two Meridian pillars, lead down to it. Its
  antechamber is a hall of tuff and weathered copper lit by copper bulbs, and the vault walls are copper.
  - The **Heart Pedestal** stands in the middle of the hall, under its lantern, and a sign by the door says what it's
    for. Until the heart is set on it, the door won't open even for the Anchor. Once set, the heart stays.
  - Any vault door with an empty Heart Pedestal within 5 blocks stays shut (`block/HeartPedestalBlock`).
  - A Maelstrom built before the pedestal existed gets one, and the sign, the first time its vault's land loads.
- **When it's built.** The wreck is too big to build piece by piece as land loads. When a player first comes within
  700 blocks, its land is loaded in the background and the wreck is built in one go.
- **Getting there.** The Stormeye Anchor's quest gives a map to it.

The Maelstrom's hurricane and supercells are Storms' **pinned storms**, placed with `/storms ... pinned <radius>`: they
stay over the ruins, never weaken and never end:

- **The hurricane.** A category 5 hurricane is held over the eye.
- **The supercells.** Three supercells are held in its outer bands, 300 blocks out, and each may wander 200 blocks.
  They have a lowest rating of EF3, so they put down tornadoes of EF3 to EF5, one after another.
- **Setting them going.** The companion mod starts the storms with these commands when the Maelstrom's site is chosen,
  if Storms is loaded. `/eternalblade maelstrom storms` sets them going again.

Pinned storms put out no tornado watch and sleeping doesn't clear them, so players can still sleep near the
Maelstrom, except while one of its tornadoes is on the ground within 900 blocks (Storms' tornado warning, which
`alertsPreventSleep` keeps on).

### The Breach

Ada's workshop holds her plans for a **Breach Stabilizer**, a machine that opens a crack into the Fold for a few
minutes, long enough to take a reading of where it is. While the crack is open, Entropy reaches through: it drains FE
from every machine, battery and worn item nearby, and sends its constructs through. Players keep the Stabilizer
powered and defend it until the reading completes (draft: 5 minutes). Their gear keeps running only because the
Dynamo Heart refills it from the Uplink; a MekaSuit breathing on Advanced Space Modules also stops
[breathing](#breathing-on-the-moon) when it runs dry.

**Only a sliver gets through.** Players reach the Breach before they have the Blade, and nothing else can break a
whole construct (see [Entropy's creatures](#entropys-creatures)). But the crack is narrow, and only a sliver of each
squeezes through: a body of 50 to 140 instead of tens of thousands, three to eight hits at the 20 a hit that's the
most any weapon but the Blade does. So the Breach is a fight players can win with chapter 8's weapons (a dragonsteel
sword hits for 25, cut to 20), and a first look at the constructs before they meet them whole in the Fold. It was
first a siege to survive, with nothing that could be broken, but with no way to thin the waves, players couldn't keep
them off the Stabilizer for five minutes. The game says so up front:

- **Told up front:** the Breach quest says it before they start (built: "The crack is narrow, and only a sliver of
  each of Entropy's constructs squeezes through: a few good hits break one. What waits in the Fold is whole, and
  nothing you carry now will break that"). When the crack opens, everyone nearby sees a title, **Hold the Breach**,
  under it *Only a sliver of each gets through. Break them before they wear the Stabilizer down.* One boss bar shows
  the reading's progress, and a second the Stabilizer's strength.
- **Where they come from:** the crack opens right above the Stabilizer, and the constructs climb out of it, in waves
  that grow as the reading goes on: zombies, skeletons and blazes first, Resonators later. So no wall or force field
  can stand between them and the Stabilizer. Blocks put in the crack itself are unmade.
- **What they want:** zombies, skeletons and blazes go for the Stabilizer, and every construct within four blocks of
  it wears it down, whether or not it can reach it. A construct a player hits turns on that player for ten seconds,
  so players can also draw them off while they break the rest: knockback, pits, water currents, cobwebs and Slowness
  all buy time. Resonators hunt players, as they always do.
- **If the Stabilizer breaks,** the crack snaps shut, the constructs crumble and the reading starts over. When the
  reading completes, the crack closes, every construct crumbles to dust and the Stabilizer prints the card.
- **No shortcuts:** only the Blade does real harm to a whole construct. Any other hit lands, so it knocks the
  construct back and draws it, but does at most 20 (built: `EntropyMonster.OTHER_HIT`), at the Breach too, so a
  sliver takes a few hits whatever hits it. Without that cap, MFFS's Interdiction Matrix
  with an Exterminating Module (2,147,483,647 damage a shock) would kill them outright, here and in the Fold. And
  constructs walk through force fields, because Entropy unmakes them: MFFS can't dome the Stabilizer or cage them.
- **Staying alive:** construct hits are made for the Fold (100 to 150 damage), and a sliver hits as hard as the
  whole. A full, powered MekaSuit takes all of
  it as power instead, 100,000 J a point of damage (12 MJ for a zombie's hit, three-quarters of what a piece with no
  Energy Units holds), on top of what the Breach drains; with the Dynamo Heart refilling it from a well-fed Uplink, it
  holds. Dragonsteel alone, even with Protection IV, takes 7 to 23 a hit (a Resonator's punch is the 23) and won't last
  five minutes against several at once. So the Breach tests chapter 8's power: the reactor, the Uplink and the Heart.
- The reading's length, the waves, the Stabilizer's strength and the drain are drafts, tuned in play.

*Built* (`breach/`, `entropy/EntropyMonster.java`; every number a draft):
- **Ada's workshop** (`breach/AdaWorkshop.java`, `WorkshopBuilder.java`) stands on the Moon's far side. Landing on
  the Moon (its quest's reward runs `/eternalblade workshop`) picks its place the first time, in land nobody has
  explored, 1,500 to 2,500 blocks from where that player is, and gives a map to it; it's built once its land loads, on
  a levelled foundation of moon stone. A plated hall (Stellaris's titanium plating and moon stone, with vanilla blocks
  if Stellaris is missing) with a skylight, entered through a short passage between two copper doors: Ada's bench
  along the back wall (crafting, smithing and cartography tables, a lectern, and the chest with her **Stabilizer
  plans**, a copy for each player, with her note over it), her books, bed and a dead plant, her first Stabilizer burnt
  out in a cage (its sign says "Use the pad out front", so no one takes the cage for the place to put theirs), solar
  panels and an antenna on the roof. In front, open to the sky, **her pad**: a disc of polished
  stone round a chiseled middle, a ring of her blue, a rim of bricks and lights, and a sign: set the Stabilizer in the
  middle. `/eternalblade workshop here` builds it where a game master stands; `/eternalblade workshop info` says where.
- **The Stabilizer** (Ada's plans, which come back, with desh, two Teleportation Cores, an antimatter pellet and an
  Ultimate Control Circuit) takes FE on every side: **1B FE** to open the crack, plus five seconds of upkeep held on
  top. It only reaches the Fold **at Ada's pad**: within 8 blocks of its middle, on the Moon. Used anywhere else on the
  Moon, it says how far the pad is and which way (near the workshop, that it's the disc with the blue ring out in front
  of the door), or how far up or down when it's over or under it. It needs room over it,
  three blocks across and six up. Using it says how it stands; charged, it warns what's coming, and using it again
  within five seconds opens the Breach.
- **The crack** (`BreachRift`, drawn by `client/BreachRiftRenderer`) hangs three to seven blocks over the Stabilizer,
  three wide and four tall, always turned to whoever looks at it: a ragged tear of violet light with Ada asleep in her
  cell seen through it (`fold_art.rift`). Blocks put in it are unmade. Everyone within 32 blocks sees **Hold the
  Breach**, and two boss bars: the reading, and the Stabilizer's strength (red below a quarter).
- **The reading** takes **5 minutes**, each tick **250k FE**; while the power is short it stops, and the bar says so.
- **The waves** climb out of the crack every 30 seconds (the first at once), each bigger than the last (3, 4, 5... up
  to 8) and drawn from zombies, skeletons and blazes, with one Resonator a wave from a third of the reading on and two
  from two thirds; at most 14 at a time.
- **The slivers:** what comes through has its Breach body (`BREACH_BODY` in each), not its whole one: a zombie 50, a
  skeleton 75, a blaze 75 and a Resonator 140, which is three, four, four and eight hits at 20, after their armor. It
  shows as their health. Their hits, armor and speed are as in the Fold.
- **The walkers** (zombies, skeletons, blazes) make for the Stabilizer and won't take a player as a target unless that
  player hits them, and then for **10 seconds**. Resonators hunt players, as everywhere; with no player to hunt (none
  in reach and sight, or only players in creative mode, whom no mob targets), they circle low over the Stabilizer
  instead (`Resonator.StabilizerGoal`). Every construct within **4
  blocks** of the Stabilizer wears it down, **10 a second** each, from **20,000**. Left alone, it falls about 60%
  of the way through a powered reading; with half of the constructs broken or kept off it, it holds. (At 1,000 it fell at about
  10%, and even with three-quarters kept off, at about a quarter.)
- **The drain:** once a second, Entropy takes **2M FE** from every machine and battery within 16 blocks that gives
  power up, and **1M FE** from every powered thing each player within 32 blocks wears or holds (armor, off hand,
  selected slot).
- **Endings:** the reading done, the crack closes, every construct from it crumbles to dust and the Stabilizer drops
  the **Fold Coordinates**. Its strength gone, the crack snaps shut and the reading starts over (it needs a new
  charge). With no one within 32 blocks for 30 seconds, or the Stabilizer broken, the crack closes and the reading is
  lost. A world reloaded with a crack open closes it.
- The constructs need no air on the Moon and take no infection there (Stellaris's tags).
- **Testing:** `/eternalblade breach charge` fills every Stabilizer within 16 blocks; `/eternalblade breach finish`
  finishes the reading of each that's open.
- Dov Arkell's journal is the Breach quest's reward for the card.

The reward is the **Fold Coordinates** card the Fold Gate needs and the last journal, Dov Arkell's, which leads to the
Archive. The Archive's vault holds the plans for the Eternal Forge and the last Codex page. It is also the players' first look at Entropy and its constructs before the finale. Through the crack they also see
Ada's stasis cell, still whole and lit: proof that she's alive.

## The Relic recipes

Each Relic is crafted in a crafting table from its chapter's **Meridian Schematic** plus materials from the chapter's
approach and build. The Schematic comes back after crafting, the way a bucket does, so exploration is only ever
needed once.

| # | Relic | Recipe (9 slots) | Where the parts come from |
|---|---|---|---|
| 1 | Tidewalker's Astrolabe | Schematic, Heart of the Sea, Compass, Clock, Spyglass, Steel Ingot, Ferrite Ingot, Blank Pattern, Vault Circuit | Buried treasure, chapter 1's Iron Vault network, Mekanism steel |
| 2 | Purity Censer | Schematic, Regalium Crystal, 2 Utherium Crystals, 2 Cloggrum Seeds, 2 Ditchbulb Paste, Energy Tablet | The Undergarden's ores and plants, Mystical Agriculture, Mekanism |
| 3 | Last Breath Locket | Schematic, Golden Apple, Glistering Melon Slice, 2 Emeralds, Gold Ingot, 2 Steel Ingots, Basic Control Circuit | Village trading, farming, Mekanism |
| 4 | Ember Core | Schematic, 2 Magma Cream, 2 Nether Quartz, 2 Steel Ingots, Lava Bucket, Advanced Control Circuit | The Nether's wastes and basalt deltas, Mekanism |
| 5 | Skyward Gyroscope | Schematic, Elytra, Diamond Jetpack (Iron Jetpacks), 2 Shulker Shells, Breeze Rod, 2 Energized Steel, Elite Control Circuit | End cities, a trial chamber, Powah, Mekanism |
| 6 | Leadheart Filter | Schematic, Hazmat Mask, 2 Lead Ingots, 2 HDPE Sheets, Milk Bucket, Reinforced Alloy, Elite Control Circuit | Mekanism |
| 7 | Stormeye Anchor | Schematic, Storm Core, 2 Charged Ender Pearls, 2 Hailstones, Lightning in a Bottle, Weather Radar, Ultimate Control Circuit | Halcyon's storms (the Storm Core also takes chapter 6's Nether Star), Mekanism |
| 8 | Dynamo Heart | Schematic, Antimatter Pellet, 2 Teleportation Cores, 2 Energy Tablets, Dimensional Upgrade, 2 Desh Ingots | The SPS, Mekanism, Iron Vault, the Moon |
| 9 | Lumen Lens | Schematic, 2 Tinted Glass, 2 Refined Glowstone Ingots, Golden Carrot, Sculk Sensor, Glow Ink Sac, Ultimate Control Circuit | The Deep Dark's edge, glow squid, Mekanism |

The Lava and Milk Buckets give their buckets back. The Storm Core is Storms' own recipe, the first step of the Weather
Controller. It takes two Shaken Sand, so earthquakes count toward the Anchor along with every other kind of storm. No
recipe needs a drop from the danger it protects against. Totems, blaze rods, echo shards and dragonsteel all come from
chapter cores, so players get them only after the Relic that makes them safe to get, and no Relic needs them.

Mekanism item names are upstream Mekanism's. Stellaris on 26.1.2 has one off-world metal, Desh, whose ore is only on
the Moon, so the Dynamo Heart's two off-world metals are Desh Ingots.

### Two sets of Relics

The finale needs **two sets**:

- **The set players wore through the chapters** is fused into the Relic Core, which the Eternal Crown is forged round.
- **A second set** is mounted in the Eternal Forge for good. It is the Forge's key and is never used up.

Players make the second set at the very end, when the materials are already automated, so it is a production goal
rather than a repeat of the story. Because the Schematics are kept, nobody replays a chapter. And while the Forge
runs, players keep wearing their first set, so they don't lose creative flight or the other perks.

Only two ingredients come from exploring rather than a farm: the Heart of the Sea (one per buried treasure) and the
Elytra (one per End ship). The second set needs one more of each.

## Armor and health

### The armor chain

Each tier of armor is crafted from the tier before it: the previous piece goes in the recipe, usually in the hole
where it sits on a player. So nothing in the chain is a step back, and nothing can be skipped by crafting.

**In the quests,** each set's quest unlocks the next set's, and the early chapters' goals wait for their set (John's
call): the first journal for copper, Corin's vault under the monument for iron, Petra's vault in the rot for utherium
(and so cloggrum before it), the mansion's vault for diamond: in chapter 3 the illagers wait for the diamond armor, so
the pillager outpost, the Schematic and the Locket all come after it (John's call). Where an armor quest's line from
its metal would cross the chapter, that line shows only while the quest is pointed at (FTB Quests'
`hide_dependency_lines`, the `hide_lines` option in `tools/gen/quests_lib.py`).

| Tier | Chapter | Made from | Armor / toughness (full set) | Damage taken from a 22-damage hit |
|---|---|---|---|---|
| Copper | Prologue | Copper ingots (vanilla) | 10 / 0 | 20.2 |
| Iron | Salt and Iron | The copper piece and iron | 15 / 0 | 18.5 |
| Cloggrum | Root and Rot | The iron piece and cloggrum | 20 / 2 | 12.1 |
| Utherium | Root and Rot | The cloggrum piece and utherium | 21 / 3 | 10.6 |
| Diamond | The Shrouded Manor | The utherium piece and diamonds | 22 / 4 | 9.1 |
| Netherite | Ember and Steam | The diamond piece at a smithing table (vanilla) | 23 / 6 | 7.3 |
| Inferium | The Wyrm's Hoard | Mystical Agriculture's recipe with the netherite piece instead of the diamond one | 24 / 8 | 5.7 |
| Prudentium | Half-Life | Mystical Agriculture's recipe | 26 / 10 | 4.4 |
| Tertium | Half-Life | Mystical Agriculture's recipe | 28 / 12 | 4.4 |
| Imperium | Halcyon | Mystical Agriculture's recipe | 30 / 14 | 4.4 |
| Supremium | Halcyon | Mystical Agriculture's recipe | 32 / 16 | 4.4 |
| Dragonsteel (one element) | Beyond the Sky | The supremium piece and dragonsteel | 36 / 20 | 4.4 |
| MekaSuit | Beyond the Sky, after the SPS | The dragonsteel piece of any element, and an antimatter pellet per piece (built: see MODS.md) | Mekanism's own; a powered suit blocks the damage itself | 0 while powered |
| Eternal Armor | The finale | The MekaSuit piece and Eternium | 40 / 24; a full set's shield takes every hit first, in every dimension | 0 while the shield holds (4.4 once it's empty) |

- **Dragon scale armor is off the chain, at copper's numbers** (John's call): Ice and Fire's scale sets take 24 scales,
  scales turn up in chests early on, and a sleeping cave dragon can be killed long before the story's dragons, so its
  26 armor and 8 toughness (Prudentium's) came far too early. It's 10 armor and no toughness now, copper's, and still
  cuts dragon breath (`armor/ArmorStats`, with Ice and Fire's config to match).
- **Diamond armor comes only from the chain** (John's call): armorers no longer sell it (their level 4 and 5 trades were
  only enchanted diamond armor, so those levels now add none), and the companion mod's `remove_items` loot modifier
  takes it out of every loot table, chests and mobs' gear included (the `eternalblade:not_in_loot` tag; both written
  by `tools/gen/armor_chain.py`). Weaponsmiths and toolsmiths still sell enchanted diamond swords, axes and tools.
- **Enchantments carry all the way up,** to the Eternal Armor. Every upgrade recipe copies the old piece's
  enchantments (Cucumber's `cucumber:shaped_transfer_damage`, which Mystical Agriculture already uses), and so must
  the Eternal Forge's armor recipes. A player enchants once and keeps it.
- **A grindstone takes enchantments off onto a book** (John's call), so ones found on gear a player won't wear can go
  onto their chain pieces at an anvil. An enchanted piece in the top slot and a plain book in the bottom one make an
  enchanted book of its enchantments; taking it leaves the piece in the top slot without them, curses and anything it
  was made with kept. One book from a stack, no experience (`recipe/GrindstoneBooks`; the bottom slot takes a book
  through `mixin/inventory/GrindstoneBookSlotMixin`). Corail Tombstone's Book of Disenchantment would do the same, but
  it went with the rest of Tombstone's magic. The chapter 3 enchanting table quest tells players.
- **An upgrade comes out new** (John's call): the new piece, sword, pickaxe or tool keeps the old one's enchantments,
  name, trim and augments, but none of its wear. The companion mod mends the result of every recipe that makes the
  next tier from the one before (`recipe/FreshUpgrade`, through mixins): Cucumber's `shaped_transfer_damage` (the
  pack's chains and all of Mystical Agriculture's own tiers, the only recipes in the pack that use it), vanilla's
  smithing upgrades (diamond to netherite, and the Undergarden's forgotten one) and Mystical Agriculture's awakening.
- **Stats:** the companion mod (`armor/ArmorStats`) sets each tier's armor and toughness to the table's numbers, so
  every tier is a clear step up. Armor is split across helmet, chestplate, leggings and boots in vanilla diamond's
  3:8:6:3, in whole points (the rule gives vanilla's own copper and iron splits); toughness is split evenly. Mystical
  Agriculture has no setting for it; Ice and Fire's config holds dragonsteel's numbers too (5, 15, 11 and 5).
  Awakened supremium isn't in the chain and keeps Mystical Agriculture's numbers. It changes the pieces' default
  components, so pieces made before the change get the new numbers too. AttributeFix already lifts the vanilla caps
  (30 armor, 20 toughness).
  From Prudentium up, armor already cuts a 22-damage hit by the most it can (80%), so the higher tiers keep that cut
  against harder hits. Diamond and netherite have less toughness than vanilla's (8 and 12), but more armor, and
  against a hit that size they protect a little better than vanilla's.
- **Protection enchantments and heart canisters** stack on top of these numbers.
- **Froststeel is out.** The Undergarden has no setting for it, so data overrides turn off its recipes and its ore.
- **The Induction Matrix has an optional quest under Fusion** (John's call), with a drawing of a 4 by 4 by 4 one
  (`tools/gen/matrix_art.py`). It says what cells and providers do: one Ultimate Induction Provider moves 52.4M FE/t, so
  one held back a fusion reactor and an Eternium Generator together. An Ultimate Provider is 64 Basic ones, so the quest
  asks for one and gives two more (no grind): 157M FE/t, enough for both.
- **The SPS takes 60 casings and three ports, but the quest asks for 40 and two** (John's call: no grind) and gives the
  other 20 casings and the third port. The drawing follows John's build: power in at the middle of the front, the coil
  behind it; polonium in low in the front's corner, and the output on the same bottom row with a block between.
- **The dragonforge works ten times faster** (John's call: it was a grind). Its recipes, overridden in
  `kubegroovy/data/iceandfire/recipe/dragonforge/`, take 100 ticks of breath for an ingot (default 1,000) and 75 for a
  bottle of blood (default 750), so a dragonsteel armor set's 24 ingots and their blood take about 3½ minutes of breath,
  not 35, and pauses between a dragon's bursts barely set it back.
- **Antimatter costs a hundredth of Mekanism's polonium** (John's call: the default was the one grind in the pack).
  `config/Mekanism/general.toml` sets the SPS to 10 mB of polonium per mB of antimatter (default 1,000) and 10M FE per
  mB of polonium (default 1M), so a pellet takes 10,000 mB of polonium, ten polonium pellets' worth, and 100 billion FE,
  about 4¼ minutes of a 19.6M FE/t reactor. The defaults were a million mB (from ten million mB of waste) and a trillion FE.
- **The Antimatter quest, after it, gives three antimatter pellets,** so the pellet a player makes plus the gift build a whole
  MekaSuit. The MekaSuit modules that take antimatter aren't part of the story.

### The sword chain

The swords climb the same tiers as the armor, each crafted from the one before, so the Eternal Blade is the top of a
line that starts with the first copper sword. Each sword is two of its tier's material over the sword before it, in
the hilt where the stick goes; Cucumber's `shaped_transfer_damage` recipe copies the old sword's enchantments and
name (the new sword comes out unworn), so a sword enchanted early keeps its enchantments all the way up, into the Blade.

| Tier | Made from | Damage a hit (was) |
|---|---|---|
| Copper | Copper ingots (vanilla) | 5 |
| Iron | Two iron ingots over the copper sword | 6 |
| Cloggrum | Two cloggrum ingots over the iron sword | 7 |
| Utherium | Two utherium crystals over the cloggrum sword, or over a forgotten sword (the Forgotten Guardian's ingot upgrades a cloggrum sword at a smithing table, so that doesn't end the chain) | 8 |
| Diamond | Two diamonds over the utherium sword | 9 (7) |
| Netherite | The diamond sword at a smithing table (vanilla) | 10 (8) |
| Inferium | Mystical Agriculture's recipe with the netherite sword instead of the diamond one | 11 (8) |
| Prudentium | Mystical Agriculture's own, from the inferium sword | 13 (10) |
| Tertium | Mystical Agriculture's own, from the prudentium sword | 15 (13) |
| Imperium | Mystical Agriculture's own, from the tertium sword | 17 |
| Supremium | Mystical Agriculture's own, from the imperium sword | 24 |
| Dragonsteel (fire, ice or lightning) | Two dragonsteel ingots over the supremium sword, in place of the wither bone hilt | 28 |
| Atomic Disassembler (Mekanism) | Mekanism's recipe with a dragonsteel sword in the middle, its atomic alloy moved beside the handle | 32 charged (21) |
| Meka-Tool (Mekanism) | Mekanism's own recipe round the Atomic Disassembler, keeping its enchantments | 32 charged, 64 with Attack Amplification (5, 37) |
| Eternal Blade | The Meka-Tool and two Eternium Ingots, in the Eternal Forge | 10,000 |

**In the quests,** every sword has its own quest, in the chapter where its material turns up, each depending on the
sword before it (John's call): copper in the prologue, iron, cloggrum and utherium, diamond (in chapter 3 the illagers
wait for it, after the diamond armor), netherite, the five Mystical Agriculture swords, dragonsteel, then the Atomic
Disassembler, which the Meka-Tool quest waits for. Tools and bows sit beside them: a bow in the prologue, cloggrum tools
(the ones the Forgotten Guardian's ingots upgrade), the diamond pickaxe before the obsidian, and Mystical Agriculture's
Inferium tools and bow before the End, the tools made from netherite ones (John's call; the sickle and scythe, which have no netherite tier, from diamond ones and a netherite ingot) and the bow from a bow.

*Built* (`tools/gen/armor_chain.py` writes the recipes into `kubegroovy/data`; the Forge's Blade job in the companion
mod). **Damage** (`item/SwordStats.java`), as the tooltip shows it, the player's own 1 included: every sword hits harder
than the one it's made from, a point a tier at first, then bigger jumps from imperium on (John's call: the late jumps
feel earned). Supremium and dragonsteel keep their mods' own numbers. Before this, utherium out-hit diamond, netherite
and inferium tied it, and the Disassembler hit softer than the swords it's made from. Like the
armor's, it changes the swords' default components, so swords already made change too; each keeps its own speed (all
1.6 hits a second) and its own extras (utherium's bonus against the Undergarden's creatures, dragonsteel's burning,
freezing or shock). The Disassembler sets its damage by its power: it still does Mekanism's 4 when empty, and rises to
32 as it charges (Mekanism's own reaches 21). The Meka-Tool does too: Mekanism gives it 5, plus its Attack
Amplification Units' 4 to 32 as its power allows; the companion mod raises the 5 to the Disassembler's 32 as it
charges, so a charged one hits as hard as the Disassembler it's made from, and its units take it to 64, a bigger jump
before the Blade (Mekanism's own tops out at 37). The Eternium Paxel, a Meka-Tool underneath, hits as one.

**Off the chain,** Ice and Fire's dragonbone sword (two dragon bones and a wither bone; dragon skeletons lie about
the Overworld) hits for 7, below diamond (it was 8; John's call), and its fire, ice and lightning dragon-blood versions
for 8.5 (they were 9.5), still with their bonus against dragons (`item/SwordStats.java`).

**Enchanting:** every sword in the chain takes Sharpness V (and the other sword enchantments) at a table or an anvil,
on top of its damage, and keeps them up the chain. Mekanism keeps the Disassembler and the Meka-Tool from taking any
enchantment, so the companion mod lets an anvil put sword-enchantment books on either (not Unbreaking or Mending: they
don't wear); a Disassembler made from an enchanted sword keeps that sword's, and the Meka-Tool keeps the
Disassembler's (Mekanism's recipe drops them, so the pack's is the mod's `eternalblade:keep_shaped`, which copies an
ingredient's enchantments and name). The Eternal Blade is in the swords tag, so it takes them at a table or an anvil
too, and it keeps the Meka-Tool's when it's forged. Like any sword it sweeps, and a sweep
carries its hit (with Sweeping Edge III, three quarters of it) to everything round the target: John wants it to feel
all-powerful.

### The pickaxe chain

The pickaxes climb the same way (John's call: the iron pickaxe didn't need a copper one), each crafted from the one
before, so enchantments put on an early pickaxe last all the way up. Each is three of its tier's material over the
pickaxe before it, which takes the upper stick's place in the handle, with the lower stick under it (Cucumber's
`shaped_transfer_damage`, as for the swords; `tools/gen/armor_chain.py`):

| Tier | Made from |
|---|---|
| Copper | Copper ingots (vanilla); the prologue's Copper Pickaxe quest starts the line |
| Iron | Three iron ingots over the copper pickaxe |
| Cloggrum | Three cloggrum ingots over the iron pickaxe |
| Utherium | Three utherium crystals over the cloggrum pickaxe, or over a forgotten pickaxe (the Forgotten Guardian's ingot upgrades a cloggrum one) |
| Diamond | Three diamonds over the utherium pickaxe |
| Netherite | The diamond pickaxe at a smithing table (vanilla) |
| Inferium | Mystical Agriculture's recipe round the netherite pickaxe |
| Prudentium to Supremium | Mystical Agriculture's own, each round the one before |
| Dragonsteel (one element) | Three dragonsteel ingots over the supremium pickaxe, a wither bone under it |
| Eternium | Forged from a dragonsteel pickaxe of any element (see [The Eternium tools](#the-eternium-tools)) |

Chapter 2's Cloggrum Pickaxe and Utherium Pickaxe quests are on the main path now, since the diamond pickaxe (and so
obsidian and the Nether) waits for them. So is the Forgotten Pickaxe quest, which The Depths waits for: dreadrock and
rogdorium ore drop only for a forgotten or utherium pickaxe, and utherium takes rogdorium, so the forgotten one has to
come first. It opens with The Catacombs, whose quest gives each player a Forgotten Tool Upgrade template, as only about
one catacomb chest in four has one. The Forgotten Guardian's quest opens there too: FTB Quests doesn't count a kill made
before its quest opens, and a catacomb has only one Guardian.

Outside the line, and left as their mods have them: the golden pickaxe, Ice and Fire's silver and dragonbone pickaxes,
Applied Energistics 2's quartz and fluix pickaxes, Stellaris's titanium one and Mystical Agriculture's Awakened
Supremium.

### Breathing on the Moon

Stellaris lets players breathe off Earth only in its own Space Suit (all four pieces, with air in the helmet's Oxygen
Module) or in a sealed room an Oxygen Distributor fills. Anyone else takes a quarter of a heart of damage a second.
Nothing fills the helmet by itself, not even on Earth: the Electrolyzer's oxygen slot or a Distributor's bottom slot
fills it, or a Fluid Cell of oxygen right-clicked while it's worn. Chapter 8's Air for the Suit quest teaches it before
the Rocket, which depends on it. The
companion mod gives the MekaSuit two tiers of **Space Module** (`compat/mekanism/SpaceModule`), MekaSuit modules that
fit every piece, the Eternal Armor's too, since it's a MekaSuit underneath. The suit breathes only with a module in all
four pieces, and as well as its worst piece; an Advanced Space Module counts as either tier. A suit can mix MekaSuit and
Eternal pieces. A space suit has to be whole: one piece can't breathe for the rest, so no Relic and no single piece
gives air.

Stellaris checks for air once a second; each check is a breath, two while sprinting (as Stellaris's suit uses twice
the air then), and the suit pays for it instead of taking the damage.

| Tier | Recipe (crafting table) | Air |
|---|---|---|
| Space Module | A whole Stellaris Space Suit (all four pieces, with or without modules fitted), four Module Bases and an Electrolytic Core make four | A tank in the helmet: **30 minutes** of air. It refills in half a minute once Stellaris stops finding the wearer short of air (on Earth, or in a room an Oxygen Distributor fills). The MekaSuit HUD shows what's left, and warnings show at 60, 30 and 10 seconds |
| Advanced Space Module | Two Space Modules, four desh ingots, two HDPE sheets and a polonium pellet make one, so a whole suit takes eight Space Modules: two Stellaris suits | Made from power: **4,000 J a breath**, from whichever piece holds the most. A MekaSuit piece with no Energy Units holds 16 MJ, so a full suit makes about four and a half hours of air, and with the Dynamo Heart topping it up, as long as it gets power |

- **The first tier needs no trip to the Moon,** only the Stellaris suit, which goes into the MekaSuit. The second
  takes desh, which is mined only on the Moon, so players make at least one trip there first, in Stellaris's suit or on
  the first tier's tank.
- **An Advanced suit without the power can't breathe,** and its wearer takes the damage like anyone else. In the
  Breach, where Entropy drains worn gear, the Dynamo Heart keeps the air coming as well as the armor.
- **The numbers to tune in play** are constants in the code: the tank (`TANK`), its refill (`REFILL`) and the cost of
  a breath on power (`ENERGY_PER_BREATH`).
- **Dying off Earth:** the suit stays in the grave, and the player respawns at home with a Grave's Key (Corail
  Tombstone). Crafted with an ender pearl, the key takes them back to the grave; sneaking on it puts the armor back
  on (Tombstone's default), with about 40 seconds of air to spare at 20 health.
- Beyond the Sky's Space Modules and Advanced Space Modules quests each ask for four.
- **The Eternal Armor breathes the same way,** with a Space Module in every piece (see
  [The Eternal Armor](#the-eternal-armor)). On Advanced Space Modules it pays for its air from whichever piece holds
  the most power, usually the chestplate's shield: 1,600 FE a breath, next to nothing beside a hit.
- **The shield doesn't stop suffocation:** when a suit runs out of air, its wearer takes the damage however full the
  Eternal Armor's shield is. The air runs out inside the suit, so there's nothing outside for the shield to turn aside
  (`armor/EternalShield.java` lets `stellaris:oxygen_deprivation` through).

### Health

Baubley Heart Canisters add hearts. Each canister is an optional quest in the chapter where its materials come
together:

| Canister | Needs | Chapter |
|---|---|---|
| Red | A canister (iron and a bone), a red heart (from pieces that hostile mobs drop), a Relic Apple (an apple, two diamonds, two emeralds) and a wither bone | Ember and Steam, where wither skeletons drop the bone |
| Yellow | The red canister, a yellow heart (bosses drop it) and an enchanted golden apple | The Wyrm's Hoard: the Ender Dragon |
| Green | The yellow canister, a green heart (dragons drop it), a nether star and a shulker shell | Half-Life, after the Wither |
| Blue | The green canister, a blue heart (the Warden drops it), a block of netherite and an amethyst shard | The Deep Archive |
| Soul | The blue canister and a totem of undying, at a smithing table | Any time after |

### The Utheric Infection

The Undergarden's infection fills a bar of 20 in the Depths (about six minutes, two and a half in the Infected Depths,
and rotspawn hits add to it) and falls by one every 20 seconds elsewhere. As The Undergarden ships its cures, eating a
plain Rogdorium crystal clears the bar, while a Rogdorium Infused Underbean, which costs an underbean and a rogdorium's
worth of the Infuser's fuel, takes off 0.7. John's call: the bean is the cure. The companion mod
(`compat/undergarden/InfectionCures`) makes one bean clear the bar, edible even on a full stomach, and takes the
Rogdorium crystal and nugget off the menu (and their "Soothes Utheric Infection" line with it). A Rogdoric Gronglet
still clears it, and rogdorium-infused armor still slows it. The Purity Censer ends it.

### The mining dimension

A world for mining and solar power, built by the companion mod (not copied from ATM's):

- Superflat: solid from bedrock up to Y 200, deepslate below Y 0 and stone above, under three layers of dirt and a
  layer of grass. No caves, lakes, structures or trees.
- Ores where they generate in a normal overworld, including the mods' (Mekanism, Mystical Agriculture). No Nether or
  End ores. Its one biome counts as an overworld biome, which is what brings the mods' ores; that would bring
  Integrated Dynamics' Menril trees too, so a biome modifier takes them out. Ice and Fire keeps sapphire to snowy
  biomes, so the mod adds this one to its list. Mobs spawn in the dark as they do underground at home.
- Always noon. The dimension has no clock, so the sun stays overhead and the sky at full light; solar panels (Powah's
  and Mekanism's both check the sky's brightness) make power around the clock. A mixin keeps the overworld's rain out,
  which would otherwise darken the sky. (Freezing the clock instead, as the Nether does, would make the game treat the
  sky as never bright.)
- The **Mining Teleporter** takes players there and back: a diamond pickaxe in four ender pearls, with five Refined
  Obsidian Ingots. It's a thin pad on the ground, two pixels tall (a bronze-rimmed slate deck with a glowing teal ring
  and lens, drawn in `teleporter_art.py`), and players arrive standing on it. Right-clicked anywhere else, it sends a player to the same X and Z in the mining dimension, onto a
  teleporter already near there or a new one it builds on the surface (one it builds drops nothing when broken, so
  trips can't make more). Right-clicking one in the mining dimension sends the player back onto the teleporter they
  left by, or to world spawn if that one's gone.
- It opens in Half-Life, so players can build their fission reactor there, where a meltdown or leaked radiation
  can't reach their base.

### Durability

Every tier lasts longer than the one before it, tools and armor alike (John's numbers for the tools). A tier's tools
(its sword, pickaxe, axe, shovel, hoe and spear, and the mods' battleaxes, sickles, scythes, shears, bows, crossbows and
fishing rods) share one number. Each armor piece gets the share of it that iron's has of iron's tools: iron's armor
multiplier, 15, over its tools' 250, so a tier's multiplier is its tools' durability times 0.06, times vanilla's 11, 16,
15 and 13 for the helmet, chestplate, leggings and boots. A chestplate lasts about as long as its tier's sword.

| Tier | Tools (was) | Helmet / chestplate / leggings / boots (was) |
|---|---|---|
| Copper | 200 (190) | 132 / 192 / 180 / 156 (121 / 176 / 165 / 143) |
| Iron | 250 | 165 / 240 / 225 / 195 |
| Cloggrum | 500 (288) | 330 / 480 / 450 / 390 (220 / 320 / 300 / 260) |
| Forgotten (tools only) | 1,000 (1,872) | |
| Utherium | 1,250 (1,248) | 825 / 1,200 / 1,125 / 975 (330 / 480 / 450 / 390) |
| Diamond | 1,750 (1,561) | 1,155 / 1,680 / 1,575 / 1,365 (363 / 528 / 495 / 429) |
| Netherite | 2,250 (2,031) | 1,485 / 2,160 / 2,025 / 1,755 (407 / 592 / 555 / 481) |
| Inferium | 3,000 (2,000) | 1,980 / 2,880 / 2,700 / 2,340 (440 / 640 / 600 / 520) |
| Prudentium | 4,000 (2,800) | 2,640 / 3,840 / 3,600 / 3,120 (660 / 960 / 900 / 780) |
| Tertium | 5,000 (4,000) | 3,300 / 4,800 / 4,500 / 3,900 (880 / 1,280 / 1,200 / 1,040) |
| Imperium | 6,000 | 3,960 / 5,760 / 5,400 / 4,680 (1,540 / 2,240 / 2,100 / 1,820) |
| Supremium | 7,000 (unbreakable) | 4,620 / 6,720 / 6,300 / 5,460 (3,080 / 4,480 / 4,200 / 3,640) |
| Dragonsteel | 8,000 | 5,280 / 7,680 / 7,200 / 6,240 (1,760 / 2,560 / 2,400 / 2,080) |
| Atomic Disassembler, Meka-Tool, MekaSuit, the Eternal gear | Run on power, and don't wear | |

*Built* (`item/Durability.java`): like the armor's and swords' other numbers, it changes the items' default components,
so gear already made changes too and keeps its wear. Supremium's gear, unbreakable in Mystical Agriculture, wears out
like the rest. Other metals keep their mods' numbers: wood, stone, gold, awakened supremium, the Undergarden's cloggrum
shield and Ice and Fire's own copper armor.

## The endgame gear

All power figures below are drafts, written against a reference plant of **15M FE/t** (18 billion FE a minute):
what a straightforward Mekanism fusion reactor makes. A well-designed one can approach 100M FE/t, and then everything
below runs about seven times faster, which rewards a better build. Confirmed in play: Modern Mekanism 10.8.6's fusion
reactor at injection rate 98, without water cooling, makes 19.6M FE/t on its own defaults (the pack sets none), a little
over the reference, so one reactor runs everything here and the figures stand.

At 98 the reactor burns 49 mB of deuterium and 49 mB of tritium a tick, which it takes separately through its ports.
An Electric Pump with a Filter Upgrade makes 10 mB of heavy water a run (Mekanism's heavyWaterAmount), every 19 ticks
bare and every tick with all eight Speed Upgrades (seven gives every other tick), so five full pumps feed it. John's
finding, now in the Fusion quest: every machine in the fuel plant that takes upgrades needs all eight Speed and all
eight Energy Upgrades to keep up. The Solar Neutron Activator takes none and stops at night, so tritium wants a tank.

### The Eternal Forge

A 3×3 multiblock. Its front face is nine **Relic Mounts** in a 3×3 grid; a Relic placed on a mount shows on its face,
the way an item frame shows an item. Inside, it's a **3×3 crafting grid that runs on FE**: lay a recipe in the grid,
press **Craft**, and when the Forge has the recipe's power it uses up one of each item in the grid and puts what it
made in the output, to be taken out. It stores power ahead, up to 36 billion FE (the dearest recipe, the Eternal
Blade), whenever it's whole, so a craft whose power is stored is done the moment Craft is pressed; otherwise the arrow
fills as the power comes in. (John's call: at first it took power only while crafting, and an idle Forge that refused
power looked broken.)

- **Power in on the left,** through the Power Port. There is no cap on input: the more FE per tick, the sooner it's done.
- **One Forge Interface on top,** for pipes and Iron Vault: it puts items into the grid and takes what the Forge made
  out of the output, and a redstone pulse on it presses Craft (see [Automating it](#automating-the-forge)).
- **Nothing starts on its own.** A recipe in the grid waits for Craft or a pulse, so an ingot laid in the wrong place
  is never used up by accident: it just isn't a recipe. Each press makes one, up to what the grid holds the ingredients for; presses wait while the output has no
  room for what the grid makes, and are dropped as soon as the grid stops holding a recipe.

It only works with a full set of Relics in its mounts. Mounted Relics are never used up (see
[Two sets of Relics](#two-sets-of-relics)). Its recipes (`I` an Eternium Ingot; the costs are drafts, in minutes of the
reference plant):

| Makes | Grid | From | FE |
|---|---|---|---|
| **8 Eternium Ingots** | `N N N` / `N B N` / `N N N`: an Eternium Blend (B) among eight netherite ingots (N) | | 36 billion (2 minutes) |
| **Relic Core** | The nine Relics, in chapter order, as the Blend's squares and the mounts read | | 36 billion (2 minutes) |
| **Eternal Crown** | `I I I` / `I H I` / `. R .`: the MekaSuit helmet (H) under five ingots, the Relic Core (R) below | The helmet | 18 billion (1 minute) |
| **Eternal Chestplate** | `I B I` / `I I I` / `I I I`: the MekaSuit bodyarmor (B) in the chestplate's gap | The bodyarmor | 18 billion (1 minute) |
| **Eternal Leggings** | `I I I` / `I P I` / `I . I`: the MekaSuit pants (P) in the leggings' gap | The pants | 18 billion (1 minute) |
| **Eternal Boots** | `I . I` / `I M I`: the MekaSuit boots (M) between them | The boots | 18 billion (1 minute) |
| **Eternal Blade** | `I` / `I` / `M`: two ingots on a Meka-Tool (M), the top of [the sword chain](#the-sword-chain) | The Meka-Tool | 18 billion (1 minute) |
| **Eternium Pickaxe** | `I I I` / `. N .`: three ingots over a netherite pickaxe (N), where its sticks would be | The netherite pickaxe | 18 billion (1 minute) |
| **Eternium Axe** | `I I` / `I N`: three ingots round a netherite axe (N) | The netherite axe | 18 billion (1 minute) |
| **Eternium Shovel** | `I` / `N`: an ingot over a netherite shovel (N) | The netherite shovel | 18 billion (1 minute) |

The armor's Eternium counts are vanilla armor's (5, 8, 7, 4), and each piece's MekaSuit piece fills the gap vanilla's
shape leaves. A pattern smaller than the grid can go anywhere in it, as at a crafting table. The armor's cost is in its
Eternium and the MekaSuit under it: forging the pieces is a step, not a wait. A full set and the Blade take 234 billion
FE from Blends to Blade (four Blends, for 32 ingots), 13 minutes of the reference plant (about 2 at 100M FE/t).

*Built* (`forge/EternalForgeBlockEntity.java`, `recipe/ForgingRecipe.java`, recipes in
`data/eternalblade/recipe/forging/`, written by `gen_data.py`): each recipe is a data file (`eternalblade:forging`) with
its pattern, result and FE, so a new one needs no code. A recipe made **from** an item keeps what that carried: an
Eternal Armor piece keeps its MekaSuit piece's modules and their settings, its tanks, its enchantments (see
[the armor chain](#the-armor-chain)) and its name, and its power goes into the piece's own charge, or the shield's on the
chestplate (`armor/EternalMekaSuit.java`); the Blade is a Meka-Tool underneath, and keeps its Meka-Tool's
modules and their settings, enchantments, name and power, in its own charge (`item/EternalMekaTool.java`); an Eternium
tool keeps its netherite tool's enchantments and name, but not its wear. Modules what it makes doesn't take (Energy Units; and on the Blade the digging ones and Attack Amplification, see
[The Eternal Blade](#the-eternal-blade)) come back into the grid, where the MekaSuit piece or Meka-Tool was. A Blade is
forged without an Arc Blade Unit. JEI has a page for the Forge's recipes (`client/jei/`), with a button that lays a recipe in the grid.

#### Automating the Forge

The **Forge Interface** is the Forge's one way in and out for pipes and Iron Vault. Its item handler has ten slots:
**0 to 8 are the grid in reading order** (top-left to bottom-right, as the screen shows it), which take the Forge's
ingredients in and give nothing back, and **9 is the output**, which gives up what the Forge made and takes nothing. A
grid slot holds a stack of one item, so a batch can be delivered ahead. A **rising redstone signal** on the Interface is
a press of Craft: each rising edge is one craft, and a signal that stays on doesn't repeat.

For **Iron Vault**, the Forge asks for one thing, through the block tag `ironvault:keeps_pattern_layout` (which lists
the Interface): put each of a pattern's items in the slot it has in the pattern, instead of the first slot that takes
it. Iron Vault's patterns already keep their nine inputs in grid order; only its delivery merges them. With that, and
a redstone pulse after each delivery (an option for Iron Vault's Pattern Provider), a Pattern Provider on the Interface
lays the Blend among its eight netherite ingots, pulses, and takes the Eternium back out: it already collects the
results it's waiting for. *Built in Iron Vault 0.6.2* (github.com/jdelano/ironvault, tag `v0.6.2`): tick **Blocking** and **Redstone pulse**
in the Pattern Provider's window (one weak pulse, 2 ticks on and 2 off, toward the machine after each batch), and JEI
encodes a Forge recipe into a pattern with its layout. Iron Vault's own end-to-end run filled a request for three
Eternium Ingots this way. The pack gets Iron Vault from CurseForge (`mods/iron-vault.pw.toml`), and test profiles get the
newest build from Iron Vault's `downloads` branch (`update-profile.sh`).

*Built* (`forge/`): a 3×3×3 cube of 27 blocks, seen from the front (the mounts' side):

| Block | How many | Where | Recipe |
|---|---|---|---|
| Relic Mount | 9 | The whole front | Forge Casing, a Glow Item Frame and an Echo Shard |
| Forge Casing | 14 | Everywhere else | 4 netherite ingots, 4 refined obsidian ingots and an Ultimate Control Circuit, making 4 |
| Forge Power Port | 1 | Middle of the left side | Forge Casing and an Ultimate Universal Cable |
| Forge Interface | 1 | Middle of the top | Forge Casing, a Hopper and a Dropper |
| Eternal Forge (the panel) | 1 | Back of the right side | The Forge's plans, Forge Casing and an Ultimate Control Circuit; the plans come back, like a Schematic |
| Block of Nether Star | 1 | Hidden in the middle | 9 nether stars |

A whole Forge takes 26 casings (7 crafts: 28 netherite and 28 refined obsidian ingots, 7 circuits). Its blocks are
drawn by hand in `tools/gen/forge_art.py` in the Eternal Armor's palette (blackened steel, bronze rivets, violet seams),
each with a glow layer the models draw at full brightness once the Forge is whole.

- **Building it:** the panel checks the cube once a second, in whichever of the four ways round it fits, so the parts
  can be set down facing any way. Once it's whole, it turns each part to face its way, lights them, and plays a
  beacon's sound; breaking any part puts it out again. Using the panel opens the Forge, or, until the cube is whole,
  says how many blocks are wrong and which block goes where.
- **The mounts:** use one with a Relic to set it in place, where it shows like an item in a frame (glowing on a whole
  Forge); use it with an empty hand to take it back, so the Forge can be moved. Any Relic goes on any mount;
  the Forge needs the nine different ones. Breaking a mount drops its Relic.
- **The screen:** the 3×3 grid, an arrow filling with the craft's charge, and the output in a bronze frame, which shows
  faintly what the grid makes while it's empty; the **Craft** button, which works once the grid holds a recipe the
  output has room for; what it's doing (ready, forging and how many more presses wait, or no room); the charge as a
  violet bar in billions of FE, the FE a tick coming in, the time left at that rate, and the Relics mounted.
- **Power and items:** the Power Port takes FE with no cap and the panel counts it in 64 bits, taking power only while
  it's crafting and only what the craft still needs (none with nothing to do, so no power is wasted; FE already in stays
  if the work stops). The Interface lets in only items some forging recipe takes. Breaking the panel drops what's in
  it. A Forge built before the grid needs its two hatches swapped for an Interface and a Forge Casing; what its hatches
  held goes into the grid (or drops) the first time it ticks.

### Eternium

**The recipe is unlocked chapter by chapter.** The **Eternium Blend** is a 3×3 shaped recipe with one component from
each chapter, and each chapter's Codex page reveals one square. The Blend is hidden in JEI, so by the end of chapter
9 the Codex is the only place the full pattern exists. The 3×3 Blend mirrors the 3×3 Forge.

**The quests never give a square away** (John's call). Each chapter has an optional side quest for producing its
component (a guardian farm, Forgotten Seeds, keeping a few totems, a blaze farm, a shulker farm, the polonium
pellet, a charged pearl farm, sculk by a mob farm), so a player who builds them is ready when the Codex shows the
square. But each one stands on its own reason (sea lanterns, Eyes of Ender, shulker boxes, experience) and never names
the Codex or the Blend. Where it can, it hangs off the quest where the item first comes up rather than the vault, so it
doesn't read as the vault's reward. The one exception is chapter 2's Forgotten Seeds, which John put on the main line
before the vault, so they don't get forgotten: Resource Seeds, Cloggrum Seeds, Forgotten Seeds, then the vault. The
Forgotten Guardian, whose nuggets the seeds take, was on that line too, but it has to come earlier
(see [The pickaxe chain](#the-pickaxe-chain)).

Every component is something a chapter teaches players to produce, so the Blend can be automated, not just
scavenged. The companion mod's recipe:

| Square | Chapter | Component |
|---|---|---|
| 1 | Salt and Iron | Prismarine Crystals (a guardian farm) |
| 2 | Root and Rot | Forgotten Nugget (a Mystical Agriculture farm of Forgotten Seeds, below) |
| 3 | The Shrouded Manor | Totem of Undying (the Evoker data model; eight to a Prediction) |
| 4 | Ember and Steam | Blaze Powder |
| 5 | The Wyrm's Hoard | Shulker Shell (a shulker farm) |
| 6 | Half-Life | Polonium Pellet (fission waste) |
| 7 | Halcyon | Charged Ender Pearl (a charged enderman farm in a Weather Controller's thunderstorm chunk) |
| 8 | Beyond the Sky | Antimatter Pellet (SPS) |
| 9 | The Deep Archive | Sculk, from a sculk catalyst farm |

**Forgotten Nuggets** come only from the Forgotten Guardian (4 to 16, and there's one to a catacomb, which never
comes back) and the catacombs' chests, too few for every Blend. So the companion mod adds a tier 1 Mystical
Agriculture crop for them, beside its cloggrum crop (`compat/mysticalagriculture/EternalBladeCrops.java`, through
Mystical Agriculture's plugin API): Forgotten Seeds are a Prosperity Seed Base with four Inferium Essence and four
Forgotten Nuggets on the Infusion Altar, and eight Forgotten Essence in a ring make four nuggets, a nugget for every two
essence, as each Blend takes one. Mystical Agriculture makes the crop, the seeds, the essence and the seeds' recipe
itself, and draws them with its blank models tinted in the nuggets' teal; the essence's recipe is in
`tools/gen/gen_data.py`. Chapter 2's Forgotten Seeds quest comes after Cloggrum Seeds, and the vault waits for
it. It replaced the Gloomgourd,
which grows wild all over the Undergarden.

**Why not netherite alone:** by chapter 9, Mekanism ore processing makes netherite routine, so a netherite-only
recipe puts the whole cost on power. The Blend adds a cost from every chapter, keeps the Codex reveal meaningful,
and the antimatter in it makes it genuinely expensive.

**A Blend makes eight ingots** (John's call, from play). At one apiece an ingot took an antimatter pellet and a polonium
pellet, which come to 110,000 mB of nuclear waste, or about 110 uranium ingots, even with the pack's cheaper SPS: some
3,600 uranium for one player's armor, Blade and Paxel (33 ingots), so the finale was a wait on fissile fuel. At eight, it
takes five Blends: every chapter's component is still needed, five times over instead of 33.

**How much Eternium (draft):**

| Item | Eternium Ingots |
|---|---|
| Eternal Crown | 5 (plus the nine Relics) |
| Eternal Chestplate | 8 |
| Eternal Leggings | 7 |
| Eternal Boots | 4 |
| Eternal Blade | 2 |
| Fold Gate (16 frame blocks, the controller's included, 2 ingots each) | 32 |
| **Total** | **58**: eight Blends, 16 minutes of the reference plant (under 3 minutes at 100M FE/t) |

Each Eternal piece also takes the matching **MekaSuit** piece, which fits the armor inheriting every MekaSuit perk,
and keeps its enchantments. Each piece is a MekaSuit underneath (see [The Eternal Armor](#the-eternal-armor)), so it
keeps the MekaSuit piece's modules, tanks and power too (see [The Eternal Forge](#the-eternal-forge)).

### The Eternal Armor

The **Eternal Crown** is the helmet; Eternium makes the chestplate, leggings and boots. The full set gives:

- **Creative flight.**
- **A MekaSuit underneath.** *Built* (`armor/EternalMekaSuit.java`, `armor/EternalArmorItem.java`): each piece is a
  MekaSuit piece in Eternium. It goes in Mekanism's Modification Station and takes every module its MekaSuit piece
  takes (Mekanism's, Mekanism Generators' and the Space Modules), and they work as they do in a MekaSuit, with its HUD,
  mode keys and tanks (the chestplate's hydrogen for the Jetpack Unit, the Crown's nutritional paste). So the set gives
  what a fully upgraded MekaSuit does (radiation immunity, breathing under water and off Earth, removal of harmful
  effects, night vision, auto-feeding, speed, jump boost and step assist, no fall damage, an item magnet and frost
  walking) once those modules are fitted. Where it differs from a MekaSuit:
  - **Its look and numbers** are its own (below), not the MekaSuit's.
  - **Its power is its own:** the modules run on the piece's charge, a billion FE, and on the chestplate on the
    shield's, so the chestplate's modules wear the shield down a little (see the shield, below). Energy Units don't
    fit, since they'd add nothing. Only the modules draw on that power; nothing else takes it out.
  - **The shield takes the place of the MekaSuit's own damage absorption.** A powered MekaSuit soaks up a share of
    each hit on its power before armor (all of it, for a whole suit); an Eternal piece soaks up none, so every hit
    reaches the shield. Modules that turn damage aside, such as the Inhalation Purification Unit against magic, still
    do.
  - **The Gravitational Modulating Unit** fits the chestplate, but Mekanism lets only its own chestplate fly with it.
    The Crown gives creative flight anyway.
  - **Mekanism is a required mod** of the companion mod now, and the armor builds on Modern Mekanism's own classes, not
    only its API, so an update to Mekanism can break it. Check the armor (the Modification Station, a module or two,
    the shield) after updating Mekanism.
- **All nine Relic perks**, through the Crown. *Built* (`relic/CrownPerks.java`): a player wearing the Crown has every
  Relic's perk, as though all nine were in their Curios slots, in every dimension (the Fold included, where each
  Relic counters one of Entropy's weapons) and without the other three pieces. It opens every vault door and takes the
  Maelstrom's heart, as the matching Relic does. Wearing a Relic as well changes nothing, except that the Astrolabe's
  swim speed and underwater mining speed add to the Crown's. The Dynamo Heart's part works through the Uplink, as it does for the Relic (see the shield, below).
- **The same defense everywhere:** once built, the armor should feel all-powerful, like Modern Industrialization's
  Quantum Armor in ATM 10, and damage works the same way in every dimension. A player in the full set takes every hit
  on the shield first (below), and nothing gets past it, from any source but a suit out of air, until it's drained. Nothing in the
  Overworld comes close to draining it, so there the set feels invincible; Entropy and its constructs drain it in a
  handful of hits. Once it's empty, the armor protects about as well as dragonsteel did in the chapters before, so
  Entropy's hits hurt. (It used to make its wearer unhurtable outside the Fold instead, the way creative mode does;
  John replaced that with the shield everywhere.) Without its shield it's like a MekaSuit out of power, which is only
  netherite-strength armor (Mekanism's default, 20 armor and 12 toughness for the set), except that the Eternal Armor's
  own stats are still the best plain armor in the game. *Built* (`armor/EternalArmor.java`): what the shield can't cover,
  or everything with any piece off, is worked out as for any armor: the set has 40 armor and 24 toughness (6, 16, 12 and 6 armor and 6
  toughness a piece), each piece a point of each above its dragonsteel counterpart (5, 15, 11 and 5; 5), so it's never
  a step back. Against hits the size of the chapters' it cuts no more than dragonsteel (both reach the 80% most armor
  can); against far bigger ones it holds up better (a 200-damage hit: 60% cut, to dragonsteel's 30%), which matters
  when setting Entropy's damage. The shield (below) stands in front of all this. Only players get the shield: a mob
  that picks up the pieces wears them as armor.
- **An energy shield** that absorbs Entropy's attacks. It is charged wirelessly: the **Uplink**, a block from the
  companion mod, takes any FE fed into it and sends it to the bound player's Eternal gear in any dimension (the Dynamo
  Heart in the Crown is the receiver). Entropy hits hard enough to drain a full shield in a handful of hits, and the
  shield recharges at most 25 points a second, which takes 6.25M FE a tick flowing into the Uplink: so surviving the
  fight takes the power for that, alongside the Gate's, and staying out of the worst of Entropy's attacks, since no
  amount of power keeps up with a player who stands in them. Powering it is the last build challenge: fusion,
  fission turbines, Powah reactors, or all of them.
  *Built* (`armor/EternalShield.java`, `power/`; all the numbers are drafts):
  - **The shield** is FE kept on the Eternal Chestplate: **1,000 points of damage, 5,000,000 FE a point**, so five
    billion FE full. A player in the full set takes every hit on it first, in every dimension: each point of damage a
    hit does, before armor, costs a point, and only what it can't cover reaches the armor, which takes its usual share
    of that. Nothing gets past it until it's drained: blows, arrows, blasts and fire, and what goes through armor too
    (falls, drowning, starving, poison, wither, the void; `/kill` empties it and kills anyway), all but suffocating
    off Earth, which it lets through (see [Breathing on the Moon](#breathing-on-the-moon)). Entropy's first eight
    weapons never reach it, since the Crown stops them first; the Verdict's billion damage does, and empties a full
    shield before the Crown's Locket perk brings the player back. **A hit it takes whole doesn't shake its wearer**
    (John's call, after the MekaSuit's): no red flash or tilt of the view, no cry, no knockback, no blast's push
    (`mixin/entity/LivingEntityShieldMixin`). The hit still counts as landed, where a MekaSuit cancels it, so
    Entropy's grabs and throws and the arcs' paralysis still take hold; the hit that empties the shield is felt in
    full. It soaks hits at the armor step of the damage, which every hit passes through, so the moment's grace after a
    hit works as usual. A hit on it throws pale blue sparks and sounds the shield's own note, a thump and a diving
    tone with static running off it (`tools/gen/sounds.py`, made from scratch). It's louder the harder the blow, and
    its pitch falls with the charge, an octave from full to empty, so its wearer hears it wearing down (John's call);
    when it empties it breaks with a crack and says so. A slam (200) costs a fifth of it, a
    construct's hit (120 to 150) about a seventh. The chestplate shows the charge as a bar under its icon and a
    tooltip line, and while the full set is on, a pale blue bar just over the armor row shows it, pulsing below a quarter,
    with a shield and its points left beside it (`client/ShieldHud.java`). Mekanism's own MekaSuit energy bar is hidden
    then: each piece is a MekaSuit piece underneath, so it showed the power of all four added up, five-eighths of it the
    shield's, and looked like a second shield (John asked which was which).
  - **The Uplink** is a block (`power/UplinkBlock.java`), bound to whoever places it (one a machine placed is bound to
    the first player who uses it). It takes FE on every side with no cap and puts it straight into its owner's
    **reserve** (`UplinkReserves`, saved with the world), which holds up to **twenty billion FE** (enough to fill the
    shield and charge the rest of the Eternal gear; it was two billion, too little for a five-billion shield); every Uplink a player
    owns feeds the same reserve. It takes only what the reserve has room for, so once the reserve is full the power
    stays in the base (an Induction Matrix is the real bank). Using it shows whose it is, the reserve and the FE a
    tick coming in. Its chunk must be loaded. Recipe: a Flux Controller with a Teleportation Core, two Flux Plugs,
    four Ultimate Control Circuits and an Energy Tablet.
  - **The Dynamo Heart** (worn, or in the Crown; `power/DynamoHeart.java`) draws on the reserve every tick, in any
    dimension: first to fill the shield, if the chestplate is on, then to charge powered gear worn or held (the armor
    slots, the off hand and the selected slot: a MekaSuit, say, and the rest of the Eternal gear and the Blade). The
    shield refills at most **25 points a second** (6.25M FE/t), however much power there is (John's call, after his
    son fought Entropy on a creative energy cell and took nothing but the Verdict): it used to refill as fast as power
    arrived, and with no limit from the reserve, so a creative power source, a full reserve (three more shields) or
    the Eternium Generator's 100M FE/t (400 points a second) outran anything Entropy could do. Now the shield runs
    down while its wearer trades blows (Entropy's slam alone is 200 every few seconds) and builds back once they get
    clear; power beyond the limit stays in the reserve for later.
  - **Every piece shows its power** (`power/GearPower.java`): a pale blue bar under its icon, as a powered item's,
    and a line in its tooltip. The chestplate's is the shield's charge (5B FE); the Crown, leggings, boots, Blade and
    Eternium Paxel each keep **a billion FE** of their own. The Blade's pays for its Arc Blades (ten when full) and its
    modules, the Paxel's for its digging; the armor's runs its MekaSuit modules (the chestplate's run on the shield's
    charge). Each but the chestplate takes FE from anything that charges items (a
    Mekanism chargepad, an energy cube's charge slot) as well as from the Heart, and gives none back (only the armor's
    own modules draw on it), so the Breach's drain and discharge slots can't take it. The shield takes FE only from
    the Heart, so a charger fed by creative power can't get round its limit.
  - Testing commands (game masters): `/eternalblade shield fill|empty [players]` and
    `/eternalblade uplink fill|empty|info [players]`.

**Its look** is drawn by hand, pixel by pixel, in `tools/gen/eternium_art.py` (called by `gen_textures.py`), after
John's concept sheet and his sample of the helm, in a dark, regal palette: blackened steel plate, deep royal-blue
pauldrons and thigh plates, bronze trim and belt, a bronze-framed violet gem on the chest and violet seams down the legs. The Crown is
a great helm with a crest running over its top and down its face to the black T of its visor (a slit two pixels tall that
stops short of the helm's edges, black across its top row, an eye glowing violet near each end of its bottom row; a dark mouth runs down between the cheek plates), bronze straps with rivets down its sides, and nine bronze points tipped with violet standing on a bronze
circlet, one for each Relic fused into it. The other pieces' icons keep the shapes of vanilla armor's. The worn textures are the `eternalblade:eternium` equipment asset; the
Crown's crest and points are real geometry, a model of its own (`client/CrownModel.java`) wrapped around whatever helmet
model the wearer has.

### The Eternal Blade

- The only weapon that can hurt Entropy.
- **A hit does 10,000 damage, and an Arc Blade 15,000,** everywhere. Blade damage ignores armor and Protection, so
  all of it lands. *Built (melee):* the hit is its own damage type, `eternalblade:eternal_blade`, tagged
  `bypasses_armor`, `bypasses_enchantments` and `is_player_attack`. The attack damage attribute caps at 2,048, so the
  Blade adds the damage to the hit itself, scaled by the attack's recharge like any weapon's (a critical hit is 1.5×,
  15,000). It swings at a sword's speed, 1.6. Only a player wields it so; a mob holding it hits bare-handed. The toughest mobs found in the pack so far have hundreds of health, not thousands (the Warden has
  500, Ice and Fire's Dread Queen 750), so outside the Fold the Blade kills anything in one hit, the way Modern
  Industrialization's Quantum Sword did in ATM 10. Only Entropy's constructs stand up to it: they're built to take
  two to five hits (see [Entropy's creatures](#entropys-creatures)).
- **In the Fold it meets its match:** Entropy has about **1,000,000 health** (a draft), about a hundred hits, so
  there the Blade feels about as strong as dragonsteel did against the bosses before it.
- **A Meka-Tool underneath, and a sword** (John's idea): it's forged from a Meka-Tool and keeps its modules, but it's a
  sword: it sweeps, takes a sword's enchantments, swings at a sword's speed and cuts rather than digs (it mines as a
  sword does, cobwebs fast and little else). So the Meka-Tool's digging modules come back out when it's forged, as
  items: the Excavation Escalation, Vein Mining, Blasting, Silk Touch, Fortune, Farming and Shearing Units. So do the
  Energy Unit (its power is its own charge) and the Attack Amplification Unit (a few points on a 10,000-point hit are
  nothing). It keeps the rest, at the Modification Station like any Meka-Tool's: the Teleportation Unit, which on the
  Blade teleports on a sneaking right-click, and any module another mod adds. *Built:* `item/EternalMekaTool.java`.
- **Arc Blade (secondary fire):** a right-click throws a spinning arc blade in the direction the player is looking. It
  has a cooldown between shots and each shot draws FE through the Uplink. Arc Blade hits count as Blade damage. It
  comes from the **Arc Blade Unit**, a Mekanism module only the Blade takes (`item/ArcBladeUnit.java`): with none
  fitted, or switched off, it throws nothing. Units stack, up to four, and each one more shortens the rest between
  throws (John's call): 1.5 seconds with one, 0.75 with two, 0.5 with three, 0.4 with four. A Blade is
  forged without one, so the first unit is made and fitted like any other module (John's call; the Forge used to fit
  one, and a Blade given one then keeps it). A unit is finale-tier: a Module Base, two Eternium
  Ingots, four Charged Ender Pearls, a Teleportation Core and an antimatter pellet (it took four pellets before a Blend
  made eight ingots).
  *Built:* the Arc Blade (`entity/ArcBlade.java`) is a crescent about a block and a half across, silver-edged and
  violet (drawn in `eternium_art.py`), that spins as it flies straight at 2 blocks a tick for 30 ticks (60 blocks),
  leaving violet motes. It cuts through every creature in its path, each one once, for 15,000 Blade damage (the same
  damage type as the melee hit, so the same death message), but never the thrower, its mount or its tamed animals,
  and breaks on the first solid block. It's thrown with a right-click rather than a key of its own because the likely
  keys are taken in the pack (R alone is bound by Iris, Building Gadgets, Crystalix and Ice and Fire, and every mod
  bound to a key acts on it), and a right-click on a door, chest or villager still does that instead. The cooldown is
  1.5 seconds with one unit (a draft), shown on the hotbar like an ender pearl's; it doesn't slow the Blade's swing. Each throw takes
  **100M FE** (a draft: a tick of a well-built plant) from the Blade's own charge, a billion FE when full, which the
  Dynamo Heart refills from the Uplink while the Blade is in hand; with less, nothing is thrown and the game says why
  (in creative, throws are free).
- **Its death message:** "*X* met eternity with the help of *Y*'s Eternal Blade", for a hit or an Arc Blade.
- **Its look** is drawn by hand in `eternium_art.py` too: a long blade, steel and royal blue with a violet fuller, a
  straight bronze crossguard, a grip three wraps long and a bronze pommel, the guard and pommel each set with a violet
  gem; held like a sword. **It glimmers** every few seconds: a violet pulse runs up the fuller, the point flares and
  sparks fly off the edges (an animated texture, two glimmers at uneven gaps).

### The Eternium tools

John asked for an Eternium pickaxe, shovel and axe, and a paxel like ATM 10's. *Built* (`item/EterniumTools.java`,
`item/EterniumPaxelItem.java`, `item/EternalMekaTool.java`); all optional: nothing in the fight needs them.

- **The Eternium Pickaxe, Axe and Shovel** are forged in the Eternal Forge, each from the tool before it and Eternium
  Ingots in the vanilla tool's shape, the old tool where the sticks would go (three ingots, three, one; 18 billion FE
  each; see [The Eternal Forge](#the-eternal-forge)): the pickaxe from a dragonsteel pickaxe of any element, the top of
  [the pickaxe chain](#the-pickaxe-chain), the axe and shovel from netherite ones. Each keeps the old tool's enchantments and name,
  but not its wear. They dig what netherite does at speed 20 (netherite's is 9), hit four points harder than netherite's,
  take enchantments as their kinds do, are fireproof, and never wear out, like the rest of the Eternal gear.
- **The Eternium Paxel** is the three across the top of a crafting grid over two sticks, keeping all three's
  enchantments (`eternalblade:keep_shaped`; where two clash, as Silk Touch and Fortune do, the first in the grid's
  reading order stays). It digs, strips logs, scrapes copper and makes paths as they do, at their speed, charged or
  not.
- **The Paxel is a Meka-Tool underneath:** at the Modification Station it takes every module the Meka-Tool takes but
  the Energy Unit (this is where the digging modules the Blade gives back belong), and on its charge it digs as a
  Meka-Tool does, anything at any hardness, as fast as its Excavation Escalation Unit lets it, with Vein Mining, Silk
  Touch, Fortune and the rest. Its power is its own: a billion FE ([`GearPower`](#the-eternal-armor)), which the Dynamo
  Heart refills from the Uplink while it's in hand and anything that charges items can too; nothing but its own digging
  draws on it, so the Breach can't drain it. Charged, it hits as a charged Meka-Tool does (32, 64 with Attack
  Amplification). It starts bare: no modules, no charge.
- **Their look** is drawn in `eternium_art.py`, each on its diamond tool's lines in the Blade's colours: a silver
  pickaxe with a violet gem where its head meets the shaft, a royal-blue shovel, a silver axe with a bright edge, each
  on a bronze shaft with a violet pommel. The Paxel is the three laid over one another on one shaft, each showing where
  it belongs (John's idea): the pickaxe's arm to the north-west, as a diamond pickaxe's; the shovel's blade filling the
  north-east corner; and a broad axe blade fanning out to the south-east, its edge silver, big enough to stand out; a
  violet gem where they meet.

### The Eternium Furnace

John asked for a furnace beyond Iron Furnaces' best. *Built* (`furnace/` in the mod), optional. It is an Iron Furnaces
furnace underneath (it extends their furnace classes), so it takes every augment, side setting, redstone mode and the
settings copier, and opens their screen, on the Unobtainium background. Where it goes further than the Unobtainium
Furnace (a tick an operation and 64 items at once, when its metals exist; this pack has none):

- **Four stacks a slot, all smelted every tick:** each input and output slot holds four stacks (256 of anything that
  stacks to 64, 64 ender pearls, one of anything that doesn't stack), and every tick each input slot smelts all it
  holds, in the furnace slot or all six factory slots with a Factory Augment. Neither the Speed nor the Fuel Augment
  changes how fast it cooks (the Fuel Augment normally costs a quarter more time). Pipes and hoppers fill a slot to
  256 too. A click, pipe or hopper takes at most one stack at a time, so no one ends up holding more than a stack, and
  since a saved item stack can't hold more than 99, the furnace saves its real counts beside its items. Its screen's
  input and output slots are Iron Furnaces' own, swapped for ones that allow four stacks. Six lanes is as many as
  there are: Iron Furnaces builds its factory around six, and more would mean a furnace of the mod's own.
- **No fuel:** its fire burns while it has something to cook. **No power** in factory mode.
- **10,000 FE a tick** as a generator (Generator Augment), twice the Unobtainium Furnace; the Speed and Fuel Augments
  change that as they do for the others.
- **Recipe (draft):** in the Eternal Forge, five Eternium Ingots over and round Iron Furnaces' Netherite Furnace
  (`III` / `IFI`), 18 billion FE. Its quest is in the finale, off Eternium.
- **Experience:** Iron Furnaces counts each recipe smelted and pays the experience out when a player takes from the
  output, or breaks the furnace. Nothing caps that count or stops on it (its `recipeMaxXPLevel` setting is never read
  in 4.4.2), so a furnace never pauses for experience. What pauses one is a full output slot: with nothing pulling
  the output away, smelting stops until someone takes it, and taking it is also what pays the stored experience,
  which is why the two seem linked. Pipe the output away, or set a side to push it out, and it never stops.
- Tested on a server: 256 raw iron to 256 iron ingots in one tick with no fuel, six slots of 256 raw gold in one
  tick as a factory (power topped up each tick), 10,000 FE a tick as a generator, waiting with its experience stored
  when the output is full; clicking 64 onto 200 in the screen fills the slot to 256, a click on 256 ingots takes 64,
  an inserting pipe stops at 256, and a slot of 256 comes back as 256 after a restart.

### Eternium power

Two generators from the companion mod, one before the fight and one after (all figures are drafts):

- **The Eternium Generator** makes **100M FE/t** with no fuel: what a superbly built fusion plant makes. It's a
  shaped recipe:

  ```
  E N E      E  Block of Eternium (corners)
  A S A      S  Compressed Nether Star Block (center)
  E N E      N  Compressed Netherite Block      A  Antimatter Pellet
  ```

  - **Four Blocks of Eternium:** 36 ingots, five Blends' worth, for 180 billion FE: ten minutes of the reference plant.
    They were Compressed Eternium Blocks, 324 ingots in all, which was out of all proportion to the rest of the finale
    (John's call). The compressed block is still there, for storage.
  - **One Compressed Nether Star Block:** 9 Blocks of Nether Star, so 81 nether stars. Hostile Neural Networks' Wither
    model (chapter 5) makes that many reachable. The companion mod adds both blocks: AllTheCompressed has a compressed
    nether star block only when All The Tweaks is installed, and All The Tweaks isn't in the pack.
  - **Two Compressed Netherite Blocks** (AllTheCompressed): 9 Blocks of Netherite each, so 162 netherite ingots.
  - **Two Antimatter Pellets:** Mekanism's endgame material, made in the Supercritical Phase Shifter.

  It's a long-term investment for a team that wants an easier time powering the Uplink and the Gate, and a reward for
  a well-built plant. No one has to build it: it's a safety net for a team that wants spare power before the fight.
  If playtesting shows it's too steep, the netherite is the first thing to cut.
- **The Meridian Engine** is built from one **Entropy's Core**, by way of Creative Essence, with the Generator (see
  [What the Cores make](#what-the-cores-make)). It
  gives unlimited power, like a creative energy cell: the machine the Meridian built to run their world, finally
  doing that job. It is a reward for after the story, for whatever players build next. (NeoForge caps one transfer at
  about 2.1 billion FE, so it gives that much per tick on each face.)

*Built* (`power/PowerSourceBlock.java`, `PowerSourceBlockEntity.java`; textures in `tools/gen/forge_art.py`): each tick
both push what they make into whatever takes power on their six sides, and whatever is left that tick can be pulled
from them on any side. The Generator's 100M FE a tick is shared between its sides; the Engine gives each side all it
will take, and any pull all it asks for. Neither takes power in. Using one shows what it makes and what went out last
tick. Tested on a server with Mekanism Ultimate Energy Cubes round them: the Generator filled them at exactly 100M FE a
tick between them, and nothing was left to pull; the Engine filled every cube that takes power at once.

### What the Cores make

Every time Entropy falls, each player who fought it gets one Core (see [Fighting Entropy
again](#fighting-entropy-again)), and each Core becomes one creative item, at a crafting table. A Core and an Insanium
Block make **Creative Essence** (Mystical Agradditions' last essence, which nothing else uses); Creative Essence and the
best survival version of the same thing make each creative item, so there's still a reason to have built it. John chose
the crafting table over the Eternal Forge or Powah's Energizing Orb: the story is over by then, and waiting on power for
each one would only drag out the last of the pack. Every creative item in the pack is made this way but the three that
copy items, which the Epilogue's last quest gives instead (see [The Epilogue](#the-epilogue)). The recipes are
`CREATIVE_RECIPES` in `tools/gen/gen_data.py`; each needs Mystical Agradditions and its own mod.

| Creative item | From | Made from, with Creative Essence | What it does |
|---|---|---|---|
| Creative Essence | Mystical Agradditions | A Core and an Insanium Block (no Creative Essence) | Makes every other creative item |
| Meridian Engine | companion mod | Eternium Generator | Unlimited FE |
| Creative Energy Cube | Mekanism | Ultimate Energy Cube | Unlimited FE. It comes full, as Mekanism's creative tab has it: Mekanism never changes what a creative cube holds, so an empty one would stay empty |
| Energy Cell (Creative) | Powah | Energy Cell (Nitro) | Unlimited FE |
| Creative Energy Battery | Integrated Dynamics | Energy Battery | Unlimited FE |
| Creative Power Cell | Iron Vault | Power Cell | Powers the Iron Vault network it touches |
| Creative Energy Cell | AE2 | Dense Energy Cell | Powers an ME network with no FE |
| Creative Generator | QuarryPlus | Powah's Reactor (Nitro), as it has no survival version | Powers QuarryPlus's machines only |
| Upgrade: Creative Battery | Mining Gadgets | Upgrade: Battery, Tier 3 | A Mining Gadget that never needs charging |
| Creative Fluid Tank | Mekanism | Ultimate Fluid Tank | Unlimited amount of one fluid, set from its slot |
| Creative Chemical Tank | Mekanism | Ultimate Chemical Tank | Unlimited amount of one chemical, antimatter included |
| Infinite Power Card | MFFS | Fortron Capacitor | Unlimited power for a force field's capacitor |
| Creative Rocket | Stellaris | Rocket | A rocket that never needs fuel (John's call). Stellaris's own comes with three launches' fuel and lands as a plain Rocket; the companion mod keeps its tank full and gives it back as a Creative Rocket (`compat/stellaris/CreativeRocket`) |
| Creative Space Suit Helmet | Stellaris | Space Suit Helmet | Oxygen and power that never run out |
| Creative Jetpack | Iron Jetpacks | Emerald Jetpack | Flight on no power |
| Creative Dragon Meal | Ice and Fire | Dragon Meal | Tames any dragon at once |
| Creative Bin, Creative ME Storage Cell, Creative Module | Mekanism, AE2, Modular Routers | No recipe: the Epilogue's last quest gives them | Unlimited copies of one item. A recipe would let them copy Cores and Eternium too, and every other recipe here would stop mattering |

## The finale: the Fold

**Getting in:** the players build the **Fold Gate**:

- **The frame:** 16 **Eternium Frame** blocks in a ring 5 by 5, corners included, around a 3×3 opening, like
  Botania's portal to Alfheim with its corners filled (John's choice, over a Nether portal's 4 by 5, so the controller
  can sit in the middle). The middle of the bottom row is the **Gate Controller**, with a power input and a slot for
  the **Fold Coordinates**, the data card recorded at [the Breach](#the-breach) in chapter 8.
- **Why it's safe to open:** Entropy can't unmake Eternium or pass through it, and the Gate's opening is a field
  strung between Eternium frames. Players can go through; Entropy can't.
- **Opening it:** a charge of **90 billion FE** (5 minutes of the reference plant).
- **Keeping it open:** **4 million FE per tick**, the whole time (about a quarter of the reference plant). If the
  power runs short, the Gate collapses: everyone inside is thrown back out through it, and Entropy recovers to
  full health. Reopening takes a full charge again.

*Built* (`fold/FoldGate*.java`, `fold/Fold.java`):
- **The blocks:** the **Eternium Frame** (two Eternium Ingots in refined obsidian round atomic alloy) and the **Fold
  Gate Controller** (a frame with a Teleportation Core, an Ultimate Control Circuit and an Ultimate Universal Cable).
  The controller is the middle of the bottom row; the frame can face either way. Both break with a diamond pickaxe and
  stand up to blasts like netherite.
- **The controller:** using it opens its screen: the card's slot; how the Gate stands (what's wrong with the frame
  and where, the card, charging or open); two bars with their numbers: the FE it holds against what it needs (90.4B
  to open, or, open, its 400M reserve), and the FE a tick coming in against the 4M a tick it takes to stay open, amber
  while that's short; and under them, when it opens at that rate, or how long it holds. Using the Fold Coordinates on it puts them straight in the slot. Taking the card out closes an open Gate. It takes FE on every side, in a 64-bit count, and only what it can use: nothing
  until the frame is whole and the card is in.
- **Opening:** at 90 billion FE, plus five seconds of upkeep (400M FE) held on top, it opens: the field (the same
  light as Ada's lock) fills the opening, the controller's seam and lens light, and it keeps its own chunk loaded.
- **Upkeep:** 4M FE every tick from what it holds, which the power coming in tops up to the five seconds. While that
  runs down, it warns the players it let in, and anyone near it, how many seconds are left.
- **Going in:** walking into the field takes a player to the arrival spot in front of Ada's lock. They come back out,
  through the lock, just in front of the Gate on the side they went in from.
- **Collapse:** when the upkeep runs out, the frame breaks, the card comes out or the controller is broken, the field
  goes and the charge with it. Everyone in the Fold who came through that Gate is thrown out in front of it. If no one
  is left fighting in the Fold (players in creative or spectator mode don't count), Entropy recovers: the arena is
  rebuilt and the fight starts over, as `/eternalblade fold reset` does. Once Entropy has fallen it stays fallen.
- **Testing:** `/eternalblade gate charge` (game masters) fills every controller within 16 blocks, so one with its
  frame and card opens at once; its upkeep still has to come in.
- **Chunk loading:** an open Gate keeps only its own chunk loaded. The power plant feeding it, and the Uplink, have to
  be kept loaded by the players, or the Gate starves while everyone is in the Fold.

**The Fold is sealed.** The Gate is the only way in or out. The companion mod cancels every other dimension change
into or out of the Fold: Mekanism teleporters, Waystones, FTB Essentials' `/home` and `/back`, and anything else.
Otherwise players could build a teleporter inside on their first visit and never need the Gate again, or step out
mid-fight and come back to a weakened Entropy. Teleporting within the Fold (ender pearls, chorus fruit) still works,
and players who die respawn at home as usual. Each teleport mod needs a test, to confirm it goes through the event
the companion mod cancels. *Built* (`Fold.onTravel`): every move into or out of the Fold through NeoForge's
cancelable `EntityTravelToDimensionEvent` is cancelled, with a message, except the Fold's own (the Gate, Ada's lock
and the game masters' `/eternalblade fold enter` and `leave`) and a player's in creative or spectator mode, so game
masters can still `/tp` in to look. The game asks about teleports inside one dimension with the same event; those are let
through (before 0.3.0 they weren't). There's a second line for the way out (`Fold.bringBack`), since one of John's sons
got out with `/back` in a way the code doesn't explain: whoever leaves without the Gate or the lock, however they did it,
is put back at the arrival spot, with a line in the log. Moves in that skip the event (the Grave's Key, below) aren't
handled yet.

**Nor does power get in** (John's call: the Fold is sealed, and the Dynamo Heart is the one thing that hears an Uplink
through it). Flux Networks' wireless charging, which reaches players in any dimension, passes over anyone in the Fold
(`mixin/compat/fluxnetworks`), and so does Powah's Player Transmitter from outside it (`mixin/compat/powah`). Blocks that
share their power across dimensions can't be set down inside, with a message (`Fold.onPlace`): Flux Plugs, Points,
Controllers and storages, Mekanism's Quantum Entangloporter, and Powah's Ender Cells and Gates (the block tag
`eternalblade:no_power_through_the_seal`). Power a team carries in works as ever, but it can't fill the shield: only the
Heart does, and a Mekanism Chargepad, which used to, can't now.

**Coming back by Grave's Key.** One way in skips the Gate on purpose. A player who dies in the Fold can teleport back
to their grave with Corail Tombstone's Grave's Key (crafted with an ender pearl). Tombstone moves them itself, firing
only `PlayerChangedDimensionEvent` after the move and never the cancelable `EntityTravelToDimensionEvent`, so the
seal can't stop it, and lets it happen:

- **While they're a ghost, Entropy can't see them.** They arrive with Tombstone's Ghostly Shape (a key's teleport
  cuts it to 10 seconds) and can reach their grave. A player whose ghost has already worn off (it lasts two minutes
  after respawning) gets 10 seconds of it from the seal on arrival.
- **Once the ghost fades, Entropy sees them.** Recovering the grave cuts Ghostly Shape to 5 seconds; when it ends, a
  message says that Entropy finds them unworthy, because they didn't come through the Gate, and it **banishes them to
  a random spot in the Overworld**, like an `/rtp`: safe ground on the surface, 1,000 to 5,000 blocks from world
  spawn (a draft). Their things go with them. A key gets back what was lost in the Fold, never a way into the fight;
  `/home` gets them home from wherever they land.
- **Every other move into the Fold that skips the cancelable event** is banished the same way at once, and a move out
  of it that skips the event is undone. Tombstone's other teleports (its tablets) are off in this pack, so this is a
  safety net.

During the fight the base's power plant has to feed the Gate and the Uplink at the same time, which makes the power
build part of the finale.

**Tempest in the Fold:** Entropy throws Storms' real tornadoes and earthquakes at the players, through the same
commands that `/storms` offers, so they behave exactly as they do in Halcyon. Arena blocks that must survive go in
Storms' `storms:tornado_proof` and `storms:quake_proof` tags; the rest can be torn up.

**The arena:** the Fold is a pocket dimension five chunks across and five tall (`eternalblade:fold`, y 0 to 79),
a void under a deep violet night sky full of stars, with no sun or moon. The arena fills it, after John's concept
art of Entropy's creatures, all of Entropy's dark stone split with violet light, which nothing can break or mine:

- A floor of **Fold Stone** five blocks thick, cracked with glowing **Fold Rift**, a ring of **Fold Stone Bricks**
  round the middle where Entropy waits.
- A broken wall along the rim with pillars, and ruined arches over the west and east walls. The world border stops
  everyone at the edge, and a ceiling of barriers 80 blocks up.
- Four towers of the bricks, 22 to 28 blocks tall, one near each corner, a **crystal** floating over each.
- **Ada's lock**, the way home, in the middle of the south side: a frame of **Sealed Eternium**, five by five like the
  Gate, the field across it. Players always arrive just in front of it, facing the arena.
- **Ada's stasis cell** on the north side, across the arena: walls of **Stasis Field** (solid light) in an Eternium
  frame, where Entropy can't touch it.
- A few islands of the same stone hanging in the void outside the border.

Its storms are off (Storms' frequency 0 there): only Entropy calls them. Beds explode and respawn anchors don't work,
as in the End, and nothing spawns on its own.

**Starting the fight:** Entropy waits in the middle of the arena, shielded, all four crystals lit. It sees players as
soon as they come through the lock, and the fight starts.

### Entropy

A multi-phase fight in the spirit of Draconic Evolution's Chaos Guardian:

- **Untouchable without the Blade:** every other damage source does nothing. Check the damage type, not the
  attacker's held item: Corail Tombstone's Decrepitude enchantment takes a share of max health over time,
  credited to the player who applied it, who may be holding the Blade by then.
- **Unmaking damage:** its attacks ignore every armor but the Eternal Armor. The shield takes them first; once it's
  empty, the armor protects about as well as dragonsteel did, so a few hits in a row can kill.
- **The nine weapons:** each time it loses another tenth of its body, it stops whatever it's doing and turns one
  of its nine weapons on everyone in the fight, in the order of the chapters whose Relics counter them, so the
  Verdict comes last, at a tenth left. Its body holds at each tenth until that weapon has struck. Each is named on every screen three seconds before it strikes, with a line
  saying what it does and which Relic stops it. Only that Relic, or the Crown, stops it: the weapons hurt with their
  own damage types and effects, so other mods' gear (fire resistance, water breathing, milk, a totem) can't stand
  in for it. See [The nine weapons](#the-nine-weapons) below.
- **Shield crystals:** four crystals, floating over the arena's towers, shield Entropy. While any is lit, an arc of
  violet light crawls over its body, as over a charged creeper, and nothing hurts it, not even the Blade; each lit
  crystal beams into its chest. Any hit by a player puts a crystal out (a swing, an arrow, the Arc Blade). The first
  one out starts a window, and if any is still lit when it closes, all four light again. A bar just over the health,
  armor and food (over the hotbar, in creative) runs down the window, with the crystals still lit and the seconds
  left. The window depends on how many players are in the Fold when the first crystal goes out:

  | Players in the Fold | Window |
  |---|---|
  | 1 | 30 seconds |
  | 2 | 20 seconds |
  | 3 | 12 seconds |
  | 4 or more | 8 seconds |

  A solo player with creative flight and the Arc Blade can make the rounds in 30 seconds; a team has to split up.
  Once all four are out, the shield falls. **At half its body, Entropy draws on the crystals:** all four light
  again and its shield comes back, once. Its body stops at half until then, so no hit carries it past that point.
- **Health scales with the team, within limits:** base health (about 1,000,000 to start) is tuned for a solo fight of
  about 10 to 15 minutes,
  in two halves, the crystals lighting again between them. Each extra player in the Fold adds 50%, up to four
  times the base, so a larger team finishes about as fast or faster, never slower.
- **Victory:** the first time Entropy falls, every player in the Fold gets its trophy (Jonn's Trophies), and Ada's
  cell can open at last. A player offers it a **Block of Eternium**, the cell opens, and Ada wakes, speaks to them,
  and walks out through the Gate. When the players follow her out, the ending plays, and her last page, the final
  journal, is in their packs. Every time it falls: one **Entropy's Core** for each player in the Fold who hit
  it with the Blade during that fight, put straight into their inventory so no one can pick up someone else's (see [What the Cores
  make](#what-the-cores-make)).

All the numbers above are config values, tuned in play testing.

*Built so far: the Fold and its fight* (`fold/`: `Fold.java`, `FoldArena.java`, `FoldBuilder.java`,
`FoldCrystal.java`; the dimension in `tools/gen/fold.py`, its textures in `tools/gen/fold_art.py`). The arena above is
built the first time anyone goes in, with Entropy and its crystals; the crystals, the window and its bar, the shield
and its return at half all work as described. Until the Gate is built, commands do its job (game masters only):

- `/eternalblade fold enter [players]`: into the Fold, arriving in front of Ada's lock. Walking into the lock's field,
  or `/eternalblade fold leave [players]`, takes a player back to where they went in from.
- `/eternalblade fold reset`: puts back every block of the arena, and starts the fight over with a new Entropy and
  all four crystals lit. Ada's story stays where it is, as it will for a rematch.
- `/eternalblade fold reset story`: the same, and Ada is asleep in her sealed cell again, as if Entropy had never
  fallen.
- `/eternalblade fold info`: the crystals, the window, whether the crystals have lit again at half, Entropy's body,
  whether it has ever fallen, and Ada's cell.
- `/eternalblade fold wake`: opens Ada's cell, as a Block of Eternium would (only once Entropy is down).
- `/eternalblade fold ending [players]`: plays the ending for them now, to see it again or test it.
- `/eternalblade fold finish`: in the Fold, fells its Entropy at once, whatever its body, as if the Blade of whoever
  runs it had struck the last blow, and plays the finishing move with them as the hero (see [The finishing
  move](#the-finishing-move)). Its fall counts as any fall does: the crystals go dark, Ada's cell can open, and whoever
  hit it with the Blade gets a Core.

To test the ending without the whole fight, `/kill` the arena's Entropy: it falls as if the Blade had felled it (with
no finishing move, since no player struck the blow).

The Gate, its power and the seal are built; see below. So are the Cores and the rematch; see [Fighting Entropy
again](#fighting-entropy-again).

*Built: the scaling with the team* (`entropy/Entropy.java`), after John and his sons fought it four at once and found it easy.
Whatever the team's size, it can only be hurt twice a second (the moment's grace after a hit), so its million was 40 to 60
seconds of steady hitting; and each weapon stops it for four seconds, about as long as the next 100,000 took to cut, so it
went from one weapon to the next and hardly made its own attacks. Now:

| Players in the Fold | Its body | Its rests and cooldowns | Resonators at once |
|---|---|---|---|
| 1 | 1,000,000 | as below | 1, 2 in its last third |
| 2 | 1,500,000 | nine-tenths | 3, 4 in its last third |
| 3 | 2,000,000 | four-fifths | 4, 5 in its last third |
| 4 | 2,500,000 | seven-tenths | 5, 6 in its last third |
| Each one more, to 7 | 500,000 more, to 4,000,000 | seven-tenths | one more, to 7, 8 in its last third |

- Its body goes by the most players in the Fold at once during the fight: it grows as they come in, keeping the share
  that's left, and doesn't shrink when one dies. Its rests and constructs go by who's alive near it now.
- Its body holds at each tenth until the weapon due there has struck, so the Verdict always comes before its fall.
- After an attack, one time in two, it turns on another player, and a call's constructs are shared out among them all.
- Past 1,000,000, AttributeFix's cap, Jade shows its health as a share of a million; `/eternalblade fold info` shows its
  real body.

Its hits are no harder.

*Built in 0.3.1: weapons that bite* (`entropy/GreatAttack.java`), after the four of them beat it again at its full size and still
found it easy. With the Crown on, the nine weapons did nothing to anyone, and each stopped Entropy's own attacks for four
seconds, so they were rests; and one Resonator among four players left them free to hover in one place swinging Arc
Blades. So each weapon is now a danger to dodge on foot (see [The great attacks](#the-great-attacks)), there's a
Resonator for each player, and a call finally knows who's flying (it asked the height map, whose top in the Fold is the
arena's ceiling of barriers, so nobody ever was, and the zombies it sent couldn't reach them). What to turn next, in
order: its own hits half again as hard, with two of its attacks at once on different players (John thinks it might be
right, once he's felt the Resonators); the shield not refilling for five seconds after a hit; half again as much body.
If it's too hard, start with `RESONATORS`, `TEAM_MORE` and `MOST_OTHERS` in `entropy/Entropy.java`.

*Built in 0.3.4, not yet seen in game: no camping, and a longer beam*, after another win by the four of them ("getting closer to
what we want"):

- **The towers' tops burn** (`fold/TowerTops.java`). Nothing on foot, nor the hand, could reach anyone up there. A second on a
  top, or within five blocks over it, and it glows red with a warning; after two it burns, 50 every half second and 25 more
  for each second longer, to 200, so a full shield lasts about five seconds. The heat goes down twice as fast as it goes
  up once they're off, so hopping on and off doesn't start it over. Two seconds is plenty to put a crystal out.
- **The tower punch** (one of his sons' idea): once someone has camped for a second, the broken hand flies out as a fist and
  strikes the tower under them. The tower shakes (its crystal rattles and dust pours down its sides) but never breaks, or
  the crystals would have nothing to stand on, and everyone on it is thrown off and can't fly for two and a half seconds.
- **The beam** crosses the whole arena, and back, for twice the damage (see the table of its attacks).
- **One more Resonator** at once against a team, two more in its last third.

*Built in 1.0.0, not yet seen in game: nothing owed is lost.* The arena's save says who's owed the trophy as well as who's
owed Cores (`FoldArena.trophyOwed`), so a player who's dead or gone at the first fall gets it when they're back. If the world
closes between the killing blow and the Blade going in, the arena gives the rewards the next time someone's in it
(`FoldArena.rewardDue`). The story's structures are all built through `world/Builds`, which tries three times, then tells the
operators which command helps, so an error in one never crashes the world.

*Built in 0.3.2: the Locket keeps to its 10 minutes* (`relic/RelicEvents.java`), John's call. The Verdict used to be let off:
the Locket answered it whatever its cooldown, so one of his sons was saved twice in a fight and took it for a glitch. Now
it counts like any other blow, and whoever's Locket has been spent before the last tenth has to stay alive until it's
ready before the team brings the Verdict on. Dying doesn't reset the 10 minutes either; they run on in the world's time
(`ModAttachments.LOCKET_READY`), through death, logging out and other dimensions. A gold bar over the food shows them
running, with the time left beside it (`client/LocketHud.java`). Since 0.3.4 it shows all the time to anyone who has the
Locket or the Crown on, full and "Ready" while it will save them, so they always know (John's ask). It used to say "Ready"
too early after a grave's key: Corail Tombstone teleports between dimensions with code of its own, which starts the
player over in their own game without sending them their data again, as the game's own teleport does. The server never lost
the 10 minutes, so nobody was saved early; now it sends them again after any change of dimension.

*Built so far: Ada* (`fold/Ada.java`, `FoldArena.java`; her ending in `client/fold/EndingScreen.java`; her model in
`client/fold/AdaModel.java`, her texture in `tools/gen/ada_art.py`). A skin alone left her looking like any player in a
costume, so her model is the slim player model with shapes of its own that give her an outline no player has: copper-red
hair falling to her waist down her back, a thick braid over her right shoulder to a pale blue ribbon, flying goggles
pushed up on her forehead with lenses that stand out, and her long ivory coat's tail behind her legs to her shins, which
lifts with whichever leg is behind her as she walks so her legs never swing through it. Her texture (128 by 64: a slim
skin's layout on the left, those shapes on the right) gives her the coat, trimmed in pale blue and open over a charcoal
waistcoat; tall boots; a fair, freckled face; the Meridian's violet badge over her heart. In her cell she
stands asleep a little above the floor, eyes closed, head bowed, perfectly still; nothing moves her or hurts her. Using
the cell's field shows what it waits for, and a Block of Eternium offered before Entropy falls is refused. The first
time Entropy falls, every player in the Fold (not spectators) gets its trophy, a figure of it a block and a bit tall on
the trophy's stand (only if Jonn's Trophies is in the game); the trophy never drops by chance, so that's the only one.
Once Entropy is down, a Block of Eternium on any wall of the cell is used up, the walls of light go out, and Ada wakes:
she drops to the floor, opens her eyes, turns to the nearest player and says four lines in chat, then walks down the
middle of the arena to her lock, waits there a moment for whoever is following, says one last line and steps through.
She walks it in a straight line, steering for each point of her route without a path (following one made her stop and
start every few steps); anything a player builds in her way, she steps past after four seconds, and players don't block
her.
Until the Gate exists, her lock is the way out, and she leaves through it. Everyone who was in the Fold when the cell
opened, or when she stepped out, is owed the ending: the moment they're out of the Fold after her (walking through the
lock, the command, dying, or logging back in outside it), it rolls up the screen like the credits (the Meridian's
names, the pack's creator, a thank-you), and the final journal goes into their inventory. Her lines and the ending are lang entries
(`message.eternalblade.ada.*`, `ending.eternalblade.*`). Rebuilding the arena leaves her cell open and empty once she's
gone. If she's ever missing while the cell is sealed, the arena puts her back.

*Built so far: its body and its own attacks* (`entropy/Entropy.java`, drawn from John's concept art), about eight
blocks tall: hunched, one arm massive and hanging to the ground, the other broken into pieces held together by violet
beams, six stones circling it. Only Blade damage hurts it (the swing and the Arc Blade); other hits ring off it.
Its health is its 1,000,000: vanilla stops max health at 1,024, but AttributeFix, in the pack, lifts that to
1,000,000, so Jade shows its real health, as ATM 10 shows the Piglich's. Its purple boss bar shows the share that's left.
It still counts its body itself (`entropy/EntropyMonster.java`), so without AttributeFix its health shows the share left. Effects don't take on it, it can't be pushed, it never despawns, and when it falls it comes apart
standing over three seconds. A spawn egg puts it anywhere for testing.

It fights with one attack at a time, a second's breath between them, each on its own cooldown:

| Attack | What it does | Damage | Through the Eternal Armor in the Fold |
|---|---|---|---|
| **The slam** | When its target is in front of it and near the ground, it raises the great arm for a second, rearing back, and slams it down three blocks ahead: everything within four and a half blocks is hurt and thrown. Every 3 seconds at most. | 200 | 29 |
| **The barrage** | The circling stones spin faster, then fly off one after another, a fifth of a second apart, the even ones at its target and the odd ones at whoever else is near. Each turns after its target for two and a half seconds, then flies straight. The Arc Blade cuts them out of the air, and a punch knocks one back like a ghast's fireball. The stones take six seconds to form again. Every 8 seconds at most. | 120 a stone | 9 a stone |
| **The hand** | The broken hand flies out on its beam, fingers first, up to 28 blocks. If it catches someone, it drags them back and lets go right in front of the great arm, and the slam comes next. A player's hit on the hand breaks its grip. Every 10 seconds at most. | 150 | 11 |
| **The beam** | Light gathers in the crack in its chest for three-quarters of a second; then it turns to where the sweep starts, a thin line of light showing the way for another three-quarters of a second, and a beam pours out and sweeps 120 degrees across its target and back again, five seconds in all, following them round slowly and up and down faster. It reaches past the far corner of the arena (128 blocks), and where it strikes the floor it runs on along it to the next thing in its way, so it crosses the arena at someone on the ground too. Blocks stop it: fly over or under it, or get behind a tower. Every 15 seconds at most. | 200 every half second in it | 29 |
| **The tower punch** | When someone has been on top of one of the arena's towers for a second, the hand flies out to it as a fist, however far, and strikes it just under its top: everyone up there is hurt, thrown off and held from flying for two and a half seconds, and the fall doesn't hurt. Nothing breaks. Every 7 seconds at most. | 150 | 11 |
| **The shrug** | When someone is at its body, off the ground (circling its head, say), it hunches for half a second and throws off a burst: everything within eight blocks of its middle is hurt and thrown far off. Every 5 seconds at most. | 100 | 7 |
| **The call** | It throws its head and arm up and calls its constructs through rifts six to twelve blocks from its target, more as it breaks (below). | | |

The last column is for a full set with Protection IV on every piece, on Normal (Hard adds half again to every hit,
before armor, so the slam's 200 becomes 73 there); without Protection, about three times as much. A hit the Eternal
Armor's shield soaks still lands, so Entropy still grabs and throws its victim, though nothing else moves them or
shakes their view.

**It fights harder as it breaks.** Its three stages are its thirds: in the second its cooldowns and breaths are
four-fifths as long, in the last three-fifths. And it calls more of its constructs:

| Stage | Calls every | Each call brings | Most near it at once |
|---|---|---|---|
| First (1,000,000 to 667,000) | 25 seconds | Resonators, back up to one for each player and one more against a team, and two others | 3 besides the Resonators |
| Second | 20 seconds | the same | 4 |
| Last (below 333,000) | 20 seconds | the same, with one Resonator more, and three others | 6 |

Resonators go first to the players none is after. For a player more than four blocks above the ground, the others are
Blazes: zombies and skeletons can't reach a flier. Against a team it rests less (see the table above).

### The nine weapons

Each tenth of its body it loses (100,000, for a player alone), one weapon (`entropy/EntropyWeapon.java`). The warning is a title in the
weapon's color with a line under it, on the screen of everyone within 96 blocks, for three seconds while it rises,
shaking, its arms and head lifting; then it lunges forward and the weapon strikes every player within 64 blocks, and
the mobs within 64 blocks too (John's call: sheep drown in the Flood, cows burn in the Inferno, pets and villagers as
well), the nearest 32 so a farm can't fill the sky with the Tempest's lightning, but never Entropy's own creatures or
Ada. Players in creative or spectator mode are passed over. Whoever wears the countering Relic (or the Crown) is spared
and told so. The rest take it. The lasting ones can't be
drunk off with milk or cleared by anything else; putting on the right Relic clears one.

Each weapon also leaves a **cloud** of its color hanging over the fight while what it does lasts (five seconds for
the Shockwave, eight for the Verdict), like Mekanism's radioactive cloud: colored motes drifting in the air, with the
weapon's own particles among them (rain for the Flood, spores for the Blight, flames for the Inferno, gusts for the
Shockwave, ash for the Fallout, rain and sparks for the Tempest, sparks for the Siphon, smoke for the Blackout,
crimson spores for the Verdict). Each player's game draws it only round that player, so it costs the same however
big the fight is, and the server sends only the start.

| Left of its body | Weapon | What it does | Stopped by |
|---|---|---|---|
| 900,000 | **The Flood** | 30 seconds with no air, even with water breathing, so you drown (2 a second, through armor); mining at a fifth of the speed and moving at three-quarters | Tidewalker's Astrolabe |
| 800,000 | **The Blight** | 30 seconds of rot: armor and toughness halved, 2 a second through armor | Purity Censer |
| 700,000 | **The Inferno** | 15 seconds of a fire that isn't fire, so fire resistance doesn't help: 4 a second through armor, and burning | Ember Core |
| 600,000 | **The Shockwave** | A blow of 20 through armor that throws you about twenty blocks up and away, out of flight; the fall does the rest | Skyward Gyroscope |
| 500,000 | **The Fallout** | 30 seconds of Poison III and Wither III, kept up the whole time | Leadheart Filter |
| 400,000 | **The Tempest** | 20 seconds in a storm: a gust throws you every two seconds, and lightning strikes you every three (6 a strike) | Stormeye Anchor |
| 300,000 | **The Siphon** | 15 seconds of draining, 3 a second through armor (it never reaches the Eternal Armor's shield: the shield guards only the full set, whose Crown stops it) | Dynamo Heart |
| 200,000 | **The Blackout** | 30 seconds of Blindness and Darkness | Lumen Lens |
| 100,000 | **The Verdict** | Death, through armor, Resistance and shields; a Totem of Undying doesn't work against it, and its holder dies as anyone would, grave and all (`mixin/entity/LivingEntityTotemMixin`). The Eternal Armor's shield takes it like any hit, and it empties a full one | The Last Breath Locket brings its wearer back, as it always does (see the Relics table), if it's had its 10 minutes since it last did; if not, they die |

All the numbers are first guesses. The table's bodies are for a player alone; a team's weapons spread out with its bigger
body.

### The great attacks

Each weapon is also a danger to everyone fighting, Crown or not (`entropy/GreatAttack.java`; where each one is comes from
`entropy/Hazards.java`, which the server hits by and `client/fold/HazardClient.java` draws by). The hits are Entropy's
own, so no Relic stops them, and the shield takes them. They're about two-thirds harder since 0.3.2 (120 a hit became 200, and so
on), as John's family still found the fight a little easy: a missed dodge costs a fifth of a full shield, as the slam does, and
with the shield gone, about 14 hearts through a full set with Protection IV (the armor holds up to about 160 a hit, and
worse past that).

**No one flies** from the warning until it's over, eleven or twelve seconds in all (John's call: with creative flight
there's nothing on the ground to dodge). The Grounded effect (`entropy/Grounding.java`) turns off creative flight
whatever gives it, and jetpacks and elytra give out too. The fall it causes hurts no one, nor does any other until five
seconds after it's over; only the Shockwave's throw still does, to someone without the Gyroscope. Players in creative
mode are left alone. The strike comes three seconds after the warning, as before, so there's time to come down.

Then the danger, for about eight seconds, while Entropy goes on with its own attacks. The colors mean the same in all of
them: red is about to hurt, pale light is safe, and the weapon's own color is the harm itself. The weapon's cloud thins
while it lasts, and a line over the hotbar says how to dodge it.

| Weapon | The danger | Damage |
|---|---|---|
| **The Flood** | Two waves cross the arena, the second at right angles to the first, too tall to jump. Lanes seven blocks wide, one every twenty, lead through each, and show a second and a half before it sets off. | 250, and swept along |
| **The Blight** | Five times, a patch of rot seven blocks across spreads where each player stands, bites after a second and stays till the end. | 40 twice a second in it |
| **The Inferno** | The floor is a checkerboard of six-block squares. Four times, every other square is marked for a second and a half and then burns, turn about. | 200 |
| **The Shockwave** | Four rings roll out along the ground from Entropy, a second and a half apart: jump them. | 200, and thrown a little |
| **The Fallout** | Twice, the air turns to poison for two seconds everywhere but in pale circles eight blocks across, one a short run from each player, which show two and a half seconds before. | 65 twice a second outside them |
| **The Tempest** | Six times, lightning strikes where each player stood a second before (and in at least three places). | 200 |
| **The Siphon** | No shield refills (the Drained effect), and it drinks from anyone within 18 blocks that it can see: get away, or behind a tower. | 40 twice a second |
| **The Blackout** | Four arms of dark, low along the ground, turn round where Entropy stood: jump them. | 200 |
| **The Verdict** | Nothing to dodge: it empties the shield and takes the Locket, or kills whoever's isn't ready. | as above |

Its body still holds at the next tenth until the next weapon has struck, and says so to whoever hits it then. The next
one's warning waits two seconds after the last danger's end, and a second more for each player past the first, up to
three, so there's always some time to fly. Resonators and Blazes throw no arcs at a grounded player, since a paralysis
there couldn't be dodged. The finishing move, a reset or Entropy's fall cuts a danger short; one isn't saved with the
world.

### The finishing move

John's son's idea. When the Blade brings Entropy's body to nothing, the fight stops for a cut scene of about seven
seconds, every time it falls (rematches included), and every player in the Fold sees it:

- **The leap:** the player who struck the blow (the hero) leaps from wherever they were to above Entropy's head, the
  Blade raised over their head in both hands. Entropy turns to face them, looking up, arms raised against them.
- **The blow:** they drop and drive the Blade into the crack in its chest. Thunder, Entropy's death cry, light bursting
  from the crack; its six circling stones shatter. This is when the Cores, the trophy and Ada's cell come (see
  [What the Cores make](#what-the-cores-make)), as before, only later.
- **The fall:** Entropy topples backwards, slowly and then fast, about its heels, with the hero riding it down leaning
  on the hilt, and hits the floor with a blow that shakes the camera and throws up dust.
- **The end:** the hero pulls the Blade out and jumps clear, landing in front of its feet, and Entropy comes apart where
  it lies: its pieces drift up off it and fade, ash and violet light rising, until it's gone.

The camera is a cut scene's: a wide shot from the side, looking up at the hero over its head, close in on its chest for
the blow, wide for the fall, then circling slowly round it to end behind the hero. It keeps to whichever side of
Entropy has more of the arena, and stays inside it. The HUD makes way for letterbox bars and the controls do nothing
until it's over. Entropy's constructs fall apart the moment it falls (its thrown stones and bolts with them), and no
player in the Fold can be hurt while it plays, so nothing ends it early. Entropy felled any other way (`/kill`) comes
apart standing, as it always did. To see it without the fight, `/eternalblade fold finish` (game masters) fells Entropy at once by
the Blade of whoever runs it.

*Built* (`fold/Finisher.java` holds the timing and the hero's path, the same on the server and every player's game;
`entropy/Entropy.java` plays it on the server; `client/fold/FinisherClient.java` the camera, HUD and the hero;
`client/fold/FinisherPoses.java` the hero's two-handed grip, a new arm pose added through
`META-INF/enumextensions.json`; `client/entropy/EntropyRenderer.java` and `EntropyModel.java` Entropy's stagger, fall
and coming apart). The server moves the hero along the leap each tick, and every game draws them along it exactly.

### Fighting Entropy again

Entropy can't be destroyed, only broken apart, and the Cores are the pieces that break off. Broken, it can't unmake
anything, so the Fold stops failing. But Entropy began as an engine, and it still feeds on power: the surge that opens
the Gate pulls its pieces back together, and they hold together only while the Gate stays open. So the fight can be
repeated as often as players like, and only when they choose:

- **Summoning it:** open the Gate again (a full 90 billion FE charge, then 4 million FE per tick), go through, and
  step into the arena. That cost is what keeps Cores rare, and it gives the Eternium Generator a job after the story.
- **If the Gate collapses** during a rematch, everyone is thrown out and Entropy falls apart again, with no Cores.
- **What repeats:** the fight itself, its scaling and the Cores. Each rematch gives one Core to each player who hit
  Entropy with the Blade, so a team of four that wins three times has twelve Cores.
- **What doesn't:** the final journal, the ending and Ada's rescue happen once. Her cell stays open and empty.

*Built* (`fold/FoldArena.java`, `Fold.java`, `FoldGateBlockEntity.java`, `entropy/Entropy.java`): a Blade hit (an Arc
Blade's too) notes its player, and when Entropy falls each of them gets a Core, straight into their inventory; one who
isn't on, or is dead, gets it when they next come on or respawn. Before the first win a collapsing Gate still makes Entropy recover. Once Ada is
out, opening any Gate rebuilds the arena with a new Entropy and its crystals ("the surge pulls Entropy back together",
in place of the Gate's usual message), and a Gate collapsing with no one left fighting the rematch takes Entropy and its
constructs away, with no Cores. While Ada is still in her cell, Entropy stays fallen. Tested on a server, with two
stand-in players: Cores counted per player and delivered when they came on, and the rematch reformed, fell apart and
reformed again as above.

### The Outer Fold

A place to explore after the story, and another way to come by Cores (asked for by John's sons): the void outside the
arena's sealed wall, with islands in every direction and ruins on some of them. It's a dimension of its own,
`eternalblade:outer_fold`, under the same violet sky: the Fold itself is walled in, and worlds have already saved the
empty space round it. *Built, not yet seen in game* (`fold/OuterFold.java`, `OuterLanding.java`, `LandingShape.java`,
`OuterRuin.java`, `Clearing.java`; the terrain, the ruins and their data in `tools/gen/outer_fold.py`):

- **Getting in:** the first time each player is given a Core, the **Outer Fold Coordinates** come with it (so a world
  that has already won gets them from its next rematch). They go in the Fold Gate in place of the Fold Coordinates and
  cost the same power, 90 billion FE to open and 4 million a tick. A Gate opened with them doesn't bring Entropy back.
  Swapping the cards closes an open Gate.
- **The landing:** an island against the arena's wall, seen from outside: an eight-sided hull sealed with a band of
  Eternium, with Ada's lock in it. Walking into the lock goes home. It's built the first time anyone comes.
- **The seal holds here too:** no other way in or out, no power from outside but the Uplink's, and if the Gate closes,
  everyone who came through it is thrown out in front of it.
- **Falling:** whoever falls out of the bottom is put back on the landing, unhurt, with everything they carry.
- **The ground:** islands and ruins are Fold Stone and its bricks, which can't be broken, so the ruins can't be mined for
  their frames. Players bring their own blocks, or fly.
- **The towers' floors and stairs** (John's ask, built in 0.3.3, not yet seen in game): the spire, the citadel's keep, the
  gatehouse and the small tower have floors of **Fold Tiles**, sandy gold against all the violet, and their steps are stairs.
  The generator checks that every floor can be walked to without a jump. The tiles' model lights them a little
  (`TILES_LIT` in `gen_data.py`), because the violet sky turns anything pale pink. Neither block can be broken. Ruins that
  were already there get theirs as they load (`OuterFold.touchUp`), which only ever swaps the Fold's own stone, so
  a redrawn ruin has to keep its size and its blocks where they were.
- **The ruins,** eight of them in three kinds, about one every nine chunks each way; one with no island near it hangs in the
  void on ground of its own. Lootr gives each player their own chests:

  | Ruin | Share | Guards | Core shards | Also |
  |---|---|---|---|---|
  | Small (ring, tower, arch) | 50% | none | 1, half the time | Eternium, Charged Ender Pearls |
  | Mid-size (chapel, well, gatehouse) | 35% | 3 | 1–2 | Eternium, antimatter pellets, Insanium Essence, a chest of supplies |
  | Large (citadel, spire) | 15% | 7 | 3–4 | More of all that, an Arc Blade Unit 25% of the time, a Core 10% of the time; a doorway back to the landing |

- **Spawners** (John's ask): each large ruin has two, one with Resonators mostly, by the best chest, and one with Entropy
  Blazes and Skeletons, by the lesser ones. Each sends one creature every 15 to 30 seconds while a player is near. They're
  Minecraft's own spawner, so a pickaxe breaks them, and that ends it. The mod caps what they've sent (`OuterFold.onSpawnerMob`):
  three within 48 blocks, and one more for each player there; the ruin's guards don't count. First guesses.
- **Shards:** eight **Entropy Core Shards** round an Eternium Ingot make a Core. A ruin gives about 1.4 shards on
  average, so a Core takes each player five or six ruins; the Epilogue asks for 15 Cores in all. First guesses, tuned in play.
- **For testing:** `/eternalblade fold outer [players]` goes there without a Gate, and
  `/locate structure eternalblade:outer_ruin_large` (or `_mid`, `_small`) finds a ruin.

### Entropy's creatures

Entropy builds its constructs out of what it has unmade: stone split with its violet light, and copper. Five are built
(`entropy/`; their models and textures are drawn in `tools/gen/entropy_art.py`, from John's concept art). None spawns
on its own yet: they wait on the Breach and the Fold. Until then each has a spawn egg, for testing.

They're built to stand up to the Eternal Blade: the Blade's 10,000 a hit (15,000 for a critical hit or an Arc Blade)
takes two to five hits to break one. Each counts its own body, as Entropy does (`entropy/EntropyMonster.java`), and
its max health is its body, so its health is what's left of it; nothing heals them. Any other hit
lands (it knocks them back and draws them) but does at most 20, however hard it hits, so only the Blade can break
them. At [the Breach](#the-breach), before the Blade, only a sliver of each gets through the crack, a few hits to
break (the table's Breach column). Their hits are made for the
Fold, where the Eternal Armor is at its weakest; outside it they can't touch a player in a full set.

| Creature | Body | Blade hits | At the Breach | Armor | Damage | Through the Eternal Armor in the Fold | What it does |
|---|---|---|---|---|---|---|---|
| Entropy Zombie | 20,000 | 2 | 50 (3 hits at 20) | 6 | 120 | 9 | A zombie half turned to stone. It fights like a zombie, but the sun doesn't burn it. Drops rotten flesh. |
| Entropy Skeleton | 25,000 | 3 (2 critical) | 75 (4) | 4 | 140 | 10 | Stone and copper. Its right arm ends in a stone blade that's part of it, so it fights up close and never drops it. Drops bones. |
| Entropy Blaze | 30,000 | 3 (2 Arc Blades) | 75 (4) | 4 | 100 up close, 100 a bolt, 60 an arc | 7, 4 | Hovers like a blaze but fights harder: volleys of four violet Entropy Bolts (which don't burn, so fire resistance and the Ember Core don't help) a quarter of a second apart, a second's wind-up and two seconds' rest. It closes in when its target is more than 14 blocks off and climbs fast after a flier. Every 8 to 10 seconds it crackles for three-quarters of a second and throws a Resonant Arc, as a Resonator does. Water doesn't hurt it. |
| Entropy Resonator | 50,000 | 5 (4 Arc Blades) | 140 (8) | 8 | 150 (a punch), 60 an arc | 11, 4 | Flies on a jet pack at about 16 blocks a second (faster than creative flight, slower than sprint-flying) and punches when it catches up. Every 10 seconds its tuning forks hum for a second, crackling, and it throws a Resonant Arc: 3 seconds of Paralysis. Drops copper ingots. |
| Entropy | 1,000,000 | about 100 | never comes through | | See [Entropy](#entropy) | | |

The Fold column is for a full set with Protection IV on every piece, on Normal; see [Entropy](#entropy). All five
breathe underwater, and the Blaze, the Resonator and Entropy take no falls. Their bolts, arcs and stones pass through
one another, and none turns on another. All the numbers are first guesses.

**Paralysis** (`entropy/Paralysis.java`): while it lasts, nothing moves, jumps, flies, attacks, mines or uses an
item. A player's movement keys and clicks are dropped by their own game, and the server refuses what those would do
anyway. A shield that blocks the arc blocks the paralysis too, and so does anything that keeps the hit from landing.
The Eternal Armor's shield doesn't: a hit it soaks still lands. An arc punched back, as a ghast's fireball can be, paralyzes what it hits next,
a Resonator included. Paralysis can't be stacked: an arc that lands while it lasts doesn't add to it, and for four
seconds after it wears off nothing can paralyze that player again, so a crowd of Resonators and Blazes can't keep
someone frozen.

## The Epilogue

A chapter of the quest book after the finale (`epilogue` in `tools/gen/quests.py`), hidden until Entropy first falls.
It's what the story leaves behind: Entropy, fought again for its Cores, and the creative items the Cores make.

- **The hub, Pieces of Entropy,** says how the rematch works (see [Fighting Entropy again](#fighting-entropy-again)) and
  what a Core is for.
- **Creative Essence,** next to the hub: a Core and an Insanium Block, and the start of every creative item.
- **One quest for each of the 16 creative items** (see [What the Cores make](#what-the-cores-make)), each needing only
  Creative Essence, so players spend their Cores in any order: eight power sources on an inner ring round Creative
  Essence (the Meridian Engine among them: the finale's old optional quest for it moved here), the other eight on an
  outer ring.
- **Three optional quests for [the Outer Fold](#the-outer-fold)** (its coordinates, going there, eight shards), in a lane
  under the hub.
- **The last quest, Everything, Without End,** needs all 16 and gives the three creative items that copy items, which
  nothing makes: Mekanism's Creative Bin, AE2's Creative ME Storage Cell and Modular Routers' Creative Module. Its lines
  to the 16 are hidden, since they'd cross the whole chapter.

## Making it a team challenge

- **Clues across journals:** a journal gives half a set of coordinates or a cipher keyed to an earlier page, so the
  team has to read the story, not just tick boxes.
- **Two places at once:** chapter 8's off-world link, defending the Breach and the shield crystals reward a team
  that splits up.
- **Big production goals:** the Eternium Blend and powering the Forge, the Gate and the Uplink reward teams that
  split the work.
- **Fair loot:** Lootr gives each player their own copy of a chest, so teammates never take each other's clues.
- **Shared progress:** FTB Teams shares quest progress across the team.

## Keeping the progression honest

The vault doors open only for a player wearing that chapter's Relic, so no other gear can skip a Relic. The rest of
the pack is set up so nothing gets around the doors or hands out the Relics' biggest perks early:

- **Vault walls and doors are unbreakable,** like bedrock, so quarries, the Digital Miner, Mining Gadgets and Building
  Gadgets can't dig around a door. The same goes for the Fold arena's frame.
- **Creative flight comes from the Skyward Gyroscope,** and later from a MekaSuit and the Eternal Armor. The pack turns
  off Mystical Agriculture's Flight augment (see MODS.md). Jetpacks (Iron Jetpacks,
  Mekanism's, Stellaris's jet module) stay: they run on fuel or power and aren't creative flight. Other perk gear, like Mystical Agriculture's fire resistance augment, stays too: it makes a
  chapter easier but can't open its vault.
- **Explorer's Compass** can't find the companion mod's places (the Waygate, Halcyon's ruined towns, the Maelstrom):
  they aren't structures, but built by the mod's own code once their land loads, and chapter 7's quests give maps to
  them. `config/explorerscompass-common.toml` also sets `structureBlacklist = ["eternalblade:*", "minecraft:mansion"]`:
  the first in case the mod ever adds a structure of its own, the second because chapter 3's woodland mansion map comes
  from a master cartographer (with Easy Villagers' Trader), not the compass. The compass still finds everything else,
  including the other structures the Meridian vaults are built under (they aren't structures of their own), which is
  how the quests expect players to find them.
- **FTB Essentials:** `/home`, `/sethome`, `/back`, `/spawn` and `/tpa` are for everyone. `/fly` and `/god` are for
  server admins only (FTB Ranks). The Fold's seal still blocks `/home` and `/back` out of the Fold.
- **JourneyMap:** teleporting to waypoints is for server admins only (its server setting).
- **Graves in the Fold:** a player who dies in the Fold leaves their grave there. Their Grave's Key takes them back to
  it, and once they've recovered it Entropy banishes them to a random spot in the Overworld (see
  [Coming back by Grave's Key](#the-finale-the-fold)); test it.
- **Corail Tombstone without its magic:** the pack keeps its graves, Ghostly Shape, the Grave's Key, its enchantments
  and its decorative blocks, and takes out everything else (see MODS.md). Its tablets could teleport into a Meridian
  vault past the Relic's door (Cupidity), find a Halcyon or Moon structure before the story gets there (Lost
  Tablets), or move a player into the Fold; its Flying Carpet gave creative flight before the Skyward Gyroscope, and
  its Receptacle of Soul and Voodoo Poppet stood in for the Last Breath Locket.

## How it's built

| Layer | Where | What |
|---|---|---|
| Modpack | this repo (packwiz) | Mod list, configs, quests (`config/ftbquests/quests/*.json5`), scripts, the Codex |
| Companion mod (`eternalblade`) | `mod/` in this repo | Relics (Curios), the Meridian vaults and their doors, the Breach Stabilizer and Entropy's constructs, the Eternal Forge, Eternium, the Eternium Generator and Meridian Engine (and the nether star blocks the generator needs), the Eternal Armor and Blade (flight, shield, a MekaSuit underneath, Arc Blade), the MekaSuit's Space Modules, the pack's game rules (no wandering traders), the Uplink, the Waygate and Halcyon, the Fold dimension, Gate and arena, Ada's stasis cell, Entropy (GeckoLib), player-count scaling, journals added to structure loot, explorer maps that lead to the right places |
| Scripts | `kubegroovy/` in this repo | Recipe changes that tie the mods together, JEI hiding; `kubegroovy/data/` turns off recipes the pack doesn't want |
| Storms | jdelano/storms | The weather in Halcyon and Entropy's Tempest. Version 1.11.1, on CurseForge, has everything the pack asked for (below) |

**What Storms gives the pack:**

- **1.9.0:** the `dimensions` list (see [Halcyon](#halcyon)); wind on flying players (`affectFlyingPlayers`, on by
  default, so the wind pushes and floods sweep survival players who fly with the Skyward Gyroscope); and Shaken Sand,
  which goes into the Storm Core.
- **1.10.0:** tornado watches (a supercell that will make a tornado is within 1200 blocks) and warnings (a tornado is
  on the ground within 900 blocks). With `alertsPreventSleep` on, as it is, nobody can sleep through either, and
  sleeping clears the storms that aren't pinned.
- **1.11.0,** from the spec "Storms: changes for The Eternal Blade", which gives the details and tests:
  1. **Storm shelter attributes** `storms:wind_resistance`, `storms:quake_resistance` and `storms:storm_sight` (0 to
     1, read on both sides), which the Stormeye Anchor (and the Eternal Crown) set to 1. The `storms:wind_immune` tag works only by entity
     type.
  2. **The `storms.storm_lightning` tag on storm lightning bolts,** so the Anchor can cancel the strike itself and not
     only its damage (vanilla's `thunderHit` still sets the player alight). A Weather Controller's strikes don't carry
     it.
  3. **Pinned storms:** `/storms supercell|hurricane|rainstorm|blizzard|sandstorm ... pinned <radius>` keeps a storm
     within `radius` blocks of where it was placed until `/storms unpin <id>` or `/storms clear`; a pinned supercell
     given a lowest rating makes tornadoes of at least that rating one after another. Pinned storms stay when nobody
     is near, put out no tornado watch, survive sleeping and don't count toward natural storm limits. They make the
     Maelstrom and the eyewall in Entropy's Tempest.
  4. **`dimensionFrequencies`,** natural weather per dimension (see [Halcyon](#halcyon)).

- **1.11.1:** the Weather Controller's storm limit leaves out pinned storms, as natural spawning already did, so the
  Maelstrom doesn't keep every controller in Halcyon busy. It's the first version on CurseForge, and the pack lists it
  there (`mods/storms.pw.toml`), as it does Iron Vault.

Entropy needs no API to call up storms: the `/storms` commands already take a position and a strength. They work
only in dimensions on the `dimensions` list, so the Fold must stay on it. A dimension named there in full counts
whatever its sky; only the wildcards need a sky and no ceiling.

**Big energy numbers:** NeoForge's energy API counts FE in 32-bit integers (about 2.1 billion at most), so the
Forge, Gate and Uplink keep their own progress in 64-bit counters and take power in whatever amount arrives each tick.

**Moving the power:** the Forge (through its Power Port), the Gate and the Uplink take power with no cap, so the simplest setup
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

### What's built so far

**Phase 1 (done):**

- **The quest book:** the prologue, chapters 1 to 9 and the finale, 387 quests, plus the Exchange. Each chapter stays
  hidden until the previous chapter's vault is done. Every quest pays some experience, an item that helps with what
  comes next, and **Meridian Marks** (`eternalblade:coin`), about 2,000 across the story. Every armor tier and heart
  canister has its quest, in the chapter the table above puts it.
- **The Epilogue,** after the finale (see [The Epilogue](#the-epilogue)): a hub on rematches and Cores, a quest for each
  of the 16 creative items made from Creative Essence (a Core and an Insanium Block), and a last quest behind all of
  them that gives the three that copy items.
- **Hearth and Home:** an optional side chapter for building, between the Epilogue and the Exchange, with no story and
  every quest optional: one lane per family of building mods (Macaw's, MrCrayfish's furniture, FramedBlocks and Camol,
  Chisel 3, Crystalix and Luminax, Construction Sticks, Utilitarian and AllTheCompressed, Dyenamics, and Transmog).
  Its quests take any item from a mod through FTB Filter System's `mod(...)` filter.
- **The Exchange:** the last chapter, a shop. Each offer is a repeatable quest whose task takes Marks; every offer but
  potatoes stays hidden until the quest where the player first makes or finds that thing (torches after the prologue's
  torches, an Elytra after the End city's, a Nether Star after the first Wither), so the stock grows with the story.
  Two caches sell one random find from an FTB Quests reward table.
- **The nine Relics,** worn in a nine-slot Curios slot, with their recipes. A Schematic stays in the crafting grid, so a
  team can share one.
- **The Relic perks that need nothing from a later phase:** all of each Relic's perk, the Dynamo Heart's too now that the
  Uplink is built. The Stormeye Anchor blocks hail, tornado and debris damage, stops storm lightning striking its
  wearer at all (not only its damage: a strike would still set them alight), pulls players out of the void, and sets Storms 1.11.0's three shelter attributes (above) to 1, so the wind can't move its wearer,
  earthquakes can't throw them and storms don't blind them. The Eternal Crown gives every Relic's perk.
- **The Legend of the Meridian and its telling** (`story/Intro`, `client/IntroScreen`): the first time a player joins,
  they're given the book and shown the legend as ten title cards, each picture slowly drawing closer with its line
  under it and a sound. The theme plays under it from the top, and the cards keep time to it: each is held up to 1.6
  times its reading time to fill the song (about 15 seconds a card), and the last, the pack's key art, stays up after
  its words until the song ends, a little over three minutes in all. Space moves on, Escape skips; sneak and use the
  book, or type `/eternalblade legend` (open to everyone; the mod's other subcommands are for game masters), to see it
  again. In single player it pauses the game; on a server nothing hurts the player while it plays (four minutes at
  most). The cards are drawn by `tools/gen/intro_art.py` from paintings in `tools/gen/intro/` (cards 1 to 9;
  the prompts they were made from are in `PROMPTS.md` there), and the last is the pack's key art.
  A card with no painting falls back to a pixel-art drawing.
- **The pack's music** (`client/ThemeMusic`, `registry/ModSounds`), fourteen tracks and four stings made on Suno with
  John's Pro plan, which gives a commercial licence for songs made while subscribed: the main theme, **"Blocks at Dusk"**, in place of
  vanilla's menu music (the title screen and every other screen shown with no world loaded) and under the legend's
  telling; Halcyon's, **"Islands at Dusk"**, the theme slower and lonelier, in place of vanilla's game music while in
  Halcyon (taking over within half a minute of arriving, as the End's does, and coming back a minute or few after it
  ends; underwater, vanilla's underwater music still plays); the fight's, **"Cracked Violet Stone"**, over and over in
  the Fold from the moment the player arrives while Entropy stands (the Fold's state says so twice a second, before
  its bar comes up; the bar asks for boss music too, as the Ender Dragon's does), and **"Part 2"**, harder, once the
  crystals have lit again at half its body, stopping once Entropy falls or the player leaves the Fold, with
  twenty seconds' quiet after; the Fold's own, quieter, the rest of the time there; Ada's theme from the moment her
  cell opens until the player leaves the Fold, when the ending takes over (a change of dimension stops the game's
  sounds); and three for places only the server knows about, told to each player's game once a second
  (`story/MusicPlaces`), over and over while they're there and stopping, with twenty seconds' quiet, when they leave or
  it's done: **"Breach"** while a Breach Stabilizer within 48 blocks holds its crack open, **"Maelstrom"** within 320
  blocks of the Maelstrom's eye while the engine's heart still beats, and **"Archive"** within 40 blocks of Dov
  Arkell's door; and the ending's, **"The Final Homecoming"**, under the closing text, which scrolls
  at the pace that brings "The End" up 25 seconds before the song ends and stays until it has (the credits list every
  mod in the pack, two to a row, from `mods/*.pw.toml`: run `gen_data.py` again when the mods change). The telling and
  the ending play their songs themselves (`client/ScreenSong`), from the top, with nothing else under them and a
  minute's quiet after. The mining dimension has its own track, "Mining", in place of vanilla's (a minute to three
  between plays). In the overworld, "Day", "Night" and "Underground" join vanilla's game music: when a song ends, the
  next is one of the pack's 40% of the time, picked for where the player is (below sea level with no sky above:
  Underground; after dark: Night; otherwise Day), as far apart as vanilla's and never cutting a song off. Elsewhere,
  vanilla's game music plays as before. The vault's sting, six seconds, plays the first time each vault door is
  opened in a world (`vault/VaultSeals` remembers which), for everyone within 24 blocks; the journal's, seven seconds,
  the first time each player gets each Meridian journal or the Forge's plans (their hidden Codex advancements); a
  Relic's, five seconds, whenever one is crafted; and the Blade's, nine seconds, when the Eternal Forge finishes the
  Eternal Blade, for everyone within 24 blocks. They play on the Music slider over whatever else is playing, and
  never over each other: one that comes due while another plays waits for it to end, and the same one twice in a
  row (a stack shift-clicked out of the grid) plays once (`story/Stings`). `tools/gen/music/PROMPTS.md` has the prompt each was made from. The sources are in
  `tools/gen/music/`; `tools/gen/music.py` brings each to -20 LUFS (between vanilla's menu and game music; they came at
  -15 to -17) and writes it as Ogg Vorbis.
- **The journals,** read in a book screen, and **the Codex** (Patchouli): picking up a vault's journal reveals one
  square of the Blend.
- **The Eternium Blend,** a recipe JEI doesn't show; the Eternium Ingot and blocks; the nether star blocks.
- **The Meridian vault doors,** which open only for someone wearing that chapter's Relic. Redstone, explosions and
  pistons can't open or break them.
- **The dig site** (`site/DigSites`): claiming the brush quest runs `/eternalblade dig_site`, which picks dry, level
  ground in the nearest land nobody has explored (at least 150 blocks out), gives the player a map to it, and builds
  the site once its chunks load: a pit of suspicious gravel (sand in a desert) among broken stone pillars, with a
  signal fire. The middle of the pit always holds journal 1; the rest hold Marks, nuggets and sherds. Desert temples
  sometimes needed travelling thousands of blocks, and their few suspicious blocks hide under the floor.
- **Loot:** journal 1 also in trail ruins, desert temples and desert wells, and five Schematics in their chapters'
  structures; the Leadheart Filter's is in Oren Vask's bunker (see the vaults, below), and the Dynamo Heart's in
  Stellaris's lunar outposts until the Meridian lander is built. A buried treasure map (`loot_table/maps/`), which the
  Exchange sells through `/loot`. The Stormeye Anchor's Schematic is in Halcyon's storm cellars, and the Lumen Lens's
  is in the survey camp outside every ancient city (`vault/SurveyCamp`, built with the city's Archive, on cave floor clear
  of the city; `/eternalblade survey_camp` builds one by a player, for worlds whose Archives came before the camps).
- **Chests suited to the chapter** (John's call: chests should feel rewarding, with a fair chance at the chapter's
  own things, and never anything from a later chapter). The companion mod keeps each player's chapter (`story/Chapters`:
  0 the prologue, 1 to 9, 10 the finale and after), which each chapter's journal quest and the finale's first quest
  set with an invisible reward FTB Quests claims for every member of the team (`/eternalblade chapter reached <n>`).
  Lootr rolls each player's own copy of a chest the first time they open it, with them in the roll, and
  `loot/ChapterLootModifier` then takes out anything the quest book first asks for in a later chapter (the item tags
  `eternalblade:chapter/1` to `/10`, which `tools/gen/quests.py` writes into `kubegroovy/data` from the book, leaving
  out the mod's own items and a few everyday things such as apples, paper and buckets), makes up each stack it took out
  with a roll from the player's chapter, and half the time adds one more (`loot_table/chapter_loot/chapter_<n>`, the
  chapter's own materials, written by `tools/gen/gen_data.py` with the chance). Only what a player opens: not drops,
  fishing, trial vaults, brushing or machines, and not the mod's own chests. `/eternalblade chapter` shows a player's
  chapter and `/eternalblade chapter set <n>` sets it, for testing or for a world begun before the chapter was kept.
  **Nothing a player hasn't had** (John's call): within their chapter too, something those tags hold comes out of a
  chest until the player has held one of their own, however they came by it (`story/Unlocks`: every two seconds the
  mod looks over each player's inventory and remembers anything new; per player, since Lootr's copies are, so a
  teammate handing one over unlocks it). Made up the same way, but each make-up roll keeps only what they may have:
  three tries at their chapter's pool, then one at each earlier chapter's. What's found only in chests is left off the
  lists, or nobody could ever get their first (`CHEST_ONLY` in `tools/gen/quests.py`: the Heart of the Sea, the
  Netherite Upgrade template, the elytra and the Ward trim; a new quest that asks for such a thing adds it there).
  A player who had got this far before the mod kept count starts with everything from the chapters before theirs.
  `/eternalblade unlocks` shows how much a player has unlocked and `unlocks reset` forgets it, for testing.
  **Nothing from another world** (John's call): something found in only one dimension is taken out of a chest in any
  other and made up the same way, and the chapter pools roll it only where it's at home (a `location_check` on its
  entry), so an Overworld chest never gives chapter 2's cloggrum, chapter 4's blaze rods or chapter 8's desh. The lists
  are `DIMENSION_BOUND` in `tools/gen/gen_data.py`, written as item tags (`eternalblade:from/<namespace>/<path>`, all
  in `eternalblade:dimension_bound`): the Nether's (quartz, blaze rods, glowstone, netherite and more), the End's
  (shulker shells, chorus, elytra), the Undergarden's metals and crystals, the Moon's desh, and the Overworld's own
  (trial chamber, ancient city and ocean monument finds, amethyst, Mekanism's raw ores), which the mining dimension
  shares. Only what's found nowhere else is tied: not raw iron (the Undergarden and the Moon have iron ore) or titanium
  (in the Overworld and on the Moon), nor anything crafted.
- **Grindstone books:** an enchanted piece over a plain book gives the book its enchantments (`recipe/GrindstoneBooks`;
  see [the armor chain](#the-armor-chain)).
- **The Space Modules** for the MekaSuit and the Eternal Armor, in two tiers (see
  [Breathing on the Moon](#breathing-on-the-moon)). Mekanism is a required mod of the companion mod.
- **No wandering traders** (`world/WorldDefaults`): the companion mod turns off the `spawn_wandering_traders` game
  rule the first time a world starts with it, older worlds included, and only that once, so
  `/gamerule spawn_wandering_traders true` brings them back for good. Game rules the pack wants later go in the same
  place, each set once per world.
- **The armor chain's recipes** and Froststeel's removal, as data overrides (see MODS.md).
- **Explorer maps are charted once carried** (`map/MapCharting`). Vanilla searches for a map's structure while the
  chest opens, all in one tick; in this pack a map that finds nothing (When Dungeons Arise's maps search 40,000 blocks)
  froze the game for seconds. Loot now gives a blank map that remembers its search. Once it's in a player's inventory
  the search runs a few milliseconds per tick, more while the player holds the map, with its progress shown above the
  hotbar; then it swaps in the explorer map vanilla would have made, or a plain empty map. The search reaches at least
  100 chunks (treasure maps look twice as far as vanilla's) and at most 500 (8,000 blocks). It rules out spots by
  biome before working out the terrain's height there, which in this pack's worlds takes tens of milliseconds.
  Villagers' map trades are left to vanilla and charted at once: each ends in a filter that drops the trade unless
  its map is already a filled map, so a map left blank lost the trade, and master cartographers sold only the globe
  banner pattern (fixed: a trade's loot context is the only one with `additional_cost_component_allowed`).
  The master cartographer's woodland map points to the nearest structure in `minecraft:on_woodland_explorer_maps`,
  and When Dungeons Arise adds six of its dungeons to that tag (Shiraz Palace, Bandit Towers, Foundry, Keep Kayra,
  Infested Temple, Plague Asylum), so the map could lead to one of them instead. The companion mod overrides that one
  trade to use `eternalblade:on_mansion_maps`, which holds only the mansion (a tag removal would depend on load
  order). Tested on a server with When Dungeons Arise: the vanilla tag's nearest target was a dungeon, and the trade
  never pointed at it.

**Phase 2 (under way),** in story order:

- **The armor numbers** (`armor/ArmorStats`): every tier of the chain has the table's armor and toughness.
- **The mining dimension and its teleporter** (`world/MiningDimension`, `block/MiningTeleporterBlock`; the world itself
  is data from `tools/gen/gen_data.py`).
- **The Meridian vaults** (`vault/`), one for every chapter. Every host structure gets one (chapter 7's, in Halcyon,
  and chapter 8's, under Ada's workshop on the Moon, have no host): each ocean monument, Undergarden region with Infected Depths in it, woodland mansion, Nether fortress,
  dragon roost, Dungeon Crawl dungeon and ancient city. A host is noticed when the chunk holding its start loads (in
  old worlds too), and its vault is built once the chunks around it are loaded, like the dig site. Each is the same
  unbreakable room of Meridian stone (the chapter's door in front; a chest with the next journal, Marks and some of
  the place's riches at the back, which Lootr gives each player their own copy of; a plaque with the engineer's name),
  lined and approached to suit where it's hidden:
  - **Corin Hale (monument):** a flooded shaft in the core room's floor, beside the gold, to a flooded prismarine
    antechamber with two guardians in it. The vault is flooded too.
  - **Petra Quill (Infected Depths):** four lantern-topped dreadrock pillars around a stairway in the cave floor, in a
    patch of coarse deepsoil and utherium, with a rotbelcher by it. Below, a cracked depthrock antechamber with two
    rotwalkers, and a clean vault of depthrock tiles and cloggrum. The Undergarden is cut into 16-chunk regions, and
    each region with some Infected Depths gets one, placed from the biome layout before its chunks exist. Petra's
    Compass (`/eternalblade rot_compass`, given with the Purity Censer) points to the nearest: a compass with
    a lodestone target and no lodestone, since no map shows anything under the Undergarden's ceiling. It finds the
    nearest region with Infected Depths (within 2,048 blocks, counting from where the player is, scaled 4 to 1 if
    they're not down there), notes it as a site, and points to the vault's door once it's built, its spot until then.
  - **Mirela Ost (mansion):** a dark oak trapdoor in the ground floor near the middle of the house, over a ladder down
    to a hidden gallery (shelves, log pillars, a red runner, cobwebs) with an evoker and two vindicators. The vault is
    panelled in dark oak.
  - **Tobias Krell (fortress):** a hole ringed in red nether brick in the middle of the first crossing, and a shaft
    down to a lava cistern 23 blocks deep (basalt where it meets open air). The vault sits on its floor, cased in
    blackstone and gilded blackstone, its door on a ledge. Dry inside: lava can't get past a door.
  - **Sefa Lind (roost):** an island floating 45 blocks over the roost, scorched, frozen or crackled to match the
    dragon, with dragon bones and its hoard's piles on it. The vault on top is cased in the same stone, and inside the
    hoard is piled around the chest. Only reachable by air.
  - **Oren Vask (dungeon):** a bunker under the dungeon's lowest floor. A ladder drops into a concrete entry room; a
    corridor runs past a lab (the Leadheart Filter's Schematic, in a chest) and a bunk room (supply barrels) to the
    reactor hall's sealed door (`block/StarDoorBlock`), which a Nether Star opens for good. In the hall the reactor's
    core (`block/ReactorCoreBlock`) is still running: while Mekanism is loaded it keeps the radiation at 1,000 Sv/h at
    the core (falling off with the square of the distance: 40 Sv/h five blocks out, a few in the upper rooms). It stays
    in the bunker (John's call): Mekanism would carry it through the rock to the dungeon and the surface (about 1 Sv/h
    thirty blocks up), so the core's source gets a box that fits the bunker, 25 blocks across either way and from 4
    below the core to the hall's ceiling, and nothing outside it feels the core, a Geiger counter included
    (`compat/mekanism/ReactorCores`, kept in a list saved with the world). A Hazmat suit, the Radiation Shielding
    augment or the Filter keeps it out. All three give Mekanism's full radiation
    shielding, so no dose builds up: the Filter's from its Curios slot (`compat/mekanism/Radiation`), since blocking
    only radiation's damage still let the dose drain hunger fast beside the core (John found this in game), and the
    Eternal Crown's the same way (his son found that one). The hall is sealed in Meridian bricks all round, like a
    vault, so no one digs past the star door (0.3.1; one built before that has plain concrete walls). The vault is at the
    hall's far end.
  - **Dov Arkell (ancient city):** deepslate stairs from the city's floor, near the middle, down to a reading room of
    shelves the sculk has got into, with two shriekers that can still call the Warden, two sensors and candles. Under the room's first lantern
    stands Dov's sculk lock (`block/ArchiveLockBlock`, John's idea): until a Warden Tendril is set in it, the vault door
    stays shut, Lumen Lens or no, as Ilse's does until her pedestal holds the heart (both are `block/VaultLock`s). A
    Warden a player kills always drops a tendril (a loot modifier). The vault is walled in books.
  - **Ilse Marrow (the Maelstrom, in Halcyon):** there is one, under the wreck at the Maelstrom's eye (see
    [Halcyon](#halcyon)). Stairs between two Meridian pillars in the crater's floor go down to a hall of tuff and
    weathered copper, with copper columns and copper bulbs. The vault is walled in copper. The door stays shut until
    the engine's heart is set on the pedestal in the middle of the hall.
  - **Ada Vane (her workshop, on the Moon; John's idea):** her bunker, built with the workshop (`vault/WorkshopVault`).
    A Meridian Hatch (`block/MeridianHatchBlock`) in the hall's floor, beside the cage with her burnt-out Stabilizer,
    stays sealed, redstone and all, until the Breach's reading completes (`AdaWorkshop.unsealHatch`) or someone
    carrying the Fold Coordinates tries it; then it's an ordinary hatch, so a team can follow. A ladder in a shaft drops
    to her shelter: plated walls, a runner in her blue, her cot, two lockers (`chests/ada_shelter`), a radio with its
    aerial and her note. The vault at the end, under the hall toward the pad, is plated like the workshop. Everything
    below the floor is cased in Meridian stone, and the hatch sits in a frame of Meridian bricks (the hatch lies in the
    top of its block, so beside an ordinary floor a player could break the block next to it and crawl in under it), so
    the hatch is the only way in. `/eternalblade workshop bunker` builds
    it under a workshop built before it was part of one.

  `/eternalblade vault list` lists the vaults found so far, nearest first, and `/eternalblade vault here <kind>` builds
  one where an operator stands, the way in facing the way they look, to see what it looks like (the fortress's opens a
  lava cistern under their feet). It counts as one of the world's vaults from then on (in the list, and for the
  Archive's music).

- **Halcyon** (`halcyon/`; the world itself is data from `tools/gen/halcyon.py`): the dimension with its ground,
  floating islands and their ruins, and endless dusk. Also:
  - the Waygate (the ruin at home, its Core, and Halcyon's one-way gate);
  - the ruined capital and towns with their storm cellars;
  - the Maelstrom's wreck, its storms and Ilse's vault.

  Chapter 7's quests give a map to each in turn. Operators can look at and test them with these commands:
  - `/eternalblade waygate here|travel|info`: build the ruined gate where they stand, cross either way as if through a gate,
    or show where both gates are.
  - `/eternalblade town here|list|map|signs`: build a town where they stand, list the towns, get a map to the nearest
    one, or point the capital's signposts with arrows.
  - `/eternalblade maelstrom here|map|storms|heart|info`: move the Maelstrom to where they stand and build it, get a
    map to it, start its storms again, get a Heart of the Engine, or show where it is. `here` and `storms` pin a new
    set of storms; the old set stays until `/storms unpin` or `/storms clear`.

Every vault quest is done when players hold the journal (or the Forge's plans) from the vault's chest; chapter 8's also
asks for the Fold Coordinates.

**Later phases:** the Meridian lander (Ada's workshop and the Breach are built: see
[The Breach](#the-breach)), the Eternal Armor, the Fold and Entropy. **The Eternium Generator and the Meridian Engine
are built** (see [Eternium power](#eternium-power)), and so are the Cores, the rematch and the Epilogue (see
[The Epilogue](#the-epilogue)). **The Eternal Armor's defense and the Crown's Relic perks are built:** a full set takes every hit on its
shield first, in every dimension, and the Crown alone gives every Relic's perk (creative flight among them, from the Gyroscope's). **The shield and the
Uplink are built** (see [The Eternal Armor](#the-eternal-armor)), and each piece is a MekaSuit underneath, taking the MekaSuit's modules. **The Blade is built:** 10,000 damage a hit and the Arc Blade's
15,000, each Arc Blade for 100M FE of the Blade's own charge (see [The Eternal Blade](#the-eternal-blade)). **The
Eternal Forge is built** (see [The Eternal Forge](#the-eternal-forge)): it makes Eternium and forges the four armor
pieces from their MekaSuit pieces, keeping their modules, and the Blade from the Meka-Tool at the top of
[the sword chain](#the-sword-chain), a Meka-Tool underneath with its Arc Blade Units; and the Eternium Pickaxe (from a
dragonsteel one), Axe and Shovel (from netherite ones), which with two sticks make the Eternium Paxel (see [The Eternium tools](#the-eternium-tools)). **The Fold Gate is built** (see
[The finale: the Fold](#the-finale-the-fold)): the frame and controller, the charge and upkeep, the collapse and the
seal; the Fold Coordinates come from the Breach. **Entropy's creatures and
Entropy's body are built** (see [Entropy's creatures](#entropys-creatures)), with spawn eggs; nothing spawns them yet.
The constructs take two to five Blade hits. Entropy has its own six attacks, calls more constructs as it breaks, and
turns its nine weapons on the fight every tenth of its body, the Verdict last (see [Entropy](#entropy)).

## Every major mod in the quest line

Every mod with real content should turn up somewhere in the quests; libraries, performance mods, JEI and its add-ons,
shaders, menus, minimaps and config tools don't need to. The list below is the content the quests don't reach yet,
with where each could go; tick a box once a quest uses it. Already in the quests: Iron Vault, Mekanism and its
Generators, Flux Network Recreated, Storms, Stellaris, The Undergarden, Ice and Fire, Mystical Agriculture, Hostile
Neural Networks, Powah, MFFS, Pylons, Waystones, Easy Villagers, Explorer's and Nature's Compass, Iron Furnaces,
Sophisticated Backpacks, Comforts, Crafting on a Stick, Dungeon Crawl, Baubley Heart Canisters, Wither Skeleton Tweaks,
Croptopia, Cooking for Blockheads, Spice of Life, Integrated Tunnels, Curios, FTB Chunks and Ultimine, JourneyMap.

**Tech and automation**
- [x] Applied Energistics 2: its Growth Accelerators, beside Mystical Agriculture's farm (chapter 5), are why it's in
  the pack; certus quartz from meteorites, the charger and fluix on the way. *Built:* chapter 5, The Charger,
  Certus Quartz, Fluix and Growth Accelerators, after A Bigger Essence Farm.
- [x] Integrated Dynamics: a logic side lane. *Built:* chapter 4, optional: Menril and Logic Networks, off the
  journal. Integrated Terminals and Integrated Crafting were removed instead: Iron Vault is the storage network.
- [x] Pipez, Modular Routers, Super Factory Manager: moving items, simplest to most capable (chapters 2, 3 and 6). Super
  Factory Manager's quest gives a disk programmed to run the whole fissile fuel line; LaserIO is out (nothing used it).
  *Built,* optional: Pipes (chapter 2, off the Energy Cube), Modular Routers (chapter 3, off the Smelting Factory),
  Lasers and A Factory Manager (chapter 4, after Ore Tripling).
- [x] Mining Gadgets, Additional Enchanted Miner: mining. *Built,* optional, in chapter 3 (they need only diamonds,
  obsidian and power): Mining Gadget off Diamonds!, A Quarry off Obsidian.
- [x] Agritech: Evolved; Mystical Agradditions, Mystical Automation, Mystical Agriculture Tiered Crystals: farming
  automation, beside Mystical Agriculture. *Built,* optional: A Planter (chapter 5, off the essence farm), the
  Prudentium Crystal and Mystical Automation (chapter 6, off the Inferium Crystal and altar), Insanium (chapter 7, off
  Supremium). Tiered Crystals turns off Mystical Agriculture's own Infusion Crystal (its recipe, and its place in the
  essence recipes) and gives each tier a crystal of its own: a tier's essence takes the crystal of the tier below,
  and each crystal is the next tier's essence and Prosperity Shards round the one before, from the Inferium Crystal
  (round an Inferium Gemstone) to the Supremium Crystal, and the Master Infusion Crystal round that with Insanium
  Essence. So the quest book's crystal step is the Inferium Crystal, and each essence quest says which crystal it takes.
  **Planters are quick, and quicker with every tier of farmland, but Growth Accelerators stay faster** (John's call: no
  grind, a steady climb from inferium to insanium, and the accelerators ahead because they take more to set up). A basic
  planter harvests every 40 seconds on plain farmland (Agritech's own time is 120), 30 on inferium, 25 on prudentium, 21
  on tertium, 17.5 on imperium, 14.5 on supremium and 12 on insanium. Chapter 5's accelerated farm averages 9.4 a harvest
  for each crop when it's all one crop, and 5.5 with mixed crops: each of the three or four accelerators beside a crop
  gives it a random tick every 10 ticks, one random tick in four grows it a stage (one in eight when a crop at its corners
  is the same kind), and the pylon harvests every 60 ticks. The time is a base over the soil's `growth_modifier`:
  `config/agritechevolved-common.toml` sets the base to 400 ticks, and 200 for the Advanced Planter (default 1,200 and
  600), which speeds up every soil, and `kubegroovy/data/agritechevolved/data_maps/item/soil_modifiers.json` sets the
  farmlands' numbers. Infused Farmland, made from biomass and good for every tier's seeds, comes to 20 seconds, so it
  doesn't skip the climb. Other soils keep Agritech's numbers: Mulch comes to 20 seconds, and the cruxes for nether star
  and dragon egg seeds to 11.

  **An Advanced Planter costs four Growth Accelerators** (John's call), in place of Agritech's iron ingots and redstone
  (`kubegroovy/data/agritechevolved/recipe/advanced_planter.json`): it takes half a basic planter's time, 6 seconds on
  insanium, so forty cost four times the accelerated farm's accelerators. Its speed modules are trimmed to 1.1, 1.15 and
  1.2 (Agritech's are 1.5, 1.75 and 2), so two MK3s and a Cloche come to 3.6 seconds, just behind the 3.5 of a crop with
  four accelerators around it; only fertilizer, which is used up, goes past that. The yield modules keep Agritech's
  numbers. The Composter takes the same speed modules, so its base time drops from 600 ticks to 216, and it's never slower
  than it was.

  **The pack's own crops grow in planters too.** A planter needs a recipe for each seed, and Agritech has one for every
  Mystical Agriculture crop but the companion mod's four, so the pack adds them, the same shape as Agritech's
  (`kubegroovy/data/eternalblade/recipe/planter/`): cloggrum and forgotten on any farmland, utheric on Prudentium
  Farmland or better, desh on Imperium or better. A new crop in `EternalBladeCrops` needs one as well.
- [x] Building Gadgets, Charging Gadgets. *Built:* Building Gadgets, then Copy and Paste, optional, in chapter 3 off
  Diamonds!; A Charging Station in chapter 2, a third way (beside the Wind Generator and the Energy Cube) to the
  jetpack's charging step (John's call).
- [x] A cloggrum crop (John's call): Mystical Agriculture has no Undergarden crops, so the companion mod registers one
  through Mystical Agriculture's plugin API (compat/mysticalagriculture/). It's tier 1 (Inferium Essence and cloggrum
  ingots on the altar); Mystical Agriculture makes its seeds, essence, models and seed recipe as
  mysticalagriculture:cloggrum_*, and the mod adds the name and the essence's recipe (eight make six ingots). The
  Purity Censer takes two Cloggrum Seeds in place of its two cloggrum ingots.
- [x] A utheric crop (John's call): the Utheric Cluster, utherium's raw ore, as a tier 2 Mystical Agriculture crop from
  the same plugin, a step above cloggrum. Its seeds are a Prosperity Seed Base with four Prudentium Essence and four
  Utheric Clusters; eight Utheric Essence make six clusters, which still go through the Infuser with rogdorium, so the
  crop saves the mining, not the purifying. Its quest, Utheric Seeds, is optional, below Cloggrum Seeds in chapter 2.
- [x] A desh crop (John's call): Stellaris's Moon metal as a tier 4 Mystical Agriculture crop, from the same plugin. Its seeds take desh blocks, not ingots (John's call too), so a good haul from the Moon comes first: a Prosperity Seed Base with four Imperium Essence and four desh blocks. Eight Desh Essence make four desh ingots, as gold's do. Its quest, Desh Seeds, is optional, off Desh in chapter 8.
- [x] Iron Jetpacks: flight that runs on power, for the Undergarden's cliffs and chasms (chapter 2) and a way to the
  dragon roost (chapter 5). *Built:* a Copper Jetpack and an Iron Jetpack in chapter 2 (John's call: the Undergarden
  wants flying). The pack turns the wooden and stone jetpacks off (config/ironjetpacks/jetpacks, John's call), so copper
  is the only first jetpack, built a part at a time (coil, cell, thrusters, capacitor, strap); it waits for somewhere to charge
  it, a Wind Generator or an Energy Cube, either one (their charge slots; John's call, in place of a cheaper
  Chargepad). The iron jetpack upgrades the copper one, its parts a step at a time, and the Catalyst waits for it: the pack's
  Catalyst takes four iron capacitors in place of its copper ingots, so both jetpacks come before the Undergarden
  (John's calls). With wood gone, iron parts take
  Basic Coils in place of Advanced ones; gold still takes Advanced, diamond Elite and emerald Ultimate. A Diamond Jetpack in
  chapter 5 goes into the Skyward Gyroscope (John's call): Mekanism's own Jetpack and Armored Jetpack are turned off,
  and the MekaSuit's Jetpack Unit takes a diamond jetpack in their place. The Astrolabe takes a Blank Pattern in place of
  one of its ferrite ingots and waits for chapter 1's last network quest, so the patterns lane is part of the story
  (John's call).
- [x] Item Collectors, Ranged Pumps, Energy Meter: small utilities. *Built,* optional: Energy Meter (chapter 4, after
  Nether Quartz, as its comparator and observer take quartz), Item Collectors (chapter 4, off Ender Pearls), A Ranged
  Pump (chapter 4, after the vault). Utilitarian's Angel Block and Trowel are building tools, so it moves to the
  building lane. Cobblegen Galore was removed instead: no recipe needs much stone.

**Storage and economy**
- [x] DimStorage. *Built,* optional: A Dimensional Chest (chapter 4, off Ender Pearls). Sophisticated Storage, Storage
  in Motion and Functional Storage were removed instead: only the backpacks stay, and Iron Vault covers storage.
- [x] Easy Piglins: bartering in blocks, the Nether's Easy Villagers (chapter 4). *Built,* optional: A Barterer, off
  Piglins. Bartering opens from Piglins or the Barterer, so the Barterer can do the trading for the Fire Resistance
  potion, or the player can barter by hand.
- [x] Farming for Blockheads' market. *Built,* optional: A Market (chapter 3, off Villagers). wd's Selling Bin was
  removed instead: it had no prices or currency, and Farming for Blockheads' Shipping Bin already buys crops.

**Exploration**
- [x] When Dungeons Arise, Towns and Towers, Villages&Pillages, Underground Villages, Underwater Village, Nether Trials
  & Chambers: a "find one" side quest each, in the chapter whose part of the world suits it. *Built,* optional: A
  Sunken Village (chapter 1, off Set Sail), A Village Below (chapter 2, off the journal), A Village Somewhere New
  (chapter 3, under Villagers), When Dungeons Arise (chapter 3, after Evokers), A Witch Village (chapter 4, after the
  Brewing Stand, for the witches' drops) and A Nether Trial (chapter 4, after Wither Skeletons). Where a mod has many
  structures, a tag of the companion mod's (`eternalblade:dungeons_arise`, `towns_and_towers_villages`,
  `underwater_village`) lets any of them count.
- [x] Nullscape (the End), Spider Overhaul, More Dragon Eggs (GeOre was removed instead). *Built:* Spiders of Every
  Kind (prologue, off the bed: three kills of `#spider_overhaul:spiders`), and Nullscape and More Dragon Eggs in the
  text of chapter 5's Outer Islands and Dragon Egg (Nullscape keeps `end_highlands`, which the Outer Islands checks
  for).

**Building and decoration**
- [x] Macaw's (ten mods), MrCrayfish's Furniture: Refurbished, FramedBlocks, Chisel 3, Crystalix, Camol, Luminax,
  Dyenamics, Construction Sticks, AllTheCompressed, Utilitarian: an optional "build your base" lane, a quest per
  family. *Built* as a side chapter of its own, Hearth and Home (16 quests), since the story chapters have no room
  left; see the quest book above.

**Small extras**
- [x] Corail Tombstone (a prologue tip), Jonn's Trophies (boss rewards), Tool Belt, Training Dummy, Transmog, Lootr,
  Fireproof Boats, Jumpy Boats. *Built,* optional: Death Isn't the End (a prologue tip) and A Tool Belt (prologue,
  above Pack Mule), A Training Dummy (chapter 3, after Bookshelves), A Boat for the Lava (chapter 4, off Into the
  Nether), A Trophy (chapter 5, off the dragon, which always drops its own); Lootr and Jumpy Boats in the text of
  Shipwrecks and Set Sail. Transmogrification is in Hearth and Home.

## Still to decide

1. **Power figures:** the reference holds (one plain fusion reactor makes 19.6M FE/t, see
   [The endgame gear](#the-endgame-gear)); the shield and Arc Blade costs are left to tune in play (drafts set: 1,000
   points at 5M FE a point, a twenty-billion-FE reserve, a billion FE on each piece but the chestplate, 100M FE a
   throw).
2. **The Blend's cost:** decided: a Blend makes eight ingots (see [Eternium](#eternium)). If the finale still drags, an
   antimatter nugget (nine to a pellet) could take the pellet's square.
3. **Entropy's exact health (about 1,000,000 to start), the shield's size and the Arc Blade's cooldown** (1.5
   seconds with one Arc Blade Unit, shared out among up to four): play testing.
4. **The Breach's numbers:** slivers of the constructs come through, a few hits each (decided; see
   [The Breach](#the-breach)). Still open: how long the reading takes (draft 5 minutes), the waves, the slivers'
   bodies, the Stabilizer's strength, and how fast Entropy drains worn gear.
5. **Halcyon's storm settings:** how often each kind of storm forms there, and how strong they get.
6. **What the Cores make:** decided and built: Creative Essence from a Core, then every creative item but the three
   copiers from Creative Essence and its best survival version, at a crafting table (see [What the Cores
   make](#what-the-cores-make)). The Creative Rocket never needs fuel (decided and built).
7. **Chests that scale with the player:** decided and built: nothing from a later chapter, and a fair chance at the
   player's own chapter's things (see *Chests suited to the chapter*). Still open: the chance (draft one in two) and
   what each chapter's pool holds, in play testing.
8. **The Eternium Furnace:** built (see [The Eternium Furnace](#the-eternium-furnace)). Its recipe is a draft:
   five Eternium Ingots round a Netherite Furnace in the Eternal Forge.
9. **Tuning Entropy's own attacks** (the slam, barrage, hand, beam, tower punch, shrug and call) and its nine weapons: their
   damage, cooldowns, durations and speeds, and how many constructs it calls, in play testing.
10. **Where Entropy's creatures appear,** and how many: the Breach, the Fold, and anywhere else (the Archive?).

## Remind John later

- **Agritech: Evolved:** play with it and decide whether to keep it, maybe with its planters behind tiered recipes.
