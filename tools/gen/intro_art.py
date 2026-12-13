"""The intro's title cards (client/IntroScreen), as the legend tells the story: textures/gui/intro/<n>.png.

Cards 1 to 9 are drawn here as pixel art, 320 x 180 (16:9), in flat bands of colour dithered into each other and
dark silhouettes against them, the way a shadow play would tell it: Halcyon at dusk, the Nine and their machine,
Entropy, the Fold, the Waygate, Halcyon's storms ever since, the Relics, the nine vaults, and the blade. The game
scales them up with sharp pixels. Card 10 is the pack's own art (config/fml/eternal-blade-loading.png), title and all,
scaled to 1280 x 720 and drawn smooth (its .mcmeta).

A painting can stand in for any card: save it as tools/gen/intro/<n>.png, .webp or .jpg (any size; 16:9 fits best,
or it's cropped to 16:9 from the middle) and run this again. It's scaled to 1280 x 720 and drawn smooth, like card 10, in place of
the drawing. The prompts the paintings were asked for are in tools/gen/intro/PROMPTS.md.

usage: python3 -I tools/gen/intro_art.py <pack dir>
"""
import json, math, os, random, sys
from PIL import Image

W, H = 320, 180
BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]

# The palette: the Meridian's gold, Entropy's violet, Ada's cyan, and this world's greens and blues.
NIGHT = (8, 7, 22)
DUSK = [(10, 9, 30), (22, 17, 52), (40, 28, 82), (72, 42, 110), (122, 66, 128), (186, 98, 120), (232, 150, 112)]
GOLD, GOLD_DIM, GOLD_PALE = (255, 204, 96), (214, 146, 56), (255, 236, 170)
VIOLET, VIOLET_DEEP, VIOLET_GLOW = (168, 84, 255), (92, 36, 160), (226, 160, 255)
CYAN = (96, 222, 232)
# The nine Relics' glows, in chapter order: astrolabe, censer, locket, ember core, gyroscope, filter, anchor, dynamo, lens.
RELIC_COLOURS = ((80, 170, 255), (220, 220, 235), (200, 210, 230), (255, 110, 60), GOLD, (140, 230, 140), VIOLET_GLOW,
                 (230, 150, 90), (255, 244, 210))
INK = (6, 5, 14)


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def dither(x, y, t):
    """True if a pixel whose blend toward the next colour is t (0 to 1) takes the next colour."""
    return t * 16 > BAYER[y % 4][x % 4] + 0.5


