#!/usr/bin/env python3
"""0.9.0 part 3 textures for Crazy Alloy: Revival: the Casino's creatures and their drops.

Creatures: Living Card (64x32, one per suit: white face with the suit symbol big in the middle and small in two
corners, red lattice back, thin white edges); Living Die (64x32: white faces with black pips, 1 on top, 6 below,
2 front, 5 back, 3 and 4 on the sides, darker edges); Slot Machine (128x64: red cabinet, dark-grey lower panel,
white window with reels of cherry / bell / skull / seven, a marquee of bulbs, pale lever with a red knob) and its
lights layer (slot_machine_eyes.png: bulbs and reels only, drawn at full brightness while it is lit).
Items: four Throwing Cards, the six faces of the Random Die, three spawn eggs.
Original art drawn in code from the project owner's written descriptions; no pixels copied from anywhere.
Run by tools/gen_textures.py after gen_textures_v10b.
"""
import random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, art, save, blank
from gen_mobs_v3 import paint, fill, regions, check_layout
from gen_textures_v2 import box
from gen_textures_v6 import spawn_egg

rng = random.Random(1103)
NONE = lambda *a: None
WHITE, PAPER, EDGE = hexc("ffffff"), hexc("f7f6f1"), hexc("d9d7cf")
BLACK, RED = hexc("1d1d22"), hexc("cf2433")
SUIT_COLOR = {"spades": BLACK, "clubs": BLACK, "hearts": RED, "diamonds": RED}

BIG = {
    "spades": ["...#...", "..###..", ".#####.", "#######", "#######", "...#...", "..###.."],
    "clubs": ["..###..", "..###..", "##.#.##", "#######", "##.#.##", "...#...", "..###.."],
    "hearts": [".......", ".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."],
    "diamonds": ["...#...", "..###..", ".#####.", "#######", ".#####.", "..###..", "...#..."],
}
SMALL = {
    "spades": [".#.", "###", ".#."],
    "clubs": ["###", "###", ".#."],
    "hearts": ["#.#", "###", ".#."],
    "diamonds": [".#.", "###", ".#."],
}


def stamp(pattern, ox, oy, flip=False):
    pts = set()
    h = len(pattern)
    for y, row in enumerate(pattern):
        for x, ch in enumerate(row):
            if ch == "#":
                pts.add((ox + (len(row) - 1 - x if flip else x), oy + (h - 1 - y if flip else y)))
    return pts


