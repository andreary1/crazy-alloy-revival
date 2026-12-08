#!/usr/bin/env python3
"""1.0.0 textures, part 6: the Corrupted Sector.

Damaged versions of the Aero Gardens (from the project owner's description): dark ground with patches of
oversaturated grass, rigid grid squares and stripes, white turned grey, cyan details now glowing violet, magenta or
red; dark trees with magenta crowns; flowers cycling through a few colours. Creatures: a small dark virus with magenta
circuit lines, a segmented Glitch with offset cyan/magenta edges, a box-shaped Duplicator with a pulsing core (its
copies hollow and dim), a plated Hungry Archive, a tall light-plated Quarantine Sentinel with dark stains, a
horizontal visor and amber/red lights, and the Administrator: white plates with dark containment strips, a cyan core
and an orange warning visor. Original art drawn in code; no pixels copied from anywhere.
Run by tools/gen_textures.py after the Aero Gardens textures (or alone: python3 tools/gen_textures_corrupted.py).
"""
import math, random
from gen_textures_v2 import hexc, shade, mix, save, blank, smooth_noise
from gen_mobs_v3 import paint
from gen_textures_v11 import img

rng = random.Random(1260)
NONE = lambda *a: None
WHITE = hexc("ffffff")
BLACK = hexc("0a0610")
GROUND = [hexc(c) for c in ("1c1428", "221930", "281d38", "2f2240")]
GRASS = [hexc(c) for c in ("2fe858", "3dff6a", "7aff3a", "b8ff3a")]
GREY = [hexc(c) for c in ("9a98a6", "a4a2b0", "aeacba", "908e9c")]
GROUT = hexc("5e5a6e")
MAGENTA, MAGENTA_L = hexc("e040ff"), hexc("f4a8ff")
VIOLET, VIOLET_D = hexc("8a3aff"), hexc("4a1aa0")
RED, AMBER, CYAN = hexc("ff3050"), hexc("ffb030"), hexc("40e0ff")
DARK = hexc("2a2236")
MODEL_DIR = "../../corrupt/client/"


def rgba(c, a):
    return (c[0], c[1], c[2], a)


def pick(pal, v):
    return pal[max(0, min(len(pal) - 1, int(v * len(pal))))]


