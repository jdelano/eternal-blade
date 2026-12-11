"""The Fold's textures, after John's concept art of Entropy's creatures: their dark violet-grey stone split by glowing
violet cracks, here as the blocks the arena is built of, and the light of the fight.

- Fold Stone: rough dark stone; its cracks are a second, see-through texture the model lights at full brightness.
- Fold Stone Bricks: the same stone cut into blocks, glowing in a few of its joints.
- Fold Rift: the stone split wide open, cracks of light from its middle to each edge.
- Sealed Eternium Frame: an Eternium block (eternium_art.py) with a violet seal round its edge.
- The Fold Gate's Eternium Frame and Controller: the Eternium block's rim round a dark recess, a pale blue seam inside
  it; the frame's recess crossed by a brace, the controller's holding the card's slot and a lens that lights (with
  the seam) while the Gate is open.
- Stasis Field: see-through pale violet light, shimmering (an animated strip).
- The Fold's crystals (entity/fold/crystal.png and crystal_dark.png), laid out for the end crystal's model: glass
  frames and a glowing core; dark grey once put out.
- Entropy's shield (entity/entropy/shield.png): arcs of violet light on black, which the shield's swirl adds over its
  body, so black shows nothing.

Every cracked texture wraps around its edges, so neighbouring blocks join up. gen_textures.py calls draw(); its own
random numbers, so the rest of the textures don't change.
"""
import math, os, random
from PIL import Image
from entropy_art import STONE, VIOLET

N = 16


def clear(w=N, h=N):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def tone(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)


def rough(rng, base=2):
    """Dark stone: the constructs' palette, in soft blotches with a grain of lighter and darker specks."""
    img = clear(); px = img.load()
    blot = [[rng.random() for _ in range(4)] for _ in range(4)]
    for y in range(N):
        for x in range(N):
            # Blotches four pixels across, wrapping round the edges.
            fx, fy = x / 4.0, y / 4.0
            x0, y0 = int(fx) % 4, int(fy) % 4
            x1, y1 = (x0 + 1) % 4, (y0 + 1) % 4
            u, v = fx - int(fx), fy - int(fy)
            b = (blot[y0][x0] * (1 - u) + blot[y0][x1] * u) * (1 - v) + (blot[y1][x0] * (1 - u) + blot[y1][x1] * u) * v
            t = base + (1 if b > 0.62 else -1 if b < 0.3 else 0)
            r = rng.random()
            if r < 0.07: t -= 1
            elif r < 0.12: t += 1
            px[x, y] = tone(STONE[max(0, min(len(STONE) - 1, t))], 1 + rng.uniform(-0.04, 0.04))
    return img


def walk(rng, x, y, steps, turn=0.7):
    """A crack: a wandering line of pixels from (x, y), wrapping round the edges."""
    a = rng.uniform(0, 2 * math.pi)
    pts = []
    fx, fy = float(x), float(y)
    for _ in range(steps):
        pts.append((int(fx) % N, int(fy) % N))
        a += rng.uniform(-turn, turn)
        fx += math.cos(a); fy += math.sin(a)
    return pts


def crack_pair(base, glow, pts, core=3, edge=2):
    """Draws a crack: dark in the stone, and its light in the glow layer, a brighter fleck here and there."""
    bp, gp = base.load(), glow.load()
    for i, (x, y) in enumerate(pts):
        bp[x, y] = tone(STONE[0], 0.8)
        gp[x, y] = VIOLET[core if i % 5 else min(4, core + 1)] + (255,)
    # A faint halo where the light falls on the stone beside the crack.
    for x, y in pts:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = ((x + dx) % N, (y + dy) % N)
            if gp[q][3] == 0:
                bp[q] = tone(VIOLET[0], 0.9) if random.Random(q[0] * 31 + q[1]).random() < 0.5 else bp[q]


def fold_stone(rng):
    """Mostly plain: one thin, dim crack and a few glinting flecks. The floor's big cracks are rift blocks, laid by the
    mod; and the block is turned at random (its blockstate), so this one doesn't repeat in rows."""
    base, glow = rough(rng), clear()
    crack_pair(base, glow, walk(rng, 3, 4, 9, turn=0.5), core=1)
    gp = glow.load()
    for x, y in ((11, 11), (6, 13), (13, 3)):
        gp[x, y] = VIOLET[2] + (255,)
    return base, glow


