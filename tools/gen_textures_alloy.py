#!/usr/bin/env python3
"""0.8.0 Alloy System textures for Crazy Alloy: Revival.

Ores (stone and deepslate variants): Cobalt (strong blue), Chromite (discreet purple), Lead (grey with a lilac tint,
low contrast) and Jade (green, the special material of the Mushroom Depths). Items: Raw Cobalt, Raw Lead, Cobalt
Ingot, Lead Ingot, Chromite (an irregular mineral fragment), Jade and the Alloy Picker (its head uses the colours of
its own recipe: lead inside, cobalt outside, chromite at the tips). The Alloy Table (dark top on four legs, a big
purple and magenta ring pattern around a small green mark) and its 7x7 GUI.
Original art drawn in code from the project owner's written descriptions; no pixels copied from anywhere.
Run by tools/gen_textures.py after the stage 9 textures.
"""
import math
import random
from PIL import Image, ImageDraw
from gen_textures_v2 import hexc, shade, mix, save, blank, outline

rng = random.Random(20261204)

STONE = [hexc("7d7d7d"), hexc("747474"), hexc("858585"), hexc("6c6c6c"), hexc("8c8c8c")]
DEEP = [hexc("4d4d55"), hexc("45454c"), hexc("55555d"), hexc("3d3d44")]

# Mineral palettes: dark, mid, light, highlight.
COBALT = [hexc("12308c"), hexc("1f4fd0"), hexc("3a78f2"), hexc("8cc0ff")]
CHROMITE = [hexc("3e2450"), hexc("5e3a78"), hexc("7e559c"), hexc("a888c4")]
LEAD = [hexc("4e4a5a"), hexc("6c6680"), hexc("8a84a0"), hexc("b4aec8")]
JADE = [hexc("0f5a3a"), hexc("1f8a58"), hexc("3cba78"), hexc("9ef0c0")]


def noise(pal, size=16):
    im = blank(size, size)
    px = im.load()
    for y in range(size):
        for x in range(size):
            px[x, y] = rng.choice(pal)
    return im


# Inclusions as short segments (a mineral set into the rock), the same layout for both rock variants so the two
# blocks read as one ore.
SEGMENTS = [
    [(2, 3), (3, 3), (4, 4), (3, 4)],
    [(10, 2), (11, 2), (12, 3), (12, 4)],
    [(6, 8), (7, 8), (7, 9), (8, 9), (8, 10)],
    [(12, 9), (13, 10), (13, 11)],
    [(2, 12), (3, 12), (3, 13), (4, 13)],
    [(9, 13), (10, 13), (10, 14)],
]


def ore(base, pal, name, contrast=1.0):
    im = noise(base)
    px = im.load()
    dark, mid, light, high = pal
    for seg in SEGMENTS:
        for i, (x, y) in enumerate(seg):
            c = light if i == 0 else mid if i % 2 else rng.choice([mid, light])
            if contrast < 1.0:
                c = mix(px[x, y], c, contrast)
            px[x, y] = c
        # A dark rim under each segment and one bright pixel on top.
        x, y = seg[-1]
        if y + 1 < 16:
            px[x, y + 1] = mix(px[x, y + 1], dark, 0.8 * contrast)
        hx, hy = seg[0]
        px[hx, hy] = mix(px[hx, hy], high, contrast)
    save(im, f"block/{name}.png")


def ores():
    ore(STONE, COBALT, "cobalt_ore")
    ore(DEEP, COBALT, "deepslate_cobalt_ore")
    ore(STONE, CHROMITE, "chromite_ore", 0.85)
    ore(DEEP, [shade(c, 1.15) for c in CHROMITE], "deepslate_chromite_ore", 0.85)
    ore(STONE, LEAD, "lead_ore", 0.7)
    ore(DEEP, [shade(c, 1.2) for c in LEAD], "deepslate_lead_ore", 0.75)
    ore(STONE, JADE, "jade_ore")
    ore(DEEP, JADE, "deepslate_jade_ore")


# =================================================================== items
def shaded_shape(mask, pal, outline_col):
    """Fills the pixels of mask (set of (x, y)) with pal, light top-left, dark bottom-right, and outlines them."""
    dark, mid, light, high = pal
    im = blank()
    px = im.load()
    for (x, y) in mask:
        up = (x, y - 1) not in mask
        left = (x - 1, y) not in mask
        down = (x, y + 1) not in mask
        right = (x + 1, y) not in mask
        c = mid
        if up or left:
            c = light
        elif down or right:
            c = dark
        px[x, y] = c
    return outline(im, outline_col), px


