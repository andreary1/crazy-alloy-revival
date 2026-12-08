#!/usr/bin/env python3
"""1.0.0 data, part 6: the Corrupted Sector (Setor Corrompido), the damaged second biome of the digital dimension.

The Aero Gardens dimension switches from one fixed biome to a multi-noise source: a low-frequency "corruption"
noise (the router's temperature slot) splits it into calm Aero Gardens and wide Corrupted Sector regions. The
sector keeps the gardens' terrain (so the link stays visible) with its own ground, plants, sky, sounds, creatures,
features and structures: Fragmented Archives, Quarantine Spires (the Administrator's tower) and corrupted ruins
(Aero buildings put through a corruption processor).

Called by tools/gen_resources.py after gen_aero (gen_aero calls the worldgen helpers below for the dimension).
Templates: tools/gen_corrupted_structures.py.
"""
import json
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, state, tag, shaped, shapeless, has, drop_self
from gen_stage11 import b, model, entry, pool, table, chance, tree
from gen_stage11b import facing_state, orientable

W = f"{D}/worldgen"
BIOME = "corrupted_sector"
AERO = "aero_gardens"
# Corruption noise above this value is the Corrupted Sector (about a fifth of the dimension).
THRESHOLD = 0.28
MOBS = ("parasitic_virus", "glitch", "duplicator", "hungry_archive", "quarantine_sentinel", "administrator")


# =================================================================== dimension helpers (used by gen_aero)
def corruption_density():
    return {"type": "minecraft:cache_2d", "argument": {"type": "minecraft:noise", "noise": ns("corruption"), "xz_scale": 1.0, "y_scale": 0.0}}


def biome_source(aero):
    full = [-1.0, 1.0]

    def params(t):
        return {"temperature": t, "humidity": full, "continentalness": full, "erosion": full, "weirdness": full, "depth": 0.0, "offset": 0.0}
    return {"type": "minecraft:multi_noise", "biomes": [
        {"biome": f"{NS}:{aero}", "parameters": params([-1.0, THRESHOLD])},
        {"biome": f"{NS}:{BIOME}", "parameters": params([THRESHOLD, 1.0])}]}


def surface_rule(floor, under, dry, high):
    def block(name):
        return {"type": "minecraft:block", "result_state": {"Name": name}}

    def cond(c, then):
        return {"type": "minecraft:condition", "if_true": c, "then_run": then}

    def seq(*rules):
        return {"type": "minecraft:sequence", "sequence": list(rules)}
    patch = {"type": "minecraft:noise_threshold", "noise": ns("corruption_patches"), "min_threshold": 0.35, "max_threshold": 10.0}
    turf = seq(cond(patch, block(ns("oversaturated_grass"))), block(ns("corrupted_turf")))
    return seq(cond(floor, seq(cond(dry, seq(cond(high, turf), block("minecraft:tuff"))), block("minecraft:tuff"))),
               cond(under, seq(cond(high, block("minecraft:dirt")), block("minecraft:tuff"))))


