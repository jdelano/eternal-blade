"""The drawing in chapter 8's Induction Matrix quest: Mekanism's battery a layer at a time, from the bottom.

The shape is Mekanism's own (MatrixValidator, a CuboidStructureValidator): a box from 3 to 18 blocks on a side, not
necessarily a cube. Its twelve edges are Induction Casing; everywhere else on its faces takes casing, Induction Ports or
glass (Structural or Reactor Glass: a matrix isn't a reactor); inside go only Induction Cells and Providers, in any
order, and gaps are fine. The drawing is a 4 by 4 by 4 one, the smallest with room for a useful mix: three Providers,
what the quest's reward makes, and five Cells. A port for power in on the left, one for power out on the right.

Every block is drawn here at 16 by 16 and scaled up, in plain colors (nothing is copied from the game or the mods).
Writes mod/src/main/resources/assets/eternalblade/textures/quests/matrix_layers.png:

    python3 -I tools/gen/matrix_art.py .
"""
import os, sys
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from farm_art import BG, INK, DIM, font
from fusion_art import glass

N = 4
SCALE = 4
T = 16 * SCALE

# (layer, x, z), z 3 being the front.
PORTS = {(1, 0, 2): "I", (1, 3, 2): "O"}
PROVIDERS = {(1, 1, 1), (1, 2, 2), (2, 2, 1)}


def at(y, x, z):
    """What goes in layer y (0 at the bottom): F casing, G glass, I and O ports, P provider, C cell."""
    if (y, x, z) in PORTS:
        return PORTS[y, x, z]
    ends = sum(v in (0, N - 1) for v in (x, y, z))
    return "F" if ends >= 2 else "G" if ends else "P" if (y, x, z) in PROVIDERS else "C"


def small(paint):
    """A block drawn at 16 by 16, scaled to this drawing's tile size."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint(ImageDraw.Draw(img))
    return img.resize((T, T), Image.NEAREST)


def casing(d):
    d.rectangle((0, 0, 15, 15), fill=(70, 72, 78))
    d.rectangle((1, 1, 14, 14), fill=(150, 152, 158))
    d.rectangle((3, 3, 12, 12), fill=(126, 128, 136))
    d.line((1, 1, 14, 1), fill=(188, 190, 196))
    d.line((1, 1, 1, 14), fill=(188, 190, 196))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((x, y), fill=(78, 80, 88))


def port(accent):
    def paint(d):
        casing(d)
        d.rectangle((4, 4, 11, 11), fill=(34, 36, 44))
        d.rectangle((5, 5, 10, 10), outline=accent)
        d.rectangle((7, 7, 8, 8), fill=accent)
    return paint


def cell(d):
    """A battery: bars of charge."""
    d.rectangle((0, 0, 15, 15), fill=(24, 30, 30))
    d.rectangle((2, 2, 13, 13), fill=(44, 54, 54))
    for y in (3, 6, 9, 12):
        d.rectangle((4, y, 11, y + 1), fill=(70, 214, 130))


def provider(d):
    """A gate for the power: an arrow in and an arrow out."""
    d.rectangle((0, 0, 15, 15), fill=(26, 24, 38))
    d.rectangle((2, 2, 13, 13), fill=(52, 46, 76))
    for x, tip in ((5, 1), (10, -1)):
        d.line((x, 4, x, 11), fill=(196, 140, 255))
        y = 4 if tip > 0 else 11
        d.line((x - 1, y + tip, x + 1, y + tip), fill=(196, 140, 255))
        d.line((x - 2, y + 2 * tip, x + 2, y + 2 * tip), fill=(196, 140, 255))


def main(root):
    tiles = {"F": small(casing), "G": small(glass), "I": small(port((90, 200, 240))), "O": small(port((240, 150, 60))),
             "C": small(cell), "P": small(provider)}
    title, label, text = font(32, True), font(26), font(24)
    W, H = 1320, 560
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.text((40, 22), "A small Induction Matrix, layer by layer from the bottom", font=title, fill=INK)
    d.text((40, 64), "The bottom row of each layer is the front. Any box from 3 to 18 blocks on a side works the same way.", font=text, fill=DIM)

    gap = (W - 80 - 4 * N * T) // 3
    names = ["1: bottom", "2", "3", "4: top"]
    counts = {}
    for y in range(N):
        ox, oy = 40 + y * (N * T + gap), 108
        for z in range(N):
            for x in range(N):
                key = at(y, x, z)
                counts[key] = counts.get(key, 0) + 1
                img.paste(tiles[key], (ox + x * T, oy + z * T), tiles[key])
        d.rectangle((ox - 2, oy - 2, ox + N * T + 1, oy + N * T + 1), outline=DIM, width=2)
        d.text((ox, oy + N * T + 8), names[y], font=label, fill=INK)

    assert counts == {"F": 32, "G": 22, "I": 1, "O": 1, "P": 3, "C": 5}, counts
    key = [("F", "Induction Casing (32)"), ("I", "Induction Port, power in"), ("P", "Induction Provider: speed (3)"),
           ("G", "Structural or Reactor Glass (22)"), ("O", "Induction Port, set to output"), ("C", "Induction Cell: storage (5)")]
    for i, (k, words) in enumerate(key):
        kx, ky = (40, 486, 906)[i % 3], 440 + (i // 3) * 48
        tile = tiles[k].resize((32, 32), Image.NEAREST)
        img.paste(tile, (kx, ky), tile)
        d.text((kx + 42, ky + 2), words, font=text, fill=INK)

    out = os.path.join(root, "mod/src/main/resources/assets/eternalblade/textures/quests/matrix_layers.png")
    img.save(out, optimize=True)
    print(out, img.size, counts)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
