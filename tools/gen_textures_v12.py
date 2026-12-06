#!/usr/bin/env python3
"""1.0.0 textures, the "classics" batch.

From the project owner's descriptions: the Ogre is green with broad shoulders, a protruding belly, ears to the sides,
a prominent nose, small eyes, a wide mouth with light teeth at the corners and a ragged brown cloth at the waist; the
onion has a light beige bulb and green leaves (crop: short shoots, bigger leaves, the bulb top at the soil when ripe);
the gnome wears a red layered pointed hat, white beard, blue shirt, green trousers, black shoes and a dark belt with a
yellow buckle; the Jade set is the Tourmaline set recoloured to jade greens with the handles unchanged; the Miner's Hat
is dark with a band and a yellow front lamp; the Longsword is a big decorated biscuit.
Original art drawn in code (the Jade set is a recolour of this mod's own Tourmaline sprites). Run by
tools/gen_textures.py after gen_textures_v11b.
"""
import colorsys, os, random
from PIL import Image
from gen_textures_v2 import hexc, shade, mix, save, blank, T
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg

rng = random.Random(1200)
NONE = lambda *a: None
CLEAR = (0, 0, 0, 0)
# Jade greens, dark to light (from this mod's Jade gem sprite).
JADE = [hexc("0f5a3a"), hexc("1f8a58"), hexc("3cba78"), hexc("78dca5"), hexc("b4f0cc")]


def load(rel):
    return Image.open(os.path.join(T, rel)).convert("RGBA")


def sprite(rows, pal, name, size=16):
    im = blank(size, size); p = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch not in ". ":
                p[x, y] = pal[ch]
    save(im, f"item/{name}.png")


# ================================================================== Jade set (recolour of the Tourmaline set)
def jade_recolour(im):
    """Pink/magenta tourmaline pixels become jade greens of matching brightness; other colours (handles) stay."""
    out = im.copy(); p = out.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b_, a = p[x, y]
            if not a:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b_ / 255)
            if s > 0.35 and (h > 0.8 or h < 0.03):
                t = max(0.0, min(1.0, (v - 0.5) / 0.48))
                i = t * (len(JADE) - 1.001)
                lo = int(i)
                c = mix(JADE[lo], JADE[lo + 1], i - lo)
                p[x, y] = c[:3] + (a,)
    return out


def jade():
    for kind in ("sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots"):
        save(jade_recolour(load(f"item/tourmaline_{kind}.png")), f"item/jade_{kind}.png")
    for layer in ("humanoid", "humanoid_leggings"):
        save(jade_recolour(load(f"entity/equipment/{layer}/tourmaline.png")), f"entity/equipment/{layer}/jade.png")


# ================================================================== Miner's Hat
HAT, HAT_D, HAT_L, BAND = hexc("3a3530"), hexc("26221f"), hexc("4d4740"), hexc("7a5a2e")
LAMP, LAMP_L, LAMP_D, RIM = hexc("f2c230"), hexc("fff4b0"), hexc("b98a14"), hexc("9a9a96")


def miner_hat():
    sprite(["................", "................", "................", "......kkkk......", ".....kHHHHk.....",
            "....kHLLHHHk....", "....kHRYYRHk....", "...kHRYWYRHHk...", "...kHRYYYRHHk...", "..kBBBBBBBBBBk..",
            "..kHHHHHHHHHHk..", ".kDDDDDDDDDDDDk.", "..kkkkkkkkkkkk..", "................", "................", "................"],
           {"k": hexc("15130f"), "H": HAT, "L": HAT_L, "D": HAT_D, "B": BAND, "R": RIM, "Y": LAMP, "W": LAMP_L}, "miner_hat")
    # Worn layer (64x32 humanoid layout, head box 8x8x8 at u0 v0): the crown and the upper sides are the hat, a band
    # below, a short brim; the lamp sits on the front.
    im = blank(64, 32); p = im.load()

    def face(u, v, front=False, top=False):
        for y in range(8):
            for x in range(8):
                if top:
                    c = HAT if (x + y) % 5 else HAT_L
                elif y < 4:
                    c = HAT if (x * 3 + y) % 7 else HAT_L
                elif y == 4:
                    c = BAND
                elif y == 5:
                    c = HAT_D
                else:
                    continue
                if front and 2 <= x <= 5 and 0 <= y <= 3:
                    c = RIM if x in (2, 5) or y in (0, 3) else (LAMP_L if (x, y) == (3, 1) else LAMP if y < 3 else LAMP_D)
                p[u + x, v + y] = c
    face(8, 0, top=True)            # top
    face(0, 8); face(16, 8); face(24, 8)  # right, left, back
    face(8, 8, front=True)          # front
    save(im, "entity/equipment/humanoid/miner_hat.png")


