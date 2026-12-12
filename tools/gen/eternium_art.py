"""The Eternal Armor and the Eternal Blade, drawn pixel by pixel after John's concept sheet and his sample of the
helm, in a dark, regal palette: dark steel plate; a great helm with a crest down its middle to one violet slit,
crowned with nine bronze points (one for each Relic); royal-blue pauldrons and thigh plates, bronze trim, a violet gem
in a bronze frame on the chest; and a long blade, silver and royal blue with a violet fuller, a bronze crossguard and
pommel set with violet gems, that glimmers now and then.

Also the Eternium Ingot and the Blocks of Eternium, after John's mockup: pale steel, a violet gem set in a dark
groove, bronze bars.

Each texture is a grid of characters, one a pixel, in the palette below ('.' is clear), so it can be edited by hand.
The Crown's points are real geometry (mod/.../client/CrownModel.java); their faces are painted here, in the hat corner
of the worn sheet. gen_textures.py calls draw(); run this on its own (python3 -I eternium_art.py <out dir>) for a large
preview and a GIF of the Blade's glimmer.
"""
import json, math, os, sys
from PIL import Image

# The concept sheet's colours, taken well down so the armor looks regal: blackened steel, deep royal blue, bronze,
# deep violet that glows.
PALETTE = {
    "k": (10, 9, 14),      # outline, and the black of the visor
    "D": (20, 20, 28),     # charcoal
    "d": (30, 31, 42),     # dark slate
    "s": (45, 47, 61),     # slate
    "g": (72, 75, 92),     # dark steel
    "G": (102, 106, 124),  # steel
    "W": (146, 150, 168),  # highlight
    "b": (14, 20, 46),     # royal blue, shaded
    "B": (22, 34, 74),     # royal blue
    "L": (38, 56, 104),    # royal blue, lit
    "c": (72, 46, 20),     # bronze, shaded
    "C": (126, 88, 36),    # bronze
    "O": (176, 132, 62),   # bronze, lit
    "v": (48, 12, 90),     # violet, deep
    "V": (100, 30, 176),   # violet
    "P": (166, 100, 236),  # violet glow
}

def paint(img, x0, y0, rows, mirror=False, palette=PALETTE):
    px = img.load()
    for y, row in enumerate(rows):
        if mirror: row = row[::-1]
        for x, ch in enumerate(row):
            if ch != ".": px[x0 + x, y0 + y] = palette[ch] + (255,)

def sprite(rows, palette=PALETTE):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), rows
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); paint(img, 0, 0, rows, palette=palette); return img

# --- Eternium itself, after John's mockup: pale, icy steel; a violet gem set in a dark groove; bronze bars. Its own
# palette, taken from the mockup.
METAL = {
    "k": (28, 37, 54),     # outline, and the grooves
    "d": (44, 58, 79),     # the block's edge
    "x": (40, 46, 78),     # the ingot's groove
    "m": (71, 96, 124),    # panel
    "n": (90, 120, 146),   # panel, lit
    "c": (87, 117, 143),   # the frame's corners
    "f": (126, 160, 180),  # frame, shaded
    "F": (150, 184, 200),  # frame
    "T": (200, 229, 239),  # frame and top, lit
    "t": (159, 193, 207),  # the ingot's top
    "u": (128, 161, 180),  # the ingot's top, toward its front edge
    "s": (76, 103, 133),   # the ingot's front
    "S": (52, 70, 96),     # the ingot's front, shaded
    "e": (112, 145, 168),  # the ingot's end
    "E": (88, 117, 143),   # the ingot's end, shaded
    "P": (196, 150, 250),  # violet, lit
    "V": (150, 96, 220),   # violet
    "v": (100, 60, 170),   # violet, deep
    "O": (186, 120, 84),   # bronze
    "o": (128, 78, 58),    # bronze, shaded
}
ETERNIUM_INGOT = [  # a bar lying corner-on, its top lit, a groove down it with the gem in the middle, bronze on its side
    "................",
    "................",
    "..........kkk...",
    "........kkTTTk..",
    "......kkTTxxtTk.",
    "....kkTTVxttutsk",
    "..kkTTVPttuusssk",
    ".kTTxxttuusssssk",
    "kettttuusssssSSk",
    "keeuuusssssSSkk.",
    "keeessOOsSSkk...",
    "kEeesssSSkk.....",
    ".kEesSSkk.......",
    "..kESkk.........",
    "...kk...........",
    "................",
]
ETERNIUM_BLOCK = [  # a pale frame round a sunken panel; a groove across it, bronze bars, the gem at the middle
    "dddddddddddddddd",
    "dccTTTTTTTTTTccd",
    "dcTFFFFFFFFFFFcd",
    "dTFFkkkkkkkkFFfd",
    "dTFknnnkknnnkFfd",
    "dTFkmmkPVkmmkFfd",
    "dTFkkkPPVVkkkFfd",
    "dTFOOkPVVvkOOFfd",
    "dTFookVVvvkooFfd",
    "dTFkkkVvvvkkkFfd",
    "dTFkmmkvvkmmkFfd",
    "dTFkmmmkkmmmkFfd",
    "dTFFkkkkkkkkFFfd",
    "dcFFFFFFFFFFFFcd",
    "dccffffffffffccd",
    "dddddddddddddddd",
]

