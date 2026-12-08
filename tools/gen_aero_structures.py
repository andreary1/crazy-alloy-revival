#!/usr/bin/env python3
"""Builds the 1.0.0 Aero Gardens templates (data/crazyalloy_revival/structure/*.nbt).

Revival designs from the project owner's descriptions:
- Arrival Plaza (25 x 13 x 33), placed by code where a traveller first arrives (AeroGardens.placePlaza). Template
  y 2 is the ground: the floor replaces the top of the ground and the pond is two blocks deep below it. White and
  cyan tiles round a small fountain, four planters with white-trunked trees and Pale Blooms, benches, lamp posts,
  a glass pavilion over the Return Terminal (south end, facing north, with its field already open in front of it),
  a pond to the north for the dolphins and an inlaid path leading north out of the plaza. The traveller arrives at
  (12, 3, 27) facing north: the fountain ahead, the pond beyond it, and the Aquarium Tower (placed by code 46 blocks
  north) and a suspended waterway (to the north-west) in view.
- Aquarium Tower (19 x 23 x 19), two versions: a glass and white-metal tower with a ground floor (lobby, a closed
  aquarium with fish, the Tower Control Panel), a garden floor, an aquarium gallery and an open top terrace with a
  rest fountain, a canopy and a chest. One Transit Pad per floor, stacked over openings in the floors (each upper
  pad sits over an open hole so the bubble's path is clear). "restorable": the ground pad is caged by closed Light
  Barriers and the panel is offline (a Circuit Board brings it online and opens them); "functional": barriers open,
  panel online.
- Glass Gardens, three versions, each with a working-looking dome, decorative plants and Bubble Bloom beds on
  farmland, a dry trough showing the interrupted flow, a chest and an Irrigation Unit that needs restoring:
  "small" (9 x 7 x 9, dry reservoir), "tall" (11 x 11 x 11, missing part, a tree inside and a Digital Assistant),
  "elevated" (11 x 16 x 11, a dome on a platform 6 blocks up, a Transit Pad at the foot and one inside, dry).
Front = north (z 0) in template space. Run: python3 tools/gen_aero_structures.py   (requires nbtlib)
"""
import math
from nbtlib import Byte, String, Int, Compound, List
from gen_stage4_structures import Template, container, STAIR, NOT_WET, LEAVES

TILE = "aero_tile"
INLAY = "aero_tile_inlay"
METAL = "aero_metal"
GLASS = "aero_glass"
LAMP = "aero_lamp"
BLAMP = "bubble_lamp"
LOG = "aero_log"
AL = "aero_leaves"
WATER = "minecraft:water"
GRASS = "minecraft:grass_block"
FARM = "minecraft:farmland"
BENCH = "minecraft:quartz_stairs"


def chest(t, x, y, z, loot, facing="north"):
    t.put(x, y, z, "minecraft:chest", nbt=container("chest", loot), facing=facing, type="single", **NOT_WET)


def tree(t, x, y, z, height=3):
    for h in range(height):
        t.put(x, y + h, z, LOG, axis="y")
    top = y + height
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            for dy in range(-1, 2):
                if abs(dx) + abs(dz) + abs(dy) <= 3 and not (dx == 0 and dz == 0 and dy < 1) and (abs(dx) < 2 or abs(dz) < 2):
                    if t.get(x + dx, top + dy, z + dz) is None:
                        t.put(x + dx, top + dy, z + dz, AL, **LEAVES)
    t.put(x, top, z, LOG, axis="y")


def lamp_post(t, x, y, z):
    t.put(x, y, z, METAL)
    t.put(x, y + 1, z, METAL)
    t.put(x, y + 2, z, LAMP)