def fold_bricks(rng):
    """Blocks eight by four, every other row shifted half a block, dark joints between; light in a few joints."""
    base, glow = rough(rng, base=3), clear()
    bp, gp = base.load(), glow.load()
    lit_joints = {(0, 4), (12, 8)}
    for y in range(N):
        row = y // 4
        for x in range(N):
            sx = (x + (4 if row % 2 else 0)) % N
            joint_h = y % 4 == 3
            joint_v = sx % 8 == 7
            if joint_h or joint_v:
                bp[x, y] = tone(STONE[0], 1.0)
                # Light leaks through two of the joints.
                if (joint_h and (row, x // 4) in {(1, 0), (1, 1), (3, 2)}) or (joint_v and (row, sx // 8) in {(0, 0), (2, 1)}):
                    gp[x, y] = VIOLET[2 + (x + y) % 2] + (255,)
            elif y % 4 == 0 or sx % 8 == 0:
                bp[x, y] = tone(bp[x, y], 1.18)  # the top and left edges of each block catch the light
    return base, glow


def fold_rift(rng):
    """The stone split open: a burst of light in the middle and cracks from it to the middle of each edge, so rift
    blocks side by side join into one glowing crack whichever way they run."""
    base, glow = rough(rng, base=1), clear()
    gp = glow.load()
    lit = {}

    def mark(x, y, level):
        q = (int(round(x)) % N, int(round(y)) % N)
        lit[q] = max(lit.get(q, 0), level)

    for ex, ey in ((0.0, 7.5), (15.0, 7.5), (7.5, 0.0), (7.5, 15.0)):
        across = ex in (0.0, 15.0)
        wob = rng.uniform(0, 6.3)
        for i in range(25):
            t = i / 24
            x, y = 7.5 + (ex - 7.5) * t, 7.5 + (ey - 7.5) * t
            off = 1.3 * math.sin(t * math.pi) * math.sin(wob + t * 7)
            if across: y += off
            else: x += off
            mark(x, y, 4 if t < 0.35 else 3)
            if t < 0.6: mark(x + (0 if across else 1), y + (1 if across else 0), 3)
    for dx in range(-2, 3):
        for dy in range(-2, 3):
            if dx * dx + dy * dy <= 5: mark(7.5 + dx, 7.5 + dy, 4 if dx * dx + dy * dy <= 2 else 3)
    for (x, y), level in lit.items():
        bright = level == 4 and abs(x - 7.5) + abs(y - 7.5) < 3
        gp[x, y] = ((248, 240, 255) if bright else VIOLET[level]) + (255,)
    # Light falling on the stone round the cracks.
    for x, y in list(lit):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = ((x + dx) % N, (y + dy) % N)
            if q not in lit: gp[q] = VIOLET[1] + (255,)
    return base, glow


def sealed_frame(root):
    """The Eternium block, sealed: a violet line just inside its edge, and a stud of light at each corner."""
    img = Image.open(os.path.join(root, "block/eternium_block.png")).convert("RGBA")
    px = img.load()
    for i in range(1, N - 1):
        for x, y in ((i, 1), (i, N - 2), (1, i), (N - 2, i)):
            px[x, y] = VIOLET[1] + (255,)
    for x, y in ((1, 1), (N - 2, 1), (1, N - 2), (N - 2, N - 2)):
        px[x, y] = VIOLET[4] + (255,)
    return img


# The Fold Gate's blocks, in the Eternium block's palette (eternium_art.py), with the Gate's pale blue for its seams.
GATE = {"o": (44, 58, 79), "H": (200, 229, 239), "m": (150, 184, 200), "s": (126, 160, 180), "d": (87, 117, 143),
        "k": (28, 37, 54), "p": (90, 120, 146), "q": (71, 96, 124), "b": (186, 120, 84), "B": (128, 78, 58),
        "C": (60, 110, 170), "c": (143, 216, 255), "v": (150, 96, 220), "V": (100, 60, 170), "w": (196, 150, 250),
        "W": (240, 250, 255)}
GATE_RIM = [  # the Eternium block's bevelled rim round a 10 by 10 recess; "." is the recess, drawn by each block
    "oooooooooooooooo",
    "oddHHHHHHHHHHddo",
    "odHmmmmmmmmmmmdo",
    "oHmm........mmso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHm..........mso",
    "oHmm........mmso",
    "odmmmmmmmmmmmmdo",
    "oddssssssssssddo",
    "oooooooooooooooo",
]
FRAME_RECESS = [  # a pale blue seam round the recess, bronze rivets at its corners, an X brace across it
    "kkkkkkkkkk",
    "kbCCCCCCbk",
    "kCpqkkqpCk",
    "kCqpqqpqCk",
    "kCkqppqkCk",
    "kCkqppqkCk",
    "kCqpqqpqCk",
    "kCpqkkqpCk",
    "kbCCCCCCbk",
    "kkkkkkkkkk",
]
CONTROLLER_RECESS = [  # the seam; the card's slot along the top, in bronze; the lens below it, violet and dark
    "kkkkkkkkkk",
    "kCCCCCCCCk",
    "kCbbbbbbCk",
    "kCBooooBCk",
    "kCkkkkkkCk",
    "kCkbvvbkCk",
    "kCkvwvVkCk",
    "kCkvVVVkCk",
    "kCkbVVbkCk",
    "kCCCCCCCCk",
]
CONTROLLER_GLOW = [  # lit while the Gate is open: the seam and the lens
    "..........",
    ".cccccccc.",
    ".c......c.",
    ".c......c.",
    ".c......c.",
    ".c..cc..c.",
    ".c.cWWc.c.",
    ".c.cWcc.c.",
    ".c..cc..c.",
    ".cccccccc.",
]


def gate_block(recess, glow=None):
    """The rim with a recess drawn in it; with glow, the see-through layer the model lights at full brightness."""
    img = clear(); px = img.load()
    for y, row in enumerate(GATE_RIM):
        for x, ch in enumerate(row):
            if ch == ".": ch = recess[y - 3][x - 3]
            px[x, y] = GATE[ch] + (255,)
    if glow is None: return img
    lit = clear(); gp = lit.load()
    for y, row in enumerate(glow):
        for x, ch in enumerate(row):
            if ch != ".": gp[x + 3, y + 3] = GATE[ch] + (255,)
    return img, lit


def stasis_field(frames=8):
    """Pale light, see-through, with bright lines drifting up it and a brighter rim: frames stacked for animation."""
    img = Image.new("RGBA", (N, N * frames)); px = img.load()
    for f in range(frames):
        for y in range(N):
            for x in range(N):
                rim = x in (0, N - 1) or y in (0, N - 1)
                band = 0.5 + 0.5 * math.sin(2 * math.pi * ((y + 2 * f) / 8.0) + 0.6 * math.sin(2 * math.pi * x / N))
                glint = band ** 6
                if rim:
                    px[x, y + N * f] = (226, 206, 255, 220)
                else:
                    px[x, y + N * f] = (int(150 + 100 * glint), int(110 + 120 * glint), 255, int(100 + 110 * glint))
    return img


def crystal(lit):
    """64 by 32, laid out for the end crystal's model: its glass (both shells) at 0,0 and its core at 32,0, each a
    cube eight a side (top and bottom along the first eight rows, the sides along the next eight)."""
    img = clear(64, 32); px = img.load()
    frame = VIOLET[3] if lit else STONE[4]
    shine = VIOLET[4] if lit else STONE[5]
    # The glass: each face a frame round clear glass, a fleck of light in a corner.
    for fx, fy in ((8, 0), (16, 0), (0, 8), (8, 8), (16, 8), (24, 8)):
        for i in range(8):
            for x, y in ((fx + i, fy), (fx + i, fy + 7), (fx, fy + i), (fx + 7, fy + i)):
                px[x, y] = frame + (255,)
        px[fx + 2, fy + 2] = shine + (255,)
        px[fx + 3, fy + 2] = shine + (255,)
        px[fx + 2, fy + 3] = shine + (255,)
    # The core: solid, bright in the middle of each face.
    for fx, fy in ((40, 0), (48, 0), (32, 8), (40, 8), (48, 8), (56, 8)):
        for y in range(8):
            for x in range(8):
                d = max(abs(x - 3.5), abs(y - 3.5))
                if lit:
                    c = (250, 240, 255) if d < 1 else VIOLET[4] if d < 2 else VIOLET[3] if d < 3 else VIOLET[2]
                else:
                    c = STONE[3] if d < 1 else STONE[2] if d < 3 else STONE[1]
                px[fx + x, fy + y] = c + (255,)
    return img


def shield():
    """Arcs of violet light crossing on black, wrapping round all four edges."""
    n = 64
    img = Image.new("RGBA", (n, n), (0, 0, 0, 255)); px = img.load()
    for y in range(n):
        for x in range(n):
            u, v = 2 * math.pi * x / n, 2 * math.pi * y / n
            a = abs(math.sin(u + v + 0.8 * math.sin(2 * v)))
            b = abs(math.sin(2 * u - v + 0.6 * math.sin(3 * u + 1.0)))
            k = max(0.0, 1 - a * 3.5) + 0.8 * max(0.0, 1 - b * 4.5)
            k = min(1.0, k)
            if k <= 0: continue
            c = VIOLET[3] if k < 0.6 else VIOLET[4]
            px[x, y] = tuple(int(ch * k) for ch in c) + (255,)
    return img


def draw(root):
    """root: the textures folder (assets/eternalblade/textures). Needs eternium_block.png drawn first."""
    rng = random.Random(4096)
    for name, make in (("fold_stone", fold_stone), ("fold_bricks", fold_bricks), ("fold_rift", fold_rift)):
        base, glow = make(rng)
        base.save(os.path.join(root, f"block/{name}.png"))
        glow.save(os.path.join(root, f"block/{name}_glow.png"))
    sealed_frame(root).save(os.path.join(root, "block/sealed_eternium_frame.png"))
    gate_block(FRAME_RECESS).save(os.path.join(root, "block/eternium_frame.png"))
    controller, lit = gate_block(CONTROLLER_RECESS, CONTROLLER_GLOW)
    controller.save(os.path.join(root, "block/fold_gate_controller.png"))
    lit.save(os.path.join(root, "block/fold_gate_controller_glow.png"))
    stasis_field().save(os.path.join(root, "block/stasis_field.png"))
    with open(os.path.join(root, "block/stasis_field.png.mcmeta"), "w") as fh:
        fh.write('{"animation": {"frametime": 3, "interpolate": true}}\n')
    os.makedirs(os.path.join(root, "entity/fold"), exist_ok=True)
    crystal(True).save(os.path.join(root, "entity/fold/crystal.png"))
    crystal(False).save(os.path.join(root, "entity/fold/crystal_dark.png"))
    shield().save(os.path.join(root, "entity/entropy/shield.png"))