def ingot(pal, name):
    # Long bar seen at an angle: a lighter top face, darker sides (as the reference describes).
    dark, mid, light, high = pal
    im = blank()
    px = im.load()
    top = [(x, y) for y in range(5, 9) for x in range(4 + (8 - y), 13 + (8 - y) - 1)]
    for (x, y) in top:
        px[x, y] = light if y > 5 else high
    side = [(x, y) for y in range(9, 12) for x in range(1 + (11 - y), 11 + (11 - y))]
    for (x, y) in side:
        px[x, y] = mid if y < 11 else dark
    end = [(x, y) for y in range(6, 12) for x in range(11 + (11 - y), 13 + (11 - y)) if (x, y) not in top]
    for (x, y) in end:
        if 0 <= x < 16:
            px[x, y] = dark
    px[6, 6] = high
    px[7, 6] = high
    im = outline(im, shade(dark, 0.55))
    save(im, f"item/{name}.png")


def raw(pal, name):
    dark, mid, light, high = pal
    mask = {(x, y) for y in range(3, 14) for x in range(3, 14)
            if (x - 8) ** 2 / 25.0 + (y - 8) ** 2 / 20.0 + 0.15 * math.sin(x * 1.7 + y) < 1.0}
    im, px = shaded_shape(mask, pal, shade(dark, 0.55))
    for (x, y) in [(6, 6), (10, 8), (7, 11)]:
        px[x, y] = high
    for (x, y) in [(9, 6), (5, 9), (11, 11)]:
        if (x, y) in mask:
            px[x, y] = dark
    save(im, f"item/{name}.png")


def chromite():
    # A compact, irregular fragment with a dark contour and purple interior.
    rows = [
        "......XX........",
        ".....XabX.......",
        "....XaabbXX.....",
        "...XaabbbccX....",
        "...XabbbcccdX...",
        "..XabbbbccdddX..",
        "..XabbbccccddX..",
        ".XabbbbcccdddX..",
        ".XabbbcccddddX..",
        "..XbbbcccddddX..",
        "..XbbccccdddX...",
        "...XbcccdddX....",
        "....XccddXX.....",
        ".....XXdX.......",
        "......XX........",
        "................",
    ]
    pal = {"X": hexc("1e1028"), "a": hexc("b896d4"), "b": hexc("8a60ac"), "c": hexc("6a4290"), "d": hexc("4a2a68")}
    im = blank()
    px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    px[5, 4] = hexc("e0ccf0")
    save(im, "item/chromite.png")


def jade():
    rows = [
        "................",
        "......XXXX......",
        "....XXabbbXX....",
        "...XaabbbcccX...",
        "..XaabbbbccccX..",
        "..XabbbbbccccX..",
        ".XabbbbbccccddX.",
        ".XbbbbbccccdddX.",
        ".XbbbbccccddddX.",
        "..XbbcccccdddX..",
        "..XbccccdddddX..",
        "...XccccdddX....",
        "....XXcddXX.....",
        "......XXX.......",
        "................",
        "................",
    ]
    pal = {"X": hexc("06301e"), "a": JADE[3], "b": JADE[2], "c": JADE[1], "d": JADE[0]}
    im = blank()
    px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    px[5, 3] = hexc("e6fff0")
    px[4, 4] = hexc("d0ffe4")
    save(im, "item/jade.png")


