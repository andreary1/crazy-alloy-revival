#!/usr/bin/env python3
"""Builds the 1.0.0 Techville templates (data/crazyalloy_revival/structure/*.nbt).

Revival designs from the project owner's descriptions:
- Service Outpost (13 x 9 x 13), small and frequent, in three conditions:
  * preserved: clean concrete, a small building with tech-glass windows, a working Charging Station, a Maintenance
    Panel, service lamps, a supply chest and a robot garden (planter boxes and a water basin), with a Maintenance
    Robot and a Gardener Robot. No hostile creatures: it can be explored without combat.
  * overgrown: cracked concrete, moss and vines, holes in the roof, scrap piles, a broken Charging Station, broken
    and sparking maintenance blocks, cobwebs, and a Scrap Crab in the scrap.
  * guarded: a restricted compound marked by a ring of hazard floor, an iron-bar fence and orange lamps at the
    gate, a Security Drone over the roof (it warns before it attacks), two supply chests and a Maintenance Robot.
- Signal Tower (9 x 36 x 9): a lattice of four iron-bar legs round a metal core with a ladder, two service
  platforms, a top platform with a railing, a technician's chest and a mast. Unlit Signal Lights on the corners of
  each platform and at the top of the mast; a broken control box at the foot of the core. The restricted version
  adds a fenced, hazard-marked yard and a Security Drone.
- Utility Access (9 x 10 x 13): a hatch under a small canopy at ground level, a ladder down to a short lit corridor
  and a small control room with maintenance panels, a Charging Station and a shelf chest. Safe: fully lit, no
  creatures. A sealed door at the far end (it leads nowhere yet).
All maintenance blocks placed here have wear=true (they can break down and robots repair them); planter boxes start
dry so the gardeners have work. Front = north (z 0) in template space; the game rotates the whole template.
Run: python3 tools/gen_stage11_structures.py   (requires nbtlib)
"""
import random
from nbtlib import Byte, String
from gen_stage4_structures import Template, container, STAIR, NOT_WET

CON = "techville_concrete"
CRACKED = "cracked_techville_concrete"
METAL = "metal_floor"
RUSTY = "rusty_metal_floor"
HAZARD = "hazard_floor"
GLASS = "tech_glass"
SEA = "minecraft:sea_lantern"
BARS = "minecraft:iron_bars"
DOOR_CLOSED = dict(hinge="left", open="false", powered="false")


def bars(t, x, y, z, **sides):
    t.put(x, y, z, BARS, north=sides.get("n", "false"), south=sides.get("s", "false"), east=sides.get("e", "false"),
          west=sides.get("w", "false"), **NOT_WET)


def lamp(t, x, y, z, condition="working"):
    t.put(x, y, z, "service_lamp", condition=condition, wear="true")


def panel(t, x, y, z, facing, condition="working"):
    t.put(x, y, z, "maintenance_panel", facing=facing, condition=condition, wear="true")


def station(t, x, y, z, facing, broken=False, charge=4):
    t.put(x, y, z, "charging_station", facing=facing, broken=str(broken).lower(), charge=str(0 if broken else charge))


def chest(t, x, y, z, loot, facing="north"):
    t.put(x, y, z, "minecraft:chest", nbt=container("chest", loot), facing=facing, type="single", **NOT_WET)


