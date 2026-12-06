#!/usr/bin/env python3
"""1.0.0 data (Tech tab), part 2: the Scrap Caverns under Techville and the Abandoned Tech Company.

Electronic scrap heaps (circuit, cable, compacted), discarded monitors and computer carcasses, cable bundles, metal
grating, broken conveyors; coolant (a fluid), its valve, battery modules and their circuit breaker; Nexite ore and
its materials; the Component Processor; the company's facility blocks (power junction, security shutter, server rack,
guide light, office computer, display screen, Gateway Computer, service exit, company logo); the Scrap Caverns biome
and its dressing, the Nexite ore, the Scrap Depot, Coolant Reservoir, Buried Section and Abandoned Tech Company
structures; loot, recipes, Alloy Table recipes, tags, sounds and advancements.

Called by tools/gen_resources.py after gen_stage11.
"""
import json, os
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, state, tag, shaped, shapeless, has, drop_self, silk_or
from gen_stage11 import b, model, FACINGS, entry, pool, table, chance, count_fn, G_scatter

W = f"{D}/worldgen"
SIDES = ("north", "south", "east", "west")


def orientable(name, front, side, top=None, bottom=None):
    model(name, {"parent": "minecraft:block/orientable_with_bottom", "textures": {
        "front": b(front), "side": b(side), "top": b(top or side), "bottom": b(bottom or top or side)}})


def facing_state(block, models, extra=None):
    """models: {props-string (without facing) or "": model name}. Writes facing variants rotated by y."""
    variants = {}
    for key, m in models.items():
        for facing, y in FACINGS:
            k = f"facing={facing}" + (("," + key) if key else "")
            # Blockstate keys must be sorted alphabetically by property name; build and sort.
            parts = sorted(k.split(","))
            v = {"model": b(m)}
            if y:
                v["y"] = y
            variants[",".join(parts)] = v
    write(f"{A}/blockstates/{block}.json", {"variants": variants})