# =============================================================================================== Arrival Plaza
def arrival_plaza():
    W, H, D = 25, 13, 33
    t = Template(W, H, D)
    F = 2  # floor level (the ground)
    # Foundation and floor everywhere (the code clears the footprint above template y 0 before placing).
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, "minecraft:dirt")
            t.put(x, 1, z, "minecraft:dirt")
            edge = x in (0, W - 1) or z == D - 1
            t.put(x, F, z, INLAY if edge else TILE)
    # Path north out of the plaza (to the lake and the tower), inlaid down the middle.
    for z in range(0, 18):
        t.put(11, F, z, INLAY); t.put(13, F, z, INLAY)
    # --- Pond (dolphin spot), north-west of the path: two deep, sandy bottom, broadleaves on the banks -----------
    for x in range(2, 10):
        for z in range(2, 10):
            if ((x - 5.5) / 4.2) ** 2 + ((z - 5.5) / 4.2) ** 2 <= 1.0:
                t.put(x, 0, z, "minecraft:smooth_sandstone")
                t.put(x, 1, z, WATER, level="0")
                t.put(x, F, z, WATER, level="0")
    for (x, z) in ((1, 4), (1, 7), (4, 1), (8, 1), (10, 4), (10, 7), (3, 10), (8, 10)):
        t.put(x, F, z, GRASS); t.put(x, F + 1, z, "broadleaf")
    # A small grass bank with flowers east of the path.
    for x in range(15, 23):
        for z in range(2, 9):
            t.put(x, F, z, GRASS)
            if (x * 3 + z) % 4 == 0:
                t.put(x, F + 1, z, "pale_bloom")
            elif (x + z) % 5 == 0:
                t.put(x, F + 1, z, "minecraft:short_grass")
    tree(t, 19, F + 1, 5, 4)

    # --- Fountain in the middle -------------------------------------------------------------------------------
    cx, cz = 12, 20
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            if max(abs(x - cx), abs(z - cz)) == 2:
                t.put(x, F + 1, z, INLAY)                      # rim
            else:
                t.put(x, 1, z, TILE)
                t.put(x, F, z, WATER, level="0")               # basin
    for y in range(F, F + 3):
        t.put(cx, y, cz, GLASS)                                # glass column...
    t.put(cx, F + 3, cz, BLAMP)
    t.put(cx, F + 4, cz, WATER, level="0")                     # ...spilling water from the top into the basin
    # Benches round the fountain, facing it.
    for x in (cx - 1, cx, cx + 1):
        t.put(x, F + 1, cz - 4, BENCH, facing="north", **STAIR)
        t.put(x, F + 1, cz + 4, BENCH, facing="south", **STAIR)
    for z in (cz - 1, cz, cz + 1):
        t.put(cx - 4, F + 1, z, BENCH, facing="west", **STAIR)
        t.put(cx + 4, F + 1, z, BENCH, facing="east", **STAIR)
    # Four planters with white-trunked trees and Pale Blooms.
    for (px, pz) in ((5, 15), (19, 15), (5, 25), (19, 25)):
        for x in range(px - 1, px + 2):
            for z in range(pz - 1, pz + 2):
                t.put(x, F, z, GRASS)
                t.put(x, F + 1, z, "pale_bloom" if (x + z) % 2 else "minecraft:short_grass")
        for x in range(px - 2, px + 3):
            for z in range(pz - 2, pz + 3):
                if max(abs(x - px), abs(z - pz)) == 2:
                    t.put(x, F, z, INLAY)
        t.put(px, F + 1, pz, LOG, axis="y")
        tree(t, px, F + 1, pz, 3)
    for (x, z) in ((9, 12), (15, 12), (2, 20), (22, 20), (5, 29), (19, 29)):
        lamp_post(t, x, F + 1, z)

    # --- Pavilion over the Return Terminal (south end) ---------------------------------------------------------
    tx, ty, tz = 12, F + 1, 31
    for (x, z) in ((8, 27), (16, 27), (8, 31), (16, 31)):
        for y in range(F + 1, F + 6):
            t.put(x, y, z, METAL)
    for x in range(8, 17):
        for z in range(27, 32):
            t.put(x, F + 6, z, GLASS if 8 < x < 16 and 27 < z < 31 else METAL)
    for x in range(9, 16):
        if x not in (11, 12, 13):
            t.put(x, F + 1, 31, GLASS); t.put(x, F + 2, 31, GLASS)
    # The terminal sits in a white frame, like the Gateway Computer in Techville, its field open in front.
    t.put(tx, ty, tz, "return_terminal", facing="north")
    for y in (ty, ty + 1, ty + 2):
        t.put(tx - 1, y, tz, METAL); t.put(tx + 1, y, tz, METAL)
    t.put(tx, ty + 1, tz, LAMP)
    t.put(tx, ty + 2, tz, METAL)
    t.put(tx, ty, tz - 1, "data_gateway"); t.put(tx, ty + 1, tz - 1, "data_gateway")
    t.put(tx, F + 5, 29, BLAMP)
    t.save("arrival_plaza")