# =============================================================================================== Service Outpost
def outpost(variant):
    rnd = random.Random({"preserved": 11, "overgrown": 12, "guarded": 13}[variant])
    W, H, D = 13, 9, 13
    t = Template(W, H, D)
    worn = variant == "overgrown"

    def ground(x, z):
        if worn:
            return CRACKED if rnd.random() < 0.45 else ("minecraft:moss_block" if rnd.random() < 0.15 else CON)
        return CON
    # Pad (y 0) with an asphalt path from the door to the front edge.
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, ground(x, z))
    for z in range(0, 3):
        for x in (5, 7):
            t.put(x, 0, z, "asphalt")
        t.put(6, 0, z, "asphalt_line", axis="z")
    if variant == "guarded":
        # The restricted zone is marked: a ring of hazard floor all round the compound.
        for i in range(W):
            for (x, z) in ((i, 0), (i, D - 1), (0, i), (W - 1, i)):
                t.put(x, 0, z, HAZARD)

    # Building: x 3..9, z 3..9, walls y 1..4, roof y 5; doorway in the front wall (x 6, y 1..2).
    x0, x1, z0, z1 = 3, 9, 3, 9
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            corner = x in (x0, x1) and z in (z0, z1)
            t.put(x, 0, z, (RUSTY if worn and rnd.random() < 0.4 else METAL) if not edge else CON)
            for y in range(1, 5):
                if edge:
                    if corner:
                        t.put(x, y, z, METAL)
                    elif y in (2, 3) and (x in (x0, x1) and z in (5, 7) or z == z1 and x in (5, 7)):
                        if worn and rnd.random() < 0.5:
                            t.put(x, y, z, "minecraft:air")      # broken window
                        else:
                            t.put(x, y, z, GLASS)
                    else:
                        t.put(x, y, z, CRACKED if worn and rnd.random() < 0.35 else CON)
                else:
                    t.put(x, y, z, "minecraft:air")
            # Roof with a metal rim; the overgrown one has holes.
            if worn and not edge and rnd.random() < 0.3:
                t.put(x, 5, z, "minecraft:air")
            else:
                t.put(x, 5, z, METAL if edge else CON)
    for y in (1, 2):
        t.put(6, y, z0, "minecraft:air")
    t.put(6, 5, 6, SEA if not worn else "minecraft:air")
    t.put(6, 3, z0, METAL)                                       # lintel

    # Inside, along the back wall (z 8): Charging Station (docks on its north side), chest, maintenance panel.
    station(t, 4, 1, 8, "north", broken=worn)
    chest(t, 5, 1, 8, "service_outpost", "north")
    panel(t, 8, 1, 8, "north", "broken" if worn else "working")
    panel(t, 8, 1, 4, "south", "sparking" if worn else ("working" if variant == "preserved" else rnd.choice(["working", "sparking"])))
    if variant == "guarded":
        chest(t, 4, 1, 4, "service_outpost", "south")
    if not worn:
        t.put(4, 1, 6, "minecraft:white_carpet" if variant == "preserved" else "minecraft:gray_carpet")
        t.put(8, 1, 6, "minecraft:crafting_table")

    # Lamps on bars at the front corners of the pad.
    for x in (2, 10):
        bars(t, x, 1, 1)
        bars(t, x, 2, 1)
        cond = {"preserved": "working", "overgrown": rnd.choice(["sparking", "broken"]), "guarded": "sparking"}[variant]
        lamp(t, x, 3, 1, cond)

    # Garden at the back: planter boxes (dry) with plants, and a water basin for the gardeners.
    plants = ["signal_flower", "minecraft:azure_bluet", "signal_flower", "wired_sapling", "minecraft:oxeye_daisy", "signal_flower"]
    for i, x in enumerate(range(3, 10)):
        if x == 6:
            continue
        t.put(x, 1, 11, "planter_box", watered="false")
        p = plants[i % len(plants)] if not (worn and rnd.random() < 0.4) else "minecraft:dead_bush"
        if p == "wired_sapling":
            t.put(x, 2, 11, p, stage="0")
        else:
            t.put(x, 2, 11, p)
    for z in (10, 11):
        t.put(11, 0, z, "minecraft:water", level="0")

    if variant == "guarded":
        # Fence round the compound with a gate at the front; hazard floor in the gateway, orange lamps beside it.
        for i in range(W):
            for (x, z) in ((i, 0), (i, D - 1), (0, i), (W - 1, i)):
                if z == 0 and 5 <= x <= 7:
                    continue
                along_x = z in (0, D - 1)
                bars(t, x, 1, z, e=str(along_x).lower(), w=str(along_x).lower(), n=str(not along_x).lower(), s=str(not along_x).lower())
        for x in (5, 6, 7):
            t.put(x, 0, 1, HAZARD)
            t.put(x, 0, 2, HAZARD)
        t.entity("security_drone", 6.5, 7.0, 6.5, yaw=180.0, FromStructure=Byte(1))
        t.entity("maintenance_robot", 6.5, 1.0, 6.5, yaw=180.0)
    elif variant == "preserved":
        t.entity("maintenance_robot", 5.5, 1.0, 6.5, yaw=180.0)
        t.entity("gardener_robot", 8.5, 1.0, 10.5, yaw=90.0)
    else:
        # Overgrown: moss, vines, cobwebs and scrap; a Scrap Crab hides among the scrap.
        for (x, z) in ((1, 4), (11, 6), (2, 9), (10, 3), (5, 6), (7, 7)):
            t.put(x, 1, z, "scrap_pile")
        t.put(1, 2, 4, "scrap_pile")
        for (x, z) in ((4, 7), (7, 4), (8, 7)):
            t.put(x, 4, z, "minecraft:cobweb")
        for z in range(4, 9):
            if rnd.random() < 0.6:
                t.put(2, 4, z, "minecraft:vine", east="true", north="false", south="false", west="false", up="false")
                t.put(2, 3, z, "minecraft:vine", east="true", north="false", south="false", west="false", up="false")
        for (x, z) in ((0, 3), (12, 8), (4, 1), (9, 12)):
            t.put(x, 1, z, "minecraft:moss_carpet")
        t.entity("scrap_crab", 10.5, 1.0, 6.5, yaw=270.0, Shell=String("monitor"))
    t.save(f"service_outpost_{variant}")