def box(frm, to, faces, tex_for):
    """An element whose faces all use texture tex_for(face) with auto UVs."""
    out = {}
    for f in faces:
        x0, y0, z0 = frm; x1, y1, z1 = to
        uv = {"north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
              "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0], "west": [z0, 16 - y1, z1, 16 - y0],
              "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0]}[f]
        out[f] = {"uv": uv, "texture": tex_for(f)}
    return {"from": list(frm), "to": list(to), "faces": out}


ALL6 = ("north", "south", "east", "west", "up", "down")


# =================================================================== assets
def gen_assets():
    for name in ("circuit_scrap", "cable_scrap", "compacted_scrap", "nexite_ore", "deepslate_nexite_ore", "nexite_block"):
        G.block_cube(name)
    model("metal_grating", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout", "textures": {"all": b("metal_grating")}})
    simple_state("metal_grating")
    item_def("metal_grating", b("metal_grating"))

    # Cable bundle: a pillar of thick cables (ends show the cut cores).
    model("cable_bundle", {"parent": "minecraft:block/cube_column", "textures": {"end": b("cable_bundle_end"), "side": b("cable_bundle")}})
    model("cable_bundle_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": b("cable_bundle_end"), "side": b("cable_bundle")}})
    write(f"{A}/blockstates/cable_bundle.json", {"variants": {
        "axis=y": {"model": b("cable_bundle")}, "axis=z": {"model": b("cable_bundle_horizontal"), "x": 90},
        "axis=x": {"model": b("cable_bundle_horizontal"), "x": 90, "y": 90}}})
    item_def("cable_bundle", b("cable_bundle"))

    orientable("computer_carcass", "computer_carcass_front", "computer_carcass_side", "computer_carcass_top")
    facing_state("computer_carcass", {"": "computer_carcass"})
    item_def("computer_carcass", b("computer_carcass"))
    orientable("company_logo", "company_logo", "techville_concrete")
    facing_state("company_logo", {"": "company_logo"})
    item_def("company_logo", b("company_logo"))

    # Discarded monitor: an old boxy screen on a little stand, cracked; some still glow.
    for lit in ("on", "off"):
        t = {"particle": b("discarded_monitor_side"), "screen": b(f"discarded_monitor_screen_{lit}"), "side": b("discarded_monitor_side"),
             "back": b("discarded_monitor_back")}
        model(f"discarded_monitor_{lit}", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": t, "elements": [
            box((4, 0, 5), (12, 1, 13), ALL6, lambda f: "#side"),
            box((1, 1, 2), (15, 12, 11), ALL6, lambda f: "#screen" if f == "north" else "#side"),
            box((3, 3, 11), (13, 11, 15), ("south", "east", "west", "up", "down"), lambda f: "#back")]})
    facing_state("discarded_monitor", {"lit=true": "discarded_monitor_on", "lit=false": "discarded_monitor_off"})
    item_def("discarded_monitor", b("discarded_monitor_on"))

    # Broken conveyor: a 6 px tall belt section with torn rubber; the belt runs along the facing.
    model("broken_conveyor", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"particle": b("broken_conveyor_side"), "top": b("broken_conveyor_top"), "side": b("broken_conveyor_side"),
                     "end": b("broken_conveyor_end")},
        "elements": [box((0, 0, 0), (16, 6, 16), ALL6, lambda f: "#top" if f == "up" else "#end" if f in ("north", "south") else "#side")]})
    facing_state("broken_conveyor", {"": "broken_conveyor"})
    item_def("broken_conveyor", b("broken_conveyor"))

    # Coolant: the block model only gives the break particle.
    write(f"{A}/models/block/coolant.json", {"textures": {"particle": b("coolant_still")}})
    simple_state("coolant")
    flat_item("coolant_bucket")

    # Coolant valve: a wheel on a pipe housing; a gauge shows dry / primed, the wheel turns when open.
    for m in ("coolant_valve", "coolant_valve_primed", "coolant_valve_open"):
        orientable(m, m, "coolant_valve_side", "coolant_valve_top")
    models = {}
    for op in ("false", "true"):
        for pr in ("false", "true"):
            models[f"open={op},primed={pr}"] = "coolant_valve_open" if op == "true" else ("coolant_valve_primed" if pr == "true" else "coolant_valve")
    facing_state("coolant_valve", models)
    item_def("coolant_valve", b("coolant_valve"))

    # Battery module: a cell module with charge lights on the front; unstable ones flash more and more as they warn.
    def battery(name, front):
        t = {"particle": b("battery_module_side"), "front": b(front), "side": b("battery_module_side"), "top": b("battery_module_top")}
        model(name, {"parent": "minecraft:block/block", "textures": t, "elements": [
            box((1, 0, 3), (15, 14, 13), ALL6, lambda f: "#front" if f == "north" else "#top" if f in ("up", "down") else "#side"),
            box((3, 14, 5), (5, 15, 7), ("north", "south", "east", "west", "up"), lambda f: "#top"),
            box((11, 14, 5), (13, 15, 7), ("north", "south", "east", "west", "up"), lambda f: "#top")]})
    models = {}
    for charge in ("charged", "unstable", "depleted"):
        for w in range(4):
            if charge == "unstable":
                battery(f"battery_module_unstable_{w}", f"battery_module_unstable_{w}")
                models[f"charge={charge},warning={w}"] = f"battery_module_unstable_{w}"
            else:
                models[f"charge={charge},warning={w}"] = f"battery_module_{charge}"
    battery("battery_module_charged", "battery_module_charged")
    battery("battery_module_depleted", "battery_module_depleted")
    facing_state("battery_module", models)
    item_def("battery_module", b("battery_module_charged"))

    # Circuit breaker: a wall box with a big lever (up green: on, down red: off).
    for on in ("on", "off"):
        t = {"particle": b("circuit_breaker_side"), "front": b(f"circuit_breaker_{on}"), "side": b("circuit_breaker_side")}
        model(f"circuit_breaker_{on}", {"parent": "minecraft:block/block", "textures": t, "elements": [
            box((3, 2, 11), (13, 14, 16), ALL6, lambda f: "#front" if f == "north" else "#side")]})
    facing_state("circuit_breaker", {"on=true": "circuit_breaker_on", "on=false": "circuit_breaker_off"})
    item_def("circuit_breaker", b("circuit_breaker_on"))

    # Nexite: items.
    for i in ("damaged_component", "conductive_coil", "raw_nexite", "nexite_crystal", "memory_circuit", "interface_prototype",
              "interface_module", "cable_worm_spawn_egg", "scrap_compactor_spawn_egg"):
        flat_item(i)

    # Component processor: a squat machine with a coolant window on top; front shows idle / working / dry.
    for s in ("idle", "working", "dry"):
        orientable(f"component_processor_{s}", f"component_processor_front_{s}", "component_processor_side", "component_processor_top",
                   "component_processor_bottom")
    facing_state("component_processor", {f"status={s}": f"component_processor_{s}" for s in ("idle", "working", "dry")})
    item_def("component_processor", b("component_processor_idle"))

    # Power junction: a heavy panel with a cell slot and a status light.
    for s in ("offline", "online"):
        orientable(f"power_junction_{s}", f"power_junction_{s}", "power_junction_side", "power_junction_top")
    facing_state("power_junction", {"online=false": "power_junction_offline", "online=true": "power_junction_online"})
    item_def("power_junction", b("power_junction_offline"))

    # Security shutter: a steel roller door (a blue frost mark on cooling-locked ones); open, it is rolled up at the top.
    for c in ("", "_cooling"):
        model(f"security_shutter{c}", {"parent": "minecraft:block/cube_all", "textures": {"all": b(f"security_shutter{c}")}})
    model("security_shutter_open", {"parent": "minecraft:block/block", "textures": {"particle": b("security_shutter"),
        "roll": b("security_shutter_rolled")}, "elements": [box((0, 13, 0), (16, 16, 16), ALL6, lambda f: "#roll")]})
    write(f"{A}/blockstates/security_shutter.json", {"variants": {
        "cooling=false,open=false": {"model": b("security_shutter")}, "cooling=true,open=false": {"model": b("security_shutter_cooling")},
        "cooling=false,open=true": {"model": b("security_shutter_open")}, "cooling=true,open=true": {"model": b("security_shutter_open")}}})
    item_def("security_shutter", b("security_shutter"))

    # Server rack: dark, or with blinking status lights (animated texture).
    for a, f in (("", "server_rack_front"), ("_active", "server_rack_front_active")):
        orientable(f"server_rack{a}", f, "server_rack_side", "server_rack_top")
    facing_state("server_rack", {"active=false": "server_rack", "active=true": "server_rack_active"})
    item_def("server_rack", b("server_rack_active"))

    for s in ("on", "off"):
        model(f"guide_light_{s}", {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": b(f"guide_light_{s}"), "side": b("guide_light_side"), "bottom": b("guide_light_side")}})
    write(f"{A}/blockstates/guide_light.json", {"variants": {"lit=true": {"model": b("guide_light_on")}, "lit=false": {"model": b("guide_light_off")}}})
    item_def("guide_light", b("guide_light_on"))

    # Office computer: a flat screen on a stand with a keyboard in front.
    t = {"particle": b("office_computer_side"), "screen": b("office_computer_screen"), "side": b("office_computer_side"),
         "keys": b("office_computer_keys")}
    model("office_computer", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": t, "elements": [
        box((3, 0, 3), (13, 1, 7), ALL6, lambda f: "#keys" if f == "up" else "#side"),
        box((6, 0, 10), (10, 3, 13), ALL6, lambda f: "#side"),
        box((2, 3, 9), (14, 12, 11), ALL6, lambda f: "#screen" if f == "north" else "#side")]})
    facing_state("office_computer", {"": "office_computer"})
    item_def("office_computer", b("office_computer"))

    # Display screen: one of eight panels of a 4 x 2 wall screen; the picture is cut across the eight parts.
    models = {}
    for mode in ("off", "glitch", "aero", "link"):
        for part in range(8):
            name = f"display_screen_{mode}_{part}"
            orientable(name, name, "display_screen_side", "display_screen_side")
            models[f"mode={mode},part={part}"] = name
    facing_state("display_screen", models)
    item_def("display_screen", b("display_screen_aero_1"))

    # Gateway computer: the console under the big screen, with Nexite supports; its front follows the stage.
    for s in ("limited", "module", "ready", "linked"):
        orientable(f"gateway_computer_{s}", f"gateway_computer_{s}", "gateway_computer_side", "gateway_computer_top")
    facing_state("gateway_computer", {f"stage={s}": f"gateway_computer_{s}" for s in ("limited", "module", "ready", "linked")})
    item_def("gateway_computer", b("gateway_computer_limited"))

    # Service exit: a maintenance hatch-door (opens only from the inside); open, only its top frame stays.
    orientable("service_exit", "service_exit_front", "metal_floor", "metal_floor")
    model("service_exit_open", {"parent": "minecraft:block/block", "textures": {"particle": b("metal_floor"), "frame": b("metal_floor")},
        "elements": [box((0, 14, 0), (16, 16, 16), ALL6, lambda f: "#frame")]})
    facing_state("service_exit", {"open=false": "service_exit", "open=true": "service_exit_open"})
    item_def("service_exit", b("service_exit"))


