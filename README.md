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
config/          mod configs, including FTB Quests (config/ftbquests/quests)
kubegroovy/      scripts (KubeGroovy is the scripting mod on 26.1.2)
```

## Setup

Install Go, then packwiz:

```bash
go install github.com/packwiz/packwiz@latest
```

## Everyday tasks

Add a mod from CurseForge (by name or by its page URL). Its dependencies are offered too:

```bash
packwiz cf add https://www.curseforge.com/minecraft/mc-mods/jei
```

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

## Testing in the CurseForge app

Build the CurseForge zip:

```bash
packwiz cf export
```

In the CurseForge app, choose **Create Custom Profile → Import** and pick the zip. To bring changes you make in game
(quest edits, configs) back into the repo, copy the changed files from the profile folder into this repo and run
`packwiz refresh`.

## Releasing

1. Set `version` in `pack.toml`.
2. Commit, then tag the commit (`git tag v0.1.0`) and push the tag.
3. The **Release** workflow builds the CurseForge zip and attaches it to a GitHub release.
4. Upload that zip to the pack's CurseForge project.

CurseForge only accepts packs whose mods are hosted on CurseForge, so add mods with `packwiz cf add`, not from
Modrinth or a URL.
