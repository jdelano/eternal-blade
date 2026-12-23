# A small builder for FTB Quests 26.1 (JSON5, file version 13): chapters, quests, tasks and rewards, with the text
# in lang/en_us so it can be translated. IDs are derived from names, so regenerating keeps them stable.
import hashlib, json, math, os, re

def code(*parts):
    h = int.from_bytes(hashlib.sha256("/".join(parts).encode()).digest()[:8], "big") & 0x7FFFFFFFFFFFFFFF
    return "%016X" % (h or 1)

def key(k):
    return k if re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", k) else json.dumps(k)

def ftb_text(obj):
    """FTB Library reads & as the start of a formatting code (&l, &c, &#rrggbb), and a & followed by a space is an error
    that replaces the whole text ("Invalid formatting! You must escape whitespace after & with \\&!"). The quests use no
    codes, so every & in the text is meant as itself: write each as \\&."""
    if isinstance(obj, str): return re.sub(r"(?<!\\)&", r"\\&", obj)
    if isinstance(obj, list): return [ftb_text(v) for v in obj]
    if isinstance(obj, dict): return {k: ftb_text(v) for k, v in obj.items()}
    return obj

def j5(obj, indent=0):
    """JSON5 the way FTB Quests writes it: unquoted keys, tabs."""
    pad, pad1 = "\t" * indent, "\t" * (indent + 1)
    if isinstance(obj, dict):
        if not obj: return "{ }"
        return "{\n" + ",\n".join(f"{pad1}{key(k)}: {j5(v, indent + 1)}" for k, v in obj.items()) + "\n" + pad + "}"
    if isinstance(obj, list):
        if not obj: return "[ ]"
        if all(not isinstance(v, (dict, list)) for v in obj):
            return "[" + ", ".join(j5(v) for v in obj) + "]"
        return "[\n" + ",\n".join(pad1 + j5(v, indent + 1) for v in obj) + "\n" + pad + "]"
    return json.dumps(obj, ensure_ascii=False)

def stack(item, count=1, components=None):
    s = {"id": item, "count": count}
    if components: s["components"] = components
    return s

# Tasks: each returns (dict without id, title or None)
def item(i, count=1, consume=False, title=None, components=None, match=None):
    """match="fuzzy" makes the task check the given components (any others the stack has are ignored)."""
    t = {"type": "item", "item": stack(i, 1, components)}
    if count > 1: t["count"] = count
    if match: t["match_components"] = match
    t["consume_items"] = consume  # explicit: the book's default (data.json5) is not to consume
    return (t, title)
def tag(t, count=1, title=None):
    """An item task that any item in the tag completes, through FTB Filter System's smart filter."""
    return item("ftbfiltersystem:smart_filter", count, title=title, components={"ftbfiltersystem:filter": f"item_tag({t})"})
def _any_of(filters):
    return filters[0] if len(filters) == 1 else "or(" + "".join(filters) + ")"
def from_mods(mods, count=1, title=None):
    """An item task that any item from these mods (by namespace) completes, through the smart filter's mod filter."""
    return item("ftbfiltersystem:smart_filter", count, title=title,
                components={"ftbfiltersystem:filter": _any_of([f"mod({m})" for m in mods])})
def from_items(items, count=1, title=None):
    """An item task that any one of these items completes."""
    return item("ftbfiltersystem:smart_filter", count, title=title,
                components={"ftbfiltersystem:filter": _any_of([f"item({i})" for i in items])})
def structure(s, title=None): return ({"type": "structure", "structure": s}, title)
def dimension(d, title=None): return ({"type": "dimension", "dimension": d}, title)
def biome(b, title=None): return ({"type": "biome", "biome": b}, title)
def kill(e, n=1, title=None): return ({"type": "kill", "entity": e, "value": n}, title)
def check(title): return ({"type": "checkmark"}, title)

# Rewards
def give(i, count=1, components=None, title=None):
    r = {"type": "item", "item": stack(i, 1, components)}
    if count > 1: r["count"] = count
    return (r, title)
# A screenshot in a quest's description: mod/src/main/resources/assets/eternalblade/textures/quests/<name>.png, shipped in
# the companion mod. FTB Quests scales it to the width of the quest panel (fit:true); width and height only give the shape,
# so they're read from the file.
PICTURES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../mod/src/main/resources/assets/eternalblade/textures/quests")

def picture(name):
    with open(os.path.join(PICTURES, name + ".png"), "rb") as f:
        head = f.read(24)
    assert head[:8] == b"\x89PNG\r\n\x1a\n", name
    w, h = int.from_bytes(head[16:20], "big"), int.from_bytes(head[20:24], "big")
    return f"{{image:eternalblade:textures/quests/{name}.png width:200 height:{round(200 * h / w)} align:center fit:true}}"

def levels(n): return ({"type": "xp_levels", "xp_levels": n}, None)
def random_from(table_key, title=None):
    """One reward picked at random from a reward table (see Table)."""
    return ({"type": "random", "table_id": int(code("table", table_key), 16)}, title)

