# Placeholder 16x16 textures for the companion mod: simple shapes, to be replaced by real art later.
import os, sys, math, random
from PIL import Image, ImageDraw
ROOT = os.path.join(sys.argv[1], "assets/eternalblade/textures")
random.seed(7)

def save(img, path):
    full = os.path.join(ROOT, path + ".png")
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)

def new(): return Image.new("RGBA", (16, 16), (0, 0, 0, 0))
def shade(c, f): return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)
def outline(img, color=(20, 16, 30, 255)):
    px = img.load(); out = img.copy(); o = out.load()
    for x in range(16):
        for y in range(16):
            if px[x, y][3] == 0 and any(0 <= x+dx < 16 and 0 <= y+dy < 16 and px[x+dx, y+dy][3] > 0
                                         for dx, dy in ((1,0),(-1,0),(0,1),(0,-1))):
                o[x, y] = color
    return out
def disc(d, cx, cy, r, c, light=True):
    for y in range(16):
        for x in range(16):
            dist = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if dist <= r:
                f = 1.0
                if light: f = 1.25 - 0.5 * ((x - cx + r) + (y - cy + r)) / (4 * r)
                d.point((x, y), shade(c, f))
def ring(d, cx, cy, r, w, c):
    for y in range(16):
        for x in range(16):
            dist = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if r - w <= dist <= r: d.point((x, y), shade(c, 1.15 if x + y < cx + cy else 0.8))

BRASS, GOLD, SILVER, LEAD, STEEL = (196, 150, 70), (240, 200, 60), (200, 205, 215), (110, 115, 130), (150, 155, 165)
CYAN, TEAL, BLUE, NAVY, PURPLE = (70, 220, 230), (40, 170, 160), (70, 120, 230), (30, 40, 90), (150, 80, 220)
RED, ORANGE, WHITE, GREEN, BLACK = (220, 50, 50), (255, 140, 30), (240, 240, 250), (90, 200, 90), (25, 20, 30)
COLORS = {}

def relic(name, color, draw_fn):
    img = new(); d = ImageDraw.Draw(img); draw_fn(d); save(outline(img), "item/" + name); COLORS[name] = color

relic("tidewalkers_astrolabe", BLUE, lambda d: (ring(d, 8, 8, 7, 2, BRASS), disc(d, 8, 8, 4.5, BLUE),
      d.line([(5, 11), (11, 5)], fill=shade(GOLD, 1.2)), d.point((8, 8), WHITE + (255,))))
def locket(d):
    for y in range(16):
        for x in range(16):
            u, v = (x - 7.5) / 5.5, (9 - y) / 5.5
            if (u*u + v*v - 1) ** 3 - u*u * v**3 <= 0: d.point((x, y), shade(GOLD, 1.2 - 0.04 * (x + y)))
    d.line([(4, 1), (7, 4)], fill=shade(GOLD, 0.8)); d.line([(11, 1), (8, 4)], fill=shade(GOLD, 0.8))
    d.point((7, 9), shade(RED, 1.0)); d.point((8, 9), shade(RED, 1.0)); d.point((7, 10), shade(RED, 0.8)); d.point((8, 10), shade(RED, 0.8))
relic("last_breath_locket", GOLD, locket)
relic("ember_core", ORANGE, lambda d: (disc(d, 8, 8, 6.5, (60, 40, 40)), disc(d, 8, 8, 5, ORANGE),
      disc(d, 7.2, 7.2, 2.5, (255, 230, 120), False), d.line([(1, 8), (15, 8)], fill=shade(STEEL, 0.6)),
      d.line([(8, 1), (8, 15)], fill=shade(STEEL, 0.6))))
def gyro(d):
    ring(d, 8, 8, 7.5, 1.3, SILVER)
    d.ellipse([3, 6, 12, 9], outline=shade(SILVER, 1.1)); d.ellipse([6, 2, 9, 13], outline=shade(SILVER, 0.9))
    disc(d, 8, 8, 2.2, CYAN, False)
