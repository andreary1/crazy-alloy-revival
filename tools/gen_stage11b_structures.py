#!/usr/bin/env python3
"""Builds the 1.0.0 part 2 templates: the Scrap Caverns structures and the Abandoned Tech Company.

Revival designs from the project owner's descriptions (template y 0 = the floor block; front = north, z 0):
- Scrap Depot (17 x 9 x 15, cave): an organized dump near an access point. Concrete bays sorting the scrap by kind
  (plain, circuit, cable), a conveyor on a grating, the compactor's dump of Compacted Scrap, service lamps, a supply
  chest and a Scrap Compactor at work.
- Coolant Reservoir (15 x 8 x 13, cave): a glass-walled basin of coolant (contained) fed by copper pipes, with a
  primed Coolant Valve; opening it powers the lamps along the walkway (part of the structure comes back on). A small
  leak outside the basin. A maintenance chest (always a Coolant Bucket).
- Buried Section (13 x 7 x 11, cave): a stretch of the company swallowed by the caverns: a corridor with the emblem,
  a locked shutter, an office computer with a log, a chest and fallen scrap.
- Abandoned Tech Company (31 x 36 x 31): ground floor at template y 25 (surface). Garden in front (z 0-6), facade of
  light concrete and tech glass with the emblem, lobby with reception, benches, plants and an empty aquarium; offices
  (cubicles with computers, a meeting room whose screen shows the green-field project, a break area). Stairs down to
  the interface labs (floor y 18): benches, test chambers with Nexite on supports, glitched screens, drones; a lab
  Power Junction opens the shutter of the prototype room, where the damaged prototype lies and a ladder leads down to
  the server room (floor y 6): rows of racks, a drained coolant tank, a Power Junction and an unprimed Coolant
  Valve; with power and cooling the racks light up, guide lights trace the way and the cooling shutter opens the
  stairs to the Gateway room (floor y 0): the Gateway Computer under a 4 x 2 screen (glitched), Nexite supports and
  cables. A service corridor from the server room ends at a Service Exit that only opens from inside; behind it a
  ladder climbs to a hatch in the garden (the shortcut).
  The lab junction sits more than 10 blocks above the server level so it never powers the server circuit.
Run: python3 tools/gen_stage11b_structures.py   (requires nbtlib)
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
AIR = "minecraft:air"
SEA = "minecraft:sea_lantern"
BARS = "minecraft:iron_bars"
LADDER = lambda f: dict(facing=f, **NOT_WET)


def chest(t, x, y, z, loot, facing="north"):
    t.put(x, y, z, "minecraft:chest", nbt=container("chest", loot), facing=facing, type="single", **NOT_WET)


def barrel(t, x, y, z, loot, facing="up"):
    t.put(x, y, z, "minecraft:barrel", nbt=container("barrel", loot), facing=facing, open="false")


def lamp(t, x, y, z, condition="working"):
    t.put(x, y, z, "service_lamp", condition=condition, wear="true")


def bars(t, x, y, z, **s):
    t.put(x, y, z, BARS, north=s.get("n", "false"), south=s.get("s", "false"), east=s.get("e", "false"), west=s.get("w", "false"), **NOT_WET)


def air_box(t, x0, x1, y0, y1, z0, z1):
    t.fill(x0, x1, y0, y1, z0, z1, AIR)


def shell(t, x0, x1, y0, y1, z0, z1, wall=CON, floor=METAL, ceiling=CON, rnd=None, crack=0.0):
    """A closed room: floor at y0, ceiling at y1, walls round it, air inside."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for y in range(y0, y1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                if y == y0:
                    name = floor
                elif y == y1:
                    name = ceiling
                elif edge:
                    name = wall
                else:
                    name = AIR
                if name == CON and rnd is not None and rnd.random() < crack:
                    name = CRACKED
                t.put(x, y, z, name)


