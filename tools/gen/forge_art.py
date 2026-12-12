"""The Eternal Forge's blocks, and the Uplink's, drawn pixel by pixel in the Eternal Armor's palette (eternium_art.PALETTE): blackened
steel plate with bronze rivets and a violet seam, the Relic Mounts' bronze-framed recesses, a gold bolt on the Power
Port, blue and orange grates on the Input and Output Hatches (as Mekanism colours its input and output sides), and
the panel's readout and violet Forge button.

Each block has two layers: the plate as it is (block/<name>.png), and what lights up once the Forge is whole
(block/<name>_glow.png, clear but for the glowing pixels), which the formed models draw over it at full brightness.
Each layer is a grid of characters, one a pixel ('.' is clear), so it can be edited by hand.

gen_textures.py calls draw(); run this on its own (python3 -I forge_art.py <textures dir> <out.png>) for a 3D preview
of the whole Forge.
"""
import math, os, sys
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eternium_art import PALETTE as ARMOR

PALETTE = dict(ARMOR)
PALETTE.update({
    "i": (24, 70, 140), "I": (70, 150, 235),        # input: blue
    "o": (150, 70, 14), "Q": (240, 140, 40),        # output: orange
    "y": (110, 84, 30), "Y": (255, 220, 80),        # power: a gold bolt, dull until the Forge is whole
    "e": (40, 130, 150), "E": (110, 220, 235),      # the panel's readout
    "u": (60, 110, 170), "U": (143, 216, 255),      # the Uplink's signal: the shield's pale blue
    "r": (110, 14, 34), "R": (200, 30, 60), "X": (255, 120, 140),  # Entropy's crimson, as its Core has it
})

def sprite(rows):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".": px[x, y] = PALETTE[ch] + (255,)
    return img

def plate(inner):
    """A casing plate, bevelled and outlined, around a 12x12 middle."""
    assert len(inner) == 12 and all(len(r) == 12 for r in inner), inner
    return ["k" * 16, "k" + "G" * 13 + "sk"] + ["kG" + r + "sk" for r in inner] + ["kG" + "s" * 13 + "k", "k" * 16]

def glow(inner):
    """A glow layer: clear but for the 12x12 middle's glowing pixels."""
    assert len(inner) == 12 and all(len(r) == 12 for r in inner), inner
    return ["." * 16] * 2 + [".." + r + ".." for r in inner] + ["." * 16] * 2

def framed(lit, dark, inner8):
    """A 10x10 frame (lit top and left, dark bottom and right) round an 8x8 middle, on a casing plate."""
    return plate(["g" * 12, "g" + lit * 9 + dark + "g"] + ["g" + lit + r + dark + "g" for r in inner8]
                 + ["g" + dark * 10 + "g", "g" * 12])

G12, CLEAR = "g" * 12, "." * 12
RIVETS, SHADOW = "gOggggggggOg", "gcggggggggcg"

CASING = plate([G12, RIVETS, SHADOW, G12, "d" * 12, "v" * 12, "d" * 12, G12, G12, RIVETS, SHADOW, G12])
CASING_GLOW = glow([CLEAR] * 5 + ["VPPPPPPPPPPV"] + [CLEAR] * 6)

MOUNT = plate(["O" + "C" * 10 + "c"] + ["C" + "k" * 10 + "c"] + ["C" + "k" + "D" * 8 + "k" + "c"] * 8
              + ["C" + "k" * 10 + "c", "c" * 12])
MOUNT_GLOW = glow([CLEAR, CLEAR, "..vvvvvvvv..", "..vVVVVVVv..", "..vVPPPPVv..", "..vVPPPPVv..", "..vVPPPPVv..",
                   "..vVPPPPVv..", "..vVVVVVVv..", "..vvvvvvvv..", CLEAR, CLEAR])

BOLT = ["kkkkkkkk", "kDDDyyDk", "kDDyyDDk", "kDyyyyDk", "kDDyyDDk", "kDyyDDDk", "kDyDDDDk", "kkkkkkkk"]
POWER = framed("C", "c", BOLT)
POWER_GLOW = glow([CLEAR, CLEAR] + [".." + r.replace("k", ".").replace("D", ".").replace("y", "Y") + ".." for r in BOLT]
                  + [CLEAR, CLEAR])

