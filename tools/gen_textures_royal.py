#!/usr/bin/env python3
"""1.0.0 textures, part 7: the Cloud King, the Royal Giant, the Royal Cloud Scepter, the crown and the cloud mass.

From the project owner's description: the King is an old Giant, with thick brows, wrinkles round the eyes, grey hair
and a long beard in angular locks, a massive gold crown with wide (some crooked) points and sky-blue stones, a dark red
cape trimmed with thick cloud-white fur, royal blue robes of cloth, leather and metal, wide worn gold bracelets, a belt
with a big buckle, and an oversized scepter (aged gold, blue bands, a metal crown round a stone of condensed cloud).
In the final phase the cape is torn and the robe worn (second texture). The Royal Giant keeps the Giant's skin and
face in a sky-blue tunic with a leather belt, a padded shoulder guard and boots, and carries a wooden kitchen spoon.
Original art drawn in code; no pixels copied from anywhere.
Run by tools/gen_textures.py after the Corrupted Sector textures (or alone: python3 tools/gen_textures_royal.py).
"""
import random
from gen_textures_v2 import hexc, shade, mix, save, blank, art
from gen_mobs_v3 import paint, fill
from gen_textures_v6 import spawn_egg

rng = random.Random(1270)
NONE = lambda *a: None

SKIN, SKIN_D, SKIN_L = hexc("dfb98c"), hexc("bf9568"), hexc("efd2ab")
WRINKLE = hexc("a87e56")
GREY = [hexc(c) for c in ("8e8e96", "a9a9b0", "bdbdc4", "d2d2d8")]
GREY_L = hexc("ececf0")
ROBE = [hexc(c) for c in ("1f3778", "28448f", "2f4f9e", "3a5cae")]
TRIM, TRIM_D = hexc("e2ad34"), hexc("a8781c")
CAPE = [hexc(c) for c in ("5a1018", "6c1520", "7a1a26", "862230")]
FUR = [hexc(c) for c in ("dfe4ee", "eaeef5", "f4f6fa", "ffffff")]
LEATHER, LEATHER_D = hexc("5e3c1e"), hexc("43280f")
GOLD = [hexc(c) for c in ("9a6e14", "c08c22", "dca836", "f2cf5e")]
GEM, GEM_L = hexc("4aa2f0"), hexc("a8dcff")
BOOT, BOOT_D = hexc("3b281a"), hexc("28190e")
TROUSER = [hexc(c) for c in ("18224a", "1e2a58", "243262")]
STONE = [hexc(c) for c in ("c8dcf4", "dceaff", "eef6ff", "ffffff")]
EYE = hexc("2a3446")


def jit(pal):
    return pal[rng.randrange(len(pal))]


def noisy(pal):
    return lambda x, y, w, h: jit(pal)


