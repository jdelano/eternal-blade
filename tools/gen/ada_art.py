"""Ada Vane's skin (entity/ada/ada.png, and ada_asleep.png with her eyes closed), for the slim player model.

A Meridian engineer: dark auburn hair in a low bun, flying goggles pushed up on her head, a long navy coat over a
grey waistcoat and a cream shirt, a leather belt with a brass buckle, gloves and boots. On her coat, over her heart,
the Meridian's badge, a spot of violet light. Her color is the pale blue of her name when she speaks (Ada.COLOR).

The skin's layout is the vanilla one for 64 x 64 skins with slim arms: each part a box unfolded round its texture
offset (right, front, left, back; top and bottom above), its overlay (hair, coat, sleeves, coat tails) at the second
offset. gen_textures.py calls draw(); its own random numbers, so the rest of the textures don't change.
"""
import os, random
from PIL import Image

HAIR = [(46, 24, 20), (70, 36, 26), (96, 50, 32), (122, 66, 40)]
SKIN = [(160, 104, 76), (192, 132, 98), (212, 152, 116), (226, 172, 136)]
EYE_WHITE, IRIS, LASH, MOUTH = (236, 232, 226), (58, 86, 128), (48, 28, 26), (156, 84, 72)
COAT = [(16, 22, 40), (26, 36, 62), (36, 50, 84), (52, 70, 110)]
VEST = [(46, 48, 58), (62, 64, 76), (80, 82, 96)]
SHIRT = [(196, 188, 172), (220, 214, 198)]
TROUSERS = [(34, 34, 40), (46, 46, 54)]
LEATHER = [(44, 30, 24), (64, 44, 32), (86, 60, 42)]
BRASS = [(140, 104, 44), (190, 150, 70), (228, 196, 110)]
GLASS = [(110, 170, 220), (170, 214, 245)]
VIOLET = [(120, 70, 220), (190, 150, 255)]


class Box:
    """A box of the player model, w x h x d, its texture at (u, v): where each face lies on the skin."""

    def __init__(self, u, v, w, h, d):
        self.u, self.v, self.w, self.h, self.d = u, v, w, h, d

    def face(self, name):
        u, v, w, h, d = self.u, self.v, self.w, self.h, self.d
        return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
                "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}[name]


HEAD, HAT = Box(0, 0, 8, 8, 8), Box(32, 0, 8, 8, 8)
BODY, JACKET = Box(16, 16, 8, 12, 4), Box(16, 32, 8, 12, 4)
RIGHT_ARM, RIGHT_SLEEVE = Box(40, 16, 3, 12, 4), Box(40, 32, 3, 12, 4)
LEFT_ARM, LEFT_SLEEVE = Box(32, 48, 3, 12, 4), Box(48, 48, 3, 12, 4)
RIGHT_LEG, RIGHT_PANTS = Box(0, 16, 4, 12, 4), Box(0, 32, 4, 12, 4)
LEFT_LEG, LEFT_PANTS = Box(16, 48, 4, 12, 4), Box(0, 48, 4, 12, 4)
SIDES = ("right", "front", "left", "back")


def jitter(rng, c, amount=0.05):
    f = 1 + rng.uniform(-amount, amount)
    return tuple(max(0, min(255, int(x * f))) for x in c[:3]) + (255,)


def paint(px, box, face, fn):
    """Calls fn(x, y, w, h) for each pixel of a face, x across it and y down; sets what it returns (None: nothing)."""
    fu, fv, w, h = box.face(face)
    for y in range(h):
        for x in range(w):
            c = fn(x, y, w, h)
            if c is not None:
                px[fu + x, fv + y] = c if len(c) == 4 else c + (255,)


def front_of(face, x, w):
    """How near the front of the body column x of a side face lies, 0 (back) to 1 (front)."""
    if face == "right": return x / (w - 1)
    if face == "left": return 1 - x / (w - 1)
    return 1.0 if face == "front" else 0.0


