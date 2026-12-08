#!/usr/bin/env python3
"""1.0.0 data, part 5: the Aero Gardens (Jardins Aero), the digital dimension behind the Gateway Computer.

Blocks (white and cyan tiles, light metal, glass, lamps, white wood and green leaves, Pale Bloom, Broadleaf,
Bubble Bloom crop), the systems (Suspended Current, Transit Pad, Irrigation Unit, Tower Control Panel, barrier,
Return Terminal, Data Gateway field), items (Bubble Bloom, seeds, Bubble Gel, spawn eggs), the dimension itself
(gentle green hills, clear lakes, deep blue sky, big clouds), its biome, trees and plants, the Suspended Waterway
feature, the Glass Garden and Aquarium Tower structures, loot, recipes, tags, sounds and advancements.

Called by tools/gen_resources.py after gen_alloy_armor. Templates: tools/gen_aero_structures.py.
"""
import json
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, state, tag, shaped, shapeless, has, drop_self
from gen_stage11 import b, model, entry, pool, table, chance, count_fn, tree
from gen_stage11b import facing_state, orientable

W = f"{D}/worldgen"
DIM = "aero_gardens"
DOLPHIN_FOOD = ["minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish", "minecraft:cooked_cod", "minecraft:cooked_salmon",
                "bubble_bloom"]