# =============================================================================================== Aquarium Tower
def aquarium_tower(restorable):
    W, H, D = 19, 23, 19
    t = Template(W, H, D)
    x0, x1, z0, z1 = 4, 14, 4, 14
    floors = (0, 6, 12, 18)
    PAD = (12, 12)
    # Base plate with an inlaid border and four corner planters.
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, INLAY if x in (0, W - 1) or z in (0, D - 1) else TILE)
    for (px, pz) in ((2, 2), (16, 2), (2, 16), (16, 16)):
        t.put(px, 0, pz, GRASS)
        t.put(px, 1, pz, AL, **LEAVES)
    for x in range(8, 11):
        for z in range(0, 4):
            t.put(x, 0, z, INLAY)                              # entrance path
    # Shell: corner pillars, glass walls, a metal band at every floor.
    for y in range(1, floors[-1] + 1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if x in (x0, x1) or z in (z0, z1):
                    corner = x in (x0, x1) and z in (z0, z1)
                    t.put(x, y, z, METAL if corner or y in floors else GLASS)
    for f in floors[1:]:
        for x in range(x0 + 1, x1):
            for z in range(z0 + 1, z1):
                t.put(x, f, z, TILE)
        t.put(PAD[0], f, PAD[1], "minecraft:air")              # opening under each upper pad (the bubble's path)
    # Entrance (north), three wide and three high.
    for x in range(8, 11):
        for y in range(1, 4):
            t.put(x, y, z0, "minecraft:air")
    t.put(9, 4, z0, LAMP)
    # Ceiling lamps on every floor.
    for f in floors[1:]:
        for (x, z) in ((7, 7), (11, 7), (7, 11)):
            t.put(x, f, z, LAMP)

    # --- Ground floor: lobby, closed aquarium with fish, control panel, the caged ground pad -------------------
    def tank(ax, az, y0, y1, fish):
        for x in range(ax - 2, ax + 3):
            for z in range(az - 2, az + 3):
                for y in range(y0, y1 + 1):
                    edge = max(abs(x - ax), abs(z - az)) == 2
                    if y == y1 or edge:
                        t.put(x, y, z, GLASS)
                    else:
                        t.put(x, y, z, WATER, level="0")
                if max(abs(x - ax), abs(z - az)) < 2:
                    t.put(x, y0 - 1, z, "minecraft:smooth_sandstone")
        for i in range(fish):
            t.entity("aero_fish", ax - 0.5 + (i % 2), y0 + 1.2 + (i // 2) * 0.6, az - 0.3 + (i % 3) * 0.4, yaw=90.0 * i,
                     Variant=Int(i % 4))
    tank(8, 9, 1, 5, 4)
    t.put(PAD[0], 1, PAD[1], "transit_pad", mode="up")
    t.put(12, 1, 6, "tower_control_panel", facing="north", online="false" if restorable else "true")
    t.put(13, 1, 6, METAL)
    if restorable:
        for x in range(PAD[0] - 1, PAD[0] + 2):
            for z in range(PAD[1] - 1, PAD[1] + 2):
                for y in (1, 2, 3):
                    if (x, z) != PAD or y == 3:
                        t.put(x, y, z, "aero_barrier", open="false")
    else:
        for x in range(PAD[0] - 1, PAD[0] + 2):
            for z in range(PAD[1] - 1, PAD[1] + 2):
                if (x, z) != PAD:
                    t.put(x, 1, z, "aero_barrier", open="true")
    for (x, z) in ((5, 5), (13, 5)):
        t.put(x, 1, z, BLAMP)
    for x in (5, 6):
        t.put(x, 1, 13, BENCH, facing="west", **STAIR)

    # --- Floor 1: the garden ---------------------------------------------------------------------------------------
    f = floors[1]
    for x in range(5, 11):
        for z in range(5, 11):
            t.put(x, f, z, GRASS)
            if (x, z) not in ((7, 7), (8, 8)):
                t.put(x, f + 1, z, "pale_bloom" if (x + z) % 3 == 0 else ("broadleaf" if (x * z) % 5 == 0 else "minecraft:short_grass"))
    for z in range(5, 11):
        t.put(11, f, z, WATER, level="0")                     # a little channel along the beds
        t.put(11, f - 1, z, TILE)                             # (its bed hangs under the slab, in the lobby's ceiling)
    tree(t, 7, f + 1, 7, 2)
    t.put(PAD[0], f + 1, PAD[1], "transit_pad", mode="up")

    # --- Floor 2: the aquarium gallery -------------------------------------------------------------------------
    f = floors[2]
    tank(8, 8, f + 1, f + 5, 6)
    for (x, z) in ((5, 12), (11, 5), (13, 9)):
        t.put(x, f + 1, z, BLAMP)
    t.put(PAD[0], f + 1, PAD[1], "transit_pad", mode="up")

    # --- Top terrace: rest fountain, canopy, chest, the pad down -----------------------------------------------
    f = floors[3]
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                t.put(x, f + 1, z, GLASS)                     # railing
    for x in range(6, 10):
        for z in range(6, 10):
            t.put(x, f - 1, z, GLASS)                         # the pool's glass floor is the gallery's skylight
            t.put(x, f, z, WATER, level="0")
    for x in range(5, 11):
        for z in range(5, 11):
            if max(abs(x - 7.5), abs(z - 7.5)) == 2.5:
                t.put(x, f, z, INLAY)
    t.put(PAD[0], f + 1, PAD[1], "transit_pad", mode="down")
    chest(t, 13, f + 1, 6, "aquarium_tower", facing="west")
    for (x, z) in ((10, 10), (13, 10), (10, 13), (13, 13)):
        for y in range(f + 1, f + 4):
            t.put(x, y, z, METAL)
    for x in range(10, 14):
        for z in range(10, 14):
            t.put(x, f + 4, z, GLASS if 10 < x < 13 and 10 < z < 13 else METAL)
    t.put(6, f + 1, 12, BLAMP)
    t.save("aquarium_tower_restorable" if restorable else "aquarium_tower_functional")


# =============================================================================================== Glass Gardens
def dome(t, cx, cz, base, r, height, door=True):
    """A glass dome of radius r (an ellipsoid height tall) with a metal ring at its foot; door on the north side."""
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            for y in range(base, base + height + 1):
                d = ((x - cx) / (r + 0.4)) ** 2 + ((z - cz) / (r + 0.4)) ** 2 + ((y - base) / (height + 0.4)) ** 2
                d_in = ((x - cx) / (r - 0.6)) ** 2 + ((z - cz) / (r - 0.6)) ** 2 + ((y - base) / (height - 0.6)) ** 2
                if d <= 1.0 and d_in > 1.0:
                    t.put(x, y, z, METAL if y == base else GLASS)
    if door:
        for y in (base, base + 1):
            t.put(cx, y, cz - r, "minecraft:air")
            if t.get(cx, y, cz - r + 1) in (f"crazyalloy_revival:{GLASS}", f"crazyalloy_revival:{METAL}"):
                t.put(cx, y, cz - r + 1, "minecraft:air")


def garden_floor(t, cx, cz, r, y):
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            if (x - cx) ** 2 + (z - cz) ** 2 <= (r + 0.4) ** 2:
                t.put(x, y, z, TILE)


def bed(t, x0, x1, z0, z1, y, ages=(0, 1)):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            t.put(x, y, z, FARM, moisture="0")
            t.put(x, y + 1, z, "bubble_bloom_crop", age=str(ages[(x + z) % len(ages)]))


def dry_trough(t, xs, zs, y):
    """An empty tiled channel from the unit toward the beds: the flow that stopped."""
    for x in xs:
        for z in zs:
            t.put(x, y, z, INLAY)


def glass_garden_small():
    t = Template(9, 7, 9)
    garden_floor(t, 4, 4, 4, 0)
    dome(t, 4, 4, 1, 4, 5)
    bed(t, 2, 3, 5, 6, 0)
    bed(t, 5, 6, 5, 6, 0, ages=(1, 0))
    # Irrigation unit at the back, a dry trough leading to the beds.
    t.put(4, 1, 7, "irrigation_unit", condition="dry")
    for z in (5, 6):
        t.put(4, 0, z, INLAY)
    for (x, z) in ((2, 3), (6, 3)):
        t.put(x, 0, z, GRASS)
        t.put(x, 1, z, "pale_bloom")
    t.put(2, 1, 2, "broadleaf"); t.put(2, 0, 2, GRASS)
    chest(t, 6, 1, 2, "glass_garden", facing="west")
    t.put(4, 5, 4, BLAMP)
    t.save("glass_garden_small")


def glass_garden_tall():
    t = Template(11, 11, 11)
    garden_floor(t, 5, 5, 5, 0)
    dome(t, 5, 5, 1, 5, 9)
    # A white-trunked tree in the middle, on grass, with flowers round it.
    for x in range(4, 7):
        for z in range(4, 7):
            t.put(x, 0, z, GRASS)
    tree(t, 5, 1, 5, 4)
    for (x, z) in ((4, 4), (6, 6), (4, 6)):
        t.put(x, 1, z, "pale_bloom")
    bed(t, 2, 3, 6, 8, 0)
    bed(t, 7, 8, 6, 8, 0, ages=(1, 0))
    t.put(5, 1, 9, "irrigation_unit", condition="missing_part")
    dry_trough(t, [5], [7, 8], 0)
    for (x, z) in ((2, 3), (8, 3)):
        t.put(x, 0, z, GRASS); t.put(x, 1, z, "broadleaf")
    chest(t, 8, 1, 4, "glass_garden", facing="west")
    t.put(2, 1, 4, BLAMP)
    t.entity("aero_assistant", 3.5, 2.0, 3.5, yaw=180.0)
    t.save("glass_garden_tall")


def glass_garden_elevated():
    t = Template(11, 16, 11)
    P = 6  # platform level
    # Ground: a tiled pad area with the up pad, and four metal legs carrying the platform.
    for x in range(3, 8):
        for z in range(0, 4):
            t.put(x, 0, z, INLAY if x in (3, 7) or z == 0 else TILE)
    t.put(5, 1, 2, "transit_pad", mode="up")
    for (x, z) in ((2, 4), (8, 4), (2, 9), (8, 9)):
        for y in range(0, P):
            t.put(x, y, z, METAL)
    # Platform: a tiled disc with a walkway out over the ground pad.
    garden_floor(t, 5, 6, 4, P)
    for z in range(1, 4):
        for x in range(4, 7):
            t.put(x, P, z, TILE)
    t.put(5, P, 2, "minecraft:air")                           # opening over the ground pad (the bubble's path)
    for z in range(1, 4):
        t.put(3, P + 1, z, GLASS); t.put(7, P + 1, z, GLASS)  # walkway railing
    dome(t, 5, 6, P + 1, 4, 6)
    t.put(5, P + 1, 2, "transit_pad", mode="down")             # in the doorway: the way down
    bed(t, 3, 4, 7, 8, P)
    bed(t, 6, 7, 7, 8, P, ages=(1, 0))
    t.put(5, P + 1, 9, "irrigation_unit", condition="dry")
    dry_trough(t, [5], [7, 8], P)
    t.put(3, P, 5, GRASS); t.put(3, P + 1, 5, "pale_bloom")
    t.put(7, P, 5, GRASS); t.put(7, P + 1, 5, "broadleaf")
    chest(t, 7, P + 1, 4, "glass_garden", facing="west")
    t.put(5, P + 5, 6, BLAMP)
    t.save("glass_garden_elevated")


if __name__ == "__main__":
    arrival_plaza()
    aquarium_tower(True)
    aquarium_tower(False)
    glass_garden_small()
    glass_garden_tall()
    glass_garden_elevated()