def screen_wall(t, x0, y_top, z0, along, facing, mode):
    """4 x 2 Display Screen; along = (dx, dz) from the viewer's left to right; parts 0-3 top row, 4-7 bottom."""
    dx, dz = along
    for col in range(4):
        for row in range(2):
            t.put(x0 + dx * col, y_top - row, z0 + dz * col, "display_screen", facing=facing, part=str(row * 4 + col), mode=mode)


def monitor(t, x, y, z, facing, lit):
    t.put(x, y, z, "discarded_monitor", facing=facing, lit=str(lit).lower())


def aquarium(t, x0, x1, y0, z0, z1, height=3):
    """An empty aquarium: glass walls, sand on the bottom, nothing inside (it has been drained)."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            for y in range(y0, y0 + height):
                t.put(x, y, z, "minecraft:glass" if edge else (("minecraft:sand" if y == y0 else AIR)))


def heap(rnd):
    return rnd.choice(["scrap_pile", "scrap_pile", "circuit_scrap", "cable_scrap"])


# =============================================================================================== Scrap Depot
def scrap_depot():
    rnd = random.Random(1201)
    W, H, D = 17, 9, 15
    t = Template(W, H, D)
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, METAL if (x + z) % 5 else RUSTY)
            for y in range(1, 7):
                t.put(x, y, z, AIR)
    # Sorting bays along the back (z 10-14): plain scrap, circuits, cables; concrete dividers, labels by colour.
    for i, kind in enumerate(("scrap_pile", "circuit_scrap", "cable_scrap")):
        x0 = 1 + i * 5
        for z in range(10, 15):
            t.put(x0, 1, z, CON); t.put(x0, 2, z, CON)
            t.put(x0 + 4, 1, z, CON); t.put(x0 + 4, 2, z, CON)
        for x in range(x0, x0 + 5):
            t.put(x, 1, 14, CON); t.put(x, 2, 14, CON)
        for x in range(x0 + 1, x0 + 4):
            for z in range(11, 14):
                h = 1 + (1 if z >= 12 else 0) + (1 if (x == x0 + 2 and z == 13) else 0)
                for y in range(1, h + 1):
                    t.put(x, y, z, kind)
        t.put(x0 + 2, 3, 14, {"scrap_pile": "minecraft:waxed_cut_copper", "circuit_scrap": "minecraft:lime_concrete",
                               "cable_scrap": "minecraft:black_concrete"}[kind])
    # Conveyor on a grating, from the front (sorting) to the bays; one stretch broken off.
    for z in range(2, 10):
        t.put(8, 1, z, "metal_grating")
        if z != 6:
            t.put(8, 2, z, "broken_conveyor", facing="south")
    t.put(8, 2, 6, "scrap_pile")
    for z in (2, 5, 9):
        t.put(7, 1, z, BARS, north="false", south="false", east="true", west="false", **NOT_WET)
    # The compactor's dump (front right) with a few pressed blocks; its work light.
    for (x, z, y) in ((13, 2, 1), (14, 2, 1), (13, 3, 1), (14, 3, 1), (14, 2, 2), (15, 4, 1)):
        t.put(x, y, z, "compacted_scrap")
    for x in range(12, 17):
        t.put(x, 0, 1, HAZARD)
        t.put(x, 0, 5, HAZARD)
    # Loose heaps and screens at the front (more chaotic away from the access).
    for (x, z) in ((2, 2), (3, 3), (2, 4), (4, 6), (11, 7), (12, 8)):
        t.put(x, 1, z, heap(rnd))
    monitor(t, 3, 2, 3, "east", True)
    monitor(t, 11, 1, 8, "west", False)
    t.put(5, 1, 7, "computer_carcass", facing="north")
    chest(t, 15, 1, 8, "scrap_depot", "west")
    # Lamps on posts and a cable bundle overhead.
    for (x, z) in ((0, 0), (16, 0), (0, 9), (16, 9)):
        for y in range(1, 4):
            bars(t, x, y, z)
        lamp(t, x, 4, z, "working" if (x + z) % 2 == 0 else "sparking")
    for x in range(W):
        t.put(x, 6, 7, "cable_bundle", axis="x")
    t.entity("scrap_compactor", 10.5, 1.0, 4.5, yaw=180.0)
    t.save("scrap_depot")


# =============================================================================================== Coolant Reservoir
def coolant_reservoir():
    W, H, D = 15, 8, 13
    t = Template(W, H, D)
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, CON if (x + z) % 4 else RUSTY)
            for y in range(1, 6):
                t.put(x, y, z, AIR)
    # Basin: metal bottom one below the floor, glass walls two high, coolant inside (x 3-11, z 4-9).
    for x in range(2, 13):
        for z in range(3, 11):
            edge = x in (2, 12) or z in (3, 10)
            if edge:
                t.put(x, 0, z, METAL)
                t.put(x, 1, z, GLASS)
            else:
                t.put(x, 0, z, "coolant")
                t.put(x, 1, z, "coolant")
    # Copper pipes from the ceiling into the basin; the valve on the walkway (it can open: coolant within reach).
    for y in range(2, 6):
        t.put(7, y, 6, "minecraft:waxed_oxidized_copper_grate", **NOT_WET)
    for x in range(7, 14):
        t.put(x, 5, 6, "minecraft:waxed_copper_block")
    t.put(13, 1, 6, "coolant_valve", facing="west", open="false", primed="false")
    # Lamps come on when it opens: one right above it, two at the ends of a line of dust along the wall.
    t.put(13, 2, 6, "minecraft:redstone_lamp", lit="false")
    t.put(14, 1, 6, "minecraft:redstone_wire", east="none", west="side", north="side", south="side", power="0")
    for z in (3, 4, 5, 7, 8, 9):
        t.put(14, 1, z, "minecraft:redstone_wire", east="none", west="none", north="side", south="side", power="0")
    t.put(14, 1, 2, "minecraft:redstone_lamp", lit="false")
    t.put(14, 1, 10, "minecraft:redstone_lamp", lit="false")
    # A small leak outside the basin: one source in a dip of the floor, rusted round it.
    t.put(1, 0, 11, "coolant")
    for (x, z) in ((0, 11), (2, 11), (1, 12), (1, 10)):
        t.put(x, 0, z, RUSTY)
    # Walkway grating along the front and a maintenance chest.
    for x in range(1, 14):
        t.put(x, 0, 1, "metal_grating")
    chest(t, 1, 1, 2, "coolant_reservoir", "east")
    t.put(1, 1, 3, "battery_module", facing="east", charge="depleted", warning="0")
    for (x, z) in ((0, 0), (14, 0), (0, 12), (14, 12)):
        for y in range(1, 4):
            bars(t, x, y, z)
        lamp(t, x, 4, z, "sparking" if x == 0 else "broken")
    t.save("coolant_reservoir")


# =============================================================================================== Buried Section
def buried_section():
    rnd = random.Random(1203)
    W, H, D = 13, 7, 11
    t = Template(W, H, D)
    shell(t, 0, 12, 0, 5, 2, 8, floor=METAL, rnd=rnd, crack=0.3)
    # Broken ends: the corridor is open where the caverns ate into it.
    for y in range(1, 5):
        for z in range(3, 8):
            t.put(0, y, z, AIR)
    for (y, z) in ((4, 3), (4, 4), (3, 3)):
        t.put(12, y, z, AIR)
    t.put(6, 3, 8, "company_logo", facing="north")
    t.put(6, 3, 2, GLASS); t.put(5, 3, 2, GLASS); t.put(7, 3, 2, GLASS)
    # A locked shutter (its circuit is gone) in the side wall.
    t.put(10, 1, 8, "security_shutter", open="false", cooling="false")
    t.put(10, 2, 8, "security_shutter", open="false", cooling="false")
    t.put(3, 1, 7, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    t.put(3, 2, 7, "office_computer", facing="north")
    t.put(2, 1, 7, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    chest(t, 4, 1, 7, "buried_section", "north")
    for (x, z) in ((1, 4), (2, 3), (1, 5), (8, 3), (11, 6)):
        t.put(x, 1, z, heap(rnd))
    t.put(1, 2, 4, "cable_scrap")
    for x in range(1, 12):
        if x % 3 == 0:
            t.put(x, 4, 5, "cable_bundle", axis="x")
    t.put(8, 4, 5, SEA)
    t.put(9, 1, 3, "power_junction", facing="south", online="false")
    t.save("buried_section")


# =============================================================================================== Abandoned Tech Company
G = 25          # ground floor slab
LAB = 18        # lab floor
SRV = 6         # server floor
GATE = 0        # gateway floor


def company():
    rnd = random.Random(1204)
    W, H, D = 31, 36, 31
    t = Template(W, H, D)

    # ---------------------------------------------------------------- garden (z 0-6)
    for x in range(W):
        for z in range(0, 7):
            t.put(x, G, z, "minecraft:grass_block", snowy="false")
            t.put(x, G - 1, z, "minecraft:dirt")
            for y in range(G + 1, G + 6):
                t.put(x, y, z, AIR)
    for z in range(0, 7):
        for x in (14, 15, 16):
            t.put(x, G, z, CON)
    for (x, z) in ((3, 2), (7, 4), (23, 2), (27, 4), (10, 1), (20, 1)):
        t.put(x, G + 1, z, "minecraft:flowering_azalea")
    for (x, z) in ((5, 1), (6, 3), (9, 5), (21, 5), (24, 3), (25, 1), (11, 3), (19, 3)):
        t.put(x, G + 1, z, rnd.choice(["signal_flower", "minecraft:azure_bluet", "minecraft:oxeye_daisy", "minecraft:short_grass"]))
    for x in (12, 18):
        for z in (1, 3, 5):
            t.put(x, G + 1, z, "planter_box", watered="false")
            t.put(x, G + 2, z, "signal_flower")
    for (x, z) in ((13, 0), (17, 0)):
        for y in range(G + 1, G + 4):
            bars(t, x, y, z)
        lamp(t, x, G + 4, z)
    # The service hatch (end of the shortcut) at the side of the garden.
    for (x, z) in ((26, 2), (28, 2), (26, 4), (28, 4), (27, 2), (27, 4), (26, 3), (28, 3)):
        t.put(x, G, z, HAZARD)
    t.put(27, G, 3, "minecraft:waxed_weathered_copper_trapdoor", facing="north", half="top", open="false", powered="false", **NOT_WET)

    # ---------------------------------------------------------------- ground floor building (x 1-29, z 7-29)
    shell(t, 1, 29, G, G + 6, 7, 29, floor="minecraft:smooth_quartz", ceiling=CON)
    # Big windows in every outer wall; light columns between them.
    for y in range(G + 2, G + 5):
        for x in range(2, 29):
            if x % 4:
                t.put(x, y, 7, GLASS)
                t.put(x, y, 29, GLASS)
        for z in range(8, 29):
            if z % 4:
                t.put(1, y, z, GLASS)
                t.put(29, y, z, GLASS)
    for x in (14, 15, 16):
        for y in range(G + 1, G + 4):
            t.put(x, y, 7, AIR)                 # entrance
    t.put(15, G + 5, 7, "company_logo", facing="north")
    for x in range(2, 29, 4):
        t.put(x, G + 6, 18, SEA)
        t.put(x, G + 6, 11, SEA)
        t.put(x, G + 6, 25, SEA)
    # Roof: a parapet, an antenna, skylights.
    for x in range(1, 30):
        t.put(x, G + 7, 7, CON); t.put(x, G + 7, 29, CON)
    for z in range(7, 30):
        t.put(1, G + 7, z, CON); t.put(29, G + 7, z, CON)
    for y in range(G + 7, G + 11):
        bars(t, 25, y, 25)
    t.put(25, G + 10, 25, "signal_light", lit="false")
    for x in range(6, 12):
        t.put(x, G + 6, 20, GLASS)

    # Lobby (z 8-14): reception, benches, plants, an empty aquarium, a maintenance panel.
    for x in range(12, 19):
        t.put(x, G + 1, 11, "minecraft:smooth_quartz")
    t.put(15, G + 2, 11, "office_computer", facing="north")
    t.put(13, G + 2, 11, "minecraft:potted_azalea_bush")
    for x in range(3, 8):
        t.put(x, G + 1, 8, "minecraft:birch_stairs", facing="north", **STAIR)
    for (x, z) in ((3, 13), (8, 13), (21, 13), (27, 13)):
        t.put(x, G + 1, z, "planter_box", watered="false")
        t.put(x, G + 2, z, "minecraft:fern")
    aquarium(t, 22, 26, G + 1, 9, 11)
    t.put(28, G + 2, 12, "maintenance_panel", facing="west", condition="sparking", wear="true")
    t.entity("maintenance_robot", 25.5, G + 1.0, 12.5, yaw=90.0)
    # Partition between lobby and offices (z 15), with a wide doorway.
    for x in range(2, 29):
        for y in range(G + 1, G + 6):
            if x in (13, 14, 15, 16, 17) and y <= G + 3:
                continue
            t.put(x, y, 15, CON if (y == G + 1 or y == G + 5 or x % 5 == 0) else "minecraft:white_stained_glass")

    # Offices, left (x 2-12): cubicles with desks and computers; an office chest.
    for row_z in (17, 21, 25):
        for x in range(2, 13):
            if x % 4 == 1:
                for y in (G + 1, G + 2):
                    t.put(x, y, row_z, "minecraft:white_concrete")
                    t.put(x, y, row_z + 1, "minecraft:white_concrete")
            else:
                t.put(x, G + 1, row_z, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
                t.put(x, G + 1, row_z + 2, "minecraft:birch_stairs", facing="south", **STAIR)
        for x in (3, 7, 11):
            t.put(x, G + 2, row_z, "office_computer", facing="south")
        t.put(4, G + 2, row_z, "minecraft:potted_fern")
    barrel(t, 2, G + 1, 28, "company_office")
    t.entity("maintenance_robot", 8.5, G + 1.0, 23.5, yaw=0.0)
    # Corridor walls (x 13 and x 17) between the wings.
    for z in range(16, 29):
        for y in range(G + 1, G + 6):
            if z in (18, 28) and y <= G + 3:
                continue
            t.put(13, y, z, CON if y in (G + 1, G + 5) else "minecraft:white_stained_glass")
            t.put(17, y, z, CON if y in (G + 1, G + 5) else "minecraft:white_stained_glass")
    # Right: meeting room (z 16-21) with the project on the screen; break area (z 23-28).
    for x in range(18, 29):
        for y in range(G + 1, G + 6):
            t.put(x, y, 22, CON if y in (G + 1, G + 5) else "minecraft:white_stained_glass")
    for x in (20, 21):
        for y in range(G + 1, G + 4):
            t.put(x, y, 22, AIR)
    for x in range(20, 26):
        t.put(x, G + 1, 19, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
        t.put(x, G + 1, 18, "minecraft:birch_stairs", facing="south", **STAIR)
        t.put(x, G + 1, 20, "minecraft:birch_stairs", facing="north", **STAIR)
    screen_wall(t, 28, G + 3, 17, (0, 1), "west", "aero")
    chest(t, 18, G + 1, 16, "company_office", "south")
    for (x, z) in ((19, 27), (23, 27), (27, 27)):
        t.put(x, G + 1, z, "planter_box", watered="false")
        t.put(x, G + 2, z, rnd.choice(["minecraft:fern", "signal_flower", "wired_sapling"]))
    for x in range(20, 24):
        t.put(x, G + 1, 24, "minecraft:birch_stairs", facing="north", **STAIR)
    aquarium(t, 25, 27, G + 1, 24, 26, height=2)
    t.put(18, G + 1, 28, "minecraft:cauldron")
    t.put(28, G + 2, 26, "maintenance_panel", facing="west", condition="working", wear="true")
    t.entity("gardener_robot", 23.5, G + 1.0, 26.5, yaw=90.0)
    # Stairwell (corridor x 14-16, z 20-26) down to the labs, with a railing.
    for k in range(1, 8):
        z = 19 + k
        y = G + 1 - k
        for x in (14, 15, 16):
            t.put(x, y, z, "minecraft:smooth_quartz_stairs", facing="north", **STAIR)
            for yy in range(y + 1, G + 5):
                t.put(x, yy, z, AIR)
    for x in (14, 15, 16):
        t.put(x, G, 27, CON)  # landing edge on the ground floor stays solid

    # ---------------------------------------------------------------- interface labs (floor y 18, ceiling = ground slab)
    shell(t, 1, 29, LAB, G, 7, 29, wall=CON, floor=METAL, ceiling="minecraft:smooth_quartz", rnd=rnd, crack=0.1)
    # The shell rewrote the ground floor slab: put the stairs back.
    for k in range(1, 8):
        z = 19 + k
        y = G + 1 - k
        for x in (14, 15, 16):
            t.put(x, y, z, "minecraft:smooth_quartz_stairs", facing="north", **STAIR)
            for yy in range(y + 1, G + 1):
                t.put(x, yy, z, AIR)
            if y - 1 > LAB:
                t.put(x, y - 1, z, CON)
    for x in range(2, 29, 5):
        for z in (10, 16):
            t.put(x, G, z, SEA) if rnd.random() < 0.6 else None
    # Benches with instruments; test chambers with Nexite on supports; observation glass.
    for x in range(3, 12):
        t.put(x, LAB + 1, 9, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    monitor(t, 4, LAB + 2, 9, "south", True)
    monitor(t, 9, LAB + 2, 9, "south", False)
    t.put(6, LAB + 2, 9, "minecraft:brewing_stand", has_bottle_0="false", has_bottle_1="false", has_bottle_2="false")
    t.put(7, LAB + 2, 9, "nexite_block")
    chest(t, 11, LAB + 1, 10, "company_lab", "west")
    for cx in (17, 23):
        for x in range(cx - 1, cx + 2):
            for z in range(9, 12):
                for y in range(LAB + 1, LAB + 4):
                    edge = x in (cx - 1, cx + 1) or z in (9, 11)
                    t.put(x, y, z, "minecraft:light_blue_stained_glass" if edge else AIR)
        t.put(cx, LAB + 1, 10, "minecraft:polished_deepslate_wall", up="true", east="none", west="none", north="none", south="none", **NOT_WET)
        t.put(cx, LAB + 2, 10, "nexite_block" if cx == 17 else "deepslate_nexite_ore")
        t.put(cx, LAB + 4, 10, "minecraft:lightning_rod", facing="down", powered="false", **NOT_WET)
    for x in range(3, 28):
        t.put(x, LAB + 2, 14, "minecraft:light_gray_stained_glass_pane", north="false", south="false", east="true", west="true", **NOT_WET)
        t.put(x, LAB + 1, 14, CON)
    for x in (14, 15, 16):
        t.put(x, LAB + 1, 14, AIR); t.put(x, LAB + 2, 14, AIR)
    screen_wall(t, 2, LAB + 4, 18, (0, -1), "east", "glitch")
    for x in range(3, 9):
        t.put(x, LAB + 1, 20, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    t.put(5, LAB + 2, 20, "component_processor", facing="south", status="dry")
    t.put(7, LAB + 2, 20, "computer_carcass", facing="south")
    t.put(3, LAB + 1, 22, "circuit_scrap")
    t.entity("security_drone", 15.5, LAB + 3.0, 11.5, yaw=180.0, FromStructure=Byte(1))
    t.entity("security_drone", 8.5, LAB + 3.0, 17.5, yaw=90.0, FromStructure=Byte(1))
    # Prototype room (x 20-28, z 23-28) behind a shutter; the lab's own junction opens it.
    for z in range(23, 29):
        for y in range(LAB + 1, G):
            t.put(19, y, z, CON)
    for x in range(20, 29):
        for y in range(LAB + 1, G):
            t.put(x, y, 22, CON)
    t.put(19, LAB + 1, 25, "security_shutter", open="false", cooling="false")
    t.put(19, LAB + 2, 25, "security_shutter", open="false", cooling="false")
    t.put(17, LAB + 2, 28, "power_junction", facing="north", online="false")
    t.put(22, LAB + 1, 27, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    t.put(23, LAB + 1, 27, "minecraft:smooth_quartz_slab", type="top", **NOT_WET)
    chest(t, 22, LAB + 2, 27, "company_prototype", "north")
    t.put(23, LAB + 2, 27, "discarded_monitor", facing="north", lit="true")
    t.put(21, LAB + 1, 24, "battery_module", facing="east", charge="depleted", warning="0")
    t.put(25, G, 25, SEA)
    # The ladder down to the server room (x 27, z 27).
    for y in range(SRV + 1, LAB + 1):
        t.put(27, y, 27, "minecraft:ladder", **LADDER("north"))
        t.put(27, y, 28, CON)
        for (x, z) in ((26, 27), (28, 27), (26, 26), (27, 26), (28, 26), (26, 28), (28, 28)):
            if SRV + 6 <= y <= LAB:
                if (x, z) != (27, 26):
                    t.put(x, y, z, CON)
        if SRV + 6 <= y < LAB:
            t.put(27, y, 26, CON)
    t.put(27, LAB + 1, 27, "minecraft:ladder", **LADDER("north"))
    t.put(27, LAB + 1, 28, CON)
    t.put(27, LAB, 27, "minecraft:ladder", **LADDER("north"))

    # ---------------------------------------------------------------- server room (floor y 6, ceiling y 12)
    # The Gateway room's shell first: the server floor is laid over its ceiling.
    shell(t, 1, 21, GATE, SRV, 1, 16, wall=CON, floor=METAL, ceiling=CON)
    shell(t, 1, 29, SRV, SRV + 6, 7, 29, wall=CON, floor=METAL, ceiling=CON, rnd=rnd, crack=0.05)
    for y in range(SRV + 1, SRV + 6):
        t.put(27, y, 27, "minecraft:ladder", **LADDER("north"))
        t.put(27, y, 28, CON)
    t.put(27, SRV + 6, 27, "minecraft:ladder", **LADDER("north"))
    # Racks in rows (dark until power and cooling are back).
    for z in (10, 13, 16, 19):
        for x in list(range(6, 13)) + list(range(16, 24)):
            f = "north" if z in (10, 16) else "south"
            t.put(x, SRV + 1, z, "server_rack", facing=f, active="false")
            t.put(x, SRV + 2, z, "server_rack", facing=f, active="false")
        t.put(14, SRV + 5, z, SEA)
    # The drained coolant tank (glass, empty) and the unprimed valve on its pipe.
    for x in range(6, 10):
        for z in range(24, 28):
            for y in range(SRV + 1, SRV + 4):
                edge = x in (6, 9) or z in (24, 27)
                t.put(x, y, z, GLASS if edge else AIR)
    for y in range(SRV + 1, SRV + 6):
        t.put(10, y, 23, "minecraft:waxed_copper_block")
    t.put(10, SRV + 2, 22, "coolant_valve", facing="north", open="false", primed="false")
    for x in range(10, 18):
        t.put(x, SRV + 5, 23, "minecraft:waxed_oxidized_copper_grate", **NOT_WET)
    # The server junction on a column in the middle.
    for y in range(SRV + 1, SRV + 6):
        t.put(17, y, 22, CON)
    t.put(17, SRV + 2, 21, "power_junction", facing="north", online="false")
    chest(t, 12, SRV + 1, 27, "company_server", "north")
    t.entity("security_drone", 14.5, SRV + 3.0, 14.5, yaw=0.0, FromStructure=Byte(1))
    t.entity("security_drone", 20.5, SRV + 3.0, 25.5, yaw=270.0, FromStructure=Byte(1))
    # Guide lights in the floor: from the junction to the cooling shutter.
    for x in range(5, 17):
        t.put(x, SRV, 21, "guide_light", lit="false")
    for z in range(15, 21):
        t.put(5, SRV, z, "guide_light", lit="false")
    # Stairwell to the Gateway room (x 2-3, z 8-14) behind a cooling shutter in the wall at x 4.
    for z in range(8, 16):
        for y in range(SRV + 1, SRV + 6):
            t.put(4, y, z, CON)
    for x in (2, 3, 4):
        for y in range(SRV + 1, SRV + 6):
            t.put(x, y, 15, CON)
    t.put(4, SRV + 1, 14, "security_shutter", open="false", cooling="true")
    t.put(4, SRV + 2, 14, "security_shutter", open="false", cooling="true")
    # Service corridor (x 26-28, z 3-6) behind the Service Exit (opens only from the server side).
    for x in range(25, 30):
        for z in range(2, 8):
            for y in range(SRV, SRV + 7):
                edge = x in (25, 29) or z in (2, 7) or y in (SRV, SRV + 6)
                t.put(x, y, z, (METAL if y == SRV else CON) if edge else AIR)
    t.put(27, SRV + 1, 7, "service_exit", facing="south", open="false")
    t.put(27, SRV + 2, 7, "service_exit", facing="south", open="false")
    t.put(26, SRV + 1, 7, CON); t.put(28, SRV + 1, 7, CON)
    t.put(26, SRV + 4, 4, SEA)
    # Ladder shaft from the corridor up to the garden hatch (x 27, z 3).
    for y in range(SRV + 1, G):
        t.put(27, y, 3, "minecraft:ladder", **LADDER("south"))
        t.put(27, y, 2, CON)
        if y >= SRV + 6:
            for (x, z) in ((26, 3), (28, 3), (26, 4), (27, 4), (28, 4), (26, 2), (28, 2)):
                if y < G:
                    t.put(x, y, z, CON)
    t.put(27, SRV + 6, 3, "minecraft:ladder", **LADDER("south"))

    # ---------------------------------------------------------------- gateway room (floor y 0, ceiling y 6)
    # The stairs down from the server room, through its floor.
    for k in range(1, 7):
        z = 15 - k
        y = SRV + 1 - k
        for x in (2, 3):
            t.put(x, y, z, "minecraft:smooth_quartz_stairs", facing="south", **STAIR)
            for yy in range(y + 1, SRV + 6):
                t.put(x, yy, z, AIR)
            if y - 1 > GATE:
                t.put(x, y - 1, z, CON)
    for x in (2, 3):
        t.put(x, SRV + 1, 15, CON)
        t.put(x, SRV, 15, CON)
    for z in range(8, 15):
        bars(t, 4, GATE + 1, z, n="true", s="true") if z > 9 else None
    # The Gateway Computer under its 4 x 2 screen (limited, glitched picture), Nexite supports, cables.
    t.put(15, GATE + 1, 2, "gateway_computer", facing="south", stage="limited")
    screen_wall(t, 13, GATE + 4, 1, (1, 0), "south", "glitch")
    for y in range(GATE + 1, GATE + 6):
        t.put(12, y, 1, "nexite_block" if y in (2, 4) else "minecraft:smooth_quartz")
        t.put(17, y, 1, "nexite_block" if y in (2, 4) else "minecraft:smooth_quartz")
    for x in (12, 17):
        t.put(x, GATE + 1, 2, "minecraft:polished_deepslate_wall", up="true", east="none", west="none", north="none", south="none", **NOT_WET)
        t.put(x, GATE + 2, 2, "nexite_block")
    for z in range(3, 15):
        t.put(15, GATE, z, "cable_bundle", axis="z")
    for x in range(5, 21):
        t.put(x, GATE + 5, 8, "cable_bundle", axis="x")
    for (x, z) in ((6, 4), (19, 4), (6, 13), (19, 13)):
        t.put(x, GATE + 5, z, SEA)
    for (x, z) in ((7, 12), (8, 12), (18, 12)):
        t.put(x, GATE + 1, z, heap(rnd))
    t.save("abandoned_company")


if __name__ == "__main__":
    scrap_depot()
    coolant_reservoir()
    buried_section()
    company()