# =================================================================== assets
def gen_assets():
    for name in ("aero_tile", "aero_tile_inlay", "aero_metal", "aero_lamp"):
        G.block_cube(name)
    for name in ("aero_glass", "bubble_lamp"):
        model(name, {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": b(name)}})
        simple_state(name)
        item_def(name, b(name))

    # White wood, bright leaves, sapling and the two plants.
    model("aero_log", {"parent": "minecraft:block/cube_column", "textures": {"end": b("aero_log_top"), "side": b("aero_log")}})
    model("aero_log_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": b("aero_log_top"), "side": b("aero_log")}})
    write(f"{A}/blockstates/aero_log.json", {"variants": {
        "axis=x": {"model": b("aero_log_horizontal"), "x": 90, "y": 90}, "axis=y": {"model": b("aero_log")},
        "axis=z": {"model": b("aero_log_horizontal"), "x": 90}}})
    item_def("aero_log", b("aero_log"))
    model("aero_leaves", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout_mipped", "textures": {"all": b("aero_leaves")}})
    simple_state("aero_leaves")
    item_def("aero_leaves", b("aero_leaves"))
    for p in ("aero_sapling", "pale_bloom", "broadleaf"):
        model(p, {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": b(p)}})
        simple_state(p)
        flat_item(p, f"block/{p}")
    for s in range(4):
        model(f"bubble_bloom_stage{s}", {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
                                         "textures": {"crop": b(f"bubble_bloom_stage{s}")}})
    write(f"{A}/blockstates/bubble_bloom_crop.json", {"variants": {f"age={a}": {"model": b(f"bubble_bloom_stage{a}")} for a in range(4)}})
    for it in ("bubble_bloom_seeds", "bubble_bloom", "bubble_gel"):
        flat_item(it)
    for e in ("aero_dolphin", "aero_fish", "bubble_glider", "aero_assistant"):
        flat_item(f"{e}_spawn_egg")

    # Suspended Current: translucent moving water, its flow arrows along the model's "up"; rotated like an end rod.
    model("suspended_current", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
        "textures": {"particle": b("suspended_current"), "flow": b("suspended_current"), "end": b("suspended_current_end")},
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "shade": False, "faces": {
            "down": {"uv": [0, 0, 16, 16], "texture": "#end", "cullface": "down"},
            "up": {"uv": [0, 0, 16, 16], "texture": "#end", "cullface": "up"},
            "north": {"uv": [0, 0, 16, 16], "texture": "#flow", "cullface": "north"},
            "south": {"uv": [0, 0, 16, 16], "texture": "#flow", "cullface": "south"},
            "east": {"uv": [0, 0, 16, 16], "texture": "#flow", "cullface": "east"},
            "west": {"uv": [0, 0, 16, 16], "texture": "#flow", "cullface": "west"}}}]})
    rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    write(f"{A}/blockstates/suspended_current.json", {"variants": {
        f"facing={f}": dict({"model": b("suspended_current")}, **r) for f, r in rot.items()}})
    item_def("suspended_current", b("suspended_current"))

    # Data Gateway: a shimmering translucent field (two blocks high in front of a terminal).
    model("data_gateway", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
        "textures": {"particle": b("data_gateway"), "field": b("data_gateway")},
        "elements": [{"from": [1, 0, 1], "to": [15, 16, 15], "shade": False, "faces": {
            f: {"uv": [1, 0, 15, 16] if f not in ("up", "down") else [1, 1, 15, 15], "texture": "#field"}
            for f in ("north", "south", "east", "west", "up", "down")}}]})
    simple_state("data_gateway")

    # Transit Pad: a low white plinth with a glowing ring; the arrow on top shows up or down.
    for mode in ("up", "down"):
        model(f"transit_pad_{mode}", {"parent": "minecraft:block/block", "textures": {
            "particle": b("aero_tile"), "top": b(f"transit_pad_{mode}"), "side": b("transit_pad_side"), "bottom": b("aero_tile")},
            "elements": [{"from": [0, 0, 0], "to": [16, 4, 16], "faces": {
                "down": {"uv": [0, 0, 16, 16], "texture": "#bottom", "cullface": "down"},
                "up": {"uv": [0, 0, 16, 16], "texture": "#top"},
                "north": {"uv": [0, 12, 16, 16], "texture": "#side", "cullface": "north"},
                "south": {"uv": [0, 12, 16, 16], "texture": "#side", "cullface": "south"},
                "east": {"uv": [0, 12, 16, 16], "texture": "#side", "cullface": "east"},
                "west": {"uv": [0, 12, 16, 16], "texture": "#side", "cullface": "west"}}}]})
    write(f"{A}/blockstates/transit_pad.json", {"variants": {f"mode={m}": {"model": b(f"transit_pad_{m}")} for m in ("up", "down")}})
    item_def("transit_pad", b("transit_pad_up"))

    # Irrigation Unit: its side shows the condition (empty slot, dry gauge, running water).
    for c in ("working", "dry", "missing_part"):
        model(f"irrigation_unit_{c}", {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "side": b(f"irrigation_unit_{c}"), "top": b("irrigation_unit_top"), "bottom": b("aero_metal")}})
    write(f"{A}/blockstates/irrigation_unit.json", {"variants": {f"condition={c}": {"model": b(f"irrigation_unit_{c}")}
                                                                  for c in ("working", "dry", "missing_part")}})
    item_def("irrigation_unit", b("irrigation_unit_working"))

    # Tower Control Panel and Return Terminal: front screens on light metal.
    for on in ("true", "false"):
        orientable(f"tower_control_panel_{'online' if on == 'true' else 'offline'}",
                   f"tower_control_panel_{'online' if on == 'true' else 'offline'}", "aero_metal", "aero_tile")
    facing_state("tower_control_panel", {f"online={on}": f"tower_control_panel_{'online' if on == 'true' else 'offline'}" for on in ("true", "false")})
    item_def("tower_control_panel", b("tower_control_panel_offline"))
    orientable("return_terminal", "return_terminal", "return_terminal_side", "aero_tile")
    facing_state("return_terminal", {"": "return_terminal"})
    item_def("return_terminal", b("return_terminal"))

    # Barrier: a translucent cyan light wall while closed; only a faint frame once open.
    for o in ("open", "closed"):
        model(f"aero_barrier_{o}", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                    "textures": {"all": b(f"aero_barrier_{o}")}})
    write(f"{A}/blockstates/aero_barrier.json", {"variants": {"open=false": {"model": b("aero_barrier_closed")},
                                                              "open=true": {"model": b("aero_barrier_open")}}})
    item_def("aero_barrier", b("aero_barrier_closed"))


