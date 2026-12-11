"""The Fold (fold/Fold.java in the mod): the pocket dimension Entropy is held in.

A void five chunks across and five tall (y 0 to 79), which the mod fills with its arena (fold/FoldBuilder.java) the
first time anyone goes in. Its sky is held at one deep violet night by a single-keyframe timeline, as Halcyon's dusk
is (halcyon.py): stars, no sun or moon, no clouds, light from the sky about half of noon's, tinted violet. Nothing
spawns, nothing rains, beds explode and respawn anchors don't work, as in the End.
"""

SKY = {
    "minecraft:visual/sky_color": "#2a0d52",
    "minecraft:visual/fog_color": "#3e1772",
    # No clouds (alpha, red, green, blue) and no glow at the horizon.
    "minecraft:visual/cloud_color": "#00000000",
    "minecraft:visual/sunrise_sunset_color": "#00000000",
    # Noon is 0: the sun and the moon both stay straight down, out of sight.
    "minecraft:visual/sun_angle": 180.0,
    "minecraft:visual/moon_angle": 180.0,
    "minecraft:visual/star_angle": 35.0,
    "minecraft:visual/star_brightness": 0.8,
    "minecraft:visual/sky_light_color": "#b48cff",
    "minecraft:visual/sky_light_factor": 0.55,
}

DIMENSION_TYPE = {
    "ambient_light": 0.15,
    "attributes": {
        "minecraft:audio/ambient_sounds": {"mood": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave",
                                                     "tick_delay": 6000}},
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 6000, "replace_current_music": True,
                                                         "sound": "minecraft:music.end"}},
        "minecraft:gameplay/bed_rule": {"can_set_spawn": "never", "can_sleep": "never", "explodes": True},
        "minecraft:gameplay/respawn_anchor_works": False,
        "minecraft:gameplay/sky_light_level": 8.0,
        "minecraft:gameplay/monsters_burn": False,
        "minecraft:gameplay/can_pillager_patrol_spawn": False,
        "minecraft:visual/ambient_light_color": "#1c1030",
        **SKY,
    },
    "coordinate_scale": 1.0,
    "has_ceiling": False,
    "has_ender_dragon_fight": False,
    "has_skylight": True,
    "height": 80,
    "infiniburn": "#minecraft:infiniburn_end",
    "logical_height": 80,
    "min_y": 0,
    "monster_spawn_block_light_limit": 0,
    "monster_spawn_light_level": 0,
    "timelines": "#eternalblade:in_fold",
}

TIMELINE = {
    "clock": "minecraft:overworld",
    "tracks": {attr: {"keyframes": [{"ticks": 0, "value": value}]} for attr, value in SKY.items()},
}

SPAWN_GROUPS = ["ambient", "axolotls", "creature", "misc", "monster", "underground_water_creature", "water_ambient", "water_creature"]

BIOME = {
    "attributes": {k: SKY[k] for k in ("minecraft:visual/sky_color", "minecraft:visual/fog_color")},
    "carvers": [], "downfall": 0.0, "effects": {"water_color": "#7a3fd0"}, "features": [], "has_precipitation": False,
    "spawn_costs": {}, "spawners": {g: [] for g in SPAWN_GROUPS}, "temperature": 0.5,
}


def write_world(write, ns):
    write(f"data/{ns}/dimension_type/fold.json", DIMENSION_TYPE)
    write(f"data/{ns}/timeline/fold_sky.json", TIMELINE)
    write(f"data/{ns}/tags/timeline/in_fold.json", {"values": ["#minecraft:universal", f"{ns}:fold_sky"]})
    write(f"data/{ns}/worldgen/biome/fold.json", BIOME)
    write(f"data/{ns}/dimension/fold.json", {"type": f"{ns}:fold", "generator": {"type": "minecraft:flat", "settings": {
        "biome": f"{ns}:fold", "features": False, "lakes": False, "structure_overrides": [],
        "layers": [{"block": "minecraft:air", "height": 1}]}}})
