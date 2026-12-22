"""The picture in chapter 5's "An Accelerated Farm" quest: John's 9 by 9 essence farm, drawn from above and from the side.

A Harvester Pylon stands in water in the middle of a 9 by 9 square, with a chest on top. Around it, a checkerboard:
forty Growth Accelerators, each on a Mekanism cable sunk into the ground, between forty crops on farmland. Under the
square, a cave three blocks tall, with a layer of cable along its ceiling joining every cable above to the power.

Every block is drawn here at 16 by 16 and scaled up, in plain colours (nothing is copied from the game or the mods).
Writes mod/src/main/resources/assets/eternalblade/textures/quests/accelerated_farm.png:

    python3 -I tools/gen/farm_art.py .
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont

SCALE = 3                      # a 16-pixel block drawn 48 pixels wide
T = 16 * SCALE
N = 9                          # the farm is N by N, the pylon in the middle

BG = (24, 26, 34)
INK = (236, 232, 220)
DIM = (170, 170, 180)
SKY = (78, 104, 140)
CAVE = (30, 30, 38)
FONTS = "/usr/share/fonts/truetype/dejavu"


def font(size, bold=False):
    name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"
    try:
        return ImageFont.truetype(os.path.join(FONTS, name), size)
    except OSError:
        return ImageFont.load_default(size)


def block(paint):
    """A 16 by 16 block drawn by paint(d), scaled up with hard edges."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint(ImageDraw.Draw(img))
    return img.resize((T, T), Image.NEAREST)


def specks(d, base, dark, light, seed):
    d.rectangle((0, 0, 15, 15), fill=base)
    for i in range(18):
        x, y = (seed * 7 + i * 5) % 16, (seed * 3 + i * 11) % 16
        d.point((x, y), fill=dark if i % 2 else light)


# From above ---------------------------------------------------------------------------------------------------------
def crop_top(d):
    d.rectangle((0, 0, 15, 15), fill=(96, 62, 36))
    for y in (1, 5, 9, 13):
        d.line((0, y, 15, y), fill=(70, 44, 24))
    leaves = (58, 150, 52)
    d.polygon([(8, 2), (10, 7), (8, 8), (6, 7)], fill=leaves)
    d.polygon([(2, 8), (7, 6), (8, 8), (7, 10)], fill=(80, 176, 66))
    d.polygon([(14, 8), (9, 6), (8, 8), (9, 10)], fill=(80, 176, 66))
    d.polygon([(8, 14), (6, 9), (8, 8), (10, 9)], fill=leaves)
    d.rectangle((7, 7, 8, 8), fill=(206, 224, 84))


def accelerator_top(d):
    d.rectangle((0, 0, 15, 15), fill=(40, 40, 48))
    d.rectangle((1, 1, 14, 14), fill=(156, 158, 168))
    d.rectangle((4, 4, 11, 11), fill=(52, 52, 64))
    d.rectangle((6, 6, 9, 9), fill=(160, 100, 232))
    d.point((7, 7), fill=(226, 190, 255))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point((x, y), fill=(96, 96, 106))


def chest_top(d):
    d.rectangle((0, 0, 15, 15), fill=(60, 38, 16))
    d.rectangle((1, 1, 14, 14), fill=(152, 102, 46))
    d.line((1, 5, 14, 5), fill=(112, 72, 30))
    d.rectangle((7, 13, 8, 15), fill=(206, 206, 212))


# From the side --------------------------------------------------------------------------------------------------------
def crop_side(d):
    d.rectangle((0, 0, 15, 15), fill=SKY)
    d.line((8, 15, 8, 5), fill=(52, 130, 46))
    d.polygon([(8, 12), (3, 9), (4, 11)], fill=(80, 176, 66))
    d.polygon([(8, 10), (13, 7), (12, 9)], fill=(80, 176, 66))
    d.polygon([(8, 7), (4, 4), (5, 6)], fill=(58, 150, 52))
    d.rectangle((7, 3, 9, 5), fill=(206, 224, 84))


def accelerator_side(d):
    d.rectangle((0, 0, 15, 15), fill=(40, 40, 48))
    d.rectangle((1, 1, 14, 14), fill=(156, 158, 168))
    d.rectangle((6, 3, 9, 12), fill=(160, 100, 232))
    d.line((7, 4, 7, 11), fill=(226, 190, 255))
    d.rectangle((4, 0, 11, 1), fill=(96, 96, 106))     # its power faces: top and bottom
    d.rectangle((4, 14, 11, 15), fill=(96, 96, 106))


def chest_side(d):
    d.rectangle((0, 0, 15, 15), fill=SKY)
    d.rectangle((1, 2, 14, 15), fill=(60, 38, 16))
    d.rectangle((2, 3, 13, 14), fill=(152, 102, 46))
    d.line((2, 7, 13, 7), fill=(100, 64, 26))
    d.rectangle((7, 6, 8, 9), fill=(206, 206, 212))


def farmland_side(d):
    specks(d, (122, 82, 50), (98, 64, 38), (140, 98, 62), 3)
    d.rectangle((0, 0, 15, 2), fill=(72, 46, 28))


def cable_vertical(d, back):
    d.rectangle((6, 0, 9, 15), fill=(150, 150, 160))
    d.line((6, 0, 6, 15), fill=(110, 110, 120))
    for y in (2, 7, 12):
        d.line((6, y, 9, y), fill=(190, 46, 40))


def hole_cable_side(d):
    d.rectangle((0, 0, 15, 15), fill=(60, 40, 24))     # the hole, dug into the dirt
    cable_vertical(d, None)


