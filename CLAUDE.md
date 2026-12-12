# The Eternal Blade

README.md explains the repo: the packwiz pack, the companion mod in `mod/`, and the generators in `tools/gen/`.

- `tools/gen/quest_text.toml` is John's own quest wording. Never edit it. Its entries win over the text in
  `quests.py`, so before rewording a quest there, check whether the file has an entry for it; if a change in facts
  (an item, a number, a recipe) makes his wording wrong, tell him instead of changing the file.
- Every quest needs an entry in `quests.py`'s REWARDS table, and no quest may sit left of one it depends on in its
  chapter. Running `quests.py` rewrites everything under `config/ftbquests`; afterwards, refresh `index.toml` and
  `pack.toml` (`packwiz refresh`).