GRATE = ["kkkkkkkk", "kgkgkgkk", "kskskskk", "kskskskk", "kskskskk", "kskskskk", "kdkdkdkk", "kkkkkkkk"]
def hatch_glow(lit, dark):
    return glow([CLEAR, "." + lit * 9 + dark + "."] + ["." + lit + "." * 8 + dark + "."] * 8 + ["." + dark * 10 + ".", CLEAR])
# The Forge Interface: the grate of the old Input Hatch, lit in its violet and the Output Hatch's colour, since it does
# both: items go into the grid through it and come back out.
INTERFACE, INTERFACE_GLOW = framed("I", "o", GRATE), hatch_glow("I", "Q")

FORGE = plate(["k" * 12, "kDDDDDDDDDDk", "kDDDDDDDDDDk", "kDDDDDDDDDDk", "k" * 12, G12,
               "gggcCCCCcggg", "ggcvvvvvvcgg", "ggcvvvvvvcgg", "ggcvvvvvvcgg", "gggccccccggg", G12])
FORGE_GLOW = glow([CLEAR, "..EE.EEE.E..", CLEAR, "..PPPPPPvv..", CLEAR, CLEAR, CLEAR,
                   "...PPPVVV...", "...PPVVVv...", "...VVVvvv...", CLEAR, CLEAR])

# The Uplink: on each side a mast sending out arcs, in a bronze frame; on top a dish round a glowing core.
UPLINK_MAST = ["kkkkkkkk", "kDuDDuDk", "kuDDDDuk", "kuDUUDuk", "kuDCCDuk", "kDuCCuDk", "kDCCCCDk", "kkkkkkkk"]
UPLINK_SIDE = framed("C", "c", UPLINK_MAST)
UPLINK_SIDE_GLOW = glow([CLEAR, CLEAR] + [".." + "".join(ch if ch in "uU" else "." for ch in r) + ".." for r in UPLINK_MAST]
                        + [CLEAR, CLEAR])
UPLINK_DISH = ["gOggggggggOg", "ggggkkkkgggg", "gggkGWWGkggg", "ggkGsuusGkgg", "gkGsuDDusGkg", "gkWuDUUDuWkg",
               "gkWuDUUDuWkg", "gkGsuDDusGkg", "ggkGsuusGkgg", "gggkGssGkggg", "ggggkkkkgggg", "gOggggggggOg"]
UPLINK_TOP = plate(UPLINK_DISH)
UPLINK_TOP_GLOW = glow(["".join(ch if ch in "uU" else "." for ch in r) for r in UPLINK_DISH])

# Ada's Breach Stabilizer: on each side, a violet crack held between four pale blue clamps, in a bronze frame; on top an
# emitter, a ring of the clamps' blue round a violet core. Its glow is drawn only while its crack is open.
BREACH_CRACK = ["kkkkkkkk", "kUDDDDUk", "kuDDvDuk", "kDDvVDDk", "kDDVPvDk", "kuDvVDuk", "kUDDvDUk", "kkkkkkkk"]
DIM = str.maketrans("UuPVv", "udVvD")  # idle, the crack and clamps sit dark; the glow layer lights them
BREACH_SIDE = framed("C", "c", [r.translate(DIM) for r in BREACH_CRACK])
BREACH_SIDE_GLOW = glow([CLEAR, CLEAR] + [".." + "".join(ch if ch in "uUvVP" else "." for ch in r) + ".." for r in BREACH_CRACK]
                        + [CLEAR, CLEAR])
BREACH_EMITTER = ["gOggggggggOg", "ggggkkkkgggg", "gggkuUUukggg", "ggkuDDDDukgg", "gkuDvVVvDukg", "gkUDVPPVDUkg",
                  "gkUDVPPVDUkg", "gkuDvVVvDukg", "ggkuDDDDukgg", "gggkuUUukggg", "ggggkkkkgggg", "gOggggggggOg"]
BREACH_TOP = plate([r.translate(DIM) for r in BREACH_EMITTER])
BREACH_TOP_GLOW = glow(["".join(ch if ch in "uUvVP" else "." for ch in r) for r in BREACH_EMITTER])

