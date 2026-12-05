#!/usr/bin/env python3
"""0.9.0 data, part 2: the Cloud Fighter and its Champion, the Cloud Dog, updrafts, Charged Clouds and Storm Nodes,
Cloud Fiber (Cloud Cushion, Cloud Carpet, Cloud-Lined Boots), the Cloud Condenser, the Cloud Arena and the
Champion's Arena (structures), the Gale Core, and their advancements. Also adds the new creatures and features to the
clouds biome written by gen_stage10.

Called by tools/gen_resources.py after gen_stage10.
"""
import json
from gen_resources import NS, A, D, write, ns, item_def, flat_item, simple_state, tag, adv, has, drop_self, shaped, SILK

W = f"{D}/worldgen"


# =================================================================== assets
def cube(name, tex=None, rotate=False):
    write(f"{A}/models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{tex or name}"}})
    if rotate:
        write(f"{A}/blockstates/{name}.json", {"variants": {"": [{"model": f"{NS}:block/{name}", "y": r} for r in (0, 90, 180, 270)]}})
    else:
        simple_state(name)


def gen_assets():
    # Updraft Vent: cloud sides, an animated swirling opening on top.
    write(f"{A}/models/block/updraft_vent.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": f"{NS}:block/updraft_vent_top", "side": f"{NS}:block/updraft_vent_side", "bottom": f"{NS}:block/cloud_block"}})
    simple_state("updraft_vent")
    item_def("updraft_vent", f"{NS}:block/updraft_vent")

    cube("charged_cloud", rotate=True)
    item_def("charged_cloud", f"{NS}:block/charged_cloud")

    # Storm Node: quiet, charging (charge 1-2), about to strike (charge 3).
    for model in ("storm_node", "storm_node_charging", "storm_node_charged"):
        cube(model)
    write(f"{A}/blockstates/storm_node.json", {"variants": {
        "charge=0": {"model": f"{NS}:block/storm_node"}, "charge=1": {"model": f"{NS}:block/storm_node_charging"},
        "charge=2": {"model": f"{NS}:block/storm_node_charging"}, "charge=3": {"model": f"{NS}:block/storm_node_charged"}}})
    item_def("storm_node", f"{NS}:block/storm_node")

    # Cloud Cushion and Cloud Carpet.
    write(f"{A}/models/block/cloud_cushion.json", {"parent": "minecraft:block/cube_column", "textures": {
        "end": f"{NS}:block/cloud_cushion_top", "side": f"{NS}:block/cloud_cushion_side"}})
    simple_state("cloud_cushion")
    item_def("cloud_cushion", f"{NS}:block/cloud_cushion")
    write(f"{A}/models/block/cloud_carpet.json", {"parent": "minecraft:block/carpet", "textures": {"wool": f"{NS}:block/cloud_carpet"}})
    simple_state("cloud_carpet")
    item_def("cloud_carpet", f"{NS}:block/cloud_carpet")

    # Cloud Condenser: the front shows the chamber (idle / working / full, and the water level).
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for status in ("idle", "working", "full"):
            for water in range(4):
                if status == "full" or water == 3:
                    front = "cloud_condenser_front_full"
                else:
                    front = f"cloud_condenser_front_{status}_{water}"
                variants[f"facing={facing},status={status},water={water}"] = {"model": f"{NS}:block/{front}", "y": y}
    for status in ("idle", "working"):
        for water in range(3):
            front = f"cloud_condenser_front_{status}_{water}"
            write(f"{A}/models/block/{front}.json", {"parent": "minecraft:block/orientable", "textures": {
                "top": f"{NS}:block/cloud_condenser_top", "front": f"{NS}:block/{front}", "side": f"{NS}:block/cloud_condenser_side"}})
    write(f"{A}/models/block/cloud_condenser_front_full.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": f"{NS}:block/cloud_condenser_top", "front": f"{NS}:block/cloud_condenser_front_full", "side": f"{NS}:block/cloud_condenser_side"}})
    write(f"{A}/blockstates/cloud_condenser.json", {"variants": variants})
    item_def("cloud_condenser", f"{NS}:block/cloud_condenser_front_idle_0")

    for i in ("cloud_fiber", "storm_shard", "gale_core", "cloud_lined_boots",
              "cloud_fighter_spawn_egg", "cloud_fighter_champion_spawn_egg", "cloud_dog_spawn_egg"):
        flat_item(i)
    write(f"{A}/equipment/cloud_lined.json", {"layers": {"humanoid": [{"texture": f"{NS}:cloud_lined"}]}})


