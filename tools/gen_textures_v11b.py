#!/usr/bin/env python3
"""1.0.0 textures (Tech tab), part 2: the Scrap Caverns and the Abandoned Tech Company.

From the project owner's descriptions: dark stone, oxidized metal, greenish plates, isolated lit screens, battery
indicator lights, thick cable bundles; coolant is a blue-green glowing fluid, clearly not water; Nexite is a dark
matrix with angular cyan inclusions and a discreet glow; the company is light concrete, bluish glass and metal with
blue details; the big screen shows a green field and a blue sky (a glitched, limited image before it is repaired).
Original art drawn in code; no pixels copied from anywhere. Run by tools/gen_textures.py after gen_textures_v11.
"""
import math, os, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, save, blank, smooth_noise, T
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg
from gen_textures_v11 import (img, mcmeta, plated, METAL, CONCRETE, RUST, CYAN, CYAN_L, CYAN_D, ORANGE, ORANGE_L, ORANGE_D,
                              YELLOW, RED, RED_L, RED_D, BLUE, BLUE_L, DARK, COPPER, COPPER_L, CABLE, GREEN_SCREEN, GREEN_L, GLASS,
                              GLASS_L, GLASS_D)

rng = random.Random(1110)
NONE = lambda *a: None
TUFF = [hexc(c) for c in ("4a4c47", "53554f", "5c5e57", "65675f", "6e7068")]
DEEP = [hexc(c) for c in ("2f2f35", "37373d", "3f3f46", "48484f", "505058")]
NEX_DARK = [hexc(c) for c in ("1c2027", "222730", "2a303a", "323a45")]
NEX, NEX_L, NEX_D = hexc("39e2e8"), hexc("b6fbff"), hexc("178f9c")
COOL = [hexc(c) for c in ("1f8f86", "24a396", "2ab7a6", "33c9b5", "48dbc4", "6aeed6")]
OXID = [hexc(c) for c in ("4f8a72", "5a9a80", "66a88d", "73b59a")]
GREEN_PCB = [hexc("1e4d28"), hexc("2f7a3a"), hexc("3f8f48")]
BEIGE = hexc("d9d4c4")
FRAME = hexc("e8ecef")


def pick(pal, v):
    return pal[max(0, min(len(pal) - 1, int(v * len(pal))))]


def write_png(im, rel):
    save(im, rel)


