"""Builds a workbook of every piece of text players see in The Eternal Blade, for review and editing.

usage: python3 -I tools/text_review.py . <out.xlsx>

Each row has a Key; a returned copy with the Your edit column filled in says what to change, and the
change goes into the generator the text comes from (tools/gen/text.py, gen_data.py or quests.py), not
the generated files.
"""
import glob
import json
import os
import re
import sys

from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side

PACK, OUT = sys.argv[1], sys.argv[2]
LANG = json.load(open(os.path.join(PACK, "mod/src/main/resources/assets/eternalblade/lang/en_us.json")))

FONT = Font(name="Arial", size=10)
BOLD = Font(name="Arial", size=10, bold=True)
TITLE = Font(name="Arial", size=14, bold=True)
HEAD_FILL = PatternFill("solid", start_color="D9D9D9")
EDIT_FILL = PatternFill("solid", start_color="FFF2CC")
WRAP = Alignment(wrap_text=True, vertical="top")
THIN = Side(style="thin", color="BFBFBF")
BOX = Border(left=THIN, right=THIN, top=THIN, bottom=THIN)
COLUMNS = [("Key", 30), ("Where it shows", 38), ("Current text", 70), ("Your edit", 70), ("Notes", 34)]


def name_of(key, fallback):
    return LANG.get(key, fallback)


# --- The companion mod's text, sorted into sheets

def where(key):
    parts = key.split(".")
    kind, rest = parts[0], parts[2:] if len(parts) > 2 else parts[1:]
    if kind == "intro":
        return "Opening legend: title" if rest == ["title"] else "Opening legend: hint line" if rest == ["hint"] \
            else f"Opening legend: card {rest[0]}"
    if kind == "journal":
        jid, page = parts[2], parts[3]
        book = "The Legend of the Meridian (book)" if jid == "legend" else name_of(f"item.eternalblade.{jid}", jid)
        return f"{book}, page {page}"
    if kind == "ending":
        return "Ending credits: title" if rest == ["title"] else f"Ending credits, paragraph {rest[0]}"
    if kind == "item":
        item = name_of(f"item.eternalblade.{parts[2]}", parts[2])
        if len(parts) == 3:
            return "Item name"
        return f"{item}: tooltip" + (f", line {parts[-1]}" if parts[-1].isdigit() else f" ({'.'.join(parts[3:])})")
    if kind == "block":
        if len(parts) == 3:
            return "Block name"
        return f"{name_of('block.eternalblade.' + parts[2], parts[2])}: {'.'.join(parts[3:])}"
    if key.startswith("message.eternalblade.ada.") and rest[-1].isdigit():
        return f"Ada Vane speaks (line {rest[-1]})"
    labels = {"entity": "Creature name", "effect": "Effect", "message": "Message (chat, or over the hotbar)",
              "gui": "Screen text", "hud": "On-screen display", "death": "Death message", "sign": "Sign text",
              "advancements": "Advancement", "weapon": "Entropy's weapons", "workshop": "Ada's workshop",
              "vault": "Vault", "dimension": "Dimension name", "crop": "Crop", "module": "MekaSuit module",
              "augment": "Furnace augment", "tooltip": "Tooltip", "container": "Container title", "curios": "Curios slot",
              "itemGroup": "Creative tab", "description": "Description"}
    return labels.get(kind, kind)


story, items, messages = [], [], []
legend_cards = {int(k.split(".")[2]) for k in LANG if re.fullmatch(r"intro\.eternalblade\.\d+", k)}
mod_names = 0
for key in sorted(LANG, key=lambda k: [int(p) if p.isdigit() else p for p in re.split(r"(\d+)", k)]):
    text = LANG[key]
    kind = key.split(".")[0]
    note = ""
    if kind == "ending" and text.startswith("+ "):
        mod_names += 1
        continue
    if kind == "journal" and key.split(".")[2] == "legend":
        page = int(key.split(".")[3])
        if page - 1 in legend_cards:
            continue  # the same text as the card: listed there
    if kind == "intro" and key.split(".")[2].isdigit():
        note = f"Also page {int(key.split('.')[2]) + 1} of the Legend of the Meridian book."
    if kind == "ending" and text.startswith("# "):
        note = "\"# \" makes it a heading."
    if kind == "ending" and text.startswith("* "):
        note = "\"* \" centres it under the line before (a name in a list)."
    if "%" in text:
        note = (note + " " if note else "") + "Keep each %s or %1$s: the game puts a value there."
    row = (key, where(key), text, note)
    if kind in ("intro", "journal", "ending") or key.startswith("message.eternalblade.ada.") or key == "entity.eternalblade.ada":
        story.append(row)
    elif kind in ("item", "block", "entity", "effect", "crop", "itemGroup", "curios", "augment", "module", "tooltip", "container"):
        items.append(row)
    else:
        messages.append(row)