# =================================================================== assets
def gen_assets():
    for name in ("fault_grid", "null_block", "corrupted_tile"):
        G.block_cube(name)
    for name in ("corrupted_turf", "oversaturated_grass"):
        model(name, {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": b(f"{name}_top"), "side": b(f"{name}_side"), "bottom": b("corrupted_soil")}})
        simple_state(name)
        item_def(name, b(name))
    for h in range(3):
        model(f"corrupted_inlay_{h}", {"parent": "minecraft:block/cube_all", "textures": {"all": b(f"corrupted_inlay_{h}")}})
    write(f"{A}/blockstates/corrupted_inlay.json", {"variants": {f"hue={h}": {"model": b(f"corrupted_inlay_{h}")} for h in range(3)}})
    item_def("corrupted_inlay", b("corrupted_inlay_1"))
    for name in ("corrupted_glass", "frozen_current", "quarantine_field"):
        model(name, {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": b(name)}})
        simple_state(name)
    item_def("corrupted_glass", b("corrupted_glass"))
    item_def("frozen_current", b("frozen_current"))

    model("corrupted_log", {"parent": "minecraft:block/cube_column", "textures": {"end": b("corrupted_log_top"), "side": b("corrupted_log")}})
    model("corrupted_log_horizontal", {"parent": "minecraft:block/cube_column_horizontal",
                                       "textures": {"end": b("corrupted_log_top"), "side": b("corrupted_log")}})
    write(f"{A}/blockstates/corrupted_log.json", {"variants": {
        "axis=x": {"model": b("corrupted_log_horizontal"), "x": 90, "y": 90}, "axis=y": {"model": b("corrupted_log")},
        "axis=z": {"model": b("corrupted_log_horizontal"), "x": 90}}})
    item_def("corrupted_log", b("corrupted_log"))
    model("corrupted_leaves", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout_mipped", "textures": {"all": b("corrupted_leaves")}})
    simple_state("corrupted_leaves")
    item_def("corrupted_leaves", b("corrupted_leaves"))
    for p in ("corrupted_sapling", "static_grass"):
        model(p, {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": b(p)}})
        simple_state(p)
        flat_item(p, f"block/{p}")
    for h in range(3):
        model(f"flicker_bloom_{h}", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": b(f"flicker_bloom_{h}")}})
    write(f"{A}/blockstates/flicker_bloom.json", {"variants": {f"hue={h}": {"model": b(f"flicker_bloom_{h}")} for h in range(3)}})
    flat_item("flicker_bloom", "block/flicker_bloom_0")

    # Fault Platform: one look per state (the mode only changes the timing). Solid and fading are full panels,
    # incoming is a bright outline (where it will appear), off a faint ghost.
    for st in ("solid", "fading", "off", "incoming"):
        model(f"fault_platform_{st}", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                       "textures": {"all": b(f"fault_platform_{st}")}})
    write(f"{A}/blockstates/fault_platform.json", {"variants": {f"state={st}": {"model": b(f"fault_platform_{st}")}
                                                                for st in ("solid", "fading", "off", "incoming")}})
    item_def("fault_platform", b("fault_platform_solid"))
    for o in ("open", "closed"):
        model(f"quarantine_barrier_{o}", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                          "textures": {"all": b(f"quarantine_barrier_{o}")}})
    write(f"{A}/blockstates/quarantine_barrier.json", {"variants": {"open=false": {"model": b("quarantine_barrier_closed")},
                                                                    "open=true": {"model": b("quarantine_barrier_open")}}})
    item_def("quarantine_barrier", b("quarantine_barrier_closed"))

    # Machines: a screen on the front, grey corrupted metal around.
    side, top = "corrupted_machine_side", "corrupted_tile"

    def machine(block, prop, values, item_value):
        for v, tex in values.items():
            orientable(f"{block}_{tex}", f"{block}_{tex}", side, top)
        facing_state(block, {(f"{prop}={v}" if prop else ""): f"{block}_{tex}" for v, tex in values.items()})
        item_def(block, b(f"{block}_{item_value}"))
    machine("fault_stabilizer", "active", {"false": "off", "true": "on"}, "off")
    machine("restoration_station", "restored", {"false": "corrupted", "true": "restored"}, "corrupted")
    machine("archive_panel", "fragments", {str(n): str(n) for n in range(4)}, "0")
    machine("spire_relay", "used", {"false": "off", "true": "on"}, "off")
    machine("admin_console", "status", {s: s for s in ("ready", "active", "maintenance")}, "ready")
    for n in range(4):
        orientable(f"quarantine_gate_{n}", f"quarantine_gate_{n}", side, top)
    orientable("quarantine_gate_open", "quarantine_gate_open", side, top)
    gate = {"open=true": "quarantine_gate_open"}
    gate.update({f"open=false,restored={n}": f"quarantine_gate_{n}" for n in range(4)})
    facing_state("quarantine_gate", gate)
    item_def("quarantine_gate", b("quarantine_gate_0"))

    for it in ("viral_residue", "distortion_fragment", "record_fragment", "stable_core", "interface_alloy_casing", "distortion_module",
               "administration_module", "data_bolt", "quarantine_bolt"):
        flat_item(it)
    for e in MOBS:
        flat_item(f"{e}_spawn_egg")


# =================================================================== sounds
def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(events, subtitle, pitch, volume=1.0):
        # Provisional: vanilla sound events, re-pitched and layered so each enemy has its own signal.
        return {"subtitle": f"subtitles.{NS}.{subtitle}",
                "sounds": [{"name": e, "type": "event", "pitch": pitch, "volume": volume} for e in events]}
    s = sounds
    s["entity.parasitic_virus.ambient"] = ev(["minecraft:entity.silverfish.ambient", "minecraft:block.sculk.spread"], "parasitic_virus.ambient", 1.6, 0.6)
    s["entity.parasitic_virus.hurt"] = ev(["minecraft:entity.silverfish.hurt"], "parasitic_virus.hurt", 1.4)
    s["entity.parasitic_virus.death"] = ev(["minecraft:entity.silverfish.death"], "parasitic_virus.death", 1.3)
    s["entity.parasitic_virus.attach"] = ev(["minecraft:block.sculk_vein.place", "minecraft:entity.slime.attack"], "parasitic_virus.attach", 1.5)
    s["entity.parasitic_virus.detach"] = ev(["minecraft:block.sculk.break"], "parasitic_virus.detach", 1.4)
    s["entity.glitch.ambient"] = ev(["minecraft:block.note_block.bit", "minecraft:block.beacon.ambient"], "glitch.ambient", 0.6, 0.5)
    s["entity.glitch.hurt"] = ev(["minecraft:block.note_block.bit"], "glitch.hurt", 1.8)
    s["entity.glitch.death"] = ev(["minecraft:block.beacon.deactivate"], "glitch.death", 1.8)
    s["entity.glitch.blink"] = ev(["minecraft:entity.enderman.teleport"], "glitch.blink", 1.7, 0.8)
    s["entity.duplicator.ambient"] = ev(["minecraft:block.beacon.ambient"], "duplicator.ambient", 1.5, 0.5)
    s["entity.duplicator.hurt"] = ev(["minecraft:block.amethyst_block.hit"], "duplicator.hurt", 0.8)
    s["entity.duplicator.death"] = ev(["minecraft:block.amethyst_cluster.break"], "duplicator.death", 0.7)
    s["entity.duplicator.project"] = ev(["minecraft:block.respawn_anchor.charge"], "duplicator.project", 1.4)
    s["entity.hungry_archive.ambient"] = ev(["minecraft:block.chest.locked", "minecraft:block.conduit.ambient"], "hungry_archive.ambient", 0.6, 0.5)
    s["entity.hungry_archive.hurt"] = ev(["minecraft:block.copper_bulb.turn_off"], "hungry_archive.hurt", 0.7)
    s["entity.hungry_archive.death"] = ev(["minecraft:block.conduit.deactivate"], "hungry_archive.death", 0.7)
    s["entity.hungry_archive.absorb"] = ev(["minecraft:block.conduit.attack.target"], "hungry_archive.absorb", 1.2)
    s["entity.hungry_archive.fire"] = ev(["minecraft:entity.shulker.shoot"], "hungry_archive.fire", 0.8)
    s["entity.quarantine_sentinel.ambient"] = ev(["minecraft:block.beacon.ambient", "minecraft:entity.iron_golem.step"], "quarantine_sentinel.ambient", 0.7, 0.4)
    s["entity.quarantine_sentinel.hurt"] = ev(["minecraft:entity.iron_golem.hurt"], "quarantine_sentinel.hurt", 1.3)
    s["entity.quarantine_sentinel.death"] = ev(["minecraft:entity.iron_golem.death"], "quarantine_sentinel.death", 1.3)
    s["entity.quarantine_sentinel.scan"] = ev(["minecraft:block.note_block.pling"], "quarantine_sentinel.scan", 0.5, 0.7)
    s["entity.quarantine_sentinel.shoot"] = ev(["minecraft:entity.guardian.attack"], "quarantine_sentinel.shoot", 1.6)
    s["entity.quarantine_sentinel.barrier"] = ev(["minecraft:block.respawn_anchor.set_spawn"], "quarantine_sentinel.barrier", 1.3)
    s["entity.quarantine_sentinel.calm"] = ev(["minecraft:block.beacon.deactivate"], "quarantine_sentinel.calm", 1.2)
    s["entity.administrator.ambient"] = ev(["minecraft:block.conduit.ambient.short", "minecraft:block.beacon.ambient"], "administrator.ambient", 0.5, 0.8)
    s["entity.administrator.hurt"] = ev(["minecraft:entity.iron_golem.damage"], "administrator.hurt", 0.7)
    s["entity.administrator.death"] = ev(["minecraft:block.beacon.deactivate", "minecraft:entity.wither.death"], "administrator.death", 0.6, 0.8)
    s["entity.administrator.command"] = ev(["minecraft:block.note_block.bell"], "administrator.command", 0.5, 1.2)
    s["entity.administrator.sweep"] = ev(["minecraft:entity.warden.sonic_boom"], "administrator.sweep", 1.4, 0.8)
    # Broken melodies, transmission noise and incomplete echoes of the Aero animals.
    s["ambient.corrupted_sector.additions"] = ev(["minecraft:block.note_block.bit", "minecraft:block.note_block.didgeridoo",
        "minecraft:entity.dolphin.ambient", "minecraft:block.beacon.ambient", "minecraft:block.sculk_sensor.clicking"],
        "corrupted_sector.ambient", 0.7, 0.35)
    write(path, sounds)


# =================================================================== loot
def gen_loot():
    for blk in ("corrupted_turf", "oversaturated_grass", "fault_grid", "null_block", "corrupted_tile", "corrupted_inlay", "corrupted_log",
                "corrupted_sapling", "flicker_bloom", "fault_stabilizer", "restoration_station", "quarantine_gate", "archive_panel",
                "spire_relay", "admin_console", "frozen_current"):
        write(f"{D}/loot_table/blocks/{blk}.json", drop_self(blk))
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    shears = {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}
    shears_or_silk = {"condition": "minecraft:any_of", "terms": [shears, silk]}
    table("blocks/corrupted_glass", "block", [pool(1.0, [entry("corrupted_glass")], conditions=[silk])])
    table("blocks/static_grass", "block", [pool(1.0, [entry("static_grass")], conditions=[shears])])
    fortune = lambda chances: {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": chances}
    table("blocks/corrupted_leaves", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [
            entry("corrupted_leaves", conditions=[shears_or_silk]),
            entry("corrupted_sapling", conditions=[{"condition": "minecraft:survives_explosion"}, fortune([0.05, 0.0625, 0.083333336, 0.1])])]}]),
        pool(1.0, [entry("minecraft:stick", 1.0, 2.0, conditions=[fortune([0.02, 0.022222223, 0.025, 0.033333335, 0.1])])],
             conditions=[{"condition": "minecraft:inverted", "term": shears_or_silk}])])

    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    table("entities/parasitic_virus", "entity", [pool(1.0, [entry("viral_residue", 0.0, 1.0, extra=[looting])])])
    table("entities/glitch", "entity", [
        pool(1.0, [entry("distortion_fragment", extra=[looting])], conditions=[killed, chance(0.65)])])
    # Only the original Duplicator drops anything (code skips the loot of copies).
    table("entities/duplicator", "entity", [
        pool(1.0, [entry("viral_residue", 1.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("distortion_fragment")], conditions=[killed, chance(0.35)])])
    table("entities/hungry_archive", "entity", [
        pool(1.0, [entry("viral_residue", 1.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("record_fragment")], conditions=[killed, chance(0.4)])])
    table("entities/quarantine_sentinel", "entity", [
        pool(1.0, [entry("aero_metal", 0.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("circuit_board")], conditions=[killed, chance(0.12)])])
    table("entities/administrator", "entity", [
        pool(1.0, [entry("administration_module")]),
        pool(1.0, [entry("distortion_fragment", 3.0, 5.0)]),
        pool(1.0, [entry("stable_core", 1.0, 2.0)]),
        pool(1.0, [entry("minecraft:diamond", 2.0, 4.0)])])
    table("entities/glitch_echo", "entity", [])

    # Chests (revival numbers). Each archive cache always holds one Record Fragment.
    table("chests/fragmented_archive_cache", "chest", [
        pool(1.0, [entry("record_fragment")]),
        pool(3.0, [entry("viral_residue", 1.0, 3.0, weight=4), entry("aero_metal", 1.0, 3.0, weight=3), entry("minecraft:paper", 2.0, 5.0, weight=4),
                   entry("minecraft:redstone", 2.0, 6.0, weight=3), entry("circuit_board", weight=2), entry("minecraft:glow_ink_sac", 1.0, 2.0, weight=2)],
             lo=1.0)])
    table("chests/fragmented_archive_vault", "chest", [
        pool(1.0, [entry("distortion_fragment", 1.0, 2.0)]),
        pool(1.0, [entry("stable_core")], conditions=[chance(0.5)]),
        pool(4.0, [entry("minecraft:diamond", 1.0, 3.0, weight=3), entry("minecraft:emerald", 2.0, 5.0, weight=4),
                   entry("minecraft:experience_bottle", 2.0, 6.0, weight=4), entry("bubble_gel", 1.0, 3.0, weight=3),
                   entry("interface_alloy_casing", weight=2), entry("energy_cell", weight=2), entry("nexite_crystal", 1.0, 2.0, weight=2)], lo=3.0)])
    table("chests/quarantine_spire", "chest", [
        pool(4.0, [entry("minecraft:golden_apple", weight=2), entry("minecraft:cooked_beef", 3.0, 6.0, weight=4),
                   entry("minecraft:arrow", 8.0, 16.0, weight=3), entry("minecraft:experience_bottle", 2.0, 5.0, weight=3),
                   entry("viral_residue", 2.0, 4.0, weight=3), entry("circuit_board", 1.0, 2.0, weight=3), entry("stable_core", weight=1),
                   entry("minecraft:potion", extra=[{"function": "minecraft:set_potion", "id": "minecraft:healing"}], weight=3)], lo=3.0)])
    table("chests/corrupted_ruin", "chest", [
        pool(4.0, [entry("viral_residue", 1.0, 3.0, weight=5), entry("bubble_gel", 1.0, 2.0, weight=3), entry("corrupted_sapling", weight=2),
                   entry("flicker_bloom", 1.0, 3.0, weight=3), entry("aero_metal", 1.0, 3.0, weight=3), entry("circuit_board", weight=3),
                   entry("record_fragment", weight=1), entry("minecraft:emerald", 1.0, 3.0, weight=3)], lo=2.0),
        pool(1.0, [entry("distortion_fragment")], conditions=[chance(0.25)])])


# =================================================================== recipes
def gen_recipes():
    shaped("stable_core", [" G ", "GNG", " G "], {"G": "bubble_gel", "N": "nexite_crystal"}, "stable_core", 1, "misc")
    shaped("interface_alloy_casing", ["MNM", "MCM", "MMM"], {"M": "aero_metal", "N": "nexite_crystal", "C": "circuit_board"},
           "interface_alloy_casing", 1, "misc")
    shapeless("distortion_module", ["distortion_fragment", "distortion_fragment", "stable_core", "interface_alloy_casing"],
              "distortion_module", 1, "misc")
    shaped("fault_stabilizer", ["MRM", "MDM", "MMM"], {"M": "aero_metal", "R": "viral_residue", "D": "distortion_module"},
           "fault_stabilizer", 1, "misc")
    shaped("corrupted_tile", ["TTT", "TRT", "TTT"], {"T": "aero_tile", "R": "viral_residue"}, "corrupted_tile", 8, "building")
    shaped("corrupted_inlay", ["TTT", "TDT", "TTT"], {"T": "corrupted_tile", "D": "minecraft:magenta_dye"}, "corrupted_inlay", 8, "building")
    shaped("fault_grid", ["TT", "TT"], {"T": "corrupted_tile"}, "fault_grid", 4, "building")
    shaped("null_block", ["TTT", "TDT", "TTT"], {"T": "corrupted_tile", "D": "minecraft:black_dye"}, "null_block", 8, "building")
    shaped("corrupted_glass", ["GGG", "GRG", "GGG"], {"G": "aero_glass", "R": "viral_residue"}, "corrupted_glass", 8, "building")
    shapeless("dark_oak_planks_from_corrupted_log", ["corrupted_log"], "minecraft:dark_oak_planks", 4, "building")
    shapeless("magenta_dye_from_flicker_bloom", ["flicker_bloom"], "minecraft:magenta_dye", 1, "misc")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("block", "minecraft", "mineable/pickaxe", n("fault_grid", "null_block", "corrupted_tile", "corrupted_inlay", "fault_stabilizer",
                                                     "restoration_station", "quarantine_gate", "archive_panel", "spire_relay", "admin_console"))
    tag("block", "minecraft", "mineable/shovel", n("corrupted_turf", "oversaturated_grass"))
    tag("block", "minecraft", "mineable/axe", n("corrupted_log"))
    tag("block", "minecraft", "mineable/hoe", n("corrupted_leaves"))
    ground = n("corrupted_turf", "oversaturated_grass")
    tag("block", "minecraft", "dirt", ground); tag("item", "minecraft", "dirt", ground)
    tag("block", "minecraft", "supports_vegetation", ground)
    tag("block", "minecraft", "logs", n("corrupted_log")); tag("item", "minecraft", "logs", n("corrupted_log"))
    tag("block", "minecraft", "logs_that_burn", n("corrupted_log")); tag("item", "minecraft", "logs_that_burn", n("corrupted_log"))
    tag("block", "minecraft", "leaves", n("corrupted_leaves")); tag("item", "minecraft", "leaves", n("corrupted_leaves"))
    tag("block", "minecraft", "saplings", n("corrupted_sapling")); tag("item", "minecraft", "saplings", n("corrupted_sapling"))
    for t in ("small_flowers", "flowers"):
        tag("block", "minecraft", t, n("flicker_bloom")); tag("item", "minecraft", t, n("flicker_bloom"))
    tag("block", "minecraft", "replaceable_by_trees", n("static_grass"))
    tag("block", "minecraft", "impermeable", n("corrupted_glass"))
    tag("block", "c", "glass_blocks", n("corrupted_glass")); tag("item", "c", "glass_blocks", n("corrupted_glass"))
    unbreakable = n("fault_platform", "quarantine_barrier", "quarantine_field")
    for t in ("dragon_immune", "wither_immune"):
        tag("block", "minecraft", t, unbreakable)
    tag("block", "c", "relocation_not_supported", unbreakable)
    tag("entity_type", "minecraft", "fall_damage_immune", n("parasitic_virus", "duplicator", "hungry_archive", "administrator"))
    tag("entity_type", "minecraft", "non_controlling_rider", n("parasitic_virus"))
    tag("worldgen/biome", NS, "is_corrupted", n(BIOME))
    for s in ("fragmented_archive", "quarantine_spire", "corrupted_ruin"):
        tag("worldgen/biome", NS, f"has_structure/{s}", n(BIOME))


# =================================================================== worldgen
def gen_worldgen():
    write(f"{W}/noise/corruption.json", {"firstOctave": -9, "amplitudes": [1.0, 0.6]})
    write(f"{W}/noise/corruption_patches.json", {"firstOctave": -4, "amplitudes": [1.0, 0.5]})

    # Trees: dark trunks with blocky magenta crowns (saplings); the biome itself uses the repeated echo trees.
    t = tree({"type": "minecraft:simple_state_provider", "state": state("corrupted_log", axis="y")}, ns("corrupted_leaves"), 4, 2, [],
             below=ns("corrupted_turf"))
    t["config"]["foliage_placer"] = {"type": "minecraft:blob_foliage_placer", "radius": 2, "offset": 0, "height": 3}
    write(f"{W}/configured_feature/corrupted_tree.json", t)
    write(f"{W}/placed_feature/corrupted_trees.json", {"feature": f"{NS}:corrupted_tree", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:in_square"},
        {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
        {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
        {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive",
            "state": {"Name": ns("corrupted_sapling"), "Properties": {"stage": "0"}}}},
        {"type": "minecraft:biome"}]})
    import gen_stage8
    air_and_survives = lambda s: {"type": "minecraft:all_of", "predicates": [
        {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"}, {"type": "minecraft:would_survive", "state": s}]}
    write(f"{W}/configured_feature/flicker_blooms.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:weighted_state_provider", "entries": [
            {"data": state("flicker_bloom", hue="0"), "weight": 1}, {"data": state("flicker_bloom", hue="1"), "weight": 1},
            {"data": state("flicker_bloom", hue="2"), "weight": 1}]}}})
    write(f"{W}/placed_feature/flicker_blooms.json", {"feature": f"{NS}:flicker_blooms", "placement": gen_stage8.scatter(
        10, 5, rarity=2, predicate=air_and_survives(state("flicker_bloom", hue="0")))})
    write(f"{W}/configured_feature/static_grass.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:simple_state_provider", "state": state("static_grass")}}})
    write(f"{W}/placed_feature/static_grass.json", {"feature": f"{NS}:static_grass", "placement": [
        {"type": "minecraft:count", "count": 2}] + gen_stage8.scatter(16, 6, heightmap="WORLD_SURFACE_WG",
        predicate=air_and_survives(state("static_grass")))})
    # The corruption features (Java: corrupt/CorruptedSectorFeature).
    for name, rarity in (("floating_fragments", 4), ("echo_trees", 2), ("grid_patch", 3), ("broken_waterway", 18)):
        write(f"{W}/configured_feature/{name}.json", {"type": f"{NS}:{name}", "config": {}})
        write(f"{W}/placed_feature/{name}.json", {"feature": f"{NS}:{name}", "placement": [
            {"type": "minecraft:rarity_filter", "chance": rarity}, {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})

    sky = {
        # A darker, violet sky, a dim magenta haze, heavy banded grey-violet clouds.
        "minecraft:visual/sky_color": "#3a2a6e", "minecraft:visual/fog_color": "#5b3f7a", "minecraft:visual/water_fog_color": "#4a2a6a",
        "minecraft:visual/cloud_color": "#8a78a8ff",
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.deep_dark"}},
        # Drifting magenta and cyan pixels: noise in the transmission.
        "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:dust", "color": 0xE040FF, "scale": 0.8}, "probability": 0.003},
                                               {"particle": {"type": "minecraft:dust", "color": 0x40E0FF, "scale": 0.6}, "probability": 0.001}],
        "minecraft:audio/ambient_sounds": {"additions": {"sound": f"{NS}:ambient.corrupted_sector.additions", "tick_chance": 0.008}},
    }

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    ores = [o for o in G.VANILLA_UNDERGROUND if "diamond" not in o and "magma" not in o]
    write(f"{W}/biome/{BIOME}.json", {
        "attributes": sky,
        "carvers": [],
        "downfall": 0.4,
        # Oversaturated greens on dark ground, violet water: Aero colours gone wrong.
        "effects": {"foliage_color": "#7a2fd6", "grass_color": "#3dff6a", "water_color": "#6a3ad6", "dry_foliage_color": "#5a3a8a"},
        "features": [[], [], [], [], [f"{NS}:broken_waterway", f"{NS}:floating_fragments"], [], ores, [], [],
                     [f"{NS}:grid_patch", f"{NS}:echo_trees", f"{NS}:corrupted_trees", f"{NS}:flicker_blooms", f"{NS}:static_grass"], []],
        "has_precipitation": False,
        "creature_spawn_probability": 0.02,
        "spawn_costs": {},
        "spawners": {
            "ambient": [], "axolotls": [], "misc": [], "underground_water_creature": [], "water_ambient": [], "water_creature": [],
            "creature": [spawn("aero_fish", 3, 2, 3)],
            "monster": [spawn("parasitic_virus", 40, 1, 2), spawn("glitch", 30, 1, 1), spawn("duplicator", 12, 1, 1),
                        spawn("hungry_archive", 8, 1, 1)]},
        "temperature": 0.8})

    # --- Structures ------------------------------------------------------------------------------------------------
    write(f"{W}/processor_list/corrupted_ruin.json", {"processors": [{"processor_type": "minecraft:rule", "rules": [
        rule("minecraft:grass_block", ns("corrupted_turf")),
        rule(ns("aero_tile"), ns("corrupted_tile"), 0.65),
        rule(ns("aero_tile_inlay"), ns("corrupted_inlay"), 0.8, props={"hue": "1"}),
        rule(ns("aero_glass"), "minecraft:air", 0.25),
        rule(ns("aero_glass"), ns("corrupted_glass"), 0.6),
        rule(ns("aero_log"), ns("corrupted_log"), props={"axis": "y"}),
        rule(ns("aero_leaves"), ns("corrupted_leaves"), props={"distance": "1", "persistent": "true", "waterlogged": "false"}),
        rule(ns("pale_bloom"), ns("flicker_bloom"), props={"hue": "0"}),
        rule(ns("broadleaf"), ns("static_grass")),
        rule(ns("suspended_current"), ns("frozen_current")),
        rule(ns("transit_pad"), ns("corrupted_tile")),
        rule(ns("aero_barrier"), "minecraft:air"),
        rule(ns("tower_control_panel"), ns("restoration_station"), props={"facing": "north", "guarded": "false", "restored": "false"}),
        rule(ns("bubble_bloom_crop"), ns("static_grass")),
        rule(ns("aero_lamp"), ns("null_block"), 0.5),
        {"input_predicate": {"predicate_type": "minecraft:block_match", "block": "minecraft:chest"},
         "location_predicate": {"predicate_type": "minecraft:always_true"},
         "output_state": {"Name": "minecraft:chest", "Properties": {"facing": "north", "type": "single", "waterlogged": "false"}},
         "block_entity_modifier": {"type": "minecraft:append_loot", "loot_table": f"{NS}:chests/corrupted_ruin"}},
    ]}]})

    def jigsaw(name, variants, spacing, salt, processors="minecraft:empty", adapt="beard_thin"):
        write(f"{W}/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": adapt,
            "start_pool": f"{NS}:{name}/start", "size": 1, "start_height": {"absolute": -1},
            "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
        write(f"{W}/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": w, "element": {
            "element_type": "minecraft:single_pool_element", "location": f"{NS}:{v}", "projection": "rigid", "processors": processors}}
            for v, w in variants]})
        for freq, (sp, sep) in spacing.items():
            write(f"{W}/structure_set/{name}s_{freq}.json", {
                "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
                "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
                "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": sep, "salt": salt}})
    jigsaw("fragmented_archive", [("fragmented_archive", 1)], {"rare": (24, 9), "normal": (16, 6), "common": (10, 4)}, 517330291)
    jigsaw("quarantine_spire", [("quarantine_spire", 1)], {"rare": (56, 22), "normal": (40, 16), "common": (28, 11)}, 774102863,
           adapt="beard_box")
    jigsaw("corrupted_ruin", [("aquarium_tower_restorable", 1), ("glass_garden_small", 2), ("glass_garden_tall", 2)],
           {"rare": (24, 9), "normal": (14, 6), "common": (9, 4)}, 239914471, processors=f"{NS}:corrupted_ruin")


def rule(src, dst, p=None, props=None):
    inp = {"predicate_type": "minecraft:block_match", "block": src} if p is None else \
        {"predicate_type": "minecraft:random_block_match", "block": src, "probability": p}
    out = {"Name": dst}
    if props:
        out["Properties"] = props
    return {"input_predicate": inp, "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": out}


# =================================================================== advancements
def gen_advancements():
    done = {"done": {"trigger": "minecraft:impossible"}}
    G.adv("enter_corrupted_sector", "enter_aero_gardens", "fault_grid", "goal", done)
    G.adv("free_host", "enter_corrupted_sector", "viral_residue", "task", done)
    G.adv("distortion_fragment", "enter_corrupted_sector", "distortion_fragment", "task", {"has": has("distortion_fragment")})
    G.adv("archive_restored", "enter_corrupted_sector", "archive_panel", "task", done)
    G.adv("station_restored", "enter_corrupted_sector", "restoration_station", "task", done)
    G.adv("spire_opened", "station_restored", "quarantine_gate", "goal", done)
    G.adv("administrator_defeated", "spire_opened", "administration_module", "challenge", done, rewards={"experience": 250})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
