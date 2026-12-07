#!/usr/bin/env python3
"""1.0.0 Alloy Armor textures: modular pieces painted per section with a material palette.

Nothing here is a finished picture of a material. Each piece has
  * inventory icon (32x32): one white mask per (section, tone) -> textures/item/alloy_armor/<piece>_r<s>_t<t>.png,
    tinted in game by the alloy_section tint source with the tone of that section's material; plus <piece>_seams.png
    (dark seams between sections and the inside of the helmet, never tinted);
  * worn armor (64x64 layout drawn at 2x = 128x128): an index map textures/alloy_armor/<piece>_index.png whose pixels
    say section (red = section * 32), tone (green = tone * 48) and seam (blue = 255). The client paints it with the
    palettes once per combination (AlloyArmorTextures) for the AlloyArmorModel, whose left arm and left leg have their
    own UVs (vanilla mirrors them, which would make both sides show the same material).
Tones: 0 outline, 1 shadow, 2 base, 3 light, 4 highlight. Sections are lettered like the Alloy Table patterns; left and
right are as seen from the front (recipe left = icon left = the wearer's right side).
Original art drawn in code. Also writes a gray fallback for the equipment asset and preview sheets (--preview DIR).
"""
import os, sys
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "crazyalloy_revival", "textures")
SEAM = (34, 28, 38, 255)
INSIDE = (46, 38, 50, 255)
INSIDE_TOP = (64, 54, 70, 255)
PIECES = ("helmet", "chestplate", "leggings", "boots")
SECTIONS = {"helmet": 5, "chestplate": 5, "leggings": 5, "boots": 4}

PALETTES = {  # same values as AlloyMaterials (outline, shadow, base, light, highlight)
    "jade": [0x06301E, 0x0F5A3A, 0x1F8A58, 0x3CBA78, 0x9EF0C0],
    "tourmaline": [0x4E0E2A, 0x8F2449, 0xB8305F, 0xE0487F, 0xFF9CC0],
    "nexite": [0x082A30, 0x0F4A52, 0x178F9C, 0x39E2E8, 0xB6FBFF],
    "unknown": [0x2A2A2A, 0x4A4A4A, 0x6E6E6E, 0x8E8E8E, 0xB4B4B4],
}

# ----------------------------------------------------------------------------------------------- icons (16 -> 32)
ICONS = {
    "helmet": [
        "................", "................", "................",
        "....aabbbbcc....",
        "...aaabbbbccc...",
        "...aaabbbbccc...",
        "...aaabbbbccc...",
        "...ddiiiiiiee...",
        "...ddiiiiiiee...",
        "...ddd....eee...",
        "...ddd....eee...",
        "....dd....ee....",
        "................", "................", "................", "................"],
    "chestplate": [
        "................", "................",
        ".aaaa......bbbb.",
        ".aaaa......bbbb.",
        ".aaaaccccccbbbb.",
        ".aaaaccccccbbbb.",
        ".aaaccccccccbbb.",
        "..aaccccccccbb..",
        "...dddddddddd...",
        "...dddddddddd...",
        "...dddddddddd...",
        "...eeeeeeeeee...",
        "...eeeeeeeeee...",
        "....eeeeeeee....",
        ".....eeeeee.....",
        "................"],
    "leggings": [
        "................", "................",
        "....bbbbbbbb....",
        "...abbbbbbbbc...",
        "...aabbbbbbcc...",
        "...aaaaaccccc...",
        "...aaaa..cccc...",
        "...aaaa..cccc...",
        "...aaaa..cccc...",
        "...dddd..eeee...",
        "...dddd..eeee...",
        "...dddd..eeee...",
        "...dddd..eeee...",
        "...dddd..eeee...",
        "................", "................"],
    "boots": [
        "................", "................", "................",
        "....aaa..bbb....",
        "...aaaa..bbbb...",
        "...aaaa..bbbb...",
        "...aaaa..bbbb...",
        "...aaaa..bbbb...",
        "...aaaa..bbbb...",
        "..ccccc..ddddd..",
        ".cccccc..dddddd.",
        ".cccccc..dddddd.",
        "..cccc....dddd..",
        "................", "................", "................"],
}


