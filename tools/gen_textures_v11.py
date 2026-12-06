#!/usr/bin/env python3
"""1.0.0 textures (Tech tab), part 1: Techville.

Palette from the project owner's description of Techville: grey metal, light concrete, bluish glass, cyan lights,
orange lights for damaged equipment.
Blocks: concrete (plain, cracked), metal floors (clean, rusty), asphalt and the road line, hazard floor, tech glass,
scrap pile, wired log (bark with cables grown in, copper cores in the rings), hanging cables, signal flower, wired
sapling, planter box (dry, watered), maintenance panel (working, sparking, broken), service lamp, charging station
(charge 0-4, broken), signal light (animated blink, off), signal tower control box (broken, wired, active).
Items: scrap metal, recovered cable, circuit board, sensor lens, energy cells, Maintenance Tool, energy pulse, eggs.
Creatures: Maintenance Robot, Gardener Robot, Security Drone (light band in blue, yellow and red), Scrap Crab in a
metal box, an old monitor or a computer case; glowing visors on their own layers.
Original art drawn in code; no pixels copied from anywhere.
Run by tools/gen_textures.py after gen_textures_v10c.
"""
import math, os, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, save, blank, smooth_noise, T
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg

rng = random.Random(1100)
NONE = lambda *a: None

METAL = [hexc(c) for c in ("6d747d", "7a828b", "868e97", "929aa3", "9fa6ae", "acb3ba")]
CONCRETE = [hexc(c) for c in ("aeaba3", "b8b5ad", "c1beb6", "c9c6be", "d1cec7", "d9d7d0")]
ASPHALT = [hexc(c) for c in ("2e3033", "34373a", "3a3d41", "404347", "474a4e")]
RUST = [hexc(c) for c in ("7a3e1f", "8f4c25", "a35a2c", "b46a36", "c27c44")]
GLASS, GLASS_L, GLASS_D = hexc("7fb2d6"), hexc("b9daf0"), hexc("5d8fb4")
CYAN, CYAN_L, CYAN_D = hexc("4ee6f0"), hexc("b8fbff"), hexc("1f9fb0")
ORANGE, ORANGE_L, ORANGE_D = hexc("ff8a2a"), hexc("ffc27a"), hexc("b85a14")
YELLOW, YELLOW_D = hexc("f2c230"), hexc("b68c18")
RED, RED_L, RED_D = hexc("e8352c"), hexc("ff9c8a"), hexc("8e1712")
BLUE, BLUE_L = hexc("3c7cf0"), hexc("a8c8ff")
DARK = hexc("24272b")
COPPER, COPPER_L = hexc("c3743f"), hexc("e8a070")
CABLE = [hexc("1d1f22"), hexc("2a2d31"), hexc("373b40")]
GREEN_SCREEN, GREEN_L = hexc("3fd07a"), hexc("b4f5c8")
WOOD, WOOD_L, WOOD_D = hexc("8a6a40"), hexc("a5814f"), hexc("644b2b")
SOIL, SOIL_D, SOIL_W = hexc("5a3f2a"), hexc("43301f"), hexc("3a2a1c")


def img(fn, w=16, h=16):
    im = blank(w, h); px = im.load()
    for y in range(h):
        for x in range(w):
            c = fn(x, y)
            if c is not None:
                px[x, y] = c
    return im


def noisy(pal, seed, x, y, n=None, j=0.08):
    v = n[y][x] + rng.uniform(-j, j) if n else rng.random()
    return pal[max(0, min(len(pal) - 1, int(v * len(pal))))]


def mcmeta(rel, frametime, frames=None):
    body = '{\n  "animation": {\n    "frametime": %d' % frametime
    if frames:
        body += ',\n    "frames": %s' % frames
    body += "\n  }\n}\n"
    with open(os.path.join(T, rel + ".mcmeta"), "w", encoding="utf-8") as fh:
        fh.write(body)