class Table:
    """A reward table: weighted rewards, of which a "random" reward gives one. Its contents show in the tooltip."""
    def __init__(self, key, title, entries):
        self.key, self.title = key, title
        self.entries = entries  # [(give(...), weight)]

CODEX = give("patchouli:guide_book", components={"patchouli:book": "eternalblade:codex"}, title="The Meridian Codex")

class Chapter:
    def __init__(self, key, filename, title, subtitle, icon, order):
        self.key, self.filename, self.title, self.subtitle, self.icon, self.order = key, filename, title, subtitle, icon, order
        self.id = code("chapter", key)
        self.quests = []
        self.lang = {}
        self.hidden = False

    def q(self, key, x, y, title, desc, tasks, deps=(), rewards=(), subtitle=None, shape=None, size=None,
          optional=False, hide=False, icon=None, any_dep=False, repeat=False, hide_lines=False, hide_dependents=False):
        self.quests.append(dict(key=key, x=x, y=y, title=title, desc=desc, tasks=tasks, deps=list(deps), rewards=list(rewards),
                                subtitle=subtitle, shape=shape, size=size, optional=optional, hide=hide, icon=icon, any_dep=any_dep,
                                repeat=repeat, hide_lines=hide_lines, hide_dependents=hide_dependents))
        return key

def qid(chapter_key, key):
    if "/" in key: chapter_key, key = key.split("/", 1)
    return code("quest", chapter_key, key)

# FTB Quests draws a straight dependency line 4% longer than it is (QuestPanel.renderConnection: the distance * 1.04), so a
# long one sticks out past the quest it comes from, a block or so for one across a chapter. A line with Bezier control
# points is drawn in 20 or more short pieces instead, each 4% long, which the next piece covers. So every line longer than
# LONG_LINE gets two control points on the line itself, a third and two thirds of the way along: still straight, but
# drawn in pieces. FTB places a stored control point half a quest button up and left of where a quest's middle at the
# same coordinates goes (QuestButton.positionControlPoints): the button is 1.5 of every 1.75 units with the theme's
# default spacing, times the size of the quest that owns the line, so each point is stored that much down and right.
LONG_LINE = 6.0
CONTROL_OFFSET = 1.5 / 1.75 / 2


def apply_text_overrides(chapters, path):
    """Puts John's own wording (tools/gen/quest_text.toml) in place of the generator's: a quest's title, subtitle and
    text, keyed "chapter/quest", or a chapter's title and subtitle, keyed by the chapter alone. Each line of a text is
    a line in the book (FTB wraps long ones); a blank line leaves a gap. An entry for a quest or chapter that no longer
    exists, or a field it doesn't know, stops the build, so a renamed quest can't lose its wording quietly."""
    if not os.path.exists(path): return
    import tomllib
    with open(path, "rb") as f:
        entries = tomllib.load(f)
    by_key = {c.key: c for c in chapters}
    for key, fields in entries.items():
        chapter_key, _, quest_key = key.partition("/")
        assert chapter_key in by_key, f'{path}: no chapter "{chapter_key}" (from "{key}")'
        c = by_key[chapter_key]
        if not quest_key:
            unknown = set(fields) - {"title", "subtitle"}
            assert not unknown, f'{path}: "{key}" has {sorted(unknown)}; a chapter takes title and subtitle'
            if "title" in fields: c.title = fields["title"]
            if "subtitle" in fields: c.subtitle = fields["subtitle"]
            continue
        q = next((q for q in c.quests if q["key"] == quest_key), None)
        assert q, f'{path}: chapter "{chapter_key}" has no quest "{quest_key}"'
        unknown = set(fields) - {"title", "subtitle", "text"}
        assert not unknown, f'{path}: "{key}" has {sorted(unknown)}; a quest takes title, subtitle and text'
        if "title" in fields: q["title"] = fields["title"]
        if "subtitle" in fields: q["subtitle"] = fields["subtitle"]
        if "text" in fields: q["desc"] = [line.strip() for line in fields["text"].strip("\n").split("\n")]