# =================================================================== sounds
def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(events, subtitle, pitch, volume=1.0):
        # Provisional: vanilla sound events, re-pitched, until original recordings exist.
        return {"subtitle": f"subtitles.{NS}.{subtitle}",
                "sounds": [{"name": e, "type": "event", "pitch": pitch, "volume": volume} for e in events]}
    sounds["entity.aero_dolphin.ambient"] = ev(["minecraft:entity.dolphin.ambient", "minecraft:entity.dolphin.ambient_water"], "aero_dolphin.ambient", 1.15)
    sounds["entity.aero_dolphin.hurt"] = ev(["minecraft:entity.dolphin.hurt"], "aero_dolphin.hurt", 1.1)
    sounds["entity.aero_dolphin.death"] = ev(["minecraft:entity.dolphin.death"], "aero_dolphin.death", 1.1)
    sounds["entity.aero_dolphin.play"] = ev(["minecraft:entity.dolphin.play"], "aero_dolphin.play", 1.2)
    sounds["entity.aero_dolphin.tired"] = ev(["minecraft:entity.dolphin.splash"], "aero_dolphin.tired", 0.8, 0.6)
    sounds["entity.aero_fish.ambient"] = ev(["minecraft:entity.tropical_fish.flop"], "aero_fish.ambient", 1.6, 0.25)
    sounds["entity.aero_fish.hurt"] = ev(["minecraft:entity.tropical_fish.hurt"], "aero_fish.hurt", 1.3)
    sounds["entity.aero_fish.death"] = ev(["minecraft:entity.tropical_fish.death"], "aero_fish.death", 1.3)
    sounds["entity.bubble_glider.ambient"] = ev(["minecraft:block.bubble_column.upwards_ambient"], "bubble_glider.ambient", 1.3, 0.4)
    sounds["entity.bubble_glider.hurt"] = ev(["minecraft:entity.squid.hurt"], "bubble_glider.hurt", 1.5)
    sounds["entity.bubble_glider.death"] = ev(["minecraft:entity.squid.death"], "bubble_glider.death", 1.5)
    sounds["entity.bubble_glider.gel"] = ev(["minecraft:item.bottle.fill"], "bubble_glider.gel", 1.3)
    sounds["entity.aero_assistant.ambient"] = ev(["minecraft:block.note_block.chime"], "aero_assistant.ambient", 1.4, 0.5)
    sounds["entity.aero_assistant.hurt"] = ev(["minecraft:block.note_block.bit"], "aero_assistant.hurt", 0.8)
    sounds["entity.aero_assistant.death"] = ev(["minecraft:block.beacon.deactivate"], "aero_assistant.death", 1.5)
    sounds["entity.transit_bubble.pop"] = ev(["minecraft:block.bubble_column.bubble_pop"], "transit_bubble.pop", 0.8)
    # Water, wind, distant creature calls and soft electronic chimes.
    sounds["ambient.aero_gardens.additions"] = ev(["minecraft:block.amethyst_block.chime", "minecraft:block.note_block.chime",
        "minecraft:block.bubble_column.upwards_ambient", "minecraft:entity.dolphin.ambient", "minecraft:block.water.ambient"],
        "aero_gardens.ambient", 1.1, 0.35)
    write(path, sounds)


