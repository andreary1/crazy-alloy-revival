#!/usr/bin/env python3
"""1.0.0 data, part 7: the Cloud King's court in the Cloud Dimension (Enchanted tab).

The Cloud King (boss), the Royal Giant, the King's cloud mass, the Royal Cloud Scepter (with its Condensed Cloud
Stone) and the Cloud King's crown; the Cloud King's Castle structure (template: tools/gen_royal_structures.py),
its chests, sounds, recipes, tags and advancements.

Called by tools/gen_resources.py after gen_corrupted.
"""
import json
import gen_resources as G
from gen_resources import NS, A, D, write, ns, item_def, flat_item, tag, has
from gen_stage11 import entry, pool, table, chance

W = f"{D}/worldgen"
CASTLE = "cloud_king_castle"


# =================================================================== assets
def gen_assets():
    # The scepter: the stone brightens while charging (using) and stays dim during the cooldown.
    for suffix in ("", "_charged", "_dim"):
        write(f"{A}/models/item/royal_cloud_scepter{suffix}.json", {"parent": "minecraft:item/handheld",
            "textures": {"layer0": f"{NS}:item/royal_cloud_scepter{suffix}"}})
    m = lambda s: {"type": "minecraft:model", "model": f"{NS}:item/royal_cloud_scepter{s}"}
    write(f"{A}/items/royal_cloud_scepter.json", {"model": {
        "type": "minecraft:condition", "property": "minecraft:using_item", "on_true": m("_charged"),
        "on_false": {"type": "minecraft:range_dispatch", "property": "minecraft:cooldown",
                     "entries": [{"threshold": 0.01, "model": m("_dim")}], "fallback": m("")}}})
    for it in ("condensed_cloud_stone", "cloud_king_crown", "cloud_mass", "cloud_king_spawn_egg", "royal_giant_spawn_egg"):
        flat_item(it)
    write(f"{A}/equipment/cloud_king_crown.json", {"layers": {"humanoid": [{"texture": ns("cloud_king_crown")}]}})


# =================================================================== sounds
def gen_sounds():
    path = f"{A}/sounds.json"
    sounds = json.load(open(path, encoding="utf-8"))

    def ev(events, subtitle, pitch, volume=1.0):
        # Provisional: vanilla sound events, re-pitched (deep and heavy for the King and his court).
        return {"subtitle": f"subtitles.{NS}.{subtitle}",
                "sounds": [{"name": e, "type": "event", "pitch": pitch, "volume": volume} for e in events]}
    s = sounds
    s["entity.cloud_king.ambient"] = ev(["minecraft:entity.ravager.ambient", "minecraft:entity.polar_bear.ambient"], "cloud_king.ambient", 0.5)
    s["entity.cloud_king.hurt"] = ev(["minecraft:entity.ravager.hurt"], "cloud_king.hurt", 0.55)
    s["entity.cloud_king.death"] = ev(["minecraft:entity.ravager.death", "minecraft:entity.elder_guardian.death"], "cloud_king.death", 0.5)
    s["entity.cloud_king.rise"] = ev(["minecraft:entity.ravager.roar"], "cloud_king.rise", 0.45, 1.4)
    s["entity.cloud_king.windup"] = ev(["minecraft:entity.warden.attack_impact", "minecraft:item.armor.equip_chain"], "cloud_king.windup", 0.5)
    s["entity.cloud_king.slam"] = ev(["minecraft:item.mace.smash_ground_heavy"], "cloud_king.slam", 0.6, 1.4)
    s["entity.cloud_king.stomp"] = ev(["minecraft:entity.warden.sonic_charge", "minecraft:item.mace.smash_ground"], "cloud_king.stomp", 0.5, 1.3)
    s["entity.cloud_king.throw"] = ev(["minecraft:entity.breeze.shoot"], "cloud_king.throw", 0.6)
    s["entity.cloud_king.sweep"] = ev(["minecraft:entity.player.attack.sweep"], "cloud_king.sweep", 0.45, 1.5)
    s["entity.cloud_king.summon"] = ev(["minecraft:event.raid.horn"], "cloud_king.summon", 1.2, 0.8)
    s["entity.cloud_king.pant"] = ev(["minecraft:entity.ravager.stunned"], "cloud_king.pant", 0.5)
    s["entity.royal_giant.ambient"] = ev(["minecraft:entity.ravager.ambient"], "royal_giant.ambient", 0.75, 0.8)
    s["entity.royal_giant.hurt"] = ev(["minecraft:entity.ravager.hurt"], "royal_giant.hurt", 0.8)
    s["entity.royal_giant.death"] = ev(["minecraft:entity.ravager.death"], "royal_giant.death", 0.8)
    s["entity.royal_giant.swing"] = ev(["minecraft:entity.player.attack.sweep", "minecraft:item.trident.throw"], "royal_giant.swing", 0.5)
    s["entity.cloud_mass.burst"] = ev(["minecraft:entity.wind_charge.wind_burst"], "cloud_mass.burst", 0.7)
    s["item.royal_cloud_scepter.charge"] = ev(["minecraft:block.beacon.power_select"], "royal_cloud_scepter.charge", 1.6, 0.6)
    s["item.royal_cloud_scepter.wave"] = ev(["minecraft:entity.wind_charge.wind_burst", "minecraft:item.mace.smash_air"], "royal_cloud_scepter.wave", 0.9)
    write(path, sounds)