# ================================================================== ground and building
def ground():
    n = smooth_noise(16, 1261, 3.0)

    def soil(x, y):
        c = pick(GROUND, n[y][x])
        if (x * 7 + y * 13) % 29 == 0:
            c = VIOLET_D
        return c
    save(img(soil), "block/corrupted_soil.png")

    def turf_top(x, y):
        c = shade(pick(GROUND, n[x][y]), 1.1)
        # A rigid grid line every 8 pixels, sometimes broken.
        if (x % 8 == 0 or y % 8 == 0) and (x * 3 + y) % 11:
            c = mix(c, VIOLET, 0.35)
        if (x * 5 + y * 3) % 17 == 0:
            c = GRASS[0]
        return c
    save(img(turf_top), "block/corrupted_turf_top.png")

    def turf_side(x, y):
        if y < 3 - (x % 3 == 0):
            return shade(pick(GROUND, n[x][y]), 1.15) if (x + y) % 5 else mix(GROUND[3], VIOLET, 0.4)
        return soil(x, y)
    save(img(turf_side), "block/corrupted_turf_side.png")

    def grass_top(x, y):
        c = pick(GRASS, n[y][x])
        if (x + y * 2) % 9 == 0:
            c = mix(c, WHITE, 0.4)                    # oversaturated glare
        if x % 8 == 0 and y % 2 == 0:
            c = shade(c, 0.7)
        return c
    save(img(grass_top), "block/oversaturated_grass_top.png")

    def grass_side(x, y):
        if y < 4 - (x % 4 == 1):
            return pick(GRASS, n[x][y])
        return soil(x, y)
    save(img(grass_side), "block/oversaturated_grass_side.png")

    def grid(x, y):
        if x % 4 == 0 or y % 4 == 0:
            return MAGENTA if (x // 4 + y // 4) % 3 == 0 else VIOLET
        return BLACK if (x + y) % 2 else DARK
    save(img(grid), "block/fault_grid.png")

    def null(x, y):
        c = BLACK
        if (x * 11 + y * 7) % 31 == 0:
            c = VIOLET_D
        if y == 7 and x % 3 != 1:
            c = hexc("1a1424")
        return c
    save(img(null), "block/null_block.png")

    def tile(x, y):
        if x in (0, 15) or y in (0, 15):
            return GROUT
        c = GREY[(x * 7 + y * 3 + rng.randrange(2)) % 4]
        if (x * 3 + y * 5) % 23 == 0:
            c = shade(c, 0.7)                         # dark stains
        return c
    save(img(tile), "block/corrupted_tile.png")

    for h, accent in enumerate((VIOLET, MAGENTA, RED)):
        def inlay(x, y, accent=accent):
            if x in (0, 15) or y in (0, 15):
                return GROUT
            if (x in (2, 13) or y in (2, 13)) and 2 <= x <= 13 and 2 <= y <= 13:
                return mix(accent, WHITE, 0.4) if (x + y) % 5 == 0 else accent
            return GREY[(x * 5 + y) % 4]
        save(img(inlay), f"block/corrupted_inlay_{h}.png")

    def glass(x, y):
        if x in (0, 15) or y in (0, 15):
            return hexc("6a6478")
        if x + y in (5, 6) and x > 1:
            return rgba(MAGENTA_L, 150)
        if y == 9:
            return rgba(VIOLET, 120)                  # a band of misaligned colour
        return rgba(mix(hexc("8a7aa8"), hexc("4a3a68"), y / 15), 90)
    save(img(glass), "block/corrupted_glass.png")

    def frozen(x, y):
        if (x + y * 3) % 8 == 0:
            return rgba(WHITE, 170)
        return rgba(mix(hexc("b8a8ff"), hexc("6a4ad6"), (x * 0.3 + y) / 16), 150)
    save(img(frozen), "block/frozen_current.png")


# ================================================================== nature
def nature():
    def log(x, y):
        c = hexc("2a2236") if (x * 5 + y // 3) % 7 else hexc("3a2e4a")
        if (y + x // 4) % 6 == 0 and x % 4 == 1:
            c = MAGENTA                               # broken circuit lines in the bark
        if x in (0, 15):
            c = shade(c, 0.85)
        return c
    save(img(log), "block/corrupted_log.png")

    def log_top(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5))
        if d > 6.5:
            return hexc("2a2236")
        return VIOLET if int(d) % 2 else VIOLET_D
    save(img(log_top), "block/corrupted_log_top.png")

    n = smooth_noise(16, 1262, 3.0)
    leaf = [hexc(c) for c in ("6a1aa0", "8a2ac8", "b03ae0", "e040ff")]

    def leaves(x, y):
        v = n[y][x]
        if v < 0.15 and (x + y) % 3 == 0:
            return None
        c = pick(leaf, v)
        if x % 4 == 0 and y % 4 == 0:
            c = MAGENTA_L                             # pixel squares
        return c
    save(img(leaves), "block/corrupted_leaves.png")

    def sapling(x, y):
        if x == 7 and y >= 9:
            return hexc("3a2e4a")
        if 4 <= x <= 10 and 3 <= y <= 8:
            return leaf[2] if (x + y) % 2 else leaf[3]
        return None
    save(img(sapling), "block/corrupted_sapling.png")

    for h, petal in enumerate((MAGENTA, CYAN, hexc("ffe040"))):
        def bloom(x, y, petal=petal):
            if x == 8 and y >= 9:
                return GRASS[0]
            if (x, y) in ((7, 12), (9, 11)):
                return GRASS[1]
            if 5 <= x <= 11 and 3 <= y <= 9:
                if (x, y) in ((8, 6), (8, 5), (7, 6)):
                    return WHITE
                if abs(x - 8) + abs(y - 6) <= 3:
                    return petal if (x + y) % 2 else shade(petal, 0.8)
            return None
        save(img(bloom), f"block/flicker_bloom_{h}.png")

    def static_grass(x, y):
        if y < 5 or (x * 7 + y) % 3:
            return None
        return GRASS[(x + y) % 4] if (x + y) % 5 else WHITE
    save(img(static_grass), "block/static_grass.png")


# ================================================================== systems
def systems():
    def platform(kind):
        def f(x, y):
            edge = x in (0, 15) or y in (0, 15)
            if kind == "solid":
                if edge:
                    return MAGENTA_L
                return rgba(MAGENTA, 210) if (x // 4 + y // 4) % 2 else rgba(VIOLET, 210)
            if kind == "fading":
                if edge:
                    return rgba(MAGENTA_L, 200) if (x + y) % 2 else rgba(MAGENTA, 120)
                return rgba(VIOLET, 120) if (x + y) % 3 else rgba(MAGENTA, 60)
            if kind == "incoming":
                if edge or (x in (7, 8) and y in (7, 8)):
                    return rgba(CYAN, 230) if (x + y) % 2 else rgba(WHITE, 200)
                return None
            # off: a faint ghost, corners only, readable even with reduced graphics
            if (x in (0, 15) and y in (0, 1, 14, 15)) or (y in (0, 15) and x in (0, 1, 14, 15)):
                return rgba(VIOLET, 140)
            return None
        return f
    for k in ("solid", "fading", "off", "incoming"):
        save(img(platform(k)), f"block/fault_platform_{k}.png")

    def barrier(closed):
        def f(x, y):
            edge = x in (0, 15) or y in (0, 15)
            if not closed:
                return rgba(hexc("8a4a5a"), 110) if edge and (x + y) % 2 else None
            if edge:
                return rgba(AMBER, 220)
            if (x + y) % 6 == 0:
                return rgba(RED, 200)
            return rgba(RED, 110)
        return f
    save(img(barrier(True)), "block/quarantine_barrier_closed.png")
    save(img(barrier(False)), "block/quarantine_barrier_open.png")
    save(img(lambda x, y: rgba(AMBER, 200) if x in (0, 15) or y in (0, 15) or (x + y) % 5 == 0 else rgba(AMBER, 90)),
         "block/quarantine_field.png")

    def side(x, y):
        if x in (0, 15) or y in (0, 15):
            return GROUT
        if y in (4, 11) and 2 <= x <= 13:
            return DARK
        return GREY[(x + y * 3) % 4]
    save(img(side), "block/corrupted_machine_side.png")

    def screen(draw):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return GROUT
            if x in (1, 14) or y in (1, 14):
                return GREY[1]
            c = draw(x, y)
            return c if c is not None else hexc("120c1c")
        return f

    def bar(n, of, col):
        return lambda x, y: col if 10 <= y <= 11 and 3 <= x <= 12 and (x - 3) < n * 10 // of else (DARK if 10 <= y <= 11 and 3 <= x <= 12 else None)
    save(img(screen(lambda x, y: (MAGENTA if (x * y) % 7 == 0 else None) if 3 <= y <= 8 else bar(0, 1, RED)(x, y))),
         "block/fault_stabilizer_off.png")
    save(img(screen(lambda x, y: (CYAN if y in (5, 6) and 3 <= x <= 12 else None) if 3 <= y <= 8 else bar(1, 1, CYAN)(x, y))),
         "block/fault_stabilizer_on.png")
    save(img(screen(lambda x, y: RED if abs(x - y) <= 0 or abs(x + y - 15) <= 0 else (MAGENTA if (x + y) % 5 == 0 else None))),
         "block/restoration_station_corrupted.png")
    save(img(screen(lambda x, y: CYAN if (y == 9 and 3 <= x <= 6) or (x - y == 0 and 6 <= x <= 7) or (x + y == 15 and 7 <= x <= 12) else None)),
         "block/restoration_station_restored.png")
    for n in range(4):
        save(img(screen(lambda x, y, n=n: (CYAN if (x - 3) // 3 < n else RED) if 4 <= y <= 9 and x in (4, 5, 7, 8, 10, 11) else None)),
             f"block/quarantine_gate_{n}.png")
    save(img(screen(lambda x, y: CYAN if 3 <= y <= 12 and x in (4, 11) or (y == 3 and 4 <= x <= 11) else None)), "block/quarantine_gate_open.png")
    for n in range(4):
        def arch(x, y, n=n):
            if 3 <= y <= 8 and x in (3, 4, 7, 8, 11, 12):
                return AMBER if (x - 3) // 4 < n else hexc("3a2e4a")
            return bar(n, 3, CYAN if n == 3 else AMBER)(x, y)
        save(img(screen(arch)), f"block/archive_panel_{n}.png")
    save(img(screen(lambda x, y: RED if abs(x - 7.5) + abs(y - 7.5) <= 2 else None)), "block/spire_relay_off.png")
    save(img(screen(lambda x, y: CYAN if abs(x - 7.5) + abs(y - 7.5) <= 4 and (x + y) % 2 else None)), "block/spire_relay_on.png")
    save(img(screen(lambda x, y: AMBER if y in (6, 7, 8) and 3 <= x <= 12 else None)), "block/admin_console_ready.png")
    save(img(screen(lambda x, y: RED if y in (6, 7, 8) and 3 <= x <= 12 and (x + y) % 2 else None)), "block/admin_console_active.png")
    save(img(screen(lambda x, y: CYAN if y == 7 and 3 <= x <= 12 or (x == 7 and 4 <= y <= 10) else None)), "block/admin_console_maintenance.png")


# ================================================================== items
def items():
    def blob(cols, shape):
        def f(x, y):
            if shape(x, y):
                return cols[(x + y) % len(cols)]
            return None
        return f
    save(img(blob([MAGENTA, VIOLET, MAGENTA_L], lambda x, y: math.hypot(x - 7.5, y - 9) < 4.5 - (x % 3 == 0) * 0.8)),
         "item/viral_residue.png")
    save(img(lambda x, y: (MAGENTA if (x + y) % 3 else CYAN) if abs(x - 7.5) + abs(y - 7.5) * 0.6 < 5 and (x - y) % 4 else None),
         "item/distortion_fragment.png")
    save(img(lambda x, y: (hexc("d8d4e4") if (x + y) % 4 else AMBER) if 3 <= x <= 12 and 4 <= y <= 12 and not (x > 9 and y < 7) else None),
         "item/record_fragment.png")
    save(img(lambda x, y: (CYAN if math.hypot(x - 7.5, y - 7.5) < 2.5 else GREY[0]) if math.hypot(x - 7.5, y - 7.5) < 5 else None),
         "item/stable_core.png")
    save(img(lambda x, y: (GROUT if x in (3, 12) or y in (3, 12) else GREY[(x + y) % 4]) if 3 <= x <= 12 and 3 <= y <= 12 and not (5 <= x <= 10 and 5 <= y <= 10) else None),
         "item/interface_alloy_casing.png")
    save(img(lambda x, y: (MAGENTA if 6 <= x <= 9 and 6 <= y <= 9 else (GROUT if x in (3, 12) or y in (3, 12) else GREY[1])) if 3 <= x <= 12 and 3 <= y <= 12 else None),
         "item/distortion_module.png")
    save(img(lambda x, y: (CYAN if 6 <= x <= 9 and 6 <= y <= 9 else (AMBER if y == 4 and 4 <= x <= 11 else (WHITE if (x + y) % 2 else hexc("d8d4e4")))) if 2 <= x <= 13 and 2 <= y <= 13 else None),
         "item/administration_module.png")
    save(img(lambda x, y: (WHITE if math.hypot(x - 7.5, y - 7.5) < 1.5 else MAGENTA) if math.hypot(x - 7.5, y - 7.5) < 3.5 else None),
         "item/data_bolt.png")
    save(img(lambda x, y: (WHITE if abs(y - 7.5) < 1 else RED) if abs(y - 7.5) < 2 and 2 <= x <= 13 else None), "item/quarantine_bolt.png")
    eggs()


def eggs():
    """Small mob-shaped icons (16 x 16), like the other Tech and Aero eggs."""
    def egg(name, fn):
        save(img(fn), f"item/{name}_spawn_egg.png")

    def virus(x, y):
        d = math.hypot(x - 7.5, y - 6.5)
        if d < 3.6:
            return MAGENTA_L if d < 1.2 else (MAGENTA if (x + y) % 3 == 0 else DARK)
        if y >= 9 and x in (3, 5, 10, 12) and y <= 13 - (x in (5, 10)):
            return DARK
        if y in (1, 2) and x in (5, 8, 10):
            return MAGENTA
        return None
    egg("parasitic_virus", virus)

    def glitch(x, y):
        off = 1 if 5 <= y <= 9 else 0
        if 2 <= y <= 5 and 6 + off <= x <= 9 + off:
            return CYAN if (x, y) == (7 + off, 3) else hexc("3a3048")
        if 6 <= y <= 10 and 5 + off <= x <= 10 + off:
            return MAGENTA if x == 5 + off else (CYAN if x == 10 + off else hexc("3a3048"))
        if 11 <= y <= 14 and x in (6, 9):
            return hexc("3a3048")
        return None
    egg("glitch", glitch)

    def duplicator(x, y):
        if 3 <= x <= 12 and 4 <= y <= 11:
            if math.hypot(x - 7.5, y - 7.5) < 2:
                return MAGENTA_L
            return GREY[(x + y) % 4] if x not in (3, 12) else VIOLET
        if 12 <= y <= 14 and x in (7, 8):
            return VIOLET
        return None
    egg("duplicator", duplicator)

    def archive(x, y):
        d = max(abs(x - 7.5), abs(y - 7.5))
        if d < 2:
            return AMBER
        if d < 5.5 and not (abs(x - 7.5) < 2 or abs(y - 7.5) < 2):
            return GREY[(x * y) % 4]
        if (x, y) in ((1, 2), (14, 3), (13, 13)):
            return MAGENTA
        return None
    egg("hungry_archive", archive)

    def sentinel(x, y):
        if 1 <= y <= 4 and 5 <= x <= 10:
            return AMBER if y == 3 and 6 <= x <= 9 else hexc("e8e6ee")
        if 5 <= y <= 10 and 3 <= x <= 12:
            if (x * 5 + y * 3) % 11 == 0:
                return hexc("6a6478")
            return hexc("e8e6ee") if 4 <= x <= 11 else GREY[0]
        if 11 <= y <= 14 and x in (5, 6, 9, 10):
            return GREY[2]
        return None
    egg("quarantine_sentinel", sentinel)

    def administrator(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        if d < 2.2:
            return CYAN
        if 5 <= y <= 6 and 3 <= x <= 12:
            return AMBER
        if d < 6.5 and (abs(x - 7.5) > 3 or abs(y - 7.5) > 3):
            return WHITE if (x + y) % 5 else DARK
        return None
    egg("administrator", administrator)


# ================================================================== creatures
def lights_only(painters, keep):
    """Glow layer: transparent everywhere except the painters in keep."""
    glow = {k: {"side": NONE} for k in painters}
    glow.update(keep)
    return glow


def virus():
    body = lambda x, y, w, h: MAGENTA if (x == w // 2 or y == h // 2) and (x + y) % 2 == 0 else (DARK if (x + y) % 3 else hexc("3a2e4a"))
    painters = {
        "body": {"side": body}, "core": {"side": lambda *a: MAGENTA_L},
        "spike": {"side": lambda x, y, w, h: MAGENTA if y == 0 else DARK},
        "leg": {"side": lambda *a: hexc("3a2e4a")}, "tip": {"side": lambda x, y, w, h: DARK if y < h - 1 else MAGENTA},
    }
    paint("parasitic_virus", MODEL_DIR + "ParasiticVirusModel.java", 64, 32, painters)
    for suffix, col in (("on", MAGENTA_L), ("stunned", hexc("8a6aa0"))):
        glow = lights_only(painters, {"core": {"side": lambda x, y, w, h, c=col: c},
                                      "body": {"side": lambda x, y, w, h, c=col: c if (x == w // 2 or y == h // 2) and (x + y) % 2 == 0 else None}})
        paint(f"parasitic_virus_eyes_{suffix}", MODEL_DIR + "ParasiticVirusModel.java", 64, 32, glow)


def glitch():
    def seg(base):
        # Offset colour edges (cyan left, magenta right) like a misaligned picture.
        def f(x, y, w, h):
            if x == 0:
                return CYAN
            if x == w - 1:
                return MAGENTA
            return base if (y + x // 2) % 4 else shade(base, 0.8)
        return f
    body = hexc("3a3048")
    face = lambda x, y, w, h: CYAN if (x, y) in ((1, 2), (2, 2)) else (WHITE if (x, y) in ((4, 2),) else seg(body)(x, y, w, h))
    painters = {"head": {"side": seg(body), "front": face}, "upper": {"side": seg(body)}, "lower": {"side": seg(hexc("2a2236"))},
                "arm": {"side": seg(body)}, "leg": {"side": seg(hexc("2a2236"))},
                "shard": {"side": lambda x, y, w, h: MAGENTA if (x + y) % 2 else CYAN}}
    paint("glitch", MODEL_DIR + "GlitchModel.java", 64, 64, painters)
    # The echo: inverted colours, no eye.
    inv = lambda c: (255 - c[0], 255 - c[1], 255 - c[2], 255)
    echo = {k: {f: (lambda x, y, w, h, g=g: inv(g(x, y, w, h))) for f, g in v.items()} for k, v in painters.items()}
    echo["head"] = {"side": lambda x, y, w, h: inv(seg(body)(x, y, w, h))}
    paint("glitch_echo", MODEL_DIR + "GlitchModel.java", 64, 64, echo)
    for suffix, col in (("normal", CYAN), ("charge", WHITE), ("strike", RED), ("stable", hexc("6a5a80"))):
        glow = lights_only(painters, {"head": {"side": NONE, "front": lambda x, y, w, h, c=col: c if (x, y) in ((1, 2), (2, 2), (4, 2)) else None},
                                      "shard": {"side": lambda x, y, w, h, c=col: c}})
        paint(f"glitch_eyes_{suffix}", MODEL_DIR + "GlitchModel.java", 64, 64, glow)


def duplicator():
    def shell(copy):
        def f(x, y, w, h):
            c = GREY[(x + y * 3) % 4]
            if copy:
                c = rgba(mix(c, VIOLET, 0.5), 255)
            if y in (0, h - 1):
                c = shade(c, 0.8)
            return c
        return f
    for copy, name in ((False, "duplicator"), (True, "duplicator_copy")):
        core = (lambda x, y, w, h: hexc("1a1424") if 0 < x < w - 1 and 0 < y < h - 1 else VIOLET) if copy else \
            (lambda x, y, w, h: MAGENTA_L if (x + y) % 2 else MAGENTA)
        painters = {"body": {"side": shell(copy), "front": shell(copy)}, "core": {"side": core},
                    "frame": {"side": lambda x, y, w, h, c=copy: (VIOLET if c else MAGENTA) if x in (0, w - 1) or y in (0, h - 1) else GROUT},
                    "fin": {"side": lambda *a: GROUT}, "antenna": {"side": lambda *a: GREY[0]},
                    "node": {"side": lambda *a: MAGENTA}}
        paint(name, MODEL_DIR + "DuplicatorModel.java", 64, 64, painters)
    glow_o = lights_only(painters, {"core": {"side": lambda x, y, w, h: MAGENTA_L}, "node": {"side": lambda *a: MAGENTA_L},
                                    "frame": {"side": lambda x, y, w, h: MAGENTA if (x in (0, w - 1) or y in (0, h - 1)) and (x + y) % 2 else None}})
    paint("duplicator_eyes_original", MODEL_DIR + "DuplicatorModel.java", 64, 64, glow_o)
    glow_c = lights_only(painters, {"frame": {"side": lambda x, y, w, h: rgba(VIOLET, 255) if (x in (0, w - 1) or y in (0, h - 1)) and (x + y) % 4 == 0 else None}})
    paint("duplicator_eyes_copy", MODEL_DIR + "DuplicatorModel.java", 64, 64, glow_c)


def hungry_archive():
    plate = lambda x, y, w, h: GROUT if x in (0, w - 1) or y in (0, h - 1) else (GREY[(x * 3 + y) % 4] if (x + 2 * y) % 9 else hexc("6a6478"))
    painters = {"core": {"side": lambda x, y, w, h: AMBER if (x + y) % 2 else hexc("ffd070")},
                "plate": {"side": plate}, "bolt": {"side": lambda *a: hexc("d8d4e4")},
                "fragment": {"side": lambda x, y, w, h: MAGENTA if (x + y) % 2 else VIOLET}}
    paint("hungry_archive", MODEL_DIR + "HungryArchiveModel.java", 64, 64, painters)
    for suffix, core, frag in (("idle", hexc("a07030"), None), ("open", AMBER, None), ("charge", RED, MAGENTA_L), ("exposed", CYAN, None)):
        keep = {"core": {"side": lambda x, y, w, h, c=core: c}}
        if frag:
            keep["fragment"] = {"side": lambda x, y, w, h, c=frag: c}
            keep["bolt"] = {"side": lambda *a: RED}
        paint(f"hungry_archive_eyes_{suffix}", MODEL_DIR + "HungryArchiveModel.java", 64, 64, lights_only(painters, keep))


def sentinel():
    light = hexc("e8e6ee")

    def plates(x, y, w, h):
        if x in (0, w - 1) and y % 3 == 0:
            return GREY[1]                            # plate seams
        if (x * 5 + y * 3) % 13 == 0 or ((x + y * 2) % 17 == 0):
            return hexc("6a6478")                     # dark stains
        return light
    chest = lambda x, y, w, h: AMBER if y == 3 and x in (3, 4, w - 5, w - 4) else plates(x, y, w, h)
    painters = {"torso": {"side": plates, "front": chest}, "pelvis": {"side": lambda *a: GREY[0]},
                "head": {"side": plates}, "visor": {"side": lambda *a: hexc("1a1424")},
                "arm": {"side": lambda x, y, w, h: GREY[2] if y % 4 else GROUT}, "shoulder": {"side": plates},
                "shield": {"side": plates, "left": lambda x, y, w, h: RED if y in (2, h - 3) else plates(x, y, w, h),
                           "right": lambda x, y, w, h: RED if y in (2, h - 3) else plates(x, y, w, h)},
                "leg": {"side": lambda x, y, w, h: plates(x, y, w, h) if y < h - 3 else GREY[3]},
                "backcore": {"side": lambda x, y, w, h: CYAN if (x + y) % 2 else hexc("90f0ff")},
                "backplate": {"side": plates}}
    paint("quarantine_sentinel", MODEL_DIR + "QuarantineSentinelModel.java", 128, 64, painters)
    for suffix, col in (("amber", AMBER), ("red", RED), ("cyan", CYAN)):
        keep = {"visor": {"side": lambda x, y, w, h, c=col: c if y == h // 2 or (x + y) % 2 else shade(c, 0.7)},
                "torso": {"side": NONE, "front": lambda x, y, w, h, c=col: c if y == 3 and x in (3, 4, w - 5, w - 4) else None},
                "backcore": {"side": lambda x, y, w, h: CYAN}}
        paint(f"quarantine_sentinel_eyes_{suffix}", MODEL_DIR + "QuarantineSentinelModel.java", 128, 64, lights_only(painters, keep))


def administrator():
    plate = lambda x, y, w, h: DARK if y in (3, h - 4) or x in (1, w - 2) else (WHITE if (x + y) % 7 else hexc("dcdae4"))
    painters = {"core": {"side": lambda x, y, w, h: CYAN if (x // 2 + y // 2) % 2 else hexc("a0f4ff")},
                "visor": {"side": lambda *a: hexc("1a1424")},
                "bar": {"side": lambda x, y, w, h: MAGENTA if x % 6 == 0 else hexc("4a2a6a")},
                "plate": {"side": plate}, "crown": {"side": lambda x, y, w, h: WHITE if (x + y) % 4 else DARK},
                "spike": {"side": lambda x, y, w, h: hexc("4a2a6a") if y < h - 2 else MAGENTA},
                "pylon": {"side": lambda x, y, w, h: WHITE if y % 4 else MAGENTA}}
    paint("administrator", MODEL_DIR + "AdministratorModel.java", 128, 128, painters)

    def visor(draw):
        return {"side": NONE, "front": draw}
    symbols = {
        "idle": lambda x, y, w, h: CYAN if y == 1 and (x // 2) % 2 == 0 else None,                       # analysis dashes
        "sweep": lambda x, y, w, h: RED if y in (1, 2) else None,                                          # warning band
        "reorganize": lambda x, y, w, h: AMBER if abs((x % 6) - 2) <= (y % 4) else None,                  # arrows
        "summon": lambda x, y, w, h: MAGENTA if (x + y) % 3 == 0 or x in (0, w - 1) else None,
        "combo": lambda x, y, w, h: (RED if x % 4 < 2 else AMBER) if y in (1, 2) else None,
        "off": NONE,
    }
    for suffix, draw in symbols.items():
        keep = {"visor": visor(draw)}
        if suffix != "off":
            keep["core"] = {"side": lambda x, y, w, h: CYAN if (x + y) % 2 else None}
            keep["bar"] = {"side": lambda x, y, w, h: MAGENTA if x % 6 == 0 else None}
        paint(f"administrator_eyes_{suffix}", MODEL_DIR + "AdministratorModel.java", 128, 128, lights_only(painters, keep))


def main():
    ground(); nature(); systems(); items()
    virus(); glitch(); duplicator(); hungry_archive(); sentinel(); administrator()


if __name__ == "__main__":
    main()
