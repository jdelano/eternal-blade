"""The Outer Fold (fold/OuterFold.java in the mod): what lies outside the arena's sealed wall.

A second dimension under the Fold's own violet night (fold.py): islands of Fold Stone hanging in the void in every
direction, and on some of them, ruins with chests. The space round the middle (LANDING_*) is kept clear of islands, for
the arena's outer wall and the landing in front of it, which the mod builds (fold/OuterLanding.java) the first time
anyone comes.

The ruins are drawn here, block by block, and written as structure templates (data/eternalblade/structure/outer_fold/):
three small, three middling and two large. Each stands on ground of its own, so it can be put down in open void, and
fold/OuterRuin.java sets it into an island's top where there is one. Run this file by itself to check them.
"""
import copy, gzip, math, os, random, struct

import fold

HEIGHT = 256
# --- The islands, made like Halcyon's (halcyon.py): each column has a top height and a mask, and there's an island
# where the mask clears its threshold, as thick as the mask is high.
ISLAND_TOP, ISLAND_TOP_SPREAD = 118, 62
MASK_THRESHOLD, MASK_DEPTH, RIM = 0.17, 13.0, 0.25
NOISES = {
    "island_mask": {"firstOctave": -7, "amplitudes": [0.7, 1.0, 0.4]},    # where islands are
    "island_height": {"firstOctave": -8, "amplitudes": [1.0, 0.4]},       # how high each one floats
    "island_bump": {"firstOctave": -5, "amplitudes": [1.0, 1.0]},         # a lumpy top
    "island_crag": {"firstOctave": -4, "amplitudes": [1.0, 0.5]},         # a ragged underside
    "rift": {"firstOctave": -5, "amplitudes": [1.0, 0.5]},                # the cracks across the islands' tops
}
# No island within LANDING_CLEAR blocks of (LANDING_X, LANDING_Z), and they're whole again by LANDING_FULL. The mod's
# OuterRuin keeps ruins out to LANDING_FULL too; both read these numbers from the files written here.
LANDING_X, LANDING_Z, LANDING_CLEAR, LANDING_FULL = 40, 56, 84, 130


def noise2d(name):
    return {"type": "minecraft:cache_2d", "argument": {"type": "minecraft:noise", "noise": f"eternalblade:outer_fold/{name}",
                                                       "xz_scale": 1.0, "y_scale": 0.0}}


def add(a, b):
    return {"type": "minecraft:add", "argument1": a, "argument2": b}


def mul(a, b):
    return {"type": "minecraft:mul", "argument1": a, "argument2": b}


def islands():
    # How far under the column's island top y is, in eighths of a block.
    below_top = add({"type": "minecraft:y_clamped_gradient", "from_y": 0, "to_y": HEIGHT, "from_value": ISLAND_TOP / 8,
                     "to_value": (ISLAND_TOP - HEIGHT) / 8}, mul(ISLAND_TOP_SPREAD / 8, noise2d("island_height")))
    clear = {"type": "minecraft:cache_2d", "argument": {"type": "eternalblade:clearing", "x": LANDING_X, "z": LANDING_Z,
                                                        "clear": LANDING_CLEAR, "full": LANDING_FULL}}
    return {"type": "minecraft:interpolated", "argument": {
        "type": "minecraft:min",
        "argument1": add(below_top, mul(0.4, noise2d("island_bump"))),
        "argument2": add(add(mul(MASK_DEPTH, add(add(-MASK_THRESHOLD, noise2d("island_mask")), clear)), RIM),
                         add(mul(0.6, {"type": "minecraft:noise", "noise": "eternalblade:outer_fold/island_crag",
                                       "xz_scale": 1.0, "y_scale": 1.0}),
                             mul(-1.0, below_top))),
    }}


def noise_settings():
    stone = {"Name": "eternalblade:fold_stone"}
    router = {k: 0.0 for k in ("barrier", "continents", "depth", "erosion", "fluid_level_floodedness", "fluid_level_spread", "lava",
                               "preliminary_surface_level", "ridges", "temperature", "vegetation", "vein_gap", "vein_ridged", "vein_toggle")}
    router["final_density"] = "eternalblade:outer_fold/islands"
    return {
        "aquifers_enabled": False, "default_block": stone, "default_fluid": {"Name": "minecraft:air"}, "disable_mob_generation": True,
        "legacy_random_source": False, "noise": {"height": HEIGHT, "min_y": 0, "size_horizontal": 1, "size_vertical": 1},
        "noise_router": router, "ore_veins_enabled": False, "sea_level": 0, "spawn_target": [],
        # Glowing cracks wandering over the islands' tops.
        "surface_rule": {"type": "minecraft:condition",
                         "if_true": {"type": "minecraft:stone_depth", "add_surface_depth": False, "offset": 0,
                                     "secondary_depth_range": 0, "surface_type": "floor"},
                         "then_run": {"type": "minecraft:condition",
                                      "if_true": {"type": "minecraft:noise_threshold", "noise": "eternalblade:outer_fold/rift",
                                                  "min_threshold": -0.022, "max_threshold": 0.022},
                                      "then_run": {"type": "minecraft:block", "result_state": {"Name": "eternalblade:fold_rift"}}}},
    }