def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds.
    sounds["entity.cable_worm.ambient"] = ev([f"minecraft:mob/silverfish/say{i}" for i in range(1, 5)], "cable_worm.ambient", 0.6, 0.5)
    sounds["entity.cable_worm.hurt"] = ev([f"minecraft:mob/silverfish/hit{i}" for i in range(1, 4)], "cable_worm.hurt", 0.7)
    sounds["entity.cable_worm.death"] = ev(["minecraft:mob/silverfish/kill"], "cable_worm.death", 0.6)
    sounds["entity.cable_worm.wake"] = ev([f"minecraft:block/copper_bulb/toggle{i}" for i in range(1, 7)], "cable_worm.wake", 0.8)
    sounds["entity.cable_worm.bite"] = ev([f"minecraft:block/trial_spawner/detect_player{i}" for i in (1, 2, 3)], "cable_worm.bite", 1.6, 0.8)
    sounds["entity.cable_worm.charge"] = ev([f"minecraft:block/respawn_anchor/charge{i}" for i in (1, 2, 3)], "cable_worm.charge", 1.2, 0.8)
    sounds["entity.cable_worm.discharge"] = ev([f"minecraft:block/conduit/attack{i}" for i in (1, 2, 3)], "cable_worm.discharge", 0.8)
    sounds["entity.scrap_compactor.ambient"] = ev([f"minecraft:block/piston/out"], "scrap_compactor.ambient", 0.5, 0.5)
    sounds["entity.scrap_compactor.hurt"] = ev([f"minecraft:block/anvil/land"], "scrap_compactor.hurt", 1.3, 0.6)
    sounds["entity.scrap_compactor.death"] = ev([f"minecraft:random/anvil_break"], "scrap_compactor.death", 0.6)
    sounds["entity.scrap_compactor.rev"] = ev([f"minecraft:block/vault/activate"], "scrap_compactor.rev", 0.5)
    sounds["entity.scrap_compactor.crush"] = ev([f"minecraft:block/anvil/land", "minecraft:random/explode1"], "scrap_compactor.crush", 0.7, 0.8)
    sounds["entity.scrap_compactor.plate"] = ev([f"minecraft:block/copper/place{i}" for i in range(1, 5)], "scrap_compactor.plate", 0.8)
    sounds["entity.scrap_compactor.plate_break"] = ev([f"minecraft:block/copper/break{i}" for i in range(1, 5)], "scrap_compactor.plate_break", 0.6)
    sounds["entity.scrap_compactor.tracks"] = ev([f"minecraft:block/chain/step{i}" for i in range(1, 7)], "scrap_compactor.tracks", 0.6, 0.6)
    # Scrap Caverns: dripping, settling metal, a distant relay or fan.
    sounds["ambient.scrap_caverns.additions"] = ev(["minecraft:block/vault/ambient1", "minecraft:block/vault/ambient2",
        "minecraft:block/copper/step1", "minecraft:block/chain/break1", "minecraft:block/crafter/craft", "minecraft:block/beacon/ambient"],
        "scrap_caverns.ambient", 0.6, 0.4)
    write(path, sounds)