# =================================================================== loot
def gen_loot():
    for blk in ("aero_tile", "aero_tile_inlay", "aero_metal", "aero_lamp", "bubble_lamp", "aero_log", "aero_sapling", "pale_bloom",
                "transit_pad", "irrigation_unit", "tower_control_panel"):
        write(f"{D}/loot_table/blocks/{blk}.json", drop_self(blk))
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    shears = {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}
    shears_or_silk = {"condition": "minecraft:any_of", "terms": [shears, silk]}
    table("blocks/aero_glass", "block", [pool(1.0, [entry("aero_glass")], conditions=[silk])])
    table("blocks/broadleaf", "block", [pool(1.0, [entry("broadleaf")], conditions=[shears])])
    fortune = lambda chances: {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": chances}
    table("blocks/aero_leaves", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [
            entry("aero_leaves", conditions=[shears_or_silk]),
            entry("aero_sapling", conditions=[{"condition": "minecraft:survives_explosion"}, fortune([0.05, 0.0625, 0.083333336, 0.1])])]}]),
        pool(1.0, [entry("minecraft:stick", 1.0, 2.0, conditions=[fortune([0.02, 0.022222223, 0.025, 0.033333335, 0.1])])],
             conditions=[{"condition": "minecraft:inverted", "term": shears_or_silk}])])
    ripe = {"condition": "minecraft:block_state_property", "block": ns("bubble_bloom_crop"), "properties": {"age": "3"}}
    decay = {"function": "minecraft:explosion_decay"}
    table("blocks/bubble_bloom_crop", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [entry("bubble_bloom", 1.0, 2.0, extra=[decay], conditions=[ripe]),
                                                                    entry("bubble_bloom_seeds")]}]),
        pool(1.0, [entry("bubble_bloom_seeds", 1.0, 2.0, extra=[decay])], conditions=[ripe])])
    # The creatures drop nothing: gel is gathered from living gliders, and the dolphins and fish are friends.
    for e in ("aero_dolphin", "aero_fish", "bubble_glider", "aero_assistant"):
        table(f"entities/{e}", "entity", [])

    # Chests (revival numbers).
    table("chests/glass_garden", "chest", [
        pool(4.0, [entry("bubble_bloom_seeds", 2.0, 4.0, weight=5), entry("bubble_bloom", 1.0, 3.0, weight=4),
                   entry("minecraft:bone_meal", 2.0, 6.0, weight=4), entry("pale_bloom", 1.0, 3.0, weight=3),
                   entry("aero_sapling", 1.0, 2.0, weight=3), entry("bubble_gel", 1.0, 2.0, weight=2),
                   entry("minecraft:glass_bottle", 1.0, 3.0, weight=3)], lo=2.0),
        pool(1.0, [entry("circuit_board", weight=3), entry("minecraft:water_bucket", weight=2)], conditions=[chance(0.6)])])
    table("chests/aquarium_tower", "chest", [
        pool(5.0, [entry("bubble_gel", 2.0, 5.0, weight=5), entry("bubble_bloom", 2.0, 4.0, weight=4),
                   entry("minecraft:prismarine_crystals", 2.0, 6.0, weight=4), entry("minecraft:emerald", 1.0, 4.0, weight=4),
                   entry("minecraft:diamond", 1.0, 2.0, weight=2), entry("minecraft:heart_of_the_sea", weight=1),
                   entry("minecraft:experience_bottle", 2.0, 5.0, weight=3), entry("minecraft:ender_pearl", 1.0, 3.0, weight=3),
                   entry("transit_pad", 2.0, 4.0, weight=3), entry("bubble_lamp", 2.0, 4.0, weight=3),
                   entry("energy_cell", weight=2)], lo=3.0),
        pool(1.0, [entry("suspended_current", 2.0, 4.0)], conditions=[chance(0.35)])])


