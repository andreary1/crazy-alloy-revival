#!/usr/bin/env python3
"""Builds the Cloud Dimension structure templates (0.9.0): the Cloud Arena and the Champion's Arena
(data/crazyalloy_revival/structure/cloud_arena.nbt and champion_arena.nbt).

Both are small ruins on a wide round platform: a thick, ragged cloud base (template layers 0-1) under a light stone
floor (layer 2). The structure type (CloudArenaStructure) lays layer 2 one block above the cloud terrain, or lets the
whole platform float where there is none.

Cloud Arena, 21 x 12 x 21 (the project owner's description): a light floor whose tones mark out the centre (smooth
quartz in the middle, a ring of polished diorite, calcite around it, quartz bricks at the rim), broken quartz pillars
and stretches of low wall around the sides with open gaps between them (the edges stay partly open, so the height and
the horizon can be seen), and clouds drifting through: cloud blocks over the pillar bases and in missing floor tiles.
Two taller pillars and a half-fallen arch mark the entrance (north). The centre is kept free for the fight; the
obstacles are along the sides. The reward is a chest in a small raised niche at the far end (south), up wide steps.
Two Cloud Fighters stand inside, ready (no challenge to start: the danger is just there).

Champion's Arena, 29 x 14 x 29: a wider platform with landmarks to read distances during the fight: rings in the floor
at 3 and 7 blocks from the centre (7 is how far the Champion's ground wave reaches) and a ring of twelve pillars near
the rim, a complete entrance arch, and a larger reward niche. One Cloud Fighter Champion stands in the middle.

Only the blocks of the structure and the air above its floor are written. Front = north (z 0).
Run: python3 tools/gen_stage10_structures.py   (requires nbtlib)
"""
import math
import random
from gen_stage4_structures import Template, container, STAIR, NOT_WET
from gen_stage8_structures import connect

CLOUD = "cloud_block"
SMOOTH = "minecraft:smooth_quartz"
DIORITE = "minecraft:polished_diorite"
CALCITE = "minecraft:calcite"
BRICKS = "minecraft:quartz_bricks"
PILLAR = "minecraft:quartz_pillar"
CHISELED = "minecraft:chiseled_quartz_block"
WALL = "minecraft:diorite_wall"
STAIRS = "minecraft:quartz_stairs"
SLAB = "minecraft:smooth_quartz_slab"


def dist(x, z, c):
    return math.hypot(x - c, z - c)


def platform(t, rng, c, radius):
    """Cloud base (layers 0-1), the floor (layer 2) and air over it."""
    for x in range(t.w):
        for z in range(t.d):
            d = dist(x, z, c)
            if d <= radius + 0.4:
                t.put(x, 1, z, CLOUD)
                if d <= radius - 1.0 + rng.random() * 1.2:
                    t.put(x, 0, z, CLOUD)
                for y in range(3, t.h):
                    t.put(x, y, z, "minecraft:air")
            elif d <= radius + 1.3 and rng.random() < 0.55:
                t.put(x, 1, z, CLOUD)          # ragged cloud edge around the floor


def floor(t, rng, c, radius, rings):
    """The stone floor; `rings` = list of (inner, outer, block) drawn over the base tone."""
    for x in range(t.w):
        for z in range(t.d):
            d = dist(x, z, c)
            if d > radius + 0.4:
                continue
            block = CALCITE
            if d >= radius - 0.8:
                block = BRICKS
            for inner, outer, b in rings:
                if inner <= d < outer:
                    block = b
            # A few missing tiles filled with drifting cloud (not in the middle, where the fight is).
            if d > 4.5 and rng.random() < 0.05:
                block = CLOUD
            t.put(x, 2, z, block)


def pillar(t, rng, x, z, height, broken=True):
    t.put(x, 3, z, CHISELED)
    for y in range(4, 3 + height):
        t.put(x, y, z, PILLAR, axis="y")
    if not broken:
        t.put(x, 3 + height, z, CHISELED)
    # Cloud around the base.
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        if rng.random() < 0.5 and t.get(x + dx, 3, z + dz) in (None, "minecraft:air"):
            t.put(x + dx, 3, z + dz, CLOUD)


def entrance(t, c, half, z, height, complete):
    """Two tall pillars either side of the way in, and an arch over them (only half of it if not complete)."""
    for x in (c - half, c + half):
        t.put(x, 3, z, CHISELED)
        for y in range(4, 3 + height):
            t.put(x, y, z, PILLAR, axis="y")
        t.put(x, 3 + height, z, CHISELED)
    top = 3 + height + 1
    span = range(c - half, c + half + 1) if complete else range(c - half, c + 1)
    for x in span:
        t.put(x, top, z, SMOOTH)
    if not complete:
        t.put(c + 1, top - 1, z, SLAB, type="top", **NOT_WET)   # the broken end hangs a little lower
    else:
        t.put(c, top + 1, z, CHISELED)