def icon_grid(piece):
    """32x32 grid of section index (0..), 'i' (inside) or None."""
    rows = ICONS[piece]
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), piece
    g = [[None] * 32 for _ in range(32)]
    for y in range(32):
        for x in range(32):
            c = rows[y // 2][x // 2]
            g[y][x] = "i" if c == "i" else (ord(c) - ord("a") if c != "." else None)
    return g


def shade_grid(g):
    """Per pixel: ('seam'|'inside'|'inside_top'|None) or (section, tone). Seams are drawn on the right/lower side of
    a boundary between two sections, outlines on the silhouette edge, bevels inside each plate."""
    h, w = len(g), len(g[0])
    at = lambda x, y: g[y][x] if 0 <= x < w and 0 <= y < h else None
    out = [[None] * w for _ in range(h)]
    seam = [[False] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            s = g[y][x]
            if isinstance(s, int):
                for dx, dy in ((-1, 0), (0, -1)):
                    n = at(x + dx, y + dy)
                    if isinstance(n, int) and n != s:
                        seam[y][x] = True
    for y in range(h):
        for x in range(w):
            s = g[y][x]
            if s is None:
                continue
            if s == "i":
                out[y][x] = "inside_top" if at(x, y - 1) != "i" else "inside"
                continue
            if seam[y][x]:
                out[y][x] = "seam"
                continue
            edge = any(at(x + dx, y + dy) is None for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if edge:
                out[y][x] = (s, 0)
                continue
            same = lambda dx, dy: at(x + dx, y + dy) == s and not seam[y + dy][x + dx] if 0 <= x + dx < w and 0 <= y + dy < h else False
            nb_edge = lambda dx, dy: (not same(dx, dy)) or any(at(x + dx + ex, y + dy + ey) is None for ex, ey in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if nb_edge(0, -1) or nb_edge(-1, 0):
                tone = 4
            elif nb_edge(0, 1) or nb_edge(1, 0):
                tone = 1
            elif nb_edge(0, -2) or nb_edge(-2, 0):
                tone = 3
            else:
                tone = 2
            out[y][x] = (s, tone)
    return out


# ------------------------------------------------------------------------------------- worn armor (64x64 at 2x)
S = 2  # pixels per model texel
LEFT, RIGHT = -1.0, 1.0  # s coordinate: -1 = wearer's right side (seen on the left from the front)


def box_faces(u0, v0, w, h, d):
    """UV rectangles of a model box (texels) with a function giving (s, height) for a point (fu, fv) in [0,1]^2."""
    lerp = lambda a, b, t: a + (b - a) * t
    return [
        ("top", (u0 + d, v0, w, d), lambda fu, fv: (lerp(LEFT, RIGHT, fu), 0.0)),
        ("bottom", (u0 + d + w, v0, w, d), lambda fu, fv: (lerp(LEFT, RIGHT, fu), 1.0)),
        ("right", (u0, v0 + d, d, h), lambda fu, fv: (LEFT, fv)),
        ("front", (u0 + d, v0 + d, w, h), lambda fu, fv: (lerp(LEFT, RIGHT, fu), fv)),
        ("left", (u0 + d + w, v0 + d, d, h), lambda fu, fv: (RIGHT, fv)),
        ("back", (u0 + d + w + d, v0 + d, w, h), lambda fu, fv: (lerp(RIGHT, LEFT, fu), fv)),
    ]


# Parts of the AlloyArmorModel (64x64): name -> (u0, v0, w, h, d)
PARTS = {
    "head": (0, 0, 8, 8, 8),
    "body": (16, 16, 8, 12, 4),
    "right_arm": (40, 16, 4, 12, 4),
    "left_arm": (40, 32, 4, 12, 4),
    "right_leg": (0, 16, 4, 12, 4),
    "left_leg": (0, 32, 4, 12, 4),
}


def helmet_region(part, face, s, hgt):
    if part != "head":
        return None
    if hgt < 0.5:
        return 0 if s < -0.34 else 2 if s > 0.34 else 1
    if face == "front" and abs(s) < 0.55:
        return None  # face opening
    if face == "bottom":
        return None
    return 3 if s < 0 else 4


def chest_region(part, face, s, hgt):
    if part == "body":
        return 2 if hgt < 0.34 else 3 if hgt < 0.67 else 4
    if part in ("right_arm", "left_arm"):
        if hgt > 0.7 or face == "bottom":
            return None
        return 0 if part == "right_arm" else 1
    return None


def leggings_region(part, face, s, hgt):
    if part == "body":
        return 1 if hgt >= 0.6 and face != "top" else None
    if part in ("right_leg", "left_leg"):
        if hgt > 0.8 or face == "top" or face == "bottom":
            return None
        right = part == "right_leg"
        return (0 if right else 2) if hgt < 0.42 else (3 if right else 4)
    return None


def boots_region(part, face, s, hgt):
    if part in ("right_leg", "left_leg"):
        if face == "top" or hgt < 0.5:
            return None
        right = part == "right_leg"
        return (0 if right else 1) if hgt < 0.76 else (2 if right else 3)
    return None


REGION_FN = {"helmet": helmet_region, "chestplate": chest_region, "leggings": leggings_region, "boots": boots_region}


def worn_grid(piece):
    """128x128 grid of section index or None, plus a face id per pixel (bevels and outlines stop at face edges)."""
    n = 64 * S
    g = [[None] * n for _ in range(n)]
    face_id = [[None] * n for _ in range(n)]
    fn = REGION_FN[piece]
    fid = 0
    for part, (u0, v0, w, h, d) in PARTS.items():
        for face, (fu0, fv0, fw, fh), coord in box_faces(u0, v0, w, h, d):
            fid += 1
            for py in range(fv0 * S, (fv0 + fh) * S):
                for px in range(fu0 * S, (fu0 + fw) * S):
                    fu = (px - fu0 * S + 0.5) / (fw * S)
                    fv = (py - fv0 * S + 0.5) / (fh * S)
                    s, hgt = coord(fu, fv)
                    r = fn(part, face, s, hgt)
                    if r is not None:
                        g[py][px] = r
                        face_id[py][px] = fid
    return g, face_id


def worn_shade(piece):
    g, faces = worn_grid(piece)
    n = len(g)
    # Treat each face as its own island: a neighbour on another face counts as outside.
    keyed = [[(faces[y][x], g[y][x]) if g[y][x] is not None else None for x in range(n)] for y in range(n)]

    class Grid(list):
        pass

    # shade_grid compares neighbours with ==; island keys make faces separate, sections differ by value.
    sec = [[None] * n for _ in range(n)]
    ids = {}
    for y in range(n):
        for x in range(n):
            k = keyed[y][x]
            if k is not None:
                sec[y][x] = ids.setdefault(k, len(ids))
    shaded = shade_grid_islands(sec, keyed)
    return shaded


def shade_grid_islands(sec, keyed):
    """Like shade_grid, but sections are (face, section) islands: seams only between two sections of the same face,
    outlines at face edges."""
    h, w = len(sec), len(sec[0])
    at = lambda x, y: keyed[y][x] if 0 <= x < w and 0 <= y < h else None
    out = [[None] * w for _ in range(h)]
    seam = [[False] * w for _ in range(h)]
    for y in range(h):
        for x in range(w):
            k = keyed[y][x]
            if k is None:
                continue
            for dx, dy in ((-1, 0), (0, -1)):
                nb = at(x + dx, y + dy)
                if nb is not None and nb[0] == k[0] and nb[1] != k[1]:
                    seam[y][x] = True
    for y in range(h):
        for x in range(w):
            k = keyed[y][x]
            if k is None:
                continue
            if seam[y][x]:
                out[y][x] = "seam"
                continue
            outside = lambda xx, yy: at(xx, yy) is None or at(xx, yy)[0] != k[0]
            if any(outside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out[y][x] = (k[1], 0)
                continue

            def diff(dx, dy):
                xx, yy = x + dx, y + dy
                return at(xx, yy) != k or seam[yy][xx] or any(outside(xx + ex, yy + ey) for ex, ey in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if diff(0, -1) or diff(-1, 0):
                tone = 4
            elif diff(0, 1) or diff(1, 0):
                tone = 1
            elif diff(0, -2) or diff(-2, 0):
                tone = 3
            else:
                tone = 2
            out[y][x] = (k[1], tone)
    return out


# ------------------------------------------------------------------------------------------------------ output
def rgb(c, a=255):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, a)


def paint(shaded, materials):
    h, w = len(shaded), len(shaded[0])
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = im.load()
    for y in range(h):
        for x in range(w):
            v = shaded[y][x]
            if v is None:
                continue
            if v == "seam":
                px[x, y] = SEAM
            elif v == "inside":
                px[x, y] = INSIDE
            elif v == "inside_top":
                px[x, y] = INSIDE_TOP
            else:
                s, t = v
                pal = PALETTES[materials[s] if s < len(materials) else "unknown"]
                px[x, y] = rgb(pal[t])
    return im


def index_map(shaded):
    h, w = len(shaded), len(shaded[0])
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = im.load()
    for y in range(h):
        for x in range(w):
            v = shaded[y][x]
            if v is None:
                continue
            px[x, y] = (0, 0, 255, 255) if v == "seam" else (v[0] * 32, v[1] * 48, 0, 255)
    return im


def save(im, rel):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)


def generate():
    for piece in PIECES:
        sh = shade_grid(icon_grid(piece))
        for s in range(SECTIONS[piece]):
            for t in range(5):
                im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
                for y in range(32):
                    for x in range(32):
                        if sh[y][x] == (s, t):
                            im.putpixel((x, y), (255, 255, 255, 255))
                save(im, f"item/alloy_armor/{piece}_r{s}_t{t}.png")
        seams = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        for y in range(32):
            for x in range(32):
                v = sh[y][x]
                if v in ("seam", "inside", "inside_top"):
                    seams.putpixel((x, y), {"seam": SEAM, "inside": INSIDE, "inside_top": INSIDE_TOP}[v])
        save(seams, f"item/alloy_armor/{piece}_seams.png")
        save(index_map(worn_shade(piece)), f"alloy_armor/{piece}_index.png")
    # Gray fallback for the equipment asset (only seen if the client-side composition is unavailable).
    hum = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    for piece in ("boots", "chestplate", "helmet"):
        hum.alpha_composite(paint(worn_shade(piece), ["unknown"] * 5))
    save(hum, "entity/equipment/humanoid/alloy.png")
    save(paint(worn_shade("leggings"), ["unknown"] * 5), "entity/equipment/humanoid_leggings/alloy.png")


def preview(out):
    os.makedirs(out, exist_ok=True)
    combos = {"jade": ["jade"] * 5, "tourmaline": ["tourmaline"] * 5, "nexite": ["nexite"] * 5,
              "mixed": ["jade", "tourmaline", "nexite", "tourmaline", "jade"]}
    for name, mats in combos.items():
        sheet = Image.new("RGBA", (4 * 34, 34), (198, 198, 198, 255))
        for i, piece in enumerate(PIECES):
            sheet.alpha_composite(paint(shade_grid(icon_grid(piece)), mats), (i * 34 + 1, 1))
        sheet.resize((sheet.width * 6, sheet.height * 6), Image.NEAREST).save(os.path.join(out, f"icons_{name}.png"))
        for piece in PIECES:
            paint(worn_shade(piece), mats).resize((512, 512), Image.NEAREST).save(os.path.join(out, f"worn_{piece}_{name}.png"))


if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        preview(sys.argv[2])
    else:
        generate()