relic("skyward_gyroscope", CYAN, gyro)
def leadheart(d):
    for y in range(16):
        for x in range(16):
            u, v = (x - 7.5) / 6, (7.5 - y) / 6
            if (u*u + v*v - 1) ** 3 - u*u * v**3 <= 0: d.point((x, y), shade(LEAD, 1.2 - 0.04 * (x + y)))
    for x in range(4, 12, 2): d.line([(x, 6), (x, 11)], fill=shade(GREEN, 1.0))
relic("leadheart_filter", GREEN, leadheart)
def anchor(d):
    d.line([(8, 2), (8, 13)], fill=shade(NAVY, 1.6), width=2); d.line([(5, 5), (11, 5)], fill=shade(NAVY, 1.6), width=1)
    d.arc([2, 6, 14, 15], 20, 160, fill=shade(NAVY, 1.4), width=2); ring(d, 8.5, 2.5, 2.2, 1, SILVER)
    d.point((8, 9), WHITE + (255,)); d.point((9, 9), CYAN + (255,))
relic("stormeye_anchor", NAVY, anchor)
relic("lumen_lens", TEAL, lambda d: (ring(d, 7, 7, 6.5, 1.5, BRASS), disc(d, 7, 7, 5, (120, 240, 220)),
      disc(d, 5.5, 5.5, 1.5, WHITE, False), d.line([(11, 11), (14, 14)], fill=shade(BRASS, 0.8), width=2)))
def censer(d):
    # A brass censer on a chain, with pale green smoke rising from its lid.
    d.line([(8, 0), (8, 4)], fill=shade(BRASS, 0.8)); d.ellipse([3, 5, 12, 14], fill=shade(BRASS, 1.0))
    d.rectangle([4, 8, 11, 9], fill=shade(BRASS, 0.7)); d.point((6, 11), GREEN + (255,)); d.point((9, 11), GREEN + (255,))
    for x, y in [(12, 4), (13, 3), (12, 2), (13, 1)]: d.point((x, y), (190, 240, 190, 255))
relic("purity_censer", GREEN, censer)
def dynamo(d):
    for y in range(16):
        for x in range(16):
            u, v = (x - 7.5) / 6, (7.5 - y) / 6
            if (u*u + v*v - 1) ** 3 - u*u * v**3 <= 0: d.point((x, y), shade(RED, 1.3 - 0.05 * (x + y)))
    d.line([(9, 4), (6, 9), (10, 9), (7, 14)], fill=CYAN + (255,), width=1)
relic("dynamo_heart", RED, dynamo)

SCHEM = {"tidewalkers_astrolabe": "schematic_astrolabe", "last_breath_locket": "schematic_locket", "ember_core": "schematic_ember_core",
         "skyward_gyroscope": "schematic_gyroscope", "leadheart_filter": "schematic_leadheart", "stormeye_anchor": "schematic_stormeye",
         "lumen_lens": "schematic_lumen_lens", "purity_censer": "schematic_purity_censer", "dynamo_heart": "schematic_dynamo_heart"}
for rid, sid in SCHEM.items():
    img = new(); d = ImageDraw.Draw(img)
    d.rectangle([1, 2, 14, 13], fill=(40, 80, 160, 255))
    for x in range(2, 14, 3): d.line([(x, 3), (x, 12)], fill=(70, 115, 195, 255))
    for y in range(4, 13, 3): d.line([(2, y), (13, y)], fill=(70, 115, 195, 255))
    relic_img = Image.open(os.path.join(ROOT, "item", rid + ".png")).resize((10, 10), Image.NEAREST)
    img.alpha_composite(relic_img, (3, 3))
    d.line([(1, 14), (14, 14)], fill=(220, 210, 180, 255)); d.line([(15, 2), (15, 13)], fill=(220, 210, 180, 255))
    save(outline(img), "item/" + sid)

