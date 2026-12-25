# The Eternal Blade

A tech and exploration modpack for **Minecraft 26.1.2 on NeoForge**, with the breadth of All the Mods 11 and no
magic mods, built around one story told in FTB Quests: nine chapters, nine Relics, and a final fight that needs the
Eternal Blade and the Eternal Armor.

- [DESIGN.md](DESIGN.md): the story, the chapters, the boss and how it's built.
- [MODS.md](MODS.md): where the mod list came from, what was left out and why.

## How this repo works

The pack is managed with [packwiz](https://packwiz.infra.link/). Mods are not stored here: each one is a small
`mods/<name>.pw.toml` file that names its CurseForge project and file. Configs, quests and scripts are stored as
normal files and ship in the pack's overrides.

```
pack.toml        name, version, Minecraft and NeoForge versions
index.toml       generated: every file in the pack and its hash
mods/            one .pw.toml per mod
shaderpacks/     one .pw.toml per shader pack (Complementary, which Euphoria Patches needs)
config/          mod configs, including FTB Quests (config/ftbquests/quests)
kubegroovy/      scripts (KubeGroovy is the scripting mod on 26.1.2); kubegroovy/data/ overrides
                 mods' data files, such as recipes the pack turns off (see MODS.md)
mod/             the companion mod's source (see "The companion mod" below); not part of the pack's files
tools/           check_deps.py (see "Checking that the mods work together"), set_version.py (see "Releasing"),
                 and gen/, which wrote the quests and the companion mod's data (see "Generated files"); not part
                 of the pack's files
update-profile.sh  brings an imported CurseForge profile up to date (see "Testing in the CurseForge app")
```

## Setup

Install Go, then packwiz:

```bash
go install github.com/packwiz/packwiz@latest
```

Building the companion mod also needs a JDK, version 25 (Gradle downloads the exact one it compiles with).

On Windows, install the tools in PowerShell:

```powershell
winget install Git.Git GoLang.Go EclipseAdoptium.Temurin.25.JDK
```

Then open a new **Git Bash** window and run every command in this README there, including `./update-profile.sh`.
packwiz installs to `~/go/bin`, so call it as `~/go/bin/packwiz` or add that folder to your `PATH`.

## Everyday tasks

Add a mod from CurseForge (by name or by its page URL). Its dependencies are offered too:

```bash
packwiz cf add https://www.curseforge.com/minecraft/mc-mods/jei
```

`packwiz cf add` puts shader packs in the pack's root folder. Move the new `.pw.toml` into `shaderpacks/`, set
`side = "client"` in it, and run `packwiz refresh`.

Remove a mod:

```bash
packwiz remove jei
```

Update one mod, or all of them:

```bash
packwiz update jei
```

```bash
packwiz update --all
```

After editing configs or quests by hand, refresh the index:

```bash
packwiz refresh
```

`packwiz update --all` skips pinned mods. Sodium and Sodium Extra are pinned for now; [MODS.md](MODS.md) says why
and when to unpin them.

## Checking that the mods work together

After adding or updating mods, and before a release, run the dependency check. It downloads each mod's jar (one at a
time, deleting each after reading it), reads the jar's own metadata, and reports any required mod that is missing or
the wrong version, conflicts between mods, and mods that don't declare support for this Minecraft or NeoForge
version. The first run downloads every jar (about 1 GB in total); later runs only fetch mods that changed.

```bash
python3 -I tools/check_deps.py . ../eternal-blade-cache report.json
```

It needs Python 3.11 or newer, exits with status 1 if it finds a problem, and writes the full report to
`report.json`. It doesn't replace starting the game: it can't see crashes or mods that clash at runtime.

## Testing in the CurseForge app

Build the CurseForge zip:

```bash
packwiz cf export
```

In the CurseForge app, choose **Create Custom Profile → Import** and pick the zip. To bring changes you make in game
(quest edits, configs) back into the repo, copy the changed files from the profile folder into this repo and run
`packwiz refresh`.

You only need to import once. After that, close the game and bring the profile up to date with:

```bash
./update-profile.sh
```

It pulls the latest pack, builds the companion mod and copies its jar in, and copies in the newest Iron Vault and
Storms jars from the `downloads` branch of each one's repository (they take the place of the CurseForge versions the
pack lists, so a build newer than the last CurseForge release gets in). It keeps those two branches in `~/.cache/eternal-blade/`. Then it
downloads the mods and shader packs that changed (from CurseForge's download server, checking each file's hash),
moves mods that left the pack, and older copies of the three mods above, into the profile's `mods-removed/` folder,
and copies the pack's configs and scripts. A config you changed in game stays
until the pack changes that same file. Mods you disabled in CurseForge stay disabled. It finds the
profile by the companion mod in it, whatever the profile is called, asks which one if you have several, and says which
one it's updating. You can also give the profile's folder as an argument; see `./update-profile.sh --help` for the
options. When `pack.toml` changes the Minecraft or NeoForge version, import
again instead: the script warns you.

## Updating the other players' PCs

