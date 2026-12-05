#!/usr/bin/env python3
"""0.9.0 part 2 textures for Crazy Alloy: Revival: life in the Cloud Dimension.

Blocks: Updraft Vent (animated rising swirl on top), Charged Cloud (grey-violet cloud with yellow sparks), Storm Node
(quiet / charging / about to strike), Cloud Cushion, Cloud Carpet, Cloud Condenser (cobalt casing, glass chamber
showing the water level; idle, working with moving vapour, full).
Items: Cloud Fiber, Storm Shard, Gale Core, Cloud-Lined Boots, three spawn eggs.
Creatures: Cloud Fighter and Champion (128x64): puffy white muscles, grey shading, a frown under heavy brows, a
whirlwind of rings for legs; the Champion has darker storm patches and a gold-yellow band. Cloud Dog (64x64): long
white cords, eyes hidden, small grey paws; a storm-grey version for charged clouds.
Armor: Cloud-Lined Boots layer (64x32, vanilla humanoid layout).
Original art drawn in code from the project owner's written descriptions; no pixels copied from anywhere.
Run by tools/gen_textures.py after gen_textures_v10.
"""
import math, os, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, art, save, blank, smooth_noise, box, T
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg

rng = random.Random(1010)
NONE = lambda *a: None
WHITE = hexc("ffffff")


def mcmeta(rel, frametime=2, interpolate=True):
    with open(os.path.join(T, rel + ".mcmeta"), "w", encoding="utf-8") as fh:
        fh.write('{\n  "animation": {\n    "frametime": %d,\n    "interpolate": %s\n  }\n}\n'
                 % (frametime, "true" if interpolate else "false"))


