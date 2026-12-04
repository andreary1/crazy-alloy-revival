# -*- coding: utf-8 -*-
"""0.9.0 translations (the Cloud Dimension, the Mysterious Bean, the Special Fertilizer, the Giant Beanstalk, the Cloud
Teleport and the Giant)."""
from lang_data import _common, N, I, B

EN = _common(
    {
        B("cloud_block"): "Cloud Block", B("mysterious_bean"): "Mysterious Bean", I("mysterious_bean"): "Mysterious Bean",
        I("special_fertilizer"): "Special Fertilizer", B("giant_beanstalk"): "Giant Beanstalk",
        B("giant_beanstalk_root"): "Giant Beanstalk Root", B("beanstalk_leaf"): "Beanstalk Leaf",
        B("cloud_teleport"): "Cloud Teleport", I("giant_spawn_egg"): "Giant Spawn Egg",
    },
    {
        I("mysterious_bean") + ".desc": "Found in the Wizard Tower. Plant it on dirt or grass, then use a Special Fertilizer on the sprout.",
        I("special_fertilizer") + ".desc": "Use it on a planted Mysterious Bean to grow a Giant Beanstalk. Used up only if the beanstalk grows.",
        B("giant_beanstalk") + ".desc": "The stalk of the Giant Beanstalk.",
        B("beanstalk_leaf") + ".desc": "The leaves of the Giant Beanstalk form a staircase up to the clouds.",
        B("cloud_block") + ".desc": "Soft: cushions falls.",
        B("cloud_teleport") + ".desc": "Stand on it to travel between the Overworld and the Cloud Dimension.",
        I("giant_spawn_egg") + ".desc": "Neutral. Lives in the Cloud Dimension and only fights back when hurt.",
    },
    {"giant": "Giant"},
    {
        "giant.ambient": "Giant rumbles", "giant.hurt": "Giant hurts", "giant.death": "Giant falls",
        "clouds.wind": "Wind blows",
    },
    {
        "a_mysterious_bean": ("A Mysterious Bean", "Find a Mysterious Bean in a Wizard Tower"),
        "special_fertilizer": ("Magic Compost", "Make a Special Fertilizer"),
        "up_the_beanstalk": ("Up The Beanstalk", "Grow a Giant Beanstalk with a Special Fertilizer"),
        "above_the_clouds": ("Above The Clouds", "Reach the Cloud Dimension through the Cloud Teleport"),
        "the_bigger_they_are": ("The Bigger They Are", "Defeat a Giant"),
    },
    {},
    {
        "clouds": "Cloud Dimension", "beanstalkEnabled": "Giant Beanstalk", "beanstalkHeight": "Giant Beanstalk Height",
        "beanstalkGrowthTicks": "Giant Beanstalk Growth Ticks", "cloudTeleportEnabled": "Cloud Teleport",
        "cloudTeleportDelay": "Cloud Teleport Delay", "cloudFallReturn": "Fall Back From The Clouds",
        "giantSpawnChance": "Giant Spawn Chance",
    },
    {f"biome.{N}.clouds": "Clouds",
     f"dimension.{N}.cloud_dimension": "Cloud Dimension",
     f"message.{N}.beanstalk.no_room": "No room for the beanstalk: something is in the way at %s, %s, %s (it needs %s blocks of open sky). The fertilizer was not used.",
     f"message.{N}.beanstalk.disabled": "Giant Beanstalks are turned off on this server.",
     f"message.{N}.cloud_teleport.arrived": "You reached the Cloud Dimension. Step on the Cloud Teleport to go back.",
     f"message.{N}.cloud_teleport.back": "You are back on the ground.",
     f"message.{N}.cloud_fall": "You fell off the clouds!"},
)

PT = _common(
    {
        B("cloud_block"): "Bloco de Nuvem", B("mysterious_bean"): "Feijão Misterioso", I("mysterious_bean"): "Feijão Misterioso",
        I("special_fertilizer"): "Fertilizante Especial", B("giant_beanstalk"): "Pé de Feijão Gigante",
        B("giant_beanstalk_root"): "Raiz do Pé de Feijão Gigante", B("beanstalk_leaf"): "Folha do Pé de Feijão",
        B("cloud_teleport"): "Teleporte das Nuvens", I("giant_spawn_egg"): "Ovo Gerador de Gigante",
    },
    {
        I("mysterious_bean") + ".desc": "Encontrado na Torre do Mago. Plante na terra ou na grama e use um Fertilizante Especial no broto.",
        I("special_fertilizer") + ".desc": "Use num Feijão Misterioso plantado para fazer crescer um Pé de Feijão Gigante. Só é gasto se o pé de feijão crescer.",
        B("giant_beanstalk") + ".desc": "O caule do Pé de Feijão Gigante.",
        B("beanstalk_leaf") + ".desc": "As folhas do Pé de Feijão Gigante formam uma escada até as nuvens.",
        B("cloud_block") + ".desc": "Macio: amortece quedas.",
        B("cloud_teleport") + ".desc": "Fique em cima dele para viajar entre a Superfície e a Dimensão das Nuvens.",
        I("giant_spawn_egg") + ".desc": "Neutro. Vive na Dimensão das Nuvens e só revida quando é atacado.",
    },
    {"giant": "Gigante"},
    {
        "giant.ambient": "Gigante ressoa", "giant.hurt": "Gigante se machuca", "giant.death": "Gigante cai",
        "clouds.wind": "Vento sopra",
    },
    {
        "a_mysterious_bean": ("Um Feijão Misterioso", "Encontre um Feijão Misterioso numa Torre do Mago"),
        "special_fertilizer": ("Adubo Mágico", "Prepare um Fertilizante Especial"),
        "up_the_beanstalk": ("Pé de Feijão Acima", "Faça crescer um Pé de Feijão Gigante com um Fertilizante Especial"),
        "above_the_clouds": ("Acima das Nuvens", "Chegue à Dimensão das Nuvens pelo Teleporte das Nuvens"),
        "the_bigger_they_are": ("Quanto Maior, Maior a Queda", "Derrote um Gigante"),
    },
    {},
    {
        "clouds": "Dimensão das Nuvens", "beanstalkEnabled": "Pé de Feijão Gigante", "beanstalkHeight": "Altura do Pé de Feijão Gigante",
        "beanstalkGrowthTicks": "Ticks de Crescimento do Pé de Feijão", "cloudTeleportEnabled": "Teleporte das Nuvens",
        "cloudTeleportDelay": "Espera do Teleporte das Nuvens", "cloudFallReturn": "Cair de Volta das Nuvens",
        "giantSpawnChance": "Chance de Surgir Gigante",
    },
    {f"biome.{N}.clouds": "Nuvens",
     f"dimension.{N}.cloud_dimension": "Dimensão das Nuvens",
     f"message.{N}.beanstalk.no_room": "Sem espaço para o pé de feijão: algo está no caminho em %s, %s, %s (ele precisa de %s blocos de céu aberto). O fertilizante não foi gasto.",
     f"message.{N}.beanstalk.disabled": "Os Pés de Feijão Gigantes estão desligados neste servidor.",
     f"message.{N}.cloud_teleport.arrived": "Você chegou à Dimensão das Nuvens. Pise no Teleporte das Nuvens para voltar.",
     f"message.{N}.cloud_teleport.back": "Você voltou para o chão.",
     f"message.{N}.cloud_fall": "Você caiu das nuvens!"},
)