On a Windows PC that only plays the pack, close Minecraft, open PowerShell from the Start menu and paste this once:

```powershell
irm https://raw.githubusercontent.com/jdelano/eternal-blade/main/tools/update-jars.ps1 | iex
```

It puts the newest Iron Vault, Storms and Eternal Blade Core jars from the three `downloads` branches into the pack, with the
loading screen (`config/fml/` on `main`), and an **Update Eternal Blade** icon on the desktop: double-click that from then
on. It needs no git, Java or GitHub account. It finds the CurseForge profile that has Eternal Blade Core in it, asks which
one if there are several, or asks for the folder if it finds none, and moves the files it replaces to the profile's `mods-removed/` folder. Quests, recipes and server settings
come from the host's PC, so nothing else is needed, unless the pack's other mods changed: those jars still have to be
copied over. The icon updates its own script last, so a change to the script itself takes effect the time after.

## Finding a lost block

`java tools/FindBlock.java` says where every Uplink is in the worlds of your CurseForge profile, in any dimension, with a
command that takes you to each. Save and quit the world first. It only reads the save. For another block that keeps data
(a machine, a chest), give its ID, and for a world somewhere else, its folder:

```bash
java tools/FindBlock.java eternalblade:eternal_forge "path/to/saves/My World"
```

## The companion mod

`mod/` holds the source of the pack's own mod, **Eternal Blade Core** (mod ID `eternalblade`): the Relics, the
Meridian vaults, Halcyon, the Fold, Entropy, and the Eternal Blade and Armor (see [DESIGN.md](DESIGN.md)). It's a
NeoForge mod built with Gradle, and needs Java 25. `.packwizignore` keeps the folder out of the pack.

It charts explorer maps from loot once a player carries one, instead of while the chest opens, so a far-off search
no longer freezes the game (`map/MapCharting.java`, with a mixin in `mixin/map/`; see DESIGN.md). It also builds the
prologue's dig site, where the first journal is buried (`site/DigSites.java`, run by `/eternalblade dig_site`).

It also carries fixes for other mods' bugs, as mixins under `mod/src/main/java/dev/eternalblade/mixin/compat/`;
MODS.md's "Bugs the pack fixes" lists them.

Build it (the jar lands in `mod/build/libs/`):

```bash
cd mod && ./gradlew build
```

The build compiles against the three other mods it needs: Curios (the Relics), Mekanism (the Eternal Armor is a
MekaSuit underneath, and the Space Modules are MekaSuit modules) and Iron Furnaces (the Eternium Furnace is one of its
furnaces underneath). Gradle downloads them from CurseForge's file server at exactly the versions in
`mods/curios.pw.toml`, `mods/modern-mekanism.pw.toml` and `mods/iron-furnaces.pw.toml`, checking their hashes, so updating
them in the pack updates them here too. The Eternal Armor builds on Modern Mekanism's own classes, not only its API, so
after updating Mekanism, check the armor in game: the Modification Station, a module or two, and the shield. Likewise
the Eternium Furnace extends Iron Furnaces' own furnace classes: after updating Iron Furnaces, check that it still
smelts a stack a tick, without fuel, and that its screen opens. It also
compiles against JEI (`mods/jei.pw.toml`) for the Eternal Forge's recipe page, which loads only when JEI is installed,
and Mystical Agriculture (`mods/mystical-agriculture.pw.toml`, with Cucumber) for the pack's own crops, cloggrum,
Forgotten Nuggets and desh, which Mystical Agriculture loads itself when it's installed.

Start a test game with only this mod, Curios, Mekanism, Iron Furnaces and JEI (with Mezz Config, which JEI needs)
loaded:

```bash
cd mod && ./gradlew runClient
```

