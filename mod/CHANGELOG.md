# Eternal Blade Core changelog

What changed in each version, newest first. Each entry is written to paste into the changelog box when the jar goes up
to CurseForge (set the box to Markdown). Entries say what changed for players and keep the story's secrets. Changes
since the last release collect under "Unreleased", which becomes the next version's heading when it's released.

## 1.0.0

The first full release: the whole story of The Eternal Blade, from the first journal to what's past the last boss.

**Changes**

- Every team on a server can have its own Heart of the Engine now, and a lost one can be replaced. Once the heart has been
  taken from the wreck, wear the Stormeye Anchor and right-click the pedestal outside the vault below: a heart comes to you
  if you've never had one, or if the pedestal is still empty.
- Petra's Compass no longer leads to a spot that had no room for a vault. If you're carrying one when that turns out to be
  so, it swings around to the next nearest vault. Once the vault is built, it points right to the door.

**Fixes**

- Losing your connection or crashing during the finishing move on the last boss no longer leaves you floating when you come
  back. If you're already stuck that way, joining the world again fixes it.
- Closing the world just as the last boss falls no longer loses its rewards: they come when you're back in the arena.
- If you're dead when the last boss falls for the first time, you get its trophy when you respawn.
- The boss fight's protection from falls no longer carries over into another world you open without restarting the game.
- If something goes wrong while one of the story's places is being built, the game tries again. If it still can't, it tells
  the world's operators and, where there is one, the command that helps, instead of leaving it half built without a word.
- The same kind of error can't crash the world any more at the first dig site, the Waygate in Halcyon or its capital.

## 0.3.4 (Alpha)

**The last boss**

- The tops of the arena's towers aren't safe to camp on any more. Stay on one and it starts to glow, then burns you, harder
  the longer you stay. There's still time to fly up and put out a crystal.
