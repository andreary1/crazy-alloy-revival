#!/usr/bin/env python3
"""Builds the 1.0.0 "classics" structure templates: the Ogre House (Mystic Grove) and the Dwarven Base (Mushroom
Depths). Front = north (z 0) in template space; the game rotates the whole template when it places it.
Run: python3 tools/gen_stage12_structures.py   (requires nbtlib)

Ogre House (project owner's description): a habitable-trunk silhouette of dark logs and wood, moss and leaf layers on
the roof, a raised wooden section that smokes, root-like protrusions, a double door of dark wood with mossy stones, a
worn path, small rock formations and a little plank annex. Inside: wood floor, log walls, moss patches, pillars that
partly divide the room, bed, chest, crafting table, furnace, table, torches and a lantern, and a donkey. The Ogre waits
in the front yard (it is too tall for a 2-block door frame, so the double door stands open and three blocks high).

Dwarven Base: compact dark-wood houses with stepped roofs, a raised room on stilts with lanterns, a central campfire
with log seats, a rectangular farm crossed by a water channel and bordered with blue-green (warped) wood, an animal
pen, bluish-trunk trees, small mushrooms, red spotted patches and lantern posts along the paths. Template y 0 is the
cave floor; the whole box above it is air so the base always has headroom. No dwarves are placed (the brief does not
make them inhabitants); the Miner's Hat is in the chest of the room on stilts.
"""
import math
from nbtlib import Byte, Compound, List, Float, Double, Int, String
from gen_stage4_structures import Template, container, STAIR, NOT_WET, LEAVES
from gen_stage8_structures import fence, stepped_roof, connect, DARK, DLOG, DSTAIR, DSLAB, FENCE

AIR = "minecraft:air"


def ventity(t, eid, x, y, z, yaw=0.0, **extra):
    """A vanilla entity (Template.entity prefixes the mod namespace)."""
    nbt = Compound({"id": String(eid), "PersistenceRequired": Byte(1), "Rotation": List[Float]([Float(yaw), Float(0.0)])})
    nbt.update(extra)
    t.entities.append(Compound({"pos": List[Double]([Double(x), Double(y), Double(z)]),
                                "blockPos": List[Int]([Int(int(math.floor(x))), Int(int(y)), Int(int(math.floor(z)))]), "nbt": nbt}))


def door(t, x, y, z, facing, hinge, open_=False, wood="dark_oak"):
    for half, dy in (("lower", 0), ("upper", 1)):
        t.put(x, y + dy, z, f"minecraft:{wood}_door", facing=facing, half=half, hinge=hinge, open=str(open_).lower(), powered="false")


def chest(t, x, y, z, loot, facing):
    t.put(x, y, z, "minecraft:chest", nbt=container("chest", loot), facing=facing, type="single", **NOT_WET)


def lit_campfire(t, x, y, z):
    t.put(x, y, z, "minecraft:campfire", lit="true", signal_fire="false", facing="north", **NOT_WET)