# =================================================================== loot
SILK = G.SILK


def gen_loot():
    for blk in ("compacted_scrap", "discarded_monitor", "cable_bundle", "metal_grating", "broken_conveyor", "coolant_valve",
                "circuit_breaker", "nexite_block", "component_processor", "power_junction", "server_rack", "guide_light",
                "office_computer", "display_screen", "company_logo"):
        write(f"{D}/loot_table/blocks/{blk}.json", drop_self(blk))
    write(f"{D}/loot_table/blocks/coolant.json", {"type": "minecraft:block", "pools": []})
    for blk in ("security_shutter", "service_exit", "gateway_computer"):
        write(f"{D}/loot_table/blocks/{blk}.json", {"type": "minecraft:block", "pools": []})
    fortune = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:uniform_bonus_count",
               "parameters": {"bonusMultiplier": 1}}
    decay = {"function": "minecraft:explosion_decay"}
    not_silk = {"condition": "minecraft:inverted", "term": SILK}
    # A heap drops what it looks like: circuit heaps give boards and damaged components, cable heaps give cables.
    table("blocks/circuit_scrap", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [entry("circuit_scrap", conditions=[SILK]),
            entry("damaged_component", 1.0, 2.0, extra=[fortune, decay])]}]),
        pool(1.0, [entry("circuit_board")], conditions=[not_silk, chance(0.08)])])
    table("blocks/cable_scrap", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [entry("cable_scrap", conditions=[SILK]),
            entry("recovered_cable", 1.0, 3.0, extra=[fortune, decay])]}])])
    # Computer carcass: scrap and a damaged component; battery module: a full cell if charged, an empty casing otherwise.
    table("blocks/computer_carcass", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [entry("computer_carcass", conditions=[SILK]),
            entry("scrap_metal", 1.0, 3.0)]}]),
        pool(1.0, [entry("damaged_component")], conditions=[not_silk, chance(0.6)])])
    charged = lambda c: {"condition": "minecraft:block_state_property", "block": ns("battery_module"), "properties": {"charge": c}}
    table("blocks/battery_module", "block", [pool(1.0, [{"type": "minecraft:alternatives", "children": [
        entry("battery_module", conditions=[SILK]),
        entry("energy_cell", conditions=[charged("charged")]),
        entry("empty_energy_cell")]}]), pool(1.0, [entry("scrap_metal", 1.0, 2.0)], conditions=[not_silk])])
    ore = {"type": "minecraft:item", "name": ns("raw_nexite"), "functions": [
        {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}, decay]}
    for o in ("nexite_ore", "deepslate_nexite_ore"):
        write(f"{D}/loot_table/blocks/{o}.json", silk_or(o, ore))

    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    table("entities/cable_worm", "entity", [
        pool(1.0, [entry("recovered_cable", 1.0, 3.0, extra=[looting])]),
        pool(1.0, [entry("conductive_coil")], conditions=[killed, {"condition": "minecraft:random_chance_with_enchanted_bonus",
            "enchantment": "minecraft:looting", "unenchanted_chance": 0.15, "enchanted_chance": {"type": "minecraft:linear", "base": 0.2, "per_level_above_first": 0.05}}])])
    table("entities/scrap_compactor", "entity", [
        pool(1.0, [entry("scrap_metal", 3.0, 6.0, extra=[looting])]),
        pool(1.0, [entry("compacted_scrap", 1.0, 2.0)]),
        pool(1.0, [entry("circuit_board", weight=2), entry("damaged_component", 1.0, 2.0, weight=3), entry("energy_cell", weight=1)],
             conditions=[killed, chance(0.5)])])

    def chest(name, pools):
        table(f"chests/{name}", "chest", pools)
    chest("scrap_depot", [pool(5.0, [
        entry("scrap_metal", 2.0, 6.0, 12), entry("recovered_cable", 1.0, 4.0, 10), entry("damaged_component", 1.0, 3.0, 8),
        entry("circuit_board", weight=4), entry("empty_energy_cell", 1.0, 2.0, 6), entry("energy_cell", weight=2),
        entry("compacted_scrap", 1.0, 2.0, 4), entry("conductive_coil", weight=2), entry("raw_nexite", 1.0, 2.0, 3),
        entry("minecraft:iron_ingot", 1.0, 3.0, 6), entry("minecraft:copper_ingot", 2.0, 5.0, 6), entry("minecraft:torch", 2.0, 6.0, 4)],
        lo=3.0)])
    chest("coolant_reservoir", [
        pool(1.0, [entry("coolant_bucket")]),
        pool(4.0, [entry("scrap_metal", 1.0, 4.0, 10), entry("recovered_cable", 1.0, 3.0, 8), entry("minecraft:bucket", weight=6),
                   entry("damaged_component", 1.0, 2.0, 6), entry("minecraft:copper_ingot", 2.0, 6.0, 8), entry("minecraft:snowball", 2.0, 8.0, 3),
                   entry("minecraft:ice", 1.0, 3.0, 3)], lo=2.0)])
    chest("buried_section", [
        pool(1.0, [entry("raw_nexite", 1.0, 3.0)], conditions=[chance(0.6)]),
        pool(4.0, [entry("scrap_metal", 1.0, 4.0, 10), entry("circuit_board", weight=6), entry("damaged_component", 1.0, 2.0, 8),
                   entry("energy_cell", weight=3), entry("conductive_coil", weight=3), entry("minecraft:paper", 1.0, 4.0, 6),
                   entry("minecraft:glow_ink_sac", 1.0, 2.0, 3), entry("minecraft:redstone", 2.0, 5.0, 6)], lo=2.0)])
    chest("company_office", [pool(5.0, [
        entry("minecraft:paper", 2.0, 6.0, 12), entry("minecraft:book", 1.0, 2.0, 6), entry("circuit_board", weight=5),
        entry("recovered_cable", 1.0, 3.0, 6), entry("empty_energy_cell", weight=5), entry("minecraft:cookie", 1.0, 4.0, 6),
        entry("minecraft:apple", 1.0, 3.0, 5), entry("minecraft:glass_bottle", 1.0, 2.0, 4), entry("minecraft:map", weight=2),
        entry("maintenance_tool", weight=2, extra=[{"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.3, "max": 0.8}}])],
        lo=3.0)])
    # The lab chest always holds an Energy Cell (for the lab power junction).
    chest("company_lab", [
        pool(1.0, [entry("energy_cell")]),
        pool(4.0, [entry("nexite_crystal", 1.0, 2.0, 5), entry("raw_nexite", 1.0, 3.0, 6), entry("circuit_board", 1.0, 2.0, 8),
                   entry("memory_circuit", weight=1), entry("conductive_coil", 1.0, 2.0, 5), entry("sensor_lens", weight=4),
                   entry("minecraft:glass_bottle", 1.0, 3.0, 5), entry("minecraft:redstone", 2.0, 6.0, 8), entry("minecraft:amethyst_shard", 1.0, 3.0, 3)],
             lo=2.0)])
    # The prototype room: the damaged prototype that hints at the module recipe, always.
    chest("company_prototype", [
        pool(1.0, [entry("interface_prototype")]),
        pool(1.0, [entry("memory_circuit")], conditions=[chance(0.5)]),
        pool(3.0, [entry("nexite_crystal", 1.0, 3.0, 6), entry("conductive_coil", 1.0, 2.0, 6), entry("circuit_board", 1.0, 2.0, 6),
                   entry("energy_cell", weight=3)], lo=1.0)])
    # The server room: a second energy cell (server junction) and a coolant bucket (the valve), always.
    chest("company_server", [
        pool(1.0, [entry("energy_cell")]),
        pool(1.0, [entry("coolant_bucket")]),
        pool(4.0, [entry("circuit_board", 1.0, 3.0, 8), entry("memory_circuit", weight=2), entry("damaged_component", 1.0, 3.0, 8),
                   entry("recovered_cable", 2.0, 5.0, 8), entry("conductive_coil", weight=4), entry("nexite_crystal", weight=3)], lo=2.0)])


# =================================================================== recipes
def gen_recipes():
    # Revival recipes.
    shapeless("compacted_scrap", ["scrap_metal"] * 9, "compacted_scrap", 1, "building")
    shapeless("scrap_metal_from_compacted_scrap", ["compacted_scrap"], "scrap_metal", 9, "misc")
    shaped("cable_bundle", ["CC", "CC"], {"C": "recovered_cable"}, "cable_bundle", 1, "building")
    shapeless("recovered_cable_from_cable_bundle", ["cable_bundle"], "recovered_cable", 4, "misc")
    shaped("metal_grating", ["S S", " S ", "S S"], {"S": "scrap_metal"}, "metal_grating", 4, "building")
    shaped("conductive_coil", ["CCC", "CIC", " C "], {"C": "recovered_cable", "I": "minecraft:copper_ingot"}, "conductive_coil", 1, "misc")
    shaped("component_processor", ["SBS", "CFC", "SIS"], {"S": "scrap_metal", "B": "circuit_board", "C": "conductive_coil",
           "F": "minecraft:furnace", "I": "minecraft:iron_block"}, "component_processor", 1, "misc")
    shaped("circuit_breaker", ["SLS", "SCS", "SRS"], {"S": "scrap_metal", "L": "minecraft:lever", "C": "conductive_coil",
           "R": "minecraft:redstone"}, "circuit_breaker", 1, "redstone")
    shaped("coolant_valve", [" W ", "CPC", " S "], {"W": "minecraft:iron_ingot", "C": "minecraft:copper_ingot",
           "P": "minecraft:bucket", "S": "scrap_metal"}, "coolant_valve", 1, "redstone")
    shaped("guide_light", ["GGG", "SLS"], {"G": "minecraft:glass_pane", "S": "scrap_metal", "L": "minecraft:glowstone_dust"},
           "guide_light", 4, "building")
    shaped("nexite_block", ["NNN", "NNN", "NNN"], {"N": "nexite_crystal"}, "nexite_block", 1, "building")
    shapeless("nexite_crystal_from_block", ["nexite_block"], "nexite_crystal", 9, "misc")
    for kind, time in (("smelting", 200), ("blasting", 100)):
        G.cooking(f"nexite_crystal_from_raw_nexite_{kind}", kind, "raw_nexite", "nexite_crystal", 1.0, time)
        G.cooking(f"nexite_crystal_from_nexite_ore_{kind}", kind, f"#{NS}:nexite_ores", "nexite_crystal", 1.0, time)
    # Alloy Table: Nexite combines with the regional metals (memory and interface parts).
    write(f"{D}/recipe/alloy_table/memory_circuit.json", {"type": f"{NS}:alloy_table", "pattern": ["XNX", "NBN", "XNX"],
        "key": {"X": ns("cobalt_ingot"), "N": ns("nexite_crystal"), "B": ns("circuit_board")}, "result": {"id": ns("memory_circuit"), "count": 1}})
    write(f"{D}/recipe/alloy_table/interface_module.json", {"type": f"{NS}:alloy_table",
        "pattern": [" LNL ", "LMCML", "NCECN", "LMCML", " LNL "],
        "key": {"L": ns("lead_ingot"), "N": ns("nexite_crystal"), "M": ns("memory_circuit"), "C": ns("conductive_coil"), "E": ns("energy_cell")},
        "result": {"id": ns("interface_module"), "count": 1}})


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("block", NS, "scrap_heaps", n("scrap_pile", "circuit_scrap", "cable_scrap"))
    tag("fluid", NS, "coolant", n("coolant", "flowing_coolant"))
    tag("block", "minecraft", "mineable/pickaxe", n("compacted_scrap", "discarded_monitor", "computer_carcass", "metal_grating",
        "broken_conveyor", "coolant_valve", "battery_module", "circuit_breaker", "nexite_ore", "deepslate_nexite_ore", "nexite_block",
        "component_processor", "power_junction", "security_shutter", "server_rack", "guide_light", "office_computer", "display_screen",
        "gateway_computer", "service_exit", "company_logo"))
    tag("block", "minecraft", "mineable/shovel", n("circuit_scrap", "cable_scrap"))
    tag("block", "minecraft", "mineable/axe", n("cable_bundle"))
    tag("block", "minecraft", "needs_stone_tool", n("compacted_scrap", "battery_module", "component_processor", "power_junction"))
    tag("block", "minecraft", "needs_iron_tool", n("nexite_ore", "deepslate_nexite_ore", "nexite_block"))
    ores = n("nexite_ore", "deepslate_nexite_ore")
    for k in ("block", "item"):
        tag(k, NS, "nexite_ores", ores)
        tag(k, "c", "ores", ores)
        tag(k, "c", "ores/nexite", ores)
        tag(k, "c", "ores_in_ground/stone", n("nexite_ore"))
        tag(k, "c", "ores_in_ground/deepslate", n("deepslate_nexite_ore"))
    tag("item", "c", "raw_materials", n("raw_nexite"))
    tag("item", "c", "raw_materials/nexite", n("raw_nexite"))
    tag("item", "c", "gems", n("nexite_crystal"))
    tag("item", "c", "gems/nexite", n("nexite_crystal"))
    for t in [("minecraft", "is_overworld"), ("c", "is_overworld"), ("c", "is_cave"), (NS, "is_tech"),
              ("minecraft", "has_structure/mineshaft"), ("minecraft", "has_structure/stronghold"),
              ("minecraft", "has_structure/trial_chambers")]:
        tag("worldgen/biome", t[0], t[1], n("scrap_caverns"))
    for s in ("scrap_depot", "coolant_reservoir", "buried_section"):
        tag("worldgen/biome", NS, f"has_structure/{s}", n("scrap_caverns"))
    # The jigsaw checks the biome at its start point, 26 blocks under the surface: under Techville that is already the
    # Scrap Caverns (which only exist under Techville), so both count.
    tag("worldgen/biome", NS, "has_structure/abandoned_company", n("techville", "scrap_caverns"))


# =================================================================== worldgen
def gen_worldgen():
    # Cavern dressing (Java features, see ScrapCavernFeature): found on cave floors by scanning down.
    def floor_scan(count, lo=-54, hi=48):
        return [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
                {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}},
                {"type": "minecraft:environment_scan", "direction_of_search": "down", "max_steps": 12,
                 "target_condition": {"type": "minecraft:solid"},
                 "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": ["minecraft:air", "minecraft:cave_air"]}},
                {"type": "minecraft:random_offset", "xz_spread": 0, "y_spread": 1},
                {"type": "minecraft:biome"}]
    for name, count in (("scrap_mound", 28), ("cable_runs", 14), ("battery_bank", 8), ("coolant_pool", 12), ("conveyor_ruin", 8),
                        ("prospect_tunnel", 3)):
        write(f"{W}/configured_feature/{name}.json", {"type": f"{NS}:{name}", "config": {}})
        write(f"{W}/placed_feature/{name}.json", {"feature": f"{NS}:{name}", "placement": floor_scan(count)})
    # Loose single heaps and lit screens on the floors (in between the mounds).
    # (26.1 has no random_patch: the scatter lives in the placement — count + offset + a floor/air check.)
    write(f"{W}/configured_feature/cavern_scrap_bits.json", {"type": "minecraft:simple_block", "config": {"to_place": {
        "type": "minecraft:weighted_state_provider", "entries": [
            {"data": state("scrap_pile"), "weight": 6}, {"data": state("circuit_scrap"), "weight": 4}, {"data": state("cable_scrap"), "weight": 4},
            {"data": state("discarded_monitor", facing="north", lit=True), "weight": 1}, {"data": state("discarded_monitor", facing="east", lit=False), "weight": 1},
            {"data": state("computer_carcass", facing="south"), "weight": 1}]}}})
    write(f"{W}/placed_feature/cavern_scrap_bits.json", {"feature": f"{NS}:cavern_scrap_bits", "placement": floor_scan(10)[:-1] + [
        {"type": "minecraft:count", "count": 12},
        {"type": "minecraft:random_offset", "xz_spread": {"type": "minecraft:trapezoid", "min": -5, "max": 5, "plateau": 0},
         "y_spread": {"type": "minecraft:trapezoid", "min": -1, "max": 1, "plateau": 0}},
        {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
            {"type": "minecraft:matching_blocks", "blocks": ["minecraft:air", "minecraft:cave_air"]},
            {"type": "minecraft:has_sturdy_face", "direction": "up", "offset": [0, -1, 0]}]}},
        {"type": "minecraft:biome"}]})

    # Nexite ore (configurable like the Alloy System ores: section ores.nexite).
    stone = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}
    deep = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}
    feats = []
    for variant, target, block, size in (("stone", stone, "nexite_ore", 6), ("deepslate", deep, "deepslate_nexite_ore", 6)):
        name = f"ore_nexite_{variant}"
        write(f"{W}/configured_feature/{name}.json", {"type": "minecraft:ore", "config": {
            "discard_chance_on_air_exposure": 0.0, "size": size, "targets": [{"state": {"Name": ns(block)}, "target": target}]}})
        write(f"{W}/placed_feature/{name}.json", {"feature": f"{NS}:{name}", "placement": [
            {"type": f"{NS}:alloy_ore", "ore": "nexite", "variant": variant}, {"type": "minecraft:biome"}]})
        feats.append(f"{NS}:{name}")
    path = f"{D}/neoforge/biome_modifier/alloy_ores.json"
    mod = json.load(open(path, encoding="utf-8"))
    mod["ores"] = [e for e in mod["ores"] if e["ore"] != "nexite"] + [{"ore": "nexite", "features": feats}]
    write(path, mod)

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    write(f"{W}/biome/scrap_caverns.json", {
        "attributes": {
            "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.deep_dark"}},
            "minecraft:audio/ambient_sounds": {
                "additions": {"sound": f"{NS}:ambient.scrap_caverns.additions", "tick_chance": 0.005},
                "mood": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave", "tick_delay": 6000}},
            # Fine metal dust and the odd spark in the air; a dark grey-green haze.
            "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:dust", "color": 0x7A8A78, "scale": 0.5}, "probability": 0.002},
                                                   {"particle": {"type": "minecraft:electric_spark"}, "probability": 0.0002}],
            "minecraft:visual/fog_color": "#2a302c", "minecraft:visual/sky_color": "#8fb4dc", "minecraft:visual/water_fog_color": "#1a3a36"},
        "carvers": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"],
        "downfall": 0.4,
        "effects": {"foliage_color": "#5a6a50", "grass_color": "#6a7a5a", "water_color": "#3a6a6a"},
        "features": [[], ["minecraft:lake_lava_underground"], [], ["minecraft:monster_room", "minecraft:monster_room_deep"], [], [],
                     G.VANILLA_UNDERGROUND, [], ["minecraft:spring_water", "minecraft:spring_lava"],
                     [f"{NS}:prospect_tunnel", f"{NS}:coolant_pool", f"{NS}:battery_bank", f"{NS}:conveyor_ruin", f"{NS}:scrap_mound",
                      f"{NS}:cable_runs", f"{NS}:cavern_scrap_bits", "minecraft:glow_lichen"],
                     []],
        "has_precipitation": True,
        "spawn_costs": {},
        "spawners": {
            "ambient": [spawn("minecraft:bat", 10, 8, 8)], "axolotls": [],
            "creature": [spawn("scrap_crab", 10, 1, 2)], "misc": [],
            "monster": [spawn("cable_worm", 90, 1, 2), spawn("scrap_compactor", 18, 1, 1), spawn("minecraft:zombie", 60, 2, 4),
                        spawn("minecraft:skeleton", 60, 2, 4), spawn("minecraft:creeper", 50, 1, 2), spawn("minecraft:spider", 40, 1, 2)],
            "underground_water_creature": [spawn("minecraft:glow_squid", 10, 4, 6)], "water_ambient": [], "water_creature": []},
        "temperature": 0.6})

    # --- Cave structures (template set into a cave, like the Mushroom Depths outposts) -----------------------------
    def cave(name, salt, spacing, min_y, max_y, clearance):
        write(f"{W}/structure/{name}.json", {"type": f"{NS}:mushroom_cave_structure", "biomes": f"#{NS}:has_structure/{name}",
            "step": "underground_structures", "spawn_overrides": {}, "terrain_adaptation": "beard_box",
            "template": f"{NS}:{name}", "min_y": min_y, "max_y": max_y, "clearance": clearance})
        for freq, factor in {"rare": 1.4, "normal": 1.0, "common": 0.7}.items():
            sp = int(spacing * factor)
            write(f"{W}/structure_set/{name}_{freq}.json", {
                "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
                "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
                "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": max(4, sp // 3), "salt": salt}})
    cave("scrap_depot", 902114601, 12, -40, 30, 6)
    cave("coolant_reservoir", 902114602, 16, -44, 24, 6)
    cave("buried_section", 902114603, 18, -30, 20, 5)

    # --- Abandoned Tech Company: one large template; ground floor slab at template y 25, three levels below. No terrain
    # adaptation (beards would carve the buried levels): the template carries its own walls and clears its interiors.
    write(f"{W}/structure/abandoned_company.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/abandoned_company",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none",
        "start_pool": f"{NS}:abandoned_company/start", "size": 1, "start_height": {"absolute": -26},
        "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
    write(f"{W}/template_pool/abandoned_company/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {
        "element_type": "minecraft:single_pool_element", "location": f"{NS}:abandoned_company", "projection": "rigid",
        "processors": "minecraft:empty"}}]})
    for freq, (sp, sep) in {"rare": (40, 20), "normal": (28, 14), "common": (18, 9)}.items():
        write(f"{W}/structure_set/abandoned_company_{freq}.json", {
            "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": "abandoned_company"}],
            "structures": [{"structure": f"{NS}:abandoned_company", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": sep, "salt": 662019477}})


# =================================================================== advancements
def gen_advancements():
    def a(name, parent, icon, frame, criteria, rewards=None):
        G.adv(name, parent, icon, frame, criteria, rewards=rewards)

    def visit(s):
        return {"visit": {"trigger": "minecraft:location", "conditions": {"player": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": f"{NS}:{s}"}}}]}}}

    def kill(t):
        return {"kill": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns(t)}}]}}}
    done = {"done": {"trigger": "minecraft:impossible"}}
    a("enter_scrap_caverns", "enter_techville", "cable_scrap", "task", {"enter": {"trigger": "minecraft:location", "conditions": {"player": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"biomes": f"{NS}:scrap_caverns"}}}]}}})
    a("live_wire", "enter_scrap_caverns", "conductive_coil", "task", kill("cable_worm"))
    a("crushed_it", "enter_scrap_caverns", "compacted_scrap", "task", kill("scrap_compactor"))
    a("keep_it_cool", "enter_scrap_caverns", "coolant_bucket", "task", {"bucket": has("coolant_bucket")})
    a("breaker_tripped", "enter_scrap_caverns", "circuit_breaker", "task", done)
    a("raw_nexite", "enter_scrap_caverns", "raw_nexite", "task", {"nexite": has("raw_nexite")})
    a("refurbished", "raw_nexite", "component_processor", "task", done)
    a("memory_circuit", "refurbished", "memory_circuit", "task", {"circuit": has("memory_circuit")})
    a("visit_abandoned_company", "enter_techville", "company_logo", "task", visit("abandoned_company"))
    a("power_restored", "visit_abandoned_company", "power_junction", "task", done)
    a("server_room_restored", "power_restored", "server_rack", "task", done)
    a("shortcut", "visit_abandoned_company", "service_exit", "task", done)
    a("interface_module", "memory_circuit", "interface_module", "task", {"module": has("interface_module")})
    a("gateway_restored", "server_room_restored", "gateway_computer", "goal", done, rewards={"experience": 100})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