def build(chapters, out, tables=()):
    qdir = os.path.join(out, "config/ftbquests/quests")
    os.makedirs(os.path.join(qdir, "chapters"), exist_ok=True)
    os.makedirs(os.path.join(qdir, "lang/en_us/chapters"), exist_ok=True)
    chapter_lang = {}
    reward_lang = {}
    for ch in chapters:
        # The book reads left to right: a dependency line never runs right to left inside a chapter.
        where = {q["key"]: q for q in ch.quests}
        for q in ch.quests:
            for d in q["deps"]:
                if d in where:
                    assert where[d]["x"] <= q["x"], f'{ch.key}: "{q["key"]}" is left of "{d}", which it depends on'
        quests, qlang = [], {}
        for q in ch.quests:
            q_id = qid(ch.key, q["key"])
            jq = {"id": q_id, "x": q["x"], "y": q["y"]}
            if q["shape"]: jq["shape"] = q["shape"]
            if q["size"]: jq["size"] = q["size"]
            if q["deps"]: jq["dependencies"] = [qid(ch.key, d) for d in q["deps"]]
            if q["any_dep"]: jq["dependency_requirement"] = "one_completed"
            straight = {}
            for d in q["deps"]:
                if d not in where: continue
                dx, dy = where[d]["x"] - q["x"], where[d]["y"] - q["y"]
                if math.hypot(dx, dy) <= LONG_LINE: continue
                k = (q["size"] or 1.0) * CONTROL_OFFSET
                # The first point is the one nearer the dependency, the second the one nearer this quest.
                straight[qid(ch.key, d)] = [round(v, 4) for v in (q["x"] + dx * 2 / 3 + k, q["y"] + dy * 2 / 3 + k,
                                                                   q["x"] + dx / 3 + k, q["y"] + dy / 3 + k)]
            if straight: jq["dep_control_pts"] = straight
            if q["optional"]: jq["optional"] = True
            if q["repeat"]: jq["can_repeat"] = True
            if q["hide"]: jq["hide_until_deps_complete"] = True
            # Its own dependency lines show only while the pointer is on it: for a quest set beside what it leads to,
            # far from what it comes from, so the long line doesn't cross the chapter.
            if q["hide_lines"]: jq["hide_dependency_lines"] = True
            # And the lines from it to the quests that depend on it: FTB Quests can't hide one line alone, so a quest
            # a far one depends on unseen hides all of these, and whatever else depends on it gets a visible line
            # from elsewhere.
            if q.get("hide_dependents"): jq["hide_dependent_lines"] = True
            if q["icon"]: jq["icon"] = stack(q["icon"])
            tasks = []
            for n, (t, title) in enumerate(q["tasks"]):
                t_id = code("task", ch.key, q["key"], str(n))
                tasks.append({"id": t_id, **t})
                if title: qlang[f"task.{t_id}.title"] = title
            jq["tasks"] = tasks
            rewards = []
            for n, (r, title) in enumerate(q["rewards"]):
                # A reward is known by its place in the list, or by its own "_key": a new reward with its own key can be
                # claimed in worlds that already claimed the quest's other rewards.
                r_id = code("reward", ch.key, q["key"], r.get("_key", str(n)))
                rewards.append({"id": r_id, **{k: v for k, v in r.items() if k != "_key"}})
                if title: reward_lang[f"reward.{r_id}.title"] = title
            if rewards: jq["rewards"] = rewards
            quests.append(jq)
            qlang[f"quest.{q_id}.title"] = q["title"]
            if q["subtitle"]: qlang[f"quest.{q_id}.quest_subtitle"] = q["subtitle"]
            if q["desc"]: qlang[f"quest.{q_id}.quest_desc"] = q["desc"]
        jc = {"id": ch.id, "group": "", "order_index": ch.order, "filename": ch.filename, "icon": stack(ch.icon),
              "default_quest_shape": "", "default_hide_dependency_lines": False}
        if ch.hidden: jc["hide_quest_until_deps_visible"] = True
        jc.update({"quests": quests, "quest_links": [], "images": []})
        with open(os.path.join(qdir, "chapters", ch.filename + ".json5"), "w", encoding="utf-8") as f:
            f.write(j5(jc) + "\n")
        with open(os.path.join(qdir, "lang/en_us/chapters", ch.filename + ".json5"), "w", encoding="utf-8") as f:
            f.write(j5(ftb_text(dict(sorted(qlang.items())))) + "\n")
        chapter_lang[f"chapter.{ch.id}.title"] = ch.title
        if ch.subtitle: chapter_lang[f"chapter.{ch.id}.chapter_subtitle"] = [ch.subtitle]
    table_lang = {}
    if tables: os.makedirs(os.path.join(qdir, "reward_tables"), exist_ok=True)
    for n, t in enumerate(tables):
        t_id = code("table", t.key)
        rewards = []
        for m, ((r, title), weight) in enumerate(t.entries):
            r_id = code("table_reward", t.key, str(m))
            rewards.append({"id": r_id, **{k: v for k, v in r.items() if k != "type"}, "weight": weight})
            if title: reward_lang[f"reward.{r_id}.title"] = title
        with open(os.path.join(qdir, "reward_tables", t.key + ".json5"), "w", encoding="utf-8") as f:
            f.write(j5({"id": t_id, "order_index": n, "loot_size": 1, "hide_tooltip": False, "use_title": True, "rewards": rewards}) + "\n")
        table_lang[f"reward_table.{t_id}.title"] = t.title
    for name, table in (("chapter", chapter_lang), ("reward", reward_lang), ("reward_table", table_lang)):
        with open(os.path.join(qdir, "lang/en_us", name + ".json5"), "w", encoding="utf-8") as f:
            f.write(j5(ftb_text(dict(sorted(table.items())))) + "\n")