def book(name, cover, gilt):
    img = new(); d = ImageDraw.Draw(img)
    d.rectangle([3, 1, 13, 14], fill=shade(cover, 1.0)); d.rectangle([3, 1, 4, 14], fill=shade(cover, 0.7))
    d.rectangle([12, 2, 13, 13], fill=(235, 225, 200, 255)); d.rectangle([6, 4, 10, 7], outline=shade(gilt, 1.0))
    d.point((8, 10), shade(gilt, 1.1)); save(outline(img), "item/" + name)
book("journal", (120, 75, 40), GOLD)
book("journal_ada", (40, 50, 120), CYAN)
book("legend", (128, 34, 40), GOLD)  # The Legend of the Meridian: red leather and gilt, an old storybook

def ingot(name, c):
    img = new(); d = ImageDraw.Draw(img)
    d.polygon([(2, 11), (5, 6), (14, 6), (11, 11)], fill=shade(c, 1.0)); d.polygon([(2, 11), (11, 11), (11, 13), (2, 13)], fill=shade(c, 0.7))
    d.polygon([(11, 11), (14, 6), (14, 8), (11, 13)], fill=shade(c, 0.55)); d.line([(6, 7), (12, 7)], fill=shade(c, 1.4))
    save(outline(img), "item/" + name)
# The Eternium Ingot and its blocks are drawn by hand in eternium_art.py, after John's mockup.
img = new(); d = ImageDraw.Draw(img)
for i in range(60):
    x, y = random.randint(2, 13), random.randint(6, 14)
    if abs(x - 7.5) < (y - 4) * 0.9: d.point((x, y), random.choice([CYAN, PURPLE, (255, 200, 80), WHITE]) + (255,))
save(outline(img), "item/eternium_blend")
img = new(); d = ImageDraw.Draw(img)
d.rectangle([2, 3, 13, 12], fill=(30, 25, 45, 255)); d.rectangle([3, 4, 6, 6], fill=GOLD + (255,))
for x in range(4, 13, 2): d.line([(x, 8), (x, 11)], fill=PURPLE + (255,))
save(outline(img), "item/fold_coordinates")
# Plans for the Eternal Forge: a blueprint with the Forge's nine mounts on it.
img = new(); d = ImageDraw.Draw(img)
d.rectangle([1, 2, 14, 13], fill=(40, 80, 160, 255))
for x in range(2, 14, 3): d.line([(x, 3), (x, 12)], fill=(70, 115, 195, 255))
d.rectangle([4, 4, 11, 11], outline=(220, 210, 180, 255))
for i in range(3):
    for j in range(3): d.point((5 + 2*i + (i > 0), 5 + 2*j + (j > 0)), CYAN + (255,))
