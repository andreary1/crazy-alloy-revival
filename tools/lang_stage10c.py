# -*- coding: utf-8 -*-
"""0.9.0 translations, part 3 (Overworld tab: the Casino, Living Cards, Throwing Cards, Living Dice, Random Die,
Slot Machine)."""
from lang_data import _common, N, I, B

M = f"message.{N}.random_dice"

EN = _common(
    {
        I("throwing_card_spades"): "Throwing Card (Spades)", I("throwing_card_clubs"): "Throwing Card (Clubs)",
        I("throwing_card_hearts"): "Throwing Card (Hearts)", I("throwing_card_diamonds"): "Throwing Card (Diamonds)",
        I("random_dice"): "Random Die",
        I("living_card_spawn_egg"): "Living Card Spawn Egg", I("living_dice_spawn_egg"): "Living Die Spawn Egg",
        I("slot_machine_spawn_egg"): "Slot Machine Spawn Egg",
    },
    {
        I("throwing_card_spades") + ".desc": "Thrown fast and straight; 4 damage. Each throw uses one card.",
        I("throwing_card_clubs") + ".desc": "Thrown fast and straight; 4 damage. Each throw uses one card.",
        I("throwing_card_hearts") + ".desc": "Thrown fast and straight; 4 damage. Each throw uses one card.",
        I("throwing_card_diamonds") + ".desc": "Thrown fast and straight; 4 damage. Each throw uses one card.",
        I("random_dice") + ".desc": "Throw it and see what comes up: 1 Slowness, 2 smoke, 3 a weak Living Card, 4 Speed, 5 Resistance, 6 healing.",
        I("living_card_spawn_egg") + ".desc": "Hostile. Turns edge-on, slides at you and cuts, then backs off.",
        I("living_dice_spawn_egg") + ".desc": "Hostile. Tumbles towards you and lands on you, then rests a moment.",
        I("slot_machine_spawn_egg") + ".desc": "Hostile. Hops and slams; when defeated it spins its reels once.",
    },
    {"living_card": "Living Card", "living_dice": "Living Die", "slot_machine": "Slot Machine",
     "throwing_card": "Throwing Card", "random_dice": "Random Die"},
    {
        "living_card.ambient": "Living Card rustles", "living_card.hurt": "Living Card creases", "living_card.death": "Living Card tears",
        "living_card.flick": "Living Card flicks", "living_card.dash": "Living Card slices",
        "living_dice.ambient": "Living Die rattles", "living_dice.hurt": "Living Die chips", "living_dice.death": "Living Die cracks",
        "living_dice.tumble": "Living Die tumbles", "living_dice.slam": "Living Die slams",
        "slot_machine.ambient": "Slot Machine ticks", "slot_machine.hurt": "Slot Machine clangs", "slot_machine.death": "Slot Machine breaks down",
        "slot_machine.wake": "Slot Machine clatters awake", "slot_machine.hop": "Slot Machine thuds", "slot_machine.slam": "Slot Machine slams",
        "slot_machine.spin": "Reels spin", "slot_machine.win": "Slot Machine pays out", "slot_machine.jackpot": "Jackpot!",
        "slot_machine.threat": "Slot Machine buzzes angrily", "slot_machine.empty": "Slot Machine powers down",
        "throwing_card.throw": "Card thrown", "throwing_card.hit": "Card snaps",
        "random_dice.throw": "Die thrown", "random_dice.bounce": "Die bounces", "random_dice.result": "Die settles",
    },
    {
        "visit_casino": ("The House Always Wins", "Find a Casino in a desert or the badlands"),
        "card_shark": ("Card Shark", "Defeat a Living Card"),
        "roll_the_dice": ("Roll The Dice", "Throw a Random Die"),
        "jackpot": ("Jackpot!", "Line up three sevens on a defeated Slot Machine"),
    },
    {},
    {
        "casino": "Casino", "casinoFrequency": "Casino Frequency", "casinoMobs": "Creatures Placed in Casinos",
        "slotMachineDraw": "Slot Machine Draw", "slotMachineThreats": "Slot Machine Threats", "randomDiceSummons": "Random Die Summons a Card",
    },
    {M: "Die: %s, %s",
     M + ".slowness": "Slowness", M + ".smoke": "a puff of smoke", M + ".card": "a Living Card!", M + ".speed": "Speed",
     M + ".resistance": "Resistance", M + ".heal": "healing"},
)