# ================================================================== Cloud King (128x128)
def cloud_king(worn):
    holes = {}

    def robe_tex(x, y, w, h):
        if worn and holes.setdefault(("r", w, x, y), rng.random() < 0.05):
            return None
        return jit(ROBE)

    def face(x, y, w, h):
        if y <= 1:
            return jit(GREY)                                      # hairline
        if y == 2 and x in (2, 3, 5, 6):
            return WRINKLE                                        # forehead lines
        if y == 4 and x in (2, 6):
            return EYE
        if y == 4 and x in (1, 7):
            return hexc("f2efe6")
        if y == 5 and x in (0, 1, 2, 6, 7, 8):
            return WRINKLE                                        # wrinkles round the eyes
        if y == 3 and x in (0, 8):
            return WRINKLE
        return SKIN_D if rng.random() < 0.18 else SKIN

    def head_side(x, y, w, h):
        return jit(GREY) if y < 3 or x >= w - 3 else (SKIN_D if rng.random() < 0.2 else SKIN)

    def hair_front(x, y, w, h):
        return jit(GREY) if y < 1 or (y == 1 and x % 3 != 1) else None

    def hair_side(x, y, w, h):
        return jit(GREY) if y < 4 or x >= w - 4 else None

    def hair_back(x, y, w, h):
        return GREY_L if rng.random() < 0.1 else jit(GREY)

    def beard(x, y, w, h):
        # Angular locks: each column one shade, darker toward the bottom edge.
        c = GREY[(x * 7 + 3) % 4]
        if y == h - 1:
            c = shade(c, 0.85)
        return GREY_L if rng.random() < 0.06 else c

    def brows(x, y, w, h):
        return GREY[1] if x in (3, 4) else GREY[0]

    def torso_front(x, y, w, h):
        if x in (5, 6, 7) and y < h - 3:
            return TRIM if x == 6 else robe_tex(x, y, w, h)       # a gold band down the front
        return robe_tex(x, y, w, h)

    def robe_front(x, y, w, h):
        # Open over the belly: the robe falls to both sides of it.
        if y >= 5 and 3 <= x <= 9:
            return None
        if x in (2, 10) and y >= 5:
            return TRIM
        return robe_tex(x, y, w, h)

    def robe_side(x, y, w, h):
        if y == h - 1:
            return TRIM_D
        return robe_tex(x, y, w, h)

    def belly(x, y, w, h):
        # The tunic over the belly: lighter blue cloth with a few folds.
        c = ROBE[3] if y % 3 else ROBE[2]
        return mix(c, hexc("ffffff"), 0.08)

    def belt(x, y, w, h):
        return LEATHER_D if y == h - 1 or (x % 5 == 0) else LEATHER

    def buckle(x, y, w, h):
        return GOLD[3] if (x + y) % 2 == 0 else GOLD[2]

    def collar(x, y, w, h):
        return jit(FUR)

    def cape_tex(x, y, w, h):
        if worn:
            if y >= h - 3 and holes.setdefault(("c", x, y), rng.random() < (0.55 if y == h - 1 else 0.25)):
                return None                                       # frayed hem
            if 3 < y < h - 3 and holes.setdefault(("ch", x, y), rng.random() < 0.04):
                return None                                       # tears
        if y >= h - 2 or x <= 0 or x >= w - 1:
            return jit(FUR)                                       # cloud-white fur border
        c = jit(CAPE)
        return shade(c, 0.85) if worn and rng.random() < 0.3 else c

    def crown(x, y, w, h):
        if y == 1 and x % 3 == 1:
            return GEM
        return GOLD[2] if y == 0 else jit(GOLD[:3])

    def point(x, y, w, h):
        return GOLD[3] if y == 0 else GOLD[2]

    def gem(x, y, w, h):
        return GEM_L if (x + y) % 2 == 0 else GEM

    def sleeve(x, y, w, h):
        if y >= h - 1:
            return TRIM
        return robe_tex(x, y, w, h)

    def forearm(x, y, w, h):
        return SKIN_D if rng.random() < 0.2 else SKIN

    def bracelet(x, y, w, h):
        c = jit(GOLD[1:])
        return shade(c, 0.8) if rng.random() < 0.2 else c        # worn by the years

    def hand(x, y, w, h):
        return SKIN_D if x % 2 == 1 and y > 0 else SKIN

    def shaft(x, y, w, h):
        if y % 9 in (4, 5):
            return hexc("3a6ad0")                                 # blue bands
        return GOLD[1] if x == 0 else GOLD[2]

    def ring(x, y, w, h):
        return GOLD[3]

    def cage(x, y, w, h):
        # Metal bars round the stone: the gaps let it show.
        return GOLD[2] if x in (0, w - 1) or y in (0, h - 1) or x == w // 2 else None

    def stone(x, y, w, h):
        return STONE[3] if (x, y) == (1, 1) else jit(STONE)

    def thigh(x, y, w, h):
        return jit(TROUSER)

    def boot(x, y, w, h):
        return BOOT_D if y == h - 1 else (BOOT if y > 0 else TRIM_D)

    painters = {
        "torso": {"side": robe_tex, "front": torso_front, "back": robe_tex, "top": robe_tex, "bottom": fill(ROBE[0])},
        "belly": {"side": belly, "front": belly, "top": belly, "bottom": belly},
        "robe": {"side": robe_side, "front": robe_front, "back": robe_side, "top": NONE, "bottom": NONE},
        "belt": {"side": belt, "top": NONE, "bottom": NONE},
        "buckle": buckle,
        "collar": {"side": collar, "top": collar, "bottom": collar},
        "cape": {"side": cape_tex, "front": cape_tex, "back": cape_tex, "top": fill(FUR[1]), "bottom": fill(FUR[0])},
        "head": {"side": head_side, "front": face, "back": hair_back, "top": noisy(GREY), "bottom": fill(SKIN_D)},
        "hair": {"side": hair_side, "front": hair_front, "back": hair_back, "top": noisy(GREY), "bottom": NONE},
        "hair_back": hair_back,
        "brows": brows,
        "nose": {"side": fill(SKIN), "front": lambda x, y, w, h: SKIN_D if y == h - 1 else SKIN_L, "bottom": fill(SKIN_D)},
        "moustache": beard,
        "beard": beard, "beard2": beard, "beard3": beard, "beard4": beard,
        "crown": {"side": crown, "top": NONE, "bottom": NONE},
        "crown_point": point, "crown_point_side": point, "gem": gem,
        "sleeve": {"side": sleeve, "top": robe_tex, "bottom": fill(TRIM)},
        "forearm": {"side": forearm, "top": fill(SKIN_D), "bottom": fill(SKIN_D)},
        "bracelet": {"side": bracelet, "top": NONE, "bottom": NONE},
        "hand": {"side": forearm, "front": hand, "bottom": hand, "top": forearm},
        "shaft": shaft, "gold_ring": ring, "ferrule": ring,
        "scepter_cage": {"side": cage, "top": cage, "bottom": cage},
        "scepter_stone": stone,
        "scepter_spike": fill(GOLD[3]),
        "thigh": {"side": thigh, "top": fill(ROBE[0]), "bottom": fill(TROUSER[0])},
        "boot": {"side": boot, "top": fill(BOOT), "bottom": fill(BOOT_D)},
        "boot_toe": {"side": fill(BOOT), "top": fill(BOOT), "bottom": fill(BOOT_D)},
    }
    import os
    regs = paint("cloud_king_worn" if worn else "cloud_king", "CloudKingModel.java", 128, 128, painters)
    return regs