d.line([(1, 14), (14, 14)], fill=(220, 210, 180, 255)); d.line([(15, 2), (15, 13)], fill=(220, 210, 180, 255))
save(outline(img), "item/forge_plans")
# Ada's plans for the Breach Stabilizer: a blueprint of the Stabilizer with its crack drawn over it.
img = new(); d = ImageDraw.Draw(img)
d.rectangle([1, 2, 14, 13], fill=(30, 70, 140, 255))
for y in range(4, 13, 3): d.line([(2, y), (13, y)], fill=(60, 105, 180, 255))
d.rectangle([5, 9, 10, 12], outline=(220, 210, 180, 255))
d.point((5, 9), (143, 216, 255, 255)); d.point((10, 9), (143, 216, 255, 255))
d.line([(8, 3), (7, 5), (8, 6), (7, 7)], fill=PURPLE + (255,))
d.line([(1, 14), (14, 14)], fill=(220, 210, 180, 255)); d.line([(15, 2), (15, 13)], fill=(220, 210, 180, 255))
save(outline(img), "item/stabilizer_plans")
# Meridian Mark: a gold coin stamped with a meridian line and a small diamond.
img = new(); d = ImageDraw.Draw(img); disc(d, 8, 8, 6, GOLD); ring(d, 8, 8, 6, 1.2, (200, 150, 40))
d.line([(8, 4), (8, 11)], fill=shade(BRASS, 0.75)); d.polygon([(8, 6), (10, 8), (8, 10), (6, 8)], outline=shade(BRASS, 0.7))
d.point((5, 5), WHITE + (255,)); save(outline(img), "item/coin")
# Warden Tendril: a dark teal tendril curling up off a scrap of sculk, its tip glowing cyan like a Warden's.
img = new(); d = ImageDraw.Draw(img)
SCULK_DARK, SCULK, SCULK_GLOW = (8, 40, 52), (16, 92, 104), (90, 235, 230)
d.ellipse((3, 11, 12, 15), fill=SCULK_DARK + (255,))
d.line([(7, 13), (6, 10), (6, 7), (7, 4), (9, 2)], fill=SCULK + (255,), width=2)
d.line([(8, 12), (10, 9), (11, 6), (13, 4)], fill=shade(SCULK, 0.85), width=1)
for p in ((9, 2), (10, 2), (13, 4), (13, 3)): d.point(p, SCULK_GLOW + (255,))
d.point((5, 13), shade(SCULK_GLOW, 0.7)); d.point((10, 13), shade(SCULK_GLOW, 0.6))
save(outline(img), "item/warden_tendril")
img = new(); d = ImageDraw.Draw(img); disc(d, 8, 8, 6.5, (40, 20, 50)); disc(d, 8, 8, 3, (200, 30, 60), False)
d.point((6, 6), WHITE + (255,)); save(outline(img), "item/entropys_core")
# The Outer Fold Coordinates: the Fold Coordinates' card the other way out, violet, its chip silver, and in place of the
# lines a small eight-sided wall with the way leading off from it.
img = new(); d = ImageDraw.Draw(img)
d.rectangle([2, 3, 13, 12], fill=(74, 38, 120, 255)); d.line([(2, 12), (13, 12)], fill=(52, 26, 88, 255))
d.rectangle([3, 4, 5, 5], fill=(214, 222, 236, 255))
d.polygon([(7, 5), (9, 5), (10, 6), (10, 8), (9, 9), (7, 9), (6, 8), (6, 6)], outline=(196, 150, 255, 255))
d.point((8, 7), (255, 90, 140, 255))
for p in ((8, 10), (10, 10), (12, 9), (12, 7)): d.point(p, WHITE + (255,))
save(outline(img), "item/outer_fold_coordinates")
# Entropy Core Shard: a splinter of the Core, its dark shell on one side and the red of its heart showing on the other.
img = new(); d = ImageDraw.Draw(img)
d.polygon([(11, 2), (13, 5), (8, 13), (4, 13), (3, 10)], fill=(64, 32, 82, 255))
d.polygon([(11, 2), (13, 5), (8, 13), (7, 9)], fill=(196, 34, 66, 255))
d.line([(11, 3), (7, 9)], fill=(255, 122, 140, 255)); d.line([(7, 9), (4, 12)], fill=(118, 66, 150, 255))
d.point((11, 4), WHITE + (255,)); d.point((5, 9), (118, 66, 150, 255))
save(outline(img), "item/entropy_core_shard")
# The Relic Core: the nine Relics fused in the Forge, a violet core in a bronze ring set with each Relic's colour.
img = new(); d = ImageDraw.Draw(img); ring(d, 8, 8, 7.2, 1.8, BRASS); disc(d, 8, 8, 4.3, PURPLE)
assert len(COLORS) == 9, COLORS
for k, c in enumerate(COLORS.values()):
    a = -math.pi / 2 + k * 2 * math.pi / 9
    d.point((int(8 + 6.2 * math.cos(a)), int(8 + 6.2 * math.sin(a))), shade(c, 1.2))
d.point((7, 6), WHITE + (255,)); save(outline(img), "item/relic_core")