# --- The Eternium Furnace (mod/.../furnace/): the block's pale frame, a bronze-sealed mouth under the violet gem, and a
# violet-blue fire that needs no fuel. Smoking and blasting fronts put bars across the mouth, as Iron Furnaces' do.
FURNACE = dict(METAL, **{
    "y": (14, 16, 26),     # the mouth, cold
    "q": (52, 40, 96),     # embers
    "l": (92, 132, 232),   # flame tips, blue
    "w": (240, 228, 255),  # the fire's heart
})
FURNACE_SIDE = [
    "dddddddddddddddd",
    "dccTTTTTTTTTTccd",
    "dcTFFFFFFFFFFFcd",
    "dTFmmmmmmmmmmFfd",
    "dTFnnnnnnnnnnFfd",
    "dTFkkkkkkkkkkFfd",
    "dTFmmmmmmmmmmFfd",
    "dTFOmmmmmmmmOFfd",
    "dTFommmmmmmmoFfd",
    "dTFmmmmmmmmmmFfd",
    "dTFkkkkkkkkkkFfd",
    "dTFnnnnnnnnnnFfd",
    "dTFmmmmmmmmmmFfd",
    "dcFFFFFFFFFFFFcd",
    "dccffffffffffccd",
    "dddddddddddddddd",
]
FURNACE_TOP = [  # a bronze-rimmed vent; the smoking furnace's glows faintly violet
    "dddddddddddddddd",
    "dccTTTTTTTTTTccd",
    "dcTFFFFFFFFFFFcd",
    "dTFmmmmmmmmmmFfd",
    "dTFmOOOOOOOOmFfd",
    "dTFmOkkkkkkOmFfd",
    "dTFmOmmmmmmOmFfd",
    "dTFmOkkkkkkOmFfd",
    "dTFmOmmmmmmOmFfd",
    "dTFmOkkkkkkOmFfd",
    "dTFmOmmmmmmOmFfd",
    "dTFmoooooooomFfd",
    "dTFmmmmmmmmmmFfd",
    "dcFFFFFFFFFFFFcd",
    "dccffffffffffccd",
    "dddddddddddddddd",
]
FURNACE_FRONT = [  # the mouth's inside is rows 7 to 10, columns 5 to 10
    "dddddddddddddddd",
    "dccTTTTTTTTTTccd",
    "dcTFFFFFFFFFFFcd",
    "dTFmmmmPVmmmmFfd",
    "dTFmmmmVvmmmmFfd",
    "dTFOOOOOOOOOOFfd",
    "dTFokkkkkkkkoFfd",
    "dTFokyyyyyykoFfd",
    "dTFokyyyyyykoFfd",
    "dTFokyyyyyykoFfd",
    "dTFokqqqqqqkoFfd",
    "dTFokkkkkkkkoFfd",
    "dTFOOOOOOOOOOFfd",
    "dcFFFFFFFFFFFFcd",
    "dccffffffffffccd",
    "dddddddddddddddd",
]
FIRE = [  # the mouth's four rows in three frames: tips licking up, the heart white-hot
    ["ylyyly", "VlPVlV", "PwPPwP", "VPwwPV"],
    ["lyylyl", "lVPlVP", "PPwPPw", "PwwPwV"],
    ["ylylyy", "PVlVPl", "wPPwPP", "VwPPwP"],
]

