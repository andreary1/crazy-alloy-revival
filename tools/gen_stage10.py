#!/usr/bin/env python3
"""0.9.0 data: the Cloud Dimension (dimension type, terrain of huge white cloud masses with arches, hollows and small
floating platforms, the one biome "clouds"), the Cloud Block, the Mysterious Bean, the Special Fertilizer and its
recipe, the Giant Beanstalk (stalk, leaves, root), the Cloud Teleport, the Giant, the Mysterious Bean in the Wizard
Tower's chest, and the advancements of the way to the clouds.

Called by tools/gen_resources.py after gen_alloy (tags are merged; files of the same name are replaced).
"""
import json
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, tag, adv, has, drop_self, shaped

W = f"{D}/worldgen"
CLOUD_DIM = "cloud_dimension"


# =================================================================== assets
def gen_assets():
    # Cloud Block: one texture, turned at random so large surfaces do not repeat visibly.
    write(f"{A}/models/block/cloud_block.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/cloud_block"}})
    write(f"{A}/blockstates/cloud_block.json", {"variants": {"": [{"model": f"{NS}:block/cloud_block", "y": r} for r in (0, 90, 180, 270)]}})
    item_def("cloud_block", f"{NS}:block/cloud_block")

    # Mysterious Bean: the planted sprout is a cross model; the item is the bean itself.
    write(f"{A}/models/block/mysterious_bean.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                                                     "textures": {"cross": f"{NS}:block/mysterious_bean"}})
    simple_state("mysterious_bean")
    flat_item("mysterious_bean")
    flat_item("special_fertilizer")
    flat_item("giant_spawn_egg")

    # Giant Beanstalk: a pillar with concentric rings on the ends. The root uses the same model.
    write(f"{A}/models/block/giant_beanstalk.json", {"parent": "minecraft:block/cube_column", "textures": {
        "end": f"{NS}:block/giant_beanstalk_top", "side": f"{NS}:block/giant_beanstalk"}})
    write(f"{A}/models/block/giant_beanstalk_horizontal.json", {"parent": "minecraft:block/cube_column_horizontal", "textures": {
        "end": f"{NS}:block/giant_beanstalk_top", "side": f"{NS}:block/giant_beanstalk"}})
    write(f"{A}/blockstates/giant_beanstalk.json", {"variants": {
        "axis=y": {"model": f"{NS}:block/giant_beanstalk"},
        "axis=z": {"model": f"{NS}:block/giant_beanstalk_horizontal", "x": 90},
        "axis=x": {"model": f"{NS}:block/giant_beanstalk_horizontal", "x": 90, "y": 90}}})
    item_def("giant_beanstalk", f"{NS}:block/giant_beanstalk")
    simple_state("giant_beanstalk_root", f"{NS}:block/giant_beanstalk")

    # Beanstalk Leaf: a leaf slab (the steps of the staircase).
    leaf = {"bottom": f"{NS}:block/beanstalk_leaf", "top": f"{NS}:block/beanstalk_leaf", "side": f"{NS}:block/beanstalk_leaf_side"}
    write(f"{A}/models/block/beanstalk_leaf.json", {"parent": "minecraft:block/slab", "textures": leaf})
    write(f"{A}/models/block/beanstalk_leaf_top.json", {"parent": "minecraft:block/slab_top", "textures": leaf})
    write(f"{A}/models/block/beanstalk_leaf_double.json", {"parent": "minecraft:block/cube_column", "textures": {
        "end": f"{NS}:block/beanstalk_leaf", "side": f"{NS}:block/beanstalk_leaf_side"}})
    write(f"{A}/blockstates/beanstalk_leaf.json", {"variants": {
        "type=bottom": {"model": f"{NS}:block/beanstalk_leaf"}, "type=top": {"model": f"{NS}:block/beanstalk_leaf_top"},
        "type=double": {"model": f"{NS}:block/beanstalk_leaf_double"}}})
    item_def("beanstalk_leaf", f"{NS}:block/beanstalk_leaf")

    # Cloud Teleport: a one-pixel pad with an animated spiral (textures/block/cloud_teleport.png + .mcmeta) that glows.
    t = f"{NS}:block/cloud_teleport"
    write(f"{A}/models/block/cloud_teleport.json", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"particle": t, "pad": t, "edge": f"{NS}:block/cloud_teleport_edge"},
        "elements": [{"from": [0, 0, 0], "to": [16, 1, 16], "light_emission": 15, "faces": {
            "up": {"uv": [0, 0, 16, 16], "texture": "#pad"},
            "down": {"uv": [0, 0, 16, 16], "texture": "#edge", "cullface": "down"},
            "north": {"uv": [0, 15, 16, 16], "texture": "#edge"}, "south": {"uv": [0, 15, 16, 16], "texture": "#edge"},
            "east": {"uv": [0, 15, 16, 16], "texture": "#edge"}, "west": {"uv": [0, 15, 16, 16], "texture": "#edge"}}}]})
    simple_state("cloud_teleport")
    item_def("cloud_teleport", f"{NS}:block/cloud_teleport")


