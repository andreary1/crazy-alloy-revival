#!/usr/bin/env python3
"""Builds the Cloud King's Castle template (1.0.0, part 7): data/crazyalloy_revival/structure/cloud_king_castle.nbt.

63 x 50 x 110. Front = north (z 0); the structure type (CloudArenaStructure, "floor": 10) lays template layer 10 (the
courtyard ground) one block over the cloud terrain, or lets the whole island float.

From the front to the back:
- a small landing islet (z 0-7) and a wide bridge (7 blocks, z 6-18) on two arches, with railings, lamp posts and two
  cloud recovery platforms under it (layer 1, either side); a ladder on each side of the middle pier climbs back up;
- the thick cloud island (layers 0-9, narrower towards the bottom);
- the outer wall (12 high) with a giant gate (9 wide, 11 high) between two watchtowers (ladder inside, lookout on top,
  blue cone roof and flag);
- the courtyard: central path, two fountains, light gardens (grass, flowers, azaleas, hedges), flag poles, a storeroom
  (west) and a service workshop (east), each joined to the keep by a covered side passage with steps;
- the grand stairway (4 steps up) to the keep (floor layer 14), a block of white stone with gold details, a stepped
  blue roof and two rear corner towers with blue cones;
- inside the keep: a tall corridor (13 high) between the huge kitchen (west: hearth, cauldrons, a giant table with the
  kitchen chest under it, only reachable by crawling under; one Royal Giant) and the banquet hall (east: long table,
  giant chairs; two Royal Giants; a 1-wide vent to the guard quarters); the antechamber with the storeroom (west: barrels
  stacked as steps up to a loft with the treasury chest) and the guard quarters (east: bunks, a Cloud Fighter, the
  quarters chest behind a hanging tapestry); the iron door + lever in the antechamber opens the return passage, which
  runs down under the floor and comes out in the courtyard (one way: the lever is on the antechamber side);
- the throne room (31 x 20, 18 high): a clear stone floor with no holes, pillars along the sides, a carpet to the
  throne, side passages at the hall's middle (where the King's guards come in), and the Cloud King seated on his
  throne at the back, facing the entrance.

Only the castle's blocks and the air in and above it are written. Run: python3 tools/gen_royal_structures.py
"""
import math
import random
from gen_stage4_structures import Template, container, STAIR, NOT_WET
from gen_stage8_structures import connect

W, H, D = 63, 50, 110
F = 10          # courtyard ground layer
K = 14          # keep floor layer (rooms start at K + 1)
CX = 31

CLOUD = "cloud_block"
WALL = "minecraft:quartz_bricks"
SMOOTH = "minecraft:smooth_quartz"
BASE = "minecraft:polished_diorite"
CALCITE = "minecraft:calcite"
PILLAR = "minecraft:quartz_pillar"
CHISELED = "minecraft:chiseled_quartz_block"
GOLD = "minecraft:gold_block"
ROOF = "minecraft:blue_terracotta"
ROOF_RIM = "minecraft:light_blue_terracotta"
GLASS = "minecraft:light_blue_stained_glass_pane"
LIGHT = "minecraft:sea_lantern"
AIR = "minecraft:air"
RAIL = "minecraft:diorite_wall"
QSTAIRS = "minecraft:quartz_stairs"
QSLAB = "minecraft:smooth_quartz_slab"
PLANKS = "minecraft:spruce_planks"
LOG = "minecraft:stripped_spruce_log"
DARK = "minecraft:dark_oak_planks"
DSLAB = "minecraft:dark_oak_slab"
FENCE = "minecraft:spruce_fence"
LEAVES = dict(distance="1", persistent="true", waterlogged="false")


def carve(t, x0, x1, y0, y1, z0, z1):
    t.fill(x0, x1, y0, y1, z0, z1, AIR)


def wall_banner(t, x, y, z, facing, color="light_blue"):
    t.put(x, y, z, f"minecraft:{color}_wall_banner", facing=facing)


def cone(t, cx, cz, base_y, half):
    """Stepped square cone roof (blue, light blue rim) centred on (cx, cz)."""
    y = base_y
    r = half
    while r >= 0:
        for x in range(cx - r, cx + r + 1):
            for z in range(cz - r, cz + r + 1):
                edge = abs(x - cx) == r or abs(z - cz) == r
                t.put(x, y, z, ROOF_RIM if (edge and y == base_y) else ROOF)
        y += 1
        r -= 1
    return y


def flag(t, x, y, z, color="light_blue"):
    t.put(x, y, z, FENCE, **NOT_WET)
    t.put(x, y + 1, z, FENCE, **NOT_WET)
    t.put(x, y + 2, z, f"minecraft:{color}_banner", rotation="0")