# Space Modules: a MekaSuit module chip with a visor and a star; orange (an air tank) for the first tier, cyan (power)
# with desh-gold corners for the Advanced one.
for name, bar, corners in [("space_module", ORANGE, None), ("advanced_space_module", CYAN, GOLD)]:
    img = new(); d = ImageDraw.Draw(img); d.rectangle([2, 2, 13, 13], fill=shade(STEEL, 0.55)); d.rectangle([3, 3, 12, 12], fill=shade(STEEL, 0.9))
    d.chord([4, 4, 11, 13], 180, 360, fill=shade(NAVY, 1.3)); d.line([(5, 7), (7, 5)], fill=CYAN + (255,))
    d.point((9, 6), WHITE + (255,)); d.rectangle([4, 10, 11, 11], fill=shade(bar, 0.9))
    if corners:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): d.point((x, y), shade(corners, 1.0))
    save(outline(img), "item/" + name)
# The Arc Blade Unit: a module chip with the Arc Blade's crescent, silver-edged and violet, on navy; a violet bar and
# bronze corners, the Blade's colours.
img = new(); d = ImageDraw.Draw(img); d.rectangle([2, 2, 13, 13], fill=shade(STEEL, 0.55)); d.rectangle([3, 3, 12, 12], fill=shade(STEEL, 0.9))
d.rectangle([4, 4, 11, 9], fill=shade(NAVY, 1.3)); px = img.load()
for y in range(4, 10):
    for x in range(4, 12):
        edge = 3.2 - math.hypot(x + 0.5 - 8.2, y + 0.5 - 7)
        if edge >= 0 and math.hypot(x + 0.5 - 6.6, y + 0.5 - 7) > 2.6:
            px[x, y] = shade(WHITE, 0.95) if edge < 0.8 else shade((166, 100, 236), 1.0)
d.rectangle([4, 10, 11, 11], fill=shade((100, 30, 176), 1.0))
for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): px[x, y] = shade((176, 132, 62), 1.0)
save(outline(img), "item/arc_blade_unit")
# The Space Module's MekaSuit HUD icon (Mekanism reads HUD icons from gui/hud/, outside textures/): an air bubble.
img = new(); d = ImageDraw.Draw(img); ring(d, 8, 8, 6.5, 1.5, (170, 225, 255))
d.point((5, 5), WHITE + (255,)); d.point((6, 4), WHITE + (255,)); d.point((4, 6), WHITE + (255,))
hud = os.path.join(sys.argv[1], "assets/eternalblade/gui/hud/space_air.png"); os.makedirs(os.path.dirname(hud), exist_ok=True); img.save(hud)

