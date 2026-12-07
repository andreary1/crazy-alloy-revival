#!/usr/bin/env python3
"""1.0.0 Alloy Armor data: four pieces made at the Alloy Table from sections of Jade, Tourmaline or Nexite Crystal.

Item models are composites: one generated model per section whose five layers (tones) are tinted by the
crazyalloy_revival:alloy_section tint source with that section's material palette, plus an untinted seams model.
Recipes use the sectioned patterns given by the project owner (letters = sections, dots = cells that stay empty);
they must match AlloyLayouts.java (checked by the game tests). Called by tools/gen_resources.py after gen_stage12.
"""
import gen_resources as G
from gen_resources import NS, A, D, write, ns, tag, has

PIECES = {"helmet": 5, "chestplate": 5, "leggings": 5, "boots": 4}
PATTERNS = {
    "helmet": ["AABBBCC", "AABBBCC", "DD...EE", "DD...EE", "DD...EE", ".......", "......."],
    "chestplate": ["AA...BB", "AACCCBB", "AACCCBB", ".DDDDD.", ".DDDDD.", ".EEEEE.", ".EEEEE."],
    "leggings": ["AABBBCC", "AABBBCC", "AA...CC", "AA...CC", "DD...EE", "DD...EE", "DD...EE"],
    "boots": [".......", ".......", ".AA.BB.", ".AA.BB.", ".AA.BB.", "CCC.DDD", "CCC.DDD"],
}
SLOT_TAG = {"helmet": "head_armor", "chestplate": "chest_armor", "leggings": "leg_armor", "boots": "foot_armor"}


def gen_assets():
    for piece, sections in PIECES.items():
        models = []
        for s in range(sections):
            write(f"{A}/models/item/alloy_armor/{piece}_r{s}.json", {
                "parent": "minecraft:item/generated",
                "textures": {f"layer{t}": f"{NS}:item/alloy_armor/{piece}_r{s}_t{t}" for t in range(5)}})
            models.append({"type": "minecraft:model", "model": f"{NS}:item/alloy_armor/{piece}_r{s}",
                           "tints": [{"type": f"{NS}:alloy_section", "section": s, "tone": t} for t in range(5)]})
        write(f"{A}/models/item/alloy_armor/{piece}_seams.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/alloy_armor/{piece}_seams"}})
        models.append({"type": "minecraft:model", "model": f"{NS}:item/alloy_armor/{piece}_seams"})
        write(f"{A}/items/alloy_{piece}.json", {"model": {"type": "minecraft:composite", "models": models}})
    # Worn look: the client replaces this texture by the composed one (AlloyArmorTextures); kept as a gray fallback.
    write(f"{A}/equipment/alloy.json", {"layers": {
        "humanoid": [{"texture": f"{NS}:alloy"}], "humanoid_leggings": [{"texture": f"{NS}:alloy"}]}})


def gen_recipes():
    for piece, pattern in PATTERNS.items():
        write(f"{D}/recipe/alloy_table/alloy_{piece}.json", {
            "type": f"{NS}:alloy_armor", "pattern": pattern, "result": f"{NS}:alloy_{piece}"})


def gen_tags():
    tag("item", NS, "alloy_armor_repair_materials", [ns("jade"), ns("tourmaline"), ns("nexite_crystal")])
    tag("item", NS, "alloy_armor", [ns(f"alloy_{p}") for p in PIECES])
    for piece, t in SLOT_TAG.items():
        tag("item", "minecraft", t, [ns(f"alloy_{piece}")])


def gen_advancements():
    pieces = {p: has(f"alloy_{p}") for p in PIECES}
    G.adv("alloy_armor", "the_alloy_table", "alloy_chestplate", "task", pieces, requirements=[list(pieces)])
    G.adv("full_alloy_set", "alloy_armor", "alloy_helmet", "goal", pieces)


def generate():
    gen_assets(); gen_recipes(); gen_tags(); gen_advancements()