# Story sheet order: the legend, the journals, Ada, the ending.
order = {"intro": 0, "journal": 1, "message": 2, "entity": 2, "ending": 3}
story.sort(key=lambda r: order[r[0].split(".")[0]])

# --- The Meridian Codex (Patchouli)
codex_dir = os.path.join(PACK, "mod/src/main/resources/assets/eternalblade/patchouli_books/codex/en_us")
for path in sorted(glob.glob(os.path.join(codex_dir, "**/*.json"), recursive=True)):
    rel = os.path.relpath(path, codex_dir)
    data = json.load(open(path))
    label = "Meridian Codex: " + data.get("name", rel)
    if "name" in data:
        story.append((f"codex/{rel}:name", label + " (entry title)", data["name"], ""))
    if "description" in data:
        story.append((f"codex/{rel}:description", label + " (description)", data["description"], ""))
    for i, page in enumerate(data.get("pages", [])):
        for field in ("title", "text"):
            if field in page:
                story.append((f"codex/{rel}:pages[{i}].{field}", f"{label}, page {i + 1} ({field})", page[field],
                              "Keep the $(br) and $(br2) codes: they're line breaks." if "$(" in page[field] else ""))

# --- FTB Quests, chapter by chapter in the book's order, quest by quest in each chapter's
qlang = {}
for path in glob.glob(os.path.join(PACK, "config/ftbquests/quests/lang/en_us/**/*.json5"), recursive=True):
    qlang.update(json.load(open(path)))


def qtext(value):
    return "\n".join(value) if isinstance(value, list) else value


chapters = []
for path in glob.glob(os.path.join(PACK, "config/ftbquests/quests/chapters/*.json5")):
    lines = open(path).read().split("\n")
    cid = re.search(r'^\tid: "(\w+)"', "\n".join(lines), re.M).group(1)
    index = int(re.search(r"^\torder_index: (-?\d+)", "\n".join(lines), re.M).group(1))
    quests, owner = [], {}
    current = None
    for line in lines:
        m = re.match(r'^\t\t\tid: "(\w+)"', line)
        if m:
            current = m.group(1)
            quests.append(current)
            continue
        m = re.match(r'^\t{5}id: "(\w+)"', line)
        if m and current:
            owner.setdefault(current, []).append(m.group(1))
    chapters.append((index, cid, quests, owner))
chapters.sort()

quests_rows, used = [], set()
for _, cid, quest_ids, owner in chapters:
    chapter = qlang.get(f"chapter.{cid}.title", cid)
    for field, label in (("title", "Chapter title"), ("chapter_subtitle", "Chapter subtitle")):
        key = f"chapter.{cid}.{field}"
        if key in qlang:
            quests_rows.append((key, f"{chapter}: {label.lower()}", qtext(qlang[key]), ""))
            used.add(key)
    for qid in quest_ids:
        title = qlang.get(f"quest.{qid}.title", "(untitled quest)")
        for field, label in (("title", "quest title"), ("quest_subtitle", "quest subtitle"), ("quest_desc", "quest text")):
            key = f"quest.{qid}.{field}"
            if key in qlang:
                note = "Each line break starts a new line in the quest book; an empty line is a gap." if field == "quest_desc" and "\n" in qtext(qlang[key]) else ""
                quests_rows.append((key, f"{chapter} › {title}: {label}", qtext(qlang[key]), note))
                used.add(key)
        for sub in owner.get(qid, []):
            for kind in ("task", "reward"):
                key = f"{kind}.{sub}.title"
                if key in qlang:
                    quests_rows.append((key, f"{chapter} › {title}: {kind} name", qtext(qlang[key]), ""))
                    used.add(key)