To try it in the pack before it's published, run `./update-profile.sh`, which builds it and copies the jar into the
CurseForge profile you imported, in place of the release the pack lists. That release is on the mod's own CurseForge
project (CurseForge only accepts packs whose mods it hosts), which the pack lists like any other mod
(`mods/eternal-blade-core.pw.toml`, project 1871464); [Releasing](#releasing) says how a new one gets there. The **Mod** workflow builds the jar on every push that
changes `mod/`, and keeps it as a download on the workflow run.

### Generated files

The quest book (`config/ftbquests/quests`) and the companion mod's text, recipes, loot, tags, models, Codex pages and
placeholder textures were written by the scripts in `tools/gen/`. The story text (journals, Codex, item names) is in
`text.py`; the quests are in `quests.py`, which also writes the item tags that say which chapter each item belongs to
(`kubegroovy/data/eternalblade/tags/item/chapter/`), so chests never give a player anything from a later chapter, or
anything a chapter asks for that they've never held (the companion mod's `story/Unlocks`). Near the end of `quests.py`, `REWARDS` lists what every quest pays (an
item, Meridian Marks and experience) and the Exchange's offers sit just above it, each with its price in Marks.
`armor_chain.py` writes the armor chain's upgrade recipes and Froststeel's removal into `kubegroovy/data/`. `farm_art.py` draws
the accelerated farm quest's picture, `fusion_art.py` the fusion reactor's layers, and `sps_art.py`
the Supercritical Phase Shifter's. `intro_art.py`
draws the intro's title cards (the legend a player is shown the first time they join); a painting saved as
`tools/gen/intro/<n>.png` takes a card's place, and `tools/gen/intro/PROMPTS.md` has the prompts for them. `music.py` turns
the tracks in `tools/gen/music/` into the companion mod's Ogg Vorbis music, all at the same loudness (it needs ffmpeg).
`tools/text_review.py` gathers every piece of text players see (the companion mod's, the quest book's and the Codex's)
into a workbook to read and edit: `python3 -I tools/text_review.py . text-review.xlsx`. Edits made in it go back into
the generators above.

```bash
python3 -I tools/gen/gen_data.py mod/src/main/resources
python3 -I tools/gen/gen_textures.py mod/src/main/resources
python3 -I tools/gen/armor_chain.py .
python3 -I tools/gen/quests.py .
python3 -I tools/gen/intro_art.py .
python3 -I tools/gen/farm_art.py .
python3 -I tools/gen/fusion_art.py .
python3 -I tools/gen/sps_art.py .
python3 -I tools/gen/music.py .
```

Each script replaces every file it writes, so **running `quests.py` again overwrites quest edits made in game**. Once
you edit the quest book in game, treat those files as the source and stop using `quests.py` (or make the same change
there first). Quest IDs come from each quest's key in `quests.py`, so regenerating keeps everyone's quest progress. The textures
need Pillow (`pip install pillow`). After regenerating the quests, run `packwiz refresh`.

To reword a quest yourself, put the new wording in `tools/gen/quest_text.toml` rather than editing `quests.py` or the
book in game. Its header shows the format: an entry per quest, named `chapter/quest` (for example
`hearth_and_home/hub`), with any of `title`, `subtitle` and `text`. `quests.py` applies the file last, so its wording
always wins, and nobody else edits it, so your changes can't collide with anyone's. If a quest you've reworded is
renamed or removed, `quests.py` stops and says which entry to fix. It needs Python 3.11 or newer.

Screenshots in quests (such as the Thermal Evaporation Plants in "Lithium and Tritium") are PNGs in
`mod/src/main/resources/assets/eternalblade/textures/quests/`, so they ship inside the companion mod. To add one, scale it
to about 1000 pixels wide, save it there as `<name>.png`, and put `picture("<name>")` on its own line in the quest's
description in `quests.py`. The picture fills the quest panel's width. Hide the hand and HUD with F1 before taking it.

## Releasing

A version of the pack names the exact file of each mod it uses, its own companion mod included, so when the companion
mod has changed it goes up to CurseForge first and the pack follows once CurseForge has approved it.

**Eternal Blade Core**, if `mod/` has changed since its last upload:

1. Raise `mod_version` in `mod/gradle.properties` (the last number for fixes only, the middle one for anything new) and
   turn the "Unreleased" heading at the top of `mod/CHANGELOG.md`, where changes collect as they're made, into the
   version's own (`## 1.0.1`).
2. Commit, then tag the commit (`git tag core-v1.0.0`) and push the tag.
3. Run `tools/publish_downloads.sh "one line on what's new"`. It builds the jar and adds it to the
   [`downloads` branch](https://github.com/jdelano/eternal-blade/tree/downloads), with a row in that branch's README
   whose link downloads it: that's the place to get the jar onto another computer before CurseForge has it. It never
   overwrites a version that's already there.
4. Upload `mod/build/libs/eternalblade-<version>.jar` to the mod's CurseForge project, with the version's notes from
   `CHANGELOG.md` as its changelog, and wait for CurseForge to approve the file.

**The pack:**

1. Point it at the approved file with `packwiz update eternal-blade-core`, and check that
   `mods/eternal-blade-core.pw.toml` names the new jar. (To pick a file by hand, `packwiz cf add --addon-id 1871464
   --file-id <id>`, the number at the end of the file's page address: CurseForge's search doesn't find the project by
   name.) Then run the dependency check.
2. Run `python3 tools/set_version.py 1.0.3` with the new version, then `packwiz refresh`. It sets `version` in `pack.toml`,
   the version on the title screen and the one in crash reports. With no version, it checks that the three agree.
3. Commit, then tag the commit (`git tag v1.0.0`) and push the tag.
4. The **Release** workflow builds the CurseForge zip and attaches it to a GitHub release.
5. Upload that zip to the pack's CurseForge project, saying in its changelog which Eternal Blade Core it uses.

`update-profile.sh` keeps putting your own build of the mod in place of the one the pack names, so you can go on
trying changes before they're released.

CurseForge only accepts packs whose mods are hosted on CurseForge, so add mods with `packwiz cf add`, not from
Modrinth or a URL.

## License

All rights reserved: see [LICENSE](LICENSE). Players may play the pack, host it unchanged on a server, and stream or
record it; redistributing it or building on it takes permission. The other mods keep their own licences.