# =================================================================== recipes
def gen_recipes():
    shaped("aero_tile", ["CQ", "QC"], {"C": "minecraft:calcite", "Q": "minecraft:quartz_block"}, "aero_tile", 4, "building")
    shaped("aero_tile_inlay", ["TTT", "TDT", "TTT"], {"T": "aero_tile", "D": "minecraft:cyan_dye"}, "aero_tile_inlay", 8, "building")
    shaped("aero_metal", [" T ", "TIT", " T "], {"T": "aero_tile", "I": "minecraft:iron_ingot"}, "aero_metal", 4, "building")
    shaped("aero_glass", ["GGG", "GDG", "GGG"], {"G": "minecraft:glass", "D": "minecraft:light_blue_dye"}, "aero_glass", 8, "building")
    shaped("aero_lamp", [" T ", "TGT", " T "], {"T": "aero_tile", "G": "minecraft:glowstone"}, "aero_lamp", 2, "building")
    shaped("bubble_lamp", [" G ", "GBG", " G "], {"G": "aero_glass", "B": "bubble_gel"}, "bubble_lamp", 2, "building")
    shaped("transit_pad", ["BBB", "TPT"], {"B": "bubble_gel", "T": "aero_tile", "P": "minecraft:ender_pearl"}, "transit_pad", 2, "misc")
    shaped("irrigation_unit", ["MGM", "MCM", "MMM"], {"M": "aero_metal", "G": "aero_glass", "C": "circuit_board"}, "irrigation_unit", 1, "misc")
    shapeless("bubble_bloom_seeds", ["bubble_bloom"], "bubble_bloom_seeds", 1, "misc")
    shapeless("birch_planks_from_aero_log", ["aero_log"], "minecraft:birch_planks", 4, "building")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("block", "minecraft", "mineable/pickaxe", n("aero_tile", "aero_tile_inlay", "aero_metal", "aero_lamp", "transit_pad",
                                                     "irrigation_unit", "tower_control_panel"))
    tag("block", "minecraft", "needs_stone_tool", n("aero_metal", "tower_control_panel"))
    tag("block", "minecraft", "mineable/axe", n("aero_log"))
    tag("block", "minecraft", "mineable/hoe", n("aero_leaves"))
    tag("block", "minecraft", "logs", n("aero_log")); tag("item", "minecraft", "logs", n("aero_log"))
    tag("block", "minecraft", "logs_that_burn", n("aero_log")); tag("item", "minecraft", "logs_that_burn", n("aero_log"))
    tag("block", "minecraft", "leaves", n("aero_leaves")); tag("item", "minecraft", "leaves", n("aero_leaves"))
    tag("block", "minecraft", "saplings", n("aero_sapling")); tag("item", "minecraft", "saplings", n("aero_sapling"))
    for t in ("small_flowers", "flowers"):
        tag("block", "minecraft", t, n("pale_bloom")); tag("item", "minecraft", t, n("pale_bloom"))
    tag("block", "minecraft", "crops", n("bubble_bloom_crop"))
    tag("block", "minecraft", "maintains_farmland", n("bubble_bloom_crop"))
    tag("block", "minecraft", "replaceable_by_trees", n("broadleaf"))
    tag("block", "minecraft", "impermeable", n("aero_glass", "bubble_lamp"))
    tag("block", "c", "glass_blocks", n("aero_glass")); tag("item", "c", "glass_blocks", n("aero_glass"))
    unbreakable = n("suspended_current", "aero_barrier", "return_terminal", "data_gateway")
    for t in ("dragon_immune", "wither_immune"):
        tag("block", "minecraft", t, unbreakable)
    tag("block", "c", "relocation_not_supported", unbreakable)
    tag("item", NS, "aero_dolphin_food", n(*DOLPHIN_FOOD))
    tag("entity_type", "minecraft", "fall_damage_immune", n("aero_dolphin", "aero_fish", "bubble_glider", "aero_assistant"))
    tag("entity_type", "minecraft", "can_breathe_under_water", n("aero_dolphin", "aero_fish", "bubble_glider", "aero_assistant"))
    tag("worldgen/biome", NS, "is_aero", n(DIM))
    for s in ("glass_garden", "aquarium_tower"):
        tag("worldgen/biome", NS, f"has_structure/{s}", n(DIM))


# =================================================================== worldgen
def noise(name, xz=1.0, y=0.0):
    return {"type": "minecraft:noise", "noise": ns(name), "xz_scale": xz, "y_scale": y}


def add(a, c):
    return {"type": "minecraft:add", "argument1": a, "argument2": c}


def mul(a, c):
    return {"type": "minecraft:mul", "argument1": a, "argument2": c}


def clamp(x, lo, hi):
    return {"type": "minecraft:clamp", "input": x, "min": lo, "max": hi}


def cache2d(x):
    return {"type": "minecraft:cache_2d", "argument": x}


Y = {"type": "minecraft:y_clamped_gradient", "from_y": 0, "to_y": 256, "from_value": 0.0, "to_value": 256.0}
SEA_LEVEL = 63