# The two little pictures beside our own bars on the HUD (client/ShieldHud, client/LocketHud), nine pixels square.
HUD_ICONS = {
    "shield": ({"#": (20, 34, 52), "a": (190, 236, 255), "b": (143, 216, 255), "c": (88, 160, 208)},
               ["#########", "#aaabbbb#", "#aabbbbc#", "#aabbbbc#", "#abbbbcc#", "#abbbbcc#", ".#bbbcc#.", "..#bcc#..", "...###..."]),
    "locket": ({"#": (44, 30, 8), "a": (255, 226, 120), "b": (232, 184, 56), "c": (176, 132, 34), "r": (220, 50, 50)},
               [".##...##.", "#aa#.#bb#", "#aabbbbb#", "#abbbbbc#", "#abbrrbc#", ".#bbrrc#.", "..#bbc#..", "...#c#...", "....#...."]),
}
for name, (colors, rows) in HUD_ICONS.items():
    img = Image.new("RGBA", (9, 9), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".": img.putpixel((x, y), colors[c] + (255,))
    save(img, "gui/sprites/hud/" + name)

# Blocks
def noise_block(name, base, var, veins=None, border=None, bricks=False, sparkle=None):
    img = Image.new("RGBA", (16, 16)); px = img.load()
    for x in range(16):
        for y in range(16):
            px[x, y] = shade(base, 1 + random.uniform(-var, var))
    d = ImageDraw.Draw(img)
    if bricks:
        for y in (0, 4, 8, 12): d.line([(0, y), (15, y)], fill=shade(base, 0.6))
        for i, y in enumerate((0, 4, 8, 12)):
            for x in ((0, 8) if i % 2 == 0 else (4, 12)): d.line([(x, y), (x, y + 3)], fill=shade(base, 0.6))
    if veins:
        for _ in range(3):
            x, y = random.randint(0, 15), random.randint(0, 15)
            for _ in range(6):
                d.point((x % 16, y % 16), veins + (255,)); x += random.choice((-1, 0, 1)); y += 1
    if border: d.rectangle([0, 0, 15, 15], outline=border + (255,)); d.rectangle([1, 1, 14, 14], outline=shade(border, 0.7))
    if sparkle:
        for _ in range(6): d.point((random.randint(2, 13), random.randint(2, 13)), sparkle + (255,))
    save(img, "block/" + name)
noise_block("meridian_stone", (55, 58, 72), 0.08, veins=(60, 160, 170))
noise_block("meridian_bricks", (62, 64, 80), 0.07, bricks=True)
# (The two Eternium blocks were drawn here once; they're in eternium_art.py now. Their 512 random draws are kept, so
# every texture after them comes out as it did.)
for _ in range(512): random.random()
noise_block("nether_star_block", (225, 230, 210), 0.04, border=(255, 250, 200), sparkle=(255, 255, 255))
noise_block("compressed_nether_star_block", (200, 205, 190), 0.05, border=(170, 110, 230), sparkle=(255, 255, 255))
for half in ("top", "bottom"):
    img = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], fill=(45, 48, 62, 255)); d.rectangle([0, 0, 15, 15], outline=(80, 85, 105, 255))
    d.line([(7, 0), (7, 15)], fill=(70, 200, 210, 255)); d.line([(8, 0), (8, 15)], fill=(30, 110, 120, 255))
    if half == "top": d.ellipse([4, 4, 11, 11], outline=(70, 200, 210, 255))
    else: d.rectangle([3, 3, 12, 6], outline=(80, 85, 105, 255))
    save(img, "block/vault_door_" + half)
# The Mining Teleporter: a thin pad, drawn in teleporter_art.py. The block it replaced took 768 random draws here;
# they're kept, so every texture after it comes out as it did.
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import teleporter_art
teleporter_art.draw(save)
for _ in range(768): random.random()
img = new(); d = ImageDraw.Draw(img)
d.rectangle([4, 1, 11, 14], fill=(45, 48, 62, 255)); d.line([(7, 1), (7, 14)], fill=(70, 200, 210, 255)); d.ellipse([5, 3, 10, 8], outline=(70, 200, 210, 255))
save(outline(img), "item/vault_door")
# The bunker's sealed door: hazard-striped steel with a star-shaped socket; and the reactor core, glowing green.
for half in ("top", "bottom"):
    img = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], fill=(150, 152, 150, 255)); d.rectangle([0, 0, 15, 15], outline=(95, 97, 95, 255))
    if half == "top":
        d.polygon([(8, 3), (9, 7), (13, 8), (9, 9), (8, 13), (7, 9), (3, 8), (7, 7)], fill=(235, 240, 225, 255), outline=(60, 60, 70, 255))
    else:
        for i in range(-16, 16, 4):
            d.polygon([(i, 15), (i + 2, 15), (i + 8, 9), (i + 6, 9)], fill=(230, 190, 40, 255))
        d.line([(0, 8), (15, 8)], fill=(95, 97, 95, 255))
    save(img, "block/star_door_" + half)
img = new(); d = ImageDraw.Draw(img)
d.rectangle([4, 1, 11, 14], fill=(150, 152, 150, 255)); d.polygon([(8, 3), (9, 6), (11, 7), (9, 8), (8, 11), (7, 8), (5, 7), (7, 6)], fill=(235, 240, 225, 255))
save(outline(img), "item/star_door")
noise_block("reactor_core", (90, 210, 90), 0.1, border=(40, 70, 45), sparkle=(220, 255, 200))
# The Waygate: a ring of dark stone seamed with amethyst light, the socket its core sits on, the core (a Meridian
# machine with a violet eye), and the light in the ring, a slow violet swirl.
W, WG = (52, 44, 74), (190, 120, 255)
img = Image.new("RGBA", (16, 16)); px = img.load()
for x in range(16):
    for y in range(16):
        px[x, y] = shade(W, 1 + random.uniform(-0.08, 0.08))