# =============================================================================================== Ogre House
def ogre_house():
    W, H, D = 21, 14, 21
    cx, cz = 10, 10
    t = Template(W, H, D)
    dist = lambda x, z: math.hypot(x - cx, z - cz)
    INNER, OUTER = 4.3, 6.1
    # Clear a round plot (keeps the forest around it) and lay the ground.
    for x in range(W):
        for z in range(D):
            d = dist(x, z)
            if d <= 9.8:
                t.put(x, 0, z, "minecraft:grass_block", snowy="false")
                for y in range(1, H):
                    t.put(x, y, z, AIR)
            if 6.5 < d <= 9.8 and (x * 7 + z * 3) % 9 == 0:
                t.put(x, 0, z, "minecraft:coarse_dirt")
    # The trunk: a thick ring of dark logs (with some spruce) up to y 5, a wood floor inside.
    for x in range(W):
        for z in range(D):
            d = dist(x, z)
            if d <= INNER:
                t.put(x, 0, z, "minecraft:spruce_planks")
            elif d <= OUTER:
                for y in range(0, 6):
                    log = "minecraft:spruce_log" if (x * 5 + z * 3 + y) % 7 == 0 else DLOG
                    t.put(x, y, z, log, axis="y")
    # Roof: a dark plank cap overhanging the trunk, then moss and leaf layers, a little higher in the middle.
    for x in range(W):
        for z in range(D):
            d = dist(x, z)
            if d <= 6.9:
                t.put(x, 6, z, DARK)
            if d <= 6.0:
                t.put(x, 7, z, "minecraft:moss_block")
            elif d <= 7.2 and (x + z) % 2 == 0:
                t.put(x, 7, z, "minecraft:moss_carpet")
            if d <= 4.6:
                t.put(x, 8, z, "minecraft:azalea_leaves", **LEAVES)
            if d <= 2.6:
                t.put(x, 9, z, "minecraft:flowering_azalea_leaves", **LEAVES)
            if 6.0 < d <= 6.9 and (x * 3 + z) % 4 == 0:
                t.put(x, 5, z, "minecraft:azalea_leaves", **LEAVES)   # leaves hanging over the edge
    # The raised wooden section that smokes: a little plank box on the roof with a lit campfire on top.
    t.fill(12, 14, 8, 9, 11, 13, DARK)
    t.fill(12, 14, 7, 7, 11, 13, "minecraft:stripped_dark_oak_log", axis="y")
    t.put(13, 10, 12, "minecraft:campfire", lit="true", signal_fire="false", facing="north", **NOT_WET)
    for y in (11, 12, 13):
        t.put(13, y, 12, AIR)

    # Front (north) double door: two dark oak doors, open, with an opening three blocks high; mossy stones around it.
    for x in (9, 10):
        for z in (4, 5):
            for y in (1, 2, 3):
                t.put(x, y, z, AIR)
    # Facing south, the placer's left is east: the west door hinges right and the east door left, so the pair meets
    # in the middle as one double door (the hinges were the other way round, which left two loose doors).
    door(t, 9, 1, 5, "south", "right", open_=True)
    door(t, 10, 1, 5, "south", "left", open_=True)
    t.fill(9, 10, 4, 4, 4, 5, DLOG, axis="x")                     # lintel
    for x in (8, 11):
        for y in (1, 2, 3, 4):
            t.put(x, y, 4, "minecraft:mossy_cobblestone" if y < 4 else "minecraft:mossy_stone_bricks")
    t.put(8, 0, 3, "minecraft:mossy_cobblestone"); t.put(11, 0, 3, "minecraft:mossy_cobblestone")
    # Worn path out of the door.
    for z in range(0, 4):
        for x in (9, 10):
            t.put(x, 0, z, "minecraft:dirt_path" if (x + z) % 3 else "minecraft:coarse_dirt")
    t.put(8, 0, 1, "minecraft:coarse_dirt"); t.put(11, 0, 2, "minecraft:dirt_path")

    # Roots: thick horizontal logs sticking out at the base, with mangrove roots and rooted dirt around them.
    roots = [((4, 1, 6), "x", -1), ((16, 1, 7), "x", 1), ((3, 1, 13), "x", -1), ((17, 1, 14), "x", 1),
             ((7, 1, 17), "z", 1), ((12, 1, 17), "z", 1), ((6, 1, 3), "z", -1), ((14, 1, 3), "z", -1)]
    for (x, y, z), axis, s in roots:
        t.put(x, y, z, DLOG, axis=axis)
        nx, nz = (x + s, z) if axis == "x" else (x, z + s)
        if 0 <= nx < W and 0 <= nz < D:
            t.put(nx, 0, nz, "minecraft:rooted_dirt")
            t.put(nx, 1, nz, "minecraft:mangrove_roots", **NOT_WET)

    # Small rock formations in the yard.
    for (x, z, h, rock) in ((3, 4, 2, "minecraft:cobblestone"), (4, 4, 1, "minecraft:mossy_cobblestone"), (17, 3, 1, "minecraft:andesite"),
                            (18, 4, 2, "minecraft:mossy_cobblestone"), (2, 15, 1, "minecraft:cobblestone"), (15, 18, 1, "minecraft:andesite")):
        for y in range(1, h + 1):
            t.put(x, y, z, rock)
    t.put(4, 1, 5, "minecraft:cobblestone_slab", type="bottom", **NOT_WET)
    t.put(16, 1, 3, "minecraft:stone_button", face="floor", facing="north", powered="false")

    # Plank annex on the east side, entered from inside the trunk.
    t.fill(17, 20, 0, 0, 8, 12, "minecraft:spruce_planks")
    for x in range(17, 21):
        for z in range(8, 13):
            edge = x == 20 or z in (8, 12)
            for y in (1, 2, 3):
                t.put(x, y, z, "minecraft:spruce_planks" if edge else AIR)
            t.put(x, 4, z, "minecraft:spruce_slab", type="bottom", **NOT_WET)
    t.put(20, 2, 10, "minecraft:spruce_trapdoor", facing="east", half="bottom", open="true", powered="false", **NOT_WET)
    for y in (1, 2):
        t.put(15, y, 10, AIR); t.put(16, y, 10, AIR)
    t.put(19, 1, 9, "minecraft:barrel", nbt=container("barrel", "ogre_house"), facing="up", open="false")
    t.fill(18, 19, 1, 1, 11, 11, "minecraft:oak_log", axis="x")   # firewood
    t.put(19, 2, 11, "minecraft:oak_log", axis="x")

    # Inside: pillars partly dividing the room (front living space, back sleeping space).
    for x in (7, 13):
        for y in range(1, 6):
            t.put(x, y, 11, DLOG, axis="y")
    fence(t, 8, 1, 11); fence(t, 12, 1, 11)
    # Back: bed, chest, crafting table, furnace.
    t.put(8, 1, 12, "minecraft:red_bed", facing="south", part="foot", occupied="false")
    t.put(8, 1, 13, "minecraft:red_bed", facing="south", part="head", occupied="false")
    chest(t, 11, 1, 14, "ogre_house", "north")
    t.put(12, 1, 13, "minecraft:furnace", facing="north", lit="false")
    t.put(13, 1, 13, "minecraft:crafting_table")
    # Front: a table (fence + pressure plate) with two stump seats.
    fence(t, 7, 1, 8)
    t.put(7, 2, 8, "minecraft:dark_oak_pressure_plate", powered="false")
    t.put(7, 1, 7, "minecraft:oak_log", axis="y")
    t.put(7, 1, 9, "minecraft:oak_log", axis="y")
    # Moss patches on the floor.
    for (x, z) in ((9, 7), (10, 7), (12, 9), (9, 13), (10, 13), (6, 10), (13, 7)):
        t.put(x, 1, z, "minecraft:moss_carpet")
    # Light: a hanging lantern and wall torches on the log walls.
    t.put(10, 5, 9, "minecraft:lantern", hanging="true", **NOT_WET)
    t.put(6, 3, 12, "minecraft:wall_torch", facing="east")
    t.put(14, 3, 8, "minecraft:wall_torch", facing="west")
    t.put(10, 3, 14, "minecraft:wall_torch", facing="north")
    # Outside torches by the door.
    t.put(8, 3, 3, "minecraft:wall_torch", facing="north"); t.put(11, 3, 3, "minecraft:wall_torch", facing="north")

    # The donkey inside (free floor at the front right) and the Ogre in the front yard on the path.
    for p in ((11, 8), (12, 8), (11, 7), (12, 7)):
        for y in (1, 2):
            assert t.get(p[0], y, p[1]) == AIR, ("donkey spot blocked", p, y, t.get(p[0], y, p[1]))
    ventity(t, "minecraft:donkey", 11.9, 1.0, 7.9, yaw=200.0)
    for x in (9, 10):
        for z in (1, 2):
            for y in (1, 2, 3):
                assert t.get(x, y, z) == AIR, ("ogre spot blocked", x, y, z)
    t.entity("ogre", 10.0, 1.0, 1.6, yaw=180.0, FromStructure=Byte(1))
    connect(t)
    t.save("ogre_house")
    return t