# =============================================================================================== island and bridge
def island(t, rng):
    """Thick cloud island (layers 0-9, narrower at the bottom) with a cloud top (layer 10) around the walls."""
    x0, x1, z0, z1, rc = 0, W - 1, 17, D - 1, 9
    for y in range(0, F + 1):
        shrink = (F - y) * 1.15
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                # distance outside a rounded rectangle
                dx = max(x0 + rc - x, 0, x - (x1 - rc))
                dz = max(z0 + rc - z, 0, z - (z1 - rc))
                edge = min(x - x0, x1 - x, z - z0, z1 - z)
                margin = rc - math.hypot(dx, dz) if (dx > 0 and dz > 0) else edge
                if margin >= shrink + rng.random() * 1.3 - (0.0 if y < F else 0.6):
                    t.put(x, y, z, CLOUD)


def bridge(t, rng):
    # Landing islet in front of the bridge.
    for y in range(5, F + 1):
        r = 7.5 - (F - y) * 1.2
        for x in range(CX - 9, CX + 10):
            for z in range(0, 9):
                if math.hypot((x - CX) / 1.25, (z - 4) * 1.0) <= r + rng.random() * 0.6:
                    t.put(x, y, z, CLOUD)
    t.fill(CX - 3, CX + 3, F, F, 1, 23, SMOOTH)
    for z in range(1, 19):
        t.put(CX - 3, F, z, BASE)
        t.put(CX + 3, F, z, BASE)
    # Middle pier (z 12-13) and the two arches either side, under the deck (x 28-34).
    for x in range(CX - 3, CX + 4):
        for z in (12, 13):
            t.fill(x, x, 2, F - 1, z, z, WALL)
    for z0, z1 in ((6, 11), (14, 18)):
        n = z1 - z0 + 1
        for z in range(z0, z1 + 1):
            depth = 1 + round(3 * (1 - math.sin(math.pi * (z - z0 + 0.5) / n)))
            for x in range(CX - 3, CX + 4):
                for y in range(F - depth, F):
                    t.put(x, y, z, BASE if y == F - depth else WALL)
    # Railings with lamp posts; a gap on each side at the pier for the ladders.
    for z in range(2, 19):
        for x in (CX - 3, CX + 3):
            if z == 12:
                continue
            if z % 4 == 2:
                t.put(x, F + 1, z, PILLAR, axis="y")
                t.put(x, F + 2, z, "minecraft:lantern", hanging="false", **NOT_WET)
            else:
                t.put(x, F + 1, z, RAIL)
    for x in range(CX - 3, CX + 4):
        for y in range(F + 1, F + 4):
            for z in range(0, 19):
                if t.get(x, y, z) is None:
                    t.put(x, y, z, AIR)
    # Recovery platforms below (cloud, layer 1, with a ragged edge) and the ladders back up the pier.
    for xs in (range(CX - 11, CX - 3), range(CX + 4, CX + 12)):
        for x in xs:
            for z in range(5, 21):
                if rng.random() < (0.55 if z in (5, 20) or x in (CX - 11, CX + 11) else 1.0):
                    t.put(x, 1, z, CLOUD)
                    if rng.random() < 0.5:
                        t.put(x, 0, z, CLOUD)
    for y in range(2, F + 1):
        t.put(CX - 4, y, 12, "minecraft:ladder", facing="west", **NOT_WET)
        t.put(CX + 4, y, 12, "minecraft:ladder", facing="east", **NOT_WET)
    t.put(CX - 3, F + 1, 12, AIR)
    t.put(CX + 3, F + 1, 12, AIR)


# =============================================================================================== outer wall, gate, towers
CY0, CY1 = 26, 59           # courtyard z range (inside)
CXW, CXE = 6, 56            # courtyard x range (inside)
WALL_TOP = F + 12           # layer 22


def outer_wall(t):
    for x in range(4, 59):
        for z in (24, 25):
            t.fill(x, x, F + 1, WALL_TOP, z, z, WALL)
            t.put(x, F + 1, z, BASE)
        if x % 2 == 0:
            t.put(x, WALL_TOP + 1, 24, WALL)
    for z in range(24, 60):
        for x in (4, 5, 57, 58):
            t.fill(x, x, F + 1, WALL_TOP, z, z, WALL)
            t.put(x, F + 1, z, BASE)
        if z % 2 == 0:
            t.put(4, WALL_TOP + 1, z, WALL)
            t.put(58, WALL_TOP + 1, z, WALL)
    # The giant gate: 9 wide, 11 high, a rounded top, a gold keystone and the portcullis raised into the arch.
    carve(t, CX - 4, CX + 4, F + 1, F + 11, 24, 25)
    for x in (CX - 4, CX + 4):
        t.put(x, F + 11, 24, WALL); t.put(x, F + 11, 25, WALL)
        t.put(x, F + 10, 24, WALL); t.put(x, F + 10, 25, WALL)
    for x in (CX - 3, CX + 3):
        t.put(x, F + 11, 24, WALL); t.put(x, F + 11, 25, WALL)
    for x in range(CX - 2, CX + 3):
        t.put(x, F + 11, 25, "minecraft:iron_bars", **NOT_WET)
    t.put(CX, F + 12, 24, GOLD)
    for x in range(CX - 4, CX + 5):
        t.put(x, F, 24, SMOOTH); t.put(x, F, 25, SMOOTH)
    for x in (CX - 5, CX + 5):
        t.fill(x, x, F + 1, WALL_TOP, 23, 23, PILLAR, axis="y")
        t.put(x, WALL_TOP + 1, 23, CHISELED)
        wall_banner(t, x, F + 9, 22, "north", "blue")


