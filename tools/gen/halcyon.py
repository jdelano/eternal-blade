# Halcyon, the Meridian's own world (chapter 7): its dimension, dimension type, sky and terrain.
#
# The ground is vanilla's overworld terrain, every climate in it, from our own copy of vanilla's terrain files
# (tools/gen/vanilla, copied from Minecraft 26.1.2's data). The pack's Tectonic and Terralith rewrite the overworld's
# terrain files in place, so referring to vanilla's by name would give Halcyon home's terrain, and whatever those mods
# do next. Over the ground floats a scattering of islands, and the sky is held at dusk for good: dark blue going to
# violet, with the sun just down, stars out and the moon low in the east.
import json, os, re

HERE = os.path.dirname(__file__)
VANILLA = os.path.join(HERE, "vanilla")

# --- The sky: a dusk that never ends. Dimension attributes come first, then each biome's, then timelines, so the sky
# colours have to be a timeline's to beat the biomes' own. A timeline with one keyframe per track holds still.
SKY = {
    "minecraft:visual/sky_color": "#2c2768",
    "minecraft:visual/fog_color": "#4b3a85",
    "minecraft:visual/cloud_color": "#cc7a6aa8",
    # The glow where the sun went down (alpha, red, green, blue).
    "minecraft:visual/sunrise_sunset_color": "#a6c0508c",
    # Noon is 0 and sunset 90: the sun sits ten degrees under the western horizon, the moon as far over the eastern.
    "minecraft:visual/sun_angle": 100.0,
    "minecraft:visual/moon_angle": 280.0,
    "minecraft:visual/star_angle": 100.0,
    "minecraft:visual/star_brightness": 0.35,
    # Light from the sky: half of noon's, tinted lavender (night is a quarter, tinted blue).
    "minecraft:visual/sky_light_color": "#a898ff",
    "minecraft:visual/sky_light_factor": 0.5,
}
# The sky's light for gameplay, out of 15 (night is 4). At 8 it counts as dark, so beds work, but open ground is too
# bright for monsters to spawn on; they spawn in the shade of forests and islands, in caves and at night-dark spots.
SKY_LIGHT = 8.0

DIMENSION_TYPE = {
    "ambient_light": 0.0,
    "attributes": {
        "minecraft:audio/ambient_sounds": {"mood": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave",
                                                     "tick_delay": 6000}},
        "minecraft:audio/background_music": {"creative": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.creative"},
                                             "default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.game"}},
        "minecraft:gameplay/bed_rule": {"can_set_spawn": "always", "can_sleep": "when_dark",
                                        "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
        "minecraft:gameplay/sky_light_level": SKY_LIGHT,
        "minecraft:gameplay/monsters_burn": False,
        "minecraft:gameplay/can_pillager_patrol_spawn": False,
        "minecraft:visual/ambient_light_color": "#0a0a0a",
        "minecraft:visual/cloud_height": 262.0,
        **SKY,
    },
    "coordinate_scale": 1.0,
    "has_ceiling": False,
    "has_ender_dragon_fight": False,
    "has_skylight": True,
    "height": 384,
    "infiniburn": "#minecraft:infiniburn_overworld",
    "logical_height": 384,
    "min_y": -64,
    "monster_spawn_block_light_limit": 0,
    "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7},
    # No clock: nothing moves the sun, and sleeping only passes the storms (and wakes everyone).
    "timelines": "#eternalblade:in_halcyon",
}

TIMELINE = {
    "clock": "minecraft:overworld",
    "tracks": {attr: {"keyframes": [{"ticks": 0, "value": value}]} for attr, value in SKY.items()},
}

# --- The islands. Each column has a top height (196, give or take 28) and an island mask; where the mask clears its
# threshold there's an island, as thick as the mask is high: thin at its rim, up to about 45 blocks under its middle,
# so the undersides hang down in rough cones. Density, in eighths of a block: positive is solid.
ISLAND_TOP, ISLAND_TOP_SPREAD = 196, 28
MASK_THRESHOLD, MASK_DEPTH, RIM = 0.5, 10.0, 0.25
NOISES = {
    "island_mask": {"firstOctave": -7, "amplitudes": [1.0, 0.5, 0.25]},   # where islands are: 20 to 80 blocks across
    "island_height": {"firstOctave": -8, "amplitudes": [1.0]},            # how high each one floats
    "island_bump": {"firstOctave": -5, "amplitudes": [1.0, 1.0]},         # a lumpy top
    "island_crag": {"firstOctave": -4, "amplitudes": [1.0, 0.5]},         # a ragged underside
}


def noise2d(name):
    return {"type": "minecraft:cache_2d", "argument": {"type": "minecraft:noise", "noise": f"eternalblade:halcyon/{name}",
                                                       "xz_scale": 1.0, "y_scale": 0.0}}


def add(a, b):
    return {"type": "minecraft:add", "argument1": a, "argument2": b}


def mul(a, b):
    return {"type": "minecraft:mul", "argument1": a, "argument2": b}


# How far under the column's island top y is, in eighths of a block: (top - y) / 8.
below_top = add({"type": "minecraft:y_clamped_gradient", "from_y": -64, "to_y": 320,
                 "from_value": (ISLAND_TOP + 64) / 8, "to_value": (ISLAND_TOP - 320) / 8},
                mul(ISLAND_TOP_SPREAD / 8, noise2d("island_height")))
