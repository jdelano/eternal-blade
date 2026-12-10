"""The Eternal Armor and the Eternal Blade, drawn pixel by pixel after John's concept sheet: dark charcoal plate under
silver, a great helm with violet eyes, sky-blue pauldrons and thigh plates, copper trim, a violet gem in a copper frame
on the chest; and a long silver-blue blade with a dark fuller, a copper crossguard and pommel set with violet gems.

Each texture is a grid of characters, one a pixel, in the palette below ('.' is clear), so it can be edited by hand.
gen_textures.py calls draw(); run this on its own (python3 -I eternium_art.py <out dir>) for a large preview.
"""
import os, sys
from PIL import Image

# The concept sheet's swatches, with a shade or highlight beside some of them.
PALETTE = {
    "k": (22, 20, 32),     # outline
    "D": (43, 43, 60),     # charcoal
    "d": (61, 61, 85),     # dark slate
    "s": (89, 92, 115),    # slate
    "g": (159, 161, 179),  # steel
    "G": (197, 200, 214),  # silver
    "W": (230, 233, 241),  # highlight
    "b": (84, 124, 170),   # blue, shaded
    "B": (121, 168, 216),  # sky blue
    "L": (172, 206, 236),  # blue, lit
    "c": (150, 88, 64),    # copper, shaded
    "C": (217, 131, 79),   # copper
    "O": (242, 174, 120),  # copper, lit
    "v": (98, 34, 170),    # violet, deep
    "V": (155, 62, 240),   # violet
    "P": (214, 165, 255),  # violet glow
}

def paint(img, x0, y0, rows, mirror=False):
    px = img.load()
    for y, row in enumerate(rows):
        if mirror: row = row[::-1]
        for x, ch in enumerate(row):
            if ch != ".": px[x0 + x, y0 + y] = PALETTE[ch] + (255,)

def sprite(rows):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), rows
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); paint(img, 0, 0, rows); return img

# --- Inventory sprites

