#!/usr/bin/env python3
"""1.0.0 data, the "classics" batch: older Crazy Alloy content brought back.

Mystic tab: Ogre and the Ogre House (Mystic Grove), Onion and its crop, Gnome Statue, Jade equipment, the Dwarven Base
(Mushroom Depths) and the Miner's Hat. Candy tab: Gingerbread Longsword and Gingerbread Cannon (Gingerbread King drops),
the Gingerbread Minion, the cotton candy harvest of the Cotton Candy Tornado and the Cotton Candy Grappling Hook.

Called by tools/gen_resources.py after gen_stage11b. Values the project owner did not give are revival proposals.
"""
import json, os
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, tag, shaped, has, drop_self
from gen_stage11 import b, model, FACINGS, entry, pool, table, chance, count_fn
from gen_stage11b import facing_state

W = f"{D}/worldgen"
JADE_TOOLS = ("jade_sword", "jade_pickaxe", "jade_axe", "jade_shovel", "jade_hoe")
JADE_ARMOR = ("jade_helmet", "jade_chestplate", "jade_leggings", "jade_boots")

# Gnome statue atlas (16x16 texture): swatch rectangles [u0, v0, u1, v1].
SW = {"hat": [0, 0, 4, 4], "hat_d": [4, 0, 8, 4], "skin": [8, 0, 12, 4], "beard": [12, 0, 16, 4],
      "shirt": [0, 4, 4, 8], "pants": [4, 4, 8, 8], "shoes": [8, 4, 12, 8], "belt": [12, 4, 16, 8],
      "buckle": [0, 8, 2, 10], "face": [8, 8, 13, 11]}
ALL6 = ("north", "south", "east", "west", "up", "down")


def el(frm, to, sw, front=None):
    faces = {f: {"uv": SW[front if (front and f == "north") else sw], "texture": "#all"} for f in ALL6}
    return {"from": list(frm), "to": list(to), "faces": faces}


# =================================================================== assets
def gen_assets():
    # Onion crop: four looks across eight ages (OnionCropBlock.stage).
    stage = lambda age: 3 if age >= 7 else 2 if age >= 4 else 1 if age >= 2 else 0
    for s in range(4):
        model(f"onion_stage{s}", {"parent": "minecraft:block/crop", "textures": {"crop": b(f"onion_stage{s}")}})
    write(f"{A}/blockstates/onion_crop.json", {"variants": {f"age={a}": {"model": b(f"onion_stage{stage(a)}")} for a in range(8)}})
    flat_item("onion")
    flat_item("onion_seeds")

    # Gnome statue: red layered pointed hat, white beard, light face, blue shirt, green trousers, black shoes,
    # dark belt with a yellow buckle. Front (north) is the face.
    model("gnome_statue", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"all": b("gnome_statue"), "particle": b("gnome_statue")},
        "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.85, 0.85, 0.85]},
                    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
                    "fixed": {"rotation": [0, 180, 0], "scale": [0.8, 0.8, 0.8]},
                    "thirdperson_righthand": {"rotation": [75, 315, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
                    "firstperson_righthand": {"rotation": [0, 315, 0], "scale": [0.5, 0.5, 0.5]}},
        "elements": [
            el((5, 0, 5), (7.5, 2, 10), "shoes"), el((8.5, 0, 5), (11, 2, 10), "shoes"),
            el((5.5, 2, 6.5), (10.5, 5, 9.5), "pants"),
            el((5, 5, 6), (11, 9.5, 10), "shirt"),
            el((4.8, 5.5, 5.8), (11.2, 6.5, 10.2), "belt"),
            el((7.2, 5.3, 5.6), (8.8, 6.7, 5.8), "buckle"),
            el((3.8, 5.5, 7), (5, 9, 9), "shirt"), el((11, 5.5, 7), (12.2, 9, 9), "shirt"),
            el((3.8, 4.5, 7), (5, 5.5, 9), "skin"), el((11, 4.5, 7), (12.2, 5.5, 9), "skin"),
            el((5.5, 9.5, 6.5), (10.5, 12.5, 9.5), "skin", front="face"),
            el((5.5, 7, 5.9), (10.5, 10, 6.5), "beard"), el((6.5, 6, 5.7), (9.5, 7, 6.3), "beard"),
            el((5, 12.5, 6), (11, 13.5, 10), "hat_d"),
            el((5.6, 13.5, 6.6), (10.4, 14.5, 9.4), "hat"),
            el((6.3, 14.5, 7.3), (9.7, 15.3, 8.7), "hat_d"),
            el((7, 15.3, 8), (9, 16, 9.5), "hat")]})
    facing_state("gnome_statue", {"": "gnome_statue"})
    item_def("gnome_statue", b("gnome_statue"))

    # Miner light: invisible (no elements), only a particle texture for the API.
    write(f"{A}/models/block/miner_light.json", {"textures": {"particle": "minecraft:block/glowstone"}})
    write(f"{A}/blockstates/miner_light.json", {"variants": {f"level={l}": {"model": b("miner_light")} for l in range(1, 16)}})

    # Jade equipment and the Miner's Hat.
    for t in JADE_TOOLS:
        G.handheld_item(t)
    for t in JADE_ARMOR + ("miner_hat",):
        flat_item(t)
    write(f"{A}/equipment/jade.json", {"layers": {"humanoid": [{"texture": ns("jade")}], "humanoid_leggings": [{"texture": ns("jade")}]}})
    write(f"{A}/equipment/miner_hat.json", {"layers": {"humanoid": [{"texture": ns("miner_hat")}]}})

    # Gingerbread Longsword: a 32x32 sprite; held bigger and further out than a normal sword so the hand does not
    # cover it.
    write(f"{A}/models/item/gingerbread_longsword.json", {"parent": "minecraft:item/handheld",
        "textures": {"layer0": f"{NS}:item/gingerbread_longsword"},
        "display": {"thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 6.5, 1.5], "scale": [1.25, 1.25, 0.9]},
                    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 6.5, 1.5], "scale": [1.25, 1.25, 0.9]},
                    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 4.2, 1.13], "scale": [0.9, 0.9, 0.9]},
                    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 4.2, 1.13], "scale": [0.9, 0.9, 0.9]}}})
    item_def("gingerbread_longsword", f"{NS}:item/gingerbread_longsword")
    G.handheld_item("gingerbread_cannon")
    flat_item("cotton_candy_hook")
    for egg in ("ogre", "gingerbread_minion"):
        flat_item(f"{egg}_spawn_egg")


