"""The drawing in chapter 8's Antimatter quest: Mekanism's Supercritical Phase Shifter a layer at a time, from the bottom.

The shape is Mekanism's own (SPSValidator): in a 7 by 7 by 7 space every face is a rounded square, a 5 by 5 of open spots
(glass, SPS Ports or casing) in a ring of SPS Casing with its corners cut off. The inside is empty, but for Supercharged
Coils, and each coil must sit right behind a port: that port is where the power goes in. Glass is either kind: the SPS
isn't a reactor, so Structural Glass joins it as well as Reactor Glass. The drawing follows John's build: the power port
in the middle of the front face with the coil behind it, the polonium port low in the front's corner, the output port on
the same bottom row with a block between them (so their tubes don't join), and glass everywhere else that's open:
60 casings, 123 glass, 3 ports.

Every block is drawn here at 16 by 16 and scaled up, in plain colours (nothing is copied from the game or the mods).
Writes mod/src/main/resources/assets/eternalblade/textures/quests/sps_layers.png:

    python3 -I tools/gen/sps_art.py .
"""
import os, sys
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from farm_art import BG, INK, DIM, block, font
from fusion_art import glass, inside, outside

N = 7
SCALE = 2
T = 16 * SCALE
GRID = [[0, 0, 1, 1, 1, 0, 0],            # SPSValidator.ALLOWED_GRID: 0 not part, 1 casing, 2 open spot
        [0, 1, 2, 2, 2, 1, 0],
        [1, 2, 2, 2, 2, 2, 1],
        [1, 2, 2, 2, 2, 2, 1],
        [1, 2, 2, 2, 2, 2, 1],
        [0, 1, 2, 2, 2, 1, 0],
        [0, 0, 1, 1, 1, 0, 0]]


def layer(y):
    """Layer y (0 at the bottom) as rows of letters, z from back (0) to front (6): F casing, G open spot, . outside,
    _ the empty inside."""
    rows = []
    for z in range(N):
        row = ""
        for x in range(N):
            if y in (0, N - 1):
                v = GRID[x][z]
            elif x in (0, N - 1):
                v = GRID[z][y]
            elif z in (0, N - 1):
                v = GRID[x][y]
            else:
                row += "_"
                continue
            row += ".FG"[v]
        rows.append(row)
    return rows


# (layer, x, z), z 6 being the front. The power port in the very middle of the front face, the coil behind it inside;
# the polonium port at the front's lowest open spot on the left, and the output port two along, both near the ground.
PARTS = {(3, 3, 6): "P", (3, 3, 5): "C", (1, 2, 6): "I", (1, 4, 6): "O"}


def small(paint):
    """A block drawn at 16 by 16, scaled to this drawing's tile size."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint(ImageDraw.Draw(img))
    return img.resize((T, T), Image.NEAREST)


def casing(d):
    d.rectangle((0, 0, 15, 15), fill=(26, 24, 34))
    d.rectangle((1, 1, 14, 14), fill=(74, 70, 92))
    d.rectangle((3, 3, 12, 12), fill=(56, 52, 72))
    d.line((1, 1, 14, 1), fill=(104, 98, 128))
    d.line((1, 1, 1, 14), fill=(104, 98, 128))
    d.line((5, 8, 10, 8), fill=(150, 100, 220))
    d.line((8, 5, 8, 10), fill=(150, 100, 220))


def port(accent):
    def paint(d):
        casing(d)
        d.rectangle((4, 4, 11, 11), fill=(40, 38, 50))
        d.ellipse((5, 5, 10, 10), fill=(22, 20, 28), outline=accent)
        d.point((7, 7), fill=accent)
    return paint


def coil(d):
    d.rectangle((0, 0, 15, 15), fill=(30, 30, 38))
    d.rectangle((3, 2, 12, 13), fill=(90, 58, 30))
    for y in range(3, 13, 2):
        d.line((3, y, 12, y), fill=(214, 140, 60))
    d.rectangle((6, 0, 9, 2), fill=(150, 150, 160))          # where it meets the port, at the front


def main(root):
    tiles = {"F": small(casing), "G": small(glass), "P": small(port((90, 200, 240))), "O": small(port((240, 150, 60))),
             "I": small(port((130, 220, 110))),
             "C": small(coil), "_": small(inside), ".": small(outside)}
    title, label, text = font(32, True), font(26), font(24)
    W, H = 1320, 740
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.text((40, 22), "The SPS, layer by layer from the bottom", font=title, fill=INK)
    d.text((40, 64), "The bottom row of each layer is the front.", font=text, fill=DIM)

    gap = 46
    top = 108
    places = [(40 + i * (N * T + gap), top) for i in range(4)] + [(40 + i * (N * T + gap), top + N * T + 62) for i in range(3)]
    names = ["1: bottom", "2", "3", "4: middle", "5", "6", "7: top"]
    counts = {}
    for y, (ox, oy) in enumerate(places):
        for z, row in enumerate(layer(y)):
            for x, ch in enumerate(row):
                key = PARTS.get((y, x, z), ch)
                counts[key] = counts.get(key, 0) + 1
                img.paste(tiles[key], (ox + x * T, oy + z * T), tiles[key])
        d.rectangle((ox - 2, oy - 2, ox + N * T + 1, oy + N * T + 1), outline=DIM, width=2)
        d.text((ox, oy + N * T + 8), names[y], font=label, fill=INK)

    assert (counts["F"], counts["G"], counts["P"] + counts["I"] + counts["O"]) == (60, 123, 3), counts
    key = [("F", "SPS Casing (60)"), ("G", "Structural or Reactor Glass (123)"), ("P", "SPS Port, power in"),
           ("C", "Supercharged Coil, inside, behind it"), ("I", "SPS Port, polonium in"),
           ("O", "SPS Port, set to output"), ("_", "Empty inside"), (".", "Not part of it")]
    kx, ky = places[3][0] - 30, places[4][1] - 4
    for i, (k, words) in enumerate(key):
        tile = tiles[k].resize((30, 30), Image.NEAREST)
        img.paste(tile, (kx, ky + i * 38), tile)
        d.text((kx + 40, ky + i * 38 + 2), words, font=text, fill=INK)

    out = os.path.join(root, "mod/src/main/resources/assets/eternalblade/textures/quests/sps_layers.png")
    img.save(out, optimize=True)
    print(out, img.size, counts)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
