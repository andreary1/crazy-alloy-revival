#!/usr/bin/env python3
"""1.0.0 textures, part 5: the Aero Gardens.

From the project owner's description: a bright, optimistic digital world. White buildings, cyan details, glossy
glass, vivid greens, crystal water, a deep blue sky; soft highlights and reflections everywhere (Frutiger Aero
spirit). Creatures: a glossy sky-blue dolphin with a white belly, small bright fish (yellow, blue with white
stripes, orange with a white band, white with blue spots), a translucent jellyfish with a glowing gel core, and a
round white assistant with a friendly screen face. Original art drawn in code; no pixels copied from anywhere.
Run by tools/gen_textures.py after the Alloy Armor textures.
"""
import math, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, save, blank, smooth_noise, T
from gen_mobs_v3 import paint
from gen_textures_v6 import spawn_egg
from gen_textures_v11 import img, mcmeta

rng = random.Random(1250)
NONE = lambda *a: None
WHITE = hexc("ffffff")
TILE = [hexc(c) for c in ("eef4f7", "f3f8fa", "f7fbfc", "e8f0f4")]
GROUT = hexc("c9d9e2")
CYAN, CYAN_L, CYAN_D = hexc("2fd3ef"), hexc("a8f2ff"), hexc("1596b8")
SKY, SKY_L, SKY_D = hexc("5ab8f2"), hexc("b5e3ff"), hexc("2f86f2")
LEAF = [hexc(c) for c in ("2fbf5a", "3fd36a", "55e27a", "7cf094", "a6f7b4")]
METAL = [hexc(c) for c in ("c9d3da", "d5dee4", "e0e7ec", "bcc7cf")]
SCREEN_D = hexc("10283a")
MODEL_DIR = "../../aero/client/"


def rgba(c, a):
    return (c[0], c[1], c[2], a)


def pick(pal, v):
    return pal[max(0, min(len(pal) - 1, int(v * len(pal))))]


def anim(frames, fn, rel, frametime):
    """Stacks frames vertically (16 x 16N) from fn(frame, x, y) and writes the .mcmeta."""
    im = blank(16, 16 * frames); px = im.load()
    for f in range(frames):
        for y in range(16):
            for x in range(16):
                c = fn(f, x, y)
                if c is not None:
                    px[x, f * 16 + y] = c
    save(im, rel + ".png")
    mcmeta(rel + ".png", frametime)


def gloss(c, x, y, w, h):
    """Soft top-left highlight, a little darker toward the bottom right."""
    t = (x / max(1, w - 1) + y / max(1, h - 1)) / 2
    c = mix(c, WHITE, max(0.0, 0.35 - t) * 0.8)
    return shade(c, 1.0 - max(0.0, t - 0.7) * 0.15)