# ================================================================== Royal Giant (128x64)
GSKIN, GSKIN_D, GSKIN_L = hexc("e8c88a"), hexc("c9a467"), hexc("f4dca6")
HAIR = [hexc(c) for c in ("4a2c14", "6b4423", "6b4423", "85582f")]
TUNIC = [hexc(c) for c in ("4a86c8", "5592d2", "5f9ddc", "6aa8e4")]
TUNIC_TRIM = hexc("f2f4f8")
WOOD = [hexc(c) for c in ("8a5a2e", "a06a38", "b07a44", "bc884f")]


def royal_giant():
    def skin(x, y, w, h):
        r = rng.random()
        return GSKIN_L if r < 0.1 else GSKIN_D if r < 0.22 else GSKIN

    def face(x, y, w, h):
        if y == 3 and 1 <= x <= 6 and x not in (3, 4):
            return hexc("3a2410")
        if y == 4 and x in (2, 5):
            return hexc("1c140c")
        if y == 4 and x in (1, 6):
            return hexc("f4f0e8")
        if y == 6 and 2 <= x <= 5:
            return hexc("9a6a44")
        return skin(x, y, w, h)

    def hair_front(x, y, w, h):
        return jit(HAIR) if y < 2 else None                     # tidy, combed back

    def hair_side(x, y, w, h):
        return jit(HAIR) if y < 3 or x >= w - 2 else None

    def hair_back(x, y, w, h):
        return jit(HAIR) if y < 6 else None

    def tunic(x, y, w, h):
        if y == 0:
            return TUNIC_TRIM
        return jit(TUNIC)

    def tunic_top(x, y, w, h):
        return None if 3 <= x <= 7 and 1 <= y <= 4 else jit(TUNIC)

    def skirt(x, y, w, h):
        if y == h - 1:
            return TUNIC_TRIM
        return shade(jit(TUNIC), 0.92 if x % 3 == 0 else 1.0)  # pleats

    def belt(x, y, w, h):
        return LEATHER_D if y == h - 1 else LEATHER

    def guard(x, y, w, h):
        return hexc("6e4524") if (x + y) % 3 == 0 else hexc("8a5a30")   # padded, quilted

    def leg(x, y, w, h):
        return hexc("3a3a4a") if y < 7 else BOOT

    def boot(x, y, w, h):
        return BOOT_D if y == h - 1 else BOOT

    def handle(x, y, w, h):
        return WOOD[0] if y % 7 == 0 else jit(WOOD[1:])

    def bowl(x, y, w, h):
        return WOOD[3] if 0 < x < w - 1 and 0 < y < h - 1 else WOOD[1]

    painters = {
        "torso": {"side": skin, "front": skin, "back": skin, "top": skin, "bottom": fill(LEATHER_D)},
        "tunic": {"side": tunic, "front": tunic, "back": tunic, "top": tunic_top, "bottom": NONE},
        "skirt": {"side": skirt, "top": NONE, "bottom": fill(TUNIC[0])},
        "belt": {"side": belt, "top": NONE, "bottom": NONE},
        "buckle": fill(hexc("d2a43a")),
        "head": {"side": skin, "front": face, "back": skin, "top": skin, "bottom": fill(GSKIN_D)},
        "hair": {"side": hair_side, "front": hair_front, "back": hair_back, "top": noisy(HAIR), "bottom": NONE},
        "nose": {"side": skin, "front": lambda x, y, w, h: GSKIN_D if y == h - 1 else GSKIN_L, "bottom": fill(GSKIN_D)},
        "ear": {"side": fill(GSKIN_D)},
        "upper_arm": {"side": tunic, "top": tunic, "bottom": fill(GSKIN_D)},
        "shoulder_guard": {"side": guard, "top": guard, "bottom": NONE},
        "forearm": {"side": skin, "top": fill(GSKIN_D), "bottom": fill(GSKIN_D)},
        "hand": {"side": skin, "front": lambda x, y, w, h: GSKIN_D if x % 2 == 1 and y > 0 else GSKIN, "bottom": skin, "top": skin},
        "leg": {"side": leg, "top": fill(hexc("3a3a4a")), "bottom": fill(BOOT_D)},
        "boot": {"side": boot, "top": NONE, "bottom": fill(BOOT_D)},
        "boot_toe": {"side": fill(BOOT), "top": fill(BOOT), "bottom": fill(BOOT_D)},
        "spoon_handle": handle,
        "spoon_bowl": {"side": bowl, "front": bowl, "back": fill(WOOD[1])},
        "spoon_rim": fill(WOOD[0]),
    }
    paint("royal_giant", "RoyalGiantModel.java", 128, 64, painters)