def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds until original recordings exist. The Giant: a low, slow voice.
    sounds["entity.giant.ambient"] = ev([f"minecraft:mob/ravager/idle{i}" for i in (1, 2, 3)], "giant.ambient", 0.55)
    sounds["entity.giant.hurt"] = ev([f"minecraft:mob/ravager/hurt{i}" for i in (1, 2, 3)], "giant.hurt", 0.6)
    sounds["entity.giant.death"] = ev(["minecraft:mob/ravager/death1", "minecraft:mob/ravager/death2"], "giant.death", 0.5)
    # Wind over the clouds (revival proposal): the elytra's rushing air, slowed down and quiet, now and then.
    sounds["ambient.clouds.wind"] = ev(["minecraft:item/elytra/elytra_loop"], "clouds.wind", 0.55, 0.35)
    write(path, sounds)


# =================================================================== loot
def gen_loot():
    for b in ("cloud_block", "mysterious_bean", "giant_beanstalk"):
        write(f"{D}/loot_table/blocks/{b}.json", drop_self(b))
    root = drop_self("giant_beanstalk")
    root["random_sequence"] = f"{NS}:blocks/giant_beanstalk_root"
    write(f"{D}/loot_table/blocks/giant_beanstalk_root.json", root)
    write(f"{D}/loot_table/blocks/beanstalk_leaf.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/beanstalk_leaf", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": ns("beanstalk_leaf"), "functions": [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{"condition": "minecraft:block_state_property",
             "block": ns("beanstalk_leaf"), "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]}]}]})

    # The Giant (revival choice): leather from its vest and a few bones.
    def pool(item, lo, hi):
        return {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}, "add": False},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}]}]}
    write(f"{D}/loot_table/entities/giant.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/giant",
        "pools": [pool("minecraft:leather", 1.0, 3.0), pool("minecraft:bone", 0.0, 2.0)]})

    # The Wizard Tower's double chest: one half rolls the usual tower loot, the other ("wizard_tower_treasure") rolls
    # the same loot plus one Mysterious Bean, always (the project owner's proposal: the bean as the tower's special reward).
    base = json.load(open(f"{D}/loot_table/chests/wizard_tower.json", encoding="utf-8"))
    base["random_sequence"] = f"{NS}:chests/wizard_tower_treasure"
    base["pools"].append({"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": ns("mysterious_bean")}]})
    write(f"{D}/loot_table/chests/wizard_tower_treasure.json", base)


# =================================================================== recipes
def gen_recipes():
    # The project owner's proposal: bone meal, an Ent Heart and Blue Mushrooms. Revival amounts: the heart in the
    # middle, bone meal on the edges and blue mushrooms in the corners; it makes one fertilizer.
    shaped("special_fertilizer", ["MBM", "BHB", "MBM"], {"M": "blue_mushroom", "B": "minecraft:bone_meal", "H": "ent_heart"},
           "special_fertilizer", 1, "misc")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("block", "minecraft", "mineable/axe", n("giant_beanstalk", "giant_beanstalk_root"))
    tag("block", "minecraft", "mineable/hoe", n("beanstalk_leaf"))
    tag("block", "minecraft", "mineable/shovel", n("cloud_block"))
    tag("block", "minecraft", "slabs", n("beanstalk_leaf"))
    tag("item", "minecraft", "slabs", n("beanstalk_leaf"))
    tag("block", "minecraft", "dragon_immune", n("cloud_teleport"))
    tag("block", "minecraft", "wither_immune", n("cloud_teleport"))
    tag("block", "c", "relocation_not_supported", n("cloud_teleport", "giant_beanstalk_root"))
    tag("worldgen/biome", NS, "is_cloud", n("clouds"))


