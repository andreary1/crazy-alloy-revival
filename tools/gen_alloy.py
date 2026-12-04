#!/usr/bin/env python3
"""0.8.0 data: the Alloy System. The conventional metals Cobalt, Chromite and Lead (stone and deepslate ores, raw
metal, ingots), Jade (the special material of the Mushroom Depths), the new placement of Tourmaline (Candy Cave only),
the Alloy Table (7x7 grid) with its one recipe, the Alloy Picker, and the tags that keep Jade and Tourmaline ores
for the Alloy Picker alone.

Ore biomes and heights come from the original mod's configuration as the project owner reported it; they are the
defaults of the common config (section "ores"), read by the crazyalloy_revival:alloy_ores biome modifier and the
crazyalloy_revival:alloy_ore placement. Vein sizes are revival choices.

Called by tools/gen_resources.py after gen_stage9 (tags are merged; files of the same name are replaced).
"""
import json
import os
from gen_resources import NS, A, D, ROOT, write, ns, flat_item, handheld_item, item_def, simple_state, tag, adv, has, \
    drop_self, silk_or, shaped, cooking

W = f"{D}/worldgen"
METALS = ["cobalt", "chromite", "lead"]
SPECIAL = ["tourmaline", "jade"]
ORES = METALS + SPECIAL
# What each ore drops without Silk Touch.
DROPS = {"cobalt": "raw_cobalt", "chromite": "chromite", "lead": "raw_lead", "tourmaline": "tourmaline", "jade": "jade"}
# Vein size of the stone and the deepslate feature (revival choices).
SIZES = {"cobalt": (8, 8), "chromite": (6, 6), "lead": (8, 8), "tourmaline": (7, 7), "jade": (6, 6)}

# The Alloy Picker exactly as in the original (C: Cobalt Ingot, L: Lead Ingot, X: Chromite, G: Stick, space: empty).
ALLOY_PICKER_PATTERN = [
    " XCCCCC",
    "XXLLLLC",
    "   GGLC",
    "  GGGLC",
    " GGG LC",
    "GGG  XX",
    "GG   X ",
]


def ore_blocks(m):
    return [f"{m}_ore", f"deepslate_{m}_ore"]


# =================================================================== assets
def gen_assets():
    for m in METALS + ["jade"]:
        for b in ore_blocks(m):
            write(f"{A}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{b}"}})
            simple_state(b)
            item_def(b, f"{NS}:block/{b}")
    for i in ["raw_cobalt", "raw_lead", "cobalt_ingot", "lead_ingot", "chromite", "jade"]:
        flat_item(i)
    handheld_item("alloy_picker")

    # Alloy Table: a 3-pixel top on four 3x3 legs, open on every side.
    t = lambda n: f"{NS}:block/alloy_table_{n}"
    side = lambda: {"uv": [0, 0, 16, 3], "texture": "#side"}
    elements = [{"from": [0, 13, 0], "to": [16, 16, 16], "faces": {
        "up": {"uv": [0, 0, 16, 16], "texture": "#top"}, "down": {"uv": [0, 0, 16, 16], "texture": "#bottom"},
        "north": side(), "south": side(), "east": side(), "west": side()}}]
    for (x, z) in [(1, 1), (12, 1), (1, 12), (12, 12)]:
        leg = {"uv": [6, 3, 9, 16], "texture": "#leg"}
        elements.append({"from": [x, 0, z], "to": [x + 3, 13, z + 3], "faces": {
            "north": dict(leg), "south": dict(leg), "east": dict(leg), "west": dict(leg),
            "down": {"uv": [6, 6, 9, 9], "texture": "#leg", "cullface": "down"}}})
    write(f"{A}/models/block/alloy_table.json", {"parent": "minecraft:block/block", "textures": {
        "particle": t("side"), "top": t("top"), "bottom": t("bottom"), "side": t("side"), "leg": t("leg")}, "elements": elements})
    simple_state("alloy_table")
    item_def("alloy_table", f"{NS}:block/alloy_table")


