"""The drawing in chapter 8's Fusion quest: Mekanism's fusion reactor a layer at a time, from the bottom.

The shape is Mekanism Generators' own (FusionReactorValidator): in a 5 by 5 by 5 space, every face is a diamond, a plus of
five spots (glass, ports, the controller, the Laser Focus Matrix) inside a ring of eight frames, with the corners left
out, and the inside is empty. Layer by layer that is the diamond at the bottom and top, a ring with the middle of each side
open on layers 2 and 4, and three open spots on each side of the middle layer between frames at its corners. The
controller goes in the middle of the top; the ports and the Laser Focus Matrix are shown in the middle layer's front, one
of many places they can go.

Every block is drawn here at 16 by 16 and scaled up, in plain colours (nothing is copied from the game or the mods).
Writes mod/src/main/resources/assets/eternalblade/textures/quests/fusion_layers.png:

    python3 -I tools/gen/fusion_art.py .
"""
import os, sys
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from farm_art import BG, INK, DIM, T, block, font, specks

N = 5
GRID = [[0, 0, 1, 0, 0],                  # FusionReactorValidator.ALLOWED_GRID: 0 not part, 1 frame, 2 open spot
        [0, 1, 2, 1, 0],
        [1, 2, 2, 2, 1],
        [0, 1, 2, 1, 0],
        [0, 0, 1, 0, 0]]


def layer(y):
    """Layer y (0 at the bottom) as rows of letters, z from back (0) to front (4): F frame, G open spot, . outside,
    _ the empty inside."""
    rows = []
    for z in range(N):
        row = ""
        for x in range(N):
            if y in (0, N - 1):
                v = GRID[x][z]
            elif x in (0, N - 1) or z in (0, N - 1):
                v = GRID[z][y] if x in (0, N - 1) else GRID[x][y]
            else:
                row += "_"
                continue
            row += ".FG"[v]
        rows.append(row)
    return rows


# The parts in the open spots: the controller in the middle of the top, and in the middle layer's front row, a port
# either side of the Laser Focus Matrix. Every other open spot is Reactor Glass.
PARTS = {(4, 2, 2): "C", (2, 1, 4): "P", (2, 2, 4): "L", (2, 3, 4): "P"}


def frame(d):
    d.rectangle((0, 0, 15, 15), fill=(34, 30, 30))
    d.rectangle((1, 1, 14, 14), fill=(96, 84, 76))
    d.rectangle((3, 3, 12, 12), fill=(70, 60, 56))
    d.line((1, 1, 14, 1), fill=(128, 114, 104))
    d.line((1, 1, 1, 14), fill=(128, 114, 104))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point((x, y), fill=(150, 136, 120))


def glass(d):
    d.rectangle((0, 0, 15, 15), fill=(60, 70, 78))
    d.rectangle((1, 1, 14, 14), fill=(150, 184, 196))
    d.rectangle((2, 2, 13, 13), fill=(176, 208, 218))
    d.line((4, 11, 11, 4), fill=(232, 244, 248))
    d.line((6, 12, 12, 6), fill=(214, 232, 238))


def controller(d):
    frame(d)
    d.rectangle((4, 4, 11, 11), fill=(40, 24, 16))
    for x in (5, 7, 9):
        d.rectangle((x, 5, x, 10), fill=(250, 150, 50))
        d.point((x, 6), fill=(255, 220, 140))


def port(d):
    frame(d)
    d.rectangle((4, 4, 11, 11), fill=(46, 50, 58))
    d.rectangle((6, 6, 9, 9), fill=(24, 26, 32))
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):
        d.point((x, y), fill=(90, 170, 230))


def matrix(d):
    glass(d)
    d.rectangle((5, 5, 10, 10), fill=(150, 20, 20))
    d.rectangle((6, 6, 9, 9), fill=(220, 50, 40))
    d.point((7, 7), fill=(255, 170, 150))


def inside(d):
    d.rectangle((0, 0, 15, 15), fill=(30, 30, 38))
    d.rectangle((0, 0, 15, 15), outline=(44, 44, 54))


def outside(d):
    d.rectangle((0, 0, 15, 15), fill=(40, 46, 40))
    for i in range(0, 16, 4):
        d.point((i, i), fill=(54, 62, 54))
        d.point((15 - i, i), fill=(54, 62, 54))


def main(root):
    tiles = {k: block(f) for k, f in {"F": frame, "G": glass, "C": controller, "P": port, "L": matrix,
                                       "_": inside, ".": outside}.items()}
    title, label, small = font(34, True), font(28), font(26)
    W, H = 1080, 760
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.text((40, 24), "Layer by layer, from the bottom", font=title, fill=INK)
    d.text((40, 70), "The bottom row of each layer is the front.", font=small, fill=DIM)

    names = ["1: bottom", "2", "3: middle", "4", "5: top"]
    gap = 70
    places = [(40 + i * (N * T + gap), 120) for i in range(3)] + [(40 + i * (N * T + gap), 120 + N * T + 70) for i in range(2)]
    for y, (ox, oy) in enumerate(places):
        for z, row in enumerate(layer(y)):
            for x, ch in enumerate(row):
                key = PARTS.get((y, x, z), ch)
                img.paste(tiles[key], (ox + x * T, oy + z * T), tiles[key])
        d.rectangle((ox - 2, oy - 2, ox + N * T + 1, oy + N * T + 1), outline=DIM, width=2)
        d.text((ox, oy + N * T + 10), names[y], font=label, fill=INK)

    key = [("F", "Fusion Reactor Frame (36)"), ("G", "Reactor Glass (26)"), ("C", "Reactor Controller"),
           ("P", "Reactor Port (2)"), ("L", "Laser Focus Matrix"), ("_", "Empty inside"), (".", "Not part of it")]
    kx, ky = places[1][0] + N * T + gap, places[3][1] - 6
    for i, (k, text) in enumerate(key):
        tile = tiles[k].resize((36, 36), Image.NEAREST)
        img.paste(tile, (kx, ky + i * 44), tile)
        d.text((kx + 48, ky + i * 44 + 4), text, font=small, fill=INK)

    out = os.path.join(root, "mod/src/main/resources/assets/eternalblade/textures/quests/fusion_layers.png")
    img.save(out, optimize=True)
    counts = {}
    for y in range(N):
        for z, row in enumerate(layer(y)):
            for x, ch in enumerate(row):
                k = PARTS.get((y, x, z), ch)
                counts[k] = counts.get(k, 0) + 1
    print(out, img.size, counts)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