def furnace_front(fire=None, bars=None):
    """A front: the mouth cold or on fire, with bars across it for blasting (rows) or smoking (columns)."""
    rows = [list(r) for r in FURNACE_FRONT]
    for i in range(4):
        for j in range(6):
            if fire: rows[7 + i][5 + j] = fire[i][j]
            if bars == "blast" and i in (0, 2): rows[7 + i][5 + j] = "k"
            if bars == "smoke" and j in (1, 4): rows[7 + i][5 + j] = "k"
    if fire:  # the gem over the mouth burns brighter while the fire does
        rows[3][7], rows[3][8], rows[4][7], rows[4][8] = "w", "P", "P", "V"
    return ["".join(r) for r in rows]

def furnace_textures():
    """(path, image, animated): every texture the Eternium Furnace's models use."""
    out = [("block/eternium_furnace_side", sprite(FURNACE_SIDE, FURNACE), False),
           ("block/eternium_furnace_top", sprite(FURNACE_TOP, FURNACE), False),
           ("block/eternium_furnace_top_smoke", sprite([r.replace("kkkkkk", "vvvvvv") for r in FURNACE_TOP], FURNACE), False)]
    for suffix, bars in (("", None), ("_smoke", "smoke"), ("_blast", "blast")):
        out.append((f"block/eternium_furnace_front{suffix}", sprite(furnace_front(bars=bars), FURNACE), False))
        strip = Image.new("RGBA", (16, 16 * len(FIRE)), (0, 0, 0, 0))
        for n, fire in enumerate(FIRE):
            strip.alpha_composite(sprite(furnace_front(fire, bars), FURNACE), (0, 16 * n))
        out.append((f"block/eternium_furnace_front_on{suffix}", strip, True))
    return out

def compressed(rows):
    """The Compressed Eternium Block: the block with its frame darkened and violet set at its corners."""
    out = [list(r.translate(str.maketrans({"T": "F", "F": "c", "f": "m"}))) for r in rows]
    for cx, cy in ((1, 1), (13, 1), (1, 13), (13, 13)):
        out[cy][cx], out[cy][cx + 1], out[cy + 1][cx], out[cy + 1][cx + 1] = "P", "V", "V", "v"
    return ["".join(r) for r in out]

# --- Inventory sprites

CROWN = [  # the great helm, crowned: nine bronze points, one for each Relic, the front five tipped with violet; a crest
    ".......kk.......",  # down the middle to the black T of its visor, the eyes glowing in the slit
    ".....k.PV.k.....",
    "..kk.P.Vv.P.kk..",
    ".kVPkOkOCkOkPVk.",
    ".kCOcCcCCcCcOCk.",
    ".kOOOOOPVOOOOOk.",
    ".kcCCcCVvCcCCck.",
    ".kdgGGsWGsGGgdk.",
    ".kCgGGgWGgGGgCk.",
    ".kgkkkkkkkkkksk.",
    ".kgkVVkkkkVVksk.",
    ".kCgWGgkkgGWgCk.",
    ".kdgGGgkkgGGgdk.",
    ".kCsgGgkkgGgsCk.",
    "..kdssgkkgssdk..",
    "...kkkkkkkkkk...",
]
CHESTPLATE = [
    "................",
    "................",
    ".kkkkk....kkkkk.",
    ".kLLBk....kBLLk.",
    ".kBBbOk..kObBBk.",
    ".kbbCsOkkOsCbbk.",
    ".kCCcgGOOGgcCCk.",
    ".kkDsgCVPCgsDkk.",
    "...kDgCvVCgDk...",
    "...kDsgCCgsDk...",
    "...kDdsGGsdDk...",
    "...kDdgggsdDk...",
    "...kcCCOOCCck...",
    "....kDdccdDk....",
    ".....kkkkkk.....",
    "................",
]
LEGGINGS = [
    "................",
    "................",
    "....kkkkkkkk....",
    "...kcCCOOCCck...",
    "...kDdgGGgdDk...",
    "...kVLBddBLVk...",
    "...kVBbkkbBVk...",
    "...kVBk..kBVk...",
    "...kvbk..kbvk...",
    "...kgGk..kGgk...",
    "...kGWk..kWGk...",
    "...kdsk..ksdk...",
    "...kDdk..kdDk...",
    "...kkkk..kkkk...",
    "................",
    "................",
]
BOOTS = [  # a pair, toes out
    "................",
    "................",
    "................",
    "....kkk..kkk....",
    "...kGWk..kWGk...",
    "...kLBk..kBLk...",
    "...kBbk..kbBk...",
    "...kBbk..kbBk...",
    "...kOCk..kCOk...",
    "..kDdsk..ksdDk..",
    ".kGgddk..kddgGk.",
    ".kWGgkk..kkgGWk.",
    ".kkkk......kkkk.",
    "................",
    "................",
    "................",
]
# The Blade, grip at the bottom left as Minecraft holds it: a long blade with a clean point, edges lit silver and royal
# blue, a violet fuller glowing up its middle; a straight bronze crossguard with a gem where it crosses the blade; a
# grip three wraps long; a bronze pommel around another gem.
BLADE = [
    "................",
    ".............kkk",
    "............kWWk",
    "...........kWGLk",
    "..........kWGBk.",
    ".........kWVBk..",
    "..kk....kWvBk...",
    "..kCk..kWvBk....",
    "..kcOkkWvBk.....",
    "...kCOWvBk......",
    "....kCPBk.......",
    "....kgVOk.......",
    "...kskkCOk......",
    ".kkgk..kcCk.....",
    "kOVk....kkk.....",
    "kCck............",
]