d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=shade(W, 0.65))
d.line([(0, 7), (15, 7)], fill=WG + (255,)); d.line([(0, 8), (15, 8)], fill=shade(WG, 0.6))
for x in (3, 12): d.point((x, 4), shade(WG, 0.8)); d.point((x, 11), shade(WG, 0.8))
save(img, "block/waygate_frame")
for face in ("top", "side"):
    img = Image.new("RGBA", (16, 16)); px = img.load()
    for x in range(16):
        for y in range(16):
            px[x, y] = shade((62, 64, 80), 1 + random.uniform(-0.07, 0.07))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(40, 42, 54, 255)); d.rectangle([1, 1, 14, 14], outline=(85, 88, 108, 255))
    if face == "top":
        d.rectangle([3, 3, 12, 12], fill=(28, 24, 40, 255), outline=WG + (255,))
        d.point((3, 3), WHITE + (255,)); d.point((12, 12), shade(WG, 0.6))
    else:
        d.line([(2, 3), (13, 3)], fill=WG + (255,)); d.line([(2, 12), (13, 12)], fill=shade(WG, 0.5))
    save(img, "block/waygate_socket_" + face)
img = Image.new("RGBA", (16, 16)); px = img.load()
for x in range(16):
    for y in range(16):
        px[x, y] = shade((70, 66, 84), 1 + random.uniform(-0.05, 0.05))
d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=(40, 38, 50, 255)); d.rectangle([1, 1, 14, 14], outline=(110, 105, 130, 255))
disc(d, 8, 8, 4.5, (60, 30, 100), False); disc(d, 8, 8, 2.6, WG, False); d.point((7, 7), WHITE + (255,))
for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)): d.point((x, y), shade(WG, 0.8))
save(img, "block/waygate_core")
# The core's crystal (the model glows it): pale lilac at the top deepening to violet, darker facet edges, a bright streak.
img = Image.new("RGBA", (16, 16)); px = img.load(); own = random.Random(42)  # its own, so later textures stay as they were
for x in range(16):
    for y in range(16):
        t = y / 15
        base = tuple(int(a + (b - a) * t) for a, b in zip((235, 205, 255), (120, 55, 205)))
        edge = 0.72 if x in (5, 10) else 1.0
        px[x, y] = shade(base, edge * (1 + own.uniform(-0.04, 0.04)))
for y in range(2, 14):
    px[7, y] = (255, 245, 255, 255) if y < 9 else shade((235, 205, 255), 0.95)
save(img, "block/waygate_core_crystal")
FRAMES = 16
img = Image.new("RGBA", (16, 16 * FRAMES)); px = img.load()
for f in range(FRAMES):
    t = f / FRAMES * 2 * math.pi
    for x in range(16):
        for y in range(16):
            u, v = x - 7.5, y - 7.5
            swirl = math.sin(math.atan2(v, u) * 2 + math.hypot(u, v) * 0.7 - t) * 0.5 + 0.5
            glow = 0.55 + 0.45 * swirl
            px[x, y + 16 * f] = (int(110 * glow + 30), int(60 * glow + 20), int(200 * glow + 55), int(150 + 70 * swirl))
save(img, "block/waygate_portal")
with open(os.path.join(ROOT, "block/waygate_portal.png.mcmeta"), "w") as fh:
    fh.write('{"animation": {"frametime": 3, "interpolate": true}}\n')