# =================================================================== sounds
def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds.
    sounds["entity.ogre.ambient"] = ev([f"minecraft:mob/ravager/idle{i}" for i in range(1, 5)], "ogre.ambient", 0.8, 0.8)
    sounds["entity.ogre.hurt"] = ev([f"minecraft:mob/ravager/hurt{i}" for i in range(1, 5)], "ogre.hurt", 0.9)
    sounds["entity.ogre.death"] = ev(["minecraft:mob/ravager/death1", "minecraft:mob/ravager/death2"], "ogre.death", 0.8)
    write(path, sounds)


# =================================================================== loot
def gen_loot():
    write(f"{D}/loot_table/blocks/gnome_statue.json", drop_self("gnome_statue"))
    write(f"{D}/loot_table/blocks/miner_light.json", {"type": "minecraft:block", "pools": []})
    ripe = {"condition": "minecraft:block_state_property", "block": ns("onion_crop"), "properties": {"age": "7"}}
    decay = {"function": "minecraft:explosion_decay"}
    # Ripe: 1-3 onions and 1-2 seeds (revival numbers); unripe: the seed back.
    table("blocks/onion_crop", "block", [
        pool(1.0, [{"type": "minecraft:alternatives", "children": [entry("onion", 1.0, 3.0, extra=[decay], conditions=[ripe]),
                                                                    entry("onion_seeds")]}]),
        pool(1.0, [entry("onion_seeds", 1.0, 2.0, extra=[decay])], conditions=[ripe])])
    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    table("entities/ogre", "entity", [
        pool(1.0, [entry("onion", 1.0, 3.0, extra=[looting])]),
        pool(1.0, [entry("minecraft:leather", 1.0, 2.0, extra=[looting])]),
        pool(1.0, [entry("gnome_statue")], conditions=[killed, chance(0.05)])])
    write(f"{D}/loot_table/entities/gingerbread_minion.json", {"type": "minecraft:entity", "pools": []})

    # The King now also drops the Longsword and the Cannon (both always: revival choice).
    path = f"{D}/loot_table/entities/gingerbread_king.json"
    king = json.load(open(path, encoding="utf-8"))
    mine = {ns("gingerbread_longsword"), ns("gingerbread_cannon")}
    king["pools"] = [p for p in king["pools"] if not any(e.get("name") in mine for e in p["entries"])]
    king["pools"] += [pool(1.0, [entry("gingerbread_longsword")]), pool(1.0, [entry("gingerbread_cannon")])]
    write(path, king)

    def chest(name, pools):
        table(f"chests/{name}", "chest", pools)
    # Ogre House: onions, onion seeds, the gnome statue (always), shadow fragments, mushrooms and natural materials.
    chest("ogre_house", [
        pool(1.0, [entry("gnome_statue")]),
        pool(1.0, [entry("onion", 3.0, 7.0)]),
        pool(1.0, [entry("onion_seeds", 2.0, 5.0)]),
        pool(5.0, [entry("shadow_fragment", 1.0, 3.0, 4), entry("purple_mushroom", 1.0, 3.0, 6), entry("blue_mushroom", 1.0, 3.0, 6),
                   entry("minecraft:red_mushroom", 1.0, 3.0, 6), entry("minecraft:brown_mushroom", 1.0, 3.0, 6),
                   entry("mystic_log", 2.0, 5.0, 6), entry("minecraft:stick", 2.0, 6.0, 6), entry("minecraft:moss_block", 1.0, 3.0, 5),
                   entry("minecraft:leather", 1.0, 3.0, 5), entry("minecraft:bone", 1.0, 3.0, 5), entry("minecraft:flint", 1.0, 3.0, 4),
                   entry("minecraft:bread", 1.0, 2.0, 4)], lo=3.0)])
    # Dwarven Base: the Miner's Hat (always, in the stilt room), plus the dwarves' mining and farming stores.
    chest("dwarven_base_lookout", [
        pool(1.0, [entry("miner_hat")]),
        pool(3.0, [entry("minecraft:torch", 4.0, 10.0, 8), entry("minecraft:lantern", 1.0, 2.0, 4), entry("minecraft:raw_iron", 2.0, 5.0, 6),
                   entry("jade", 1.0, 2.0, 2), entry("minecraft:coal", 3.0, 8.0, 6)], lo=1.0)])
    chest("dwarven_base", [pool(6.0, [
        entry("minecraft:raw_iron", 1.0, 4.0, 8), entry("minecraft:raw_copper", 2.0, 6.0, 8), entry("minecraft:coal", 2.0, 8.0, 10),
        entry("minecraft:iron_pickaxe", weight=2), entry("minecraft:torch", 3.0, 8.0, 8), entry("blue_mushroom", 1.0, 3.0, 6),
        entry("purple_mushroom", 1.0, 3.0, 6), entry("minecraft:wheat", 2.0, 6.0, 6), entry("minecraft:bread", 1.0, 3.0, 6),
        entry("minecraft:carrot", 1.0, 4.0, 5), entry("jade", weight=2), entry("minecraft:mushroom_stew", weight=3)], lo=3.0)])