# Every now and then the Blade glimmers: a pulse of violet runs up the fuller from the guard to the point, which
# flares, and sparks fly off the edges as it passes. Two glimmers, the sparks on different sides, at uneven gaps.
GLIMMER_SPARKS = [
    [(3, 2, -1), (4, 3, 1), (6, 5, -1), (7, 6, 1), (8, 7, -1)],
    [(3, 2, 1), (5, 4, -1), (6, 5, 1), (7, 6, -1), (8, 7, 1)],
]
GLIMMER_FRAMES, GLIMMER_TICKS, RESTS = 12, 2, (160, 90)

def glimmer(sparks, f):
    """Frame f (1 to 12) of a glimmer, as rows."""
    g = [list(r) for r in BLADE]
    def put(x, y, c, empty_only=False):
        if 0 <= x < 16 and 0 <= y < 16 and (not empty_only or g[y][x] == "."): g[y][x] = c
    head = f - 1  # the pulse, at the i-th fuller cell (7 + i, 9 - i) from the guard
    if head <= 7:
        x, y = 7 + head, 9 - head
        put(x, y, "P"); put(x - 1, y, "W"); put(x + 1, y, "L")
        if head > 0: put(x - 1, y + 1, "V")
    if f in (9, 10):  # the point flares
        put(14, 2, "P"); put(13, 2, "P"); put(14, 3, "W"); put(14, 1, "V"); put(15, 2, "V")
    if f == 11:
        put(14, 2, "V"); put(13, 2, "P")
    for born, i, side in sparks:  # a spark leaves the edge at the pulse and fades as it flies off
        age = f - born
        if 0 <= age < 3:
            x, y = 7 + i, 9 - i
            sx, sy = (x - 2 - age, y - 1 - age) if side < 0 else (x + 1 + age, y + 2 + age)
            put(sx, sy, "PVv"[age], empty_only=True)
    return ["".join(r) for r in g]

PAXEL = [  # the Eternium Paxel: a pickaxe, a shovel and an axe laid one over another on one shaft, each showing where it
    # belongs. To the north-west, the pickaxe's arm, as a diamond pickaxe's; in the north-east corner, the shovel's
    # blade, in royal blue; to the south-east, a broad axe blade fanning out from the head, its edge silver. A violet gem
    # where they meet, a bronze shaft and a violet pommel, the Blade's colours
    "................",
    "............kkk.",
    "...........kLLbk",
    ".....kkkkkkLBbLk",
    "....kWGggGkBbBLk",
    ".....kkkkPVOkkk.",
    ".........cGggGWk",
    "........cCggGGWk",
    ".......cOkgGGGWk",
    "......cCkkGGGWk.",
    ".....cOk.kWWWk..",
    "....cCk...kkk...",
    "...cOk..........",
    "..cCk...........",
    ".cOk............",
    ".Vv.............",
]