for key in sorted(k for k in qlang if k not in used):
    quests_rows.append((key, "Quest book (other)", qtext(qlang[key]), ""))

# --- The workbook
wb = Workbook()
readme = wb.active
readme.title = "Read me"
sheets = [("Story", story), ("Quests", quests_rows), ("Items & blocks", items), ("Messages & screens", messages)]

lines = [
    ("The Eternal Blade: all the text players see", TITLE),
    ("", FONT),
    ("How to use this file", BOLD),
    ("1. Read down the Current text column on each tab.", FONT),
    ("2. Where you want a change, type the new wording in the yellow Your edit column, in full. Leave it empty to keep the current text.", FONT),
    ("3. Don't change the Key column: it's how your edit finds its place in the pack. Add any question or comment in Notes.", FONT),
    ("4. Send the file back, and the edits go into the pack's generators, so they last.", FONT),
    ("", FONT),
    ("Keep these as they are", BOLD),
    ("%s, %1$s, %d: the game fills in a value there (a name, a number).", FONT),
    ("$(br) and $(br2) in the Codex: line breaks.", FONT),
    ("\"# \" or \"* \" at the start of an ending line: a heading, or a name centred under the line before.", FONT),
    ("Line breaks inside a cell (Alt+Enter in Excel, Ctrl+Enter in Numbers): new lines in quest text; an empty line is a gap.", FONT),
    ("", FONT),
    ("What's on each tab", BOLD),
]
for name, rows in sheets:
    lines.append((f"{name}: {len(rows)} rows", FONT))
lines += [
    ("Story holds the opening legend (whose ten cards are also the legend book's pages), the journals, Ada's lines, the ending and the Meridian Codex.", FONT),
    (f"Left out: the {mod_names} mod names in the ending credits (they come from the pack's mod list), Halcyon's town names (made up from syllables), and the game masters' command replies.", FONT),
    ("", FONT),
    ("Example of an edited row", BOLD),
]
for r, (text, font) in enumerate(lines, 1):
    cell = readme.cell(row=r, column=1, value=text)
    cell.font = font
r = len(lines) + 1
example = [("Key", "Where it shows", "Current text", "Your edit", "Notes"),
           ("item.eternalblade.relic_core.lore.1", "Relic Core: tooltip, line 1", "The nine Relics, fused in the Eternal Forge.",
            "All nine Relics, fused into one in the Eternal Forge.", "Reads better with \"into one\"?")]
for i, row in enumerate(example):
    for c, value in enumerate(row, 1):
        cell = readme.cell(row=r + i, column=c, value=value)
        cell.font = BOLD if i == 0 else FONT
        cell.alignment = WRAP
        cell.border = BOX
        if i == 0:
            cell.fill = HEAD_FILL
        elif c == 4:
            cell.fill = EDIT_FILL
for c, (_, w) in enumerate(COLUMNS, 1):
    readme.column_dimensions[chr(64 + c)].width = w
readme.column_dimensions["A"].width = 34

for name, rows in sheets:
    ws = wb.create_sheet(name)
    for c, (header, w) in enumerate(COLUMNS, 1):
        cell = ws.cell(row=1, column=c, value=header)
        cell.font = BOLD
        cell.fill = EDIT_FILL if header == "Your edit" else HEAD_FILL
        cell.alignment = WRAP
        cell.border = BOX
        ws.column_dimensions[chr(64 + c)].width = w
    for i, (key, place, text, note) in enumerate(rows, 2):
        for c, value in enumerate((key, place, text, None, note or None), 1):
            cell = ws.cell(row=i, column=c, value=value)
            cell.font = FONT
            cell.alignment = WRAP
            cell.border = BOX
            if c == 4:
                cell.fill = EDIT_FILL
    ws.freeze_panes = "C2"
    ws.auto_filter.ref = f"A1:E{len(rows) + 1}"

wb.save(OUT)
print({name: len(rows) for name, rows in sheets}, "mod names left out:", mod_names)
