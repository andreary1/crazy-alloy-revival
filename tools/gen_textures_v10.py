#!/usr/bin/env python3
"""0.9.0 textures for Crazy Alloy: Revival: the Cloud Dimension.

Blocks: Cloud Block (soft white with faint blue-grey shading), the Mysterious Bean sprout (vivid green, thin curled
stem), the Giant Beanstalk (lime green fibres; concentric rings on the ends), the Beanstalk Leaf (big flat leaf with
veins) and the Cloud Teleport (an animated white and sky-blue spiral, 16 frames).
Items: Mysterious Bean (small, irregular, orange-brown), Special Fertilizer (a tied sack with red, green and blue
patches), the Giant spawn egg.
Creature: the Giant (128x64): yellowish beige skin, short messy brown hair, thick brows, small eyes, open brown vest,
very dark ragged trousers, bare feet with striped toes.
Original art drawn in code from the project owner's written descriptions; no pixels copied from anywhere.
Run by tools/gen_textures.py after the Alloy System textures.
"""
import math, os, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, art, save, blank, smooth_noise, T
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg

rng = random.Random(100)


def jitter(c, amount=0.08):
    return shade(c, 1.0 - amount / 2 + amount * rng.random())


# ================================================================== blocks
def cloud_block():
    n1, n2 = smooth_noise(16, 101), smooth_noise(16, 102)
    pal = [hexc("d6e0ec"), hexc("e2eaf3"), hexc("edf2f8"), hexc("f5f8fc"), hexc("fbfdff"), hexc("ffffff")]
    im = blank(); px = im.load()
    for y in range(16):
        for x in range(16):
            v = 0.65 * n1[y][x] + 0.35 * n2[y][x] + rng.uniform(-0.06, 0.06)
            px[x, y] = pal[max(0, min(5, int(v * 6.2)))]
    save(im, "block/cloud_block.png")


def mysterious_bean_sprout():
    G = hexc("3fd94a"); GD = hexc("1f9e2c"); GL = hexc("8af27e"); S = hexc("2fbf3c")
    rows = [
        "................",
        "................",
        "......LG........",
        ".....LGGd.......",
        ".....G..Gd......",
        "......d.G.......",
        "........G..LG...",
        "....GG..S.LGGd..",
        "...LGGd.S.G..d..",
        "...G..GdS.d.....",
        "....d..GS.......",
        ".......GS.......",
        "........S.......",
        ".......dS.......",
        ".......dS.......",
        ".......dS.......",
    ]
    save(art(rows, {"G": G, "d": GD, "L": GL, "S": S}), "block/mysterious_bean.png")


def beanstalk():
    base = hexc("8ed63c"); dark = hexc("66ad26"); deep = hexc("4f8f1c"); light = hexc("b4ec66")
    im = blank(); px = im.load()
    fibres = [0, 3, 4, 7, 10, 13]
    for y in range(16):
        for x in range(16):
            c = jitter(base, 0.08)
            if x in fibres:
                c = jitter(dark, 0.06)
            elif x - 1 in fibres and rng.random() < 0.6:
                c = jitter(light, 0.05)
            if (x * 7 + y * 3) % 23 == 0:
                c = deep
            px[x, y] = c
    save(im, "block/giant_beanstalk.png")
    # Ends: concentric rings, like a cut through the stalk.
    im = blank(); px = im.load()
    ring = [hexc("c6f27a"), hexc("9fe04c"), hexc("86cc38"), hexc("a8e65a"), hexc("78bc2e"), hexc("94d844"), hexc("5f9e22")]
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if max(abs(x - 7.5), abs(y - 7.5)) > 7.0:
                c = hexc("4f8f1c")
            else:
                c = ring[min(len(ring) - 1, int(d / 1.25))]
            px[x, y] = jitter(c, 0.05)
    save(im, "block/giant_beanstalk_top.png")


def leaf():
    base = hexc("4fbf34"); dark = hexc("2f8f22"); vein = hexc("8ee45e"); edge = hexc("24741a")
    im = blank(); px = im.load()
    for y in range(16):
        for x in range(16):
            c = jitter(base, 0.1)
            if x == y or x == y + 1:
                c = vein                                   # the midrib, corner to corner
            elif (x - y) % 5 == 0 and (x + y) % 2 == 0:
                c = shade(vein, 0.9)                       # side veins
            elif rng.random() < 0.08:
                c = dark
            if x in (0, 15) or y in (0, 15):
                c = jitter(edge, 0.08)
            px[x, y] = c
    save(im, "block/beanstalk_leaf.png")
    im = blank(); px = im.load()
    for y in range(16):
        for x in range(16):
            c = jitter(dark, 0.08) if y % 8 in (0, 7) else jitter(base, 0.1)
            if y % 8 == 3 and x % 3 == 0:
                c = vein
            px[x, y] = c
    save(im, "block/beanstalk_leaf_side.png")