# ================================================================== Onion and its crop
BULB, BULB_L, BULB_D, SKIN = hexc("e8dcc0"), hexc("f6efdc"), hexc("c8b48c"), hexc("b08a5a")
LEAF, LEAF_L, LEAF_D = hexc("4f9a3a"), hexc("7cc45a"), hexc("2f6a26")


def onion():
    pal = {"k": hexc("6a5232"), "B": BULB, "L": BULB_L, "D": BULB_D, "S": SKIN, "g": LEAF, "G": LEAF_L, "d": LEAF_D}
    sprite(["................", ".......G..g.....", "......Gg.gd.....", "......gG.g......", ".......gdg......",
            "......kSDSk.....", ".....kBLLBDk....", "....kBLLBBBDk...", "....kBLBBBBDk...", "....kBBBBBBDk...",
            "....kDBBBBDDk...", ".....kDBBDDk....", "......kSSSk.....", ".......S.S......", "................", "................"],
           pal, "onion")
    sprite(["................", "................", "................", "................", "........k.......",
            "....k..kSk......", "...kSk..k...k...", "....k.......kSk.", "........k....k..", ".......kSk......",
            "..k.....k...k...", ".kSk........kSk.", "..k......k...k..", "........kSk.....", ".........k......", "................"],
           {"k": hexc("3a2c1a"), "S": hexc("2a2a22")}, "onion_seeds")
    # Crop stages (crop cross model; 16x16, bottom = soil level).
    for s in range(4):
        im = blank(); p = im.load()
        heights = (4, 7, 10, 12)[s]
        for stem in (3, 7, 12):
            off = (stem * 7) % 3
            for y in range(16 - heights - off % 2, 16):
                lean = 0 if y > 12 else (1 if (stem + y) % 5 == 0 else 0)
                x = stem + lean
                p[x, y] = LEAF_L if y < 16 - heights + 2 else LEAF if (x + y) % 3 else LEAF_D
            if s >= 1:
                for y in range(16 - heights + 2, 16 - 1, 3):
                    p[stem - 1, y] = LEAF
            if s >= 2:
                for y in range(16 - heights + 3, 16 - 2, 4):
                    p[stem + 1, y] = LEAF_L
        if s == 3:
            # The pale bulb tops peeking out of the soil.
            for cx in (3, 8, 12):
                for x in range(cx - 1, cx + 2):
                    for y in (13, 14, 15):
                        if 0 <= x < 16:
                            p[x, y] = BULB_L if y == 13 and x == cx - 1 else BULB if y < 15 else BULB_D
                p[cx, 12] = LEAF_D
        save(im, f"block/onion_stage{s}.png")


# ================================================================== Gnome statue atlas (see gen_stage12.SW)
def gnome():
    im = blank(); p = im.load()
    sw = {"hat": (0, 0, 4, 4, hexc("c8302a")), "hat_d": (4, 0, 8, 4, hexc("a02420")), "skin": (8, 0, 12, 4, hexc("f2cfae")),
          "beard": (12, 0, 16, 4, hexc("f4f4f0")), "shirt": (0, 4, 4, 8, hexc("2f5fc0")), "pants": (4, 4, 8, 8, hexc("3e8a3a")),
          "shoes": (8, 4, 12, 8, hexc("1c1c1e")), "belt": (12, 4, 16, 8, hexc("3a2a1e")), "buckle": (0, 8, 2, 10, hexc("f2c230"))}
    for name, (u0, v0, u1, v1, c) in sw.items():
        for y in range(v0, v1):
            for x in range(u0, u1):
                p[x, y] = shade(c, 0.92) if (x + y) % 3 == 0 and name not in ("buckle",) else c
    skin = hexc("f2cfae")
    for y in range(8, 11):
        for x in range(8, 13):
            p[x, y] = skin
    p[9, 8] = p[11, 8] = hexc("1e1e28")       # eyes
    p[10, 9] = hexc("e0a080")                  # nose
    p[9, 10] = p[11, 10] = hexc("e8b898")      # cheeks
    save(im, "block/gnome_statue.png")


