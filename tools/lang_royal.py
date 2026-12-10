# -*- coding: utf-8 -*-
"""1.0.0 translations, part 7: the Cloud King's court (Rei das Nuvens)."""
from lang_data import _common, N, I

M = f"message.{N}"
S = f"structure.{N}"

EN = _common(
    {
        I("royal_cloud_scepter"): "Royal Cloud Scepter", I("condensed_cloud_stone"): "Condensed Cloud Stone",
        I("cloud_king_crown"): "Cloud King's Crown", I("cloud_mass"): "Cloud Mass",
        I("cloud_king_spawn_egg"): "Cloud King Spawn Egg", I("royal_giant_spawn_egg"): "Royal Giant Spawn Egg",
    },
    {},
    {"cloud_king": "The Cloud King", "royal_giant": "Royal Giant", "cloud_mass": "Cloud Mass"},
    {
        "cloud_king.ambient": "The Cloud King grumbles", "cloud_king.hurt": "The Cloud King hurts", "cloud_king.death": "The Cloud King falls",
        "cloud_king.rise": "The Cloud King rises from his throne", "cloud_king.windup": "The Cloud King gathers his strength",
        "cloud_king.slam": "Scepter slams the floor", "cloud_king.stomp": "The Cloud King stomps", "cloud_king.throw": "The Cloud King throws a cloud",
        "cloud_king.sweep": "Scepter sweeps", "cloud_king.summon": "The Cloud King calls his guards", "cloud_king.pant": "The Cloud King pants",
        "royal_giant.ambient": "Royal Giant grumbles", "royal_giant.hurt": "Royal Giant hurts", "royal_giant.death": "Royal Giant dies",
        "royal_giant.swing": "Royal Giant winds up", "cloud_mass.burst": "Cloud bursts",
        "royal_cloud_scepter.charge": "Scepter charged", "royal_cloud_scepter.wave": "Pressure wave",
    },
    {
        "audience_with_the_king": ("An Audience with the King", "Wake the Cloud King in his throne room"),
        "cloud_king_defeated": ("The Old King Falls", "Defeat the Cloud King"),
        "heavy_is_the_head": ("Heavy Is the Head", "Get the Cloud King's Crown"),
    },
    {},
    {
        "cloudKing": "Cloud King", "cloudKingCastleFrequency": "Cloud King's Castle Frequency", "cloudKingHealth": "Cloud King Health",
        "cloudKingDamageMultiplier": "Cloud King Damage Multiplier", "cloudKingWakeRadius": "Cloud King Wake Radius",
        "cloudKingSummons": "Cloud King Calls Guards", "cloudKingMaxGuards": "Cloud King Max Guards",
        "royalGiantHealth": "Royal Giant Health", "royalGiantDamage": "Royal Giant Damage",
        "scepterWaveDamage": "Scepter Pressure Wave Damage", "scepterWaveCooldown": "Scepter Pressure Wave Cooldown",
    },
    {
        f"{M}.cloud_king.defeated": "The Cloud King sits down one last time and fades into cloud. His crown and scepter lie in the middle of the hall.",
        f"{S}.cloud_king_castle": "Cloud King's Castle",
    },
)

PT = _common(
    {
        I("royal_cloud_scepter"): "Cetro Real das Nuvens", I("condensed_cloud_stone"): "Pedra de Nuvem Condensada",
        I("cloud_king_crown"): "Coroa do Rei das Nuvens", I("cloud_mass"): "Massa de Nuvem",
        I("cloud_king_spawn_egg"): "Ovo Gerador do Rei das Nuvens", I("royal_giant_spawn_egg"): "Ovo Gerador de Gigante da Corte",
    },
    {},
    {"cloud_king": "O Rei das Nuvens", "royal_giant": "Gigante da Corte", "cloud_mass": "Massa de Nuvem"},
    {
        "cloud_king.ambient": "Rei das Nuvens resmunga", "cloud_king.hurt": "Rei das Nuvens se fere", "cloud_king.death": "Rei das Nuvens cai",
        "cloud_king.rise": "Rei das Nuvens se levanta do trono", "cloud_king.windup": "Rei das Nuvens toma impulso",
        "cloud_king.slam": "Cetro golpeia o chão", "cloud_king.stomp": "Rei das Nuvens pisa forte", "cloud_king.throw": "Rei das Nuvens arremessa uma nuvem",
        "cloud_king.sweep": "Cetro varre o salão", "cloud_king.summon": "Rei das Nuvens chama os guardas", "cloud_king.pant": "Rei das Nuvens ofega",
        "royal_giant.ambient": "Gigante da Corte resmunga", "royal_giant.hurt": "Gigante da Corte se fere", "royal_giant.death": "Gigante da Corte morre",
        "royal_giant.swing": "Gigante da Corte toma impulso", "cloud_mass.burst": "Nuvem se desfaz",
        "royal_cloud_scepter.charge": "Cetro carregado", "royal_cloud_scepter.wave": "Onda de pressão",
    },
    {
        "audience_with_the_king": ("Audiência com o Rei", "Desperte o Rei das Nuvens na sala do trono"),
        "cloud_king_defeated": ("Cai o Velho Rei", "Derrote o Rei das Nuvens"),
        "heavy_is_the_head": ("Pesada É a Coroa", "Obtenha a Coroa do Rei das Nuvens"),
    },
    {},
    {
        "cloudKing": "Rei das Nuvens", "cloudKingCastleFrequency": "Frequência do Castelo do Rei das Nuvens", "cloudKingHealth": "Vida do Rei das Nuvens",
        "cloudKingDamageMultiplier": "Multiplicador de Dano do Rei das Nuvens", "cloudKingWakeRadius": "Raio para Despertar o Rei das Nuvens",
        "cloudKingSummons": "Rei das Nuvens Chama Guardas", "cloudKingMaxGuards": "Máximo de Guardas do Rei das Nuvens",
        "royalGiantHealth": "Vida do Gigante da Corte", "royalGiantDamage": "Dano do Gigante da Corte",
        "scepterWaveDamage": "Dano da Onda de Pressão do Cetro", "scepterWaveCooldown": "Recarga da Onda de Pressão do Cetro",
    },
    {
        f"{M}.cloud_king.defeated": "O Rei das Nuvens se senta uma última vez e se desfaz em nuvem. A coroa e o cetro estão no centro do salão.",
        f"{S}.cloud_king_castle": "Castelo do Rei das Nuvens",
    },
)