# The Eternium Pickaxe, Shovel and Axe, the Paxel's three, each on its diamond tool's lines: a silver pickaxe with a
# violet gem where its head meets the shaft, a royal-blue shovel, and a silver axe with a bright edge, each on a bronze
# shaft with a violet pommel.
ETERNIUM_PICKAXE = [
    "................",
    "................",
    "......kkkkk.....",
    ".....kWGggGkPV..",
    "......kkkkggVv..",
    "..........cGgk..",
    ".........cCkgGk.",
    "........cOk.kgk.",
    ".......cCk..kgk.",
    "......cOk...kGk.",
    ".....cCk....kWk.",
    "....cOk......k..",
    "...cCk..........",
    "..cOk...........",
    "..Vv............",
    "................",
]
ETERNIUM_SHOVEL = [
    "................",
    "................",
    "...........kkk..",
    "..........kLLbk.",
    ".........kLBbLk.",
    "........kLBbBLk.",
    ".........cbBLk..",
    "........cOkLk...",
    ".......cOk.k....",
    "......cCk.......",
    ".....cOk........",
    "....cCk.........",
    "..ccOk..........",
    "..cOk...........",
    "...Vv...........",
    "................",
]
ETERNIUM_AXE = [
    "................",
    ".........kk.....",
    "........kWWk....",
    ".......kWGWk....",
    "......kWGGGcC...",
    "......kWWGgGk...",
    ".......kkcGgGk..",
    "........cCkGGk..",
    ".......cOk.kk...",
    "......cCk.......",
    ".....cCk........",
    "....cOk.........",
    "...cCk..........",
    "..cOk...........",
    "..Vv............",
    "................",
]

def blade_frames():
    """The Blade's frames: the still blade, then each glimmer's frames."""
    return [BLADE] + [glimmer(sparks, f) for sparks in GLIMMER_SPARKS for f in range(1, GLIMMER_FRAMES + 1)]

def blade_animation():
    """The .mcmeta for the frames: the still blade between glimmers."""
    frames = []
    for n, rest in enumerate(RESTS):
        frames.append({"index": 0, "time": rest})
        frames += [1 + n * GLIMMER_FRAMES + f for f in range(GLIMMER_FRAMES)]
    return {"animation": {"frametime": GLIMMER_TICKS, "frames": frames}}

# --- As worn: the 64 x 32 humanoid sheets. A box's faces lie in the sheet as Minecraft lays them out.
def faces(u, v, w, h, d):
    return {"top": (u + d, v), "bottom": (u + d + w, v), "right": (u, v + d), "front": (u + d, v + d),
            "left": (u + d + w, v + d), "back": (u + 2 * d + w, v + d)}

HEAD = faces(0, 0, 8, 8, 8)
BODY = faces(16, 16, 8, 12, 4)
ARM = faces(40, 16, 4, 12, 4)   # the left arm mirrors the right
LEG = faces(0, 16, 4, 12, 4)    # so does the left leg

