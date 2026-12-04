# -*- coding: utf-8 -*-
"""0.8.0 translations: the Alloy System (Cobalt, Chromite, Lead, Jade, the Alloy Table and the Alloy Picker).

Name choice: the original registers the purple mineral as "Chromite" (item, ores and recipe); only the written
proposal called it "Chromium". The game shows "Chromite" / "Cromita" everywhere, because that is what the player
mines and puts in the recipe, and because chromite is the mineral (chromium is the metal extracted from it), which
fits the purple fragment icon rather than an ingot.
"""
from lang_data import _common, N, I, B

ORE_CONFIG_EN = {
    "ores": "Alloy System Ores", "cobaltOre": "Cobalt", "chromiteOre": "Chromite", "leadOre": "Lead",
    "tourmalineOre": "Tourmaline", "jadeOre": "Jade",
    "ore.enabled": "Generate", "ore.biomes": "Biomes", "ore.stoneVeins": "Veins per Chunk (Stone)",
    "ore.deepslateVeins": "Veins per Chunk (Deepslate)", "ore.stoneMinY": "Lowest Y (Stone)", "ore.stoneMaxY": "Highest Y (Stone)",
    "ore.deepslateMinY": "Lowest Y (Deepslate)", "ore.deepslateMaxY": "Highest Y (Deepslate)",
}
ORE_CONFIG_PT = {
    "ores": "Minérios do Sistema de Ligas", "cobaltOre": "Cobalto", "chromiteOre": "Cromita", "leadOre": "Chumbo",
    "tourmalineOre": "Turmalina", "jadeOre": "Jade",
    "ore.enabled": "Gerar", "ore.biomes": "Biomas", "ore.stoneVeins": "Veios por Chunk (Pedra)",
    "ore.deepslateVeins": "Veios por Chunk (Ardósia)", "ore.stoneMinY": "Y Mínimo (Pedra)", "ore.stoneMaxY": "Y Máximo (Pedra)",
    "ore.deepslateMinY": "Y Mínimo (Ardósia)", "ore.deepslateMaxY": "Y Máximo (Ardósia)",
}

EN = _common(
    {
        B("cobalt_ore"): "Cobalt Ore", B("deepslate_cobalt_ore"): "Deepslate Cobalt Ore",
        B("chromite_ore"): "Chromite Ore", B("deepslate_chromite_ore"): "Deepslate Chromite Ore",
        B("lead_ore"): "Lead Ore", B("deepslate_lead_ore"): "Deepslate Lead Ore",
        B("jade_ore"): "Jade Ore", B("deepslate_jade_ore"): "Deepslate Jade Ore",
        B("alloy_table"): "Alloy Table",
        I("raw_cobalt"): "Raw Cobalt", I("cobalt_ingot"): "Cobalt Ingot", I("chromite"): "Chromite",
        I("raw_lead"): "Raw Lead", I("lead_ingot"): "Lead Ingot", I("jade"): "Jade", I("alloy_picker"): "Alloy Picker",
    },
    {
        B("cobalt_ore") + ".desc": "Forests, Meadows and Plains, between Y=-20 and Y=16.",
        B("deepslate_cobalt_ore") + ".desc": "Forests, Meadows and Plains, between Y=-50 and Y=8.",
        B("chromite_ore") + ".desc": "Deserts and Badlands, between Y=-20 and Y=16.",
        B("deepslate_chromite_ore") + ".desc": "Deserts and Badlands, between Y=-50 and Y=8.",
        B("lead_ore") + ".desc": "Taigas, Snowy Taigas and Snowy Plains, between Y=-20 and Y=16.",
        B("deepslate_lead_ore") + ".desc": "Taigas, Snowy Taigas and Snowy Plains, between Y=-50 and Y=8.",
        B("jade_ore") + ".desc": "Only in the Mushroom Depths (Y=-45 to 5). Needs the Alloy Picker.",
        B("deepslate_jade_ore") + ".desc": "Only in the Mushroom Depths (Y=-45 to 5). Needs the Alloy Picker.",
        B("tourmaline_ore") + ".desc": "Only in Candy Caves (Y=-25 to 15). Needs the Alloy Picker.",
        B("deepslate_tourmaline_ore") + ".desc": "Only in Candy Caves (Y=-25 to 15). Needs the Alloy Picker.",
        B("alloy_table") + ".desc": "Crafting station for the mod's ores, with a 7x7 grid.",
        I("raw_cobalt") + ".desc": "Smelt it into a Cobalt Ingot.",
        I("raw_lead") + ".desc": "Smelt it into a Lead Ingot.",
        I("cobalt_ingot") + ".desc": "A conventional metal. Used at the Alloy Table.",
        I("lead_ingot") + ".desc": "A conventional metal. Used at the Alloy Table.",
        I("chromite") + ".desc": "A conventional mineral. Used at the Alloy Table.",
        I("jade") + ".desc": "A special material of the Mushroom Depths.",
        I("tourmaline") + ".desc": "A special material of the Candy Caves. Tools made from it are tougher than iron.",
        I("alloy_picker") + ".desc": "Mines the special materials: Jade and Tourmaline.",
        I("alloy_picker") + ".desc.2": "Made at the Alloy Table.",
    },
    {},
    {},
    {
        "regional_metals": ("Regional Metals", "Get a Cobalt Ingot, a Lead Ingot and a piece of Chromite"),
        "the_alloy_table": ("The Alloy Table", "Build an Alloy Table"),
        "alloy_picker": ("Alloy Picker", "Make the Alloy Picker at the Alloy Table"),
        "green_gem": ("Green Gem", "Mine Jade in the Mushroom Depths"),
    },
    {
        f"container.{N}.alloy_table": "The Alloy Table",
        f"gui.{N}.alloy_table.recipes": "Recipes",
        f"gui.{N}.alloy_table.show_guide": "Show guide",
        f"gui.{N}.alloy_table.hide_guide": "Hide guide",
        f"gui.{N}.alloy_table.needs": "%s x %s",
        f"gui.{N}.alloy_table.click": "Click to show or hide it in the grid",
    },
    ORE_CONFIG_EN,
    {},
)

