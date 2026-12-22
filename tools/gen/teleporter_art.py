"""The Mining Teleporter: a thin pad on the ground, two pixels tall. A slate deck sits on a bronze-rimmed base plate,
with a ring engraved in it, four bronze studs, and a lens in the middle; the ring, the lens and the spokes joining them
glow teal (a separate layer, drawn at full brightness by the model).

Textures (block/mining_teleporter_*.png): top (the deck, and the base's rim round its edge), side (row 14 is the
deck's edge, row 15 the base's), bottom, and glow (clear but for the glowing pixels). gen_textures.py calls draw();
the model is in gen_data.py. Its own random numbers, so it doesn't shift the textures drawn after it.
"""
import math, random
from PIL import Image

DARK = (28, 30, 38)
SLATE, SLATE_HI, SLATE_LO = (58, 62, 76), (92, 98, 116), (40, 43, 54)
BRONZE, BRONZE_HI, BRONZE_LO = (168, 120, 62), (198, 150, 84), (128, 88, 44)
GROOVE = (30, 32, 42)
CORE, GLOW, GLOW_DIM = (220, 255, 248), (90, 232, 214), (40, 150, 140)
C = 8.0                                       # the middle, between pixels 7 and 8


def _shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c) + (255,)


def _dist(x, y):
    return math.hypot(x + 0.5 - C, y + 0.5 - C)


def _slate(rng, base=SLATE, spread=0.05):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for x in range(16):
        for y in range(16):
            px[x, y] = _shade(base, 1 + rng.uniform(-spread, spread))
    return img, px


def top(rng):
    img, px = _slate(rng)
    for i in range(16):                       # the base's bronze rim, lit from the top left
        px[i, 0] = px[0, i] = BRONZE_HI + (255,)
        px[i, 15] = px[15, i] = BRONZE_LO + (255,)
    px[0, 15] = px[15, 0] = BRONZE + (255,)
    for i in range(1, 15):                    # the deck's bevel
        px[i, 1] = px[1, i] = SLATE_HI + (255,)
        px[i, 14] = px[14, i] = SLATE_LO + (255,)
    for x in range(5, 11):                    # the lens's socket
        for y in range(5, 11):
            if x in (5, 10) or y in (5, 10):
                px[x, y] = GROOVE + (255,)
    for sx, sy in ((2, 2), (12, 2), (2, 12), (12, 12)):
        for dx in (0, 1):
            for dy in (0, 1):
                px[sx + dx, sy + dy] = BRONZE + (255,)
        px[sx, sy] = BRONZE_HI + (255,)
        px[sx + 1, sy + 1] = BRONZE_LO + (255,)
    return img


# The glowing layer, a pixel a character: g the ring, d the spokes into the lens's socket, l the lens, c its bright core.
GLOW_ART = [
    "................",
    "................",
    "................",
    ".....gggggg.....",
    "....g..dd..g....",
    "...g........g...",
    "...g..llll..g...",
    "...gd.lccl.dg...",
    "...gd.lccl.dg...",
    "...g..llll..g...",
    "...g........g...",
    "....g..dd..g....",
    ".....gggggg.....",
    "................",
    "................",
    "................",
]


def glow():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    colour = {"g": GLOW, "d": GLOW_DIM, "l": GLOW, "c": CORE}
    for y, row in enumerate(GLOW_ART):
        for x, ch in enumerate(row):
            if ch in colour:
                c = colour[ch] if ch != "g" or x + y < 15 else _shade(GLOW, 0.82)[:3]
                px[x, y] = c + (255,)
    return img


def side(rng):
    img, px = _slate(rng, SLATE_LO, 0.04)
    for x in range(16):
        px[x, 14] = (SLATE_HI if x % 5 else GLOW_DIM) + (255,)
        px[x, 15] = (BRONZE if x % 4 else BRONZE_LO) + (255,)
    return img


def bottom(rng):
    img, px = _slate(rng, SLATE_LO, 0.04)
    for i in range(16):
        px[i, 0] = px[0, i] = px[i, 15] = px[15, i] = DARK + (255,)
    return img


def draw(save):
    rng = random.Random(2412)
    save(top(rng), "block/mining_teleporter_top")
    save(side(rng), "block/mining_teleporter_side")
    save(bottom(rng), "block/mining_teleporter_bottom")
    save(glow(), "block/mining_teleporter_glow")