def alloy_picker():
    """Diagonal pickaxe like the recipe: stick from the bottom left, the head at the top right with lead inside,
    cobalt along the outer edge and chromite at both tips."""
    im = blank()
    px = im.load()
    stick_d, stick, stick_l = hexc("3f2a12"), hexc("6b4a22"), hexc("8e6a36")
    for i in range(11):
        x, y = 1 + i, 14 - i
        px[x, y] = stick
        if y + 1 < 16:
            px[x, y + 1] = stick_d
        if i % 3 == 0:
            px[x, y] = stick_l
    cob = COBALT
    led = LEAD
    chrom = CHROMITE
    # Outer cobalt arc: top row and right column.
    outer = [(x, 1) for x in range(5, 15)] + [(14, y) for y in range(1, 11)]
    inner = [(x, 2) for x in range(5, 14)] + [(13, y) for y in range(2, 10)]
    for (x, y) in inner:
        px[x, y] = led[2] if (x + y) % 3 else led[3]
    for (x, y) in outer:
        px[x, y] = cob[2] if (x + y) % 2 else cob[1]
    px[8, 1] = cob[3]
    px[14, 5] = cob[3]
    # Chromite tips.
    for (x, y) in [(3, 2), (4, 2), (4, 1), (3, 3), (14, 11), (14, 12), (13, 11), (13, 10)]:
        px[x, y] = chrom[2]
    px[3, 2] = chrom[3]
    px[14, 12] = chrom[1]
    # Where the head meets the handle.
    px[12, 3] = led[1]
    px[11, 4] = stick
    im = outline(im, hexc("17121e"))
    save(im, "item/alloy_picker.png")


def items():
    ingot(COBALT, "cobalt_ingot")
    ingot(LEAD, "lead_ingot")
    raw(COBALT, "raw_cobalt")
    raw(LEAD, "raw_lead")
    chromite()
    jade()
    alloy_picker()


# =================================================================== Alloy Table
BLACK = [hexc("15151b"), hexc("1a1a22"), hexc("1f1f28"), hexc("121217")]
GREY_BLUE = hexc("4a5a70")
GREY = hexc("5c5f66")
PURPLE = hexc("7a2ab8")
MAGENTA = hexc("c43ad0")
VIOLET = hexc("9a52e0")
GREEN = hexc("3cd070")


def table_top():
    im = noise(BLACK)
    px = im.load()
    c = 7.5
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - c, y - c)
            # Rings around the centre.
            if 2.2 <= r < 3.2:
                px[x, y] = MAGENTA
            elif 4.6 <= r < 5.5:
                px[x, y] = PURPLE
            elif 5.5 <= r < 6.2 and (x + y) % 2 == 0:
                px[x, y] = VIOLET
            # Bands from the outer ring to the edges, along the axes and the diagonals.
            if r >= 5.5:
                if x in (7, 8) or y in (7, 8):
                    px[x, y] = MAGENTA if r < 7.0 else PURPLE
                elif abs(x - y) == 0 or abs(x + y - 15) == 0:
                    px[x, y] = VIOLET
    # Small green mark in the centre.
    for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8)]:
        px[x, y] = GREEN
    px[7, 7] = hexc("8af0aa")
    # Grey-blue rim.
    for i in range(16):
        px[i, 0] = GREY_BLUE if i % 3 else GREY
        px[0, i] = GREY_BLUE if i % 3 else GREY
        px[i, 15] = shade(GREY_BLUE, 0.7)
        px[15, i] = shade(GREY_BLUE, 0.7)
    save(im, "block/alloy_table_top.png")


def table_side():
    """Side of the 3-pixel-thick top: dark with a grey-blue edge and the purple bands reaching it."""
    im = noise(BLACK)
    px = im.load()
    for x in range(16):
        px[x, 0] = GREY_BLUE
        px[x, 3] = shade(GREY_BLUE, 0.6)
        if x in (7, 8):
            px[x, 1] = MAGENTA
            px[x, 2] = PURPLE
        elif x in (0, 15):
            px[x, 1] = VIOLET
    save(im, "block/alloy_table_side.png")


def table_leg():
    im = noise(BLACK)
    px = im.load()
    for y in range(16):
        px[6, y] = shade(GREY, 0.8)
        px[9, y] = shade(GREY_BLUE, 0.6)
    for y in (4, 9, 13):
        px[7, y] = PURPLE
        px[8, y] = hexc("4a6ad0")
    save(im, "block/alloy_table_leg.png")


def table_bottom():
    im = noise([shade(c, 0.85) for c in BLACK])
    px = im.load()
    for i in range(16):
        px[i, 0] = px[0, i] = px[i, 15] = px[15, i] = shade(GREY_BLUE, 0.5)
    save(im, "block/alloy_table_bottom.png")