# =================================================================== loot
def gen_loot():
    for m in ORES:
        if m == "tourmaline":
            continue  # stage 1 table: Tourmaline with Fortune
        for b in ore_blocks(m):
            write(f"{D}/loot_table/blocks/{b}.json", silk_or(b, {"type": "minecraft:item", "name": ns(DROPS[m]), "functions": [
                {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"function": "minecraft:explosion_decay"}]}))
    write(f"{D}/loot_table/blocks/alloy_table.json", drop_self("alloy_table"))


# =================================================================== recipes
def gen_recipes():
    for m, result, xp in (("cobalt", "cobalt_ingot", 0.7), ("lead", "lead_ingot", 0.7), ("chromite", "chromite", 0.7), ("jade", "jade", 1.0)):
        for kind, time in (("smelting", 200), ("blasting", 100)):
            cooking(f"{result}_from_{m}_ore_{kind}", kind, f"#{NS}:{m}_ores", result, xp, time)
    for raw_item, result in (("raw_cobalt", "cobalt_ingot"), ("raw_lead", "lead_ingot")):
        for kind, time in (("smelting", 200), ("blasting", 100)):
            cooking(f"{result}_from_{raw_item}_{kind}", kind, raw_item, result, 0.7, time)
    # Alloy Table (revival recipe): the three regional metals on a dark top with an amethyst at its centre.
    shaped("alloy_table", ["CAL", "BXB", "B B"], {"C": "cobalt_ingot", "A": "minecraft:amethyst_shard", "L": "lead_ingot",
           "X": "chromite", "B": "minecraft:polished_blackstone"}, "alloy_table", 1, "misc")
    # The Alloy Picker, the only Alloy Table recipe of this version.
    write(f"{D}/recipe/alloy_table/alloy_picker.json", {"type": f"{NS}:alloy_table", "pattern": ALLOY_PICKER_PATTERN,
        "key": {"C": ns("cobalt_ingot"), "L": ns("lead_ingot"), "X": ns("chromite"), "G": "minecraft:stick"},
        "result": {"id": ns("alloy_picker"), "count": 1}})


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    all_ores = [b for m in ORES for b in ore_blocks(m)]
    for m in ORES:
        tag("item", NS, f"{m}_ores", n(*ore_blocks(m)))
        tag("block", NS, f"{m}_ores", n(*ore_blocks(m)))
        tag("block", "c", f"ores/{m}", n(*ore_blocks(m)))
        tag("item", "c", f"ores/{m}", n(*ore_blocks(m)))
    tag("block", "c", "ores", n(*all_ores))
    tag("item", "c", "ores", n(*all_ores))
    tag("block", "c", "ores_in_ground/stone", n(*[f"{m}_ore" for m in ORES]))
    tag("block", "c", "ores_in_ground/deepslate", n(*[f"deepslate_{m}_ore" for m in ORES]))
    tag("item", "c", "ores_in_ground/stone", n(*[f"{m}_ore" for m in ORES]))
    tag("item", "c", "ores_in_ground/deepslate", n(*[f"deepslate_{m}_ore" for m in ORES]))
    tag("block", "minecraft", "mineable/pickaxe", n(*all_ores, "alloy_table"))
    # Conventional metals: a stone pickaxe is enough (like iron).
    tag("block", "minecraft", "needs_stone_tool", n(*[b for m in METALS for b in ore_blocks(m)]))
    # Special materials: only the Alloy Picker. The tag sits in every vanilla incorrect_for_*_tool tag (including the
    # iron tag used by the Tourmaline Pickaxe), and not in the Alloy Picker's own incorrect tag.
    special = [b for m in SPECIAL for b in ore_blocks(m)]
    tag("block", NS, "needs_alloy_tool", n(*special))
    for tier in ["wooden", "stone", "copper", "iron", "gold", "diamond", "netherite"]:
        tag("block", "minecraft", f"incorrect_for_{tier}_tool", [f"#{NS}:needs_alloy_tool"])
    tag("block", NS, "incorrect_for_alloy_tool", ["#minecraft:needs_diamond_tool", "#neoforge:needs_netherite_tool"])
    # Tourmaline ores no longer need "an iron pickaxe" (the Alloy Picker rule replaces it); the Block of Tourmaline does.
    path = os.path.join(ROOT, "data", "minecraft", "tags", "block", "needs_iron_tool.json")
    t = json.load(open(path, encoding="utf-8"))
    t["values"] = [v for v in t["values"] if v not in n("tourmaline_ore", "deepslate_tourmaline_ore")]
    write(path, t)

    tag("item", "c", "raw_materials", n("raw_cobalt", "raw_lead"))
    tag("item", "c", "raw_materials/cobalt", n("raw_cobalt"))
    tag("item", "c", "raw_materials/lead", n("raw_lead"))
    tag("item", "c", "ingots", n("cobalt_ingot", "lead_ingot"))
    tag("item", "c", "ingots/cobalt", n("cobalt_ingot"))
    tag("item", "c", "ingots/lead", n("lead_ingot"))
    tag("item", "c", "gems", n("jade"))
    tag("item", "c", "gems/jade", n("jade"))
    tag("item", NS, "alloy_repair_materials", n("cobalt_ingot", "lead_ingot"))
    tag("item", "minecraft", "pickaxes", n("alloy_picker"))
    tag("item", "minecraft", "beacon_payment_items", n("cobalt_ingot", "lead_ingot"))


