#!/usr/bin/env python3
"""0.9.0 data, part 3 (Overworld tab): the Casino and its creatures. Living Cards (four suits) and the Throwing
Cards they drop, Living Dice and the Random Die they drop, the Slot Machine and the loot of its draw, the Casino
structure (Deserts and Badlands) with its chests, sounds and advancements.

Called by tools/gen_resources.py after gen_stage10b.
"""
import json
from gen_resources import NS, A, D, write, ns, item_def, flat_item, tag, adv

W = f"{D}/worldgen"
SUITS = ("spades", "clubs", "hearts", "diamonds")


# =================================================================== assets
def gen_assets():
    for s in SUITS:
        flat_item(f"throwing_card_{s}")
    for egg in ("living_card_spawn_egg", "living_dice_spawn_egg", "slot_machine_spawn_egg"):
        flat_item(egg)
    # The Random Die is a real little cube (6 px): 1 up, 6 down, 2 north, 5 south, 3 east, 4 west.
    faces = {"up": 1, "down": 6, "north": 2, "south": 5, "east": 3, "west": 4}
    write(f"{A}/models/item/random_dice.json", {
        "parent": "minecraft:block/block",
        "textures": {**{f"f{n}": f"{NS}:item/random_dice_{n}" for n in range(1, 7)}, "particle": f"{NS}:item/random_dice_1"},
        "elements": [{"from": [5, 5, 5], "to": [11, 11, 11], "faces": {
            side: {"uv": [0, 0, 16, 16], "texture": f"#f{n}"} for side, n in faces.items()}}],
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [1.4, 1.4, 1.4]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.8, 0.8, 0.8]},
            "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1.2, 1.2, 1.2]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.6, 0.6, 0.6]},
            "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.6, 0.6, 0.6]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
            "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
        }})
    item_def("random_dice", f"{NS}:item/random_dice")


def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(names, subtitle, pitch, volume=1.0):
        return {"subtitle": f"subtitles.{NS}.{subtitle}", "sounds": [{"name": s, "pitch": pitch, "volume": volume} for s in names]}
    # Provisional: re-pitched vanilla sounds.
    page = [f"minecraft:item/book/open_flip{i}" for i in (1, 2, 3)]
    sounds["entity.living_card.ambient"] = ev(page, "living_card.ambient", 1.4, 0.6)
    sounds["entity.living_card.hurt"] = ev(page, "living_card.hurt", 0.8)
    sounds["entity.living_card.death"] = ev(["minecraft:item/book/close_put1", "minecraft:item/book/close_put2"], "living_card.death", 0.6)
    sounds["entity.living_card.flick"] = ev(page, "living_card.flick", 1.8, 0.8)
    sounds["entity.living_card.dash"] = ev([f"minecraft:entity/player/attack/sweep{i}" for i in range(1, 7)], "living_card.dash", 1.5, 0.7)
    bone = [f"minecraft:block/bone_block/step{i}" for i in range(1, 6)]
    sounds["entity.living_dice.ambient"] = ev([f"minecraft:block/bone_block/step{i}" for i in range(1, 6)], "living_dice.ambient", 1.2, 0.4)
    sounds["entity.living_dice.hurt"] = ev([f"minecraft:block/bone_block/break{i}" for i in range(1, 6)], "living_dice.hurt", 1.1)
    sounds["entity.living_dice.death"] = ev([f"minecraft:block/bone_block/break{i}" for i in range(1, 6)], "living_dice.death", 0.7)
    sounds["entity.living_dice.tumble"] = ev(bone, "living_dice.tumble", 0.9)
    sounds["entity.living_dice.slam"] = ev([f"minecraft:dig/stone{i}" for i in range(1, 5)], "living_dice.slam", 0.6, 1.2)
    sounds["entity.slot_machine.ambient"] = ev(["minecraft:note/hat"], "slot_machine.ambient", 1.6, 0.5)
    sounds["entity.slot_machine.hurt"] = ev(["minecraft:random/anvil_land"], "slot_machine.hurt", 1.8, 0.4)
    sounds["entity.slot_machine.death"] = ev([f"minecraft:block/chain/break{i}" for i in range(1, 5)], "slot_machine.death", 0.8)
    sounds["entity.slot_machine.wake"] = ev(["minecraft:tile/piston/out", "minecraft:tile/piston/in"], "slot_machine.wake", 1.4, 0.7)
    sounds["entity.slot_machine.hop"] = ev(["minecraft:random/anvil_land"], "slot_machine.hop", 0.9, 0.35)
    sounds["entity.slot_machine.slam"] = ev(["minecraft:random/anvil_use"], "slot_machine.slam", 0.8, 0.6)
    sounds["entity.slot_machine.spin"] = ev(["minecraft:note/hat"], "slot_machine.spin", 1.0, 0.6)
    sounds["entity.slot_machine.win"] = ev(["minecraft:note/bell"], "slot_machine.win", 1.0)
    sounds["entity.slot_machine.jackpot"] = ev(["minecraft:random/levelup"], "slot_machine.jackpot", 1.0)
    sounds["entity.slot_machine.threat"] = ev(["minecraft:note/didgeridoo"], "slot_machine.threat", 0.6)
    sounds["entity.slot_machine.empty"] = ev(["minecraft:block/beacon/deactivate"], "slot_machine.empty", 1.4, 0.8)
    sounds["item.throwing_card.throw"] = ev([f"minecraft:entity/player/attack/sweep{i}" for i in range(1, 7)], "throwing_card.throw", 1.9, 0.5)
    sounds["item.throwing_card.hit"] = ev(["minecraft:item/book/close_put1", "minecraft:item/book/close_put2"], "throwing_card.hit", 1.6)
    sounds["item.random_dice.throw"] = ev([f"minecraft:random/bow"], "random_dice.throw", 1.6, 0.4)
    sounds["item.random_dice.bounce"] = ev(bone, "random_dice.bounce", 1.6)
    sounds["item.random_dice.result"] = ev(["minecraft:note/pling"], "random_dice.result", 1.0, 0.8)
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