# =============================================================================================== Dwarven Base
def dwarf_house(t, x0, z0, door_side):
    """A compact 5 x 5 dark wood house (x0..x0+4, z0..z0+4) with log corners, a stepped roof and a door east or west."""
    x1, z1 = x0 + 4, z0 + 4
    t.fill(x0, x1, 0, 0, z0, z1, DARK)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            corner = x in (x0, x1) and z in (z0, z1)
            edge = x in (x0, x1) or z in (z0, z1)
            for y in (1, 2, 3):
                if corner:
                    t.put(x, y, z, DLOG, axis="y")
                elif edge:
                    t.put(x, y, z, DARK)
    stepped_roof(t, x0 - 1, x1 + 1, z0 - 1, z1 + 1, 4, 3)
    mid = z0 + 2
    dx = x1 if door_side == "east" else x0
    door(t, dx, 1, mid, door_side, "left")
    t.put(x0 + 2, 2, z0, "minecraft:glass_pane", **NOT_WET)
    t.put(x0 + 2, 2, z1, "minecraft:glass_pane", **NOT_WET)
    ix = x0 + 1 if door_side == "east" else x1 - 1
    chest(t, ix, 1, z0 + 1, "dwarven_base", "south")
    t.put(ix, 1, z1 - 1, "minecraft:barrel", nbt=container("barrel", "dwarven_base"), facing="up", open="false")
    t.put(x0 + 2, 1, z1 - 1, "minecraft:crafting_table")
    t.put(x0 + 2, 1, z0 + 1, "minecraft:furnace", facing="south", lit="false")
    t.put(x0 + 2, 3, mid, "minecraft:lantern", hanging="true", **NOT_WET)