def cloud_teleport():
    frames = 16
    sheet = Image.new("RGBA", (16, 16 * frames), (0, 0, 0, 255)); px = sheet.load()
    sky_in, sky_out = hexc("ffffff"), hexc("3f9cf0")
    for f in range(frames):
        rot = f / frames * math.tau
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = math.hypot(dx, dy)
                a = math.atan2(dy, dx)
                arm = math.cos(2 * (a - rot) + r * 0.75)            # two spiral arms turning inward
                glow = max(0.0, 1.0 - r / 10.5)
                c = mix(sky_out, hexc("9fd8ff"), glow)
                if arm > 0.55:
                    c = mix(c, sky_in, 0.55 + 0.45 * glow)
                elif arm > 0.25:
                    c = mix(c, hexc("d8f0ff"), 0.5)
                if r < 1.6:
                    c = sky_in
                if max(abs(dx), abs(dy)) > 7.0:
                    c = hexc("e8f6ff")                              # soft white rim
                px[x, f * 16 + y] = c
    save(sheet, "block/cloud_teleport.png")
    with open(os.path.join(T, "block", "cloud_teleport.png.mcmeta"), "w", encoding="utf-8") as fh:
        fh.write('{\n  "animation": {\n    "frametime": 2,\n    "interpolate": true\n  }\n}\n')
    im = blank(); p = im.load()
    for y in range(16):
        for x in range(16):
            p[x, y] = jitter(hexc("cfeaff"), 0.06)
    save(im, "block/cloud_teleport_edge.png")


# ================================================================== items
def items():
    bean = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "......kkk.......",
        ".....kLOOkk.....",
        "....kLOOOOOk....",
        "....kOOOOOODk...",
        "....kOOOdOODk...",
        ".....kOOODDk....",
        "......kkDkk.....",
        "........k.......",
        "................",
        "................",
        "................",
    ]
    save(art(bean, {"k": hexc("4a2610"), "O": hexc("c8742c"), "L": hexc("eaa45a"), "D": hexc("8e4c1c"), "d": hexc("5e3414")}),
         "item/mysterious_bean.png")
    sack = [
        "................",
        "......kkkk......",
        ".....kWWWWk.....",
        "......kTTk......",
        ".....kWccWk.....",
        "....kWccccWk....",
        "...kWRRccGGWk...",
        "...kWRRccGGWk...",
        "..kWccccccccWk..",
        "..kWccBBBBccWk..",
        "..kWccBBBBccWk..",
        "..kWccccccccWk..",
        "...kWccccccWk...",
        "....kWWWWWWk....",
        ".....kkkkkk.....",
        "................",
    ]
    save(art(sack, {"k": hexc("5a4630"), "W": hexc("f2ead8"), "c": hexc("d9c8a4"), "T": hexc("8a6a40"),
                    "R": hexc("d63a32"), "G": hexc("3ab84a"), "B": hexc("3a70d8")}), "item/special_fertilizer.png")
    spawn_egg("giant", hexc("e8c88a"), hexc("7a4a26"))


# ================================================================== Giant (128x64)
SKIN = hexc("e8c88a"); SKIN_D = hexc("c9a467"); SKIN_L = hexc("f4dca6")
HAIR = hexc("6b4423"); HAIR_D = hexc("4a2c14"); HAIR_L = hexc("85582f")
VEST = hexc("7a4a26"); VEST_D = hexc("5a3418"); VEST_L = hexc("93603a")
PANTS = hexc("2a2630"); PANTS_D = hexc("1a171e"); PANTS_L = hexc("3a3540")
BROW = hexc("3a2410"); EYE = hexc("1c140c")


def skin(x, y, w, h):
    r = rng.random()
    return SKIN_L if r < 0.1 else SKIN_D if r < 0.22 else jitter(SKIN, 0.06)


def hair(x, y, w, h):
    r = rng.random()
    return HAIR_L if r < 0.15 else HAIR_D if r < 0.35 else jitter(HAIR, 0.08)


def vest(x, y, w, h):
    r = rng.random()
    return VEST_L if r < 0.1 else VEST_D if r < 0.25 else jitter(VEST, 0.06)