# The Eternium Generator: on each side a violet cell between bronze bands, in a bronze frame; on top a fusion ring, violet
# round a bronze hub. All of the violet glows.
GENERATOR_CELL = ["kkkkkkkk", "kDkVVkDk", "kCCCCCCk", "kDkPPkDk", "kDkPPkDk", "kCCCCCCk", "kDkVVkDk", "kkkkkkkk"]
GENERATOR_SIDE = framed("C", "c", GENERATOR_CELL)
GENERATOR_SIDE_GLOW = glow([CLEAR, CLEAR] + [".." + "".join(ch if ch in "VP" else "." for ch in r) + ".." for r in GENERATOR_CELL]
                           + [CLEAR, CLEAR])
GENERATOR_RING = ["gOggggggggOg", "ggggkkkkgggg", "gggkVVVVkggg", "ggkVPkkPVkgg", "gkVPkDDkPVkg", "gkVkDOCDkVkg",
                  "gkVkDCcDkVkg", "gkVPkDDkPVkg", "ggkVPkkPVkgg", "gggkVVVVkggg", "ggggkkkkgggg", "gOggggggggOg"]
GENERATOR_TOP = plate(GENERATOR_RING)
GENERATOR_TOP_GLOW = glow(["".join(ch if ch in "VP" else "." for ch in r) for r in GENERATOR_RING])

# The Meridian Engine: built round one of Entropy's Cores, so its light is Entropy's crimson, held by gold. On each side
# the Core in four gold clamps, in a gold frame; on top the same ring as the Generator's, crimson round a gold hub.
ENGINE_CORE = ["kkkkkkkk", "kYDDDDYk", "kDrRRrDk", "kDRXXRDk", "kDRXXRDk", "kDrRRrDk", "kYDDDDYk", "kkkkkkkk"]
ENGINE_SIDE = framed("Y", "y", ENGINE_CORE)
ENGINE_SIDE_GLOW = glow([CLEAR, "." + "Y" * 9 + "y" + "."] + ["." + "Y" + "".join(ch if ch in "rRXY" else "." for ch in r) + "y" + "."
                                                              for r in ENGINE_CORE] + ["." + "y" * 10 + ".", CLEAR])
ENGINE_RING = ["gYggggggggYg", "ggggkkkkgggg", "gggkRRRRkggg", "ggkRXkkXRkgg", "gkRXkyykXRkg", "gkRkyYYykRkg",
               "gkRkyYYykRkg", "gkRXkyykXRkg", "ggkRXkkXRkgg", "gggkRRRRkggg", "ggggkkkkgggg", "gYggggggggYg"]
ENGINE_TOP = plate(ENGINE_RING)
ENGINE_TOP_GLOW = glow(["".join(ch if ch in "rRXYy" else "." for ch in r) for r in ENGINE_RING])

BLOCKS = {
    "forge_casing": (CASING, CASING_GLOW),
    "relic_mount": (MOUNT, MOUNT_GLOW),
    "forge_power_port": (POWER, POWER_GLOW),
    "forge_interface": (INTERFACE, INTERFACE_GLOW),
    "eternal_forge": (FORGE, FORGE_GLOW),
    "uplink_side": (UPLINK_SIDE, UPLINK_SIDE_GLOW),
    "uplink_top": (UPLINK_TOP, UPLINK_TOP_GLOW),
    "breach_stabilizer_side": (BREACH_SIDE, BREACH_SIDE_GLOW),
    "breach_stabilizer_top": (BREACH_TOP, BREACH_TOP_GLOW),
    "eternium_generator_side": (GENERATOR_SIDE, GENERATOR_SIDE_GLOW),
    "eternium_generator_top": (GENERATOR_TOP, GENERATOR_TOP_GLOW),
    "meridian_engine_side": (ENGINE_SIDE, ENGINE_SIDE_GLOW),
    "meridian_engine_top": (ENGINE_TOP, ENGINE_TOP_GLOW),
}

def lit(name):
    """A block's face as it looks on a whole Forge: the plate with its glow over it."""
    base, light = BLOCKS[name]
    img = sprite(base); img.alpha_composite(sprite(light)); return img