# ================================================================== Living Card
def living_card(suit):
    col = SUIT_COLOR[suit]
    symbol = stamp(BIG[suit], 3, 7) | stamp(SMALL[suit], 1, 1) | stamp(SMALL[suit], 10, 18, flip=True)
    # A tiny "A" next to the corner symbols (top-left) and upside down (bottom-right).
    ace = stamp([".#.", "#.#", "###", "#.#"], 1, 5) - set() | stamp([".#.", "#.#", "###", "#.#"], 10, 13, flip=True)

    def face(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return EDGE
        if (x, y) in symbol:
            return col if (x + y) % 7 else shade(col, 1.25)
        if (x, y) in ace:
            return col
        return PAPER

    BACK, BACK_D = hexc("a8202c"), hexc("7c1620")

    def back(x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return EDGE
        if x in (1, w - 2) or y in (1, h - 2):
            return WHITE
        return mix(BACK, WHITE, 0.55) if (x + y) % 4 == 0 or (x - y) % 4 == 0 else (BACK if (x * 3 + y) % 5 else BACK_D)

    painters = {"card": {"side": fill(EDGE), "front": face, "back": back, "top": fill(WHITE), "bottom": fill(EDGE)}}
    regs = regions("LivingCardModel.java")
    check_layout(f"living_card_{suit}", regs, 64, 32)
    im = blank(64, 32)
    for name, (u, v, w, h, d) in regs.items():
        f = painters[name]
        box(im, u, v, w, h, d, f["side"], top=f["top"], front=f["front"], bottom=f["bottom"], back=f["back"])
    save(im, f"entity/living_card_{suit}.png")


# ================================================================== Living Die
PIPS = {  # 14x14 face, pip squares 2x2 at columns/rows 2, 6, 10
    1: [(6, 6)],
    2: [(2, 2), (10, 10)],
    3: [(2, 2), (6, 6), (10, 10)],
    4: [(2, 2), (10, 2), (2, 10), (10, 10)],
    5: [(2, 2), (10, 2), (6, 6), (2, 10), (10, 10)],
    6: [(2, 2), (10, 2), (2, 6), (10, 6), (2, 10), (10, 10)],
}
DIE, DIE_D, DIE_E, PIP = hexc("f6f5ef"), hexc("e6e4da"), hexc("cfccc0"), hexc("16161b")


def die_face(n):
    pips = set()
    for (px, py) in PIPS[n]:
        size = 3 if n == 1 else 2
        for dx in range(size):
            for dy in range(size):
                pips.add((px + dx - (1 if n == 1 else 0) + (1 if n == 1 else 0), py + dy))

    def f(x, y, w, h):
        if (x, y) in pips:
            return PIP if (x + y) % 3 else hexc("2c2c34")
        if x in (0, w - 1) or y in (0, h - 1):
            return DIE_E
        if x in (1, w - 2) or y in (1, h - 2):
            return DIE_D
        return DIE if rng.random() > 0.06 else DIE_D
    return f


def living_dice():
    paint("living_dice", "LivingDiceModel.java", 64, 32, {"die": {
        "top": die_face(1), "bottom": die_face(6), "front": die_face(2), "back": die_face(5), "right": die_face(3),
        "left": die_face(4), "side": die_face(3)}})


# ================================================================== Slot Machine
CAB, CAB_D, CAB_L = hexc("c8202a"), hexc("8e141c"), hexc("e2454d")
PANEL, PANEL_L = hexc("3a3d44"), hexc("4b4f58")
GOLD, GOLD_D = hexc("f2c12e"), hexc("b9861a")
REEL_BG = hexc("f8f8f6")
BULB, BULB_W = hexc("ffe066"), hexc("fff6d0")

SYMBOLS = {  # 4x4 reel faces
    "cherry": ["..g.", ".g.g", "rr.r", "rr.r"],
    "bell": [".yy.", "yyyy", "yyyy", ".bb."],
    "skull": ["kkkk", "wkkw", "kkkk", "k.k."],
    "seven": ["rrrr", "...r", "..r.", ".r.."],
}
SYM_PAL = {"g": hexc("3b9a3b"), "r": hexc("d81e2a"), "y": hexc("f2c12e"), "b": hexc("8a5a20"), "k": hexc("1d1d22"), "w": REEL_BG}


def symbol(name, rotate=0):
    rows = SYMBOLS[name]
    for _ in range(rotate):           # quarter turns clockwise
        rows = ["".join(rows[3 - c][r] for c in range(4)) for r in range(4)]

    def f(x, y, w, h):
        ch = rows[y][x]
        return REEL_BG if ch == "." else SYM_PAL[ch]
    return f


def cab_side(x, y, w, h):
    if y in (0, h - 1) or x in (0, w - 1):
        return CAB_D
    return CAB if (x * 7 + y * 3) % 11 else CAB_L


def lower_front(x, y, w, h):
    if x in (0, w - 1) or y in (0, h - 1):
        return CAB_D
    if x in (1, w - 2) or y in (1, h - 2):
        return CAB
    if y == 2 or x == 2:
        return PANEL_L
    if y == 4 and 5 <= x <= 8:
        return hexc("15161a")          # coin slot
    return PANEL


def upper_front(x, y, w, h):
    if x in (0, w - 1) or y in (0, h - 1):
        return CAB_D
    if y in (1, 11) or x in (1, w - 2):
        return GOLD if (x + y) % 2 else GOLD_D
    if 2 <= y <= 9:
        return REEL_BG                 # the window behind the reels
    return CAB


def marquee_front(x, y, w, h):
    if y in (0, h - 1):
        return CAB_D
    if y in (1, 2) and x % 2 == 1:
        return BULB if (x // 2) % 2 else BULB_W
    return CAB


def marquee_side(x, y, w, h):
    if y in (0, h - 1):
        return CAB_D
    if y in (1, 2) and x % 2 == 1:
        return BULB if (x // 2) % 2 else BULB_W
    return CAB


def slot_machine_painters(glow):
    """Painters for the cabinet (glow=False) or for its lights layer (glow=True: bulbs and reels only)."""
    def only(painter, keep):
        def f(x, y, w, h):
            c = painter(x, y, w, h)
            return c if keep(c) else None
        return f
    bulbs = lambda c: c in (BULB, BULB_W)
    reel_faces = {"front": symbol("cherry"), "top": symbol("bell"), "back": symbol("skull", 2), "bottom": symbol("seven", 2),
                  "side": fill(hexc("9a9da6"))}
    if glow:
        return {
            "lower": {"side": NONE}, "tray": {"side": NONE}, "upper": {"side": NONE},
            "marquee": {"side": only(marquee_side, bulbs), "front": only(marquee_front, bulbs), "top": NONE, "bottom": NONE},
            "reel": {"side": NONE, "front": reel_faces["front"], "top": reel_faces["top"], "back": reel_faces["back"], "bottom": reel_faces["bottom"]},
            "lever_hub": {"side": NONE}, "lever_rod": {"side": NONE}, "lever_knob": {"side": NONE},
        }
    rod = hexc("ebe4d0")
    return {
        "lower": {"side": cab_side, "front": lower_front, "top": fill(CAB_D), "bottom": fill(CAB_D)},
        "tray": {"side": fill(hexc("b8bcc4")), "top": fill(hexc("7d818a")), "bottom": fill(hexc("8b8f98"))},
        "upper": {"side": cab_side, "front": upper_front, "top": fill(CAB_D), "bottom": fill(CAB_D)},
        "marquee": {"side": marquee_side, "front": marquee_front, "top": fill(CAB_D), "bottom": fill(CAB_D)},
        "reel": reel_faces,
        "lever_hub": {"side": fill(hexc("8b8f98"))},
        "lever_rod": {"side": lambda x, y, w, h: rod if y % 3 else shade(rod, 0.9)},
        "lever_knob": {"side": lambda x, y, w, h: hexc("f06060") if (x == 0 and y == 0) else hexc("d82020"), "bottom": fill(hexc("a01818"))},
    }


def slot_machine():
    paint("slot_machine", "SlotMachineModel.java", 128, 64, slot_machine_painters(False))
    paint("slot_machine_eyes", "SlotMachineModel.java", 128, 64, slot_machine_painters(True))


# ================================================================== items
def items():
    for suit, col in SUIT_COLOR.items():
        pts = stamp(SMALL[suit], 6, 6)
        im = blank(); px = im.load()
        # A card held upright and slightly turned: white body with a grey outline and the suit in the middle.
        for y in range(2, 14):
            for x in range(4, 12):
                edge = x in (4, 11) or y in (2, 13)
                px[x, y] = EDGE if edge else PAPER
        for (x, y) in pts:
            px[x + 0, y + 1] = col
        big = stamp(SMALL[suit], 6, 7)
        for (x, y) in big:
            px[x, y] = col
        px[5, 3] = col
        px[10, 12] = col
        save(im, f"item/throwing_card_{suit}.png")
    for n in range(1, 7):
        im = blank(); px = im.load()
        for y in range(16):
            for x in range(16):
                px[x, y] = DIE_E if x in (0, 15) or y in (0, 15) else DIE
        spots = {1: [(7, 7)], 2: [(3, 3), (11, 11)], 3: [(3, 3), (7, 7), (11, 11)], 4: [(3, 3), (11, 3), (3, 11), (11, 11)],
                 5: [(3, 3), (11, 3), (7, 7), (3, 11), (11, 11)], 6: [(3, 3), (11, 3), (3, 7), (11, 7), (3, 11), (11, 11)]}[n]
        for (sx, sy) in spots:
            size = 3 if n == 1 else 2
            for dx in range(size):
                for dy in range(size):
                    px[sx + dx - (1 if n == 1 else 0), sy + dy - (1 if n == 1 else 0)] = PIP
        save(im, f"item/random_dice_{n}.png")
    spawn_egg("living_card", PAPER, RED)
    spawn_egg("living_dice", DIE, PIP)
    spawn_egg("slot_machine", CAB, GOLD)


def main():
    for suit in SUIT_COLOR:
        living_card(suit)
    living_dice(); slot_machine(); items()


if __name__ == "__main__":
    main()