# =============================================================================================== Signal Tower
def signal_tower(restricted):
    W, H, D = 9, 36, 9
    t = Template(W, H, D)
    TOP = 30                    # top platform floor
    # Base pad.
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, CON)
    for x in range(2, 7):
        for z in range(2, 7):
            t.put(x, 0, z, METAL)
    # Core column (x 4, z 4) of metal from the pad to the top platform; ladder on its north face.
    for y in range(1, TOP):
        t.put(4, y, 4, METAL)
        t.put(4, y, 3, "minecraft:ladder", facing="north", **NOT_WET)
    for y in range(TOP, TOP + 3):
        t.put(4, y, 3, "minecraft:air")
    # The control box at the foot of the core, facing south (broken: it needs a board and a cell).
    t.put(4, 1, 5, "signal_tower_control", facing="south", stage="broken")
    t.put(4, 2, 5, "minecraft:air")
    # Four lattice legs.
    legs = ((2, 2), (6, 2), (2, 6), (6, 6))
    for (x, z) in legs:
        for y in range(1, TOP):
            bars(t, x, y, z)
    # Service platforms (a ring between the legs) and the top platform.
    for y in (10, 20):
        for x in range(2, 7):
            for z in range(2, 7):
                if (x in (2, 6) or z in (2, 6)) and (x, z) not in legs:
                    t.put(x, y, z, METAL)
        for (x, z) in legs:
            t.put(x, y, z, METAL)
        t.put(4, y, 3, "minecraft:ladder", facing="north", **NOT_WET)
        for (x, z) in legs:
            t.put(x, y + 1, z, "signal_light", lit="false")
    for x in range(1, 8):
        for z in range(1, 8):
            t.put(x, TOP, z, METAL)
    t.put(4, TOP, 3, "minecraft:ladder", facing="north", **NOT_WET)      # hole for the ladder
    t.put(4, TOP, 4, METAL)
    for i in range(1, 8):
        for (x, z) in ((i, 1), (i, 7), (1, i), (7, i)):
            corner = x in (1, 7) and z in (1, 7)
            if corner:
                t.put(x, TOP + 1, z, "signal_light", lit="false")
            else:
                along_x = z in (1, 7)
                bars(t, x, TOP + 1, z, e=str(along_x).lower(), w=str(along_x).lower(), n=str(not along_x).lower(), s=str(not along_x).lower())
    chest(t, 6, TOP + 1, 5, "signal_tower", "west")
    # Mast with the top light.
    for y in range(TOP + 1, H - 1):
        bars(t, 4, y, 5)
    t.put(4, H - 1, 5, "signal_light", lit="false")
    lamp(t, 2, TOP + 1, 5, "sparking")
    if restricted:
        # A fenced yard round the base, hazard floor at the gate, orange lamps and a guard drone.
        for i in range(W):
            for (x, z) in ((i, 0), (i, D - 1), (0, i), (W - 1, i)):
                if z == 0 and 3 <= x <= 5:
                    t.put(x, 0, z, HAZARD)
                    continue
                t.put(x, 0, z, HAZARD if (x + z) % 2 == 0 else CON)
                along_x = z in (0, D - 1)
                bars(t, x, 1, z, e=str(along_x).lower(), w=str(along_x).lower(), n=str(not along_x).lower(), s=str(not along_x).lower())
        for x in (2, 6):
            t.put(x, 1, 0, CON)
            lamp(t, x, 2, 0, "sparking")
        t.entity("security_drone", 4.5, 4.0, 1.5, yaw=180.0, FromStructure=Byte(1))
    t.save("signal_tower_restricted" if restricted else "signal_tower_public")