# ================================================================== items
def scepter(stone_cols, vapour):
    k = hexc("2a1c08")
    rows = [
        "..........vSv...",
        ".........GsSsG..",
        ".........gSSSg..",
        "........kGsSsGk.",
        ".........kGgGk..",
        "..........kbk...",
        ".........kgk....",
        "........kgk.....",
        ".......kbk......",
        "......kgk.......",
        ".....kgk........",
        "....kbk.........",
        "...kgk..........",
        "..kgk...........",
        ".kYk............",
        "..k.............",
    ]
    if not vapour:
        rows[0] = "..........kSk..."
    pal = {"k": k, "G": GOLD[2], "g": GOLD[1], "b": hexc("3a6ad0"), "Y": GOLD[3],
           "S": stone_cols[0], "s": stone_cols[1], "v": hexc("ffffff")}
    return art(rows, pal)


def items():
    save(scepter((STONE[2], STONE[1]), True), "item/royal_cloud_scepter.png")
    save(scepter((hexc("ffffff"), hexc("bfe6ff")), True), "item/royal_cloud_scepter_charged.png")
    save(scepter((hexc("8a96a8"), hexc("6a7486")), False), "item/royal_cloud_scepter_dim.png")
    stone = [
        "................",
        "......kkkk......",
        "....kkSSSSkk....",
        "...kSSWSSSssk...",
        "..kSSWWSSSsssk..",
        "..kSSSSSSSsssk..",
        ".kSSSSSSSSssssk.",
        ".kSSSSSSSsssssk.",
        ".ksSSSSSssssssk.",
        ".ksssSSsssssssk.",
        "..kssssssssssk..",
        "..kssssssssssk..",
        "...kssssssssk...",
        "....kkssssk.....",
        "......kkkk......",
        "................",
    ]
    save(art(stone, {"k": hexc("5a6c88"), "S": STONE[2], "s": STONE[0], "W": hexc("ffffff")}), "item/condensed_cloud_stone.png")
    crown = [
        "................",
        "................",
        "..Y....Y....Y...",
        "..YY..YYY..YY...",
        "..YGY.YGY.YGY...",
        "..YGGYGGGYGGY...",
        "..GGGGGGGGGGG...",
        "..kBkGGBGGkBk...",
        "..GGGGGGGGGGG...",
        "..ggggggggggg...",
        "...kkkkkkkkk....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    save(art(crown, {"Y": GOLD[3], "G": GOLD[2], "g": GOLD[1], "k": GOLD[0], "B": GEM}), "item/cloud_king_crown.png")
    mass = [
        "................",
        "................",
        "......WWWW......",
        "....WWWWWWWW....",
        "...WWWWWWWWWWl..",
        "..WWWWWWWWWWWll.",
        ".lWWWWWWWWWWWWl.",
        ".lWWWWWWWWWWWll.",
        ".llWWWWWWWWWlll.",
        "..lllWWWWWllll..",
        "...llllllllll...",
        ".....llllll.....",
        "................",
        "................",
        "................",
        "................",
    ]
    save(art(mass, {"W": hexc("ffffff"), "l": hexc("d6e2f2")}), "item/cloud_mass.png")
    spawn_egg("cloud_king", hexc("7a1a26"), GOLD[2])
    spawn_egg("royal_giant", TUNIC[1], hexc("e8c88a"))

    # The crown worn: the top rows of the head's sides on the humanoid armour layer (64x32).
    im = blank(64, 32)
    px = im.load()
    for face_x in (0, 8, 16, 24):          # right, front, left, back faces of the head (y 8..15)
        for x in range(8):
            px[face_x + x, 11] = GOLD[1]
            px[face_x + x, 10] = GEM if x in (2, 5) and face_x == 8 else GOLD[2]
            if x % 3 != 1:
                px[face_x + x, 9] = GOLD[2]
            if x % 3 == 0:
                px[face_x + x, 8] = GOLD[3]
    for x in range(8, 16):
        for y in range(0, 8):
            if x in (8, 15) or y in (0, 7):
                px[x, y] = GOLD[2]          # the band round the top
    save(im, "entity/equipment/humanoid/cloud_king_crown.png")


def main():
    cloud_king(False)
    cloud_king(True)
    royal_giant()
    items()


if __name__ == "__main__":
    main()
