#!/usr/bin/env python3
"""1.0.0 data (Tech tab), part 1: Techville. Its building blocks (concrete, metal floors, asphalt and road lines,
hazard floor, tech glass, scrap piles), Cable Growth (wired logs, hanging cables, wired sapling, signal flowers), the
maintenance blocks the robots look after (maintenance panel, service lamp, planter box), the Charging Station, the
Signal Tower's lights and control box, the robots' parts (scrap metal, recovered cable, circuit board, sensor lens,
energy cells, Maintenance Tool), the Techville biome, its roads and debris, the Service Outpost, Signal Tower and
Utility Access structures, loot, recipes, tags, sounds and the Tech advancement tab.

Called by tools/gen_resources.py after gen_stage10c.
"""
import json
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, state, tag, shaped, shapeless, has, drop_self

W = f"{D}/worldgen"
CONDITIONS = ("working", "sparking", "broken")
FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def b(tex):
    return f"{NS}:block/{tex}"


def model(name, obj):
    write(f"{A}/models/block/{name}.json", obj)


# =================================================================== assets
def gen_assets():
    for name in ("techville_concrete", "cracked_techville_concrete", "metal_floor", "rusty_metal_floor", "asphalt", "hazard_floor", "scrap_pile"):
        G.block_cube(name)

    # Tech glass: bluish panes in a thin grey frame (translucent).
    model("tech_glass", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": b("tech_glass")}})
    simple_state("tech_glass")
    item_def("tech_glass", b("tech_glass"))

    # Asphalt line: the dash runs along the road (axis x or z); the top texture's dash runs north-south.
    model("asphalt_line", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": b("asphalt_line"), "side": b("asphalt"), "bottom": b("asphalt")}})
    write(f"{A}/blockstates/asphalt_line.json", {"variants": {
        "axis=z": {"model": b("asphalt_line")}, "axis=y": {"model": b("asphalt_line")},
        "axis=x": {"model": b("asphalt_line"), "y": 90}}})
    item_def("asphalt_line", b("asphalt_line"))

    # Wired log: bark with cables grown into it, rings with copper cores at the ends.
    model("wired_log", {"parent": "minecraft:block/cube_column", "textures": {"end": b("wired_log_top"), "side": b("wired_log")}})
    model("wired_log_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": b("wired_log_top"), "side": b("wired_log")}})
    write(f"{A}/blockstates/wired_log.json", {"variants": {
        "axis=y": {"model": b("wired_log")}, "axis=z": {"model": b("wired_log_horizontal"), "x": 90},
        "axis=x": {"model": b("wired_log_horizontal"), "x": 90, "y": 90}}})
    item_def("wired_log", b("wired_log"))

    # Plants: crosses with a flat item.
    for p in ("hanging_cables", "signal_flower", "wired_sapling"):
        model(p, {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": b(p)}})
        simple_state(p)
        flat_item(p, f"block/{p}")

    # Planter box: wooden sides, soil on top (darker and glistening when watered).
    for watered in (False, True):
        top = "planter_box_top_watered" if watered else "planter_box_top"
        model(top.replace("_top", ""), {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": b(top), "side": b("planter_box_side"), "bottom": b("planter_box_bottom")}})
    write(f"{A}/blockstates/planter_box.json", {"variants": {
        "watered=false": {"model": b("planter_box")}, "watered=true": {"model": b("planter_box_watered")}}})
    item_def("planter_box", b("planter_box"))

    # Maintenance panel: a cabinet whose front shows its condition (green screen, flickering orange, dark and cracked).
    variants = {}
    for c in CONDITIONS:
        model(f"maintenance_panel_{c}", {"parent": "minecraft:block/orientable", "textures": {
            "top": b("maintenance_panel_side"), "front": b(f"maintenance_panel_front_{c}"), "side": b("maintenance_panel_side")}})
        for facing, y in FACINGS:
            variants[f"condition={c},facing={facing}"] = {"model": b(f"maintenance_panel_{c}"), "y": y}
    write(f"{A}/blockstates/maintenance_panel.json", {"variants": variants})
    item_def("maintenance_panel", b("maintenance_panel_working"))

    # Service lamp: a squat lamp head (fits on iron bars or a fence) with a cap and a glowing lens all round.
    for c in CONDITIONS:
        model(f"service_lamp_{c}", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {"particle": b("service_lamp_top"), "lens": b(f"service_lamp_side_{c}"), "top": b("service_lamp_top")},
            "elements": [
                {"from": [3, 0, 3], "to": [13, 5, 13], "faces": {
                    "north": {"uv": [3, 3, 13, 8], "texture": "#lens"}, "south": {"uv": [3, 3, 13, 8], "texture": "#lens"},
                    "east": {"uv": [3, 3, 13, 8], "texture": "#lens"}, "west": {"uv": [3, 3, 13, 8], "texture": "#lens"},
                    "down": {"uv": [3, 3, 13, 13], "texture": "#lens"}}},
                {"from": [2.5, 5, 2.5], "to": [13.5, 7, 13.5], "faces": {
                    "north": {"uv": [2, 0, 14, 2], "texture": "#top"}, "south": {"uv": [2, 0, 14, 2], "texture": "#top"},
                    "east": {"uv": [2, 0, 14, 2], "texture": "#top"}, "west": {"uv": [2, 0, 14, 2], "texture": "#top"},
                    "up": {"uv": [2, 2, 14, 14], "texture": "#top"}, "down": {"uv": [2, 2, 14, 14], "texture": "#top"}}}]})
    write(f"{A}/blockstates/service_lamp.json", {"variants": {f"condition={c}": {"model": b(f"service_lamp_{c}")} for c in CONDITIONS}})
    item_def("service_lamp", b("service_lamp_working"))

    # Charging station: a low docking plate with a terminal at the back; the terminal's screen shows the charge in
    # bars (0-4), or a dead red cross when broken. Model faces north (the robot docks on the north side).
    def station(name, screen):
        model(name, {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {"particle": b("charging_station_side"), "base": b("charging_station_base"), "side": b("charging_station_side"),
                         "screen": b(screen)},
            "elements": [
                {"from": [0, 0, 0], "to": [16, 2, 16], "faces": {
                    "up": {"uv": [0, 0, 16, 16], "texture": "#base"}, "down": {"uv": [0, 0, 16, 16], "texture": "#side"},
                    "north": {"uv": [0, 14, 16, 16], "texture": "#side"}, "south": {"uv": [0, 14, 16, 16], "texture": "#side"},
                    "east": {"uv": [0, 14, 16, 16], "texture": "#side"}, "west": {"uv": [0, 14, 16, 16], "texture": "#side"}}},
                {"from": [2, 2, 7], "to": [14, 16, 15], "faces": {
                    "north": {"uv": [2, 0, 14, 14], "texture": "#screen"}, "south": {"uv": [2, 0, 14, 14], "texture": "#side"},
                    "east": {"uv": [1, 0, 9, 14], "texture": "#side"}, "west": {"uv": [7, 0, 15, 14], "texture": "#side"},
                    "up": {"uv": [2, 1, 14, 9], "texture": "#side"}}}]})
    for charge in range(5):
        station(f"charging_station_{charge}", f"charging_station_screen_{charge}")
    station("charging_station_broken", "charging_station_screen_broken")
    variants = {}
    for facing, y in FACINGS:
        for charge in range(5):
            for broken in (False, True):
                m = "charging_station_broken" if broken else f"charging_station_{charge}"
                variants[f"broken={str(broken).lower()},charge={charge},facing={facing}"] = {"model": b(m), "y": y}
    write(f"{A}/blockstates/charging_station.json", {"variants": variants})
    item_def("charging_station", b("charging_station_4"))

    # Signal light: a red position light in a small cage; lit, it blinks (animated texture).
    for lit in ("on", "off"):
        model(f"signal_light_{lit}", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {"particle": b(f"signal_light_{lit}"), "light": b(f"signal_light_{lit}"), "base": b("signal_light_base")},
            "elements": [
                {"from": [4, 0, 4], "to": [12, 2, 12], "faces": {d: {"uv": [4, 14, 12, 16] if d not in ("up", "down") else [4, 4, 12, 12],
                    "texture": "#base"} for d in ("north", "south", "east", "west", "up", "down")}},
                {"from": [5, 2, 5], "to": [11, 8, 11], "faces": {d: {"uv": [5, 8, 11, 14] if d not in ("up", "down") else [5, 5, 11, 11],
                    "texture": "#light"} for d in ("north", "south", "east", "west", "up")}}]})
    write(f"{A}/blockstates/signal_light.json", {"variants": {
        "lit=true": {"model": b("signal_light_on")}, "lit=false": {"model": b("signal_light_off")}}})
    item_def("signal_light", b("signal_light_on"))

    # Signal tower control box: broken (open, torn wires), wired (new board, no power), active (map screen lit).
    variants = {}
    for stage in ("broken", "wired", "active"):
        model(f"signal_tower_control_{stage}", {"parent": "minecraft:block/orientable", "textures": {
            "top": b("signal_tower_control_top"), "front": b(f"signal_tower_control_front_{stage}"), "side": b("signal_tower_control_side")}})
        for facing, y in FACINGS:
            variants[f"facing={facing},stage={stage}"] = {"model": b(f"signal_tower_control_{stage}"), "y": y}
    write(f"{A}/blockstates/signal_tower_control.json", {"variants": variants})
    item_def("signal_tower_control", b("signal_tower_control_broken"))

    for i in ("scrap_metal", "recovered_cable", "circuit_board", "sensor_lens", "empty_energy_cell", "energy_cell", "energy_pulse",
              "maintenance_robot_spawn_egg", "gardener_robot_spawn_egg", "security_drone_spawn_egg", "scrap_crab_spawn_egg"):
        flat_item(i)
    G.handheld_item("maintenance_tool")


def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds.
    golem = "minecraft:mob/coppergolem/regular/"
    sounds["entity.maintenance_robot.ambient"] = ev([f"{golem}spin{i}" for i in range(1, 8)], "maintenance_robot.ambient", 1.1, 0.6)
    sounds["entity.maintenance_robot.hurt"] = ev([f"{golem}hurt{i}" for i in range(1, 5)], "maintenance_robot.hurt", 0.9)
    sounds["entity.maintenance_robot.death"] = ev([f"{golem}death"], "maintenance_robot.death", 0.85)
    sounds["entity.maintenance_robot.weld"] = ev(["minecraft:random/fizz", "minecraft:block/grindstone/grindstone1"], "maintenance_robot.weld", 1.6, 0.6)
    sounds["entity.maintenance_robot.scan"] = ev([f"minecraft:block/beacon/power{i}" for i in (1, 2, 3)], "maintenance_robot.scan", 1.8, 0.35)
    sounds["entity.maintenance_robot.trade"] = ev(["minecraft:mob/coppergolem/item_drop"], "maintenance_robot.trade", 1.0)
    sounds["entity.maintenance_robot.deny"] = ev(["minecraft:mob/coppergolem/no_item_no_get"], "maintenance_robot.deny", 1.0)
    sounds["entity.gardener_robot.ambient"] = ev([f"{golem}spin{i}" for i in range(1, 8)], "gardener_robot.ambient", 1.5, 0.5)
    sounds["entity.gardener_robot.hurt"] = ev([f"{golem}hurt{i}" for i in range(1, 5)], "gardener_robot.hurt", 1.35)
    sounds["entity.gardener_robot.death"] = ev([f"{golem}death"], "gardener_robot.death", 1.3)
    sounds["entity.gardener_robot.prune"] = ev(["minecraft:mob/sheep/shear"], "gardener_robot.prune", 1.3, 0.7)
    sounds["entity.gardener_robot.water"] = ev([f"minecraft:item/bucket/empty{i}" for i in (1, 2, 3)], "gardener_robot.water", 1.5, 0.5)
    sounds["entity.security_drone.ambient"] = ev([f"minecraft:mob/bee/loop{i}" for i in range(1, 6)], "security_drone.ambient", 0.6, 0.5)
    sounds["entity.security_drone.hurt"] = ev([f"minecraft:mob/guardian/guardian_hit{i}" for i in range(1, 5)], "security_drone.hurt", 1.4)
    sounds["entity.security_drone.death"] = ev(["minecraft:mob/guardian/guardian_death"], "security_drone.death", 1.5)
    sounds["entity.security_drone.alert"] = ev(["minecraft:block/vault/activate"], "security_drone.alert", 1.4)
    sounds["entity.security_drone.charge"] = ev([f"minecraft:block/respawn_anchor/charge{i}" for i in (1, 2, 3)], "security_drone.charge", 1.6, 0.8)
    sounds["entity.security_drone.shoot"] = ev([f"minecraft:block/conduit/attack{i}" for i in (1, 2, 3)], "security_drone.shoot", 1.5)
    sounds["entity.scrap_crab.ambient"] = ev([f"minecraft:mob/silverfish/say{i}" for i in range(1, 5)], "scrap_crab.ambient", 0.7, 0.5)
    sounds["entity.scrap_crab.hurt"] = ev([f"minecraft:block/copper/break{i}" for i in range(1, 5)], "scrap_crab.hurt", 1.2)
    sounds["entity.scrap_crab.death"] = ev(["minecraft:mob/silverfish/kill"], "scrap_crab.death", 0.7)
    sounds["entity.scrap_crab.hide"] = ev([f"minecraft:entity/shulker/close{i}" for i in range(1, 6)], "scrap_crab.hide", 1.3, 0.7)
    sounds["entity.scrap_crab.rummage"] = ev([f"minecraft:item/brush/brushing_gravel{i}" for i in (1, 2, 3)], "scrap_crab.rummage", 1.2, 0.6)
    sounds["entity.scrap_crab.step"] = ev([f"minecraft:block/copper/step{i}" for i in range(1, 7)], "scrap_crab.step", 1.6, 0.3)
    # Techville at night: hums, clicks and the odd relay somewhere in the facilities.
    sounds["ambient.techville.additions"] = ev(["minecraft:block/beacon/ambient", "minecraft:block/conduit/ambient",
        "minecraft:block/vault/ambient1", "minecraft:block/vault/ambient2", "minecraft:block/vault/ambient3",
        "minecraft:block/crafter/craft"], "techville.ambient", 0.8, 0.35)
    write(path, sounds)


# =================================================================== loot
def count_fn(lo, hi):
    return {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}, "add": False}


def entry(item, lo=1.0, hi=1.0, weight=1, extra=None, conditions=None):
    e = {"type": "minecraft:item", "name": ns(item), "weight": weight}
    fns = [] if lo == hi == 1.0 else [count_fn(lo, hi)]
    if extra:
        fns += extra
    if fns:
        e["functions"] = fns
    if conditions:
        e["conditions"] = conditions
    return e


def pool(rolls, entries, lo=None, conditions=None):
    p = {"rolls": rolls if lo is None else {"type": "minecraft:uniform", "min": lo, "max": rolls}, "bonus_rolls": 0.0, "entries": entries}
    if conditions:
        p["conditions"] = conditions
    return p


def table(name, kind, pools):
    write(f"{D}/loot_table/{name}.json", {"type": f"minecraft:{kind}", "random_sequence": f"{NS}:{name}", "pools": pools})


def chance(p):
    return {"condition": "minecraft:random_chance", "chance": p}


def gen_loot():
    for blk in ("techville_concrete", "metal_floor", "rusty_metal_floor", "asphalt", "asphalt_line", "hazard_floor", "wired_log",
                "signal_flower", "wired_sapling", "planter_box", "maintenance_panel", "service_lamp", "charging_station", "signal_light",
                "signal_tower_control"):
        write(f"{D}/loot_table/blocks/{blk}.json", drop_self(blk))
    silk = G.SILK if hasattr(G, "SILK") else {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    shears = {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}

    def alt(name, children):
        table(f"blocks/{name}", "block", [pool(1.0, [{"type": "minecraft:alternatives", "children": children}])])
    # Cracked concrete: itself with Silk Touch, otherwise plain concrete; tech glass only with Silk Touch.
    alt("cracked_techville_concrete", [entry("cracked_techville_concrete", conditions=[silk]), entry("techville_concrete")])
    table("blocks/tech_glass", "block", [pool(1.0, [entry("tech_glass")], conditions=[silk])])
    # Scrap pile: itself with Silk Touch, otherwise 1-3 Scrap Metal and sometimes a cable (more with Fortune).
    fortune = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:uniform_bonus_count",
               "parameters": {"bonusMultiplier": 1}}
    table("blocks/scrap_pile", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [
            entry("scrap_pile", conditions=[silk]),
            entry("scrap_metal", 1.0, 3.0, extra=[fortune, {"function": "minecraft:explosion_decay"}])]}]),
        pool(1.0, [entry("recovered_cable")], conditions=[{"condition": "minecraft:inverted", "term": silk}, chance(0.15)])])
    # Hanging cables: with shears or Silk Touch the block, otherwise a Recovered Cable now and then.
    alt("hanging_cables", [entry("hanging_cables", conditions=[{"condition": "minecraft:any_of", "terms": [shears, silk]}]),
                           entry("recovered_cable", conditions=[chance(0.25)])])

    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    table("entities/maintenance_robot", "entity", [
        pool(1.0, [entry("scrap_metal", 1.0, 3.0, extra=[looting])]),
        pool(1.0, [entry("recovered_cable", weight=3), entry("circuit_board", weight=1)], conditions=[killed, chance(0.4)])])
    table("entities/gardener_robot", "entity", [
        pool(1.0, [entry("scrap_metal", 0.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("signal_flower", weight=3), entry("wired_sapling", weight=1)], conditions=[chance(0.5)])])
    # Security Drone: always some scrap; a sensor lens half the time; an energy cell more rarely.
    table("entities/security_drone", "entity", [
        pool(1.0, [entry("scrap_metal", 1.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("sensor_lens")], conditions=[killed, {"condition": "minecraft:random_chance_with_enchanted_bonus",
            "enchantment": "minecraft:looting", "unenchanted_chance": 0.5, "enchanted_chance": {"type": "minecraft:linear", "base": 0.6, "per_level_above_first": 0.1}}]),
        pool(1.0, [entry("energy_cell")], conditions=[killed, chance(0.15)])])
    # Scrap Crab: the shell parts are dropped in code (by shell); the table adds a little scrap.
    table("entities/scrap_crab", "entity", [pool(1.0, [entry("scrap_metal", 0.0, 1.0, extra=[looting])])])

    # Service outpost: a supply locker of a small facility.
    table("chests/service_outpost", "chest", [pool(6.0, [
        entry("scrap_metal", 2.0, 6.0, 12), entry("recovered_cable", 1.0, 3.0, 10), entry("circuit_board", 1.0, 2.0, 6),
        entry("empty_energy_cell", 1.0, 2.0, 6), entry("energy_cell", weight=3), entry("minecraft:iron_ingot", 1.0, 4.0, 8),
        entry("minecraft:copper_ingot", 2.0, 6.0, 8), entry("minecraft:redstone", 2.0, 6.0, 7), entry("minecraft:bread", 1.0, 3.0, 6),
        entry("minecraft:water_bucket", weight=2), entry("signal_flower", 1.0, 3.0, 4), entry("wired_sapling", weight=2),
        entry("maintenance_tool", weight=2, extra=[{"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.3, "max": 0.8}}])],
        lo=3.0)])
    # Signal tower: a technician's box at the top; it always holds the board and the cell to repair the control box.
    table("chests/signal_tower", "chest", [
        pool(1.0, [entry("circuit_board")]),
        pool(1.0, [entry("energy_cell")]),
        pool(4.0, [entry("scrap_metal", 1.0, 4.0, 10), entry("recovered_cable", 1.0, 3.0, 8), entry("minecraft:spyglass", weight=2),
                   entry("minecraft:map", weight=4), entry("minecraft:compass", weight=3), entry("minecraft:iron_ingot", 1.0, 3.0, 6),
                   entry("minecraft:glow_ink_sac", 1.0, 2.0, 3), entry("minecraft:cooked_beef", 1.0, 2.0, 4)], lo=2.0)])
    # Utility access: a maintenance shelf in the control room (safe, small).
    table("chests/utility_access", "chest", [pool(5.0, [
        entry("scrap_metal", 1.0, 4.0, 10), entry("recovered_cable", 1.0, 3.0, 8), entry("circuit_board", weight=4),
        entry("empty_energy_cell", weight=5), entry("minecraft:torch", 2.0, 6.0, 6), entry("minecraft:copper_ingot", 1.0, 4.0, 6),
        entry("minecraft:redstone", 1.0, 4.0, 6), entry("minecraft:glow_berries", 2.0, 5.0, 4)], lo=2.0)])


# =================================================================== recipes
def gen_recipes():
    # Revival recipes (the original had no Tech content).
    shaped("techville_concrete", ["SGS", "GCG", "SGS"], {"S": "minecraft:sand", "G": "minecraft:gravel", "C": "minecraft:clay_ball"},
           "techville_concrete", 8, "building")
    shapeless("techville_concrete_from_cracked", ["cracked_techville_concrete", "minecraft:clay_ball"], "techville_concrete", 1, "building")
    shaped("metal_floor", ["SS", "SS"], {"S": "scrap_metal"}, "metal_floor", 2, "building")
    shapeless("rusty_metal_floor", ["metal_floor", "minecraft:water_bucket"], "rusty_metal_floor", 1, "building")
    shaped("asphalt", ["GCG", "CGC", "GCG"], {"G": "minecraft:gravel", "C": "minecraft:coal"}, "asphalt", 8, "building")
    shapeless("asphalt_line", ["asphalt", "minecraft:white_dye"], "asphalt_line", 1, "building")
    shaped("hazard_floor", ["YB", "BY"], {"Y": "minecraft:yellow_dye", "B": "metal_floor"}, "hazard_floor", 2, "building")
    shaped("tech_glass", [" S ", "GGG", " S "], {"S": "scrap_metal", "G": "minecraft:glass"}, "tech_glass", 3, "building")
    shaped("planter_box", ["P P", "PDP", "PPP"], {"P": "#minecraft:planks", "D": "minecraft:dirt"}, "planter_box", 1, "building")
    shaped("service_lamp", ["SSS", "CGC", " R "], {"S": "scrap_metal", "C": "recovered_cable", "G": "minecraft:glowstone_dust",
           "R": "minecraft:redstone"}, "service_lamp", 2, "building")
    shaped("maintenance_panel", ["SSS", "SBS", "SCS"], {"S": "scrap_metal", "B": "circuit_board", "C": "recovered_cable"},
           "maintenance_panel", 1, "building")
    shaped("signal_light", [" G ", "RLR", " S "], {"G": "minecraft:glass_pane", "R": "minecraft:red_dye", "L": "minecraft:glowstone_dust",
           "S": "scrap_metal"}, "signal_light", 2, "building")
    shaped("signal_tower_control", ["SIS", "BCB", "SIS"], {"S": "scrap_metal", "I": "minecraft:iron_ingot", "B": "circuit_board",
           "C": "minecraft:compass"}, "signal_tower_control", 1, "misc")
    shaped("circuit_board", ["CRC", "GQG"], {"C": "recovered_cable", "R": "minecraft:redstone", "G": "minecraft:gold_nugget",
           "Q": "minecraft:green_dye"}, "circuit_board", 1, "misc")
    shaped("empty_energy_cell", [" C ", "SGS", "SSS"], {"C": "minecraft:copper_ingot", "S": "scrap_metal", "G": "minecraft:glass_pane"},
           "empty_energy_cell", 1, "misc")
    shaped("maintenance_tool", ["  C", " S ", "B  "], {"C": "recovered_cable", "S": "minecraft:iron_ingot", "B": "circuit_board"},
           "maintenance_tool", 1, "equipment")
    shaped("charging_station", ["SBS", "CEC", "IRI"], {"S": "scrap_metal", "B": "circuit_board", "C": "recovered_cable",
           "E": "empty_energy_cell", "I": "minecraft:iron_ingot", "R": "minecraft:redstone_block"}, "charging_station", 1, "misc")
    shapeless("oak_planks_from_wired_log", ["wired_log"], "minecraft:oak_planks", 3, "building")
    shapeless("recovered_cable_from_wired_log", ["wired_log", "minecraft:shears"], "recovered_cable", 1, "misc")
    shapeless("recovered_cable_from_hanging_cables", ["hanging_cables", "hanging_cables"], "recovered_cable", 1, "misc")
    shapeless("cyan_dye_from_signal_flower", ["signal_flower"], "minecraft:cyan_dye", 1, "misc")
    G.cooking("iron_nugget_from_scrap_metal", "blasting", "scrap_metal", "minecraft:iron_nugget", 0.1, 100)


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    pick = n("techville_concrete", "cracked_techville_concrete", "metal_floor", "rusty_metal_floor", "asphalt", "asphalt_line",
             "hazard_floor", "maintenance_panel", "service_lamp", "charging_station", "signal_light", "signal_tower_control")
    tag("block", "minecraft", "mineable/pickaxe", pick)
    tag("block", "minecraft", "mineable/shovel", n("scrap_pile", "planter_box"))
    tag("block", "minecraft", "mineable/axe", n("wired_log", "planter_box"))
    tag("block", "minecraft", "needs_stone_tool", n("metal_floor", "rusty_metal_floor", "hazard_floor", "maintenance_panel",
                                                     "charging_station", "signal_tower_control"))
    tag("block", "minecraft", "supports_vegetation", n("planter_box"))
    tag("block", "minecraft", "small_flowers", n("signal_flower"))
    tag("item", "minecraft", "small_flowers", n("signal_flower"))
    tag("block", "minecraft", "flowers", n("signal_flower"))
    tag("item", "minecraft", "flowers", n("signal_flower"))
    tag("block", "minecraft", "saplings", n("wired_sapling"))
    tag("item", "minecraft", "saplings", n("wired_sapling"))
    tag("block", "minecraft", "logs", n("wired_log"))
    tag("item", "minecraft", "logs", n("wired_log"))
    tag("block", "minecraft", "logs_that_burn", n("wired_log"))
    tag("item", "minecraft", "logs_that_burn", n("wired_log"))
    tag("block", "minecraft", "impermeable", n("tech_glass"))
    tag("block", "c", "glass_blocks", n("tech_glass"))
    tag("item", "c", "glass_blocks", n("tech_glass"))
    tag("block", NS, "maintenance_blocks", n("maintenance_panel", "service_lamp"))
    tag("entity_type", NS, "techville_robots", n("maintenance_robot", "gardener_robot", "security_drone"))
    tag("entity_type", "minecraft", "fall_damage_immune", n("security_drone"))
    for t in [("minecraft", "is_overworld"), ("c", "is_overworld"), (NS, "is_tech"),
              ("minecraft", "has_structure/mineshaft"), ("minecraft", "has_structure/stronghold"),
              ("minecraft", "has_structure/ruined_portal_standard"), ("minecraft", "has_structure/trial_chambers"),
              ("minecraft", "has_structure/trail_ruins")]:
        tag("worldgen/biome", t[0], t[1], n("techville"))
    for s in ("service_outpost", "signal_tower", "utility_access"):
        tag("worldgen/biome", NS, f"has_structure/{s}", n("techville"))


# =================================================================== worldgen
def tree(trunk_provider, leaves, base, rand, decorators, below="minecraft:dirt"):
    return {"type": "minecraft:tree", "config": {
        "below_trunk_provider": {"type": "minecraft:rule_based_state_provider", "rules": [{"if_true": {"type": "minecraft:not", "predicate": {
            "type": "minecraft:matching_block_tag", "tag": "minecraft:cannot_replace_below_tree_trunk"}},
            "then": {"type": "minecraft:simple_state_provider", "state": {"Name": below}}}]},
        "decorators": decorators,
        "foliage_placer": {"type": "minecraft:blob_foliage_placer", "radius": 2, "offset": 0, "height": 3},
        "foliage_provider": {"type": "minecraft:simple_state_provider", "state": {"Name": leaves,
            "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false"}}},
        "ignore_vines": True,
        "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1},
        "trunk_placer": {"type": "minecraft:straight_trunk_placer", "base_height": base, "height_rand_a": rand, "height_rand_b": 0},
        "trunk_provider": trunk_provider}}


def gen_worldgen():
    # --- Cable Growth: oaks whose trunks grew round old cables, with loose cables hanging from the crown -------------
    # Not every tree is wired: plain oaks and birches grow between them.
    trunk = {"type": "minecraft:weighted_state_provider", "entries": [
        {"data": state("wired_log", axis="y"), "weight": 3}, {"data": {"Name": "minecraft:oak_log", "Properties": {"axis": "y"}}, "weight": 2}]}
    cables = {"type": "minecraft:attached_to_leaves", "probability": 0.25, "exclusion_radius_xz": 1, "exclusion_radius_y": 0,
              "block_provider": {"type": "minecraft:simple_state_provider", "state": state("hanging_cables")},
              "required_empty_blocks": 1, "directions": ["down"]}
    write(f"{W}/configured_feature/wired_tree.json", tree(trunk, "minecraft:oak_leaves", 5, 2, [cables]))
    write(f"{W}/configured_feature/techville_oak.json", tree({"type": "minecraft:simple_state_provider",
        "state": {"Name": "minecraft:oak_log", "Properties": {"axis": "y"}}}, "minecraft:oak_leaves", 4, 2, []))
    write(f"{W}/configured_feature/techville_birch.json", tree({"type": "minecraft:simple_state_provider",
        "state": {"Name": "minecraft:birch_log", "Properties": {"axis": "y"}}}, "minecraft:birch_leaves", 5, 2, []))

    def tree_placement(count, rarity=None):
        p = [{"type": "minecraft:rarity_filter", "chance": rarity}] if rarity else []
        return p + [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
                    {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
                    {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
                    {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive",
                        "state": {"Name": "minecraft:oak_sapling", "Properties": {"stage": "0"}}}},
                    {"type": "minecraft:biome"}]
    # Sparse trees: the clusters of facilities sit in open ground.
    write(f"{W}/placed_feature/wired_trees.json", {"feature": f"{NS}:wired_tree", "placement": tree_placement(
        {"type": "minecraft:weighted_list", "distribution": [{"data": 0, "weight": 3}, {"data": 1, "weight": 4}, {"data": 2, "weight": 1}]})})
    write(f"{W}/placed_feature/techville_oaks.json", {"feature": f"{NS}:techville_oak", "placement": tree_placement(1, rarity=2)})
    write(f"{W}/placed_feature/techville_birches.json", {"feature": f"{NS}:techville_birch", "placement": tree_placement(1, rarity=4)})

    # --- Roads and debris (Java features) ---------------------------------------------------------------------------
    write(f"{W}/configured_feature/techville_road.json", {"type": f"{NS}:techville_road", "config": {}})
    write(f"{W}/placed_feature/techville_roads.json", {"feature": f"{NS}:techville_road", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})
    write(f"{W}/configured_feature/tech_debris.json", {"type": f"{NS}:tech_debris", "config": {}})
    write(f"{W}/placed_feature/tech_debris.json", {"feature": f"{NS}:tech_debris", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 2}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})

    # --- Ground cover ---------------------------------------------------------------------------------------------
    air_and_survives = lambda s: {"type": "minecraft:all_of", "predicates": [
        {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"}, {"type": "minecraft:would_survive", "state": s}]}
    write(f"{W}/configured_feature/techville_flowers.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:weighted_state_provider", "entries": [
            {"data": state("signal_flower"), "weight": 2}, {"data": {"Name": "minecraft:azure_bluet"}, "weight": 2},
            {"data": {"Name": "minecraft:oxeye_daisy"}, "weight": 2}, {"data": {"Name": "minecraft:dandelion"}, "weight": 1}]}}})
    write(f"{W}/placed_feature/techville_flowers.json", {"feature": f"{NS}:techville_flowers", "placement": G_scatter(
        10, 5, rarity=3, predicate=air_and_survives(state("signal_flower")))})
    write(f"{W}/configured_feature/techville_grass.json", {"type": "minecraft:simple_block", "config": {
        "to_place": {"type": "minecraft:weighted_state_provider", "entries": [
            {"data": {"Name": "minecraft:short_grass"}, "weight": 5}, {"data": {"Name": "minecraft:fern"}, "weight": 1}]}}})
    write(f"{W}/placed_feature/techville_grass.json", {"feature": f"{NS}:techville_grass", "placement": [
        {"type": "minecraft:count", "count": 2}] + G_scatter(20, 6, heightmap="WORLD_SURFACE_WG",
        predicate=air_and_survives({"Name": "minecraft:short_grass"}))})

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    vanilla_monsters = [spawn("minecraft:zombie", 95, 4, 4), spawn("minecraft:zombie_villager", 5, 1, 1), spawn("minecraft:skeleton", 100, 4, 4),
                        spawn("minecraft:creeper", 100, 4, 4), spawn("minecraft:spider", 100, 4, 4), spawn("minecraft:enderman", 10, 1, 4),
                        spawn("minecraft:witch", 5, 1, 1)]
    write(f"{W}/biome/techville.json", {
        "attributes": {
            "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.meadow"}},
            # Electronic hums and clicks from the facilities (more noticeable in the quiet of the night).
            "minecraft:audio/ambient_sounds": {"additions": {"sound": f"{NS}:ambient.techville.additions", "tick_chance": 0.006}},
            # A clear, slightly cold sky; grey-blue haze far away.
            "minecraft:visual/fog_color": "#b9c8d6", "minecraft:visual/sky_color": "#8fb4dc", "minecraft:visual/water_fog_color": "#1d3a52",
            "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:white_ash"}, "probability": 0.0008}]},
        "carvers": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"],
        "downfall": 0.5,
        # Slightly greyed greens: the grass grows between concrete and metal.
        "effects": {"foliage_color": "#6f9a5a", "grass_color": "#7fae68", "water_color": "#3d74a8", "dry_foliage_color": "#8a8a6a"},
        "features": [[], ["minecraft:lake_lava_underground"], [f"{NS}:techville_roads"],
                     ["minecraft:monster_room", "minecraft:monster_room_deep"], [], [], G.VANILLA_UNDERGROUND, [],
                     ["minecraft:spring_water", "minecraft:spring_lava"],
                     ["minecraft:glow_lichen", f"{NS}:tech_debris", f"{NS}:wired_trees", f"{NS}:techville_oaks", f"{NS}:techville_birches",
                      f"{NS}:techville_flowers", f"{NS}:techville_grass",
                      "minecraft:brown_mushroom_normal", "minecraft:red_mushroom_normal"],
                     ["minecraft:freeze_top_layer"]],
        "has_precipitation": True,
        "spawn_costs": {},
        "spawners": {
            "ambient": [spawn("minecraft:bat", 10, 8, 8)], "axolotls": [],
            "creature": [spawn("maintenance_robot", 8, 1, 1), spawn("gardener_robot", 6, 1, 2), spawn("scrap_crab", 10, 1, 2),
                         spawn("minecraft:rabbit", 4, 2, 3)],
            "misc": [], "monster": vanilla_monsters,
            "underground_water_creature": [spawn("minecraft:glow_squid", 10, 4, 6)], "water_ambient": [], "water_creature": []},
        "temperature": 0.7})

    # --- Structures ------------------------------------------------------------------------------------------------
    def jigsaw(name, variants, start_height, adaptation, spacing, salt, heightmap="WORLD_SURFACE_WG"):
        write(f"{W}/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": adaptation,
            "start_pool": f"{NS}:{name}/start", "size": 1, "start_height": {"absolute": start_height},
            "project_start_to_heightmap": heightmap, "max_distance_from_center": 80, "use_expansion_hack": False})
        write(f"{W}/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": w, "element": {
            "element_type": "minecraft:single_pool_element", "location": f"{NS}:{v}", "projection": "rigid", "processors": "minecraft:empty"}}
            for v, w in variants]})
        for freq, (sp, sep) in spacing.items():
            write(f"{W}/structure_set/{name}s_{freq}.json", {
                "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
                "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
                "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": sep, "salt": salt}})
    # Service outposts are small and frequent; condition, occupants and resources vary by variant.
    jigsaw("service_outpost", [("service_outpost_preserved", 3), ("service_outpost_overgrown", 3), ("service_outpost_guarded", 2)],
           -1, "beard_thin", {"rare": (24, 10), "normal": (14, 6), "common": (9, 4)}, 584120931)
    jigsaw("signal_tower", [("signal_tower_public", 2), ("signal_tower_restricted", 1)],
           -1, "beard_thin", {"rare": (40, 18), "normal": (28, 12), "common": (18, 8)}, 129847112)
    # Utility access: the hatch sits at ground level (template y 5), a small frame above it; the passage is underground
    # and the template carries its own walls (no terrain adaptation).
    jigsaw("utility_access", [("utility_access", 1)], -6, "none", {"rare": (32, 14), "normal": (22, 9), "common": (14, 6)}, 772013458)