# =================================================================== recipes
def gen_recipes():
    # Revival recipes: the Jade set is crafted like the Tourmaline set.
    shapes = {"jade_sword": ["#", "#", "/"], "jade_pickaxe": ["###", " / ", " / "], "jade_axe": ["##", "#/", " /"],
              "jade_shovel": ["#", "/", "/"], "jade_hoe": ["##", " /", " /"],
              "jade_helmet": ["###", "# #"], "jade_chestplate": ["# #", "###", "###"], "jade_leggings": ["###", "# #", "# #"],
              "jade_boots": ["# #", "# #"]}
    for name, pattern in shapes.items():
        key = {"#": "jade"} if "/" not in "".join(pattern) else {"#": "jade", "/": "minecraft:stick"}
        shaped(name, pattern, key, name, 1, "equipment")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("item", NS, "jade_repair_materials", n("jade"))
    tag("item", NS, "miner_hat_repair_materials", n("minecraft:leather"))
    tag("item", NS, "gingerbread_repair_materials", n("gingerbread"))
    tag("item", "minecraft", "swords", n("jade_sword", "gingerbread_longsword"))
    tag("item", "minecraft", "pickaxes", n("jade_pickaxe"))
    tag("item", "minecraft", "axes", n("jade_axe"))
    tag("item", "minecraft", "shovels", n("jade_shovel"))
    tag("item", "minecraft", "hoes", n("jade_hoe"))
    tag("item", "minecraft", "head_armor", n("jade_helmet", "miner_hat"))
    tag("item", "minecraft", "chest_armor", n("jade_chestplate"))
    tag("item", "minecraft", "leg_armor", n("jade_leggings"))
    tag("item", "minecraft", "foot_armor", n("jade_boots"))
    tag("item", "minecraft", "trimmable_armor", n(*JADE_ARMOR))
    tag("item", "minecraft", "villager_plantable_seeds", n("onion_seeds"))
    tag("item", "c", "seeds", n("onion_seeds"))
    tag("item", "c", "seeds/onion", n("onion_seeds"))
    tag("item", "c", "crops", n("onion"))
    tag("item", "c", "crops/onion", n("onion"))
    tag("item", "c", "foods", n("onion"))
    tag("item", "c", "foods/vegetable", n("onion"))
    tag("block", "minecraft", "crops", n("onion_crop"))
    tag("block", "minecraft", "maintains_farmland", n("onion_crop"))
    tag("block", "minecraft", "bee_attractive", n("onion_crop"))
    tag("block", "minecraft", "mineable/pickaxe", n("gnome_statue"))
    tag("worldgen/biome", NS, "has_structure/ogre_house", n("mystic_grove"))
    tag("worldgen/biome", NS, "has_structure/dwarven_base", n("mushroom_depths"))
    # Compost: onion like a potato, seeds like wheat seeds.
    path = os.path.join(G.ROOT, "data", "neoforge", "data_maps", "item", "compostables.json")
    data = json.load(open(path, encoding="utf-8")) if os.path.isfile(path) else {"values": {}}
    data["values"][ns("onion")] = {"chance": 0.65}
    data["values"][ns("onion_seeds")] = {"chance": 0.3}
    write(path, data)