def lantern_post(t, x, z):
    fence(t, x, 1, z); fence(t, x, 2, z)
    t.put(x, 3, z, "minecraft:lantern", hanging="false", **NOT_WET)


def blue_tree(t, x, z, h=4):
    for y in range(1, h + 1):
        t.put(x, y, z, "minecraft:warped_stem", axis="y")
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if abs(dx) + abs(dz) <= 3:
                t.put(x + dx, h + 1, z + dz, "minecraft:warped_wart_block")
            if abs(dx) + abs(dz) <= 1:
                t.put(x + dx, h + 2, z + dz, "minecraft:warped_wart_block")
    t.put(x, h + 1, z, "minecraft:warped_stem", axis="y")


def dwarven_base():
    W, H, D = 33, 13, 29
    t = Template(W, H, D)
    # Cave floor: moss with rooted dirt and coarse dirt patches; the whole box above is open air (headroom).
    for x in range(W):
        for z in range(D):
            r = (x * 13 + z * 7 + (x * z) % 5) % 11
            t.put(x, 0, z, "minecraft:rooted_dirt" if r == 0 else "minecraft:coarse_dirt" if r in (3, 8) else "minecraft:moss_block")
            for y in range(1, H):
                t.put(x, y, z, AIR)
    # Paths (packed mud): a cross through the campfire, branches to the houses, the pen, the farm and the stilt room.
    def path(x0, x1, z0, z1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                t.put(x, 0, z, "minecraft:packed_mud")
    path(16, 17, 1, 27); path(1, 31, 14, 15)
    path(7, 15, 4, 4); path(7, 15, 20, 20); path(18, 26, 10, 10); path(18, 26, 24, 24)

    # Central campfire with log seats.
    lit_campfire(t, 16, 1, 14)
    t.put(16, 0, 14, "minecraft:packed_mud")
    for x in (15, 16, 17):
        t.put(x, 1, 11, "minecraft:stripped_dark_oak_log", axis="x")
        t.put(x, 1, 18, "minecraft:stripped_dark_oak_log", axis="x")
    for z in (13, 14, 15):
        t.put(12, 1, z, "minecraft:stripped_dark_oak_log", axis="z")
        t.put(20, 1, z, "minecraft:stripped_dark_oak_log", axis="z")

    # Two compact houses on the west side, doors facing the paths.
    dwarf_house(t, 2, 2, "east")
    dwarf_house(t, 2, 18, "east")

    # The room on stilts (south-east): four corner posts and a central post with a ladder, a platform at y 5, a small
    # room with windows and a stepped roof; lanterns hang under the platform.
    x0, x1, z0, z1 = 24, 28, 18, 22
    for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1), (26, z1)):
        for y in range(1, 5):
            t.put(x, y, z, DLOG, axis="y")
    t.fill(x0, x1, 5, 5, z0, z1, DARK)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            corner = x in (x0, x1) and z in (z0, z1)
            edge = x in (x0, x1) or z in (z0, z1)
            for y in (6, 7, 8):
                if corner:
                    t.put(x, y, z, DLOG, axis="y")
                elif edge:
                    t.put(x, y, z, "minecraft:glass_pane" if y == 7 and (x + z) % 2 == 0 else DARK, **(NOT_WET if y == 7 and (x + z) % 2 == 0 else {}))
    stepped_roof(t, x0 - 1, x1 + 1, z0 - 1, z1 + 1, 9, 3)
    for y in range(1, 6):
        t.put(26, y, z1 + 1, "minecraft:ladder", facing="south", **NOT_WET)
    t.put(26, 6, z1, AIR); t.put(26, 7, z1, AIR)
    chest(t, 26, 6, z0 + 1, "dwarven_base_lookout", "south")
    t.put(25, 6, z0 + 1, "minecraft:barrel", facing="up", open="false")
    t.put(26, 8, 20, "minecraft:lantern", hanging="true", **NOT_WET)
    for (x, z) in ((x0, 20), (x1, 20), (26, z0)):
        t.put(x, 4, z, "minecraft:lantern", hanging="true", **NOT_WET)

    # Farm (north-east): farmland crossed by a water channel, bordered with warped (blue-green) wood.
    fx0, fx1, fz0, fz1 = 20, 30, 2, 8
    crops = ["minecraft:wheat", "minecraft:carrots", "minecraft:potatoes", "crazyalloy_revival:onion_crop"]
    for x in range(fx0, fx1 + 1):
        for z in range(fz0, fz1 + 1):
            border = x in (fx0, fx1) or z in (fz0, fz1)
            if border:
                t.put(x, 0, z, "minecraft:warped_planks")
                t.put(x, 1, z, "minecraft:warped_slab", type="bottom", **NOT_WET)
            elif z == 5:
                t.put(x, 0, z, "minecraft:water", level="0")
            else:
                t.put(x, 0, z, "minecraft:farmland", moisture="7")
                t.put(x, 1, z, crops[{3: 0, 4: 1, 6: 2, 7: 3}[z]], age=str(7 - (x % 3)))
    # A gap in the border by the path so the farm can be walked into.
    t.put(fx0, 1, 4, AIR); t.put(fx0, 1, 6, AIR)

    # Animal pen (south-west of the campfire): fenced moss yard with a gate, sheep and chickens.
    px0, px1, pz0, pz1 = 8, 14, 21, 27
    for x in range(px0, px1 + 1):
        for z in range(pz0, pz1 + 1):
            if x in (px0, px1) or z in (pz0, pz1):
                fence(t, x, 1, z)
            else:
                t.put(x, 0, z, "minecraft:moss_block")
    t.put(11, 1, pz0, "minecraft:dark_oak_fence_gate", facing="north", in_wall="false", open="false", powered="false")
    t.put(13, 1, 26, "minecraft:hay_block", axis="y")
    t.put(9, 1, 26, "minecraft:water_cauldron", level="3")
    ventity(t, "minecraft:sheep", 10.5, 1.0, 23.5, yaw=30.0)
    ventity(t, "minecraft:sheep", 12.5, 1.0, 24.5, yaw=210.0, Color=Byte(7))
    ventity(t, "minecraft:chicken", 9.5, 1.0, 24.5, yaw=90.0)
    ventity(t, "minecraft:chicken", 11.5, 1.0, 25.5, yaw=0.0)
    ventity(t, "minecraft:chicken", 12.5, 1.0, 22.5, yaw=270.0)

    # Bluish-trunk trees.
    blue_tree(t, 10, 8); blue_tree(t, 30, 26, 5); blue_tree(t, 21, 26); blue_tree(t, 3, 26, 3)
    # Small mushrooms and red spotted patches on the floor.
    for i, (x, z) in enumerate(((8, 2), (13, 6), (19, 12), (23, 13), (29, 11), (5, 10), (9, 16), (22, 20), (30, 17), (1, 8), (14, 1), (31, 21))):
        if t.get(x, 1, z) == AIR and t.get(x, 0, z) not in ("minecraft:packed_mud",):
            t.put(x, 1, z, ["crazyalloy_revival:blue_mushroom", "crazyalloy_revival:purple_mushroom", "minecraft:red_mushroom",
                            "minecraft:brown_mushroom"][i % 4])
    for (x, z) in ((6, 11), (7, 11), (6, 12), (24, 6), (23, 13), (29, 13), (30, 13), (19, 26), (2, 9)):
        if t.get(x, 1, z) in (AIR, None) and t.get(x, 0, z) != "minecraft:packed_mud":
            t.put(x, 0, z, "minecraft:red_mushroom_block", up="true", down="true", north="true", south="true", east="true", west="true")
    # Lantern posts along the paths.
    for (x, z) in ((18, 3), (15, 8), (18, 20), (15, 25), (5, 16), (10, 13), (23, 16), (28, 13), (15, 3)):
        if t.get(x, 1, z) == AIR:
            lantern_post(t, x, z)
    connect(t)
    t.save("dwarven_base")
    return t


if __name__ == "__main__":
    ogre_house()
    dwarven_base()