def pants(x, y, w, h):
    r = rng.random()
    return PANTS_L if r < 0.12 else PANTS_D if r < 0.3 else jitter(PANTS, 0.06)


def giant():
    def face(x, y, w, h):
        if y == 3 and x in (1, 2, 3, 4, 5, 6) and x not in (3, 4):
            return BROW                                            # thick brows
        if y == 3 and x in (3, 4):
            return SKIN_D
        if y == 4 and x in (2, 5):
            return EYE                                             # small eyes
        if y == 4 and x in (1, 6):
            return hexc("f4f0e8")
        if y == 6 and 2 <= x <= 5:
            return hexc("9a6a44")                                  # mouth line
        return skin(x, y, w, h)

    fringe = {}
    def hair_front(x, y, w, h):
        if y < 2:
            return hair(x, y, w, h)
        if y == 2:
            return hair(x, y, w, h) if fringe.setdefault(x, rng.random() < 0.6) else None
        return None
    def hair_side(x, y, w, h):
        lim = 3 if (x + 1) % 3 else 4
        return hair(x, y, w, h) if y < lim else None
    def hair_back(x, y, w, h):
        lim = 5 if x % 2 else 4
        return hair(x, y, w, h) if y < lim else None

    def torso_front(x, y, w, h):
        if y >= h - 2:
            return pants(x, y, w, h)                               # the trousers' waistband
        if y in (3, 4) and x in (2, 3, 7, 8):
            return SKIN_D                                          # chest shading
        if x == 5 and 2 < y < h - 3:
            return SKIN_D
        return skin(x, y, w, h)
    def torso_side(x, y, w, h):
        return pants(x, y, w, h) if y >= h - 2 else skin(x, y, w, h)

    def vest_front(x, y, w, h):
        if y >= h - 2:
            return None
        if 4 <= x <= 6:
            return None                                            # open down the front
        if x in (3, 7):
            return VEST_L                                          # lighter edges along the opening
        return vest(x, y, w, h)
    def vest_side(x, y, w, h):
        return None if y >= h - 2 else vest(x, y, w, h)
    def vest_top(x, y, w, h):
        return None if 3 <= x <= 7 else vest(x, y, w, h)          # the neck and shoulders' opening

    def hand_front(x, y, w, h):
        return SKIN_D if x % 2 == 1 and y > 0 else skin(x, y, w, h)   # lines suggesting fingers
    def forearm_side(x, y, w, h):
        return SKIN_D if y == 0 else skin(x, y, w, h)              # the angle of the elbow

    torn = {}
    def leg_side(x, y, w, h):
        return pants(x, y, w, h) if y < 5 else skin(x, y, w, h)
    def pants_side(x, y, w, h):
        if y >= h - 2:
            key = (w, x, y)
            if torn.setdefault(key, rng.random() < (0.45 if y == h - 1 else 0.2)):
                return None                                        # the ragged hem
        return pants(x, y, w, h)
    def toes(x, y, w, h):
        return SKIN_D if x % 2 == 1 else SKIN_L                    # toes as light and dark stripes

    painters = {
        "torso": {"side": torso_side, "front": torso_front, "back": torso_side, "top": skin, "bottom": fill(PANTS_D)},
        "vest": {"side": vest_side, "front": vest_front, "back": vest_side, "top": vest_top, "bottom": lambda *a: None},
        "head": {"side": skin, "front": face, "back": skin, "top": skin, "bottom": fill(SKIN_D)},
        "hair": {"side": hair_side, "front": hair_front, "back": hair_back, "top": hair, "bottom": lambda *a: None},
        "nose": {"side": skin, "front": lambda x, y, w, h: SKIN_D if y == h - 1 else SKIN_L, "bottom": fill(SKIN_D)},
        "ear": {"side": fill(SKIN_D)},
        "upper_arm": {"side": skin, "top": skin, "bottom": fill(SKIN_D)},
        "forearm": {"side": forearm_side, "top": fill(SKIN_D), "bottom": fill(SKIN_D)},
        "hand": {"side": skin, "front": hand_front, "bottom": hand_front, "top": skin},
        "leg": {"side": leg_side, "top": fill(PANTS_D), "bottom": fill(SKIN_D)},
        "pants": {"side": pants_side, "top": fill(PANTS_D), "bottom": lambda *a: None},
        "toes": {"side": toes, "top": skin, "bottom": fill(SKIN_D)},
    }
    paint("giant", "GiantModel.java", 128, 64, painters)


def main():
    cloud_block(); mysterious_bean_sprout(); beanstalk(); leaf(); cloud_teleport(); items(); giant()


if __name__ == "__main__":
    main()