class Card:
    def __init__(self, seed):
        self.img = Image.new("RGB", (W, H), NIGHT)
        self.px = self.img.load()
        self.rand = random.Random(seed)

    def put(self, x, y, c):
        if 0 <= x < W and 0 <= y < H:
            self.px[int(x), int(y)] = c

    def get(self, x, y):
        return self.px[int(x), int(y)]

    def bands(self, colours, y0=0, y1=H, x0=0, x1=W):
        """A vertical run through colours, top to bottom, each dithered into the next."""
        n = len(colours) - 1
        for y in range(y0, y1):
            f = (y - y0) / max(1, y1 - y0 - 1) * n
            i = min(int(f), n - 1)
            for x in range(x0, x1):
                self.px[x, y] = colours[i + 1] if dither(x, y, f - i) else colours[i]

    def glow(self, cx, cy, r, colour, strength=1.0, squash=1.0):
        """Light around a point, fading out to r, in four dithered steps: it tints what's there."""
        for y in range(int(cy - r * squash) - 1, int(cy + r * squash) + 2):
            for x in range(int(cx - r) - 1, int(cx + r) + 2):
                if not (0 <= x < W and 0 <= y < H):
                    continue
                d = math.hypot(x - cx, (y - cy) / squash) / r
                if d >= 1:
                    continue
                a = (1 - d) ** 2 * strength
                step = min(4, int(a * 4))
                if dither(x, y, a * 4 - step) and step < 4:
                    step += 1
                if step:
                    self.px[x, y] = lerp(self.px[x, y], colour, step / 4 * 0.85)

    def stars(self, count, y1, colours=((200, 200, 230), (150, 150, 200), (255, 240, 200))):
        for _ in range(count):
            x, y = self.rand.randrange(W), self.rand.randrange(y1)
            self.put(x, y, self.rand.choice(colours))
            if self.rand.random() < 0.08:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    self.put(x + dx, y + dy, (120, 120, 170))

    def disc(self, cx, cy, r, colour, shade=None):
        for y in range(int(cy - r), int(cy + r) + 1):
            for x in range(int(cx - r), int(cx + r) + 1):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    c = colour
                    if shade and (x - cx) + (y - cy) > r * 0.6:
                        c = shade
                    self.put(x, y, c)

    def ridge(self, base, rough, colour, seed_scale=1.0, top=None):
        """A silhouette of hills, its height at each x a sum of waves; returns the heights."""
        phases = [self.rand.random() * 6.28 for _ in range(4)]
        heights = []
        for x in range(W):
            h = base
            for k, ph in enumerate(phases):
                h += math.sin(x * 0.012 * (k + 1) * seed_scale * (1.7 ** k) + ph) * rough / (k + 1)
            heights.append(int(h))
        for x, h in enumerate(heights):
            for y in range(max(0, h), H):
                self.px[x, y] = colour
            if top:
                self.put(x, h, top)
        return heights

    def rect(self, x0, y0, x1, y1, colour):
        for y in range(max(0, y0), min(H, y1 + 1)):
            for x in range(max(0, x0), min(W, x1 + 1)):
                self.px[x, y] = colour

    def island(self, cx, top, width, depth, colour, edge=None):
        """A floating island: a flat top, tapering to a ragged point below, roots hanging off."""
        half = width // 2
        for x in range(cx - half, cx + half + 1):
            t = abs(x - cx) / max(1, half)
            bottom = top + int(depth * (1 - t ** 1.6)) + self.rand.randint(-1, 1)
            ytop = top + (1 if t > 0.85 else 0)
            for y in range(ytop, bottom + 1):
                self.put(x, y, colour)
            if edge:
                self.put(x, ytop, edge)
        for _ in range(width // 6):
            x = cx + self.rand.randint(-half + 2, half - 2)
            y = top + int(depth * (1 - (abs(x - cx) / max(1, half)) ** 1.6))
            for k in range(self.rand.randint(2, 6)):
                self.put(x, y + k, colour)

    def tower(self, x, ground, height, width, colour, lit=GOLD, rand_windows=0.35, spire=True):
        self.rect(x - width // 2, ground - height, x + width // 2, ground, colour)
        if spire:
            for k in range(width // 2 + 3):
                self.rect(x - max(0, width // 2 - k // 2), ground - height - k, x + max(0, width // 2 - k // 2), ground - height - k, colour)
        for y in range(ground - height + 3, ground - 1, 3):
            for wx in range(x - width // 2 + 1, x + width // 2, 2):
                if self.rand.random() < rand_windows:
                    self.put(wx, y, lit)

    def figure(self, x, ground, colour=INK):
        """A walker, seven pixels tall."""
        for dx, dy in ((0, -7), (-1, -6), (0, -6), (1, -6), (-1, -5), (0, -5), (1, -5), (0, -4), (-1, -4), (1, -4),
                       (0, -3), (-1, -2), (1, -2), (-1, -1), (1, -1)):
            self.put(x + dx, ground + dy, colour)

    def bolt(self, x, y, y_end, colour=(246, 228, 255), halo=VIOLET, wobble=4):
        points = [(x, y)]
        while y < y_end:
            y += self.rand.randint(3, 7)
            x += self.rand.randint(-wobble, wobble)
            points.append((x, min(y, y_end)))
        for (ax, ay), (bx, by) in zip(points, points[1:]):
            steps = max(abs(bx - ax), abs(by - ay), 1)
            for s in range(steps + 1):
                px, py = ax + (bx - ax) * s / steps, ay + (by - ay) * s / steps
                for hx, hy in ((1, 0), (-1, 0)):
                    if 0 <= px + hx < W and 0 <= py < H and self.get(px + hx, py) != colour:
                        self.put(px + hx, py, lerp(self.get(px + hx, py), halo, 0.7))
                self.put(px, py, colour)
        return points

    def ellipse_ring(self, cx, cy, rx, ry, colour, gaps=0.0, thickness=1):
        for k in range(720):
            a = k / 720 * 6.283
            if gaps and math.sin(a * 7) > 1 - gaps * 2:
                continue
            for t in range(thickness):
                self.put(cx + math.cos(a) * (rx + t), cy + math.sin(a) * (ry + t * ry / rx), colour)

    def save(self, path):
        self.img.save(path)


def halcyon():
    """1. Halcyon at dusk: islands in a calm sky, and the Meridian's city of nine towers on its plateau."""
    c = Card(1)
    c.bands(DUSK, 0, 128)
    c.stars(70, 60)
    c.disc(262, 96, 7, (250, 232, 210), shade=(214, 190, 180))
    c.glow(262, 96, 26, (255, 214, 190), 0.5)
    for cx, top, w, d, col in ((40, 54, 34, 18, (58, 40, 92)), (118, 38, 22, 12, (52, 36, 86)), (204, 62, 28, 14, (66, 44, 100)),
                               (290, 44, 18, 10, (50, 34, 82))):
        c.island(cx, top, w, d, col, edge=(110, 76, 130))
    far = c.ridge(132, 6, (48, 32, 74), 1.3)
    near = c.ridge(146, 8, (24, 16, 42), 1.0)
    # The plateau and its nine towers
    c.rect(118, 122, 202, 150, (20, 14, 36))
    for x, h, w in ((128, 26, 5), (138, 34, 5), (148, 42, 5), (156, 30, 4), (162, 52, 7), (170, 30, 4), (178, 42, 5),
                    (188, 34, 5), (198, 26, 5)):
        c.tower(x, 122, h, w, (26, 18, 46))
    c.glow(162, 112, 46, GOLD, 0.35, squash=0.6)
    # The lake, mirroring the sky's warm band
    for y in range(150, H):
        for x in range(W):
            src = c.get(x, max(0, 300 - y - 30))
            c.put(x, y, lerp(src, (18, 16, 44), 0.55) if (x + y) % 3 else lerp(src, (18, 16, 44), 0.75))
    for x in range(150, 175):
        if x % 2:
            c.put(x, 152 + (x * 7) % 9, GOLD_DIM)
    return c


def the_nine():
    """2. The Nine and their machine: a spire with a golden heart, the clouds turning round it in order."""
    c = Card(2)
    c.bands([(12, 10, 34), (24, 20, 60), (44, 34, 90), (80, 56, 112), (138, 92, 120)], 0, 150)
    c.stars(50, 70)
    for k, (rx, ry, col) in enumerate(((150, 34, (60, 50, 104)), (118, 26, (74, 60, 120)), (88, 19, (92, 74, 134)), (60, 13, (110, 90, 146)))):
        c.ellipse_ring(160, 52, rx, ry, col, gaps=0.15, thickness=2)
    # The spire
    for y in range(40, 150):
        half = 3 + (y - 40) // 9
        c.rect(160 - half, y, 160 + half, y, (22, 16, 40))
    c.rect(157, 20, 163, 40, (22, 16, 40))
    c.disc(160, 52, 9, GOLD, shade=GOLD_DIM)
    c.glow(160, 52, 44, GOLD, 0.6)
    c.ellipse_ring(160, 52, 16, 5, GOLD_PALE)
    c.ellipse_ring(160, 52, 5, 15, GOLD_PALE, gaps=0.2)
    c.ridge(150, 4, (20, 14, 34), 0.8)
    c.rect(0, 156, W, H, (14, 10, 26))
    for x in (40, 70, 250, 280):
        c.tower(x, 156, 18 + (x % 13), 5, (18, 13, 30), rand_windows=0.25)
    # The Nine, at the foot of their machine
    c.rect(118, 154, 202, 156, (40, 30, 60))
    for k in range(9):
        c.figure(126 + k * 9, 153)
    c.glow(160, 150, 40, GOLD, 0.25, squash=0.4)
    return c


def entropy():
    """3. Entropy: the machine's heart gone violet, its storms turned to weapons, the towers coming apart."""
    c = Card(3)
    c.bands([(6, 4, 14), (20, 10, 36), (40, 16, 66), (70, 26, 104), (96, 40, 128)], 0, 150)
    for k in range(5):
        # The clouds, torn round into a spiral
        r0 = 30 + k * 26
        for s in range(400):
            a = s / 400 * 6.283 + k * 1.3
            r = r0 + s / 400 * 20
            x, y = 160 + math.cos(a) * r * 1.6, 52 + math.sin(a) * r * 0.45
            for dy in range(3):
                c.put(x, y + dy, lerp((50, 24, 80), (96, 52, 140), (k % 3) / 3))
    for y in range(40, 150):
        half = 3 + (y - 40) // 9
        c.rect(160 - half, y, 160 + half, y, (16, 8, 26))
    c.rect(157, 20, 163, 40, (16, 8, 26))
    c.disc(160, 52, 10, VIOLET, shade=VIOLET_DEEP)
    for dx, dy in ((-4, -3), (-2, -1), (0, 0), (2, 2), (3, 4), (-3, 3), (4, -4)):
        c.put(160 + dx, 52 + dy, VIOLET_GLOW)
    c.glow(160, 52, 52, VIOLET, 0.75)
    c.ellipse_ring(160, 52, 17, 5, VIOLET_GLOW, gaps=0.45)
    for x0, x1 in ((156, 96), (164, 230), (158, 40), (162, 282)):
        c.bolt(x0, 60, 150, wobble=5) if x1 is None else None
        pts = [(x0, 60)]
        x, y = x0, 60
        while y < 150:
            y += c.rand.randint(4, 8)
            x += (x1 - x0) / 12 + c.rand.randint(-4, 4)
            pts.append((x, min(y, 150)))
        for (ax, ay), (bx, by) in zip(pts, pts[1:]):
            steps = int(max(abs(bx - ax), abs(by - ay), 1))
            for s in range(steps + 1):
                px, py = ax + (bx - ax) * s / steps, ay + (by - ay) * s / steps
                c.put(px - 1, py, VIOLET)
                c.put(px + 1, py, VIOLET)
                c.put(px, py, (248, 232, 255))
        c.glow(pts[-1][0], 150, 14, VIOLET_GLOW, 0.8)
    c.ridge(150, 4, (14, 8, 22), 0.8)
    c.rect(0, 156, W, H, (10, 6, 18))
    # The towers, coming apart into squares that drift up
    for x, h in ((40, 26), (72, 34), (248, 30), (280, 24)):
        c.tower(x, 156, h, 5, (18, 10, 30), lit=VIOLET, rand_windows=0.2)
        for _ in range(26):
            fx = x + c.rand.randint(-8, 8)
            fy = 156 - h - c.rand.randint(0, 50)
            size = c.rand.choice((1, 1, 2))
            col = lerp((30, 18, 46), VIOLET, c.rand.random() * 0.8)
            c.rect(fx, fy, fx + size - 1, fy + size - 1, col)
        c.rect(x - 2, 156 - h - 4, x + 2, 156 - h + 2, (10, 6, 18))
    for _ in range(140):
        x, y = c.rand.randrange(W), c.rand.randrange(150)
        if c.get(x, y)[0] < 60:
            c.put(x, y, (70, 36, 100))
    return c


def the_fold():
    """4. The Fold: Entropy, a cube of unmade stone, shut inside a pocket of nothing behind the Nine's seal."""
    c = Card(4)
    c.img.paste(INK, (0, 0, W, H))
    for _ in range(90):
        x, y = c.rand.randrange(W), c.rand.randrange(H)
        c.put(x, y, (26, 20, 40))
    # The pocket: a dark violet sphere
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - 160, (y - 90) * 1.05) / 72
            if d < 1:
                t = d ** 1.5
                c.put(x, y, lerp((40, 22, 64), (14, 9, 24), t) if not dither(x, y, (t * 3) % 1) else lerp((40, 22, 64), (14, 9, 24), min(1, t + 0.15)))
    c.glow(160, 90, 80, VIOLET_DEEP, 0.5)
    # The cube, drawn as three faces of grey-violet stone with glowing cracks
    s = 22
    top = [(160, 90 - s - 10), (160 + s, 90 - s // 2 - 10), (160, 90 - 10), (160 - s, 90 - s // 2 - 10)]

    def poly(points, colour):
        xs, ys = [p[0] for p in points], [p[1] for p in points]
        for y in range(min(ys), max(ys) + 1):
            for x in range(min(xs), max(xs) + 1):
                inside = False
                j = len(points) - 1
                for i in range(len(points)):
                    (xi, yi), (xj, yj) = points[i], points[j]
                    if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                        inside = not inside
                    j = i
                if inside:
                    c.put(x, y, colour)

    poly(top, (96, 78, 120))
    poly([(160 - s, 90 - s // 2 - 10), (160, 90 - 10), (160, 90 + s - 10), (160 - s, 90 + s // 2 - 10)], (64, 50, 86))
    poly([(160, 90 - 10), (160 + s, 90 - s // 2 - 10), (160 + s, 90 + s // 2 - 10), (160, 90 + s - 10)], (44, 34, 62))
    for x0, y0, steps in ((146, 76, ((1, 1), (1, 0), (1, 1), (0, 1), (1, 1), (1, 0))), (166, 92, ((1, -1), (0, -1), (1, -1), (1, 0), (0, -1))),
                          (152, 64, ((1, 0), (1, 1), (1, 0), (1, 0), (1, -1)))):
        x, y = x0, y0
        for dx, dy in steps * 2:
            x, y = x + dx, y + dy
            c.put(x, y, VIOLET_GLOW)
    c.glow(160, 80, 30, VIOLET, 0.45)
    for k in range(30):
        a = k / 30 * 6.283
        x, y = 160 + math.cos(a) * 44, 82 + math.sin(a) * 12
        size = 2 if k % 3 == 0 else 1
        c.rect(int(x), int(y), int(x) + size - 1, int(y) + size - 1, lerp((80, 60, 110), VIOLET_GLOW, (math.sin(a) + 1) / 2))
    # The seal: a ring of the Nine's marks, gold and cyan, round the pocket
    for k in range(9):
        a = k / 9 * 6.283 - 1.57
        x, y = 160 + math.cos(a) * 80, 90 + math.sin(a) * 76
        c.glow(x, y, 9, GOLD if k % 2 else CYAN, 0.7)
        c.rect(int(x) - 1, int(y) - 2, int(x) + 1, int(y) + 2, GOLD_PALE if k % 2 else (200, 250, 255))
    c.ellipse_ring(160, 90, 80, 76, (70, 60, 40), gaps=0.3)
    return c


def the_waygate():
    """5. The Waygate: the Nine walking out of Halcyon's storm, through the arch, into this world's daylight."""
    c = Card(5)
    c.bands([(10, 6, 20), (28, 16, 46), (50, 26, 74), (64, 36, 88)], 0, 150)
    for _ in range(240):
        # Halcyon's rain
        x, y = c.rand.randrange(W), c.rand.randrange(150)
        for k in range(4):
            c.put(x - k // 2, y + k, (70, 54, 104))
    c.bolt(40, 0, 70, wobble=4)
    c.bolt(276, 0, 60, wobble=3)
    c.rect(0, 150, W, H, (16, 10, 26))
    # The arch's opening shows this world: blue sky, green hills, the sun
    ox0, ox1, oy0, oy1 = 196, 262, 64, 150
    world = Card(55)
    world.bands([(96, 150, 222), (132, 182, 236), (184, 214, 240), (220, 232, 236)], 0, 150)
    world.disc(244, 92, 8, (255, 244, 200))
    world.glow(244, 92, 22, (255, 250, 220), 0.6)
    world.ridge(124, 6, (98, 150, 90), 1.6)
    world.ridge(136, 5, (64, 120, 62), 1.2)
    for x in range(ox0, ox1 + 1):
        for y in range(oy0, oy1):
            r = (ox1 - ox0) / 2
            cx = (ox0 + ox1) / 2
            if y < oy0 + r and math.hypot(x - cx, y - (oy0 + r)) > r:
                continue
            c.put(x, y, world.get(x, y))
    # The arch's stone, blocky
    for x in range(ox0 - 8, ox1 + 9):
        for y in range(oy0 - 8, 151):
            r = (ox1 - ox0) / 2
            cx = (ox0 + ox1) / 2
            d = math.hypot(x - cx, y - (oy0 + r)) if y < oy0 + r else abs(x - cx)
            if r < d <= r + 8:
                block = ((x // 4) + (y // 4)) % 2
                c.put(x, y, (74, 66, 92) if block else (60, 54, 78))
    c.glow(229, 110, 60, (255, 240, 200), 0.45)
    # The Nine, walking toward the light, the last still in the storm
    for k, x in enumerate((210, 192, 176, 160, 146, 132, 118, 104, 90)):
        c.figure(x, 150, INK if x > 180 else (14, 10, 24))
    for x in range(ox0, ox1):
        c.put(x, 150, (150, 190, 120))
    return c


def halcyon_storms():
    """6. Halcyon ever since: the same city, its towers dark and empty, under a storm that never ends."""
    c = Card(16)
    c.bands([(8, 6, 18), (18, 14, 34), (32, 24, 54), (50, 36, 74), (66, 46, 90)], 0, 128)
    for cx, top, w, d, col in ((40, 60, 34, 18, (30, 24, 48)), (118, 46, 22, 12, (28, 22, 44)), (204, 68, 28, 14, (34, 26, 52)),
                               (290, 52, 18, 10, (26, 20, 42))):
        c.island(cx, top, w, d, col, edge=(56, 44, 74))
    c.ridge(132, 6, (26, 20, 40), 1.3)
    c.ridge(146, 8, (14, 10, 24), 1.0)
    # The plateau and its nine towers, broken and unlit
    c.rect(118, 122, 202, 150, (12, 9, 22))
    for x, h, w in ((128, 20, 5), (138, 34, 5), (148, 28, 5), (156, 30, 4), (162, 40, 7), (170, 18, 4), (178, 42, 5),
                    (188, 24, 5), (198, 26, 5)):
        c.tower(x, 122, h, w, (16, 12, 28), lit=(58, 50, 82), rand_windows=0.04, spire=h > 30)
    for x, y_end in ((86, 118), (232, 110)):
        c.bolt(x, 0, y_end)
        c.glow(x, 40, 40, VIOLET, 0.35)
    # The lake, dark and choppy
    for y in range(150, H):
        for x in range(W):
            c.put(x, y, (40, 34, 64) if (x * 3 + y * 5) % 11 == 0 else (14, 12, 28))
    # Rain, slanting across all of it
    for _ in range(900):
        x, y = c.rand.randrange(W + 40) - 20, c.rand.randrange(H)
        for k in range(4):
            if 0 <= x - k < W and 0 <= y + 2 * k < H:
                c.put(x - k, y + 2 * k, lerp(c.get(x - k, y + 2 * k), (130, 120, 160), 0.35))
    return c


def the_relics():
    """7. The Relics: nine devices laid out on a workbench in the Meridian's workshop, each with its own light."""
    c = Card(17)
    c.bands([(10, 8, 20), (20, 16, 36), (30, 22, 46)], 0, 118)
    # Plans pinned to the wall behind
    for x0, y0 in ((40, 30), (120, 22), (200, 30), (260, 40)):
        c.rect(x0, y0, x0 + 34, y0 + 26, (34, 44, 76))
        for y in range(y0 + 4, y0 + 24, 4):
            for x in range(x0 + 4, x0 + 30):
                if (x + y) % 3:
                    c.put(x, y, (70, 96, 150))
    c.glow(160, 40, 120, GOLD, 0.25, squash=0.5)
    # The bench
    c.rect(0, 118, W, 124, (58, 40, 30))
    c.rect(0, 125, W, H, (16, 12, 14))
    for x in range(0, W, 3):
        c.put(x, 121, (82, 58, 40))
    # Nine Relics, each its own shape and glow
    for k, col in enumerate(RELIC_COLOURS):
        x = 24 + k * 34
        shape = k % 3
        if shape == 0:
            c.disc(x, 108, 6, (40, 32, 44), shade=(26, 20, 30))
            c.disc(x, 108, 3, col)
        elif shape == 1:
            c.rect(x - 5, 100, x + 5, 116, (40, 32, 44))
            c.rect(x - 2, 104, x + 2, 112, col)
        else:
            for dy in range(12):
                c.rect(x - dy // 2, 104 + dy // 2 - 6, x + dy // 2, 104 + dy // 2 - 6, (40, 32, 44))
            c.disc(x, 104, 2, col)
        c.glow(x, 106, 16, col, 0.6)
    return c


def the_blade():
    """9. The blade the songs tell of: a sword of pale metal standing in light, forged by the nine Relics around it."""
    c = Card(19)
    c.bands([(4, 3, 12), (10, 8, 26), (18, 14, 42), (26, 18, 52)], 0, H)
    c.stars(60, 120)
    c.glow(160, 90, 110, GOLD_PALE, 0.35)
    for k, col in enumerate(RELIC_COLOURS):
        a = k / 9 * 6.283 - 1.571
        x, y = 160 + math.cos(a) * 92, 92 + math.sin(a) * 50
        # A thread of its light running to the blade
        for t in range(0, 100, 2):
            px, py = int(x + (160 - x) * t / 100), int(y + (96 - y) * t / 100)
            if dither(px, py, 0.6):
                c.put(px, py, lerp(c.get(px, py), col, 0.5))
        c.glow(x, y, 9, col, 0.8)
        c.disc(x, y, 1.5, GOLD_PALE)
    # The sword, point down: blade, guard, grip, pommel
    for y in range(52, 150):
        half = 3 if y < 140 else max(0, 3 - (y - 140) // 3)
        c.rect(160 - half, y, 160 + half, y, (232, 236, 246))
        c.put(160, y, (255, 255, 255))
        c.put(160 + half, y, (170, 176, 200))
    c.rect(146, 48, 174, 51, GOLD_DIM)
    c.rect(150, 47, 170, 47, GOLD)
    c.rect(158, 32, 162, 46, (60, 40, 30))
    c.disc(160, 29, 3, GOLD, shade=GOLD_DIM)
    c.glow(160, 100, 40, (255, 255, 255), 0.5, squash=1.6)
    c.ridge(160, 3, (8, 6, 16), 0.8)
    return c


def the_vaults():
    """8. The nine vaults: this world at night, and nine lights where the Meridian hid them."""
    c = Card(6)
    c.bands([(6, 8, 24), (12, 18, 44), (22, 32, 66), (36, 48, 84)], 0, 140)
    c.stars(90, 90)
    c.disc(56, 30, 6, (236, 236, 250), shade=(196, 200, 230))
    c.glow(56, 30, 18, (200, 210, 255), 0.4)
    far = c.ridge(116, 14, (26, 34, 56), 1.4)
    mid = c.ridge(132, 9, (16, 24, 40), 1.1)
    # The sea on the left, with a monument's glow under it; a volcano's red on the right
    c.rect(0, 136, 92, H, (10, 22, 40))
    for x in range(0, 92):
        for y in range(136, H):
            if (x + 2 * y) % 7 == 0:
                c.put(x, y, (20, 40, 66))
    c.glow(40, 158, 16, (60, 200, 190), 0.6, squash=0.5)
    for x in range(240, 300):
        peak = 104 + abs(x - 270) * 1.2
        for y in range(int(peak), 136):
            c.put(x, y, (22, 14, 22))
    c.glow(270, 102, 20, (255, 96, 40), 0.7)
    c.rect(96, 136, 239, H, (12, 16, 26))
    c.rect(300, 136, W, H, (12, 16, 26))
    # The manor in its dark wood
    for x in range(140, 176):
        c.put(x, 128 - (x % 5 == 0) * 3, (8, 14, 18))
    c.rect(150, 118, 168, 132, (10, 12, 20))
    c.rect(146, 114, 172, 118, (10, 12, 20))
    # Nine lights: a beam rising from each vault
    for x, ground in ((40, 150), (78, 140), (122, 132), (159, 116), (196, 130), (226, 124), (270, 104), (306, 128), (176, 28)):
        for y in range(ground, -1, -1):
            fade = (ground - y) / max(1, ground)
            if dither(x, y, 1 - fade):
                c.put(x, y, lerp(GOLD_PALE, c.get(x, y), fade * 0.7))
        c.glow(x, ground, 7, GOLD, 0.9)
    return c


def painting(path):
    """A painted card: cropped to 16:9 from the middle and scaled to 1280 x 720."""
    art = Image.open(path).convert("RGB")
    target = 16 / 9
    w, h = art.size
    if w / h > target:
        nw = int(h * target)
        art = art.crop(((w - nw) // 2, 0, (w - nw) // 2 + nw, h))
    else:
        nh = int(w / target)
        art = art.crop((0, (h - nh) // 2, w, (h - nh) // 2 + nh))
    return art.resize((1280, 720), Image.LANCZOS)


def main(pack):
    out = os.path.join(pack, "mod", "src", "main", "resources", "assets", "eternalblade", "textures", "gui", "intro")
    os.makedirs(out, exist_ok=True)
    paintings = os.path.join(pack, "tools", "gen", "intro")
    # Card 10 is the pack's own art unless a painting stands in for it too.
    drawings = (halcyon, the_nine, entropy, the_fold, the_waygate, halcyon_storms, the_relics, the_vaults, the_blade,
                os.path.join(pack, "config", "fml", "eternal-blade-loading.png"))
    for n, drawing in enumerate(drawings, 1):
        source = next((os.path.join(paintings, f"{n}.{ext}") for ext in ("png", "webp", "jpg")
                       if os.path.exists(os.path.join(paintings, f"{n}.{ext}"))), None)
        if source is None and isinstance(drawing, str):
            source = drawing
        meta = os.path.join(out, f"{n}.png.mcmeta")
        if source and os.path.exists(source):
            painting(source).save(os.path.join(out, f"{n}.png"), optimize=True)
            with open(meta, "w") as f:
                json.dump({"texture": {"blur": True, "clamp": True}}, f, indent=2)
                f.write("\n")
        else:
            drawing().save(os.path.join(out, f"{n}.png"))
            if os.path.exists(meta):
                os.remove(meta)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