def cloud_px(pal, seed_a, seed_b):
    n1, n2 = smooth_noise(16, seed_a), smooth_noise(16, seed_b)
    out = [[None] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            v = 0.65 * n1[y][x] + 0.35 * n2[y][x] + rng.uniform(-0.06, 0.06)
            out[y][x] = pal[max(0, min(len(pal) - 1, int(v * len(pal))))]
    return out


CLOUD = [hexc(c) for c in ("d6e0ec", "e2eaf3", "edf2f8", "f5f8fc", "fbfdff", "ffffff")]
STORM = [hexc(c) for c in ("5b5f78", "686d88", "767b96", "8489a3", "9297b0", "a2a7be")]
SPARK, SPARK_L = hexc("ffd84a"), hexc("fff6b8")
COBALT, COBALT_D, COBALT_L = hexc("3a5fb0"), hexc("26407a"), hexc("6f93dd")


def to_img(rows):
    im = blank(); px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rows[y][x]
    return im


# ================================================================== blocks
def updraft_vent():
    # Side: cloud with a faint ring of lighter vents near the top.
    rows = cloud_px(CLOUD, 201, 202)
    for x in range(16):
        rows[0][x] = shade(rows[0][x], 0.93)
        if x % 4 == 1:
            rows[2][x] = hexc("c9dcf2")
    save(to_img(rows), "block/updraft_vent_side.png")
    # Top: 16 frames, a light-blue opening with white streaks spiralling outwards (air rising).
    frames = 16
    sheet = Image.new("RGBA", (16, 16 * frames)); px = sheet.load()
    for f in range(frames):
        rot = -f / frames * math.tau
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = math.hypot(dx, dy); a = math.atan2(dy, dx)
                if r > 7.2:
                    c = CLOUD[2 + (x * 7 + y * 3) % 3]
                elif r > 6.0:
                    c = hexc("c4d6ec")                               # rim of the opening
                else:
                    arm = math.cos(3 * (a - rot) - r * 0.9)
                    c = mix(hexc("9cc8f2"), hexc("dff0ff"), max(0.0, 1 - r / 6.0))
                    if arm > 0.6:
                        c = mix(c, WHITE, 0.75)
                    elif arm > 0.3:
                        c = mix(c, WHITE, 0.35)
                px[x, f * 16 + y] = c
    save(sheet, "block/updraft_vent_top.png")
    mcmeta("block/updraft_vent_top.png")


def charged_cloud():
    rows = cloud_px(STORM, 211, 212)
    for (x, y) in ((3, 4), (4, 5), (5, 5), (6, 6), (11, 10), (12, 11), (12, 12), (9, 2), (2, 12), (13, 3)):
        rows[y][x] = SPARK if (x + y) % 3 else SPARK_L
    save(to_img(rows), "block/charged_cloud.png")


def storm_node():
    # A dark crystal knot set in storm cloud; its veins brighten as it charges.
    base = cloud_px(STORM, 221, 222)
    for name, glow in (("storm_node", 0.0), ("storm_node_charging", 0.55), ("storm_node_charged", 1.0)):
        im = blank(); px = im.load()
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = max(abs(dx), abs(dy)) + 0.4 * min(abs(dx), abs(dy))
                c = base[y][x]
                if r < 5.2:
                    c = mix(hexc("2b2d45"), hexc("43476a"), (x + y) % 3 / 2)
                    vein = (x == 7 or x == 8 or y == 7 or y == 8 or abs(dx) == abs(dy))
                    if vein:
                        c = mix(hexc("6a6f99"), SPARK, glow)
                    if r < 1.6:
                        c = mix(hexc("8a8fc0"), SPARK_L, glow)
                elif r < 6.0:
                    c = hexc("1f2033")
                px[x, y] = c
        save(im, f"block/{name}.png")


def cushion_and_carpet():
    soft = [hexc(c) for c in ("e6ecf6", "eef3fa", "f5f8fd", "fbfcff", "ffffff")]
    top = cloud_px(soft, 231, 232)
    for i in range(16):                                                # quilted tufts
        for j in (3, 11):
            top[j][i] = shade(top[j][i], 0.95)
            top[i][j] = shade(top[i][j], 0.95)
    for (x, y) in ((3, 3), (11, 3), (3, 11), (11, 11)):
        top[y][x] = hexc("c9d4e6")
    save(to_img(top), "block/cloud_cushion_top.png")
    side = cloud_px(soft, 233, 234)
    for x in range(16):
        side[0][x] = side[15][x] = hexc("d4dceb")                      # stitched seams
        if x % 2 == 0:
            side[1][x] = side[14][x] = hexc("c6cfe0")
    save(to_img(side), "block/cloud_cushion_side.png")
    carpet = cloud_px(soft, 235, 236)
    for x in range(16):
        for y in range(16):
            if (x + y) % 8 == 0:
                carpet[y][x] = shade(carpet[y][x], 0.95)
    save(to_img(carpet), "block/cloud_carpet.png")


def casing(seed):
    rows = [[None] * 16 for _ in range(16)]
    n = smooth_noise(16, seed)
    for y in range(16):
        for x in range(16):
            c = mix(COBALT_D, COBALT, 0.5 + 0.5 * n[y][x])
            if x in (0, 15) or y in (0, 15):
                c = hexc("1c2f5c")
            elif x in (1, 14) or y in (1, 14):
                c = COBALT_L if (x + y) % 5 else hexc("b9c6dd")
            rows[y][x] = c
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        rows[y][x] = hexc("c8d0de")                                    # rivets
    return rows


def condenser():
    top = casing(241)
    for y in range(5, 11):                                             # intake grille
        for x in range(4, 12):
            top[y][x] = hexc("15233f") if y % 2 else hexc("8fa6cf")
    save(to_img(top), "block/cloud_condenser_top.png")
    side = casing(242)
    for y in range(3, 13):                                             # a pipe down the side
        side[y][7] = hexc("aab6c8"); side[y][8] = hexc("7c889c")
    save(to_img(side), "block/cloud_condenser_side.png")

    WATER, WATER_L = hexc("2f6fe0"), hexc("6fa5ff")
    GLASS = hexc("cfe3ee")

    def front(level, vapour_phase=None, full=False):
        rows = casing(243)
        for y in range(3, 13):
            for x in range(3, 13):
                c = mix(GLASS, hexc("a9c4d6"), 0.25 if (x - y) % 7 else 0.0)
                if x in (3, 12) or y in (3, 12):
                    c = hexc("1c2f5c")
                rows[y][x] = c
        # Water fills from the bottom: level 0..3 -> 0, 3, 5, 8 rows (full shows 8 and a bright gauge).
        h = 8 if full else (0, 3, 5, 7)[level]
        for y in range(12 - h, 12):
            for x in range(4, 12):
                rows[y][x] = WATER_L if y == 12 - h else (WATER if (x + y) % 4 else shade(WATER, 1.1))
        if vapour_phase is not None:                                   # vapour drifting down into the chamber
            for x in range(4, 12):
                for y in range(4, 12 - h):
                    if (y + vapour_phase + x // 3) % 4 == 0 and (x + vapour_phase) % 3:
                        rows[y][x] = WHITE
        gauge = hexc("4be36b") if full else (hexc("f2c037") if vapour_phase is not None else hexc("6d7486"))
        rows[1][7] = rows[1][8] = gauge                                # status light
        return rows

    for level in range(3):
        save(to_img(front(level)), f"block/cloud_condenser_front_idle_{level}.png")
        sheet = Image.new("RGBA", (16, 64)); px = sheet.load()
        for f in range(4):
            rows = front(level, vapour_phase=f)
            for y in range(16):
                for x in range(16):
                    px[x, f * 16 + y] = rows[y][x]
        save(sheet, f"block/cloud_condenser_front_working_{level}.png")
        mcmeta(f"block/cloud_condenser_front_working_{level}.png", frametime=5, interpolate=False)
    save(to_img(front(3, full=True)), "block/cloud_condenser_front_full.png")


# ================================================================== items
def items():
    w, l, g, d = "w", "l", "g", "d"
    save(art([
        "................",
        "................",
        "......ww........",
        "....wwllw.......",
        "...wlwwwlw..w...",
        "..wl.wlw.lwwlw..",
        "..w..wlww.wlw...",
        ".wl.wl.lw..lw...",
        ".w..w..wlw..w...",
        ".g.wl...wlw.g...",
        "...w....g.lw....",
        "...g......wl....",
        "...........g....",
        "................",
        "................",
        "................",
    ], {"w": hexc("f4f7fc"), "l": hexc("dbe3ef"), "g": hexc("b8c3d6")}), "item/cloud_fiber.png")
    save(art([
        "................",
        "........k.......",
        ".......kyk......",
        "......kyYk......",
        "......kyYyk.....",
        ".....kyYYk......",
        ".....kyYk.......",
        "....kyYYyk......",
        "....kkyYYyk.....",
        "......kyYYk.....",
        "......kyYk......",
        ".....kyYk.......",
        ".....kyk........",
        ".....kk.........",
        "................",
        "................",
    ], {"k": hexc("3b3d5c"), "y": SPARK, "Y": SPARK_L}), "item/storm_shard.png")
    save(art([
        "................",
        ".....kkkkkk.....",
        "...kkwwllwwkk...",
        "..kwwlbbbblwwk..",
        "..kwlbBBBBblwk..",
        ".kwlbBwwwwBblwk.",
        ".kwlbBwbbwBblwk.",
        ".kwlbBwbBwBblwk.",
        ".kwlbBwbBwBblwk.",
        ".kwlbBwwbBBblwk.",
        ".kwlbBBBBBbblwk.",
        "..kwlbbbbbblwk..",
        "..kwwllllllwwk..",
        "...kkwwwwwwkk...",
        ".....kkkkkk.....",
        "................",
    ], {"k": hexc("5a6b8c"), "w": WHITE, "l": hexc("d7e6f6"), "b": hexc("8cc3f0"), "B": hexc("4f97de")}),
        "item/gale_core.png")
    save(art([
        "................",
        "................",
        "...wwwww........",
        "..wlwwlww.......",
        "...iiiiiw.......",
        "...isssiw.......",
        "...iiiii........",
        "...isssi........",
        "...iiiii........",
        "...iiiiiiii.....",
        "...isssssiiii...",
        "..wwiiiiiiiiiw..",
        "..wlwwlwwlwwlw..",
        "...wwwwwwwwww...",
        "................",
        "................",
    ], {"w": hexc("f6f9fd"), "l": hexc("d5deeb"), "i": hexc("a9b0bd"), "s": hexc("7d8594")}),
        "item/cloud_lined_boots.png")
    spawn_egg("cloud_fighter", hexc("eef2f8"), hexc("7d8aa3"))
    spawn_egg("cloud_fighter_champion", hexc("7d8399"), hexc("ffd84a"))
    spawn_egg("cloud_dog", hexc("f4f2ea"), hexc("b9b3a3"))


# ================================================================== creatures
def fighter(champion):
    label = "cloud_fighter_champion" if champion else "cloud_fighter"
    pal = [hexc(c) for c in ("dfe6f0", "e9eef6", "f2f5fa", "fafcff")]
    if champion:
        pal = [hexc(c) for c in ("c3c9d8", "cfd5e2", "dbe0ea", "e6eaf2")]
    patch = smooth_noise(32, 251 if champion else 252)
    SH, SH_D = hexc("b9c4d6"), hexc("98a5bc")
    STORMP = hexc("6b7090")

    def puff(x, y, w, h):
        c = pal[(x * 5 + y * 3 + rng.randrange(3)) % 4]
        if h > 3 and y >= h - 1:
            c = SH
        if champion and patch[(y * 3) % 32][(x * 2 + w) % 32] > 0.68:
            c = mix(c, STORMP, 0.55)
        return c

    def chest_front(x, y, w, h):
        if x in (w // 2 - 1, w // 2) and 1 < y < h - 1:
            return SH                                                   # the chest split
        if y == 4 and 2 <= x <= w - 3 and x not in (w // 2 - 1, w // 2):
            return SH                                                   # under the pecs
        return puff(x, y, w, h)

    def belly_front(x, y, w, h):
        if (x in (3, 6) and y in (1, 3)) or (x in (4, 5) and y in (1, 3)):
            return SH if (x + y) % 2 else puff(x, y, w, h)              # abs
        return puff(x, y, w, h)

    def face(x, y, w, h):
        if y == 5 and x in (1, 2, 5, 6):
            return hexc("26304a") if x in (2, 5) else hexc("4a5672")    # small fierce eyes
        if y == 6 and x in (1, 6):
            return SH
        if y == 7 and 2 <= x <= 5:
            return SH_D                                                 # grim mouth
        return puff(x, y, w, h)

    def brows(x, y, w, h):
        return SH_D if (y == 1 or x in (0, 7) or (x in (3, 4) and y == 0)) else SH

    def tuft(x, y, w, h):
        return puff(x, y, w, h) if y > 0 or (x * 7 + w) % 3 else None

    def ring(level):
        tone = [hexc(c) for c in ("f2f6fb", "e1e9f3", "cad7e8", "b5c4da")][level]
        def f(x, y, w, h):
            swirl = (x + y * 2 + level) % 5 == 0
            c = mix(tone, WHITE, 0.6) if swirl else tone
            if champion and (x + y) % 6 == 0:
                c = mix(c, STORMP, 0.4)
            return c
        return {"side": f, "top": f, "bottom": fill(shade(tone, 0.85))}

    def knuckles(x, y, w, h):
        return SH if (x % 2 == 1 and y < 3) else puff(x, y, w, h)

    BAND, BAND_D = hexc("e6b83a"), hexc("a77a1c")
    painters = {
        "chest": {"side": puff, "front": chest_front, "back": puff, "top": puff, "bottom": fill(SH)},
        "belly": {"side": puff, "front": belly_front, "back": puff, "top": puff, "bottom": fill(SH)},
        "head": {"side": puff, "front": face, "back": puff, "top": puff, "bottom": fill(SH)},
        "brows": brows,
        "tuft": {"side": tuft, "top": puff, "bottom": NONE, "front": tuft, "back": tuft},
        "upper_arm": {"side": puff, "bottom": fill(SH)},
        "shoulder": {"side": puff, "top": puff, "bottom": fill(SH)},
        "forearm": {"side": puff, "bottom": fill(SH)},
        "fist": {"side": puff, "front": knuckles, "bottom": knuckles, "top": puff},
        "ring0": ring(0), "ring1": ring(1), "ring2": ring(2), "ring3": ring(3),
        "band": {"side": lambda x, y, w, h: BAND_D if y in (0, h - 1) else (BAND if x % 3 else hexc("fff0a8")),
                 "top": NONE, "bottom": NONE},
    }
    paint(label, "CloudFighterModel.java", 128, 64, painters)


def dog(charged):
    label = "cloud_dog_charged" if charged else "cloud_dog"
    if charged:
        cord_pal = [hexc(c) for c in ("6c718b", "7b809a", "898ea8", "999eb6")]
    else:
        cord_pal = [hexc(c) for c in ("e8e4d8", "f1eee5", "f8f6f0", "ffffff")]
    gap = shade(cord_pal[0], 0.8)

    strand = {}
    def cords(x, y, w, h):
        # Vertical cords: each 2-pixel column is one cord with its own tone, a dark seam between cords,
        # and small twists (lighter pixels) down its length.
        if x % 3 == 2:
            return gap if (y + x) % 4 else cord_pal[0]                  # seams between the cords
        tone, off = strand.setdefault((w, h, x // 3), (rng.randrange(1, 4), rng.randrange(4)))
        c = cord_pal[tone]
        if (y + off) % 4 == 0 and x % 3 == 0:
            c = cord_pal[max(0, tone - 1)]                              # twist shadow
        if charged and rng.random() < 0.04:
            c = SPARK
        return c

    def cord_hang(x, y, w, h):
        if y == h - 1 and x == 1:
            return None                                                 # ragged tips
        return gap if y == h - 1 else cords(x, y, w, h)

    def snout_front(x, y, w, h):
        return hexc("2a2a30") if y == 0 and x == 1 else cords(x, y, w, h)  # the only visible feature: the nose

    PAW = hexc("8a8f9c") if not charged else hexc("4b4f63")
    def paw(x, y, w, h):
        return cords(x, y, w, h) if y < 3 else PAW

    painters = {
        "core": {"side": cords, "bottom": fill(gap)},
        "mop": {"side": cord_hang, "top": cords, "bottom": NONE},
        "cord": {"side": cord_hang, "top": cords, "bottom": fill(gap)},
        "head": {"side": cords, "front": cords, "bottom": fill(gap)},
        "snout": {"side": cords, "front": snout_front, "bottom": fill(gap)},
        "head_mop": {"side": cord_hang, "top": cords, "bottom": NONE},
        "face_cord": {"side": cord_hang, "bottom": fill(gap)},
        "paw": {"side": paw, "top": cords, "bottom": fill(PAW)},
    }
    paint(label, "CloudDogModel.java", 64, 64, painters)


def boots_armor():
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    IRON, IRON_D = hexc("a9b0bd"), hexc("7d8594")
    def side(x, y, w, h):
        if y < 6:
            return None
        if y in (6, 7):
            return hexc("f6f9fd") if (x + y) % 3 else hexc("d5deeb")   # cloud cuff
        return IRON_D if y == h - 1 or (x + y) % 5 == 0 else IRON
    box(im, 0, 16, 4, 12, 4, side, top=NONE, bottom=fill(IRON_D))
    save(im, "entity/equipment/humanoid/cloud_lined.png")


def main():
    updraft_vent(); charged_cloud(); storm_node(); cushion_and_carpet(); condenser(); items()
    fighter(False); fighter(True); dog(False); dog(True); boots_armor()


if __name__ == "__main__":
    main()