# =================================================================== GUI (must match AlloyTableMenu/Screen)
GUI_W, GUI_H = 312, 176
GRID_X, GRID_Y = 8, 18
RESULT_X, RESULT_Y = 206, 38
INV_X, INV_Y = 142, 94
RECIPES_X, RECIPES_Y = 246, 38
GOLD, GOLD_L, GOLD_D = hexc("e8b923"), hexc("ffe27a"), hexc("9a7410")


def gui():
    im = Image.new("RGBA", (512, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    W, H = GUI_W, GUI_H
    bg, light, darkc, black = hexc("c6c6c6"), hexc("ffffff"), hexc("555555"), hexc("000000")
    d.rectangle([0, 0, W - 1, H - 1], fill=bg)
    d.line([(0, 0), (W - 2, 0)], fill=black)
    d.line([(0, 0), (0, H - 2)], fill=black)
    d.line([(W - 1, 1), (W - 1, H - 1)], fill=black)
    d.line([(1, H - 1), (W - 1, H - 1)], fill=black)
    d.line([(1, 1), (W - 3, 1)], fill=light)
    d.line([(1, 1), (1, H - 3)], fill=light)
    d.line([(W - 2, 2), (W - 2, H - 2)], fill=darkc)
    d.line([(2, H - 2), (W - 2, H - 2)], fill=darkc)

    def slot(x, y, size=18):
        d.rectangle([x, y, x + size - 1, y + size - 1], fill=hexc("8b8b8b"))
        d.line([(x, y), (x + size - 2, y)], fill=hexc("373737"))
        d.line([(x, y), (x, y + size - 2)], fill=hexc("373737"))
        d.line([(x + 1, y + size - 1), (x + size - 1, y + size - 1)], fill=light)
        d.line([(x + size - 1, y + 1), (x + size - 1, y + size - 1)], fill=light)

    for r in range(7):
        for c in range(7):
            slot(GRID_X - 1 + c * 18, GRID_Y - 1 + r * 18)
    for r in range(3):
        for c in range(9):
            slot(INV_X - 1 + c * 18, INV_Y - 1 + r * 18)
    for c in range(9):
        slot(INV_X - 1 + c * 18, INV_Y + 57)

    # Arrow from the grid to the result.
    ax, ay = 156, RESULT_Y + 8
    d.polygon([(ax, ay - 4), (ax + 26, ay - 4), (ax + 26, ay - 9), (ax + 36, ay), (ax + 26, ay + 9), (ax + 26, ay + 4), (ax, ay + 4)],
              fill=hexc("8b8b8b"))

    # Golden result slot (26x26 around the 16x16 item).
    x0, y0 = RESULT_X - 5, RESULT_Y - 5
    d.rectangle([x0, y0, x0 + 25, y0 + 25], fill=GOLD)
    d.line([(x0, y0), (x0 + 24, y0)], fill=GOLD_D)
    d.line([(x0, y0), (x0, y0 + 24)], fill=GOLD_D)
    d.line([(x0 + 1, y0 + 25), (x0 + 25, y0 + 25)], fill=GOLD_L)
    d.line([(x0 + 25, y0 + 1), (x0 + 25, y0 + 25)], fill=GOLD_L)
    d.rectangle([RESULT_X - 1, RESULT_Y - 1, RESULT_X + 16, RESULT_Y + 16], fill=hexc("c9a028"))

    # Recipe guide panel: an inset strip where the screen draws one button per Alloy Table recipe.
    px0, py0 = RECIPES_X - 4, RECIPES_Y - 4
    d.rectangle([px0, py0, px0 + 61, py0 + 25], fill=hexc("a8a8a8"))
    d.line([(px0, py0), (px0 + 60, py0)], fill=hexc("373737"))
    d.line([(px0, py0), (px0, py0 + 24)], fill=hexc("373737"))
    d.line([(px0 + 1, py0 + 25), (px0 + 61, py0 + 25)], fill=light)
    d.line([(px0 + 61, py0 + 1), (px0 + 61, py0 + 25)], fill=light)

    # A thin purple and magenta band under the title, echoing the table's top.
    for x in range(4, W - 4):
        im.putpixel((x, 15), hexc("9a52e0") if (x // 4) % 2 else hexc("c43ad0"))
    save(im, "gui/container/alloy_table.png")


def main():
    ores()
    items()
    table_top()
    table_side()
    table_leg()
    table_bottom()
    gui()


if __name__ == "__main__":
    main()