# =================================================================== worldgen
def noise(name, xz=1.0, y=0.0):
    return {"type": "minecraft:noise", "noise": ns(name), "xz_scale": xz, "y_scale": y}


def add(a, b):
    return {"type": "minecraft:add", "argument1": a, "argument2": b}


def mul(a, b):
    return {"type": "minecraft:mul", "argument1": a, "argument2": b}


def dmin(a, b):
    return {"type": "minecraft:min", "argument1": a, "argument2": b}


def dmax(a, b):
    return {"type": "minecraft:max", "argument1": a, "argument2": b}


def clamp(x, lo, hi):
    return {"type": "minecraft:clamp", "input": x, "min": lo, "max": hi}


def dabs(x):
    return {"type": "minecraft:abs", "argument": x}


def cache2d(x):
    return {"type": "minecraft:cache_2d", "argument": x}


Y = {"type": "minecraft:y_clamped_gradient", "from_y": 0, "to_y": 256, "from_value": 0.0, "to_value": 256.0}


def slab(top, bottom, top_soft, bottom_soft):
    """Positive between bottom and top: min((top - y) / top_soft, (y - bottom) / bottom_soft)."""
    return dmin(mul(add(top, mul(Y, -1.0)), 1.0 / top_soft), mul(add(Y, mul(bottom, -1.0)), 1.0 / bottom_soft))


def terrain():
    """
    Density of the cloud terrain (positive = Cloud Block):
    - mass: where a large, slow 2D noise is positive there is a cloud mass. Its top is around Y 128 (higher for bigger
      masses, up to about Y 190) and its underside around Y 104 (deeper for bigger masses), so big masses are tall,
      monumental blocks of cloud; the mass noise also makes their edges steep walls.
    - hollows: a 3D noise carves big rounded cavities out of the masses; where they break through the sides or the top
      they leave arches, windows and overhangs, and the sky shows through the terrain.
    - isles: two layers of small separate platforms (around Y 168 and Y 70), floating apart from the masses.
    """
    m = cache2d(add(mul(noise("cloud_mass"), 2.6), -0.15))
    m_pos = clamp(m, 0.0, 1.0)
    top = cache2d(add(add(128.0, mul(noise("cloud_top"), 34.0)), mul(m_pos, 26.0)))
    bottom = cache2d(add(add(104.0, mul(dabs(noise("cloud_base")), -26.0)), mul(m_pos, -22.0)))
    mass = dmin(slab(top, bottom, 5.0, 8.0), mul(m, 6.0))
    hollow = mul(dmax(add(noise("cloud_hollow", 1.0, 1.4), -0.28), 0.0), 14.0)
    mass = add(mass, mul(hollow, -1.0))

    def isles(noise_scale, height, offset):
        mask = cache2d(add(mul(noise("cloud_isle", noise_scale), 3.0), offset))
        h = cache2d(add(height, mul(noise("cloud_top", 2.0), 8.0)))
        return dmin(slab(add(h, 3.0), add(add(h, -3.0), mul(clamp(mask, 0.0, 1.0), -4.0)), 1.5, 2.0), mul(mask, 4.0))
    final = dmax(dmax(mass, isles(1.0, 168.0, -1.1)), isles(1.3, 70.0, -1.25))
    return {"type": "minecraft:interpolated", "argument": final}, top