- If you do camp up there, the boss punches the tower. The tower holds, but it shakes everyone off the top, and you can't
  fly for a couple of seconds (the fall won't hurt you).
- Its beam now reaches right across the arena, running on along the floor where it strikes it. It sweeps wider, then comes
  back the other way, so it lasts twice as long, and it hits twice as hard. Get behind a tower.
- Against two or more players it keeps one more Resonator in the air than before, and in its last third two more.

**Changes**

- The Last Breath Locket's bar shows all the time while you have the Locket or the Crown on: full and "Ready" when it will
  save you, counting down when it won't.

**Fixes**

- The Locket's bar said "Ready" too early after you used a grave's key to go back to where you died. The Locket itself was
  still recovering and wouldn't have saved you; now the bar tells the truth.

## 0.3.3 (Alpha)

**Changes**

- The towers in the Outer Fold have floors of sandy gold tiles, softly lit, so each one stands out from the dark walls and
  the steps up to it.
- Their steps are real stairs now, so you can walk up without jumping.
- Towers you've already found get both the next time you go near them. Their chests stay as you left them.

## 0.3.2 (Alpha)

**New**

- The Last Breath Locket's timer is on your screen: once it has saved you, a gold bar over your food fills back up over
  its 10 minutes, with the time left beside it. It chimes when it's ready again.

**Changes**

- The last boss's great attacks hit about two-thirds harder if you don't dodge them.
- The Last Breath Locket keeps to its 10 minutes whatever strikes you. The last boss's last weapon used to be let off:
  the Locket saved you from it even if it had just saved you from something else. Now it has to be ready, so make sure
  everyone's is before you bring that on.
- Dying doesn't reset the Locket's 10 minutes any more. They run on where they were.
- The Eternal Armor's shield bar has a shield and its points left beside it. The MekaSuit's energy bar, which looked like
  a second shield, no longer shows with the full set on: it added up the power of all four pieces, the shield's
  included. Each piece still shows its power under its icon.

## 0.3.1 (Alpha)

**The last boss**

- Its great attacks now have to be dodged, whatever you're wearing. From the warning until each one is over, nobody can
  fly (the fall won't hurt you), and for about eight seconds the ground shows where not to be: red marks are about to
  hurt, pale light is safe. Jump the Shockwave's rings, find a lane through the Flood, keep off the Inferno's squares.
  The boss goes on fighting meanwhile.
- It calls a Resonator for every player fighting it, and keeps calling them back.
- It sends the right constructs after players who fly. It could never tell that they were flying.
- It gives you a few seconds to fly again between one great attack and the next, and says so while its body holds out for
  the next one.
- After a paralysis wears off, nothing can paralyze you again for four seconds (was two), and nothing tries while you have
  a great attack to dodge.

**Fixes**

- The Eternal Crown keeps out all of Mekanism's radiation, as the Leadheart Filter does. It kept off the sickness, but
  the dose still built up and ate your hunger.
- The hall behind the bunker's star door is sealed all round, so nobody can dig past the door. This is for bunkers that
  haven't been found yet: one that's already there stays as it is.

## 0.3.0 (Alpha)

**New**

- Somewhere new to explore once the story is over: floating islands in every direction, with ruins on them, large and
  small. Beat the last boss again and it leaves each player who fought it the way there, once. The chests are each
  player's own, and the bigger the ruin, the better they are and the better they're guarded. The largest have spawners
  that keep sending more guards until you break them.
- Those chests can hold Entropy Core Shards. Eight round an Eternium Ingot make one of the boss's Cores.
- Three optional quests for it in the last chapter.

**Changes**

- Halcyon's Waygate goes one way: it lets you in, and a Mekanism Teleporter at home and a Portable Teleporter on you get
  you out. Make those first, keep an Anchor Upgrade in the one at home, and check you have a Portable before you update
  if you're in Halcyon. Warp stones, waystones and the Mining Teleporter don't lead out of Halcyon either.
- Take the Waygate Core off its socket and the Waygate falls back into the ruin you found. Set it back and the ring pulls
  itself together again.

**Fixes**

- Ender pearls, and anything else that moves you a short way, work inside the last fight's dimension again. Only moves
  in or out of it are stopped.
- Nothing but the way you came in, or dying, gets you out of the last fight's dimension: anyone who slips out another way
  is brought back.

## 0.2.2 (Alpha)

**Changes**

- The Eternal Forge stores power ahead, up to 36 billion FE, whenever it's whole, like any other machine. A
  craft whose power is already stored is done the moment you press Craft.
- Chests keep pace with each player within a chapter, too: they never give something a quest asks for until you've
  held one of your own, however you came by it. Anything else they'd have given is made up from what you have unlocked.
- Eternium is far less of a wait: one Eternium Blend, laid among eight netherite ingots in the Eternal Forge, makes eight
  ingots for 36 billion FE. An automated Forge needs its pattern encoded again.
- The Eternium Generator takes four Blocks of Eternium instead of four Compressed Eternium Blocks.
- The Arc Blade Unit takes one antimatter pellet instead of four, with Charged Ender Pearls at its corners.
- The Eternal Blade is forged without an Arc Blade Unit: make one and fit it at the Modification Station to throw Arc
  Blades. A Blade that already has one keeps it.
- No power reaches the last fight from outside but through your own Uplink: other wireless charging stops there, and
  blocks that share power between dimensions can't be placed. A Mekanism Chargepad no longer fills the endgame shield.
- Use a Relic Mount with an empty hand to take its Relic back. It used to take sneaking, which doesn't work while
  you hold anything in your off-hand. The Forge stops until all nine Relics are back.
- Pictures for the fusion reactor's quest: a finished one, and a drawing of how it's built, a layer at a time.
- A drawing of the Supercritical Phase Shifter for its quest, a layer at a time, with where its ports and coil go.
- A drawing of a small Induction Matrix for its new quest, a layer at a time.
- New art behind the menus and on the intro's last card.
- The last fight is harder, above all for a team. Each player past the first gives the boss half again its health, up to
  four times; it rests less between attacks, turns from one player to another, and calls more help, shared out among you.
  And it can't be rushed: it holds at each tenth of its health until the great attack due there has struck, where a fast
  team could keep it too busy with those to do anything else.

**Fixes**

- Unpacking a Block of Eternium, a Compressed Eternium Block, a Block of Nether Star or a Compressed Nether Star Block
  gives back all nine of what went in. It gave back one, and the other eight were lost.
- A hit the endgame armor's shield takes whole no longer shakes your view or knocks you back, and the shield has a
  sound of its own, lower the less charge it has left.
- Dying to the last fight's final great attack with a Totem of Undying in your off hand no longer loses everything you
  carry: you leave a grave as you would anywhere else, or your Relic saves you.
- What the last fight and the ending give you waits until you respawn if you're dead when they come.
- The Eternal Forge's Craft button no longer queues more crafts than its grid has the ingredients for.
- The Loot Fabricator shows an evoker's Totems of Undying, which it had listed as "Air", and a snow golem's snowballs.
- US spelling throughout the story's text.

## 0.2.1 (Alpha)

**Changes**

- The fourth Relic now lets its wearer swim through lava as fast as through water.
- The last fight's great attacks now catch animals, villagers, pets and other mobs nearby as well as players.
- Chests no longer give things from another world: no Nether, End, Undergarden or Moon materials in a chest anywhere
  else, and no ancient city, trial chamber or ocean monument finds off the Overworld. What's taken out is made up with
  something from your chapter that belongs where the chest is.
- The endgame armor's shield recharges at most 25 points a second, however much power feeds it, and only through its
  own wireless link, not chargers. Unlimited power no longer makes the last fight effortless.
- The Mining Teleporter is a thin pad on the ground now, with a new look, and you arrive standing on it.
- Pictures of an accelerated essence farm (a Harvester Pylon and forty Growth Accelerators) for its new quest: a
  finished one, and a drawing of how it's built.

**Fixes**

- Super Factory Manager programs that move Mekanism chemicals no longer crash the game.
- The Harvester Pylon works on power: with Pylons set to use power, it always said "Not enough power." however full it
  was.
- A sealed hatch later in the story sits in a frame of unbreakable bricks, so nobody can get round it by breaking the
  floor beside it and crawling in underneath.

## 0.2.0 (Alpha)

**New**

- **Enchantments off onto books.** Put an enchanted piece of gear in a grindstone's top slot and a plain book in the
  bottom one: the book takes the enchantments, ready for an anvil, and the gear keeps any curses.
- **A pickaxe chain, copper to Eternium,** like the armor and sword chains. The Eternium Pickaxe is now forged from a
  dragonsteel pickaxe instead of a netherite one.
- **Utheric Seeds,** a tier 2 Mystical Agriculture crop that grows utheric clusters.
- **The pack's art behind every menu** that used to show Minecraft's panorama: the options screens, the mod list and
  the accessibility screen on the first launch.

**Changes**

- Gear that goes up a tier comes out fully repaired. That covers the pack's armor, sword and pickaxe chains, smithing
  upgrades, and Mystical Agriculture's own tiers and awakening.
- Ice and Fire's dragon scale armor now has copper armor's numbers, and it still cuts dragon breath. Dragonbone swords
  now hit below diamond: 7, or 8.5 for the fire, ice and lightning ones, and they keep their bonus against dragons.
- A Rogdorium Infused Underbean now clears the Utheric Infection, even on a full stomach. Rogdorium itself is no longer
  food.

**Fixes**

- The radiation in the pack's reactor bunkers stays inside them and no longer reaches the surface.
- The world keeps saving when one data file can't be written, for example while a backup has it open. That file is
  tried again at the next save. Before, Utilitarian's error stopped the world's data files (not its chunks or players)
  from saving again until the game restarted, so things put away afterwards, such as items in Iron Vault, were lost.

## 0.1.0 (Alpha)

First release: the companion mod for The Eternal Blade modpack, released for the pack's alpha test. It's made for the
pack and tested only inside it.

- The nine Meridian Relics, with their Schematics, the engineers' journals and the Meridian Codex
- The Meridian vaults, built into the places the story sends you
- Eternium, the Eternal Forge and the Eternium Furnace, the Eternal Blade and the Eternal Armor
- One crafting chain for armor and swords, copper to Eternium, keeping your enchantments at every step
- Chests suited to each player's progress: a good chance at things from their current chapter, and nothing from later
  ones
- Mystical Agriculture extras: cloggrum, Forgotten Nugget and desh crops, and a Radiation Shielding augment
- An original soundtrack
- Fixes for other mods, such as explorer maps that no longer freeze the game

This is an alpha: boss health, power costs and loot chances are first drafts and will change. Please report bugs on
[GitHub](https://github.com/jdelano/eternal-blade/issues).