def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds. The Cloud Fighter: the breeze's airy voice, lower.
    sounds["entity.cloud_fighter.ambient"] = ev([f"minecraft:mob/breeze/idle{i}" for i in (1, 2, 3, 4)], "cloud_fighter.ambient", 0.7)
    sounds["entity.cloud_fighter.hurt"] = ev([f"minecraft:mob/breeze/hurt{i}" for i in (1, 2, 3)], "cloud_fighter.hurt", 0.75)
    sounds["entity.cloud_fighter.death"] = ev(["minecraft:mob/breeze/death1", "minecraft:mob/breeze/death2"], "cloud_fighter.death", 0.7)
    # The Cloud Dog: a wolf's bark, softer and a little higher.
    sounds["entity.cloud_dog.ambient"] = ev([f"minecraft:mob/wolf/classic/bark{i}" for i in (1, 2, 3)], "cloud_dog.ambient", 1.25, 0.7)
    sounds["entity.cloud_dog.hurt"] = ev([f"minecraft:mob/wolf/classic/hurt{i}" for i in (1, 2, 3)], "cloud_dog.hurt", 1.25)
    sounds["entity.cloud_dog.death"] = ev(["minecraft:mob/wolf/classic/death"], "cloud_dog.death", 1.25)
    # Updraft: rushing air.
    sounds["block.updraft.wind"] = ev(["minecraft:item/elytra/elytra_loop"], "updraft.wind", 0.8, 0.5)
    write(path, sounds)


# =================================================================== loot
def count_fn(lo, hi):
    return {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}, "add": False}


def entry(item, lo=1.0, hi=1.0, weight=1, extra=None):
    e = {"type": "minecraft:item", "name": item if ":" in item else ns(item), "weight": weight}
    fns = [] if lo == hi == 1.0 else [count_fn(lo, hi)]
    if extra:
        fns += extra
    if fns:
        e["functions"] = fns
    return e


def chest(name, rolls_lo, rolls_hi, entries, guaranteed=()):
    pools = [{"rolls": {"type": "minecraft:uniform", "min": rolls_lo, "max": rolls_hi}, "bonus_rolls": 0.0, "entries": entries}]
    for g in guaranteed:
        pools.append({"rolls": 1.0, "bonus_rolls": 0.0, "entries": [g]})
    write(f"{D}/loot_table/chests/{name}.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/{name}", "pools": pools})