def head(px, rng, eyes_open):
    def hair(x, y, w, h):
        streak = 3 if (x * 7 + y * 3) % 11 == 0 else 2 if (x + y) % 3 else 1
        return jitter(rng, HAIR[streak], 0.04)
    paint(px, HEAD, "top", hair)
    paint(px, HEAD, "back", hair)
    paint(px, HEAD, "bottom", lambda x, y, w, h: jitter(rng, SKIN[0], 0.03))

    def side(face):
        def fn(x, y, w, h):
            f = front_of(face, x, w)
            # Hair over the top and the back; her ear and cheek forward of it.
            if y <= 1 or f < 0.55 or (f < 0.75 and y >= 6): return hair(x, y, w, h)
            if 0.55 <= f < 0.75 and y in (3, 4): return SKIN[0]
            return jitter(rng, SKIN[1], 0.03)
        return fn
    paint(px, HEAD, "right", side("right"))
    paint(px, HEAD, "left", side("left"))

    def face(x, y, w, h):
        if y == 0 or x in (0, 7) and y <= 6: return hair(x, y, w, h)
        if y == 1 and x <= 4: return hair(x, y, w, h)          # her parting, sweeping to her right
        if y == 1 and x == 5: return HAIR[3]
        if y == 3 and x in (1, 2, 5, 6): return HAIR[1]       # brows
        if y == 4:
            if eyes_open:
                if x in (2, 5): return IRIS
                if x in (1, 6): return EYE_WHITE
            elif x in (1, 2, 5, 6):
                return LASH
        if y == 5 and x in (3, 4): return SKIN[0] if x == 4 else SKIN[1]   # the shadow of her nose
        if y == 6 and x in (3, 4): return MOUTH
        if y == 7: return SKIN[1] if 1 <= x <= 6 else HAIR[0]
        return jitter(rng, SKIN[2] if 2 <= x <= 5 and 2 <= y <= 5 else SKIN[1], 0.02)
    paint(px, HEAD, "front", face)

    # The hat layer: her hair's volume, a bun low at the back, and her goggles pushed up over her hairline.
    def hat_side(face):
        def fn(x, y, w, h):
            if y == 2: return jitter(rng, LEATHER[1], 0.05)       # the goggles' strap, all the way round
            f = front_of(face, x, w)
            if y <= 1 or f < 0.4 and y <= 6: return hair(x, y, w, h)
            return None
        return fn
    for side_name in ("right", "left"):
        paint(px, HAT, side_name, hat_side(side_name))

    def hat_back(x, y, w, h):
        if y == 2: return jitter(rng, LEATHER[1], 0.05)
        if 2 <= x <= 5 and 4 <= y <= 7:
            corner = x in (2, 5) and y in (4, 7)
            if corner: return None                              # rounded off: the hair beneath shows there
            edge = x in (2, 5) or y in (4, 7)
            return HAIR[1] if edge else jitter(rng, HAIR[3] if (x, y) == (3, 5) else HAIR[2], 0.05)
        if y <= 3: return hair(x, y, w, h)
        return None
    paint(px, HAT, "back", hat_back)
    paint(px, HAT, "top", hair)

    def hat_front(x, y, w, h):
        if y in (1, 2):
            if x in (1, 2, 5, 6):                                  # the lenses: glass in brass
                return GLASS[1] if (x, y) in ((1, 1), (5, 1)) else GLASS[0]
            if x in (3, 4): return BRASS[1]                       # the bridge
            return BRASS[0]
        if y == 0 and x in (1, 2, 5, 6): return BRASS[2]          # the rims' upper edges, catching the light
        return None
    paint(px, HAT, "front", hat_front)