# =================================================================== worldgen
def gen_worldgen():
    # Ogre House: a surface jigsaw in the Mystic Grove, on a little filled platform (like the Dwarf Hut).
    name = "ogre_house"
    write(f"{W}/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "beard_thin",
        "start_pool": f"{NS}:{name}/start", "size": 1, "start_height": {"absolute": 1},
        "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 40, "use_expansion_hack": False})
    write(f"{W}/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {
        "element_type": "minecraft:single_pool_element", "location": f"{NS}:{name}", "projection": "rigid", "processors": "minecraft:empty"}}]})
    for freq, factor in {"rare": 1.4, "normal": 1.0, "common": 0.7}.items():
        sp = int(26 * factor)
        write(f"{W}/structure_set/{name}_{freq}.json", {
            "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
            "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": max(4, sp // 3), "salt": 120612001}})

    # Dwarven Base: a cave structure set on a Mushroom Depths cave floor (template y 0 = floor).
    name = "dwarven_base"
    write(f"{W}/structure/{name}.json", {"type": f"{NS}:mushroom_cave_structure", "biomes": f"#{NS}:has_structure/{name}",
        "step": "underground_structures", "spawn_overrides": {}, "terrain_adaptation": "beard_box",
        "template": f"{NS}:{name}", "min_y": -40, "max_y": 24, "clearance": 9})
    for freq, factor in {"rare": 1.4, "normal": 1.0, "common": 0.7}.items():
        sp = int(28 * factor)
        write(f"{W}/structure_set/{name}_{freq}.json", {
            "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
            "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": max(4, sp // 3), "salt": 120612002}})


# =================================================================== advancements
def gen_advancements():
    def visit(s):
        return {"visit": {"trigger": "minecraft:location", "conditions": {"player": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": f"{NS}:{s}"}}}]}}}

    def kill(t):
        return {"kill": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns(t)}}]}}}
    G.adv("visit_ogre_house", "land_of_fantastic_things", "gnome_statue", "task", visit("ogre_house"))
    G.adv("ogre_trouble", "visit_ogre_house", "ogre_spawn_egg", "task", kill("ogre"))
    G.adv("onion_layers", "visit_ogre_house", "onion", "task", {"onion": has("onion")})
    jade = {t: has(t) for t in JADE_TOOLS + JADE_ARMOR}
    G.adv("jade_gear", "green_gem", "jade_sword", "task", jade, requirements=[list(jade)])
    G.adv("visit_dwarven_base", "into_the_mushroom_depths", "minecraft:lantern", "task", visit("dwarven_base"))
    G.adv("light_the_way", "visit_dwarven_base", "miner_hat", "task", {"hat": has("miner_hat")})
    arsenal = {"longsword": has("gingerbread_longsword"), "cannon": has("gingerbread_cannon")}
    G.adv("royal_arsenal", "defeat_gingerbread_king", "gingerbread_longsword", "task", arsenal, requirements=[list(arsenal)])


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