def gen_loot():
    for b in ("updraft_vent", "cloud_cushion", "cloud_carpet", "cloud_condenser"):
        write(f"{D}/loot_table/blocks/{b}.json", drop_self(b))
    fortune = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:uniform_bonus_count",
               "parameters": {"bonusMultiplier": 1}}
    # Charged Cloud: itself with Silk Touch; otherwise sometimes a Storm Shard (more often with Fortune).
    write(f"{D}/loot_table/blocks/charged_cloud.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/charged_cloud", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "conditions": [SILK], "name": ns("charged_cloud")},
            {"type": "minecraft:item", "name": ns("storm_shard"), "conditions": [
                {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": [0.12, 0.18, 0.25, 0.35]}]}]}]}]})
    # Storm Node: itself with Silk Touch; otherwise 1-2 Storm Shards (+ Fortune).
    write(f"{D}/loot_table/blocks/storm_node.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/storm_node", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "conditions": [SILK], "name": ns("storm_node")},
            {"type": "minecraft:item", "name": ns("storm_shard"), "functions": [count_fn(1.0, 2.0), fortune, {"function": "minecraft:explosion_decay"}]}]}]}]})

    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    write(f"{D}/loot_table/entities/cloud_fighter.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/cloud_fighter", "pools": [
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry("cloud_block", 1.0, 2.0, extra=[looting])]},
        {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [killed, {"condition": "minecraft:random_chance_with_enchanted_bonus",
            "enchantment": "minecraft:looting", "unenchanted_chance": 0.08, "enchanted_chance": {"type": "minecraft:linear", "base": 0.12, "per_level_above_first": 0.04}}],
         "entries": [entry("storm_shard")]}]})
    write(f"{D}/loot_table/entities/cloud_fighter_champion.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/cloud_fighter_champion", "pools": [
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry("gale_core")]},
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry("storm_shard", 2.0, 4.0, extra=[looting])]},
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry("cloud_block", 4.0, 8.0)]}]})
    write(f"{D}/loot_table/entities/cloud_dog.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/cloud_dog", "pools": []})

    feather_book = {"function": "minecraft:set_enchantments", "enchantments": {"minecraft:feather_falling": {"type": "minecraft:uniform", "min": 1, "max": 3}}}
    # The reward of a Cloud Arena: things of the clouds, a little metal, a small chance of a diamond.
    chest("cloud_arena", 4, 7, [
        entry("storm_shard", 1.0, 3.0, 12), entry("cloud_fiber", 2.0, 4.0, 10), entry("cloud_block", 4.0, 12.0, 10),
        entry("cloud_cushion", 1.0, 2.0, 5), entry("cobalt_ingot", 1.0, 4.0, 8), entry("lead_ingot", 1.0, 4.0, 8),
        entry("minecraft:gold_ingot", 1.0, 3.0, 6), entry("minecraft:golden_apple", weight=3), entry("minecraft:diamond", 1.0, 2.0, 2),
        entry("minecraft:book", weight=4, extra=[feather_book])])
    # The Champion's reward chest (its own drop is the Gale Core).
    chest("champion_arena", 5, 8, [
        entry("storm_shard", 3.0, 6.0, 12), entry("cloud_fiber", 3.0, 6.0, 8), entry("minecraft:diamond", 1.0, 3.0, 6),
        entry("cobalt_ingot", 3.0, 6.0, 8), entry("minecraft:golden_apple", 1.0, 2.0, 5), entry("minecraft:enchanted_golden_apple", weight=1),
        entry("cloud_lined_boots", weight=3), entry("minecraft:book", weight=6, extra=[
            {"function": "minecraft:set_enchantments", "enchantments": {"minecraft:feather_falling": 4}}])],
        guaranteed=[entry("cloud_cushion", 2.0, 4.0)])


# =================================================================== recipes
def gen_recipes():
    # Revival recipes (the project owner asked for a few clear recipes for Cloud Fiber, and for alloys in the condenser).
    shaped("cloud_cushion", ["FF", "FF"], {"F": "cloud_fiber"}, "cloud_cushion", 1, "building")
    shaped("cloud_carpet", ["CC"], {"C": "cloud_cushion"}, "cloud_carpet", 3, "building")
    shaped("cloud_lined_boots", [" F ", "FBF", "IFI"], {"F": "cloud_fiber", "B": "minecraft:iron_boots", "I": "cobalt_ingot"},
           "cloud_lined_boots", 1, "equipment")
    shaped("cloud_condenser", ["ISI", "GKG", "IBI"], {"I": "cobalt_ingot", "S": "storm_shard", "G": "minecraft:glass",
           "K": "cloud_block", "B": "minecraft:bucket"}, "cloud_condenser", 1, "misc")
    shaped("updraft_vent", [" K ", "KCK", " K "], {"K": "cloud_block", "C": "gale_core"}, "updraft_vent", 1, "misc")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("block", "minecraft", "mineable/shovel", n("charged_cloud", "storm_node", "updraft_vent"))
    tag("block", "minecraft", "mineable/pickaxe", n("cloud_condenser"))
    tag("block", "minecraft", "needs_stone_tool", n("cloud_condenser"))
    tag("block", "minecraft", "dampens_vibrations", n("cloud_cushion", "cloud_carpet"))
    tag("block", "c", "relocation_not_supported", n("storm_node"))
    tag("item", NS, "cloud_fiber_repair_materials", n("cloud_fiber"))
    tag("item", "minecraft", "foot_armor", n("cloud_lined_boots"))
    tag("worldgen/biome", NS, "has_structure/cloud_arena", n("clouds"))
    tag("worldgen/biome", NS, "has_structure/champion_arena", n("clouds"))