def pylon_side(d):
    d.rectangle((0, 0, 15, 15), fill=(40, 90, 200))    # it stands in water
    for x, y in ((1, 3), (12, 6), (2, 11), (13, 13)):
        d.line((x, y, x + 2, y), fill=(90, 140, 230))
    d.rectangle((3, 0, 12, 2), fill=(232, 226, 214))   # quartz on top
    d.rectangle((4, 3, 11, 11), fill=(210, 178, 62))   # hay inside
    for x in (4, 7, 10):
        d.line((x, 3, x, 11), fill=(120, 120, 128))    # iron bars round it
    d.rectangle((3, 12, 12, 15), fill=(34, 30, 36))    # blackstone below


def cable_row(up):
    def paint(d):
        d.rectangle((0, 0, 15, 15), fill=CAVE)
        d.rectangle((0, 0, 15, 15), outline=(44, 44, 54))
        d.rectangle((0, 6, 15, 9), fill=(150, 150, 160))
        d.line((0, 6, 15, 6), fill=(110, 110, 120))
        for x in (2, 7, 12):
            d.line((x, 6, x, 9), fill=(190, 46, 40))
        if up:
            d.rectangle((6, 0, 9, 6), fill=(150, 150, 160))
            d.line((6, 0, 6, 6), fill=(110, 110, 120))
    return paint


def cave(d):
    d.rectangle((0, 0, 15, 15), fill=CAVE)


def stone(d):
    specks(d, (108, 108, 114), (88, 88, 94), (128, 128, 134), 5)


def dirt(d):
    specks(d, (122, 82, 50), (98, 64, 38), (140, 98, 62), 9)


def grass(d):
    dirt(d)
    d.rectangle((0, 0, 15, 3), fill=(84, 150, 58))
    for x in range(0, 16, 3):
        d.point((x, 4), fill=(84, 150, 58))


def sky(d):
    d.rectangle((0, 0, 15, 15), fill=SKY)


def power(d):
    d.rectangle((0, 0, 15, 15), fill=(40, 40, 46))
    d.rectangle((2, 2, 13, 13), fill=(24, 24, 28))
    for y in (4, 7, 10):
        d.line((4, y, 11, y), fill=(70, 210, 130))
    d.rectangle((14, 6, 15, 9), fill=(150, 150, 160))  # its cable side


def main(root):
    tiles = {name: block(f) for name, f in {
        "crop": crop_top, "accelerator": accelerator_top, "chest": chest_top,
        "crop_side": crop_side, "accelerator_side": accelerator_side, "chest_side": chest_side,
        "farmland": farmland_side, "hole": hole_cable_side, "pylon": pylon_side,
        "row": cable_row(False), "row_up": cable_row(True), "cave": cave, "stone": stone,
        "dirt": dirt, "grass": grass, "sky": sky, "power": power}.items()}
    half = N // 2
    hole = lambda dx, dz: (dx + dz) % 2 == 0           # the checkerboard: the pylon's corners are holes

    W, H = 1180, 660
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    title, label, small = font(34, True), font(28), font(26)

    # From above: the 9 by 9 square.
    ox, oy = 40, 84
    d.text((ox, 30), "From above", font=title, fill=INK)
    for z in range(N):
        for x in range(N):
            dx, dz = x - half, z - half
            name = "chest" if dx == dz == 0 else "accelerator" if hole(dx, dz) else "crop"
            img.paste(tiles[name], (ox + x * T, oy + z * T), tiles[name])
    d.rectangle((ox - 2, oy - 2, ox + N * T + 1, oy + N * T + 1), outline=DIM, width=2)
    y = oy + half * T                                   # the row the side view cuts through
    d.rectangle((ox - 4, y - 4, ox + N * T + 3, y + T + 3), outline=(250, 210, 90), width=3)

    # From the side, through that middle row: one column of ground either side, the power on the left.
    sx, sy = 540, 84
    d.text((sx, 30), "The yellow row, from the side", font=title, fill=INK)
    rows = ["crops", "farm", "cables", "cave", "", ""]
    for r in range(6):
        for c in range(N + 2):
            dx = c - 1 - half
            inside = -half <= dx <= half
            if r == 0:
                name = "sky" if not inside else "chest_side" if dx == 0 else "accelerator_side" if hole(dx, 0) else "crop_side"
            elif r == 1:
                name = "grass" if not inside else "pylon" if dx == 0 else "hole" if hole(dx, 0) else "farmland"
            elif r == 2:
                name = "power" if dx == -half - 1 else "dirt" if not inside else "row_up" if hole(dx, 0) else "row"
            elif r in (3, 4):
                name = "cave" if inside or dx == -half - 1 else "dirt"
            else:
                name = "stone"
            img.paste(tiles[name], (sx + c * T, sy + r * T), tiles[name])
    lx = sx + (N + 2) * T + 14
    for r, text in enumerate(rows):
        if text:
            d.text((lx, sy + r * T + (T - 28) // 2), text, font=label, fill=DIM)

    # What's what.
    key = [("crop", "Crop on farmland"), ("accelerator", "Growth Accelerator, on a cable"),
           ("row", "Mekanism cable"), ("power", "Power")]
    places = [(sx, sy + 6 * T + 28 + i * 54) for i in range(len(key))]
    key.append(("chest", "Chest on the pylon, in water"))
    places.append((ox, oy + N * T + 28))
    for (name, text), (x, y) in zip(key, places):
        tile = tiles[name].resize((40, 40), Image.NEAREST)
        img.paste(tile, (x, y), tile)
        d.text((x + 52, y + 6), text, font=small, fill=INK)

    out = os.path.join(root, "mod/src/main/resources/assets/eternalblade/textures/quests/accelerated_farm.png")
    img.save(out, optimize=True)
    print(out, img.size)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