# ================================================================== scrap blocks
def scrap_blocks():
    n = smooth_noise(16, 1111)

    def circuit(x, y):
        # Overlapping green boards with traces, chips and gold pins, some scorched.
        r = random.Random(x * 31 + y * 17 + 3)
        cell = ((x // 5) * 7 + (y // 4) * 3) % 4
        if cell == 0:
            base = GREEN_PCB[1] if (x + y) % 3 else GREEN_PCB[2]
            if y % 4 == 1 and x % 5 in (1, 2, 3):
                return hexc("d8b64a")
        elif cell == 1:
            base = DARK if (x % 3) else hexc("3a3f46")       # a chip
            if y % 4 in (0, 3):
                return METAL[4]
        elif cell == 2:
            base = GREEN_PCB[0]
            if x % 5 == 2:
                return hexc("4fae5a")
        else:
            base = METAL[2] if n[y][x] > 0.5 else RUST[1]
        if n[(y + 5) % 16][(x + 3) % 16] > 0.78:
            base = shade(base, 0.55)                          # scorch
        return base if r.random() > 0.08 else shade(base, 1.2)
    write_png(img(circuit), "block/circuit_scrap.png")

    def cables(x, y):
        # A tangle: diagonal cable runs in black, grey, red and blue, with copper ends.
        for k, (a, c) in enumerate(((1, CABLE[1]), (-1, hexc("8e2a24")), (2, CABLE[2]), (-2, hexc("2a4e8e")))):
            if (x * a + y + k * 5) % 7 in (0, 1):
                if (x + y * 3 + k) % 23 == 0:
                    return COPPER_L
                return c if (x * a + y + k * 5) % 7 == 0 else shade(c, 0.8)
        return CABLE[0]
    write_png(img(cables), "block/cable_scrap.png")

    def compacted(x, y):
        # Pressed scrap: horizontal layers of crushed metal, rust and the odd green or copper fleck.
        band = (y + (x // 6)) % 4
        c = [METAL[1], RUST[1], METAL[3], hexc("5c5148")][band]
        if n[y][x] > 0.8:
            c = GREEN_PCB[1]
        elif n[(y * 3) % 16][x] < 0.15:
            c = COPPER
        if x in (0, 15) or y in (0, 15):
            c = shade(c, 0.7)
        return c
    write_png(img(compacted), "block/compacted_scrap.png")

    def grating(x, y):
        if x in (0, 15) or y in (0, 15):
            return METAL[2] if (x + y) % 2 else METAL[1]
        if x % 4 == 0 or y % 4 == 0:
            return METAL[3] if (x + y) % 3 else METAL[4]
        return None
    write_png(img(grating), "block/metal_grating.png")

    def bundle_side(x, y):
        # Thick cables running vertically, strapped every few pixels.
        lane = x // 3
        c = [CABLE[1], hexc("2a3c2e"), CABLE[2], hexc("3a2a22"), CABLE[1], CABLE[0]][lane % 6]
        if y % 8 == 3:
            return METAL[1] if x % 3 else METAL[0]
        return shade(c, 1.15) if x % 3 == 0 else (shade(c, 0.8) if x % 3 == 2 else c)
    write_png(img(bundle_side), "block/cable_bundle.png")

    def bundle_end(x, y):
        cx, cy = (x % 5) - 2, (y % 5) - 2
        d = cx * cx + cy * cy
        if d <= 1:
            return COPPER_L if d == 0 else COPPER
        if d <= 4:
            return CABLE[1]
        return CABLE[0]
    write_png(img(bundle_end), "block/cable_bundle_end.png")

    # Computer carcass: a dark tower case on its side, panels missing.
    def case_front(x, y):
        if x in (0, 15) or y in (0, 15):
            return hexc("2b2f35")
        if y in (3, 4, 6, 7) and 2 <= x <= 13:
            return hexc("4a5058") if y in (3, 6) else hexc("3a3f46")
        if 10 <= y <= 13 and 2 <= x <= 7:
            return DARK if (x + y) % 2 else hexc("1a1c1f")       # torn-out panel
        if (x, y) == (12, 12):
            return ORANGE_D
        return hexc("3a3f46")
    write_png(img(case_front), "block/computer_carcass_front.png")

    def case_side(x, y):
        if x in (0, 15) or y in (0, 15):
            return hexc("2b2f35")
        if 3 <= y <= 12 and x % 2 == 0 and 3 <= x <= 12:
            return hexc("1a1c1f")
        if n[y][x] > 0.82:
            return RUST[1]
        return hexc("3a3f46")
    write_png(img(case_side), "block/computer_carcass_side.png")
    write_png(img(lambda x, y: hexc("2b2f35") if x in (0, 15) or y in (0, 15) else (RUST[0] if n[y][x] > 0.75 else hexc("343940"))),
              "block/computer_carcass_top.png")

    # Discarded monitor: beige plastic, a cracked screen (lit green or dead).
    def mon_side(x, y):
        return shade(BEIGE, 0.92) if (x * 3 + y) % 7 == 0 else (shade(BEIGE, 0.8) if n[y][x] > 0.8 else BEIGE)
    write_png(img(mon_side), "block/discarded_monitor_side.png")
    write_png(img(lambda x, y: shade(BEIGE, 0.85) if (x + y) % 4 else shade(BEIGE, 0.75)), "block/discarded_monitor_back.png")

    def screen(lit):
        def f(x, y):
            # Model face uses u 1..15, v 4..15 of the 16x16 texture (north face of 1,1,2 -> 15,12,11).
            if x in (1, 14) or y in (4, 15) or y == 14:
                return BEIGE if y != 14 else shade(BEIGE, 0.85)
            if (x - 3) in (y - 6, y - 5) and x < 12:
                return hexc("cfe8d8") if lit else hexc("7a8a8a")   # crack
            if lit:
                if y % 2 == 0 and 3 <= x <= 12 and (x * 7 + y) % 5:
                    return GREEN_L
                return GREEN_SCREEN if (x + y) % 5 else hexc("2f9f5a")
            return hexc("2a3a3a") if (x + y) % 4 else hexc("344848")
        return f
    write_png(img(screen(True)), "block/discarded_monitor_screen_on.png")
    write_png(img(screen(False)), "block/discarded_monitor_screen_off.png")

    # Broken conveyor: rubber belt with rollers showing through a torn gap.
    def belt_top(x, y):
        if x in (0, 1, 14, 15):
            return METAL[2] if y % 4 else METAL[0]
        if 6 <= y <= 9 and 4 <= x <= 11 and not (y in (6, 9) and x in (4, 11)):
            return METAL[4] if y % 2 else DARK                   # rollers through the tear
        return hexc("2a2b2d") if (y % 3) else hexc("1f2022")
    write_png(img(belt_top), "block/broken_conveyor_top.png")
    write_png(img(lambda x, y: (METAL[1] if y >= 10 else (hexc("2a2b2d") if y == 9 else METAL[2] if (x % 4) else METAL[0]))),
              "block/broken_conveyor_side.png")
    write_png(img(lambda x, y: (DARK if 10 <= y <= 12 and 2 <= x <= 13 else METAL[1] if y >= 10 else hexc("2a2b2d"))),
              "block/broken_conveyor_end.png")


# ================================================================== nexite
def nexite():
    def ore(base_pal, seed):
        n = smooth_noise(16, seed)
        r = random.Random(seed)
        crystals = []
        for _ in range(4):
            cx, cy = r.randint(2, 13), r.randint(2, 13)
            ang = r.choice([(1, -1), (1, 1), (0, 1), (1, 0)])
            crystals.append((cx, cy, ang, r.randint(2, 3)))

        def f(x, y):
            for cx, cy, (ax, ay), ln in crystals:
                for t in range(-ln, ln + 1):
                    px, py = cx + ax * t, cy + ay * t
                    if (x, y) == (px, py):
                        return NEX_L if t == 0 else NEX
                    if abs(x - px) + abs(y - py) == 1 and abs(t) < ln:
                        return NEX_D
            return pick(base_pal, n[y][x] + r.uniform(-0.06, 0.06))
        return f
    write_png(img(ore(NEX_DARK + [hexc("3c4450")], 1121)), "block/nexite_ore.png")
    write_png(img(ore(DEEP, 1122)), "block/deepslate_nexite_ore.png")

    def block(x, y):
        # Cut crystal blocks: angular facets in cyan shades within a dark frame.
        if x in (0, 15) or y in (0, 15):
            return NEX_DARK[1]
        f = ((x + y) // 4 + (x - y) // 4) % 3
        c = [NEX_D, NEX, shade(NEX, 1.1)][f]
        if (x + y) % 7 == 0:
            c = NEX_L
        return c
    write_png(img(block), "block/nexite_block.png")


# ================================================================== coolant
def coolant():
    def fluid(name, frames, seed, flow):
        size = 16
        sheet = blank(size, size * frames)
        sp = sheet.load()
        r = random.Random(seed)
        waves = [(r.randint(1, 2), r.randint(-2, 2) or 1, r.random() * math.tau, r.uniform(0.6, 1.0)) for _ in range(4)]
        for f in range(frames):
            ph = f / frames * math.tau
            for y in range(size):
                for x in range(size):
                    v = 0.0
                    for (a, b_, p0, amp) in waves:
                        yy = (y + f * size / frames) if flow else y
                        v += amp * math.sin(math.tau * (a * x + b_ * yy) / size + p0 + (0 if flow else ph))
                    v = (v / 3.4 + 1) / 2
                    c = pick(COOL, v)
                    # Faint glowing streaks: not water.
                    if v > 0.86:
                        c = mix(c, hexc("c8fff0"), 0.5)
                    sp[x, f * size + y] = c
            # Little vapour specks drifting on the still surface.
            if not flow:
                for k in range(3):
                    bx = (k * 5 + 4) % 16
                    by = int((k * 6 + f * 0.8) % 16)
                    if (f + k * 4) % frames < frames // 2:
                        sp[bx, f * size + by] = hexc("e6fffa")
        save(sheet, f"block/{name}.png")
        with open(os.path.join(T, f"block/{name}.png.mcmeta"), "w") as fh:
            fh.write('{\n  "animation": {\n    "frametime": %d,\n    "interpolate": true\n  }\n}\n' % (3 if not flow else 2))
    fluid("coolant_still", 16, 1131, False)
    fluid("coolant_flow", 16, 1132, True)

    # Valve: a red-orange wheel on a pipe housing; gauge at top right.
    def valve(state):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return METAL[0]
            cx, cy = x - 7.5, y - 8.5
            d = math.hypot(cx, cy)
            turn = 0.6 if state == "open" else 0.0
            a = math.atan2(cy, cx) + turn
            if 4.2 <= d <= 5.6:
                return hexc("c0392b") if (int((a + math.pi) / (math.pi / 6)) % 2) else hexc("e0533f")
            if d < 1.5:
                return hexc("8e2a24")
            if d < 4.2 and (abs(math.sin(a * 2)) < 0.18):
                return hexc("a8322a")                         # spokes
            if 11 <= x <= 13 and 1 <= y <= 3:
                return {"dry": RED, "primed": COOL[4], "open": COOL[5]}[state] if (x, y) == (12, 2) else DARK
            return OXID[1] if (x * 3 + y) % 9 == 0 else METAL[2]
        return f
    write_png(img(valve("dry")), "block/coolant_valve.png")
    write_png(img(valve("primed")), "block/coolant_valve_primed.png")
    write_png(img(valve("open")), "block/coolant_valve_open.png")
    write_png(img(lambda x, y: (COPPER if 5 <= y <= 10 else (OXID[0] if (x + y) % 5 == 0 else METAL[2])) if 0 < x < 15 and 0 < y < 15 else METAL[0]),
              "block/coolant_valve_side.png")
    write_png(img(lambda x, y: COPPER_L if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 9 else (METAL[1] if x in (0, 15) or y in (0, 15) else METAL[2])),
              "block/coolant_valve_top.png")


# ================================================================== batteries
def batteries():
    def front(kind, warn=0):
        def f(x, y):
            # Face uv 1..15, 2..16 (north of 1,0,3 -> 15,14,13).
            if x in (1, 14) or y in (2, 15):
                return hexc("2b2f35")
            if 3 <= x <= 12 and 4 <= y <= 13:
                col = (x - 3) // 3
                bar = (y - 4)
                if (x - 3) % 3 == 2:
                    return hexc("1a1c1f")
                if kind == "charged":
                    return GREEN_SCREEN if bar >= 2 else shade(GREEN_SCREEN, 0.7)
                if kind == "depleted":
                    return hexc("23262a") if bar < 8 else hexc("3a2020")
                # Unstable: orange, turning red and brighter as the warning rises; bars jagged.
                lit = (bar + col * 2) % (4 - min(warn, 3)) == 0 or bar >= 7 - warn
                base = mix(ORANGE, RED, warn / 3)
                return (mix(base, hexc("ffd0a0"), 0.1 * warn) if lit else shade(base, 0.45))
            if (x, y) == (13, 3):
                return {"charged": GREEN_L, "depleted": hexc("3a3f46")}.get(kind, RED_L)
            return hexc("3a3f46") if (x + y) % 6 else hexc("444a52")
        return f
    write_png(img(front("charged")), "block/battery_module_charged.png")
    write_png(img(front("depleted")), "block/battery_module_depleted.png")
    for w in range(4):
        write_png(img(front("unstable", w)), f"block/battery_module_unstable_{w}.png")
    write_png(img(lambda x, y: hexc("2b2f35") if y in (0, 15) or x in (0, 15) else (YELLOW if 6 <= y <= 9 and (x + y) % 4 < 2 else hexc("3a3f46"))),
              "block/battery_module_side.png")
    write_png(img(lambda x, y: COPPER if (x in range(3, 5) or x in range(11, 13)) and 5 <= y <= 6 else hexc("2b2f35") if x in (0, 15) or y in (0, 15) else hexc("343940")),
              "block/battery_module_top.png")

    def breaker(on):
        def f(x, y):
            # Face uv 3..13, 2..14.
            if x in (3, 12) or y in (2, 13):
                return METAL[0]
            if 6 <= x <= 9:
                if on and 4 <= y <= 7:
                    return GREEN_SCREEN if x in (7, 8) else hexc("1e4d28")
                if not on and 8 <= y <= 11:
                    return RED if x in (7, 8) else RED_D
                if 4 <= y <= 11:
                    return DARK
            if 4 <= x <= 11 and y == 12:
                return YELLOW if (x % 2) else DARK
            return METAL[3]
        return f
    write_png(img(breaker(True)), "block/circuit_breaker_on.png")
    write_png(img(breaker(False)), "block/circuit_breaker_off.png")
    write_png(img(lambda x, y: METAL[0] if x in (0, 15) or y in (0, 15) else METAL[2]), "block/circuit_breaker_side.png")


# ================================================================== company blocks
def company():
    # Component processor.
    def proc_front(status, frame=0):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return METAL[0]
            if 3 <= x <= 12 and 3 <= y <= 9:
                if x in (3, 12) or y in (3, 9):
                    return DARK
                if status == "working":
                    return CYAN if (x + frame) % 4 == 0 else (CYAN_D if (x + y + frame) % 3 else hexc("123a40"))
                if status == "dry":
                    return hexc("3a2020") if (x + y) % 2 else hexc("2a1818")
                return hexc("1d2a30")
            if 5 <= x <= 10 and 11 <= y <= 13:
                return DARK if y == 12 else METAL[1]                 # output slot
            if (x, y) == (13, 11):
                return {"idle": CYAN_D, "working": CYAN_L, "dry": RED}[status]
            return METAL[3] if (x + y) % 7 else METAL[4]
        return f
    write_png(img(proc_front("idle")), "block/component_processor_front_idle.png")
    write_png(img(proc_front("dry")), "block/component_processor_front_dry.png")
    sheet = blank(16, 64)
    for fr in range(4):
        sheet.paste(img(proc_front("working", fr)), (0, fr * 16))
    save(sheet, "block/component_processor_front_working.png")
    mcmeta("block/component_processor_front_working.png", 3)
    write_png(img(lambda x, y: METAL[0] if x in (0, 15) or y in (0, 15) else (hexc("444a52") if y % 4 == 0 else METAL[2])), "block/component_processor_side.png")
    write_png(img(lambda x, y: (COOL[3] if 4 <= x <= 11 and 4 <= y <= 11 and not (x in (4, 11) or y in (4, 11)) else DARK if 4 <= x <= 11 and 4 <= y <= 11 else METAL[0] if x in (0, 15) or y in (0, 15) else METAL[3])),
              "block/component_processor_top.png")
    write_png(img(lambda x, y: METAL[0] if (x + y) % 3 == 0 else METAL[1]), "block/component_processor_bottom.png")

    # Power junction: heavy panel, cell slot in the middle, status light at the top.
    def junction(on):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return hexc("2b2f35")
            if 6 <= x <= 9 and 5 <= y <= 12:
                if x in (6, 9) or y in (5, 12):
                    return METAL[0]
                return CYAN if on else hexc("1a1c1f")                # the cell
            if 6 <= x <= 9 and y == 2:
                return GREEN_L if on else RED_D
            if y in (13, 14) and (x + y) % 2:
                return YELLOW
            return METAL[1] if (x * 2 + y) % 9 else METAL[2]
        return f
    write_png(img(junction(False)), "block/power_junction_offline.png")
    write_png(img(junction(True)), "block/power_junction_online.png")
    write_png(img(lambda x, y: hexc("2b2f35") if x in (0, 15) or y in (0, 15) else (YELLOW if y in (13, 14) and (x + y) % 2 else METAL[1])), "block/power_junction_side.png")
    write_png(img(lambda x, y: hexc("2b2f35") if x in (0, 15) or y in (0, 15) else METAL[2]), "block/power_junction_top.png")

    # Security shutter: horizontal steel slats, hazard band at the bottom; cooling ones carry a blue frost sign.
    def shutter(cooling):
        def f(x, y):
            if y >= 13:
                return YELLOW if (x + y) % 4 < 2 else DARK
            c = METAL[3] if y % 3 else METAL[1]
            if cooling and 4 <= x <= 11 and 3 <= y <= 10:
                cx, cy = x - 7.5, y - 6.5
                if abs(cx) < 0.6 or abs(cy) < 0.6 or abs(abs(cx) - abs(cy)) < 0.6:
                    return BLUE_L
                return BLUE if (x + y) % 2 else hexc("2e66c8")
            return c
        return f
    write_png(img(shutter(False)), "block/security_shutter.png")
    write_png(img(shutter(True)), "block/security_shutter_cooling.png")
    write_png(img(lambda x, y: METAL[3] if y % 2 else METAL[1]), "block/security_shutter_rolled.png")

    # Server rack: a column of units with status LEDs (blinking when active).
    def rack(frame, active):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return hexc("1a1c1f")
            if y % 3 == 0:
                return hexc("2b2f35")
            if x >= 11 and y % 3 == 1:
                if not active:
                    return hexc("2a2d31")
                on = (x * 7 + y * 3 + frame * 5) % 4 != 0
                return (GREEN_L if x != 13 else CYAN_L) if on else hexc("1e4d28")
            if 2 <= x <= 9 and y % 3 == 2:
                return hexc("15171a") if x % 2 else hexc("23262a")   # vents
            return hexc("23262a")
        return f
    write_png(img(rack(0, False)), "block/server_rack_front.png")
    sheet = blank(16, 16 * 6)
    for fr in range(6):
        sheet.paste(img(rack(fr, True)), (0, fr * 16))
    save(sheet, "block/server_rack_front_active.png")
    mcmeta("block/server_rack_front_active.png", 4)
    write_png(img(lambda x, y: hexc("1a1c1f") if x in (0, 15) or y in (0, 15) else (hexc("2b2f35") if x % 4 else hexc("23262a"))), "block/server_rack_side.png")
    write_png(img(lambda x, y: hexc("1a1c1f") if x in (0, 15) or y in (0, 15) else (hexc("15171a") if (x % 3 == 0 and y % 2) else hexc("2b2f35"))), "block/server_rack_top.png")

    # Guide light: a floor panel with a cyan arrow strip.
    def guide(on):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return METAL[1]
            if 5 <= x <= 10 and abs((x - 7.5)) <= (y % 8) * 0.6 + 0.5 and 2 <= y % 8 <= 6:
                return (CYAN_L if on else hexc("2a4a50"))
            return hexc("8fa2b0") if (x + y) % 5 else hexc("a2b4c0")
        return f
    write_png(img(guide(True)), "block/guide_light_on.png")
    write_png(img(guide(False)), "block/guide_light_off.png")
    write_png(img(lambda x, y: METAL[1] if y in (0, 15) else METAL[3]), "block/guide_light_side.png")

    # Office computer: white frame, a terminal with lines of text.
    def office_screen(x, y):
        # North face of 2,3,9 -> 14,12,11: uv 2..14, 4..13.
        if x in (2, 13) or y in (4, 12):
            return FRAME
        if 3 <= x <= 12 and 5 <= y <= 11:
            if y % 2 == 1 and (x * 5 + y) % 7 > 1 and x < 12 - (y % 3):
                return CYAN_L
            return hexc("16334a")
        return FRAME
    write_png(img(office_screen), "block/office_computer_screen.png")
    write_png(img(lambda x, y: FRAME if (x + y) % 6 else shade(FRAME, 0.9)), "block/office_computer_side.png")
    write_png(img(lambda x, y: hexc("cfd6dc") if (x % 2 == 1 and y % 2 == 1) else hexc("9aa4ac")), "block/office_computer_keys.png")

    # Company emblem: a stylised blue "orbit around a leaf" mark (unnamed company) on light concrete.
    def logo(x, y):
        cx, cy = x - 7.5, y - 7.5
        d = math.hypot(cx, cy)
        if 5.0 <= d <= 6.2 and not (cx > 2 and cy < -2):
            return BLUE
        if abs(cx - cy * 0.2) < 1.6 and -4 <= cy <= 4 and abs(cx) < 3.5:
            return hexc("4fae5a") if cx < 0.3 else hexc("3f8f48")
        if (round(cx), round(cy)) in ((4, -4), (5, -3)):
            return CYAN
        return CONCRETE[3] if (x + y) % 5 else CONCRETE[2]
    write_png(img(logo), "block/company_logo.png")

    # Service exit: a heavy door with a green running-figure-free exit arrow and hazard trim.
    def exit_front(x, y):
        if x in (0, 15):
            return YELLOW if y % 4 < 2 else DARK
        if y in (0, 15):
            return METAL[0]
        if 4 <= y <= 7 and 3 <= x <= 12:
            if y in (5, 6) and 4 <= x <= 10:
                return GREEN_L
            if x == 11 and 4 <= y <= 7 or x == 12 and y in (5, 6):
                return GREEN_L
            return hexc("1e4d28")
        if y == 10 and 10 <= x <= 12:
            return METAL[5]
        return METAL[3] if (x + y) % 8 else METAL[2]
    write_png(img(exit_front), "block/service_exit_front.png")


# ================================================================== the big screen
def aero_picture(w, h, depth=False, glitch=False, seed=0):
    """A green field under a blue sky with distant clear water, as seen through the gateway (64 x 32)."""
    r = random.Random(1140 + seed)
    im = blank(w, h); px = im.load()
    horizon = int(h * 0.55)
    for y in range(h):
        for x in range(w):
            if y < horizon:
                t = y / horizon
                c = mix(hexc("4f8fe6"), hexc("bfe2ff"), t)
                # A couple of soft clouds.
                for (cx, cy, rr) in ((12, 5, 5), (40, 8, 6), (55, 4, 3)):
                    if ((x - cx) / 1.8) ** 2 + (y - cy) ** 2 < rr * rr:
                        c = mix(c, hexc("ffffff"), 0.7)
                # Futuristic towers far away (white with cyan tips), left of centre.
                if 24 <= x <= 34 and y >= horizon - (3 + (x * 7) % 6) and x % 3 != 2:
                    c = hexc("e8f4fa") if y > horizon - 2 or x % 3 == 0 else hexc("cfe4ee")
                    if y == horizon - (3 + (x * 7) % 6):
                        c = CYAN
            else:
                t = (y - horizon) / (h - horizon)
                c = mix(hexc("7fd06a"), hexc("3f9a3a"), t)
                if 44 <= x <= 63 and y <= horizon + 3:
                    c = mix(hexc("6fc7f0"), hexc("a8e4ff"), (x % 4) / 4)   # clear water
                if r.random() < 0.06:
                    c = shade(c, 1.15)
                if (x * 13 + y * 7) % 37 == 0 and y > horizon + 2:
                    c = hexc("f2e96a")                                   # flowers
            if depth:
                # Vignette of light round the edges and a bright centre: the image gains depth.
                dx, dy = (x - w / 2) / (w / 2), (y - h / 2) / (h / 2)
                e = min(1.0, (dx * dx + dy * dy) ** 0.5)
                c = mix(c, hexc("e6fffc"), max(0.0, e - 0.6) * 1.2)
                c = mix(c, hexc("ffffff"), max(0.0, 0.25 - e) * 1.2)
            px[x, y] = c
    if glitch:
        # Limited image: blocky, washed out, torn by bars and dropped lines.
        for y in range(h):
            for x in range(w):
                c = px[(x // 3) * 3, (y // 3) * 3]
                c = mix(c, hexc("203040"), 0.55)
                if (y + seed) % 7 == 0:
                    c = mix(c, hexc("8af0ff"), 0.4)
                if r.random() < 0.05:
                    c = hexc("1a1c1f")
                px[x, y] = c
        for _ in range(6):
            y0 = r.randrange(h)
            off = r.randint(-6, 6)
            row = [px[x, y0] for x in range(w)]
            for x in range(w):
                px[x, y0] = row[(x - off) % w]
    return im


def display_screens():
    W, H = 64, 32
    pics = {"aero": aero_picture(W, H), "link": aero_picture(W, H, depth=True)}
    for mode in ("off", "glitch", "aero", "link"):
        for part in range(8):
            col, row = part % 4, part // 4
            if mode == "glitch":
                frames = [aero_picture(W, H, glitch=True, seed=s) for s in range(4)]
            else:
                frames = [pics.get(mode)]
            sheet = blank(16, 16 * len(frames))
            for fi, pic in enumerate(frames):
                tile = blank(16, 16); tp = tile.load()
                for y in range(16):
                    for x in range(16):
                        gx, gy = col * 16 + x, row * 16 + y
                        # Light frame with blue details on the wall's outer edge only.
                        edge = (gx <= 1 or gx >= W - 2 or gy <= 1 or gy >= H - 2)
                        if edge:
                            c = FRAME if not (gx in (0, W - 1) or gy in (0, H - 1)) else hexc("c9d1d8")
                            if (gy in (1, H - 2)) and gx % 8 == 4:
                                c = BLUE
                        elif mode == "off":
                            c = hexc("15191e") if (gx + gy) % 9 else hexc("1b2026")
                        else:
                            c = pic.load()[gx, gy]
                        tp[x, y] = c
                sheet.paste(tile, (0, fi * 16))
            name = f"block/display_screen_{mode}_{part}.png"
            save(sheet, name)
            if len(frames) > 1:
                mcmeta(name, 3)
    write_png(img(lambda x, y: hexc("c9d1d8") if x in (0, 15) or y in (0, 15) else (BLUE if (x + y) % 11 == 0 else FRAME)), "block/display_screen_side.png")

    # Gateway computer console: light frame, Nexite supports at the sides, a module slot that fills up.
    def console(stage):
        def f(x, y):
            if x in (0, 15) or y in (0, 15):
                return hexc("c9d1d8")
            if x in (1, 2, 13, 14):
                return NEX if (y % 4 == 1) else (NEX_D if y % 2 else NEX_DARK[2])   # Nexite supports
            if 5 <= x <= 10 and 3 <= y <= 7:
                inner = 6 <= x <= 9 and 4 <= y <= 6
                if not inner:
                    return DARK
                if stage == "limited":
                    return hexc("15191e")
                return {"module": NEX_D, "ready": NEX, "linked": NEX_L}[stage]
            if 4 <= x <= 11 and 10 <= y <= 12:
                lit = {"limited": RED_D, "module": ORANGE, "ready": GREEN_L, "linked": CYAN_L}[stage]
                return lit if (x + y) % 2 else shade(lit, 0.6)
            return FRAME if (x + y) % 7 else BLUE
        return f
    for s in ("limited", "module", "ready", "linked"):
        write_png(img(console(s)), f"block/gateway_computer_{s}.png")
    write_png(img(lambda x, y: hexc("c9d1d8") if x in (0, 15) or y in (0, 15) else (NEX_D if x in (1, 14) else FRAME)), "block/gateway_computer_side.png")
    write_png(img(lambda x, y: hexc("c9d1d8") if x in (0, 15) or y in (0, 15) else (BLUE if y == 7 else FRAME)), "block/gateway_computer_top.png")


# ================================================================== items
def items():
    def sprite(rows, pal, name):
        im = blank(); p = im.load()
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != ".":
                    p[x, y] = pal[ch]
        save(im, f"item/{name}.png")
    k = hexc("2a2d31")
    # Coolant bucket: the vanilla-like bucket shape (drawn here) with glowing blue-green fluid.
    sprite(["................", "................", "................", "...kkkkkkkkkk...", "..kMCCLCCCCCMk..",
            "..kMCCCCCLCCMk..", "..kMMCCCCCCMMk..", "...kMMMMMMMMk...", "...kMMMMMMMMk...", "...kDMMMMMMDk...",
            "....kMMMMMMk....", "....kDMMMMDk....", ".....kkkkkk.....", "................", "................", "................"],
           {"k": k, "M": METAL[4], "D": METAL[2], "C": COOL[3], "L": hexc("c8fff0")}, "coolant_bucket")
    sprite(["................", "................", "...kkkkkkkkkk...", "...kGGGgGGGGk...", "...kGBBGGyGGk...",
            "...kGBBGyyyGk...", "...kGGGGGGGGk...", "...kGSSGGgGGk...", "...kGSSSGGGGk...", "...kGGGGGBBGk...",
            "...kGgGGGBBGk...", "...kkkkkkkkkk...", "....y.y..y.y....", "................", "................", "................"],
           {"k": hexc("1e4d28"), "G": hexc("2f7a3a"), "g": hexc("4fae5a"), "y": hexc("d8b64a"), "B": DARK, "S": hexc("1a1a1a")},
           "damaged_component")
    sprite(["................", "................", ".....kkkkkk.....", "....kCcCcCck....", "...kcCcCcCcCk...",
            "...kCcCcCcCck...", "...kmmmmmmmmk...", "...kCcCcCcCck...", "...kcCcCcCcCk...", "...kCcCcCcCck...",
            "....kcCcCcCk....", ".....kkkkkk.....", "......L..L......", "................", "................", "................"],
           {"k": k, "C": COPPER_L, "c": COPPER, "m": METAL[3], "L": CABLE[2]}, "conductive_coil")
    sprite(["................", "................", "................", "......kkk.......", ".....kDNDk......",
            "....kDDDLNk.....", "...kDNDDDDk.....", "...kDDDNDDDk....", "...kDLNDDDNk....", "....kDDDDDDk....",
            ".....kkDNDk.....", ".......kkk......", "................", "................", "................", "................"],
           {"k": hexc("15181d"), "D": NEX_DARK[2], "N": NEX, "L": NEX_L}, "raw_nexite")
    sprite(["................", "................", ".......k........", "......kLk.......", ".....kNLNk......",
            ".....kNLNk......", "....kDNLNNk.....", "....kDNLNNk.....", "....kDNNLNk.....", "....kDDNNNk.....",
            ".....kDNNk......", "......kDk.......", ".......k........", "................", "................", "................"],
           {"k": hexc("0f4a52"), "D": NEX_D, "N": NEX, "L": NEX_L}, "nexite_crystal")
    sprite(["................", "................", "..kkkkkkkkkkkk..", "..kBBBBBBBBBBk..", "..kBNNBBBBNNBk..",
            "..kBNNByyBNNBk..", "..kBBBByyBBBBk..", "..kBNNByyBNNBk..", "..kBNNBBBBNNBk..", "..kBBBBBBBBBBk..",
            "..kkkkkkkkkkkk..", "..y.y.y..y.y.y..", "................", "................", "................", "................"],
           {"k": hexc("15181d"), "B": hexc("2a3a5a"), "N": NEX, "y": hexc("d8b64a")}, "memory_circuit")
    sprite(["................", "................", "...kkkkkkkkkk...", "..kLsLNLsLLLLk..", "..kLMsCMLsMLLk..",
            "..kNCSESCNsCNk..", "..kLMsCMLLMssk..", "..kLLsNLLsLLLk..", "...kkkkkkkkkk...", "....s..s...s....",
            "................", "................", "................", "................", "................", "................"],
           {"k": hexc("15181d"), "L": hexc("5a5e6a"), "N": shade(NEX, 0.6), "M": hexc("2a3a5a"), "C": shade(COPPER, 0.7),
            "E": hexc("2b3036"), "S": hexc("1a1a1a"), "s": hexc("1a1a1a")}, "interface_prototype")
    sprite(["................", "................", "...kkkkkkkkkk...", "..kLLLNLLLLLLk..", "..kLMLCMLCMLLk..",
            "..kNCCECCCNCNk..", "..kLMLCMLCMLLk..", "..kLLLNLLLLLLk..", "...kkkkkkkkkk...", "....y..y...y....",
            "................", "................", "................", "................", "................", "................"],
           {"k": hexc("15181d"), "L": hexc("7a8090"), "N": NEX, "M": hexc("2a3a5a"), "C": COPPER_L, "E": CYAN_L, "y": hexc("d8b64a")},
           "interface_module")
    spawn_egg("cable_worm", CABLE[1], ORANGE)
    spawn_egg("scrap_compactor", hexc("b5852a"), METAL[2])


# ================================================================== creatures
def cable_worm():
    sheath = [CABLE[0], CABLE[1], CABLE[2]]

    def seg(x, y, w, h):
        # Ribbed insulation with a coloured stripe along the top.
        if y == 0 and w > 2:
            return hexc("8e2a24") if x % 4 < 2 else hexc("6e201c")
        return sheath[1] if x % 2 else sheath[2] if y % 2 else sheath[0]

    def head_front(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return hexc("4a5058")
        if (x, y) in ((1, 1), (3, 1)):
            return hexc("15171a")                     # sockets where the lights sit
        return hexc("2b2f35")
    painters = {
        "segment": {"side": seg, "front": fill(COPPER), "back": fill(COPPER)},
        "thin": {"side": seg, "back": fill(COPPER)},
        "tail": {"side": seg, "back": fill(COPPER)},
        "tip": {"side": seg, "back": fill(COPPER_L)},
        "head": {"side": plated(hexc("3a3f46")), "front": head_front, "top": fill(hexc("4a5058")), "bottom": fill(hexc("2b2f35"))},
        "prong": {"side": fill(hexc("d8b64a")), "front": fill(hexc("f2d880"))},
        "jaw": {"side": fill(hexc("2b2f35")), "top": fill(hexc("15171a"))},
    }
    paint("cable_worm", "CableWormModel.java", 64, 32, painters)
    # Lights: off (nothing), head (orange sockets and prong glow), charge 1-3 (lights running toward the head).
    off = {k: {"side": NONE} for k in painters}
    paint("cable_worm_eyes_off", "CableWormModel.java", 64, 32, off)

    def head_glow(x, y, w, h):
        return ORANGE_L if (x, y) in ((1, 1), (3, 1)) else None
    for name, lit in (("head", ()), ("charge1", ("tip", "tail")), ("charge2", ("tip", "tail", "thin", "segment")),
                      ("charge3", ("tip", "tail", "thin", "segment"))):
        glow = {k: {"side": NONE} for k in painters}
        glow["head"] = {"side": NONE, "front": head_glow if name != "charge3" else (lambda x, y, w, h: CYAN_L if (x + y) % 2 == 0 else CYAN)}
        glow["prong"] = {"side": (lambda x, y, w, h: CYAN_L) if name.startswith("charge") else NONE,
                         "front": (lambda x, y, w, h: CYAN_L) if name.startswith("charge") else (lambda x, y, w, h: ORANGE)}
        for part in lit:
            glow[part] = {"side": lambda x, y, w, h: CYAN if y == 0 and x % 3 == 1 else None}
        paint(f"cable_worm_eyes_{name}", "CableWormModel.java", 64, 32, glow)


def scrap_compactor():
    body = hexc("b5852a")          # worn industrial yellow
    body_d = shade(body, 0.75)

    def track(x, y, w, h):
        return hexc("2a2b2d") if (x + y) % 3 else hexc("3a3b3e")

    def chassis_side(x, y, w, h):
        if y in (0, h - 1):
            return body_d
        if (x // 4 + y // 3) % 5 == 0:
            return RUST[1]
        if y == h // 2 and x % 6 < 3:
            return DARK if x % 2 else YELLOW                 # hazard strip
        return body if (x * 3 + y) % 11 else shade(body, 1.1)

    def intake_front(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return METAL[1]
        if y % 2 == 1:
            return METAL[3] if x % 2 else DARK                # rollers
        return hexc("15171a")
    plating = lambda x, y, w, h: [METAL[2], RUST[2], hexc("5c5148"), METAL[4], GREEN_PCB[1], hexc("3a3f46")][(x // 3 + (y // 3) * 2 + (x * y) % 3) % 6]
    painters = {
        "track": {"side": track, "front": track, "top": track},
        "chassis": {"side": chassis_side, "top": lambda x, y, w, h: body_d if (x + y) % 5 == 0 else body, "front": chassis_side},
        "chamber": {"side": plated(METAL[2]), "top": lambda x, y, w, h: METAL[1] if (x + y) % 4 else METAL[0], "front": plated(METAL[3])},
        "stack": {"side": fill(hexc("2b2f35")), "top": fill(hexc("15171a"))},
        "light": {"side": fill(hexc("4a5058")), "top": fill(hexc("2b2f35"))},
        "intake": {"side": fill(METAL[1]), "front": intake_front, "top": fill(body_d)},
        "arm": {"side": plated(body_d)},
        "claw": {"side": fill(METAL[3]), "front": fill(METAL[4])},
        "plating": {"side": plating, "top": plating, "front": plating, "bottom": NONE},
        "chamber_plating": {"side": plating, "top": plating, "front": plating, "bottom": NONE},
    }
    paint("scrap_compactor", "ScrapCompactorModel.java", 128, 64, painters)
    for name, c, l in (("amber", ORANGE, ORANGE_L), ("red", RED, RED_L)):
        glow = {k: {"side": NONE} for k in painters}
        glow["light"] = {"side": lambda x, y, w, h, c=c, l=l: l if y == 0 else c, "top": lambda x, y, w, h, l=l: l}
        glow["intake"] = {"side": NONE, "top": NONE, "front": lambda x, y, w, h, c=c: c if (x in (0, w - 1) and y in (1, 2)) else None}
        paint(f"scrap_compactor_eyes_{name}", "ScrapCompactorModel.java", 128, 64, glow)


def main():
    scrap_blocks(); nexite(); coolant(); batteries(); company(); display_screens()
    items()
    cable_worm(); scrap_compactor()


if __name__ == "__main__":
    main()