def surface():
    """
    Height of the ground (revival design): open, gentle green hills around Y 70, swells of about 12 blocks, small
    ripples, and lake basins where the lake noise is high; basins sink below the sea level (Y 63) and fill with
    clear water, from small ponds to wide lakes with sandy shores.
    """
    hills = mul(noise("aero_hills"), 12.0)
    ripples = mul(noise("aero_ripples"), 2.5)
    lakes = mul(clamp(add(noise("aero_lakes"), -0.22), 0.0, 0.5), 36.0)
    return cache2d(add(add(add(71.0, hills), ripples), mul(lakes, -1.0)))


def gen_worldgen():
    for name, first, amps in (("aero_hills", -8, [1.0, 0.5, 0.25]), ("aero_ripples", -5, [1.0, 0.5]), ("aero_lakes", -7, [1.0, 0.4])):
        write(f"{W}/noise/{name}.json", {"firstOctave": first, "amplitudes": amps})
    top = surface()
    final = {"type": "minecraft:interpolated", "argument": mul(add(top, mul(Y, -1.0)), 0.16)}
    zero = 0.0

    def block(name):
        return {"type": "minecraft:block", "result_state": {"Name": name}}

    def cond(c, then):
        return {"type": "minecraft:condition", "if_true": c, "then_run": then}

    def seq(*rules):
        return {"type": "minecraft:sequence", "sequence": list(rules)}
    floor = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor", "add_surface_depth": False, "secondary_depth_range": 0}
    under = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor", "add_surface_depth": True, "secondary_depth_range": 0}
    dry = {"type": "minecraft:water", "offset": -1, "surface_depth_multiplier": 0, "add_stone_depth": False}
    high = {"type": "minecraft:y_above", "anchor": {"absolute": SEA_LEVEL + 1}, "surface_depth_multiplier": 0, "add_stone_depth": False}
    bedrock = {"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor",
               "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}
    # The Corrupted Sector (part 6) has its own ground: dark turf with patches of oversaturated grass and grey shores.
    import gen_corrupted
    corrupted = {"type": "minecraft:biome", "biome_is": [f"{NS}:{gen_corrupted.BIOME}"]}
    rule = seq(cond(bedrock, block("minecraft:bedrock")),
               cond(corrupted, gen_corrupted.surface_rule(floor, under, dry, high)),
               cond(floor, seq(cond(dry, seq(cond(high, block("minecraft:grass_block")), block("minecraft:sand"))), block("minecraft:sand"))),
               cond(under, seq(cond(high, block("minecraft:dirt")), block("minecraft:sand"))))
    write(f"{W}/noise_settings/{DIM}.json", {
        "aquifers_enabled": False,
        "default_block": {"Name": "minecraft:stone"},
        "default_fluid": {"Name": "minecraft:water", "Properties": {"level": "0"}},
        "disable_mob_generation": False,
        "legacy_random_source": False,
        "noise": {"height": 256, "min_y": 0, "size_horizontal": 1, "size_vertical": 2},
        "noise_router": {"barrier": zero, "continents": zero, "depth": zero, "erosion": zero, "final_density": final,
                         "fluid_level_floodedness": zero, "fluid_level_spread": zero, "lava": zero, "preliminary_surface_level": top,
                         "ridges": zero, "temperature": gen_corrupted.corruption_density(), "vegetation": zero, "vein_gap": zero, "vein_ridged": zero, "vein_toggle": zero},
        "ore_veins_enabled": False,
        "sea_level": SEA_LEVEL,
        "spawn_target": [],
        "surface_rule": rule})

    sky = {
        # A deep, saturated blue overhead, a pale cyan haze at the horizon and bright white clouds.
        "minecraft:visual/sky_color": "#2f86f2", "minecraft:visual/fog_color": "#bfeaff", "minecraft:visual/water_fog_color": "#4fd2f0",
        "minecraft:visual/cloud_color": "#ffffffff",
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.lush_caves"}},
        # Small bubbles drifting and popping in the air (revival proposal).
        "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:dust", "color": 0xC8F6FF, "scale": 0.7}, "probability": 0.0025},
                                               {"particle": {"type": "minecraft:bubble_pop"}, "probability": 0.0006}],
        "minecraft:audio/ambient_sounds": {"additions": {"sound": f"{NS}:ambient.aero_gardens.additions", "tick_chance": 0.006}},
    }
    write(f"{D}/dimension_type/{DIM}.json", {
        "ambient_light": 0.0, "coordinate_scale": 1.0, "default_clock": "minecraft:overworld", "has_ceiling": False,
        "has_ender_dragon_fight": False, "has_skylight": True, "height": 256, "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256, "min_y": 0, "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "max_inclusive": 7, "min_inclusive": 0},
        "timelines": "#minecraft:in_overworld",
        "attributes": dict(sky, **{
            "minecraft:gameplay/bed_rule": {"can_set_spawn": "never", "can_sleep": "when_dark", "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
            "minecraft:gameplay/respawn_anchor_works": False,
            "minecraft:visual/ambient_light_color": "#ffffff",
            # Big clouds, high up.
            "minecraft:visual/cloud_height": 160.0})})
    write(f"{D}/dimension/{DIM}.json", {"type": f"{NS}:{DIM}", "generator": {"type": "minecraft:noise", "settings": f"{NS}:{DIM}",
        "biome_source": gen_corrupted.biome_source(DIM)}})

    # --- Trees and plants ------------------------------------------------------------------------------------------
    aero_tree = tree({"type": "minecraft:simple_state_provider", "state": state("aero_log", axis="y")}, ns("aero_leaves"), 5, 2, [])
    aero_tree["config"]["foliage_placer"] = {"type": "minecraft:blob_foliage_placer", "radius": 3, "offset": 0, "height": 3}
    write(f"{W}/configured_feature/aero_tree.json", aero_tree)
    write(f"{W}/placed_feature/aero_trees.json", {"feature": f"{NS}:aero_tree", "placement": [
        {"type": "minecraft:count", "count": {"type": "minecraft:weighted_list", "distribution": [
            {"data": 0, "weight": 3}, {"data": 1, "weight": 3}, {"data": 2, "weight": 1}]}},
        {"type": "minecraft:in_square"}, {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
        {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
        {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive",
            "state": {"Name": ns("aero_sapling"), "Properties": {"stage": "0"}}}},
        {"type": "minecraft:biome"}]})
    air_and_survives = lambda s: {"type": "minecraft:all_of", "predicates": [
        {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"}, {"type": "minecraft:would_survive", "state": s}]}
    write(f"{W}/configured_feature/aero_flowers.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:weighted_state_provider", "entries": [
            {"data": state("pale_bloom"), "weight": 4}, {"data": {"Name": "minecraft:azure_bluet"}, "weight": 1},
            {"data": {"Name": "minecraft:cornflower"}, "weight": 1}]}}})
    write(f"{W}/placed_feature/aero_flowers.json", {"feature": f"{NS}:aero_flowers", "placement": G_scatter(
        12, 5, rarity=2, predicate=air_and_survives(state("pale_bloom")))})
    write(f"{W}/configured_feature/aero_grass.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:weighted_state_provider", "entries": [
            {"data": {"Name": "minecraft:short_grass"}, "weight": 6}, {"data": {"Name": "minecraft:fern"}, "weight": 1}]}}})
    write(f"{W}/placed_feature/aero_grass.json", {"feature": f"{NS}:aero_grass", "placement": [
        {"type": "minecraft:count", "count": 2}] + G_scatter(18, 6, heightmap="WORLD_SURFACE_WG",
        predicate=air_and_survives({"Name": "minecraft:short_grass"}))})
    # Broadleaf only grows right by the water.
    near_water = {"type": "minecraft:any_of", "predicates": [
        {"type": "minecraft:matching_fluids", "offset": o, "fluids": ["minecraft:water"]} for o in ([1, -1, 0], [-1, -1, 0], [0, -1, 1], [0, -1, -1])]}
    write(f"{W}/configured_feature/broadleaf.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:simple_state_provider", "state": state("broadleaf")}}})
    write(f"{W}/placed_feature/broadleaf.json", {"feature": f"{NS}:broadleaf", "placement": [{"type": "minecraft:count", "count": 3}] + G_scatter(
        24, 7, predicate={"type": "minecraft:all_of", "predicates": [air_and_survives(state("broadleaf")), near_water]})})
    # Suspended waterways: a few per region, rare enough to stay landmarks.
    write(f"{W}/configured_feature/suspended_waterway.json", {"type": f"{NS}:suspended_waterway", "config": {}})
    write(f"{W}/placed_feature/suspended_waterways.json", {"feature": f"{NS}:suspended_waterway", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 22}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    ores = [o for o in G.VANILLA_UNDERGROUND if "diamond" not in o and "magma" not in o]
    write(f"{W}/biome/{DIM}.json", {
        "attributes": sky,
        "carvers": [],
        "downfall": 0.6,
        # Vivid, saturated greens and crystal-clear cyan water.
        "effects": {"foliage_color": "#3fd67a", "grass_color": "#5ee868", "water_color": "#33d6ff", "dry_foliage_color": "#a8d870"},
        "features": [[], [], [], [], [f"{NS}:suspended_waterways"], [], ores, [], [],
                     [f"{NS}:aero_trees", f"{NS}:aero_flowers", f"{NS}:aero_grass", f"{NS}:broadleaf"], []],
        "has_precipitation": False,
        "creature_spawn_probability": 0.12,
        "spawn_costs": {},
        "spawners": {
            "ambient": [], "axolotls": [], "misc": [], "monster": [], "underground_water_creature": [], "water_ambient": [],
            "water_creature": [],
            "creature": [spawn("aero_fish", 12, 4, 7), spawn("bubble_glider", 6, 1, 2), spawn("aero_dolphin", 4, 1, 2)]},
        "temperature": 0.8})

    # --- Structures ------------------------------------------------------------------------------------------------
    def jigsaw(name, variants, spacing, salt):
        write(f"{W}/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "beard_thin",
            "start_pool": f"{NS}:{name}/start", "size": 1, "start_height": {"absolute": -1},
            "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
        write(f"{W}/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": w, "element": {
            "element_type": "minecraft:single_pool_element", "location": f"{NS}:{v}", "projection": "rigid", "processors": "minecraft:empty"}}
            for v, w in variants]})
        for freq, (sp, sep) in spacing.items():
            write(f"{W}/structure_set/{name}s_{freq}.json", {
                "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
                "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
                "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": sep, "salt": salt}})
    jigsaw("glass_garden", [("glass_garden_small", 3), ("glass_garden_tall", 2), ("glass_garden_elevated", 2)],
           {"rare": (20, 8), "normal": (12, 5), "common": (8, 3)}, 381724550)
    jigsaw("aquarium_tower", [("aquarium_tower_functional", 1), ("aquarium_tower_restorable", 2)],
           {"rare": (36, 14), "normal": (24, 9), "common": (16, 6)}, 905117263)