def niche(t, c, z_back, width, loot):
    """Raised dais at the south end with wide steps, a back wall and the reward chest in a recess."""
    half = width // 2
    for x in range(c - half - 1, c + half + 2):
        for z in range(z_back - 3, z_back + 1):
            t.put(x, 3, z, BRICKS)
        t.put(x, 3, z_back - 4, STAIRS, facing="south", **STAIR)          # wide steps up to the dais
    for x in range(c - half - 1, c + half + 2):
        for y in range(4, 7):
            if abs(x - c) <= 1 and y <= 5:
                continue                                                  # the recess
            t.put(x, y, z_back, BRICKS)
        t.put(x, 7, z_back, SLAB, type="bottom", **NOT_WET)
    t.put(c - 1, 6, z_back - 1, SLAB, type="top", **NOT_WET)
    t.put(c, 6, z_back - 1, SLAB, type="top", **NOT_WET)
    t.put(c + 1, 6, z_back - 1, SLAB, type="top", **NOT_WET)
    t.put(c, 4, z_back, "minecraft:chest", nbt=container("chest", loot), facing="north", type="single", **NOT_WET)
    t.put(c - 1, 4, z_back, CHISELED)
    t.put(c + 1, 4, z_back, CHISELED)
    for x in (c - half - 1, c + half + 1):
        t.put(x, 4, z_back - 3, PILLAR, axis="y")
        t.put(x, 5, z_back - 3, CHISELED)


def low_walls(t, rng, c, radius, skip_north, skip_south):
    """Short stretches of low wall around the sides, with gaps; none across the entrance or the niche."""
    for x in range(t.w):
        for z in range(t.d):
            d = dist(x, z, c)
            if not (radius - 1.4 <= d < radius - 0.6):
                continue
            angle = math.degrees(math.atan2(z - c, x - c))   # -90 = north
            if abs(angle + 90) < skip_north or abs(angle - 90) < skip_south:
                continue
            if (int((angle + 180) / 22) % 2 == 0) and rng.random() < 0.85 and t.get(x, 3, z) in (None, "minecraft:air"):
                t.put(x, 3, z, WALL)


# =============================================================================================== Cloud Arena
def cloud_arena():
    rng = random.Random(9001)
    W, H = 21, 12
    t = Template(W, H, W)
    c = 10
    platform(t, rng, c, 9.5)
    floor(t, rng, c, 9.5, [(0.0, 3.6, SMOOTH), (3.6, 4.6, DIORITE)])
    low_walls(t, rng, c, 9.5, 28, 30)
    # Broken pillars on the sides (east and west), leaving the middle open.
    for angle, h in ((-35, 4), (-145, 3), (0, 5), (180, 2), (35, 3), (145, 4)):
        a = math.radians(angle)
        pillar(t, rng, round(c + math.cos(a) * 7.0), round(c + math.sin(a) * 7.0), h)
    entrance(t, c, 3, 1, 6, complete=False)
    niche(t, c, 18, 4, "cloud_arena")
    # Clouds drifting through the ruin.
    for (x, y, z) in ((3, 3, 7), (4, 3, 7), (16, 3, 13), (17, 4, 12), (6, 7, 3), (14, 8, 2), (15, 8, 2), (4, 5, 15)):
        if t.get(x, y, z) in (None, "minecraft:air"):
            t.put(x, y, z, CLOUD)
    t.entity("cloud_fighter", c - 2.5, 3.0, c + 0.5, yaw=180.0)
    t.entity("cloud_fighter", c + 3.5, 3.0, c + 0.5, yaw=180.0)
    connect(t)
    t.save("cloud_arena")
    return t


# =============================================================================================== Champion's Arena
def champion_arena():
    rng = random.Random(9002)
    W, H = 29, 14
    t = Template(W, H, W)
    c = 14
    platform(t, rng, c, 13.5)
    # Landmarks: rings at 3 and 7 blocks (the reach of the ground wave), chiseled markers on the 7 ring.
    floor(t, rng, c, 13.5, [(0.0, 2.5, SMOOTH), (2.5, 3.5, DIORITE), (3.5, 6.5, SMOOTH), (6.5, 7.5, DIORITE)])
    for k in range(8):
        a = math.radians(k * 45)
        t.put(round(c + math.cos(a) * 7.0), 2, round(c + math.sin(a) * 7.0), CHISELED)
    low_walls(t, rng, c, 13.5, 20, 25)
    # Twelve pillars near the rim (not in front of the entrance or the niche); some broken.
    for k in range(12):
        angle = k * 30
        if angle in (270, 90):
            continue
        a = math.radians(angle)
        h = 6 if k % 3 == 0 else 3 + rng.randrange(3)
        pillar(t, rng, round(c + math.cos(a) * 11.0), round(c + math.sin(a) * 11.0), h, broken=k % 3 != 0)
    entrance(t, c, 3, 1, 7, complete=True)
    niche(t, c, 26, 6, "champion_arena")
    for (x, y, z) in ((5, 3, 9), (6, 3, 9), (22, 3, 18), (23, 4, 18), (8, 9, 4), (20, 9, 5), (5, 6, 20)):
        if t.get(x, y, z) in (None, "minecraft:air"):
            t.put(x, y, z, CLOUD)
    t.entity("cloud_fighter_champion", c + 0.5, 3.0, c + 0.5, yaw=180.0)
    connect(t)
    t.save("champion_arena")
    return t


if __name__ == "__main__":
    for t in (cloud_arena(), champion_arena()):
        print("chests", sum(1 for b in t.blocks.values() if b[0] == "minecraft:chest"), "entities", len(t.entities))