def draw(root):
    """Writes every texture under root (the mod's assets/eternalblade/textures)."""
    for name, (base, light) in BLOCKS.items():
        for suffix, rows in (("", base), ("_glow", light)):
            full = os.path.join(root, "block", name + suffix + ".png")
            os.makedirs(os.path.dirname(full), exist_ok=True)
            sprite(rows).save(full)

# --- The 3D preview

GLOWS = {PALETTE[c] for c in "PYEvVuUrRX"}

def project(view, k):
    c, s = math.cos(math.pi / 6) * k, math.sin(math.pi / 6) * k
    if view == "left":   # from the front and left
        return lambda x, y, z: ((x - z) * c, -(x + z) * s - y * k)
    return lambda x, y, z: ((x + z) * c, -((3 - x) + z) * s - y * k)

def faces(view, x, y, z):
    out = [("top", (x, y + 1, z + 1), (1, 0, 0), (0, 0, -1), 1.0), ("front", (x, y + 1, z), (1, 0, 0), (0, -1, 0), 0.8)]
    if view == "left": out.append(("left", (x, y + 1, z + 1), (0, 0, -1), (0, -1, 0), 0.62))
    else: out.append(("right", (x + 1, y + 1, z), (0, 0, 1), (0, -1, 0), 0.62))
    return out

def paint_face(d, proj, origin, u, v, tex, light, off):
    n = tex.width; px = tex.load()
    for j in range(n):
        for i in range(n):
            col = px[i, j]
            if col[3] == 0: continue
            if col[:3] not in GLOWS: col = tuple(int(ch * light) for ch in col[:3])
            pts = []
            for a, b in ((i, j), (i + 1, j), (i + 1, j + 1), (i, j + 1)):
                p = [origin[t] + u[t] * a / n + v[t] * b / n for t in range(3)]
                sx, sy = proj(*p); pts.append((sx + off[0], sy + off[1]))
            d.polygon(pts, fill=col[:3] + (255,))

def render(view, blocks, k):
    proj = project(view, k)
    pts = [proj(x + dx, y + dy, z + dz) for (x, y, z) in blocks for dx in (0, 1) for dy in (0, 1) for dz in (0, 1)]
    minx, miny = min(p[0] for p in pts), min(p[1] for p in pts)
    maxx, maxy = max(p[0] for p in pts), max(p[1] for p in pts)
    img = Image.new("RGBA", (int(maxx - minx + 8), int(maxy - miny + 8)), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    for (x, y, z) in blocks:
        for name, origin, u, v, light in faces(view, x, y, z):
            n = {"top": (x, y + 1, z), "front": (x, y, z - 1), "left": (x - 1, y, z), "right": (x + 1, y, z)}[name]
            if n in blocks: continue
            paint_face(d, proj, origin, u, v, blocks[(x, y, z)].get(name, blocks[(x, y, z)]["side"]), light, (-minx + 4, -miny + 4))
    return img

RELICS = ["tidewalkers_astrolabe", "purity_censer", "last_breath_locket", "ember_core", "skyward_gyroscope",
          "leadheart_filter", "stormeye_anchor", "dynamo_heart", "lumen_lens"]

def preview(tex_root, out):
    big = lambda name: lit(name).resize((32, 32), Image.NEAREST)
    blocks = {(x, y, z): {"side": big("forge_casing")} for x in range(3) for y in range(3) for z in range(3)}
    for n, relic in enumerate(RELICS):
        m = big("relic_mount")
        m.alpha_composite(Image.open(os.path.join(tex_root, "item", relic + ".png")).convert("RGBA").crop((0, 0, 16, 16)), (8, 8))
        blocks[(n % 3, 2 - n // 3, 0)]["front"] = m
    blocks[(0, 1, 1)]["left"] = big("forge_power_port")
    blocks[(1, 2, 1)]["top"] = big("forge_interface")
    blocks[(2, 1, 2)]["right"] = big("eternal_forge")
    a, b = render("left", blocks, 84), render("right", blocks, 84)
    sheet = Image.new("RGBA", (a.width + b.width + 120, max(a.height, b.height) + 60), (28, 28, 40, 255))
    sheet.alpha_composite(a, (40, 30)); sheet.alpha_composite(b, (80 + a.width, 30))
    sheet.save(out)

if __name__ == "__main__":
    preview(sys.argv[1], sys.argv[2])