def G_scatter(count, spread=6, rarity=None, heightmap="MOTION_BLOCKING", predicate=None):
    import gen_stage8
    return gen_stage8.scatter(count, spread, rarity, heightmap, predicate)


# =================================================================== advancements
def gen_advancements():
    def a(name, parent, icon, frame, criteria, rewards=None):
        G.adv(name, parent, icon, frame, criteria, rewards=rewards)
    done = {"done": {"trigger": "minecraft:impossible"}}
    a("enter_aero_gardens", "gateway_restored", "aero_tile_inlay", "goal", {"enter": {
        "trigger": "minecraft:changed_dimension", "conditions": {"to": f"{NS}:{DIM}"}}})
    # Granted in code: bonding with a dolphin, riding a current, gathering gel, repairing an irrigation unit and
    # bringing an Aquarium Tower back online.
    a("aero_dolphin_bond", "enter_aero_gardens", "aero_dolphin_spawn_egg", "task", done)
    a("ride_the_current", "aero_dolphin_bond", "suspended_current", "task", done)
    a("bubble_gel", "enter_aero_gardens", "bubble_gel", "task", done)
    a("irrigation_restored", "enter_aero_gardens", "irrigation_unit", "task", done)
    a("tower_restored", "enter_aero_gardens", "tower_control_panel", "goal", done, rewards={"experience": 80})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