# ================================================================== building blocks
def building():
    def tile(x, y):
        if x in (0, 15) or y in (0, 15):
            return GROUT
        c = TILE[(x * 7 + y * 3 + rng.randrange(2)) % 4]
        return gloss(c, x, y, 16, 16)
    save(img(tile), "block/aero_tile.png")

    def inlay(x, y):
        if x in (0, 15) or y in (0, 15):
            return GROUT
        if x in (2, 13) or y in (2, 13):
            if 2 <= x <= 13 and 2 <= y <= 13:
                return CYAN_L if (x + y) % 5 == 0 else CYAN
        return gloss(TILE[(x * 5 + y) % 4], x, y, 16, 16)
    save(img(inlay), "block/aero_tile_inlay.png")

    def metal(x, y):
        c = METAL[(y * 3 + (x // 4)) % 4]
        if y in (0, 15) or x in (0, 15):
            c = shade(c, 0.88)
        if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
            c = shade(c, 0.75)
        if y == 7:
            c = shade(c, 1.06)
        return c
    save(img(metal), "block/aero_metal.png")

    def lamp(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        if d < 5.5:
            return mix(hexc("fffef0"), CYAN_L, d / 6)
        if d < 6.6:
            return CYAN
        return gloss(TILE[(x + y) % 4], x, y, 16, 16) if 0 < x < 15 and 0 < y < 15 else GROUT
    save(img(lamp), "block/aero_lamp.png")

    def glass(x, y):
        if x in (0, 15) or y in (0, 15):
            return hexc("f4fbff")
        if x + y in (5, 6, 20) and 2 < x < 14:
            return rgba(WHITE, 170)                          # reflections
        return rgba(mix(hexc("bfeaff"), hexc("8fd6f5"), y / 15), 70)
    save(img(glass), "block/aero_glass.png")

    def bubble_lamp(x, y):
        if x in (0, 15) or y in (0, 15):
            return hexc("f4fbff")
        d = math.hypot(x - 7.5, y - 8)
        if d < 4.8:
            if (x, y) in ((6, 6), (6, 7), (7, 6)):
                return WHITE
            return rgba(mix(hexc("9ff5ff"), hexc("3fcaf0"), d / 5), 235)
        return rgba(hexc("c8f0ff"), 80)
    save(img(bubble_lamp), "block/bubble_lamp.png")


# ================================================================== nature
def nature():
    def log(x, y):
        base = hexc("eef2ee") if (x * 5 + y // 3) % 7 else hexc("dfe6e0")
        if (x * 3 + y * 11) % 23 == 0:
            base = hexc("9fb0a6")                            # small dark marks, like birch but softer
        if x in (0, 15):
            base = shade(base, 0.92)
        return base
    save(img(log), "block/aero_log.png")

    def log_top(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5))
        if d > 6.5:
            return hexc("e4ebe5")
        return hexc("f6efd8") if int(d) % 2 else hexc("eadfb8")
    save(img(log_top), "block/aero_log_top.png")

    n = smooth_noise(16, 1251, 3.0)

    def leaves(x, y):
        v = n[y][x]
        if v < 0.16 and (x + y) % 3 == 0:
            return None
        c = pick(LEAF, v)
        if (x * 7 + y * 5) % 19 == 0:
            c = mix(c, WHITE, 0.5)                           # glossy glints
        return c
    save(img(leaves), "block/aero_leaves.png")

    def sapling(x, y):
        if x == 7 and y >= 9:
            return hexc("e8eee8")
        for (cx, cy, r) in ((7, 6, 3.6), (4, 8, 2.2), (10, 8, 2.2)):
            if math.hypot(x - cx, y - cy) < r:
                return mix(LEAF[2], WHITE, 0.4) if x + y < cx + cy - 1 else LEAF[1]
        return None
    save(img(sapling), "block/aero_sapling.png")

    def pale_bloom(x, y):
        if x == 8 and y >= 9:
            return LEAF[0]
        if (x, y) in ((6, 12), (10, 11), (7, 12), (9, 11)):
            return LEAF[1]
        d = math.hypot(x - 8, y - 6)
        if d < 1.3:
            return CYAN
        if d < 4.2:
            ang = math.atan2(y - 6, x - 8)
            if math.cos(ang * 5) > -0.3:
                return hexc("ffffff") if d < 3 else hexc("e3f4fa")
        return None
    save(img(pale_bloom), "block/pale_bloom.png")

    def broadleaf(x, y):
        for (cx, cy, rx, ry, c) in ((5, 8, 3.2, 6.5, LEAF[1]), (11, 9, 3.0, 6.0, LEAF[2]), (8, 6, 2.5, 6.0, LEAF[3])):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 < 1:
                if abs(x - cx) < 0.6:
                    return mix(c, WHITE, 0.45)                # leaf vein, glossy
                return c
        return None
    save(img(broadleaf), "block/broadleaf.png")

    def crop(stage):
        def f(x, y):
            stem_top = 14 - 3 * stage
            if x in (4, 11) and y >= stem_top + 1:
                return LEAF[1]
            if stage >= 1 and (x, y) in ((3, stem_top + 3), (12, stem_top + 3), (5, stem_top + 4), (10, stem_top + 4)):
                return LEAF[3]
            if stage >= 2:
                for cx in (4, 11):
                    r = 1.5 if stage == 2 else 2.6
                    d = math.hypot(x - cx, y - (stem_top - 0.5))
                    if d < r:
                        if stage == 3 and d < 0.9:
                            return WHITE
                        return rgba(mix(CYAN_L, CYAN, d / r), 230)
            return None
        return f
    for s in range(4):
        save(img(crop(s)), f"block/bubble_bloom_stage{s}.png")


# ================================================================== systems
def systems():
    def flow(f, x, y):
        yy = (y + f) % 16                                   # scrolls toward the top: the flow direction
        wave = math.sin((x + yy * 0.5) * 0.9) * 0.5 + 0.5
        c = mix(hexc("5fd9f5"), hexc("3fb6ee"), wave)
        a = 150
        # Chevrons pointing along the flow.
        if (yy + abs(x - 7.5) // 1) % 8 == 0 and 3 <= x <= 12:
            c, a = hexc("e6fcff"), 215
        elif (x * 5 + yy * 3) % 29 == 0:
            c, a = WHITE, 200
        return rgba(c, a)
    anim(16, flow, "block/suspended_current", 2)

    def end(f, x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        ring = (d - f * 0.5) % 4
        c = mix(hexc("6fe0f8"), hexc("3fb6ee"), d / 11)
        if ring < 1.0:
            return rgba(hexc("e0fbff"), 200)
        return rgba(c, 150)
    anim(8, end, "block/suspended_current_end", 3)

    def field(f, x, y):
        shimmer = math.sin((y * 0.8 + f * 0.8) + math.sin(x * 0.7 + f * 0.4)) * 0.5 + 0.5
        c = mix(hexc("5ee8ff"), hexc("d8fbff"), shimmer)
        a = 110 + int(60 * shimmer)
        if (x * 7 + y * 3 + f * 5) % 31 == 0:
            return rgba(WHITE, 240)                          # sparkles
        if (y + f) % 4 == 0:
            a = min(255, a + 30)                             # scanlines
        return rgba(c, a)
    anim(16, field, "block/data_gateway", 2)

    def pad(up):
        def f(x, y):
            d = math.hypot(x - 7.5, y - 7.5)
            if 5.5 < d < 6.8:
                return CYAN
            if x in (0, 15) or y in (0, 15):
                return GROUT
            # Arrow: up points to the top of the texture (north), down points to the bottom.
            yy = y if up else 15 - y
            if 3 <= yy <= 7 and abs(x - 7.5) <= (yy - 3) + 0.5:
                return CYAN_L if yy < 7 else CYAN
            if 8 <= yy <= 12 and 6 <= x <= 9:
                return CYAN_L
            return gloss(TILE[(x + y) % 4], x, y, 16, 16)
        return f
    save(img(pad(True)), "block/transit_pad_up.png")
    save(img(pad(False)), "block/transit_pad_down.png")
    save(img(lambda x, y: CYAN if y == 13 else (GROUT if y == 15 else TILE[x % 4])), "block/transit_pad_side.png")

    def irrigation(cond):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return shade(METAL[0], 0.85)
            # Window onto the reservoir (top half) and an indicator (bottom).
            if 3 <= x <= 12 and 2 <= y <= 8:
                if x in (3, 12) or y in (2, 8):
                    return hexc("f4fbff")
                level = {"working": 4, "dry": 8, "missing_part": 5}[cond]
                if y >= level:
                    return hexc("3fb6ee") if (x + y) % 3 else hexc("8fe0ff")
                return hexc("dff3fb")
            if 5 <= x <= 10 and 10 <= y <= 13:
                if cond == "missing_part":
                    return hexc("2a2f35") if (x in (5, 10) or y in (10, 13)) else hexc("15181b")   # empty slot
                if x in (5, 10) or y in (10, 13):
                    return METAL[3]
                return {"working": hexc("4ce07a"), "dry": hexc("f2b53a")}[cond]
            return METAL[(x + y) % 4]
        return f
    for c in ("working", "dry", "missing_part"):
        save(img(irrigation(c)), f"block/irrigation_unit_{c}.png")
    save(img(lambda x, y: hexc("3fb6ee") if 4 <= x <= 11 and 4 <= y <= 11 and (x + y) % 4 else
             (hexc("f4fbff") if 3 <= x <= 12 and 3 <= y <= 12 else METAL[(x * y) % 4])), "block/irrigation_unit_top.png")

    def panel(on):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return hexc("f4fbff")
            if 2 <= x <= 13 and 2 <= y <= 9:
                if not on:
                    return SCREEN_D if (x + y) % 6 else hexc("1c3a50")
                if y == 3 and 3 <= x <= 12:
                    return CYAN_L
                if 5 <= y <= 8 and x in (4, 7, 10) or (5 <= y <= 8 and x in (5, 8, 11) and y >= 6):
                    return hexc("4ce07a")
                return hexc("1f6f9a")
            if 5 <= x <= 10 and 11 <= y <= 13:
                return hexc("15181b") if not on else hexc("2f7a3a")   # board slot (filled when online)
            return METAL[(x + y) % 4]
        return f
    save(img(panel(True)), "block/tower_control_panel_online.png")
    save(img(panel(False)), "block/tower_control_panel_offline.png")

    def terminal(x, y):
        # A white frame round a screen that shows the Techville room on the other side: concrete walls, a server
        # rack with blinking lights, the Gateway Computer and its green screen.
        if x in (0, 15) or y in (0, 15) or y == 14:
            return hexc("f4fbff")
        if x in (1, 14) or y == 1:
            return CYAN
        if 2 <= x <= 13 and 2 <= y <= 13:
            if y >= 11:
                return hexc("3d4246") if (x + y) % 2 else hexc("474c51")             # floor
            if 2 <= x <= 4 and 4 <= y <= 10:
                return hexc("1d2228") if (y % 2 or x == 3) else (hexc("4ce07a") if (x + y) % 3 else hexc("e04848"))  # rack
            if 7 <= x <= 11 and 6 <= y <= 10:
                if 8 <= x <= 10 and 7 <= y <= 8:
                    return hexc("7fd06a") if y == 8 else hexc("8fc8f0")             # gateway screen: field and sky
                return hexc("d9d4c4")                                                # gateway computer case
            return hexc("b8bcb4") if (x * 3 + y) % 7 else hexc("a9ada6")            # concrete wall
        return hexc("f4fbff")
    save(img(terminal), "block/return_terminal.png")
    save(img(lambda x, y: CYAN if y == 3 else METAL[(x + y) % 4]), "block/return_terminal_side.png")

    save(img(lambda x, y: rgba(CYAN_L, 210) if x in (0, 15) or y in (0, 15) else
             rgba(mix(hexc("6fe8ff"), hexc("2fc0ee"), (y % 4) / 4), 140 if (x + y) % 2 else 120)), "block/aero_barrier_closed.png")
    save(img(lambda x, y: rgba(CYAN_L, 90) if (x in (0, 15) or y in (0, 15)) and (x + y) % 2 == 0 else None), "block/aero_barrier_open.png")


# ================================================================== items
def items():
    def seeds(x, y):
        for (cx, cy) in ((6, 6), (10, 8), (7, 11)):
            d = math.hypot(x - cx, y - cy)
            if d < 1.8:
                return CYAN_L if d < 0.8 else CYAN
            if d < 2.4:
                return CYAN_D
        return None
    save(img(seeds), "item/bubble_bloom_seeds.png")

    def bloom(x, y):
        if x == 8 and 11 <= y <= 14:
            return LEAF[1]
        if (x, y) in ((7, 13), (9, 12), (6, 13), (10, 12)):
            return LEAF[2]
        d = math.hypot(x - 8, y - 6.5)
        if d < 4.6:
            if math.hypot(x - 6.5, y - 5) < 1.2:
                return WHITE
            return rgba(mix(CYAN_L, CYAN, d / 4.6), 240)
        if d < 5.3:
            return CYAN_D
        return None
    save(img(bloom), "item/bubble_bloom.png")

    def gel(x, y):
        # A glass bottle of translucent blue gel.
        if 6 <= x <= 9 and y <= 3:
            return hexc("c9a27a") if y <= 1 else hexc("dff3fb")              # cork and neck
        dx, dy = x - 7.5, y - 9.5
        d = math.hypot(dx / 5.0, dy / 5.5)
        if d < 1.0:
            if d > 0.85:
                return hexc("dff3fb")
            if (x, y) in ((5, 7), (5, 8), (6, 7)):
                return WHITE
            return rgba(mix(hexc("8ff0ff"), hexc("2fbcea"), d), 230)
        return None
    save(img(gel), "item/bubble_gel.png")

    spawn_egg("aero_dolphin", SKY, WHITE)
    spawn_egg("aero_fish", hexc("ffd23a"), hexc("2f86f2"))
    spawn_egg("bubble_glider", hexc("b8f0ff"), CYAN)
    spawn_egg("aero_assistant", hexc("f4fbff"), CYAN)


# ================================================================== creatures
def dolphin():
    def body_side(front_right):
        def f(x, y, w, h):
            c = SKY if y < h * 0.55 else hexc("f4fbff")
            if y == 0:
                c = SKY_L
            if abs(y - h * 0.55) < 0.6:
                c = mix(SKY, WHITE, 0.5)
            if (x + y * 3) % 17 == 0 and y < h * 0.5:
                c = mix(c, WHITE, 0.45)                       # glossy speckles
            return c
        return f

    def eye_side(front_at_right):
        def f(x, y, w, h):
            c = body_side(front_at_right)(x, y, w, h)
            ex = w - 2 if front_at_right else 1
            if x == ex and y == 2:
                return hexc("10283a")
            if x == ex and y == 1:
                return WHITE
            if y == h - 2 and ((front_at_right and x >= w - 3) or (not front_at_right and x <= 2)):
                return shade(c, 0.85)                         # a smile line
            return c
        return f
    top = lambda x, y, w, h: SKY_D if x == w // 2 else (mix(SKY, WHITE, 0.3) if (x + y) % 9 == 0 else SKY)
    belly = lambda x, y, w, h: hexc("f4fbff")
    painters = {
        "body": {"side": body_side(True), "top": top, "bottom": belly, "right": body_side(True), "left": body_side(False)},
        "head": {"side": body_side(True), "top": top, "bottom": belly, "right": eye_side(True), "left": eye_side(False),
                 "front": lambda x, y, w, h: SKY if y < 3 else hexc("f4fbff")},
        "snout": {"side": lambda x, y, w, h: SKY if y == 0 else hexc("f4fbff"), "top": lambda *a: SKY, "bottom": belly},
        "dorsal": {"side": lambda x, y, w, h: SKY_D if y > 0 else SKY, "top": lambda *a: SKY_D},
        "fin": {"side": lambda *a: SKY, "top": lambda x, y, w, h: SKY if y else SKY_L, "bottom": lambda *a: hexc("d8f0fb")},
        "tail": {"side": body_side(True), "top": top, "bottom": belly},
        "fluke": {"side": lambda *a: SKY_D, "top": lambda x, y, w, h: SKY if (x + y) % 5 else SKY_L, "bottom": lambda *a: hexc("d8f0fb")},
    }
    paint("aero_dolphin", MODEL_DIR + "AeroDolphinModel.java", 64, 64, painters)


def fish():
    variants = {
        "yellow": (hexc("ffd23a"), lambda x, y, w, h, c: shade(c, 1.1) if y == 0 else c, hexc("ffb21a")),
        "blue": (hexc("2f86f2"), lambda x, y, w, h, c: WHITE if x % 3 == 1 else c, hexc("1a5fc8")),
        "orange": (hexc("ff8a2a"), lambda x, y, w, h, c: WHITE if x in (2, 3) else c, hexc("e86a10")),
        "white": (hexc("f4fbff"), lambda x, y, w, h, c: hexc("2f86f2") if (x * 3 + y * 5) % 7 == 0 else c, hexc("8fd6f5")),
    }
    for name, (base, pattern, fin) in variants.items():
        def side(front_at_right, base=base, pattern=pattern):
            def f(x, y, w, h):
                c = pattern(x, y, w, h, base)
                if y == h - 1:
                    c = mix(c, WHITE, 0.4)
                ex = w - 2 if front_at_right else 1
                if x == ex and y == 1:
                    return hexc("10283a")
                return c
            return f
        painters = {
            "body": {"side": side(True), "right": side(True), "left": side(False), "top": lambda x, y, w, h, b=base: shade(b, 0.92),
                     "bottom": lambda *a: hexc("f4fbff"), "front": lambda x, y, w, h, b=base: b},
            "tail": {"side": lambda x, y, w, h, c=fin: rgba(c, 230) if (x + y) % 3 else rgba(mix(c, WHITE, 0.4), 230)},
            "dorsal": {"side": lambda x, y, w, h, c=fin: c},
        }
        paint(f"aero_fish_{name}", MODEL_DIR + "AeroFishModel.java", 32, 16, painters)


def glider():
    def bell(x, y, w, h):
        rim = y >= h - 2
        c = mix(hexc("d6f8ff"), hexc("8fe6ff"), y / max(1, h - 1))
        a = 120
        if rim:
            c, a = hexc("6fdcff"), 160
        if (x + y) % 7 == 0:
            c, a = WHITE, 170                                 # glossy streaks
        return rgba(c, a)

    def bell_top(x, y, w, h):
        d = math.hypot(x - w / 2 + 0.5, y - h / 2 + 0.5)
        if d < 2:
            return rgba(WHITE, 190)
        return rgba(mix(hexc("e6fbff"), hexc("9fe8ff"), d / (w / 2)), 130)

    core = lambda x, y, w, h: rgba(mix(hexc("8ff6ff"), hexc("3fd0f0"), (x + y) / (w + h)), 220)
    painters = {
        "bell": {"side": bell, "top": bell_top, "bottom": lambda *a: rgba(hexc("b8f0ff"), 90)},
        "rim": {"side": lambda x, y, w, h: rgba(hexc("7fe2ff"), 170), "top": lambda x, y, w, h: rgba(hexc("c8f6ff"), 110),
                "bottom": lambda x, y, w, h: rgba(hexc("9feaff"), 120)},
        "core": {"side": core},
        "filament": {"side": lambda x, y, w, h: rgba(hexc("bff4ff"), 170 - y * 8)},
        "arm": {"side": lambda x, y, w, h: rgba(mix(hexc("e6fbff"), hexc("7fe2ff"), y / max(1, h - 1)), 180 if x % 2 else 150)},
    }
    paint("bubble_glider", MODEL_DIR + "BubbleGliderModel.java", 64, 64, painters)
    glow = {k: {"side": NONE} for k in painters}
    glow["core"] = {"side": lambda x, y, w, h: hexc("c8ffff") if (x + y) % 3 else hexc("7ff4ff")}
    glow["rim"] = {"side": lambda x, y, w, h: hexc("8ff0ff") if x % 4 == 0 else None, "top": NONE, "bottom": NONE}
    paint("bubble_glider_eyes", MODEL_DIR + "BubbleGliderModel.java", 64, 64, glow)


def assistant():
    shell = hexc("f4fbff")

    def face(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return shell
        # Screen: dark glass with two round cyan eyes and a smile.
        if (x, y) in ((2, 3), (5, 3), (2, 2), (5, 2)):
            return CYAN_L
        if y == 5 and 2 <= x <= 5 or (y == 4 and x in (1, 6)):
            return CYAN
        return SCREEN_D
    head_side = lambda x, y, w, h: gloss(shell, x, y, w, h) if y != h - 2 else CYAN
    painters = {
        "head": {"side": head_side, "front": face, "top": lambda x, y, w, h: gloss(shell, x, y, w, h), "bottom": lambda *a: hexc("dbe7ee")},
        "antenna": {"side": lambda *a: hexc("c9d3da")},
        "bulb": {"side": lambda *a: CYAN_L},
        "ring": {"side": lambda x, y, w, h: CYAN if x % 3 else CYAN_L, "top": lambda x, y, w, h: rgba(CYAN_L, 255)},
        "hand": {"side": lambda x, y, w, h: gloss(shell, x, y, w, h)},
    }
    paint("aero_assistant", MODEL_DIR + "AeroAssistantModel.java", 64, 32, painters)
    glow = {k: {"side": NONE} for k in painters}
    glow["head"] = {"side": NONE, "front": lambda x, y, w, h: face(x, y, w, h) if face(x, y, w, h) in (CYAN, CYAN_L) else None}
    glow["bulb"] = {"side": lambda *a: CYAN_L}
    glow["ring"] = {"side": lambda x, y, w, h: CYAN_L if x % 3 == 0 else None, "top": NONE, "bottom": NONE}
    paint("aero_assistant_eyes", MODEL_DIR + "AeroAssistantModel.java", 64, 32, glow)


def transit_bubble():
    """Wrapped round the sphere: u is longitude, v latitude. Thin film with rainbow sheen and a bright highlight."""
    w, h = 64, 32
    im = blank(w, h); px = im.load()
    for y in range(h):
        for x in range(w):
            t = (x / w * 2 + y / h) % 1.0
            sheen = mix(mix(hexc("bff6ff"), hexc("f2c8ff"), max(0.0, math.sin(t * math.tau))), hexc("d8ffe0"), max(0.0, math.cos(t * math.tau)) * 0.5)
            a = 55 + int(30 * abs(math.sin(y / h * math.pi * 3)))
            # Highlight near the top, on one side.
            if 4 <= y <= 9 and 8 <= x <= 16:
                sheen, a = WHITE, 200 - abs(x - 12) * 15 - abs(y - 6) * 12
            px[x, y] = rgba(sheen, max(40, min(230, a)))
    save(im, "entity/transit_bubble.png")


def main():
    building(); nature(); systems(); items()
    dolphin(); fish(); glider(); assistant(); transit_bubble()


if __name__ == "__main__":
    main()