def body(px, rng):
    def front(x, y, w, h):
        if y == 8: return BRASS[2] if x in (3, 4) else jitter(rng, LEATHER[1], 0.05)   # belt and buckle
        if y > 8: return jitter(rng, TROUSERS[1], 0.04)
        if x in (3, 4) and y <= 2 - abs(x - 3.5) + 0.5: return SHIRT[1]               # the shirt's open collar
        if x in (3, 4) and y in (4, 6): return BRASS[1] if x == 3 else VEST[2]         # waistcoat buttons
        return jitter(rng, VEST[1], 0.04)
    paint(px, BODY, "front", front)
    for face in ("right", "left", "back"):
        paint(px, BODY, face, lambda x, y, w, h: jitter(rng, LEATHER[1], 0.05) if y == 8 else
              jitter(rng, TROUSERS[1] if y > 8 else VEST[0], 0.04))
    paint(px, BODY, "top", lambda x, y, w, h: SHIRT[0])
    paint(px, BODY, "bottom", lambda x, y, w, h: TROUSERS[0])

    # The coat: open down the front, collar up, a seam down the back.
    def coat_front(x, y, w, h):
        if x in (3, 4): return None
        if x in (2, 5) and y <= 4: return COAT[3] if y <= 1 else COAT[2]   # lapels
        if (x, y) == (5, 2): return VIOLET[1]                                  # the Meridian badge, over her heart
        if (x, y) == (6, 2): return VIOLET[0]
        return jitter(rng, COAT[1] if x in (1, 6) else COAT[2], 0.04)
    paint(px, JACKET, "front", coat_front)

    def coat_side(face):
        def fn(x, y, w, h):
            if y == 0: return COAT[3]
            return jitter(rng, COAT[2] if front_of(face, x, w) > 0.5 else COAT[1], 0.04)
        return fn
    paint(px, JACKET, "right", coat_side("right"))
    paint(px, JACKET, "left", coat_side("left"))
    paint(px, JACKET, "back", lambda x, y, w, h: COAT[3] if y == 0 else COAT[0] if x in (3, 4) and y > 6
          else jitter(rng, COAT[1], 0.04))
    paint(px, JACKET, "top", lambda x, y, w, h: COAT[3] if y in (0, 3) or x in (0, 7) else None)


def arms(px, rng):
    for arm, sleeve in ((RIGHT_ARM, RIGHT_SLEEVE), (LEFT_ARM, LEFT_SLEEVE)):
        for face in SIDES:
            paint(px, arm, face, lambda x, y, w, h: jitter(rng, LEATHER[2] if y >= 10 else SHIRT[0], 0.05))
            # Coat sleeves to the wrist, turned back at the cuff.
            paint(px, sleeve, face, lambda x, y, w, h: None if y >= 10 else COAT[3] if y == 9 else
                  BRASS[1] if y == 8 and face == "front" and x == 1 else jitter(rng, COAT[2] if face != "back" else COAT[1], 0.04))
        paint(px, arm, "top", lambda x, y, w, h: COAT[2])
        paint(px, arm, "bottom", lambda x, y, w, h: LEATHER[1])
        paint(px, sleeve, "top", lambda x, y, w, h: COAT[3])


def legs(px, rng):
    for leg, pants, inner in ((RIGHT_LEG, RIGHT_PANTS, 3), (LEFT_LEG, LEFT_PANTS, 0)):
        for face in SIDES:
            def fn(x, y, w, h, face=face):
                if y >= 8: return BRASS[0] if y == 8 and face == "front" and x == 1 else \
                    jitter(rng, LEATHER[2] if y == 8 else LEATHER[1] if y < 11 else LEATHER[0], 0.05)   # boots
                return jitter(rng, TROUSERS[1] if face == "front" else TROUSERS[0], 0.04)
            paint(px, leg, face, fn)

            # The coat's tails, to her knees, open at the front.
            def tail(x, y, w, h, face=face):
                if y > 5: return None
                if face == "front" and x == inner: return None
                return COAT[0] if y == 5 else jitter(rng, COAT[2] if face == "front" else COAT[1], 0.04)
            paint(px, pants, face, tail)
        paint(px, leg, "top", lambda x, y, w, h: TROUSERS[0])
        paint(px, leg, "bottom", lambda x, y, w, h: LEATHER[0])


def skin(eyes_open):
    rng = random.Random(1907)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    head(px, rng, eyes_open)
    body(px, rng)
    arms(px, rng)
    legs(px, rng)
    return img


def draw(root):
    """root: the textures folder (assets/eternalblade/textures)."""
    os.makedirs(os.path.join(root, "entity/ada"), exist_ok=True)
    skin(True).save(os.path.join(root, "entity/ada/ada.png"))
    skin(False).save(os.path.join(root, "entity/ada/ada_asleep.png"))