def G_scatter(count, spread=6, rarity=None, heightmap="MOTION_BLOCKING", predicate=None):
    import gen_stage8
    return gen_stage8.scatter(count, spread, rarity, heightmap, predicate)


# =================================================================== advancements
def gen_advancements():
    # Own tab, like the creative tab: entering Techville is its root.
    disp = {"icon": {"id": f"{NS}:maintenance_tool", "count": 1},
            "title": {"translate": f"advancements.{NS}.enter_techville.title"},
            "description": {"translate": f"advancements.{NS}.enter_techville.description"}, "frame": "task",
            "show_toast": True, "announce_to_chat": True, "hidden": False, "background": f"{NS}:block/metal_floor"}
    write(f"{D}/advancement/enter_techville.json", {"display": disp, "criteria": {"enter": {"trigger": "minecraft:location",
        "conditions": {"player": [{"condition": "minecraft:entity_properties", "entity": "this",
                                   "predicate": {"location": {"biomes": f"{NS}:techville"}}}]}}}})

    def a(name, parent, icon, frame, criteria, rewards=None):
        G.adv(name, parent, icon, frame, criteria, rewards=rewards)

    def visit(s):
        return {"visit": {"trigger": "minecraft:location", "conditions": {"player": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": f"{NS}:{s}"}}}]}}}

    def kill(t):
        return {"kill": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns(t)}}]}}}
    done = {"done": {"trigger": "minecraft:impossible"}}
    a("visit_service_outpost", "enter_techville", "charging_station", "task", visit("service_outpost"))
    # Granted in code: a scrap trade with a Maintenance Robot; a gift from a Gardener Robot; a repair by hand;
    # a Signal Tower brought back online.
    a("scrap_for_parts", "visit_service_outpost", "scrap_metal", "task", done)
    a("field_repair", "visit_service_outpost", "maintenance_tool", "task", done)
    a("garden_helper", "enter_techville", "signal_flower", "task", done)
    a("charged_up", "field_repair", "energy_cell", "task", {"cell": has("energy_cell")})
    a("restore_signal_tower", "charged_up", "signal_tower_control", "goal", done, rewards={"experience": 50})
    a("restricted_area", "enter_techville", "sensor_lens", "task", kill("security_drone"))
    a("shell_shocked", "enter_techville", "scrap_pile", "task", kill("scrap_crab"))
    a("down_the_hatch", "enter_techville", "hazard_floor", "task", visit("utility_access"))


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