# ================================================================== building blocks
def concrete():
    n = smooth_noise(16, 1101)

    def base(x, y):
        c = noisy(CONCRETE, 0, x, y, n, 0.1)
        if (x, y) in ((3, 4), (11, 9), (6, 13), (13, 2)):
            c = shade(c, 0.86)                       # small pores
        if y == 15 or x == 15:
            c = shade(c, 0.92)                       # faint panel seam
        return c
    save(img(base), "block/techville_concrete.png")
    crack = {(2, 3), (3, 4), (4, 4), (5, 5), (6, 6), (6, 7), (7, 8), (8, 8), (9, 9), (10, 9), (11, 10), (12, 11), (12, 12),
             (13, 13), (7, 9), (6, 10), (5, 11), (5, 12), (9, 3), (10, 2), (8, 4), (8, 5), (7, 6)}
    save(img(lambda x, y: hexc("6f6c66") if (x, y) in crack else (shade(base(x, y), 0.9) if any(
        (x + dx, y + dy) in crack for dx, dy in ((1, 0), (0, 1))) else base(x, y))), "block/cracked_techville_concrete.png")


def metal_floor():
    def floor(x, y, rusty=False):
        c = METAL[2 + (x * 3 + y * 5) % 3]
        # Diamond tread plate.
        if (x + 2 * y) % 4 == 0 and (x // 2 + y) % 2 == 0:
            c = METAL[5]
        elif (x + 2 * y) % 4 == 1 and (x // 2 + y) % 2 == 0:
            c = METAL[0]
        if x in (0, 15) or y in (0, 15):
            c = shade(METAL[1], 0.9)
        if (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
            c = METAL[5]                             # rivets
        if rusty:
            r = rn[y][x]
            if r > 0.64:
                c = RUST[min(4, int((r - 0.64) * 14))]
            elif r > 0.56:
                c = mix(c, RUST[2], 0.45)
        return c
    save(img(floor), "block/metal_floor.png")
    rn = smooth_noise(16, 1102)
    save(img(lambda x, y: floor(x, y, True)), "block/rusty_metal_floor.png")


def asphalt():
    n = smooth_noise(16, 1103)
    base = lambda x, y: noisy(ASPHALT, 0, x, y, n, 0.18) if (x * 7 + y * 13) % 17 else hexc("5a5d61")
    save(img(base), "block/asphalt.png")
    # Dashed line along north-south: white dash from y 2 to 13, two pixels wide, slightly worn.
    paint_ = lambda x, y: (hexc("e8e6dc") if (x * 5 + y * 3) % 9 else hexc("c9c7bd")) if 7 <= x <= 8 and 2 <= y <= 13 else base(x, y)
    save(img(paint_), "block/asphalt_line.png")


def hazard_floor():
    def f(x, y):
        stripe = ((x + y) // 4) % 2 == 0
        c = YELLOW if stripe else DARK
        if (x * 11 + y * 7) % 13 == 0:
            c = shade(c, 0.85)                       # wear
        if x in (0, 15) or y in (0, 15):
            c = shade(METAL[1], 0.9)
        return c
    save(img(f), "block/hazard_floor.png")


def tech_glass():
    def f(x, y):
        if x in (0, 15) or y in (0, 15):
            return METAL[2] if (x + y) % 5 else METAL[4]
        if x == 1 or y == 1:
            return shade(METAL[1], 0.9)
        if x - y in (3, 4) or x - y in (-6, -7):
            return GLASS_L[:3] + (150,)              # reflections
        return GLASS[:3] + (110,)
    save(img(f), "block/tech_glass.png")


def scrap_pile():
    parts = [METAL[1], METAL[3], METAL[5], RUST[2], hexc("3a6f4a"), hexc("2d5f8a"), CABLE[1], COPPER, hexc("d9d4c4")]
    n = smooth_noise(16, 1104, 3.0)

    def f(x, y):
        k = int(n[y][x] * 31 + (x // 3) * 7 + (y // 2) * 5) % len(parts)
        c = parts[k]
        if (x + y * 3) % 7 == 0:
            c = shade(c, 0.7)
        if (x * 5 + y) % 11 == 0:
            c = shade(c, 1.2)
        return c
    save(img(f), "block/scrap_pile.png")


# ================================================================== cable growth
def wired_log():
    bark = [hexc(c) for c in ("4f3a24", "5c442a", "6a4f31", "785a38")]

    def side(x, y):
        c = bark[(x * 3 + (y // 3) * 5 + (1 if x % 4 == 0 else 0)) % 4]
        if x % 4 == 0:
            c = shade(c, 0.82)                       # bark grooves
        # Two cables grown into the bark, spiralling up.
        for off, col in ((0, CABLE[1]), (8, hexc("2a4a6a"))):
            cx = (y + off) % 16
            if x == cx or x == (cx + 1) % 16:
                c = col if x == cx else shade(col, 1.35)
        return c
    save(img(side), "block/wired_log.png")

    def top(x, y):
        r = math.hypot(x - 7.5, y - 7.5)
        if r > 7.0:
            return bark[1]
        if (x, y) in ((4, 5), (11, 9), (6, 11)):
            return COPPER_L                          # cut cable cores
        if (x, y) in ((5, 5), (11, 10), (6, 12), (4, 6)):
            return COPPER
        ring = int(r) % 2
        return hexc("b08a58") if ring else hexc("9a7647")
    save(img(top), "block/wired_log_top.png")


def plants():
    # Hanging cables: three dark cables of different lengths with a copper tip.
    def cables(x, y):
        for cx, length in ((4, 13), (8, 9), (11, 15)):
            sway = cx + (1 if y > length // 2 and cx == 8 else 0)
            if x == sway and y < length:
                return CABLE[(y // 3) % 3]
            if x == sway and y == length:
                return COPPER
        return None
    save(img(cables), "block/hanging_cables.png")

    # Signal flower: a cyan bell on a thin stem with two leaves.
    leaf, stem = hexc("4f8a3a"), hexc("3d6e2c")
    pts = {}
    for y in range(9, 16):
        pts[(8, y)] = stem
    for (x, y) in ((6, 12), (7, 11), (9, 13), (10, 12)):
        pts[(x, y)] = leaf
    bell = ["..CCC..", ".CLCCC.", "CCLCCCC", "CCCCCCD", "CDCCCDD", ".D.D.D."]
    for j, row in enumerate(bell):
        for i, ch in enumerate(row):
            if ch != ".":
                pts[(5 + i, 2 + j)] = {"C": CYAN, "L": CYAN_L, "D": CYAN_D}[ch]
    pts[(8, 8)] = hexc("fff2a0")
    save(img(lambda x, y: pts.get((x, y))), "block/signal_flower.png")

    # Wired sapling: a little oak with a cable coiled round its stem.
    leaves = [hexc("3f7f2f"), hexc("4f9a3a"), hexc("63b14a")]
    def sap(x, y):
        if 3 <= y <= 8 and abs(x - 8) + abs(y - 5) <= 4 + (x + y) % 2:
            return leaves[(x * 3 + y) % 3]
        if 8 <= y <= 15 and x == 8:
            return WOOD_D
        if 9 <= y <= 15 and x in (7, 9) and (y + (x == 9)) % 3 == 0:
            return CABLE[2]
        return None
    save(img(sap), "block/wired_sapling.png")


def planter_box():
    def side(x, y):
        if y in (0, 1):
            return WOOD_L if y == 0 else WOOD
        if y == 15 or x in (0, 15):
            return WOOD_D
        c = WOOD if (y // 5) % 2 == 0 else shade(WOOD, 0.92)
        if y % 5 == 1:
            c = WOOD_D                               # plank seams
        return c
    save(img(side), "block/planter_box_side.png")
    save(img(lambda x, y: WOOD_D if x in (0, 15) or y in (0, 15) else WOOD), "block/planter_box_bottom.png")
    n = smooth_noise(16, 1105)

    def top(x, y, wet=False):
        if x in (0, 15) or y in (0, 15):
            return WOOD_L
        c = SOIL if n[y][x] > 0.45 else SOIL_D
        if wet:
            c = shade(SOIL_W, 0.9 + n[y][x] * 0.2)
            if (x * 7 + y * 3) % 19 == 0:
                c = hexc("7d6a5a")                  # glistening drops
        return c
    save(img(top), "block/planter_box_top.png")
    save(img(lambda x, y: top(x, y, True)), "block/planter_box_top_watered.png")


# ================================================================== machines
def cabinet(x, y):
    if x in (0, 15) or y in (0, 15):
        return METAL[0]
    if x in (1, 14) or y in (1, 14):
        return METAL[4]
    if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        return METAL[5]
    return METAL[2] if (x + y) % 6 else METAL[3]


def maintenance_panel():
    save(img(lambda x, y: hexc("4a5058") if 5 <= y <= 10 and x % 3 == 1 and 2 < x < 13 else cabinet(x, y)), "block/maintenance_panel_side.png")

    def front(state):
        def f(x, y):
            if 3 <= x <= 12 and 3 <= y <= 8:      # screen
                if state == "working":
                    return GREEN_L if (y == 5 and x in range(4, 10)) or (y == 7 and x in range(4, 8)) else GREEN_SCREEN if y != 3 else shade(GREEN_SCREEN, 0.8)
                if state == "sparking":
                    return ORANGE_L if (x + y) % 4 == 0 else ORANGE if (x * y) % 3 else ORANGE_D
                return hexc("1a1c1f") if not ((x - 4) in (y - 3, 8 - y)) else hexc("53585e")   # dark, cracked
            if y == 11 and 4 <= x <= 11:          # status lights row
                if state == "working":
                    return CYAN if x % 2 == 0 else shade(METAL[1], 0.8)
                if state == "sparking":
                    return ORANGE if x % 3 == 0 else shade(METAL[1], 0.8)
                return shade(METAL[1], 0.7)
            if 12 <= y <= 13 and x in (5, 6, 9, 10):
                return DARK                          # switches
            return cabinet(x, y)
        return f
    for s in ("working", "sparking", "broken"):
        save(img(front(s)), f"block/maintenance_panel_front_{s}.png")


def service_lamp():
    save(img(lambda x, y: METAL[0] if y in (0, 15) or x in (0, 15) else (METAL[4] if (x + y) % 4 == 0 else METAL[2])), "block/service_lamp_top.png")
    cols = {"working": (CYAN, CYAN_L, CYAN_D), "sparking": (ORANGE, ORANGE_L, ORANGE_D), "broken": (hexc("3a3e44"), hexc("4a4f56"), hexc("2c2f33"))}
    for s, (c, l, d) in cols.items():
        def f(x, y, c=c, l=l, d=d, s=s):
            if y < 3 or y >= 9:
                return METAL[1]
            if x % 5 == 2:
                return METAL[3]                      # cage bars
            if s == "broken" and (x, y) in ((6, 5), (7, 6), (8, 5), (9, 7)):
                return hexc("6b7076")
            return l if y == 4 else (d if y == 8 else c)
        save(img(f), f"block/service_lamp_side_{s}.png")


def charging_station():
    save(img(lambda x, y: hexc("4a5058") if 3 <= x <= 12 and 3 <= y <= 12 and (x + y) % 2 == 0 else
             (CYAN_D if 2 <= x <= 13 and y in (2, 13) else cabinet(x, y))), "block/charging_station_base.png")
    save(img(lambda x, y: hexc("3a3f46") if x % 4 == 0 and 3 < y < 12 else cabinet(x, y)), "block/charging_station_side.png")
    # The screen face of the terminal: uv 2..14 x 0..14 is used. Bars from the bottom up.
    def screen(charge, broken):
        def f(x, y):
            if not (4 <= x <= 11 and 2 <= y <= 11):
                if y == 13 and 6 <= x <= 9:
                    return CYAN if not broken and charge > 0 else hexc("3a3e44")   # dock light
                return cabinet(x, y)
            if x in (4, 11) or y in (2, 11):
                return DARK
            if broken:
                return RED if (x - 5) in (y - 3, 8 - (y - 3)) else hexc("1a1c1f")
            bar = (10 - y) // 2                      # 0 (bottom) .. 3 (top) plus the cap row
            lit = bar < charge
            if (10 - y) % 2 == 1:
                return hexc("1a1c1f")
            return (CYAN_L if bar == charge - 1 else CYAN) if lit else hexc("2b3036")
        return f
    for c in range(5):
        save(img(screen(c, False)), f"block/charging_station_screen_{c}.png")
    save(img(screen(0, True)), "block/charging_station_screen_broken.png")


def signal_light():
    save(img(lambda x, y: METAL[1] if (x + y) % 3 else METAL[3]), "block/signal_light_base.png")

    def glass(on, bright=1.0):
        def f(x, y):
            if x in (5, 10) or y in (8, 13) or (5 <= x <= 10 and 5 <= y <= 10 and False):
                return METAL[2]
            if on:
                return mix(RED, RED_L, max(0.0, 0.6 - math.hypot(x - 7.5, y - 10.5) / 6) * bright) if bright > 0.3 else RED_D
            return hexc("5a2622") if (x + y) % 3 else hexc("6e302a")
        return f
    save(img(glass(False)), "block/signal_light_off.png")
    # Lit: 2 frames (bright, dim) with a long bright frame, so it blinks.
    sheet = Image.new("RGBA", (16, 32))
    sheet.paste(img(glass(True, 1.0)), (0, 0))
    sheet.paste(img(glass(True, 0.1)), (0, 16))
    save(sheet, "block/signal_light_on.png")
    mcmeta("block/signal_light_on.png", 1, '[{"index": 0, "time": 20}, {"index": 1, "time": 20}]')


def signal_tower_control():
    save(img(cabinet), "block/signal_tower_control_side.png")
    save(img(lambda x, y: METAL[4] if (x // 4 + y // 4) % 2 else METAL[2]), "block/signal_tower_control_top.png")

    def front(stage):
        def f(x, y):
            if 2 <= x <= 13 and 2 <= y <= 10:
                if stage == "broken":
                    if x in (2, 13) or y in (2, 10):
                        return METAL[0]
                    if (x, y) in ((5, 5), (6, 6), (6, 7), (9, 4), (9, 5), (10, 6), (7, 8), (8, 8)):
                        return COPPER if (x + y) % 2 else RED   # torn wires
                    return hexc("191b1e")
                if stage == "wired":
                    if 4 <= x <= 11 and 4 <= y <= 8:
                        return hexc("2f7a3a") if (x + y) % 3 else hexc("d8b64a")   # new board, no power
                    return hexc("191b1e")
                # active: a schematic map with lit points
                if x in (2, 13) or y in (2, 10):
                    return CYAN_D
                if (x, y) in ((5, 4), (10, 8)):
                    return ORANGE_L
                if (x, y) == (7, 6):
                    return CYAN_L
                return hexc("0f3a44") if (x % 3 and y % 3) else hexc("1e6a78")
            if y == 12 and 3 <= x <= 12:
                return (CYAN if stage == "active" else (YELLOW_D if stage == "wired" else shade(METAL[1], 0.7))) if x % 3 == 0 else METAL[1]
            return cabinet(x, y)
        return f
    for s in ("broken", "wired", "active"):
        save(img(front(s)), f"block/signal_tower_control_front_{s}.png")


# ================================================================== items
def items():
    def sprite(rows, pal, name):
        im = blank(); px = im.load()
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != ".":
                    px[x, y] = pal[ch]
        save(im, f"item/{name}.png")
    sprite(["................", "................", "......kk........", ".....kLMk.......", "....kLMMMkk.....",
            "...kLMMDMMMk....", "..kLMRMMMDMk....", "..kMMRRMMMMMk...", "...kMMMMDMMMk...", "...kDMMMMMMDk...",
            "....kDDMMMDk....", ".....kkDDDk.....", ".......kkk......", "................", "................", "................"],
           {"k": hexc("3b3f45"), "L": METAL[5], "M": METAL[3], "D": METAL[1], "R": RUST[2]}, "scrap_metal")
    sprite(["................", "..........CC....", ".........k..k...", "........k....k..", ".......k.....k..",
            "......k.....k...", ".....k.....k....", "....k.....k.....", "...k.....k......", "..k.....k.......",
            ".k.....k........", "Ck....k.........", "C.kkkk..........", "................", "................", "................"],
           {"k": CABLE[1], "C": COPPER_L}, "recovered_cable")
    sprite(["................", "................", "..kkkkkkkkkkkk..", "..kGGGGGGGGGGk..", "..kGyyGGgGGGGk..",
            "..kGGyGgggGCGk..", "..kGGyyyGgGGGk..", "..kGBBGGyGGGGk..", "..kGBBGGyyyyGk..", "..kGGGGGGGGyGk..",
            "..kGCGGgggGGGk..", "..kGGGGGGGGGGk..", "..kkkkkkkkkkkk..", "...y.y.y.y.y....", "................", "................"],
           {"k": hexc("1e4d28"), "G": hexc("2f7a3a"), "g": hexc("4fae5a"), "y": hexc("d8b64a"), "B": DARK, "C": COPPER}, "circuit_board")
    sprite(["................", "................", ".....kkkkkk.....", "....kMMMMMMk....", "...kMbbbbbbMk...",
            "..kMbBBBBBBbMk..", "..kMbBLLBBBbMk..", "..kMbBLBBBBbMk..", "..kMbBBBBBBbMk..", "..kMbBBBBBBbMk..",
            "...kMbbbbbbMk...", "....kMMMMMMk....", ".....kkkkkk.....", "................", "................", "................"],
           {"k": hexc("2a2d31"), "M": METAL[3], "b": hexc("1d3f66"), "B": hexc("3c7cf0"), "L": BLUE_L}, "sensor_lens")

    def cell(full):
        fill_ = CYAN if full else hexc("2b3036")
        hi = CYAN_L if full else hexc("3a4048")
        rows = ["................", "......kkkk......", "......kCCk......", ".....kkkkkk.....", ".....kMFFMk.....",
                ".....kMHFMk.....", ".....kMFFMk.....", ".....kMFFMk.....", ".....kMFFMk.....", ".....kMFFMk.....",
                ".....kMFFMk.....", ".....kMFFMk.....", ".....kkkkkk.....", "................", "................", "................"]
        sprite(rows, {"k": hexc("2a2d31"), "C": COPPER, "M": METAL[3], "F": fill_, "H": hi}, "energy_cell" if full else "empty_energy_cell")
    cell(True); cell(False)
    sprite(["................", "...........kk...", "..........kYYk..", ".........kYDDk..", "........kYDk....",
            ".......kMMk.....", "......kMMk......", ".....kMMk.......", "....kHHk........", "...kHHk.........",
            "..kHCk..........", "..kCk...........", "...k............", "................", "................", "................"],
           {"k": hexc("2a2d31"), "Y": YELLOW, "D": YELLOW_D, "M": METAL[4], "H": ORANGE_D, "C": CYAN}, "maintenance_tool")
    sprite(["................", "................", "................", "................", "......cccc......",
            ".....cCLLCc.....", "....cCLWWLCc....", "....cLWWWWLc....", "....cLWWWWLc....", "....cCLWWLCc....",
            ".....cCLLCc.....", "......cccc......", "................", "................", "................", "................"],
           {"c": CYAN_D[:3] + (170,), "C": CYAN, "L": CYAN_L, "W": hexc("ffffff")}, "energy_pulse")
    spawn_egg("maintenance_robot", METAL[3], CYAN)
    spawn_egg("gardener_robot", hexc("e6e2d6"), hexc("4f9a3a"))
    spawn_egg("security_drone", hexc("3a3f46"), BLUE)
    spawn_egg("scrap_crab", RUST[2], METAL[4])


# ================================================================== creatures
def plated(base, seam=None):
    seam = seam or shade(base, 0.72)
    def f(x, y, w, h):
        if y == 0 and h > 2:
            return shade(base, 1.12)
        if y == h - 1 and h > 2:
            return seam
        if w > 4 and x in (0, w - 1):
            return shade(base, 0.9)
        return base if (x * 3 + y * 5) % 9 else shade(base, 0.95)
    return f


def maintenance_robot():
    body, accent = hexc("8e959e"), YELLOW

    def torso_front(x, y, w, h):
        if y in (0, h - 1):
            return shade(body, 0.75)
        if 2 <= x <= 5 and 2 <= y <= 4:
            return DARK if not (x in (3, 4) and y == 3) else CYAN   # chest status light
        if y == 6 and x % 2 == 0:
            return accent                            # hazard tape strip
        if y == 6:
            return DARK
        return plated(body)(x, y, w, h)

    def head_front(x, y, w, h):
        return hexc("2b2f35") if 1 <= y <= 3 else plated(body)(x, y, w, h)
    painters = {
        "torso": {"side": plated(body), "front": torso_front, "back": plated(shade(body, 0.92))},
        "plate": {"side": plated(accent, YELLOW_D)},
        "pack": {"side": lambda x, y, w, h: ORANGE_D if (x, y) == (2, 2) else plated(shade(body, 0.85))(x, y, w, h)},
        "head": {"side": plated(body), "front": head_front, "top": fill(shade(body, 1.1))},
        "visor": {"side": fill(CYAN_D), "front": lambda x, y, w, h: CYAN_L if x in (1, 3) else CYAN},
        "antenna": {"side": fill(METAL[5]), "top": fill(ORANGE)},
        "arm": {"side": plated(shade(body, 0.95)), "top": fill(accent)},
        "collar": {"side": fill(DARK)},
        "welder": {"side": fill(METAL[1]), "bottom": fill(ORANGE_L)},
        "finger": {"side": fill(METAL[1])},
        "leg": {"side": plated(shade(body, 0.85))},
        "foot": {"side": fill(hexc("3a3f46")), "top": fill(hexc("4a5058"))},
    }
    paint("maintenance_robot", "MaintenanceRobotModel.java", 64, 64, painters)
    glow = {k: {"side": NONE} for k in painters}
    glow["visor"] = {"side": fill(CYAN_D), "front": lambda x, y, w, h: CYAN_L if x in (1, 3) else CYAN}
    glow["torso"] = {"side": NONE, "front": lambda x, y, w, h: CYAN if (x in (3, 4) and y == 3) else None}
    glow["antenna"] = {"side": NONE, "top": fill(ORANGE)}
    paint("maintenance_robot_eyes", "MaintenanceRobotModel.java", 64, 64, glow)


def gardener_robot():
    shell, green = hexc("e6e2d6"), hexc("4f9a3a")

    def shell_side(x, y, w, h):
        if y == 2 and x % 2 == 0:
            return green                             # a green stripe of leaf marks
        if y == h - 1:
            return hexc("8c887c")
        return plated(shell)(x, y, w, h)
    painters = {
        "shell": {"side": shell_side, "top": plated(shell), "bottom": fill(hexc("6e6a60"))},
        "dome": {"side": fill(GLASS_D), "top": lambda x, y, w, h: GLASS_L if x - y in (1, 2) else GLASS},
        "visor": {"side": fill(CYAN_D), "front": lambda x, y, w, h: CYAN_L if x in (1, 4) else CYAN},
        "tank": {"side": lambda x, y, w, h: hexc("6fb4e8") if y >= 2 else hexc("b8dcf4"), "top": fill(METAL[3])},
        "cap": {"side": fill(green)},
        "armseg": {"side": plated(METAL[3])},
        "blades": {"side": fill(METAL[5])},
        "nozzle": {"side": fill(hexc("3a6f9a"))},
        "wheel": {"side": lambda x, y, w, h: DARK if (x + y) % 3 else hexc("4a4f56")},
    }
    paint("gardener_robot", "GardenerRobotModel.java", 64, 64, painters)
    glow = {k: {"side": NONE} for k in painters}
    glow["visor"] = painters["visor"]
    paint("gardener_robot_eyes", "GardenerRobotModel.java", 64, 64, glow)


def security_drone():
    body = hexc("3a3f46")

    def core_front(x, y, w, h):
        if y == h - 1:
            return shade(body, 0.7)
        if 2 <= x <= 5 and y == 1:
            return hexc("5a6068")                    # a vent
        return body if (x + y) % 5 else shade(body, 1.15)
    band_grey = hexc("8e959e")
    painters = {
        "core": {"side": core_front, "top": fill(shade(body, 1.1)), "bottom": fill(shade(body, 0.8))},
        "top": {"side": fill(hexc("596069")), "top": lambda x, y, w, h: hexc("6a727c") if (x + y) % 2 else hexc("596069")},
        "band": {"side": lambda x, y, w, h: band_grey if x % 3 else hexc("6a727c")},
        "lens": {"side": fill(DARK), "bottom": lambda x, y, w, h: hexc("8090a0") if (x, y) == (1, 1) else hexc("15171a")},
        "strut": {"side": fill(hexc("4a5058"))},
        "pod": {"side": plated(hexc("4a5058")), "top": fill(hexc("2b2f35"))},
        "blade": {"side": fill(hexc("9fa6ae"))},
    }
    paint("security_drone", "SecurityDroneModel.java", 64, 32, painters)
    for name, (c, l) in {"blue": (BLUE, BLUE_L), "yellow": (YELLOW, hexc("fff0a0")), "red": (RED, RED_L)}.items():
        glow = {k: {"side": NONE} for k in painters}
        glow["band"] = {"side": lambda x, y, w, h, c=c, l=l: l if x % 3 == 1 else c, "top": NONE, "bottom": NONE}
        glow["lens"] = {"side": NONE, "bottom": lambda x, y, w, h, c=c, l=l: l if (x, y) == (1, 1) else c}
        paint(f"security_drone_eyes_{name}", "SecurityDroneModel.java", 64, 32, glow)


def scrap_crab():
    shell_body = hexc("b4572a")

    def legs(x, y, w, h):
        return shade(shell_body, 0.85) if x % 2 else shell_body

    def crab_parts():
        return {
            "body": {"side": plated(shell_body), "front": lambda x, y, w, h: hexc("7a3418") if y == 2 and x % 2 else shell_body},
            "clawarm": {"side": plated(shell_body)},
            "pincer": {"side": plated(hexc("c9693a")), "front": fill(hexc("e8d6b8"))},
            "jaw": {"side": fill(hexc("a4502a"))},
            "stalk": {"side": fill(shade(shell_body, 0.9))},
            "eye": {"side": lambda x, y, w, h: DARK if y == 0 else hexc("f2f2e8"), "front": lambda x, y, w, h: DARK if x == 1 and y == 1 else hexc("f2f2e8")},
            "legr": {"side": legs}, "legl": {"side": legs},
        }

    def metal_box(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return METAL[1]
        if y == h // 2:
            return METAL[0]                          # lid seam
        if (x, y) in ((1, 1), (w - 2, 1)):
            return METAL[5]
        return RUST[2] if rust[(y * 3 + x) % 16][(x * 5) % 16] > 0.62 else METAL[3]
    rust = smooth_noise(16, 1106)

    def monitor_front(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1) or y == h - 2:
            return hexc("d9d4c4")                    # beige frame
        if (x - 1) in (y - 1, y) and x < w - 2:
            return hexc("7a8a8a")                    # crack across the screen
        return hexc("2a3a3a") if (x + y) % 4 else hexc("344848")

    def beige(x, y, w, h):
        if y in (0, h - 1):
            return hexc("b8b2a0")
        return hexc("d9d4c4") if (x * 3 + y) % 7 else hexc("cbc5b3")

    def case_front(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return hexc("2b2f35")
        if y in (2, 4) and 1 <= x <= w - 2:
            return hexc("4a5058")                    # drive bays
        if (x, y) == (w - 2, h - 3):
            return ORANGE                            # a dead power light, still orange
        return hexc("3a3f46")

    def case_side(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return hexc("2b2f35")
        if 3 <= y <= h - 3 and x % 2 == 0 and 2 <= x <= w - 3:
            return hexc("1a1c1f")                    # vent slots
        return hexc("3a3f46")
    shells = {
        "metal_box": {"box": {"side": metal_box, "top": metal_box}},
        "monitor": {"monitor": {"side": beige, "front": monitor_front, "top": beige}},
        "computer_case": {"case": {"side": case_side, "front": case_front, "top": fill(hexc("2b2f35"))}},
    }
    for name, shell in shells.items():
        painters = crab_parts() | shell
        keep = set(painters)
        paint(f"scrap_crab_{name}", "ScrapCrabModel.java", 64, 64, painters, only=lambda k, keep=keep: k in keep)


def main():
    concrete(); metal_floor(); asphalt(); hazard_floor(); tech_glass(); scrap_pile()
    wired_log(); plants(); planter_box()
    maintenance_panel(); service_lamp(); charging_station(); signal_light(); signal_tower_control()
    items()
    maintenance_robot(); gardener_robot(); security_drone(); scrap_crab()


if __name__ == "__main__":
    main()