def worn():
    """Layer 1 (humanoid): the helm, the chestplate with its arms, and the boots."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint(img, *HEAD["top"], ["sgGWWGgs", "gGGWWGGg", "gGGWWGGg", "gGGWWGGg", "gGGWWGGg", "gGGWWGGg", "sgGWWGgs", "sgGWWGgs"])
    paint(img, *HEAD["bottom"], ["DDDDDDDD"] * 8)
    paint(img, *HEAD["front"], ["cOCCCCOc", "sgGssGgs", "gGWssWGg", "gkkkkkks", "gkVkkVks", "sGWkkWGs", "sgGkkGgs", "dsskkssd"])
    side = ["cCCCCCCc", "dsgggCGg", "dsggGOgG", "cCCCCOgg", "dssggCgs", "dssggOgs", "dsgggCss", "DddssCdd"]
    paint(img, *HEAD["right"], side)                 # the front is at its right edge
    paint(img, *HEAD["left"], side, mirror=True)     # and at this one's left
    paint(img, *HEAD["back"], ["cCCCCCCc", "dsgGGgsd", "dsggggsd", "DdCCCCdD", "DdssssdD", "DdsddsdD", "DDddddDD", "DDDddDDD"])

    # The Crown's nine points and its crest, in the corner a helmet's hat layer would use (see CrownModel): each point
    # a 3 x 2 base and a 1 x 2 tip, 1 thick, tipped with violet; the front one is taller, its base set with a gem.
    for at, rows in ((faces(32, 0, 3, 2, 1), {"top": ["OOO"], "bottom": ["ccc"], "right": ["C", "c"], "front": ["COC", "cCc"],
                                              "left": ["C", "c"], "back": ["ccc", "DcD"]}),
                     (faces(40, 0, 1, 2, 1), {"top": ["P"], "bottom": ["c"], "right": ["V", "C"], "front": ["P", "O"],
                                              "left": ["V", "C"], "back": ["V", "c"]}),
                     (faces(44, 0, 3, 3, 1), {"top": ["OOO"], "bottom": ["ccc"], "right": ["C", "C", "c"],
                                              "front": ["OCO", "CVC", "cCc"], "left": ["C", "C", "c"],
                                              "back": ["ccc", "cVc", "DcD"]}),
                     (faces(52, 0, 1, 2, 1), {"top": ["P"], "bottom": ["c"], "right": ["V", "V"], "front": ["P", "V"],
                                              "left": ["V", "V"], "back": ["V", "v"]}),
                     # The crest: a ridge over the top from front to back, and down the face to the slit.
                     (faces(32, 4, 2, 1, 10), {"top": ["WG"] * 10, "bottom": ["ss"] * 10, "right": ["G" * 10],
                                               "front": ["WG"], "left": ["g" * 10], "back": ["gs"]}),
                     (faces(56, 4, 2, 4, 1), {"top": ["WG"], "bottom": ["dd"], "right": ["g", "g", "g", "s"],
                                              "front": ["WG", "WG", "WG", "gs"], "left": ["s", "s", "s", "d"],
                                              "back": ["ss"] * 4})):
        for face, face_rows in rows.items():
            paint(img, *at[face], face_rows)

    paint(img, *BODY["top"], ["gGGddGGg", "gGdDDdGg", "gGdDDdGg", "gGGddGGg"])
    paint(img, *BODY["bottom"], ["DDDDDDDD"] * 4)
    paint(img, *BODY["front"], ["dGGWWGGd", "DGgCCgGD", "DgCVPCgD", "DdCvVCdD", "DdgCCgdD", "DDgGGgDD", "DDdGGdDD",
                                "DsdggdsD", "DgsddsgD", "DsddddsD", "cCCOOCCc", "DdcCCcdD"])
    paint(img, *BODY["back"], ["dgGGGGgd", "DgGggGgD", "DdgGGgdD", "DdggggdD", "DdsggsdD", "DDdssdDD", "DDdssdDD",
                               "DddddddD", "DdsddsdD", "DddddddD", "cCCCCCCc", "DddddddD"])
    flank = ["sgGG", "dsgG", "Ddsg", "Ddss", "Ddds", "Dddd", "DDdd", "DDdd", "Ddds", "Ddss", "cCCC", "Dddd"]
    paint(img, *BODY["right"], flank)
    paint(img, *BODY["left"], flank, mirror=True)

    # The arms: a royal-blue pauldron trimmed in bronze, a silver band, the dark arm, a silver vambrace with a bronze
    # band, and a dark gauntlet.
    paint(img, *ARM["top"], ["LBBL", "BLLB", "BLLB", "bBBb"])
    paint(img, *ARM["bottom"], ["DDDD"] * 4)
    paint(img, *ARM["right"], ["LBBL", "BLBB", "BBLB", "bBBb", "COCC", "gGGg", "DddD", "DsdD", "gGGg", "COCC", "sggs", "DDDD"])
    paint(img, *ARM["front"], ["BLLB", "BLBB", "BBLb", "bBBb", "CCOC", "gGWg", "DddD", "DdsD", "gGWg", "CCOC", "sggs", "DDDD"])
    paint(img, *ARM["left"], ["bBBb", "bBBb", "bbBb", "dbbd", "cCCc", "sggs", "DddD", "DddD", "sggs", "cCCc", "dssd", "DDDD"])
    paint(img, *ARM["back"], ["BBLB", "BBBb", "bBBb", "dbbd", "CCCc", "gGgs", "DddD", "DddD", "gGgs", "CCCc", "sgss", "DDDD"])

    # The boots: below the knee only, so the leggings show above them. A silver cuff, a blue greave, a silver toe cap.
    blank = ["...."] * 6
    paint(img, *LEG["front"], blank + ["gGGg", "BLBb", "BLBb", "bBBb", "GWGg", "DDDD"])
    paint(img, *LEG["right"], blank + ["ggGg", "bBBB", "bBBL", "bbBB", "DsgG", "DDDD"])
    paint(img, *LEG["left"], blank + ["gggs", "bbbd", "bbbd", "dbbd", "Dssd", "DDDD"])
    paint(img, *LEG["back"], blank + ["gggg", "dbbd", "dbbd", "DddD", "DssD", "DDDD"])
    paint(img, *LEG["bottom"], ["DDDD"] * 4)
    return img

def worn_leggings():
    """Layer 2 (humanoid_leggings): the leggings, and their waist, under the chestplate."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    upper = ["...."] * 7
    # The waist: below the chestplate's belt, a bronze belt and a blue tasset between the legs.
    paint(img, *BODY["front"], ["........"] * 7 + ["DddddddD", "cCCOOCCc", "DdGBBGdD", "DdgBBgdD", "DDgbbgDD"])
    paint(img, *BODY["back"], ["........"] * 7 + ["DddddddD", "cCCCCCCc", "DddddddD", "DdsddsdD", "DDddddDD"])
    for side in ("right", "left"):
        paint(img, *BODY[side], upper + ["Dddd", "cCCC", "Dddd", "Ddds", "DDdd"], mirror=side == "left")
    # The legs: a blue thigh plate, a silver knee guard, dark greaves; a violet seam glows down the outside.
    paint(img, *LEG["top"], ["DDDD"] * 4)
    paint(img, *LEG["bottom"], ["DDDD"] * 4)
    paint(img, *LEG["front"], ["DccD", "bBBb", "BLBb", "BLBb", "bBBb", "gGGg", "GWGg", "DddD", "DsdD", "DdsD", "DddD", "DDDD"])
    paint(img, *LEG["right"], ["Dddd", "DVdb", "DVdB", "DVdB", "Dvdb", "dsgg", "dgGG", "Dddd", "Ddsd", "Dddd", "Dddd", "DDDd"])
    paint(img, *LEG["left"], ["dddD", "bddD", "bddD", "bddD", "bddD", "ggsd", "gGsd", "dddD", "dsdD", "dddD", "dddD", "dDDD"])
    paint(img, *LEG["back"], ["DddD", "dbbd", "dbbd", "dbbd", "dddd", "sggs", "gggg", "DddD", "DdsD", "DddD", "DddD", "DDDD"])
    return img