ISLANDS = {"type": "minecraft:interpolated", "argument": {
    "type": "minecraft:min",
    # Under the (lumpy) top...
    "argument1": add(below_top, mul(0.4, noise2d("island_bump"))),
    # ...and over the bottom, which hangs lower the further the mask clears its threshold.
    "argument2": add(add(mul(MASK_DEPTH, add(-MASK_THRESHOLD, noise2d("island_mask"))), RIM),
                     add(mul(0.6, {"type": "minecraft:noise", "noise": "eternalblade:halcyon/island_crag",
                                   "xz_scale": 1.0, "y_scale": 1.0}),
                         mul(-1.0, below_top))),
}}


def load(path):
    with open(os.path.join(VANILLA, path), encoding="utf-8") as f:
        return json.load(f)


def rename(obj, noises):
    """Points vanilla's references to its overworld terrain functions and noises at Halcyon's copies."""
    if isinstance(obj, dict):
        return {k: (f"eternalblade:halcyon/{v.split(':')[1]}" if k == "noise" and isinstance(v, str) and v in noises
                    else rename(v, noises)) for k, v in obj.items()}
    if isinstance(obj, list):
        return [rename(v, noises) for v in obj]
    if isinstance(obj, str) and obj.startswith("minecraft:overworld/"):
        return "eternalblade:halcyon/" + obj[len("minecraft:overworld/"):]
    return obj


def write_world(write, ns):
    noises = {f"minecraft:{f[:-5]}" for f in os.listdir(os.path.join(VANILLA, "noise"))}
    for f in sorted(os.listdir(os.path.join(VANILLA, "noise"))):
        write(f"data/{ns}/worldgen/noise/halcyon/{f}", load(f"noise/{f}"))
    for name, params in NOISES.items():
        write(f"data/{ns}/worldgen/noise/halcyon/{name}.json", params)
    base = os.path.join(VANILLA, "density_function", "overworld")
    for root, _, files in os.walk(base):
        for f in sorted(files):
            rel = os.path.relpath(os.path.join(root, f), base).replace(os.sep, "/")
            write(f"data/{ns}/worldgen/density_function/halcyon/{rel}", rename(load(f"density_function/overworld/{rel}"), noises))
    write(f"data/{ns}/worldgen/density_function/halcyon/islands.json", ISLANDS)

    settings = rename(load("noise_settings/overworld.json"), noises)
    settings["noise_router"]["final_density"] = {"type": "minecraft:max", "argument1": settings["noise_router"]["final_density"],
                                                 "argument2": "eternalblade:halcyon/islands"}
    write(f"data/{ns}/worldgen/noise_settings/halcyon.json", settings)
    # Nothing in the copy may still lean on the overworld's own terrain files, which other mods replace.
    left = re.findall(r'"minecraft:overworld/[^"]*"', json.dumps(settings))
    assert not left, left

    write(f"data/{ns}/dimension_type/halcyon.json", DIMENSION_TYPE)
    write(f"data/{ns}/timeline/halcyon_dusk.json", TIMELINE)
    write(f"data/{ns}/tags/timeline/in_halcyon.json", {"values": ["#minecraft:universal", f"{ns}:halcyon_dusk", "minecraft:moon"]})
    write(f"data/{ns}/dimension/halcyon.json", {"type": f"{ns}:halcyon", "generator": {
        "type": "minecraft:noise", "settings": f"{ns}:halcyon",
        "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:overworld"}}})
    # The few vanilla structures Halcyon keeps (world/Halcyon leaves out every other structure set): mines, wrecks and
    # ruins, a forgotten world's leftovers. No villages, temples, monuments or the other mods' dungeons.
    write(f"data/{ns}/tags/worldgen/structure/in_halcyon.json", {"values": [
        "minecraft:mineshaft", "minecraft:mineshaft_mesa", "minecraft:buried_treasure", "minecraft:shipwreck",
        "minecraft:shipwreck_beached", "minecraft:ocean_ruin_cold", "minecraft:ocean_ruin_warm", "minecraft:trail_ruins",
        "minecraft:ruined_portal", "minecraft:ruined_portal_desert", "minecraft:ruined_portal_jungle",
        "minecraft:ruined_portal_swamp", "minecraft:ruined_portal_mountain", "minecraft:ruined_portal_ocean"]})

    # The islands' dressing and ruins (halcyon/IslandFeature): in every overworld biome, since Halcyon uses them, last
    # of all so nothing grows over the ruins. Outside Halcyon it does nothing.
    write(f"data/{ns}/worldgen/configured_feature/halcyon_islands.json", {"type": f"{ns}:halcyon_islands", "config": {}})
    write(f"data/{ns}/worldgen/placed_feature/halcyon_islands.json", {"feature": f"{ns}:halcyon_islands", "placement": []})
    write(f"data/{ns}/neoforge/biome_modifier/halcyon_islands.json", {"type": "neoforge:add_features", "biomes": "#minecraft:is_overworld",
                                                                      "features": f"{ns}:halcyon_islands", "step": "top_layer_modification"})