# --- The ruins, drawn on a canvas. y 0 is the ground's top layer; x and z are measured from the middle.
S, B, R, F = ("eternalblade:fold_stone", "eternalblade:fold_bricks", "eternalblade:fold_rift", "eternalblade:sealed_eternium_frame")
# The floors of the towers: sandy gold tiles, so each one stands out from the dark walls and the stair up to it.
T = "eternalblade:fold_tiles"
STAIRS = "eternalblade:fold_brick_stairs"
AIR = None
AMETHYST = "minecraft:amethyst_block"
CLUSTER = ("minecraft:amethyst_cluster", {"facing": "up", "waterlogged": "false"})
ROD = ("minecraft:end_rod", {"facing": "up"})
# The four ways a stair can climb, each the next one clockwise: x grows to the east, z to the south.
WAYS = {"north": (0, -1), "east": (1, 0), "south": (0, 1), "west": (-1, 0)}
CLOCKWISE = {"north": "east", "east": "south", "south": "west", "west": "north"}
COUNTER = {b: a for a, b in CLOCKWISE.items()}


def is_stair(block):
    return isinstance(block, tuple) and block[0] == STAIRS


class Ruin:
    """One ruin: its blocks, its chests' loot and its guards, on a round piece of ground of the given radius."""

    def __init__(self, name, radius, seed):
        self.name, self.radius, self.random = name, radius, random.Random(seed)
        self.blocks, self.nbt, self.guards, self.climbs = {}, {}, [], []
        self.ground()

    def set(self, x, y, z, block):
        if block is AIR:
            self.blocks.pop((x, y, z), None)
            self.nbt.pop((x, y, z), None)
        else:
            self.blocks[(x, y, z)] = block

    def box(self, x0, y0, z0, x1, y1, z1, block):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, block)

    def ground(self):
        """An island of stone hanging under the ruin, rough at its rim, cracks glowing across its top."""
        r0, depth = self.radius, int(self.radius * 1.5)
        phase = self.random.random() * 6.28
        for d in range(depth + 1):
            r = (r0 - 0.6) * (1.0 - d / (depth + 1)) ** 0.72
            for x in range(-r0, r0 + 1):
                for z in range(-r0, r0 + 1):
                    a = math.atan2(z, x)
                    wobble = (math.sin(a * 3 + phase) + math.sin(a * 5 - phase * 2) * 0.6) * r0 * 0.05 + math.sin(x * 1.7 + z * 1.3 + d) * 0.4
                    if math.hypot(x, z) <= min(r0, r + wobble):
                        self.set(x, -d, z, S)
        for _ in range(max(2, r0 // 4)):
            x, z, a = self.random.uniform(-r0, r0) * 0.5, self.random.uniform(-r0, r0) * 0.5, self.random.random() * 6.28
            for _ in range(int(r0 * 1.3)):
                at = (round(x), 0, round(z))
                if self.blocks.get(at) == S:
                    self.set(*at, R)
                a += self.random.uniform(-0.5, 0.5)
                x, z = x + math.cos(a), z + math.sin(a)

    def disc(self, y, radius, block, cx=0, cz=0, inner=-1.0):
        n = int(math.ceil(radius))
        for x in range(-n, n + 1):
            for z in range(-n, n + 1):
                if inner < math.hypot(x, z) <= radius:
                    self.set(cx + x, y, cz + z, block)

    def pillar(self, x, z, height, cap=R, y=1):
        """A pillar of cut stone; a broken one has no cap."""
        for h in range(height):
            self.set(x, y + h, z, B)
        if cap:
            self.set(x, y + height, z, cap)

    def stair(self, x, y, z, way):
        """Turns the cut stone at (x, y, z) into a stair that climbs {@code way}. It only ever replaces a block that's
        there: a ruin drawn before there were stairs gets them in place (OuterRuin.Piece.touchUp)."""
        assert self.blocks.get((x, y, z)) in (B, T), (self.name, x, y, z, self.blocks.get((x, y, z)))
        self.set(x, y, z, (STAIRS, {"facing": way, "half": "bottom", "shape": "straight", "waterlogged": "false"}))

    def climb(self, steps, way):
        """Makes a flight of {@code steps} walkable: each of them with the step before it a block down behind it becomes
        a stair. {@code way} gives the way the flight runs at (x, z), as a unit vector; round a bend a step has lower
        ones on two sides, and faces whichever is more nearly behind it."""
        top = [(x, y, z) for x, y, z in steps if (x, y + 1, z) not in self.blocks]
        turn = {}
        for x, y, z in top:
            ux, uz = way(x, z)
            behind = [(ux * dx + uz * dz, name) for name, (dx, dz) in WAYS.items()
                      if (x - dx, y - 1, z - dz) in self.blocks and (x - dx, y, z - dz) not in self.blocks]
            if behind and max(behind)[0] > 0.3:
                turn[(x, y, z)] = max(behind)[1]
        for at, name in turn.items():
            self.stair(*at, name)

    def join_stairs(self):
        """Gives each stair the shape the game would, from the stairs before and behind it (StairBlock.getStairsShape)."""
        def facing(x, y, z):
            block = self.blocks.get((x, y, z))
            return block[1]["facing"] if is_stair(block) else None
        for (x, y, z), block in list(self.blocks.items()):
            if not is_stair(block):
                continue
            way, shape = block[1]["facing"], "straight"
            dx, dz = WAYS[way]
            def free(side):
                return facing(x + WAYS[side][0], y, z + WAYS[side][1]) != way
            across = (CLOCKWISE[way], COUNTER[way])
            behind, front = facing(x + dx, y, z + dz), facing(x - dx, y, z - dz)
            if behind in across and free(COUNTER[COUNTER[behind]]):
                shape = "outer_left" if behind == COUNTER[way] else "outer_right"
            elif front in across and free(front):
                shape = "inner_left" if front == COUNTER[way] else "inner_right"
            self.blocks[(x, y, z)] = (STAIRS, {**block[1], "shape": shape})

    def chest(self, x, y, z, facing, loot):
        self.set(x, y, z, ("minecraft:chest", {"facing": facing, "type": "single", "waterlogged": "false"}))
        self.nbt[(x, y, z)] = {"id": "minecraft:chest", "LootTable": f"eternalblade:chests/{loot}"}

    def spawner(self, x, y, z, reach, **kinds):
        """A spawner that keeps sending {@code kinds} (each with its weight), one every 15 to 30 seconds, while a player is
        within {@code reach}. It minds no light; how many can be about at once is the mod's business (fold/OuterFold)."""
        def spawn(kind):
            return {"entity": {"id": f"eternalblade:{kind}"}, "custom_spawn_rules": {}}
        self.set(x, y, z, "minecraft:spawner")
        self.nbt[(x, y, z)] = {
            "id": "minecraft:mob_spawner", "Delay": Short(100), "MinSpawnDelay": Short(300), "MaxSpawnDelay": Short(600),
            "SpawnCount": Short(1), "MaxNearbyEntities": Short(6), "RequiredPlayerRange": Short(reach), "SpawnRange": Short(4),
            "SpawnData": spawn(next(iter(kinds))),
            "SpawnPotentials": [{"data": spawn(kind), "weight": Int(weight)} for kind, weight in kinds.items()]}

    def guard(self, kind, x, y, z):
        self.guards.append((kind, x, y, z))

    def rubble(self, count, inner, outer):
        """Loose blocks of cut stone lying about on open ground, clear of the chests and guards already placed."""
        for _ in range(count):
            a, r = self.random.random() * 6.28, self.random.uniform(inner, outer)
            x, z = round(math.cos(a) * r), round(math.sin(a) * r)
            near = [(gx, gz) for _, gx, _, gz in self.guards] + [(cx, cz) for cx, _, cz in self.nbt]
            if any(abs(x - nx) <= 1 and abs(z - nz) <= 1 for nx, nz in near):
                continue
            if (x, 0, z) in self.blocks and (x, 1, z) not in self.blocks and (x, 2, z) not in self.blocks:
                self.set(x, 1, z, self.random.choice([B, B, S, CLUSTER]))

    def crumble(self, y0, y1, chance, keep=()):
        """Knocks blocks out of the walls from the top down: the higher, the likelier; nothing is left hanging loose."""
        for y in range(y1, y0 - 1, -1):
            for (x, yy, z), block in list(self.blocks.items()):
                if yy != y or (x, y, z) in keep or block not in (B, S) or (x, y + 1, z) in self.blocks:
                    continue
                if self.random.random() < chance * (y - y0 + 1) / (y1 - y0 + 1):
                    self.set(x, y, z, AIR)

    def doorway(self, x, y, z):
        """A way back to the landing: a small Gate of sealed Eternium, its field between, facing north and south."""
        for dx in range(-2, 3):
            for dy in range(0, 5):
                edge = abs(dx) == 2 or dy in (0, 4)
                self.set(x + dx, y + dy, z, F if edge else ("eternalblade:fold_portal", {"axis": "x"}))

    # --- Out to a file
    def size(self):
        ys = [y for _, y, _ in self.blocks]
        return 2 * self.radius + 1, max(ys) - min(ys) + 1, 2 * self.radius + 1

    def depth(self):
        """How many layers there are under the ground's top one."""
        return -min(y for _, y, _ in self.blocks)

    def template(self):
        palette, index, blocks = [], {}, []
        r, down = self.radius, self.depth()
        for (x, y, z), block in sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
            name, properties = block if isinstance(block, tuple) else (block, {})
            key = (name, tuple(sorted(properties.items())))
            if key not in index:
                index[key] = len(palette)
                palette.append({"Name": name, **({"Properties": dict(properties)} if properties else {})})
            entry = {"pos": [Int(x + r), Int(y + down), Int(z + r)], "state": Int(index[key])}
            if (x, y, z) in self.nbt:
                entry["nbt"] = self.nbt[(x, y, z)]
            blocks.append(entry)
        entities = [{"pos": [Double(x + r + 0.5), Double(y + down), Double(z + r + 0.5)], "blockPos": [Int(x + r), Int(y + down), Int(z + r)],
                     "nbt": {"id": f"eternalblade:{kind}", "PersistenceRequired": Byte(1)}} for kind, x, y, z in self.guards]
        return {"size": [Int(n) for n in self.size()], "entities": entities, "blocks": blocks, "palette": palette, "DataVersion": Int(DATA_VERSION)}

    def check(self):
        """Every chest and guard has room, and everything that stands on the ground has something under it."""
        r = self.radius
        assert all(abs(x) <= r and abs(z) <= r for x, _, z in self.blocks), self.name
        assert self.nbt, f"{self.name} has no chest"
        for x, y, z in self.nbt:
            assert (x, y + 1, z) not in self.blocks, f"{self.name}: a chest at {(x, y, z)} can't open"
            assert (x, y - 1, z) in self.blocks, f"{self.name}: a chest at {(x, y, z)} hangs in the air"
        for kind, x, y, z in self.guards:
            assert not any((x, y + dy, z) in self.blocks for dy in range(3)), f"{self.name}: a {kind} at {(x, y, z)} is in a wall"
            if kind in ("entropy_zombie", "entropy_skeleton"):
                assert (x, y - 1, z) in self.blocks, f"{self.name}: a {kind} at {(x, y, z)} hangs in the air"
        walked = self.walk()
        for x, y, z in self.nbt:
            assert any(abs(wx - x) + abs(wz - z) <= 2 and -1 <= wy - y <= 1 for wx, wy, wz in walked), \
                f"{self.name}: nobody can walk to the chest at {(x, y, z)}"

        strolled = self.stroll() if self.climbs else ()
        for x, y, z in self.climbs:
            assert (x * 4 + 2, y * 2, z * 4 + 2) in strolled, f"{self.name}: getting to {(x, y, z)} takes a jump"

    def stroll(self):
        """Everywhere a player can walk from the rim without jumping, in quarters of a block across and halves up: they
        step up half a block, and need the room they stand in, 0.6 wide and 1.8 tall."""
        def solid(hx, h, hz):  # whether the half block there is filled
            block = self.blocks.get((hx // 2, h // 2, hz // 2))
            if block is None:
                return False
            if not isinstance(block, tuple):
                return True
            if block[0] != STAIRS:
                return block[0] not in ("eternalblade:fold_portal", "minecraft:amethyst_cluster")
            if h % 2 == 0:
                return True
            way, shape = block[1]["facing"], block[1]["shape"]
            def high(name):  # the half of the stair toward that side
                dx, dz = WAYS[name]
                return (hx % 2 == (dx > 0)) if dx else (hz % 2 == (dz > 0))
            if shape == "straight":
                return high(way)
            side = high(COUNTER[way] if shape.endswith("left") else CLOCKWISE[way])
            return high(way) and side if shape.startswith("outer") else high(way) or side
        def under(qx, qz):  # the half blocks across that a player at that quarter stands over
            return [(hx, hz) for hx in range((qx * 5 - 6) // 10, (qx * 5 + 5) // 10 + 1) for hz in range((qz * 5 - 6) // 10, (qz * 5 + 5) // 10 + 1)]
        def room(at, h, top):
            return not any(solid(hx, i, hz) for hx, hz in at for i in range(h, top))
        spots = [(x * 4 + 2, 2, z * 4 + 2) for x, y, z in self.blocks if y == 0 and math.hypot(x, z) > self.radius - 3 and (x, 1, z) not in self.blocks]
        spots = [(qx, h, qz) for qx, h, qz in spots if room(under(qx, qz), h, h + 4)]
        seen, reach, floor = set(spots), self.radius * 4 + 4, -self.depth() * 2
        while spots:
            qx, h, qz = spots.pop()
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                x, z = qx + dx, qz + dz
                at = under(x, z)
                if abs(x) > reach or abs(z) > reach:
                    continue
                if room(at, h, h + 4):
                    to = h
                    while to > floor and room(at, to - 1, to):
                        to -= 1
                elif room(at, h + 1, h + 5) and room(under(qx, qz), h + 1, h + 5):
                    to = h + 1
                else:
                    continue
                if to > floor and (x, to, z) not in seen:
                    seen.add((x, to, z))
                    spots.append((x, to, z))
        return seen

    def walk(self):
        """Everywhere a player on foot can stand, coming in from the rim: a block up at a jump, up to three down."""
        def free(x, y, z):
            block = self.blocks.get((x, y, z))
            return block is None or isinstance(block, tuple) and block[0] in ("eternalblade:fold_portal", "minecraft:amethyst_cluster")
        def stand(x, y, z):
            return not free(x, y - 1, z) and free(x, y, z) and free(x, y + 1, z)
        spots = [(x, 1, z) for x, y, z in self.blocks if y == 0 and math.hypot(x, z) > self.radius - 3 and stand(x, 1, z)]
        seen = set(spots)
        while spots:
            x, y, z = spots.pop()
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                for dy in (1, 0, -1, -2, -3):
                    to = (x + dx, y + dy, z + dz)
                    if to in seen or not stand(*to):
                        continue
                    # Room over the head for the jump, or over the edge for the drop.
                    if dy == 1 and not free(x, y + 2, z) or dy < 0 and not all(free(to[0], h, to[2]) for h in range(to[1], y + 2)):
                        continue
                    seen.add(to)
                    spots.append(to)
        return seen


def small_ring():
    """Six broken pillars round a dais, the chest on it."""
    c = Ruin("small_ring", 8, 11)
    c.disc(0, 5.4, B, inner=4.2)
    c.disc(1, 1.6, B)
    c.set(0, 1, 0, R)
    for i, height in enumerate((5, 3, 6, 2, 4, 6)):
        a = i * math.pi / 3 + 0.3
        c.pillar(round(math.cos(a) * 5), round(math.sin(a) * 5), height, R if height > 4 else None)
    c.chest(0, 2, 0, "south", "outer_ruin_small")
    c.rubble(9, 2.5, 7)
    return c


def small_tower():
    """The stump of a watchtower: a door, a few steps up the inside, the chest on what's left of its floor."""
    c = Ruin("small_tower", 8, 23)
    c.box(-3, 0, -3, 3, 0, 3, B)
    c.box(-2, 0, -2, 2, 0, 2, T)
    for y in range(1, 9):
        for i in range(-3, 4):
            for x, z in ((i, -3), (i, 3), (-3, i), (3, i)):
                c.set(x, y, z, R if y == 6 and abs(i) == 3 else B)
    c.box(-1, 1, 3, 1, 3, 3, AIR)
    c.set(0, 3, 3, AIR)
    # Steps along the west and north walls, up to a half floor over the east side.
    for i, (x, z) in enumerate(((-2, 1), (-2, 0), (-2, -1), (-2, -2))):
        c.box(x, 1, z, x, 1 + i, z, B)
        c.stair(x, 1 + i, z, "north")
    c.box(-1, 4, -2, 2, 4, -1, T)
    c.box(1, 4, -2, 2, 4, 2, T)
    c.climbs.append((1, 5, 0))
    c.chest(2, 5, 1, "west", "outer_ruin_small")
    c.set(2, 5, -2, CLUSTER)
    c.crumble(5, 8, 0.85)
    c.rubble(8, 4.5, 7)
    return c


def small_arch():
    """An arch with nothing left on either side of it, the chest at its foot."""
    c = Ruin("small_arch", 9, 37)
    c.box(-6, 0, -1, 6, 0, 1, B)
    for side in (-1, 1):
        c.box(side * 4, 1, -1, side * 5, 6, 1, B)
        c.box(side * 4, 7, 0, side * 5, 7, 0, B)
        c.set(side * 3, 6, 0, B); c.set(side * 3, 7, 0, B); c.set(side * 2, 7, 0, B)
        c.set(side * 5, 8, 0, R)
    c.set(-1, 7, 0, B)
    c.box(-2, 1, 0, 2, 1, 0, B)
    c.set(0, 1, 0, R)
    c.chest(0, 2, 0, "south", "outer_ruin_small")
    c.pillar(-6, 4, 2, None); c.pillar(6, 4, 3, R); c.pillar(-3, 6, 1, None); c.pillar(3, 6, 2, None)
    c.rubble(8, 3, 8)
    return c


def mid_chapel():
    """A roofless hall: a door at the south end, columns down both sides, the chest on a step at the north end."""
    c = Ruin("mid_chapel", 15, 41)
    c.box(-6, 0, -11, 6, 0, 9, B)
    c.box(-1, 0, -8, 1, 0, 9, S)
    for z in range(-7, 9, 3):
        c.set(0, 0, z, R)
    for y in range(1, 9):
        c.box(-6, y, -11, 6, y, -11, B)
        for side in (-6, 6):
            c.box(side, y, -11, side, y, 9, B)
        c.box(-6, y, 9, 6, y, 9, B)
    c.box(-1, 1, 9, 1, 4, 9, AIR)
    c.set(-2, 5, 9, R); c.set(2, 5, 9, R)
    for z in range(-8, 9, 4):  # windows
        for side in (-6, 6):
            c.box(side, 3, z, side, 5, z, AIR)
    for z in (-6, -2, 2, 6):
        for side in (-3, 3):
            c.pillar(side, z, c.random.choice((3, 5, 7)), c.random.choice((R, None)))
    c.box(-3, 1, -10, 3, 1, -8, B)
    c.box(-2, 2, -10, 2, 2, -9, B)
    c.set(0, 2, -10, R)
    c.box(-1, 3, -10, 1, 5, -10, F); c.set(0, 4, -10, R)
    c.chest(0, 3, -9, "south", "outer_ruin_mid")
    c.chest(-5, 1, 7, "east", "outer_ruin_stores")
    c.crumble(3, 8, 0.8, keep={(x, y, -10) for x in range(-2, 3) for y in range(1, 6)})
    c.guard("entropy_zombie", -2, 1, 1); c.guard("entropy_zombie", 2, 1, -4); c.guard("entropy_skeleton", 0, 2, -8)
    c.rubble(14, 8, 14)
    return c


def mid_well():
    """A sunken court inside a ring of columns: steps down on every side, the chest at the bottom."""
    c = Ruin("mid_well", 14, 53)
    c.disc(0, 11.4, B, inner=8.0)
    for level, radius in enumerate((8.0, 6.6, 5.2, 3.8), 1):
        c.disc(1 - level, radius, AIR)
        c.disc(-level, radius, B if level % 2 else S)
    c.disc(-4, 1.5, R)
    c.set(0, -3, 0, F)
    c.chest(0, -2, 0, "south", "outer_ruin_mid")
    for i in range(10):
        a = i * math.pi / 5
        x, z = round(math.cos(a) * 10), round(math.sin(a) * 10)
        whole = i % 5 in (0, 1, 3)
        c.pillar(x, z, 6 if whole else 2 + i % 3, None)
        if whole:
            c.set(x, 7, z, R)
    # What's left of the ring the columns held up.
    for i in range(0, 72):
        a = i * math.pi / 36
        x, z = round(math.cos(a) * 10), round(math.sin(a) * 10)
        if i % 36 < 9:
            c.set(x, 7, z, B)
    c.chest(-9, 1, 0, "east", "outer_ruin_stores")
    c.guard("entropy_blaze", 4, 3, 4); c.guard("entropy_zombie", 3, -3, 0); c.guard("entropy_skeleton", 0, 1, -9)
    c.rubble(12, 8.5, 13)
    return c


def mid_gatehouse():
    """Two square towers and the gate between them, a walk along the top, on a road that goes nowhere now."""
    c = Ruin("mid_gatehouse", 15, 67)
    c.box(-2, 0, -13, 2, 0, 13, B)
    for z in range(-12, 13, 4):
        c.set(0, 0, z, R)
    for side in (-1, 1):
        x0, x1 = sorted((side * 3, side * 9))
        c.box(x0, 0, -3, x1, 0, 3, B)
        c.box(side * 4, 0, -2, side * 8, 0, 2, T)
        for y in range(1, 13):
            for x in range(x0, x1 + 1):
                for z in range(-3, 4):
                    if x in (x0, x1) or z in (-3, 3):
                        c.set(x, y, z, R if y == 10 and x in (x0, x1) and z in (-3, 3) else B)
        # The way in, from the road, and the steps up round the inside to the floor over the gate.
        c.box(side * 3, 1, 0, side * 3, 2, 1, AIR)
        steps = [(8, 2), (8, 1), (8, 0), (8, -1), (8, -2), (7, -2), (6, -2)]
        for i, (x, z) in enumerate(steps):
            c.box(side * x, 1, z, side * x, 1 + i, z, B)
            # The first is stepped onto from beside it, off the tower's floor; a flight only climbs the way it faces.
            c.stair(side * x, 1 + i, z, ("east" if side > 0 else "west") if i == 0 else "north" if x == 8 else "west" if side > 0 else "east")
        c.box(side * 4, 7, -2, side * 5, 7, 2, T)
        c.climbs.append((side * 4, 8, 0))
        c.box(side * 3, 8, -1, side * 3, 10, 1, AIR)
    c.box(-3, 6, -2, 3, 7, 2, B)
    c.box(-2, 6, -1, 2, 6, 1, B)
    c.box(-3, 7, -1, 3, 7, 1, T)
    c.climbs.append((1, 8, 0))
    for x in range(-2, 3, 2):
        c.set(x, 8, -2, B); c.set(x, 8, 2, B)
    c.set(0, 7, 0, R)
    c.chest(0, 8, 0, "south", "outer_ruin_mid")
    c.chest(4, 8, -2, "south", "outer_ruin_stores")
    c.crumble(9, 12, 0.8)
    c.guard("entropy_zombie", 0, 1, 7); c.guard("entropy_zombie", 0, 1, -7); c.guard("entropy_blaze", 0, 11, 0)
    c.rubble(14, 8, 14)
    return c


def large_citadel():
    """A walled court with a tower at each corner and a keep in the middle: the chest on the keep's roof."""
    c = Ruin("large_citadel", 25, 71)
    c.box(-16, 0, -16, 16, 0, 16, B)
    c.box(-14, 0, -14, 14, 0, 14, S)
    c.box(-1, 0, 7, 1, 0, 17, B)
    for z in range(8, 17, 3):
        c.set(0, 0, z, R)
    for y in range(1, 7):  # the wall
        for i in range(-15, 16):
            for x, z in ((i, -15), (i, 15), (-15, i), (15, i)):
                if y < 6 or i % 2 == 0:
                    c.set(x, y, z, R if y == 3 and i % 6 == 0 else B)
    c.box(-2, 1, 15, 2, 5, 15, AIR)
    c.box(-3, 6, 15, 3, 6, 15, B)
    heights = {(-15, -15): 15, (15, -15): 11, (-15, 15): 9, (15, 15): 13}
    for (tx, tz), height in heights.items():
        for y in range(0, height + 1):
            c.disc(y, 3.4, R if y and y % 5 == 0 else B, tx, tz)
        c.disc(height + 1, 3.4, B, tx, tz, inner=2.4)
        c.set(tx, height + 1, tz, R)
    # The keep: two floors and a roof, steps from the court up its south face, and from each floor to the next inside.
    c.box(-7, 0, -9, 7, 0, 5, B)
    c.box(-6, 0, -8, 6, 0, 4, T)
    for y in range(1, 15):
        for x in range(-7, 8):
            for z in range(-9, 6):
                if x in (-7, 7) or z in (-9, 5):
                    c.set(x, y, z, R if y in (6, 12) and (abs(x) == 7 and z in (-9, 5) or x == 0) else B)
    for y in (7, 14):
        c.box(-6, y, -8, 6, y, 4, T)
    c.box(-1, 1, 5, 1, 3, 5, AIR)
    # Steps along a wall, turning along the north one, the floor over them open: up the west side, then up the east.
    for level, side in ((0, -1), (7, 1)):
        c.box(side * 6, level + 7, -8, side * 5, level + 7, 4, AIR)
        for i, z in enumerate((3, 1, -1, -3, -5, -7)):
            c.box(side * 6, level + 1, z, side * 5, level + 1 + i, z - 1, B)
            for x in (5, 6):
                c.stair(side * x, level + 1 + i, z, "north")
        for z in (-8, -7):  # and off the last step onto the floor
            c.stair(side * 4, level + 7, z, "east" if side < 0 else "west")
        c.climbs.append((0, level + 8, 0))
    for x in (-7, 7):
        for z in (-9, 5):
            c.box(x, 15, z, x, 17, z, B); c.set(x, 18, z, R)
    for i in range(-5, 6, 2):
        c.set(i, 15, -9, B); c.set(i, 15, 5, B); c.set(7, 15, i - 2, B); c.set(-7, 15, i - 2, B)
    c.box(-5, 15, -7, -1, 15, -4, B)
    c.set(-3, 15, -6, R)
    for x in (-5, -1):
        c.box(x, 16, -7, x, 18, -7, F); c.set(x, 19, -7, R)
    c.chest(-3, 16, -6, "south", "outer_ruin_large")
    c.chest(-3, 8, 3, "north", "outer_ruin_stores")
    c.chest(5, 1, -7, "south", "outer_ruin_stores")
    c.box(8, 0, 8, 12, 0, 12, B)
    c.doorway(11, 0, 9)
    c.crumble(4, 7, 0.5, keep={p for p in c.blocks if abs(p[0]) <= 8 and -10 <= p[2] <= 6})
    c.guard("entropy_zombie", -9, 1, 10); c.guard("entropy_zombie", 6, 1, 9); c.guard("entropy_zombie", 2, 8, -2)
    c.guard("entropy_skeleton", 4, 1, 0); c.guard("entropy_skeleton", 0, 15, 2); c.guard("entropy_blaze", 0, 21, -2)
    c.guard("resonator", 0, 26, 10)
    # What keeps coming until it's broken: Resonators from the keep's roof, Blazes from the court west of it.
    c.set(2, 14, 1, R); c.spawner(2, 15, 1, 28, resonator=3, entropy_blaze=1)
    c.set(-11, 0, -3, R); c.spawner(-11, 1, -3, 16, entropy_blaze=3, entropy_skeleton=2)
    c.rubble(26, 17, 24)
    return c


def large_spire():
    """A round tower with a stair winding up the inside past three floors, the chest under the open sky at its top."""
    c = Ruin("large_spire", 21, 83)
    top = 33
    c.disc(0, 14.4, B, inner=12.6)
    c.disc(0, 10.4, B)
    c.disc(0, 7.9, T)
    for y in range(1, top + 1):
        outer = 9.4 if y > 3 else 10.4
        c.disc(y, outer, R if y % 11 == 6 else B, inner=7.9)
    for i in range(8):  # buttresses
        a = i * math.pi / 4 + math.pi / 8
        for y in range(1, 20 - (i % 3) * 4):
            c.set(round(math.cos(a) * 10.6), y, round(math.sin(a) * 10.6), B)
    # The stair: a step up every three blocks along the wall, eleven to a turn; each floor is open over it.
    for floor in (11, 22, top):
        c.disc(floor, 5.0 if floor < top else 7.9, T)
    steps, flight = 33, set()
    for i in range(steps * 8):
        t = i / 8.0
        a = math.pi / 2 + 0.35 + t / 11.0 * 2 * math.pi
        y = int(t) + 1
        for r in (5.4, 6.0, 6.6, 7.2, 7.8):
            x, z = round(math.cos(a) * r), round(math.sin(a) * r)
            if 4.95 < math.hypot(x, z) <= 7.95:
                if y <= top:
                    # The step level with a floor is a landing, and tiled like it.
                    c.set(x, y, z, T if y in (11, 22, top) else B)
                    flight.add((x, y, z))
                for clear in range(1, 4):
                    if y + clear <= top and c.blocks.get((x, y + clear, z)) not in (None,) and y + clear in (11, 22, top):
                        c.set(x, y + clear, z, AIR)
    c.climb(flight, lambda x, z: (-z / math.hypot(x, z), x / math.hypot(x, z)))
    c.climbs += [(3, 12, 0), (3, 23, 0), (3, top + 1, 0)]
    # Landings, so each floor can be stepped onto from the stair.
    c.box(-1, 1, 8, 1, 3, 11, AIR)
    for y in (6, 17, 28):
        for i in range(4):
            a = i * math.pi / 2 + 0.6
            for r in (8, 9, 10):
                for h in range(3):
                    c.set(round(math.cos(a) * r), y + 1 + h, round(math.sin(a) * r), AIR)
    for i in range(0, 40):  # a broken parapet
        a = i * math.pi / 20
        x, z = round(math.cos(a) * 9), round(math.sin(a) * 9)
        for h in range(1, 2 + (i % 4 == 0) * 3):
            c.set(x, top + h, z, B)
        if i % 8 == 0:
            c.set(x, top + 5, z, R)
    c.disc(top + 1, 2.4, B, 0, -3)
    c.set(0, top + 1, -3, R)
    c.chest(0, top + 2, -3, "south", "outer_ruin_large")
    c.chest(0, 12, 0, "south", "outer_ruin_stores")
    c.chest(0, 23, 0, "south", "outer_ruin_stores")
    c.doorway(0, 0, -16)
    c.box(-2, 0, -17, 2, 0, -15, B)
    c.doorway(0, 0, -16)
    c.guard("entropy_zombie", 0, 1, 2); c.guard("entropy_zombie", 0, 1, 15); c.guard("entropy_skeleton", 2, 12, 2)
    c.guard("entropy_skeleton", -2, 23, -2); c.guard("entropy_blaze", 12, 20, 12); c.guard("entropy_blaze", -13, 30, 0)
    c.guard("resonator", 0, top + 8, 4)
    # What keeps coming until it's broken: Resonators from the top, Blazes from the floor under it.
    c.set(0, top, 3, R); c.spawner(0, top + 1, 3, 28, resonator=3, entropy_blaze=1)
    c.set(3, 22, 3, R); c.spawner(3, 23, 3, 16, entropy_blaze=3, entropy_skeleton=2)
    c.rubble(22, 12, 20)
    return c


def ruins():
    """Every ruin, by kind."""
    made = {"small": [small_ring(), small_tower(), small_arch()], "mid": [mid_chapel(), mid_well(), mid_gatehouse()],
            "large": [large_citadel(), large_spire()]}
    for kind in made.values():
        for ruin in kind:
            ruin.join_stairs()
            ruin.check()
    return made


# How often each kind comes, out of 100, and how far apart ruins stand: one in every SPACING by SPACING chunks.
WEIGHTS = {"small": 50, "mid": 35, "large": 15}
SPACING, SEPARATION = 9, 5


# --- NBT, as the game writes structure templates (gzipped, big-endian)
DATA_VERSION = 4790  # Minecraft 26.1.2's world version


class Int(int): pass
class Byte(int): pass
class Short(int): pass
class Double(float): pass


def tag_id(value):
    for kind, n in ((Byte, 1), (Short, 2), (Int, 3), (Double, 6), (str, 8), (list, 9), (dict, 10)):
        if isinstance(value, kind):
            return n
    raise TypeError(repr(value))


def payload(value):
    n = tag_id(value)
    if n == 1: return struct.pack(">b", value)
    if n == 2: return struct.pack(">h", value)
    if n == 3: return struct.pack(">i", value)
    if n == 6: return struct.pack(">d", value)
    if n == 8:
        raw = value.encode("utf-8")
        return struct.pack(">H", len(raw)) + raw
    if n == 9:
        kinds = {tag_id(v) for v in value}
        assert len(kinds) <= 1, kinds
        return struct.pack(">bi", kinds.pop() if kinds else 0, len(value)) + b"".join(payload(v) for v in value)
    return b"".join(struct.pack(">bH", tag_id(v), len(k.encode())) + k.encode() + payload(v) for k, v in value.items()) + b"\0"


def write_nbt(path, root):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        # No name and no time in the gzip header, so the same ruin always makes the same file.
        f.write(gzip.compress(b"\x0a\0\0" + payload(root), 9, mtime=0))


def write_world(write, ns, root):
    """Writes the dimension; {@code root} is the mod's resources folder, for the templates, which aren't JSON."""
    kind = copy.deepcopy(fold.DIMENSION_TYPE)
    kind["height"] = kind["logical_height"] = HEIGHT
    write(f"data/{ns}/dimension_type/outer_fold.json", kind)
    write(f"data/{ns}/worldgen/biome/outer_fold.json", fold.BIOME)
    for name, params in NOISES.items():
        write(f"data/{ns}/worldgen/noise/outer_fold/{name}.json", params)
    write(f"data/{ns}/worldgen/density_function/outer_fold/islands.json", islands())
    write(f"data/{ns}/worldgen/noise_settings/outer_fold.json", noise_settings())
    write(f"data/{ns}/dimension/outer_fold.json", {"type": f"{ns}:outer_fold", "generator": {
        "type": "minecraft:noise", "settings": f"{ns}:outer_fold",
        "biome_source": {"type": "minecraft:fixed", "biome": f"{ns}:outer_fold"}}})
    made = ruins()
    for size, kinds in made.items():
        for ruin in kinds:
            write_nbt(os.path.join(root, f"data/{ns}/structure/outer_fold/{ruin.name}.nbt"), ruin.template())
        write(f"data/{ns}/worldgen/structure/outer_ruin_{size}.json", {
            "type": f"{ns}:outer_ruin", "biomes": f"{ns}:outer_fold", "spawn_overrides": {}, "step": "surface_structures",
            "ruins": [{"template": f"{ns}:outer_fold/{ruin.name}", "depth": ruin.depth()} for ruin in kinds],
            "clear_x": LANDING_X, "clear_z": LANDING_Z, "clear": LANDING_FULL})
    write(f"data/{ns}/worldgen/structure_set/outer_ruins.json", {
        "placement": {"type": "minecraft:random_spread", "salt": 709114823, "separation": SEPARATION, "spacing": SPACING},
        "structures": [{"structure": f"{ns}:outer_ruin_{size}", "weight": weight} for size, weight in WEIGHTS.items()]})


if __name__ == "__main__":
    for size, kinds in ruins().items():
        for ruin in kinds:
            print(f"{size}: {ruin.name}, {ruin.size()} blocks, {len(ruin.blocks)} set, {sum(n['id'] == 'minecraft:chest' for n in ruin.nbt.values())} chests, "
                  f"{sum(n['id'] != 'minecraft:chest' for n in ruin.nbt.values())} spawners, {len(ruin.guards)} guards")