def arc_blade():
    """The Arc Blade's crescent (textures/entity/arc_blade.png), 32 pixels square: a silver edge on the outside, violet
    light behind it that fades toward the hollow. The renderer spins it and trails two fainter copies behind."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = img.load()
    for y in range(32):
        for x in range(32):
            cx, cy = x + 0.5, y + 0.5
            edge = 14.5 - math.hypot(cx - 16, cy - 16)    # inside the outer circle: how far in from the edge
            hollow = math.hypot(cx - 11, cy - 16) - 12.0  # outside the bite taken out of it: how far out
            if edge <= 0 or hollow <= 0:
                continue
            key = "W" if edge < 1.3 else "P" if edge < 2.8 else "V"
            alpha = 255 if key in "WP" else 210 if hollow > 1.2 else 130
            px[x, y] = PALETTE[key] + (alpha,)
    # Drop the lone pixels the circles leave at the tips.
    lone = [(x, y) for y in range(32) for x in range(32) if px[x, y][3] and not any(
        0 <= x + dx < 32 and 0 <= y + dy < 32 and px[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    for x, y in lone:
        px[x, y] = (0, 0, 0, 0)
    return img

def draw(root):
    """Writes every texture under root (the mod's assets/eternalblade/textures)."""
    def save(img, path):
        full = os.path.join(root, path + ".png"); os.makedirs(os.path.dirname(full), exist_ok=True); img.save(full)
    for name, rows in [("eternal_crown", CROWN), ("eternal_chestplate", CHESTPLATE), ("eternal_leggings", LEGGINGS),
                       ("eternal_boots", BOOTS), ("eternium_paxel", PAXEL), ("eternium_pickaxe", ETERNIUM_PICKAXE),
                       ("eternium_shovel", ETERNIUM_SHOVEL), ("eternium_axe", ETERNIUM_AXE)]:
        save(sprite(rows), "item/" + name)
    frames = blade_frames()
    strip = Image.new("RGBA", (16, 16 * len(frames)), (0, 0, 0, 0))
    for n, rows in enumerate(frames):
        strip.alpha_composite(sprite(rows), (0, 16 * n))
    save(strip, "item/eternal_blade")
    with open(os.path.join(root, "item/eternal_blade.png.mcmeta"), "w") as f:
        json.dump(blade_animation(), f, indent=2); f.write("\n")
    save(worn(), "entity/equipment/humanoid/eternium")
    save(worn_leggings(), "entity/equipment/humanoid_leggings/eternium")
    save(arc_blade(), "entity/arc_blade")
    save(sprite(ETERNIUM_INGOT, METAL), "item/eternium_ingot")
    save(sprite(ETERNIUM_BLOCK, METAL), "block/eternium_block")
    save(sprite(compressed(ETERNIUM_BLOCK), METAL), "block/compressed_eternium_block")
    for path, img, animated in furnace_textures():
        save(img, path)
        if animated:
            with open(os.path.join(root, path + ".png.mcmeta"), "w") as f:
                json.dump({"animation": {"interpolate": False, "frametime": 4}}, f, indent=2); f.write("\n")

def preview(out):
    """The sprites, and the armor laid out flat from the front, back and side, all scaled up."""
    S = 12
    sheet = Image.new("RGBA", (16 * S * 5 + 60, 16 * S + 32 * S + 40), (32, 34, 58, 255))
    for i, rows in enumerate([CROWN, CHESTPLATE, LEGGINGS, BOOTS, BLADE]):
        sheet.paste(sprite(rows).resize((16 * S, 16 * S), Image.NEAREST), (10 + i * (16 * S + 10), 10), sprite(rows).resize((16 * S, 16 * S), Image.NEAREST))
    one, two = worn(), worn_leggings()
    def figure(view, x0, y0):
        fig = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
        def put(src, box, at, w, h, mirror=False):
            part = src.crop((box[0], box[1], box[0] + w, box[1] + h))
            if mirror: part = part.transpose(Image.FLIP_LEFT_RIGHT)
            fig.alpha_composite(part, at)
        if view in ("front", "back"):
            m = view == "back"
            put(two, LEG[view], (4, 20), 4, 12, m); put(two, LEG[view], (8, 20), 4, 12, not m)
            put(one, LEG[view], (4, 20), 4, 12, m); put(one, LEG[view], (8, 20), 4, 12, not m)
            put(two, BODY[view], (4, 8), 8, 12); put(one, BODY[view], (4, 8), 8, 12)
            put(one, ARM[view], (0, 8), 4, 12, m); put(one, ARM[view], (12, 8), 4, 12, not m)
            put(one, HEAD[view], (4, 0), 8, 8)
        else:
            put(two, LEG["right"], (6, 20), 4, 12); put(one, LEG["right"], (6, 20), 4, 12)
            put(two, BODY["right"], (6, 8), 4, 12); put(one, BODY["right"], (6, 8), 4, 12)
            put(one, ARM["right"], (6, 8), 4, 12); put(one, HEAD["right"], (4, 0), 8, 8)
        big = fig.resize((16 * S, 32 * S), Image.NEAREST); sheet.paste(big, (x0, y0), big)
    for i, view in enumerate(("front", "back", "side")):
        figure(view, 10 + i * (16 * S + 10), 16 * S + 30)
    sheet.save(out)
    # The Blade's glimmer, as it plays, scaled up.
    gif, ticks = [], []
    for entry in blade_animation()["animation"]["frames"]:
        index, time = (entry["index"], entry["time"]) if isinstance(entry, dict) else (entry, GLIMMER_TICKS)
        gif.append(sprite(blade_frames()[index]).resize((16 * S, 16 * S), Image.NEAREST)); ticks.append(time)
    backed = [Image.alpha_composite(Image.new("RGBA", f.size, (32, 34, 58, 255)), f).convert("P", palette=Image.ADAPTIVE)
              for f in gif]
    backed[0].save(os.path.splitext(out)[0] + "_blade.gif", save_all=True, append_images=backed[1:],
                   duration=[t * 50 for t in ticks], loop=0)

if __name__ == "__main__":
    os.makedirs(sys.argv[1], exist_ok=True)
    draw(sys.argv[1]); preview(os.path.join(sys.argv[1], "preview.png"))