# =================================================================== loot
def gen_loot():
    looting = {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
               "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}
    killed = {"condition": "minecraft:killed_by_player"}
    # The King always leaves his scepter, its stone and his crown (one King per castle, so the first win is guaranteed).
    table("entities/cloud_king", "entity", [
        pool(1.0, [entry("royal_cloud_scepter")]),
        pool(1.0, [entry("condensed_cloud_stone")]),
        pool(1.0, [entry("cloud_king_crown")]),
        pool(1.0, [entry("minecraft:gold_ingot", 4.0, 8.0)]),
        pool(1.0, [entry("minecraft:diamond", 2.0, 4.0)]),
        pool(1.0, [entry("cloud_fiber", 3.0, 6.0)])])
    # Royal Giants: castle food, common materials and small treasures.
    table("entities/royal_giant", "entity", [
        pool(1.0, [entry("minecraft:bread", 1.0, 3.0, weight=3, extra=[looting]), entry("minecraft:cooked_beef", 1.0, 2.0, weight=2, extra=[looting]),
                   entry("minecraft:pumpkin_pie", weight=1)]),
        pool(1.0, [entry("minecraft:gold_nugget", 2.0, 5.0, extra=[looting])]),
        pool(1.0, [entry("cloud_fiber", 0.0, 2.0)]),
        pool(1.0, [entry("minecraft:gold_ingot", weight=3), entry("minecraft:emerald", weight=1)], conditions=[killed, chance(0.2)])])
    table("entities/cloud_mass", "entity", [])

    # Castle chests (revival numbers).
    table("chests/castle_storeroom", "chest", [
        pool(5.0, [entry("minecraft:bread", 2.0, 5.0, weight=4), entry("minecraft:wheat", 4.0, 10.0, weight=4), entry("minecraft:apple", 2.0, 5.0, weight=3),
                   entry("cloud_fiber", 1.0, 4.0, weight=3), entry("minecraft:gold_nugget", 3.0, 9.0, weight=3), entry("minecraft:string", 2.0, 6.0, weight=2),
                   entry("minecraft:honey_bottle", 1.0, 2.0, weight=2)], lo=3.0)])
    table("chests/castle_kitchen", "chest", [
        pool(5.0, [entry("minecraft:cake", weight=2), entry("minecraft:pumpkin_pie", 1.0, 3.0, weight=3), entry("minecraft:cooked_beef", 2.0, 5.0, weight=4),
                   entry("minecraft:golden_carrot", 1.0, 3.0, weight=2), entry("minecraft:sugar", 3.0, 8.0, weight=3), entry("minecraft:egg", 2.0, 6.0, weight=3),
                   entry("minecraft:golden_apple", weight=1)], lo=3.0)])
    table("chests/castle_guard_quarters", "chest", [
        pool(1.0, [entry("gale_core")], conditions=[chance(0.25)]),
        pool(4.0, [entry("minecraft:iron_ingot", 2.0, 6.0, weight=4), entry("minecraft:gold_ingot", 1.0, 4.0, weight=3), entry("storm_shard", 1.0, 2.0, weight=2),
                   entry("minecraft:arrow", 8.0, 16.0, weight=3), entry("cloud_lined_boots", weight=1), entry("minecraft:experience_bottle", 2.0, 5.0, weight=3),
                   entry("minecraft:diamond", weight=1)], lo=3.0)])
    table("chests/castle_treasury", "chest", [
        pool(5.0, [entry("minecraft:gold_ingot", 3.0, 8.0, weight=4), entry("minecraft:gold_block", weight=1), entry("minecraft:diamond", 1.0, 3.0, weight=3),
                   entry("minecraft:emerald", 2.0, 6.0, weight=3), entry("minecraft:golden_apple", weight=2), entry("minecraft:enchanted_golden_apple", weight=1),
                   entry("minecraft:experience_bottle", 3.0, 7.0, weight=3)], lo=4.0)])


# =================================================================== recipes
def gen_recipes():
    G.shaped("royal_cloud_scepter", ["FCF", " G ", " G "], {"F": "cloud_fiber", "C": "condensed_cloud_stone", "G": "minecraft:gold_ingot"},
             "royal_cloud_scepter", 1, "equipment")


# =================================================================== tags
def gen_tags():
    n = lambda *xs: [ns(x) for x in xs]
    tag("item", NS, "royal_scepter_repair_materials", n("condensed_cloud_stone"))
    tag("item", "minecraft", "swords", n("royal_cloud_scepter"))
    tag("item", "minecraft", "head_armor", n("cloud_king_crown"))
    tag("entity_type", "minecraft", "fall_damage_immune", n("cloud_king"))
    tag("worldgen/biome", NS, f"has_structure/{CASTLE}", n("clouds"))


# =================================================================== worldgen
def gen_worldgen():
    # The castle sits on the cloud terrain if there is some under its middle, otherwise it floats on its own island
    # (CloudArenaStructure); template layer 10 is the courtyard floor.
    write(f"{W}/structure/{CASTLE}.json", {"type": f"{NS}:cloud_arena", "biomes": f"#{NS}:has_structure/{CASTLE}",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none",
        "template": f"{NS}:{CASTLE}", "min_y": 100, "max_y": 170, "floor": 10})
    for freq, (sp, sep) in {"rare": (64, 24), "normal": (44, 16), "common": (30, 11)}.items():
        write(f"{W}/structure_set/{CASTLE}_{freq}.json", {
            "neoforge:conditions": [{"type": f"{NS}:structure_frequency", "frequency": freq, "structure": CASTLE}],
            "structures": [{"structure": f"{NS}:{CASTLE}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": sp, "separation": sep, "salt": 903377121}})


# =================================================================== advancements
def gen_advancements():
    done = {"done": {"trigger": "minecraft:impossible"}}
    kill = {"kill": {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": ns("cloud_king")}}]}}}
    G.adv("audience_with_the_king", "above_the_clouds", "cloud_king_crown", "goal", done)
    G.adv("cloud_king_defeated", "audience_with_the_king", "royal_cloud_scepter", "challenge", kill, rewards={"experience": 300})
    G.adv("heavy_is_the_head", "cloud_king_defeated", "cloud_king_crown", "task", {"crown": has("cloud_king_crown")})


def generate():
    gen_assets(); gen_sounds(); gen_loot(); gen_recipes(); gen_tags(); gen_worldgen(); gen_advancements()