PT = _common(
    {
        B("cobalt_ore"): "Minério de Cobalto", B("deepslate_cobalt_ore"): "Minério de Cobalto de Ardósia",
        B("chromite_ore"): "Minério de Cromita", B("deepslate_chromite_ore"): "Minério de Cromita de Ardósia",
        B("lead_ore"): "Minério de Chumbo", B("deepslate_lead_ore"): "Minério de Chumbo de Ardósia",
        B("jade_ore"): "Minério de Jade", B("deepslate_jade_ore"): "Minério de Jade de Ardósia",
        B("alloy_table"): "Mesa de Ligas",
        I("raw_cobalt"): "Cobalto Bruto", I("cobalt_ingot"): "Lingote de Cobalto", I("chromite"): "Cromita",
        I("raw_lead"): "Chumbo Bruto", I("lead_ingot"): "Lingote de Chumbo", I("jade"): "Jade", I("alloy_picker"): "Picareta de Ligas",
    },
    {
        B("cobalt_ore") + ".desc": "Florestas, Prados e Planícies, entre Y=-20 e Y=16.",
        B("deepslate_cobalt_ore") + ".desc": "Florestas, Prados e Planícies, entre Y=-50 e Y=8.",
        B("chromite_ore") + ".desc": "Desertos e Terras Áridas, entre Y=-20 e Y=16.",
        B("deepslate_chromite_ore") + ".desc": "Desertos e Terras Áridas, entre Y=-50 e Y=8.",
        B("lead_ore") + ".desc": "Taigas, Taigas Nevadas e Planícies Nevadas, entre Y=-20 e Y=16.",
        B("deepslate_lead_ore") + ".desc": "Taigas, Taigas Nevadas e Planícies Nevadas, entre Y=-50 e Y=8.",
        B("jade_ore") + ".desc": "Só nas Profundezas dos Cogumelos (Y=-45 a 5). Precisa da Picareta de Ligas.",
        B("deepslate_jade_ore") + ".desc": "Só nas Profundezas dos Cogumelos (Y=-45 a 5). Precisa da Picareta de Ligas.",
        B("tourmaline_ore") + ".desc": "Só nas Cavernas Doces (Y=-25 a 15). Precisa da Picareta de Ligas.",
        B("deepslate_tourmaline_ore") + ".desc": "Só nas Cavernas Doces (Y=-25 a 15). Precisa da Picareta de Ligas.",
        B("alloy_table") + ".desc": "Estação de criação com os minérios do mod, com grade 7x7.",
        I("raw_cobalt") + ".desc": "Derreta para obter um Lingote de Cobalto.",
        I("raw_lead") + ".desc": "Derreta para obter um Lingote de Chumbo.",
        I("cobalt_ingot") + ".desc": "Um metal convencional. Usado na Mesa de Ligas.",
        I("lead_ingot") + ".desc": "Um metal convencional. Usado na Mesa de Ligas.",
        I("chromite") + ".desc": "Um mineral convencional. Usado na Mesa de Ligas.",
        I("jade") + ".desc": "Um material especial das Profundezas dos Cogumelos.",
        I("tourmaline") + ".desc": "Um material especial das Cavernas Doces. Ferramentas feitas dela são mais resistentes que as de ferro.",
        I("alloy_picker") + ".desc": "Minera os materiais especiais: Jade e Turmalina.",
        I("alloy_picker") + ".desc.2": "Feita na Mesa de Ligas.",
    },
    {},
    {},
    {
        "regional_metals": ("Metais Regionais", "Consiga um Lingote de Cobalto, um Lingote de Chumbo e uma Cromita"),
        "the_alloy_table": ("A Mesa de Ligas", "Construa uma Mesa de Ligas"),
        "alloy_picker": ("Picareta de Ligas", "Faça a Picareta de Ligas na Mesa de Ligas"),
        "green_gem": ("Gema Verde", "Minere Jade nas Profundezas dos Cogumelos"),
    },
    {
        f"container.{N}.alloy_table": "A Mesa de Ligas",
        f"gui.{N}.alloy_table.recipes": "Receitas",
        f"gui.{N}.alloy_table.show_guide": "Mostrar guia",
        f"gui.{N}.alloy_table.hide_guide": "Ocultar guia",
        f"gui.{N}.alloy_table.needs": "%s x %s",
        f"gui.{N}.alloy_table.click": "Clique para mostrar ou ocultar na grade",
    },
    ORE_CONFIG_PT,
    {},
)