# The Maelstrom's hull: dark plates with seams, and its cracks (a separate, see-through layer the model makes glow);
# the heart's glow, a violet core showing through the same plates.
H = (34, 30, 44)
img = Image.new("RGBA", (16, 16)); px = img.load()
for x in range(16):
    for y in range(16):
        px[x, y] = shade(H, 1 + random.uniform(-0.1, 0.1))
d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], outline=shade(H, 0.6)); d.line([(0, 8), (15, 8)], fill=shade(H, 0.7)); d.line([(8, 0), (8, 7)], fill=shade(H, 0.7))
for x, y in ((2, 2), (13, 2), (2, 13), (13, 13), (5, 10), (11, 5)): d.point((x, y), shade(H, 1.6))
save(img, "block/maelstrom_hull")
img = new(); d = ImageDraw.Draw(img)
crack = [(1, 3), (3, 4), (4, 6), (6, 7), (7, 9), (9, 10), (10, 12), (12, 13), (14, 15)]
d.line(crack, fill=(205, 110, 255, 255)); d.line([(6, 7), (8, 5), (10, 4), (13, 1)], fill=(170, 80, 240, 255))
d.line([(9, 10), (6, 12), (4, 15)], fill=(150, 70, 230, 255)); d.point((7, 9), (250, 220, 255, 255)); d.point((10, 4), (240, 200, 255, 255))
save(img, "block/maelstrom_hull_cracks")
img = new(); d = ImageDraw.Draw(img)
disc(d, 8, 8, 5.5, (120, 50, 200), False); disc(d, 8, 8, 3.5, (200, 120, 255), False); disc(d, 8, 8, 1.6, (255, 235, 255), False)
for line in ([(0, 0), (4, 4)], [(15, 0), (11, 4)], [(0, 15), (4, 11)], [(15, 15), (11, 11)]): d.line(line, fill=(190, 100, 255, 255))
save(img, "block/maelstrom_heart_glow")
# The Relic slot's empty icon: a faint gem outline.
img = new(); d = ImageDraw.Draw(img); d.polygon([(8, 2), (13, 7), (8, 14), (3, 7)], outline=(255, 255, 255, 90)); d.line([(3, 7), (13, 7)], fill=(255, 255, 255, 60))
save(img, "slot/relic")
# The Eternal Armor and Blade: drawn by hand, pixel by pixel, in eternium_art.py.
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import eternium_art
eternium_art.draw(ROOT)
# The Eternal Forge's blocks, and their glow once the Forge is whole: drawn by hand in forge_art.py.
import forge_art
forge_art.draw(ROOT)
# Entropy's creatures: their models (assets/eternalblade/geometry/), textures and glow, spawn eggs, the Paralysis
# icon, and the Entropy Blaze's bolt and the Resonator's arc: drawn in entropy_art.py.
import entropy_art
entropy_art.draw(ROOT)
# The Fold's blocks, its crystals and Entropy's shield: drawn in fold_art.py.
import fold_art
fold_art.draw(ROOT)
# Ada Vane's skin, awake and asleep: drawn in ada_art.py.
import ada_art
ada_art.draw(ROOT)
# The hatch to Ada's bunker (block/MeridianHatchBlock): a Meridian steel plate in a frame, a ring of Ada's blue, and a
# card-shaped slot in the middle for the Fold Coordinates. Drawn last, with no random draws, so nothing above changes.
img = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(img)
d.rectangle([0, 0, 15, 15], fill=(45, 48, 62, 255)); d.rectangle([0, 0, 15, 15], outline=(80, 85, 105, 255))
d.rectangle([1, 1, 14, 14], outline=(30, 32, 42, 255))
for x, y in [(2, 2), (13, 2), (2, 13), (13, 13)]: d.point((x, y), (110, 115, 135, 255))
d.ellipse([3, 3, 12, 12], outline=(70, 200, 210, 255))
d.rectangle([6, 6, 9, 9], fill=(20, 22, 30, 255)); d.line([(6, 7), (9, 7)], fill=(70, 200, 210, 255))
save(img, "block/meridian_hatch")
print("textures written")