# =================================================================== worldgen
def gen_worldgen():
    stone = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"}
    deep = {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}
    entries = []
    for m in ORES:
        features = []
        for variant, target, block, size in (("stone", stone, f"{m}_ore", SIZES[m][0]), ("deepslate", deep, f"deepslate_{m}_ore", SIZES[m][1])):
            name = f"ore_{m}_{variant}"
            # Each variant only replaces its own rock, as in the original's two ore configurations.
            write(f"{W}/configured_feature/{name}.json", {"type": "minecraft:ore", "config": {
                "discard_chance_on_air_exposure": 0.0, "size": size, "targets": [{"state": {"Name": ns(block)}, "target": target}]}})
            write(f"{W}/placed_feature/{name}.json", {"feature": f"{NS}:{name}", "placement": [
                {"type": f"{NS}:alloy_ore", "ore": m, "variant": variant}, {"type": "minecraft:biome"}]})
            features.append(f"{NS}:{name}")
        entries.append({"ore": m, "features": features})
    write(f"{D}/neoforge/biome_modifier/alloy_ores.json", {"type": f"{NS}:alloy_ores", "ores": entries})
    # Tourmaline used to generate in the whole Overworld (stage 1); it is now a Candy Cave material.
    for f in [f"{D}/neoforge/biome_modifier/add_tourmaline_ore.json", f"{W}/placed_feature/ore_tourmaline.json",
              f"{W}/placed_feature/ore_tourmaline_deep.json", f"{W}/configured_feature/ore_tourmaline.json",
              f"{W}/configured_feature/ore_tourmaline_large.json"]:
        if os.path.isfile(f):
            os.remove(f)


# =================================================================== advancements
def gen_advancements():
    adv("regional_metals", "root", "cobalt_ingot", "task",
        {"cobalt": has("cobalt_ingot"), "lead": has("lead_ingot"), "chromite": has("chromite")})
    adv("the_alloy_table", "regional_metals", "alloy_table", "task", {"table": has("alloy_table")})
    adv("alloy_picker", "the_alloy_table", "alloy_picker", "goal", {"picker": has("alloy_picker")})
    adv("green_gem", "alloy_picker", "jade", "task", {"jade": has("jade")})


def generate():
    gen_assets(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