def watchtower(t, x0, z0):
    """7 x 7 tower beside the gate: door on the courtyard side, ladder up to a lookout under a blue cone, a flag."""
    x1, z1 = x0 + 6, z0 + 6
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            shell = x in (x0, x1) or z in (z0, z1)
            for y in range(F + 1, F + 20):
                t.put(x, y, z, (BASE if y == F + 1 else WALL) if shell else AIR)
            t.put(x, F, z, SMOOTH)
            t.put(x, F + 19, z, WALL)                       # lookout floor (layer 29)
    cx, cz = x0 + 3, z0 + 3
    t.put(cx, F + 1, z1, AIR); t.put(cx, F + 2, z1, AIR)    # door from the courtyard
    for y in range(F + 1, F + 20):
        t.put(x0 + 1, y, cz, "minecraft:ladder", facing="east", **NOT_WET)
    for x in range(x0 + 1, x1):                              # lookout: parapet, corner posts, roof
        for z in range(z0 + 1, z1):
            for y in range(F + 20, F + 23):
                t.put(x, y, z, AIR)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                t.put(x, F + 20, z, WALL)
                corner = x in (x0, x1) and z in (z0, z1)
                t.put(x, F + 21, z, PILLAR if corner else AIR, **({"axis": "y"} if corner else {}))
                t.put(x, F + 22, z, PILLAR if corner else AIR, **({"axis": "y"} if corner else {}))
    t.put(cx, F + 22, cz, "minecraft:lantern", hanging="true", **NOT_WET)
    for y in (F + 4, F + 10, F + 16):                         # narrow windows
        t.put(cx, y, z0, GLASS, **NOT_WET)
        t.put(x0, y, cz + 1, GLASS, **NOT_WET)
        t.put(x1, y, cz + 1, GLASS, **NOT_WET)
    top = cone(t, cx, cz, F + 23, 4)
    flag(t, cx, top, cz)