# ================================================================== Candy weapons
GB, GB_L, GB_D, GB_K = hexc("c07a32"), hexc("d99a4e"), hexc("8a4d18"), hexc("4a2a0e")
ICING, RED_C, GREEN_C, PINK_C = hexc("fbfbf4"), hexc("e2303a"), hexc("3cba5a"), hexc("f28ab8")


def longsword():
    # 32x32: a broad biscuit blade from the bottom-left grip to the top-right tip, a white icing zigzag along it and
    # candy dots; a dark gingerbread grip, a pink gumdrop guard and a red pommel.
    im = blank(32, 32); p = im.load()
    r2 = 2 ** 0.5
    for y in range(32):
        for x in range(32):
            px, py = x + 0.5, y + 0.5
            along = (px + 31 - py) / r2           # 0 at the bottom-left corner, ~43 at the top-right
            perp = (px + py - 31) / r2            # across the blade
            if 11 <= along <= 42:
                half = 2.6 if along < 37 else 2.6 * (42 - along) / 5
                if abs(perp) <= half:
                    edge = abs(perp) > half - 0.9
                    c = GB_K if edge else GB_L if perp < -0.6 else GB_D if perp > 0.9 else GB
                    # Icing zigzag down the middle and candy dots.
                    zig = ((int(along) // 2) % 2) * 1.2 - 0.6
                    if not edge and abs(perp - zig) < 0.5 and along < 38:
                        c = ICING
                    if not edge and int(along) % 7 == 3 and abs(perp + zig * 1.6) < 0.6 and along < 36:
                        c = RED_C if int(along) % 14 == 3 else GREEN_C
                    p[x, y] = c
            elif 9 <= along < 11 and abs(perp) <= 4.6:
                p[x, y] = GB_K if abs(perp) > 3.7 else PINK_C if int(perp + 10) % 2 else hexc("e060a0")   # guard
            elif 2.5 <= along < 9 and abs(perp) <= 1.3:
                p[x, y] = GB_K if abs(perp) > 0.6 else (hexc("6a3a14") if int(along) % 2 else GB_D)       # grip
            elif along < 2.5 and abs(perp) <= 1.9:
                p[x, y] = hexc("ff8a8a") if (x, y) == (1, 29) else RED_C                                 # pommel
    save(im, "item/gingerbread_longsword.png")


def cannon():
    sprite(["................", "................", "...........kkk..", "..........kGGGk.", ".........kGLWGk.",
            "........kGLWGGk.", ".......kGWGGWk..", "......kGLGGWk...", ".....kGWGGLk....", "....kGGWGLk.....",
            "...kdGGGGk......", "..kdddGGk.......", "..kRRdkk........", ".kRrRk..........", ".kRRk...........", "..kk............"],
           {"k": GB_K, "G": GB, "L": GB_L, "W": ICING, "d": GB_D, "R": RED_C, "r": hexc("ff8a8a")}, "gingerbread_cannon")


def hook():
    sprite(["................", "........kkk.....", ".......kPPPk....", "......kPWPPPk...", ".....kPPPPpPk...",
            "......kPPpPk....", ".......kkkkk....", ".........t......", "........t.......", "........t.......",
            ".........t......", "..........t.....", "......mm...t....", ".....m..m..t....", "......m....mm...", "............m..."],
           {"k": hexc("c04a86"), "P": PINK_C, "p": hexc("e0609a"), "W": hexc("ffe0f0"), "t": hexc("f6b8d6"), "m": hexc("8a8a96")},
           "cotton_candy_hook")


# ================================================================== Ogre (128x64, OgreModel)
OG, OG_L, OG_D, OG_K = hexc("6a9a3a"), hexc("82b24c"), hexc("4e7a2a"), hexc("2e4a18")
CLOTH, CLOTH_D, CLOTH_L = hexc("7a5230"), hexc("5a3a1e"), hexc("94683e")
TOOTH = hexc("f0ead2")


def ogre():
    def skin(x, y, w, h):
        r = (x * 7 + y * 13 + (x * y) % 3) % 17
        return OG_L if r == 0 else OG_D if r == 9 else mix(OG, OG_L, 0.25) if r in (4, 13) else OG

    def torso_front(x, y, w, h):
        if y < 2 and 4 <= x < w - 4:
            return OG_D                          # collarbone shadow
        if x in (w // 2 - 1, w // 2) and 3 <= y <= 5:
            return OG_D                          # chest line
        return skin(x, y, w, h)

    def belly(x, y, w, h):
        if (x, y) == (w // 2, h // 2 + 1):
            return OG_K                          # navel
        if y == 0:
            return OG_L
        return OG_L if (x - w // 2) ** 2 + (y - h // 2) ** 2 < 10 and (x + y) % 3 == 0 else skin(x, y, w, h)

    def head_front(x, y, w, h):
        # Small eyes, heavy brow, wide dark mouth across the lower face.
        if y == 3 and 2 <= x <= w - 3:
            return OG_D                          # brow
        if y == 4 and x in (3, w - 4):
            return hexc("1a1a10")                # eyes
        if y == 4 and x in (2, w - 3):
            return hexc("e8e8c8")
        if y == 8 and 2 <= x <= w - 3:
            return hexc("3a1a12")                # mouth
        if y == 9 and 3 <= x <= w - 4:
            return OG_D
        return skin(x, y, w, h)

    def head_top(x, y, w, h):
        return OG_D if (x * y) % 7 == 1 else skin(x, y, w, h)

    def cloth(x, y, w, h):
        # Ragged hem: some bottom pixels missing, stitched patches.
        if y == h - 1 and (x * 5) % 4 == 0:
            return CLEAR
        if y == h - 2 and (x * 3) % 7 == 0:
            return CLEAR
        if y == 0:
            return CLOTH_D
        return CLOTH_L if (x + y * 3) % 9 == 0 else CLOTH_D if (x * 2 + y) % 7 == 0 else CLOTH

    def nose(x, y, w, h):
        return OG_L if y == 0 else OG_D if y == h - 1 else OG

    def ear(x, y, w, h):
        return OG_D if x == 0 or y == h - 1 else OG

    def hand(x, y, w, h):
        return OG_D if y >= h - 3 and (x + y) % 2 == 0 else skin(x, y, w, h)

    def leg(x, y, w, h):
        return OG_K if y >= h - 2 else skin(x, y, w, h)

    painters = {
        "torso": {"side": skin, "front": torso_front, "back": skin, "top": skin, "bottom": skin},
        "belly": {"side": skin, "front": belly, "top": skin, "bottom": skin},
        "cloth": {"side": cloth, "front": cloth, "back": cloth, "top": fill(CLOTH_D), "bottom": NONE},
        "head": {"side": skin, "front": head_front, "back": skin, "top": head_top, "bottom": skin},
        "nose": {"side": nose, "front": nose, "top": fill(OG_L), "bottom": fill(OG_D)},
        "ear": {"side": ear, "front": ear, "top": fill(OG), "bottom": fill(OG_D)},
        "tooth": fill(TOOTH),
        "arm": {"side": hand, "front": hand, "top": skin, "bottom": fill(OG_D)},
        "leg": {"side": leg, "front": leg, "top": skin, "bottom": fill(OG_K)},
    }
    paint("ogre", "OgreModel.java", 128, 64, painters)


def minion():
    # The Warrior's texture with a mint-green headband instead of red (allied minions are easy to tell apart).
    im = load("entity/gingerbread_warrior.png"); p = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b_, a = p[x, y]
            if a and r > 150 and g < 60 and b_ < 70:
                f = r / 242
                p[x, y] = (int(70 * f), int(205 * f), int(140 * f), a)
    save(im, "entity/gingerbread_minion.png")


def eggs():
    spawn_egg("ogre", OG, CLOTH)
    spawn_egg("gingerbread_minion", GB, hexc("46cd8c"))


def main():
    jade(); miner_hat(); onion(); gnome(); longsword(); cannon(); hook(); ogre(); minion(); eggs()


if __name__ == "__main__":
    main()