# =============================================================================================== Utility Access
def utility_access():
    W, H, D = 9, 10, 13
    G = 5                       # ground level (the hatch)
    t = Template(W, H, D)
    # Underground shell: floor y 0, walls, ceiling y 4. Corridor x 3..5, z 2..8; control room x 1..7, z 9..11.
    def room(xa, xb, za, zb):
        for x in range(xa - 1, xb + 2):
            for z in range(za - 1, zb + 2):
                inside = xa <= x <= xb and za <= z <= zb
                t.put(x, 0, z, METAL if inside else CON)
                t.put(x, 4, z, CON)
                for y in range(1, 4):
                    t.put(x, y, z, "minecraft:air" if inside else CON)
    room(3, 5, 2, 8)
    room(1, 7, 9, 11)
    # Shaft from the hatch down to the corridor: x 4, z 2, walled up to the ground.
    for y in range(4, G):
        for x in range(3, 6):
            for z in range(1, 4):
                t.put(x, y, z, CON if (x, z) != (4, 2) else "minecraft:air")
    for y in range(1, G):
        t.put(4, y, 2, "minecraft:ladder", facing="south", **NOT_WET)
    # Hazard stripes along the corridor floor edges, lights in the ceiling.
    for z in range(3, 9):
        t.put(3, 0, z, HAZARD)
        t.put(5, 0, z, HAZARD)
    for z in (4, 7):
        t.put(4, 4, z, SEA)
    t.put(2, 4, 10, SEA)
    t.put(6, 4, 10, SEA)
    # Control room: two panels, a station, a shelf chest; a glass slit and a sealed door at the far end.
    panel(t, 1, 1, 11, "north", "sparking")
    panel(t, 7, 1, 11, "north", "working")
    station(t, 1, 1, 9, "east", charge=2)
    chest(t, 7, 1, 9, "utility_access", "west")
    t.put(3, 2, 12, GLASS)
    t.put(5, 2, 12, GLASS)
    t.put(4, 1, 12, "minecraft:iron_door", facing="north", half="lower", **DOOR_CLOSED)
    t.put(4, 2, 12, "minecraft:iron_door", facing="north", half="upper", **DOOR_CLOSED)
    t.put(4, 3, 12, HAZARD)
    # At ground level: a concrete pad with hazard edges round the hatch, under a small canopy.
    for x in range(2, 7):
        for z in range(0, 5):
            edge = x in (2, 6) or z in (0, 4)
            t.put(x, G, z, HAZARD if edge else CON)
    t.put(4, G, 2, "minecraft:waxed_weathered_copper_trapdoor", facing="north", half="top", open="false", powered="false", **NOT_WET)
    for (x, z) in ((2, 0), (6, 0), (2, 4), (6, 4)):
        bars(t, x, G + 1, z)
        bars(t, x, G + 2, z)
    for x in range(2, 7):
        for z in range(0, 5):
            t.put(x, G + 3, z, METAL)
    lamp(t, 4, G + 4, 2, "working")
    t.save("utility_access")


if __name__ == "__main__":
    for v in ("preserved", "overgrown", "guarded"):
        outpost(v)
    signal_tower(False)
    signal_tower(True)
    utility_access()