def pool(rolls, entries, lo=None):
    r = rolls if lo is None else {"type": "minecraft:uniform", "min": lo, "max": rolls}
    return {"rolls": r, "bonus_rolls": 0.0, "entries": entries}


def table(path, kind, pools):
    write(f"{D}/loot_table/{path}.json", {"type": f"minecraft:{kind}", "random_sequence": f"{NS}:{path}", "pools": pools})


def gen_loot():
    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    # Living Card: its Throwing Cards (1-3 of its own suit) are dropped in code; the table adds a little paper.
    table("entities/living_card", "entity", [pool(1.0, [entry("minecraft:paper", 0.0, 2.0, extra=[looting])])])
    # Living Die: always one Random Die (two with luck).
    table("entities/living_dice", "entity", [pool(1.0, [entry("random_dice", extra=[looting])]),
                                            pool(1.0, [entry("minecraft:bone_meal", 0.0, 2.0)])])
    # Slot Machine: a few parts; its draw is separate (gameplay/slot_machine_*).
    table("entities/slot_machine", "entity", [pool(1.0, [entry("minecraft:iron_nugget", 2.0, 5.0, extra=[looting])]),
                                             pool(1.0, [entry("minecraft:redstone", 0.0, 2.0)])])
    # The draw's small prize (three cherries) and the jackpot (three sevens), spilled next to the cabinet.
    table("gameplay/slot_machine_reward", "chest", [pool(3.0, [
        entry("coin", 2.0, 6.0, 10), entry("money", 1.0, 3.0, 6), entry("minecraft:gold_nugget", 3.0, 9.0, 8),
        entry("minecraft:emerald", 1.0, 2.0, 5), entry("minecraft:iron_ingot", 1.0, 3.0, 5), entry("random_dice", weight=3),
        entry("throwing_card_hearts", 2.0, 4.0, 2), entry("throwing_card_spades", 2.0, 4.0, 2)], lo=2.0)])
    table("gameplay/slot_machine_jackpot", "chest", [
        pool(1.0, [entry("minecraft:diamond", 2.0, 4.0)]),
        pool(1.0, [entry("minecraft:gold_block", 1.0, 2.0)]),
        pool(1.0, [entry("money", 8.0, 16.0)]),
        pool(1.0, [entry("minecraft:golden_apple", weight=6), entry("minecraft:enchanted_golden_apple", weight=1),
                   entry("minecraft:emerald_block", weight=3)])])
    # Casino chests: the storeroom behind the bar and the vault at the back (the main reward of the dungeon).
    table("chests/casino_storage", "chest", [pool(6.0, [
        entry("minecraft:paper", 2.0, 8.0, 10), entry("minecraft:bread", 1.0, 3.0, 8), entry("minecraft:gold_nugget", 2.0, 7.0, 8),
        entry("coin", 1.0, 4.0, 8), entry("minecraft:glass_bottle", 1.0, 3.0, 5), entry("minecraft:candle", 1.0, 3.0, 5),
        entry("throwing_card_clubs", 1.0, 4.0, 4), entry("throwing_card_diamonds", 1.0, 4.0, 4), entry("random_dice", weight=3),
        entry("minecraft:honey_bottle", weight=3), entry("minecraft:string", 1.0, 4.0, 5)], lo=3.0)])
    gamble_book = {"function": "minecraft:enchant_randomly"}
    table("chests/casino_vault", "chest", [
        # Always: gold, emeralds, the house's money, a stack of cards and a die (the same kind of haul every time).
        pool(1.0, [entry("minecraft:gold_ingot", 4.0, 9.0)]),
        pool(1.0, [entry("minecraft:emerald", 3.0, 7.0)]),
        pool(1.0, [entry("money", 4.0, 10.0)]),
        pool(1.0, [entry("throwing_card_spades", 6.0, 12.0), entry("throwing_card_clubs", 6.0, 12.0),
                   entry("throwing_card_hearts", 6.0, 12.0), entry("throwing_card_diamonds", 6.0, 12.0)]),
        pool(1.0, [entry("random_dice", 2.0, 3.0)]),
        # And a few extras from a richer table.
        pool(3.0, [entry("minecraft:diamond", 1.0, 2.0, 5), entry("minecraft:golden_apple", weight=6), entry("minecraft:gold_block", weight=3),
                   entry("minecraft:book", weight=6, extra=[gamble_book]), entry("minecraft:name_tag", weight=3),
                   entry("minecraft:music_disc_wait", weight=1), entry("minecraft:enchanted_golden_apple", weight=1),
                   entry("minecraft:saddle", weight=3), entry("cobalt_ingot", 2.0, 5.0, 5), entry("chromite", 2.0, 5.0, 5)], lo=1.0)])


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("worldgen/biome", NS, "has_structure/casino", ["#minecraft:is_badlands", "minecraft:desert"])
    tag("entity_type", NS, "casino_creatures", n("living_card", "living_dice", "slot_machine"))
    tag("item", NS, "throwing_cards", n(*[f"throwing_card_{s}" for s in SUITS]))