PT = _common(
    {
        I("throwing_card_spades"): "Carta Arremessável (Espadas)", I("throwing_card_clubs"): "Carta Arremessável (Paus)",
        I("throwing_card_hearts"): "Carta Arremessável (Copas)", I("throwing_card_diamonds"): "Carta Arremessável (Ouros)",
        I("random_dice"): "Dado Aleatório",
        I("living_card_spawn_egg"): "Ovo Gerador de Carta Viva", I("living_dice_spawn_egg"): "Ovo Gerador de Dado Vivo",
        I("slot_machine_spawn_egg"): "Ovo Gerador de Caça-Níqueis",
    },
    {
        I("throwing_card_spades") + ".desc": "Arremessada rápida e reta; 4 de dano. Cada arremesso gasta uma carta.",
        I("throwing_card_clubs") + ".desc": "Arremessada rápida e reta; 4 de dano. Cada arremesso gasta uma carta.",
        I("throwing_card_hearts") + ".desc": "Arremessada rápida e reta; 4 de dano. Cada arremesso gasta uma carta.",
        I("throwing_card_diamonds") + ".desc": "Arremessada rápida e reta; 4 de dano. Cada arremesso gasta uma carta.",
        I("random_dice") + ".desc": "Jogue e veja o que sai: 1 Lentidão, 2 fumaça, 3 uma Carta Viva fraca, 4 Velocidade, 5 Resistência, 6 cura.",
        I("living_card_spawn_egg") + ".desc": "Hostil. Fica de perfil, desliza até você e corta, depois recua.",
        I("living_dice_spawn_egg") + ".desc": "Hostil. Vem tombando até você e cai em cima, depois para um instante.",
        I("slot_machine_spawn_egg") + ".desc": "Hostil. Pula e bate com o gabinete; derrotada, gira os rolos uma vez.",
    },
    {"living_card": "Carta Viva", "living_dice": "Dado Vivo", "slot_machine": "Caça-Níqueis",
     "throwing_card": "Carta Arremessável", "random_dice": "Dado Aleatório"},
    {
        "living_card.ambient": "Carta Viva farfalha", "living_card.hurt": "Carta Viva amassa", "living_card.death": "Carta Viva rasga",
        "living_card.flick": "Carta Viva estala", "living_card.dash": "Carta Viva corta",
        "living_dice.ambient": "Dado Vivo chacoalha", "living_dice.hurt": "Dado Vivo lasca", "living_dice.death": "Dado Vivo racha",
        "living_dice.tumble": "Dado Vivo tomba", "living_dice.slam": "Dado Vivo bate no chão",
        "slot_machine.ambient": "Caça-Níqueis tiquetaqueia", "slot_machine.hurt": "Caça-Níqueis ressoa", "slot_machine.death": "Caça-Níqueis quebra",
        "slot_machine.wake": "Caça-Níqueis desperta com estalos", "slot_machine.hop": "Caça-Níqueis aterrissa", "slot_machine.slam": "Caça-Níqueis golpeia",
        "slot_machine.spin": "Rolos giram", "slot_machine.win": "Caça-Níqueis paga", "slot_machine.jackpot": "Jackpot!",
        "slot_machine.threat": "Caça-Níqueis zumbe com raiva", "slot_machine.empty": "Caça-Níqueis se apaga",
        "throwing_card.throw": "Carta arremessada", "throwing_card.hit": "Carta estala",
        "random_dice.throw": "Dado jogado", "random_dice.bounce": "Dado quica", "random_dice.result": "Dado para",
    },
    {
        "visit_casino": ("A Casa Sempre Vence", "Encontre um Cassino no deserto ou nas badlands"),
        "card_shark": ("Trapaceiro de Cartas", "Derrote uma Carta Viva"),
        "roll_the_dice": ("A Sorte Está Lançada", "Jogue um Dado Aleatório"),
        "jackpot": ("Jackpot!", "Tire três setes numa Caça-Níqueis derrotada"),
    },
    {},
    {
        "casino": "Cassino", "casinoFrequency": "Frequência do Cassino", "casinoMobs": "Criaturas Colocadas nos Cassinos",
        "slotMachineDraw": "Sorteio da Caça-Níqueis", "slotMachineThreats": "Ameaças da Caça-Níqueis", "randomDiceSummons": "Dado Aleatório Invoca Carta",
    },
    {M: "Dado: %s, %s",
     M + ".slowness": "Lentidão", M + ".smoke": "uma nuvem de fumaça", M + ".card": "uma Carta Viva!", M + ".speed": "Velocidade",
     M + ".resistance": "Resistência", M + ".heal": "cura"},
)