def gen_worldgen():
    for name, first, amps in (("cloud_mass", -8, [1.0, 1.0, 0.5]), ("cloud_top", -7, [1.0, 0.5, 0.25]), ("cloud_base", -6, [1.0, 0.5]),
                              ("cloud_hollow", -5, [1.0, 0.6, 0.3]), ("cloud_isle", -4, [1.0, 0.5])):
        write(f"{W}/noise/{name}.json", {"firstOctave": first, "amplitudes": amps})
    final, top = terrain()
    zero = 0.0
    write(f"{W}/noise_settings/{CLOUD_DIM}.json", {
        "aquifers_enabled": False,
        "default_block": {"Name": ns("cloud_block")},
        "default_fluid": {"Name": "minecraft:air"},
        "disable_mob_generation": False,
        "legacy_random_source": False,
        "noise": {"height": 256, "min_y": 0, "size_horizontal": 1, "size_vertical": 1},
        "noise_router": {"barrier": zero, "continents": zero, "depth": zero, "erosion": zero, "final_density": final,
                         "fluid_level_floodedness": zero, "fluid_level_spread": zero, "lava": zero, "preliminary_surface_level": top,
                         "ridges": zero, "temperature": zero, "vegetation": zero, "vein_gap": zero, "vein_ridged": zero, "vein_toggle": zero},
        "ore_veins_enabled": False,
        "sea_level": 0,
        "spawn_target": [],
        "surface_rule": {"type": "minecraft:sequence", "sequence": []}})

    sky = {
        "minecraft:visual/sky_color": "#8ccaff", "minecraft:visual/fog_color": "#e6f4ff", "minecraft:visual/water_fog_color": "#9fc8e8",
        "minecraft:visual/cloud_color": "#ffffffff",
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.meadow"}},
        # Light white specks drifting in the air (revival proposal).
        "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:dust", "color": 0xFFFFFF, "scale": 0.6}, "probability": 0.002}],
        # Wind now and then (revival proposal).
        "minecraft:audio/ambient_sounds": {"additions": {"sound": f"{NS}:ambient.clouds.wind", "tick_chance": 0.004}},
    }
    write(f"{D}/dimension_type/{CLOUD_DIM}.json", {
        "ambient_light": 0.1, "coordinate_scale": 1.0, "default_clock": "minecraft:overworld", "has_ceiling": False,
        "has_ender_dragon_fight": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0, "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "timelines": "#minecraft:in_overworld",
        "attributes": dict(sky, **{
            "minecraft:gameplay/bed_rule": {"can_set_spawn": "always", "can_sleep": "when_dark", "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
            "minecraft:gameplay/respawn_anchor_works": False,
            "minecraft:visual/ambient_light_color": "#ffffff",
            # Vanilla clouds drift far below the cloud masses, like a sea of clouds under the land.
            "minecraft:visual/cloud_height": 40.0})})
    write(f"{D}/dimension/{CLOUD_DIM}.json", {"type": f"{NS}:{CLOUD_DIM}", "generator": {"type": "minecraft:noise", "settings": f"{NS}:{CLOUD_DIM}",
        "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:clouds"}}})

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    # As in the original: one biome, nothing generated on it, the Giant as its only creature, alone.
    write(f"{W}/biome/clouds.json", {
        "attributes": sky,
        "carvers": [],
        "downfall": 0.0,
        "effects": {"foliage_color": "#a8d8a0", "grass_color": "#a8d8a0", "water_color": "#9fc8e8"},
        "features": [[] for _ in range(11)],
        "has_precipitation": False,
        "creature_spawn_probability": 0.03,
        "spawn_costs": {},
        "spawners": {"ambient": [], "axolotls": [], "misc": [], "monster": [], "underground_water_creature": [], "water_ambient": [],
                     "water_creature": [], "creature": [spawn("giant", 1, 1, 1)]},
        "temperature": 0.5})


# =================================================================== advancements
def gen_advancements():
    adv("a_mysterious_bean", "land_of_fantastic_things", "mysterious_bean", "task", {"bean": has("mysterious_bean")})
    adv("special_fertilizer", "a_mysterious_bean", "special_fertilizer", "task", {"fertilizer": has("special_fertilizer")})
    adv("up_the_beanstalk", "special_fertilizer", "giant_beanstalk", "goal", {"grew": {"trigger": "minecraft:impossible"}})
    adv("above_the_clouds", "up_the_beanstalk", "cloud_block", "goal", {"enter": {
        "trigger": "minecraft:changed_dimension", "conditions": {"to": f"{NS}:{CLOUD_DIM}"}}})
    adv("the_bigger_they_are", "above_the_clouds", "giant_spawn_egg", "challenge", {"kill": {
        "trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns("giant")}}]}}},
        rewards={"experience": 100})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