CROWN = [  # the great helm, face on
    "................",
    "................",
    ".....kkkkkk.....",
    "...kkgGWWGgkk...",
    "..kdgGGWWGGgsk..",
    "..kdgGGWWGGgsk..",
    ".kdsgGGWWGGgsdk.",
    ".kCskkkGGkkksCk.",
    ".kdkPVVgGVVPkdk.",
    ".kCskkkggkkksCk.",
    ".kdsgGGkkGGgsdk.",
    ".kdsgGgkkgGgsdk.",
    ".kCsggskksggsCk.",
    "..kdssskksssdk..",
    "...kkkkkkkkkk...",
    "................",
]
CHESTPLATE = [
    "................",
    ".kkkk......kkkk.",
    "kLLBBkkkkkkBBLLk",
    "kLBBbkGWWGkbBBLk",
    "kBBbCdgGGgdCbBBk",
    "kCCCkDgGGgDkCCCk",
    ".kkkDGgCCgGDkkk.",
    "...kDGCVPCGDk...",
    "...kDgCvVCgDk...",
    "...kDdgCCgdDk...",
    "...kDdgGGgdDk...",
    "...kDsdggdsDk...",
    "...kcCCOOCCck...",
    "...kDdcCCcdDk...",
    "...kkkkkkkkkk...",
    "................",
]
LEGGINGS = [
    "................",
    "..kkkkkkkkkkkk..",
    "..kcCCCOOCCCck..",
    "..kDdgGBBGgdDk..",
    "..kVBBDkkDBBVk..",
    "..kVLBdkkdBLVk..",
    "..kVLBdkkdBLVk..",
    "..kvbbdkkdbbvk..",
    "..kgGGgkkgGGgk..",
    "..kGWGgkkgGWGk..",
    "..kDddDkkDddDk..",
    "..kDsdDkkDdsDk..",
    "..kDdsDkkDsdDk..",
    "..kDDDDkkDDDDk..",
    "..kkkkkkkkkkkk..",
    "................",
]
BOOTS = [
    "................",
    "................",
    "................",
    ".kkkkk....kkkkk.",
    ".kGWGk....kGWGk.",
    ".kBLBk....kBLBk.",
    ".kBLBk....kBLBk.",
    ".kBBbk....kbBBk.",
    ".kbBbk....kbBbk.",
    ".kCOCk....kCOCk.",
    "kkDddk....kddDkk",
    "kGgdDk....kDdgGk",
    "kWGgsk....ksgGWk",
    "kkkkkk....kkkkkk",
    "................",
    "................",
]
# The Blade, grip at the bottom left as Minecraft holds it: a long blade, its edges lit, a dark fuller down its
# middle; a copper crossguard with a violet gem; a dark wrapped grip; a copper pommel with a gem of its own.
BLADE = [
    "..............kG",
    "............kkGk",
    "...........kWGgk",
    "..........kWGgk.",
    ".........kWgsLk.",
    "..k.....kWgsLk..",
    ".kck...kWgsLk...",
    ".kcCk.kWgsLk....",
    "..kCOkWgsLk.....",
    "...kCCgsLk......",
    "....kVPkk.......",
    "...ksDCOk.......",
    "..ksDkkCck......",
    ".kODk..kck......",
    "kCVCk...k.......",
    ".kck............",
]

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
    paint(img, *HEAD["front"], ["gGGWWGGg", "sGGWWGGs", "sgGWWGgs", "kPVGGVPk", "kkkggkkk", "sGgkkgGs", "sggkkggs", "dsskkssd"])
    side = ["dsggGGGg", "dsggGGGs", "dCsggGgs", "dCssgkkk", "dCssggkk", "dssggGgs", "dsggggss", "Ddssssd"+"d"]
    paint(img, *HEAD["right"], side)                 # the front is at its right edge
    paint(img, *HEAD["left"], side, mirror=True)     # and at this one's left
    paint(img, *HEAD["back"], ["sgGGGGgs", "dsgGGgsd", "dsggggsd", "DdCCCCdD", "DdssssdD", "DdsddsdD", "DDddddDD", "DDDddDDD"])

    paint(img, *BODY["top"], ["gGGddGGg", "gGdDDdGg", "gGdDDdGg", "gGGddGGg"])
    paint(img, *BODY["bottom"], ["DDDDDDDD"] * 4)
    paint(img, *BODY["front"], ["dGGWWGGd", "DGgCCgGD", "DgCVPCgD", "DdCvVCdD", "DdgCCgdD", "DDgGGgDD", "DDdGGdDD",
                                "DsdggdsD", "DgsddsgD", "DsddddsD", "cCCOOCCc", "DdcCCcdD"])
    paint(img, *BODY["back"], ["dgGGGGgd", "DgGggGgD", "DdgGGgdD", "DdggggdD", "DdsggsdD", "DDdssdDD", "DDdssdDD",
                               "DddddddD", "DdsddsdD", "DddddddD", "cCCCCCCc", "DddddddD"])
    flank = ["sgGG", "dsgG", "Ddsg", "Ddss", "Ddds", "Dddd", "DDdd", "DDdd", "Ddds", "Ddss", "cCCC", "Dddd"]
    paint(img, *BODY["right"], flank)
    paint(img, *BODY["left"], flank, mirror=True)

    # The arms: a sky-blue pauldron trimmed in copper, a silver band, the dark arm, a silver vambrace with a copper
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
    # The waist: below the chestplate's belt, a copper belt and a blue tasset between the legs.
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

def draw(root):
    """Writes every texture under root (the mod's assets/eternalblade/textures)."""
    def save(img, path):
        full = os.path.join(root, path + ".png"); os.makedirs(os.path.dirname(full), exist_ok=True); img.save(full)
    for name, rows in [("eternal_crown", CROWN), ("eternal_chestplate", CHESTPLATE), ("eternal_leggings", LEGGINGS),
                       ("eternal_boots", BOOTS), ("eternal_blade", BLADE)]:
        save(sprite(rows), "item/" + name)
    save(worn(), "entity/equipment/humanoid/eternium")
    save(worn_leggings(), "entity/equipment/humanoid_leggings/eternium")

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

if __name__ == "__main__":
    os.makedirs(sys.argv[1], exist_ok=True)
    draw(sys.argv[1]); preview(os.path.join(sys.argv[1], "preview.png"))