# =================================================================== worldgen
def gen_worldgen():
    write(f"{W}/configured_feature/updraft.json", {"type": f"{NS}:updraft", "config": {}})
    write(f"{W}/configured_feature/charged_cloud.json", {"type": f"{NS}:charged_cloud", "config": {}})

    def placed(name, feature, rarity, setting):
        write(f"{W}/placed_feature/{name}.json", {"feature": f"{NS}:{feature}", "placement": [
            {"type": "minecraft:rarity_filter", "chance": rarity}, {"type": f"{NS}:config_count", "setting": setting},
            {"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})
    placed("updrafts", "updraft", 3, "updrafts")
    placed("charged_clouds", "charged_cloud", 6, "charged_clouds")

    # Add the features and the new creatures to the clouds biome.
    path = f"{W}/biome/clouds.json"
    biome = json.load(open(path, encoding="utf-8"))
    biome["features"][2] = [f"{NS}:charged_clouds"]   # local modifications: storm patches in the cloud masses
    biome["features"][4] = [f"{NS}:updrafts"]         # surface structures: updrafts and their landing rings

    def spawn(t, w, lo, hi):
        return {"type": ns(t), "weight": w, "minCount": lo, "maxCount": hi}
    biome["spawners"]["creature"] = [spawn("giant", 1, 1, 1), spawn("cloud_dog", 6, 1, 3)]
    biome["spawners"]["monster"] = [spawn("cloud_fighter", 10, 1, 2)]
    # Fighters are spread out: each one uses up spawn "energy" around it (as in the Soul Sand Valley), so they do not
    # crowd the open sky; the arenas hold more of them.
    biome["spawn_costs"] = {ns("cloud_fighter"): {"energy_budget": 0.15, "charge": 0.7}}
    write(path, biome)

    def structure(name, salt, spacing, min_y, max_y):
        write(f"{W}/structure/{name}.json", {"type": f"{NS}:cloud_arena", "biomes": f"#{NS}:has_structure/{name}",
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none",
            "template": f"{NS}:{name}", "min_y": min_y, "max_y": max_y, "floor": 2})
        for freq, factor in {"rare": 1.4, "normal": 1.0, "common": 0.7}.items():
            sp = int(spacing * factor)
            write(f"{W}/structure_set/{name}_{freq}.json", {
                "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
                "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
                "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": max(4, sp // 3), "salt": salt}})
    structure("cloud_arena", 902114551, 20, 90, 190)
    structure("champion_arena", 902114552, 48, 100, 180)


# =================================================================== advancements
def gen_advancements():
    def kill(t):
        return {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns(t)}}]}}
    adv("riding_the_wind", "above_the_clouds", "updraft_vent", "task", {"lifted": {"trigger": "minecraft:impossible"}})
    adv("a_cloud_companion", "above_the_clouds", "cloud_dog_spawn_egg", "task", {"tame": {"trigger": "minecraft:tame_animal",
        "conditions": {"entity": [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns("cloud_dog")}}]}}})
    adv("softer_than_wool", "a_cloud_companion", "cloud_fiber", "task", {"fiber": has("cloud_fiber")})
    adv("into_the_storm", "above_the_clouds", "storm_shard", "task", {"shard": has("storm_shard")})
    adv("rain_maker", "into_the_storm", "cloud_condenser", "goal", {"condenser": has("cloud_condenser")})
    adv("cloud_brawler", "above_the_clouds", "cloud_fighter_spawn_egg", "task", {"kill": kill("cloud_fighter")})
    adv("champion_of_the_clouds", "cloud_brawler", "gale_core", "challenge", {"kill": kill("cloud_fighter_champion")},
        rewards={"experience": 150})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