# =============================================================================================== courtyard
def courtyard(t, rng):
    for x in range(CXW, CXE + 1):
        for z in range(CY0, CY1 + 1):
            t.put(x, F, z, CALCITE if (x + z) % 2 else BASE)
            for y in range(F + 1, WALL_TOP + 2):
                t.put(x, y, z, AIR)
    for z in range(CY0 - 2, CY1 + 1):                         # central path
        for x in range(CX - 3, CX + 4):
            t.put(x, F, z, SMOOTH)
    for x in range(CXW, CXE + 1):                             # cross path between the fountains and the side buildings
        for z in range(42, 45):
            if t.get(x, F, z) != SMOOTH:
                t.put(x, F, z, SMOOTH if z == 43 else BASE)
    # Light gardens: grass, flowers, azaleas and low hedges, either side of the path.
    flowers = ["minecraft:cornflower", "minecraft:azure_bluet", "minecraft:white_tulip", "minecraft:lily_of_the_valley",
               "minecraft:oxeye_daisy", "minecraft:allium"]
    for gx0, gx1 in ((9, 22), (40, 53)):
        for x in range(gx0, gx1 + 1):
            for z in range(29, 39):
                edge = x in (gx0, gx1) or z in (29, 38)
                t.put(x, F, z, "minecraft:grass_block", snowy="false")
                if edge:
                    if not (z == 38 and (gx0 + gx1) // 2 - 1 <= x <= (gx0 + gx1) // 2 + 1):
                        t.put(x, F + 1, z, "minecraft:birch_leaves", **LEAVES)
                else:
                    r = rng.random()
                    if r < 0.10:
                        t.put(x, F + 1, z, rng.choice(["minecraft:azalea", "minecraft:flowering_azalea"]))
                    elif r < 0.55:
                        t.put(x, F + 1, z, rng.choice(flowers))
        # a white tree-like column of quartz with a leafy crown in the middle of each garden
        mx, mz = (gx0 + gx1) // 2, 33
        t.fill(mx, mx, F + 1, F + 4, mz, mz, "minecraft:birch_log", axis="y")
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for y in (F + 5, F + 6):
                    if abs(dx) + abs(dz) <= (3 if y == F + 5 else 2):
                        t.put(mx + dx, y, mz + dz, "minecraft:flowering_azalea_leaves", **LEAVES)
    # Two fountains on the cross path.
    for fx in (20, 42):
        fz = 47
        for x in range(fx - 2, fx + 3):
            for z in range(fz - 2, fz + 3):
                t.put(x, F, z, SMOOTH)
                if abs(x - fx) == 2 or abs(z - fz) == 2:
                    t.put(x, F + 1, z, QSLAB, type="bottom", **NOT_WET)
                elif (x, z) == (fx, fz):
                    t.put(x, F + 1, z, CHISELED)
                    t.put(x, F + 2, z, PILLAR, axis="y")
                    t.put(x, F + 3, z, "minecraft:lantern", hanging="false", **NOT_WET)
                else:
                    t.put(x, F + 1, z, "minecraft:water", level="0")
    # Flag poles along the path.
    for z in (30, 38, 52):
        for x, facing in ((CX - 5, "west"), (CX + 5, "east")):
            t.fill(x, x, F + 1, F + 8, z, z, PILLAR, axis="y")
            t.put(x, F + 9, z, CHISELED)
            dx = -1 if facing == "west" else 1
            wall_banner(t, x + dx, F + 8, z, facing, "light_blue" if z != 38 else "blue")


def side_building(t, x0, x1, door_x, door_facing, kind):
    """Storeroom (west) or service workshop (east) against the courtyard wall, z 46-57."""
    z0, z1 = 46, 57
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            shell = x in (x0, x1) or z in (z0, z1)
            for y in range(F + 1, F + 7):
                t.put(x, y, z, (BASE if y == F + 1 else WALL) if shell else AIR)
            t.put(x, F, z, PLANKS if not shell else BASE)
    # stepped blue roof
    for k in range(3):
        for x in range(x0 + k, x1 - k + 1):
            for z in range(z0 + k, z1 - k + 1):
                if k == 2 or x in (x0 + k, x1 - k) or z in (z0 + k, z1 - k):
                    t.put(x, F + 7 + k, z, ROOF_RIM if k == 0 else ROOF)
    for z in (50, 51):
        t.put(door_x, F + 1, z, AIR); t.put(door_x, F + 2, z, AIR); t.put(door_x, F + 3, z, AIR)
    for z in (48, 53):
        t.put(door_x, F + 3, z, GLASS, **NOT_WET)
    t.put((x0 + x1) // 2, F + 6, (z0 + z1) // 2, LIGHT)
    ix0, ix1 = x0 + 1, x1 - 1
    if kind == "storeroom":
        for z in range(z0 + 1, z1):
            if z in (50, 51):
                continue
            t.put(ix0, F + 1, z, "minecraft:barrel", facing="up", open="false")
            if z % 3 == 0:
                t.put(ix0, F + 2, z, "minecraft:barrel", facing="up", open="false")
        t.put(ix0, F + 1, 48, "minecraft:barrel", nbt=container("barrel", "castle_storeroom"), facing="up", open="false")
        t.put(ix0 + 2, F + 1, z0 + 1, "minecraft:chest", nbt=container("chest", "castle_storeroom"), facing="south",
              type="single", **NOT_WET)
        for (x, z) in ((ix0 + 3, z0 + 1), (ix0 + 4, z0 + 1), (ix0 + 4, z0 + 2)):
            t.put(x, F + 1, z, "minecraft:hay_block", axis="y")
        t.put(ix0 + 4, F + 2, z0 + 1, "minecraft:hay_block", axis="y")
    else:
        t.put(ix1, F + 1, z0 + 2, "minecraft:smithing_table")
        t.put(ix1, F + 1, z0 + 3, "minecraft:crafting_table")
        t.put(ix1, F + 1, z0 + 5, "minecraft:grindstone", face="floor", facing="west")
        t.put(ix1, F + 1, z1 - 2, "minecraft:barrel", nbt=container("barrel", "castle_storeroom"), facing="up", open="false")
        t.put(ix1, F + 1, z1 - 3, "minecraft:barrel", facing="up", open="false")
        t.put(ix1 - 1, F + 1, z1 - 2, "minecraft:barrel", facing="up", open="false")


def side_passage(t, x0, x1):
    """Covered passage with steps from a side building (z 57) up into the keep (floor 14 at z 60-61)."""
    for x in range(x0 - 1, x1 + 2):
        for z in range(57, 60):
            side = x in (x0 - 1, x1 + 1)
            step = F + (z - 56)                               # z 57 -> 11, 58 -> 12, 59 -> 13
            t.fill(x, x, F, step, z, z, WALL if side else SMOOTH)
            top = step + 4
            for y in range(step + 1, top):
                t.put(x, y, z, WALL if side else AIR)
            t.put(x, top, z, ROOF)
    for x in range(x0, x1 + 1):
        for z in (60, 61):
            t.put(x, K, z, SMOOTH)
            carve(t, x, x, K + 1, K + 3, z, z)


# =============================================================================================== the keep
KX0, KX1, KZ0, KZ1 = 6, 56, 60, 107
TOP = 34


def keep_shell(t):
    for x in range(KX0, KX1 + 1):
        for z in range(KZ0, KZ1 + 1):
            t.put(x, F, z, BASE)
            for y in range(F + 1, TOP + 1):
                outer = x in (KX0, KX1) or z in (KZ0, KZ1)
                if outer and y <= F + 2:
                    b = BASE
                elif outer and y in (F + 14, TOP):
                    b = CHISELED
                else:
                    b = WALL
                t.put(x, y, z, b)
    # stepped blue roof on top
    for k in range(4):
        for x in range(KX0 + k, KX1 - k + 1):
            for z in range(KZ0 + k, KZ1 - k + 1):
                if k == 3 or x in (KX0 + k, KX1 - k) or z in (KZ0 + k, KZ1 - k):
                    t.put(x, TOP + 1 + k, z, ROOF_RIM if k == 0 else ROOF)
    # gold details: a small crown of gold over the front gable
    for x in (CX - 1, CX, CX + 1):
        t.put(x, TOP + 5, KZ0 + 3, GOLD if x == CX else CHISELED)
    t.put(CX, TOP + 6, KZ0 + 3, GOLD)


def grand_stairs(t):
    for x in range(CX - 5, CX + 6):
        for i, z in enumerate(range(56, 60)):
            y = F + 1 + i
            t.fill(x, x, F + 1, y - 1, z, z, SMOOTH) if y - 1 >= F + 1 else None
            if abs(x - CX) == 5:
                t.fill(x, x, F + 1, y, z, z, BASE)
                t.put(x, y + 1, z, RAIL)
            else:
                t.put(x, y, z, QSTAIRS, facing="south", **STAIR)
    # entrance in the front wall (7 wide, 10 high) with a gold keystone and banners either side
    carve(t, CX - 3, CX + 3, K + 1, K + 10, KZ0, KZ0 + 1)
    for x in range(CX - 3, CX + 4):
        t.put(x, K, KZ0, SMOOTH); t.put(x, K, KZ0 + 1, SMOOTH)
    t.put(CX, K + 11, KZ0, GOLD)
    for x in (CX - 5, CX + 5):
        wall_banner(t, x, K + 9, KZ0 - 1, "north", "blue")


def room(t, x0, x1, z0, z1, y_top, floor=None, lights=True):
    carve(t, x0, x1, K + 1, y_top, z0, z1)
    if floor:
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                t.put(x, K, z, floor(x, z) if callable(floor) else floor)
    if lights:
        for x in range(x0 + 2, x1 - 1, 5):
            for z in range(z0 + 2, z1 - 1, 5):
                t.put(x, y_top + 1, z, LIGHT)


def giant_table(t, x0, x1, z0, z1, top_y, top=DARK):
    """Table at giant scale: the top 3 blocks over the floor, legs at the corners (2 blocks of room underneath)."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            t.put(x, top_y, z, top)
    for x in (x0, x1):
        for z in (z0, z1):
            t.fill(x, x, K + 1, top_y - 1, z, z, LOG, axis="y")


def giant_chair(t, x, z, facing):
    """2 x 2 seat two blocks high with a tall back."""
    dz = 1 if facing == "north" else -1     # the back is away from the table
    for xx in (x, x + 1):
        for zz in (z, z + dz):
            t.put(xx, K + 1, zz, LOG, axis="y")
            t.put(xx, K + 2, zz, DSLAB, type="bottom", **NOT_WET)
        t.fill(xx, xx, K + 2, K + 5, z + dz, z + dz, DARK)


def kitchen(t, rng):
    x0, x1, z0, z1 = 8, 21, 62, 74
    room(t, x0, x1, z0, z1, K + 10, floor=lambda x, z: "minecraft:smooth_stone" if (x + z) % 2 else "minecraft:polished_andesite")
    # hearth along the west wall with a chimney hood
    for z in range(64, 71):
        t.put(x0, K + 1, z, "minecraft:campfire", lit="true", signal_fire="false", facing="east", **NOT_WET)
        t.put(x0, K + 4, z, "minecraft:bricks")
        t.put(x0 + 1, K + 5, z, "minecraft:brick_stairs", facing="west", half="top", shape="straight", waterlogged="false")
    for z in (63, 71):
        t.fill(x0, x0 + 1, K + 1, K + 5, z, z, "minecraft:bricks")
    # giant cauldrons, smoker, furnaces, shelves
    for (x, z) in ((19, 63), (20, 63), (19, 64)):
        t.put(x, K + 1, z, "minecraft:water_cauldron", level="3")
    t.put(21, K + 1, 66, "minecraft:smoker", facing="west", lit="false")
    t.put(21, K + 1, 67, "minecraft:furnace", facing="west", lit="false")
    t.put(21, K + 1, 68, "minecraft:furnace", facing="west", lit="false")
    for x in range(10, 18):
        t.put(x, K + 4, z1, "minecraft:spruce_slab", type="top", **NOT_WET)
        if x % 2 == 0:
            t.put(x, K + 5, z1, "minecraft:barrel", facing="north", open="false")
    # the giant table: the kitchen chest is underneath, against the middle, only reachable by crawling under
    giant_table(t, 11, 18, 66, 70, K + 3)
    t.put(14, K + 1, 68, "minecraft:chest", nbt=container("chest", "castle_kitchen"), facing="north", type="single", **NOT_WET)
    for (x, z) in ((12, 67), (16, 69), (17, 67)):
        t.put(x, K + 4, z, rng.choice(["minecraft:cake", "minecraft:melon", "minecraft:pumpkin", "minecraft:hay_block"]))
    t.blocks[(12, K + 4, 67)] = ("minecraft:cake", {"bites": "0"}, None)
    t.entity("royal_giant", 15.5, K + 1.0, 63.5, yaw=90.0)


def banquet(t, rng):
    x0, x1, z0, z1 = 38, 54, 62, 74
    room(t, x0, x1, z0, z1, K + 12, floor=lambda x, z: PLANKS if (x // 2 + z // 2) % 2 else DARK)
    giant_table(t, 41, 51, 67, 69, K + 3, top=DARK)
    for x in range(41, 52):
        t.put(x, K + 4, 68, "minecraft:white_carpet")      # table runner
    for x in (43, 47):
        giant_chair(t, x, 65, "south")
        giant_chair(t, x, 71, "north")
    for (x, z) in ((42, 68), (45, 67), (49, 69), (51, 68)):
        t.put(x, K + 4, z, "minecraft:candle", candles="3", lit="true", **NOT_WET) if t.get(x, K + 4, z) != "minecraft:white_carpet" else None
    t.put(45, K + 4, 67, "minecraft:candle", candles="3", lit="true", **NOT_WET)
    t.put(49, K + 4, 69, "minecraft:candle", candles="3", lit="true", **NOT_WET)
    # windows in the outer wall and banners
    for z in (64, 68, 72):
        t.fill(KX1, KX1 - 1, K + 4, K + 8, z, z, GLASS, **NOT_WET)
    for x in (40, 46, 52):
        wall_banner(t, x, K + 9, z0, "south", "light_blue")
    # the vent to the guard quarters: 1 wide, 2 high, through the wall (too narrow for a giant)
    carve(t, 50, 50, K + 1, K + 2, 75, 76)
    t.put(50, K + 3, 74, "minecraft:iron_bars", **NOT_WET)
    t.entity("royal_giant", 40.5, K + 1.0, 63.5, yaw=-90.0)
    t.entity("royal_giant", 52.5, K + 1.0, 73.5, yaw=90.0)


def corridor(t):
    x0, x1, z0, z1 = CX - 4, CX + 4, 62, 74
    room(t, x0, x1, z0, z1, K + 13, floor=lambda x, z: SMOOTH if abs(x - CX) <= 1 else BASE)
    for z in range(z0, z1 + 1):
        t.put(CX, K, z, "minecraft:light_blue_glazed_terracotta", facing="north") if z % 3 == 0 else None
    for z in (63, 69, 73):
        for x in (x0, x1):
            t.fill(x, x, K + 1, K + 13, z, z, PILLAR, axis="y")
    for z in (66, 72):
        wall_banner(t, x0, K + 8, z, "east", "blue")
        wall_banner(t, x1, K + 8, z, "west", "blue")
    # giant doorways to the kitchen (west, through the wall where the return passage runs underneath) and the hall
    carve(t, 22, 26, K + 1, K + 6, 65, 68)
    carve(t, 36, 37, K + 1, K + 6, 65, 68)
    for z in range(65, 69):
        for x in range(22, 27):
            t.put(x, K, z, SMOOTH)
        for x in (36, 37):
            t.put(x, K, z, SMOOTH)
    # to the antechamber
    carve(t, CX - 3, CX + 3, K + 1, K + 10, 75, 76)


def return_passage(t):
    """Iron door + lever in the antechamber's north wall; stairs down under the floor; out into the courtyard."""
    xs = (23, 24)
    # landing behind the door (z 75), steps down north (z 74 -> 71), tunnel at courtyard level (z 70 -> 60)
    for x in xs:
        carve(t, x, x, K + 1, K + 3, 75, 75)
        t.put(x, K, 75, SMOOTH)
        for i, z in enumerate(range(74, 70, -1)):           # floors 13, 12, 11, 10
            fy = K - 1 - i
            t.put(x, fy, z, SMOOTH)
            carve(t, x, x, fy + 1, fy + 3 + (i + 1), z, z)
        for z in range(60, 71):
            t.put(x, F, z, SMOOTH)
            carve(t, x, x, F + 1, F + 3, z, z)
    for z in (64, 68):
        t.put(23, F + 3, z, AIR)
    t.put(22, F + 2, 66, LIGHT)
    t.put(25, F + 2, 62, LIGHT)
    # the door (lower half at floor 15) and the lever on the antechamber side, on the wall block beside it
    t.put(23, K + 1, 76, "minecraft:iron_door", facing="south", half="lower", hinge="left", open="false", powered="false")
    t.put(23, K + 2, 76, "minecraft:iron_door", facing="south", half="upper", hinge="left", open="false", powered="false")
    t.put(24, K + 2, 77, "minecraft:lever", face="wall", facing="south", powered="false")


def antechamber(t):
    x0, x1, z0, z1 = 20, 42, 77, 83
    room(t, x0, x1, z0, z1, K + 10, floor=lambda x, z: SMOOTH if abs(x - CX) <= 3 else CALCITE)
    for x in range(CX - 1, CX + 2):
        for z in range(z0, z1 + 1):
            t.put(x, K + 1, z, "minecraft:blue_carpet")
    for x in (22, 26, 36, 40):
        t.fill(x, x, K + 1, K + 10, 83, 83, PILLAR, axis="y")
    for x in (24, 38):
        wall_banner(t, x, K + 8, 83, "north", "light_blue")
    # doors to the storeroom (west) and the guard quarters (east)
    carve(t, 18, 19, K + 1, K + 4, 79, 81)
    carve(t, 43, 44, K + 1, K + 3, 80, 81)
    # to the throne room: 7 wide, 12 high
    carve(t, CX - 3, CX + 3, K + 1, K + 12, 84, 85)
    for x in range(CX - 3, CX + 4):
        t.put(x, K, 84, SMOOTH); t.put(x, K, 85, SMOOTH)
    t.put(CX, K + 13, 84, GOLD)


def keep_storeroom(t):
    """Barrels and crates; barrels stacked as steps up to a loft with the treasury chest."""
    x0, x1, z0, z1 = 8, 17, 77, 83
    room(t, x0, x1, z0, z1, K + 11, floor=PLANKS)
    for i, x in enumerate(range(17, 11, -1)):                 # heights 1..6 against the south wall
        t.fill(x, x, K + 1, K + 1 + i, z1, z1, "minecraft:barrel", facing="up", open="false")
    for x in range(x0, 12):                                   # the loft (top at K + 7)
        for z in range(z0, z1 + 1):
            t.put(x, K + 6, z, PLANKS)
        t.put(x, K + 7, z0, FENCE, **NOT_WET)
    for z in range(z0, z1):
        t.put(11, K + 7, z, FENCE, **NOT_WET)
    for z in (z0, z0 + 3):
        t.fill(11, 11, K + 1, K + 5, z, z, LOG, axis="y")
    t.put(9, K + 7, 80, "minecraft:chest", nbt=container("chest", "castle_treasury"), facing="east", type="single", **NOT_WET)
    # crates and loot barrels on the floor
    for (x, z, loot) in ((13, 77, "castle_storeroom"), (15, 77, None), (16, 77, None), (16, 78, "castle_storeroom")):
        t.put(x, K + 1, z, "minecraft:barrel", nbt=container("barrel", loot) if loot else None, facing="up", open="false")
    t.put(15, K + 2, 77, "minecraft:hay_block", axis="y")


def guard_quarters(t):
    x0, x1, z0, z1 = 45, 54, 77, 83
    room(t, x0, x1, z0, z1, K + 7, floor=BASE)
    for z in (78, 81):                                         # bunks along the east wall
        t.put(x1, K + 1, z, "minecraft:blue_bed", facing="east", part="head", occupied="false")
        t.put(x1 - 1, K + 1, z, "minecraft:blue_bed", facing="east", part="foot", occupied="false")
    t.put(47, K + 1, 83, "minecraft:crafting_table")
    t.put(48, K + 1, 83, "minecraft:barrel", facing="up", open="false")
    # the quarters chest in a niche of the outer wall, behind a hanging tapestry (walk through the banner)
    carve(t, KX1 - 1, KX1 - 1, K + 1, K + 2, 80, 80)
    t.put(KX1 - 1, K + 1, 80, AIR)
    t.put(KX1 - 1 + 0, K + 1, 80, "minecraft:chest", nbt=container("chest", "castle_guard_quarters"), facing="west",
          type="single", **NOT_WET)
    wall_banner(t, x1, K + 3, 80, "west", "blue")
    wall_banner(t, x1, K + 3, 79, "west", "light_blue")
    t.entity("cloud_fighter", 49.5, K + 1.0, 80.5, yaw=90.0)


def throne_room(t):
    x0, x1, z0, z1 = 16, 46, 86, 105
    top = K + 18
    room(t, x0, x1, z0, z1, top, floor=lambda x, z: (SMOOTH if (abs(x - CX) <= 2 or (x + z) % 4 == 0) else CALCITE), lights=False)
    for x in range(x0 + 3, x1 - 2, 6):
        for z in range(z0 + 3, z1 - 1, 6):
            t.put(x, top + 1, z, LIGHT)
    # carpet to the throne
    for z in range(z0, 100):
        for x in range(CX - 1, CX + 2):
            t.put(x, K + 1, z, "minecraft:blue_carpet" if x == CX else "minecraft:light_blue_carpet")
    # pillars along the sides (clear of the side passages at the hall's middle, z 91)
    for z in (87, 96, 103):
        for x in (x0 + 1, x1 - 1):
            t.fill(x, x, K + 1, top, z, z, PILLAR, axis="y")
            t.put(x, K + 1, z, CHISELED)
    # side passages at the hall's middle, 12 blocks either side of the throne's line, and the waiting rooms
    for wx0, wx1, side_x0, side_x1 in ((14, 15, 8, 13), (47, 48, 49, 54)):
        carve(t, wx0, wx1, K + 1, K + 6, 89, 93)
        room(t, side_x0, side_x1, 88, 94, K + 6, floor=BASE)
        for z in range(89, 94):
            t.put(wx0, K, z, SMOOTH); t.put(wx1, K, z, SMOOTH)
        t.put(side_x0 + 2, K + 7, 91, LIGHT)
    # windows high up and banners
    for x in range(20, 44, 4):
        t.fill(x, x, K + 11, K + 15, KZ1, KZ1 - 1, GLASS, **NOT_WET)
    for z in (90, 99):
        wall_banner(t, x0, K + 12, z, "east", "light_blue")
        wall_banner(t, x1, K + 12, z, "west", "light_blue")
    # the throne: a dais behind the King's place, seat (2 high) at z 102-103, armrests, a tall back with gold and
    # sky-blue stones, a crest of gold on top
    for x in range(CX - 4, CX + 5):
        for z in range(101, 106):
            t.put(x, K, z, GOLD if (abs(x - CX) == 4 and z == 101) else SMOOTH)
    for x in range(CX - 2, CX + 3):
        for z in (102, 103):
            t.put(x, K + 1, z, SMOOTH)
            t.put(x, K + 2, z, QSLAB, type="bottom", **NOT_WET)
    for x in (CX - 3, CX + 3):
        for z in range(101, 105):
            t.fill(x, x, K + 1, K + 3, z, z, WALL)
        t.put(x, K + 4, 101, GOLD)
    for x in range(CX - 3, CX + 4):
        for y in range(K + 1, K + 12):
            edge = abs(x - CX) == 3 or y == K + 11
            t.put(x, y, 104, GOLD if edge and y >= K + 4 else WALL)
    for (x, y) in ((CX, K + 6), (CX - 1, K + 8), (CX + 1, K + 8), (CX, K + 10)):
        t.put(x, y, 104, "minecraft:light_blue_glazed_terracotta", facing="north")
    for x in range(CX - 1, CX + 2):
        t.put(x, K + 12, 104, GOLD)
    t.put(CX, K + 13, 104, GOLD)
    t.put(CX - 2, K + 12, 104, CHISELED); t.put(CX + 2, K + 12, 104, CHISELED)
    # the King on his throne (he stands up from here; his home is where he is placed)
    t.entity("cloud_king", CX + 0.5, K + 1.0, 100.5, yaw=180.0)


def rear_towers(t):
    for tx in (6, 56):
        tz = 103
        for x in range(tx - 4, tx + 5):
            for z in range(tz - 4, tz + 5):
                if z > 107:
                    continue
                for y in range(F + 1, TOP + 6):
                    shell = abs(x - tx) == 4 or abs(z - tz) == 4
                    if shell or not (KX0 <= x <= KX1 and KZ0 <= z <= KZ1):
                        t.put(x, y, z, BASE if y <= F + 2 else WALL)
                t.put(x, F, z, BASE)
        for y in (F + 8, F + 16, F + 24):
            t.put(tx, y, tz - 4, GLASS, **NOT_WET)
            t.put(tx - 4 if tx < CX else tx + 4, y, tz, GLASS, **NOT_WET)
        top = cone(t, tx, tz, TOP + 6, 5)
        flag(t, tx, top, tz, "blue")


def clear_air(t):
    """Air over the island and the bridge (so cloud terrain does not cut into the castle)."""
    cols = {(x, z) for (x, y, z) in t.blocks if y == F}
    for (x, z) in cols:
        for y in range(F + 1, H):
            if (x, y, z) not in t.blocks:
                t.put(x, y, z, AIR)


def castle():
    rng = random.Random(7707)
    t = Template(W, H, D)
    island(t, rng)
    bridge(t, rng)
    outer_wall(t)
    courtyard(t, rng)
    watchtower(t, 19, 19)
    watchtower(t, 37, 19)
    side_building(t, 6, 14, 14, "east", "storeroom")
    side_building(t, 48, 56, 48, "west", "service")
    keep_shell(t)
    grand_stairs(t)
    side_passage(t, 9, 11)
    side_passage(t, 51, 53)
    kitchen(t, rng)
    banquet(t, rng)
    corridor(t)
    antechamber(t)
    return_passage(t)
    keep_storeroom(t)
    guard_quarters(t)
    throne_room(t)
    rear_towers(t)
    clear_air(t)
    connect(t)
    t.save("cloud_king_castle")
    return t


if __name__ == "__main__":
    t = castle()
    names = [b[0] for b in t.blocks.values()]
    print("chests", names.count("minecraft:chest"), "entities", [e["nbt"]["id"] for e in t.entities])