# =================================================================== worldgen
def gen_worldgen():
    name = "casino"
    # A big building half sunk into the sand: beard_box gives it a foundation where the dunes dip.
    write(f"{W}/structure/{name}.json", {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "beard_box",
        "start_pool": f"{NS}:{name}/start", "size": 1, "start_height": {"absolute": -2},
        "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
    write(f"{W}/template_pool/{name}/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {
        "element_type": "minecraft:single_pool_element", "location": f"{NS}:{name}", "projection": "rigid", "processors": "minecraft:empty"}}]})
    for freq, (spacing, separation) in {"rare": (64, 28), "normal": (44, 18), "common": (30, 12)}.items():
        write(f"{W}/structure_set/casinos_{freq}.json", {
            "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": name}],
            "structures": [{"structure": f"{NS}:{name}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": separation, "salt": 739118245}})


# =================================================================== advancements
def gen_advancements():
    def kill(t):
        return {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
            {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns(t)}}]}}
    adv("visit_casino", "root", "living_card_spawn_egg", "task", {"visit": {"trigger": "minecraft:location", "conditions": {"player": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": f"{NS}:casino"}}}]}}})
    adv("card_shark", "visit_casino", "throwing_card_spades", "task", {"kill": kill("living_card")})
    adv("roll_the_dice", "visit_casino", "random_dice", "task", {"throw": {"trigger": "minecraft:impossible"}})
    adv("jackpot", "visit_casino", "slot_machine_spawn_egg", "challenge", {"jackpot": {"trigger": "minecraft:impossible"}},
        rewards={"experience": 100})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_tags(); gen_worldgen(); gen_advancements()
