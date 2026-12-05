#!/usr/bin/env python3
"""Builds the 0.9.0 Casino template (data/crazyalloy_revival/structure/casino.nbt), found in Deserts and Badlands.

Revival design (the original never had a definitive look; this follows the project owner's description):
Outside: a long sandstone building with orange and red terracotta bands and a red terracotta base. A wide entrance
(7 blocks) is framed by two tall red sandstone pillars ringed with lights, under a marquee of bulbs and gold; the
parapet has red stripes. Sand has drifted against the corners and over parts of the roof, and a few bulbs are dead.
Inside, the main hall (37 x 28, 9 high): a light floor crossed by dark strips, with red carpets marking the routes
(a central aisle from the door to the bar and a cross aisle). Four big game tables with their own volume: two card
tables (green felt, dark wood rim, stacks of chips with candles on top, stools), a roulette table (a red and black
wheel round a gold hub with a spindle) and a dice table (two big white dice on the felt). Rows of decorative slot
machines with side levers along both side walls (two real Slot Machines stand among them). Tall pillars with lit
bands, chandeliers over each table and darker stretches between the sectors.
At the back, a long bar: counter with a stone top, a row of stools and a lit canopy, shelves of barrels and bottles
behind. Two staff doors lead to the service corridor: storerooms on both sides (chests: chests/casino_storage) and,
in the middle, the vault behind an iron door: gold walls, iron-bar window and three chests (chests/casino_vault).
Creatures: four Living Cards (one per suit) among the tables, two Living Dice in the open areas, three Slot
Machines (two in the machine rows, one by the vault). Two spawners hidden in the floor: Living Cards (between the
tables) and Living Dice (cross aisle). No Slot Machine spawner: each machine's draw is a one-off.
Front = north (z 0) in template space; the game rotates the whole template when it places it.
Run: python3 tools/gen_stage10c_structures.py   (requires nbtlib)
"""
from nbtlib import Byte, String
from gen_stage4_structures import Template, spawner, container, STAIR, NOT_WET

W, H, D = 41, 16, 49
X0, X1 = 1, 39          # outer walls
ZF, ZB = 4, 47          # front and back walls
HALL_Z1 = 33            # last row of the main hall
HALL_TOP = 10           # last air row of the hall (ceiling at 11)
SERV_TOP = 5            # last air row of the service wing (ceiling at 6)

SS = "minecraft:smooth_sandstone"
CUT = "minecraft:cut_sandstone"
CHIS = "minecraft:chiseled_sandstone"
RSS = "minecraft:cut_red_sandstone"
RCHIS = "minecraft:chiseled_red_sandstone"
ORANGE = "minecraft:orange_terracotta"
REDT = "minecraft:red_terracotta"
WHITE_T = "minecraft:white_terracotta"
BLACK_T = "minecraft:black_terracotta"
LIGHT = "minecraft:ochre_froglight"
PEARL = "minecraft:pearlescent_froglight"
OAK = "minecraft:dark_oak_planks"
CLOSED_DOOR = dict(hinge="left", open="false", powered="false")


def fence(t, x, y, z, **sides):
    t.put(x, y, z, "minecraft:dark_oak_fence", north=sides.get("n", "false"), south=sides.get("s", "false"),
          east=sides.get("e", "false"), west=sides.get("w", "false"), **NOT_WET)


def chain(t, x, y0, y1, z):
    for y in range(y0, y1 + 1):
        t.put(x, y, z, "minecraft:iron_chain", axis="y", **NOT_WET)


def chandelier(t, x, z, top=HALL_TOP):
    """Chains from the ceiling, a froglight core and four hanging lanterns around it."""
    chain(t, x, top - 1, top, z)
    t.put(x, top - 2, z, PEARL, axis="y")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        t.put(x + dx, top - 2, z + dz, "minecraft:lantern", hanging="false", **NOT_WET)


def table(t, x0, x1, z0, z1, kind):
    """A game table: dark wood body, a half-slab rim of dark wood round green felt, and its gear on top."""
    t.fill(x0, x1, 2, 2, z0, z1, OAK)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            rim = x in (x0, x1) or z in (z0, z1)
            if rim:
                t.put(x, 3, z, "minecraft:dark_oak_slab", type="bottom", **NOT_WET)
            else:
                t.put(x, 3, z, "minecraft:green_carpet")
    cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
    if kind == "cards":
        # Stacks of chips (red, black, white) with a candle of the same colour on top, and a card shoe.
        for (x, z, col) in ((x0 + 1, z0 + 1, "red"), (x0 + 2, z0 + 1, "black"), (x1 - 1, z1 - 1, "white"), (x1 - 2, z1 - 1, "red")):
            t.put(x, 3, z, f"minecraft:{col}_concrete")
            t.put(x, 4, z, f"minecraft:{col}_candle", candles="3" if col == "red" else "2", lit="false", **NOT_WET)
        t.put(cx, 3, cz, "minecraft:white_carpet")
        t.put(cx + 1, 3, cz, "minecraft:white_carpet")
    elif kind == "roulette":
        # The wheel: a ring of red and black round a gold hub with a spindle.
        ring = [(-1, -1), (0, -1), (1, -1), (1, 0), (1, 1), (0, 1), (-1, 1), (-1, 0)]
        for i, (dx, dz) in enumerate(ring):
            t.put(cx + dx, 3, cz + dz, "minecraft:red_carpet" if i % 2 else "minecraft:black_carpet")
        t.put(cx, 3, cz, "minecraft:gold_block")
        t.put(cx, 4, cz, "minecraft:lightning_rod", facing="up", powered="false", **NOT_WET)
        t.put(x1 - 1, 3, z0 + 1, "minecraft:red_concrete")
        t.put(x1 - 1, 4, z0 + 1, "minecraft:red_candle", candles="4", lit="false", **NOT_WET)
        t.put(x1 - 1, 3, z1 - 1, "minecraft:black_concrete")
        t.put(x1 - 1, 4, z1 - 1, "minecraft:black_candle", candles="4", lit="false", **NOT_WET)
    elif kind == "dice":
        t.put(cx - 1, 3, cz, "minecraft:white_concrete")
        t.put(cx + 1, 3, cz, "minecraft:white_concrete")
        t.put(cx - 1, 4, cz, "minecraft:black_carpet")     # the pip on top
        t.put(cx + 1, 4, cz, "minecraft:white_carpet")
        t.put(x0 + 1, 3, z1 - 1, "minecraft:black_concrete")
        t.put(x0 + 1, 4, z1 - 1, "minecraft:black_candle", candles="2", lit="false", **NOT_WET)
    # Stools round the long sides.
    for x in range(x0 + 1, x1, 2):
        for z, face in ((z0 - 1, "south"), (z1 + 1, "north")):
            t.put(x, 2, z, "minecraft:dark_oak_stairs", facing=face, **STAIR)


def slot_row(t, x, wall_dir, zs, skip=()):
    """Decorative slot machines against a side wall: red base, white window, red top, a lever on one side and a
    small bulb on top. wall_dir is the direction they face (into the hall)."""
    for z in zs:
        if z in skip:
            t.fill(x, x, 2, 4, z, z, "minecraft:air")
            continue
        t.put(x, 2, z, "minecraft:red_concrete")
        t.put(x, 3, z, "minecraft:white_stained_glass")
        t.put(x, 4, z, "minecraft:red_concrete")
        t.put(x, 5, z, "minecraft:redstone_lamp", lit="true")
        t.put(x, 3, z + 1, "minecraft:lever", face="wall", facing="south", powered="false")


def floor(t):
    """Light floor crossed by dark strips; red carpet on the routes."""
    for x in range(X0 + 1, X1):
        for z in range(ZF + 1, HALL_Z1 + 1):
            dark = x % 8 == 4 or z % 8 == 1
            t.put(x, 1, z, BLACK_T if dark else (WHITE_T if (x + z) % 2 else SS))
    # Central aisle: door -> bar, with dark borders.
    for z in range(ZF + 1, 29):
        for x in (18, 22):
            t.put(x, 1, z, BLACK_T)
        for x in (19, 20, 21):
            t.put(x, 2, z, "minecraft:red_carpet")
    # Cross aisle.
    for x in range(3, 38):
        if 18 <= x <= 22:
            continue
        t.put(x, 2, 17, "minecraft:red_carpet")
        t.put(x, 2, 18, "minecraft:red_carpet")
    # Suit mosaics just inside the door (spade and heart, black and red).
    spade = ["..#..", ".###.", "#####", "..#..", ".###."]
    heart = [".#.#.", "#####", "#####", ".###.", "..#.."]
    for (ox, pattern, block) in ((12, spade, BLACK_T), (24, heart, REDT)):
        for r, row in enumerate(pattern):
            for c, ch in enumerate(row):
                if ch == "#":
                    t.put(ox + c, 1, 6 + r, block)


def pillar(t, x, z, top):
    for y in range(2, top + 1):
        t.put(x, y, z, LIGHT if y in (5, 8) else (RCHIS if y in (2, top) else RSS), **({"axis": "y"} if y in (5, 8) else {}))


def casino():
    t = Template(W, H, D)

    # ---------------------------------------------------------------- foundation, shell
    t.fill(X0, X1, 0, 0, ZF, ZB, SS)
    t.fill(X0, X1, 1, 1, ZF, ZB, SS)
    # Front plaza with a red border and two lamp posts.
    t.fill(14, 26, 1, 1, 0, ZF - 1, SS)
    for z in range(0, ZF):
        t.put(14, 1, z, REDT)
        t.put(26, 1, z, REDT)
    for x in (13, 27):
        t.put(x, 1, 1, CUT)
        t.put(x, 2, 1, "minecraft:red_sandstone_wall", up="true", north="none", south="none", east="none", west="none", **NOT_WET)
        t.put(x, 3, 1, "minecraft:red_sandstone_wall", up="true", north="none", south="none", east="none", west="none", **NOT_WET)
        t.put(x, 4, 1, "minecraft:lantern", hanging="false", **NOT_WET)
    # Hall walls (to y 12) and the lower service wing (to y 7).
    for y in range(2, 13):
        for x in range(X0, X1 + 1):
            for z in (ZF, HALL_Z1 + 1):
                t.put(x, y, z, SS)
        for z in range(ZF, HALL_Z1 + 2):
            for x in (X0, X1):
                t.put(x, y, z, SS)
    for y in range(2, 8):
        for x in range(X0, X1 + 1):
            t.put(x, y, ZB, SS)
        for z in range(HALL_Z1 + 1, ZB + 1):
            for x in (X0, X1):
                t.put(x, y, z, SS)
    # Bands: red terracotta base, orange terracotta at y 7 and 11 on the hall; pilasters of cut sandstone.
    for x in range(X0, X1 + 1):
        for z in (ZF, ZB):
            t.put(x, 2, z, REDT)
        t.put(x, 7, ZF, ORANGE)
        t.put(x, 11, ZF, ORANGE)
        t.put(x, 6, ZB, ORANGE)
    for z in range(ZF, ZB + 1):
        for x in (X0, X1):
            t.put(x, 2, z, REDT)
            if z <= HALL_Z1 + 1:
                t.put(x, 7, z, ORANGE)
                t.put(x, 11, z, ORANGE)
            else:
                t.put(x, 6, z, ORANGE)
    for z in range(ZF, ZB + 1, 6):
        for x in (X0, X1):
            top = 12 if z <= HALL_Z1 + 1 else 7
            for y in range(3, top + 1):
                if t.get(x, y, z) != "minecraft:orange_terracotta":
                    t.put(x, y, z, CUT)
    # Roofs: hall at y 11-12 inside the walls... the hall ceiling is y 11, its roof y 12 with a striped parapet at 13.
    t.fill(X0 + 1, X1 - 1, 11, 11, ZF + 1, HALL_Z1, SS)
    t.fill(X0 + 1, X1 - 1, 12, 12, ZF + 1, HALL_Z1, CUT)
    for x in range(X0, X1 + 1):
        for z in (ZF, HALL_Z1 + 1):
            t.put(x, 13, z, REDT if x % 4 < 2 else SS)
    for z in range(ZF, HALL_Z1 + 2):
        for x in (X0, X1):
            t.put(x, 13, z, REDT if z % 4 < 2 else SS)
    t.fill(X0 + 1, X1 - 1, 6, 6, HALL_Z1 + 2, ZB - 1, SS)
    t.fill(X0 + 1, X1 - 1, 7, 7, HALL_Z1 + 2, ZB - 1, CUT)

    # ---------------------------------------------------------------- the entrance and its frame
    t.fill(17, 23, 2, 6, ZF, ZF, "minecraft:air")
    t.fill(17, 23, 7, 7, ZF, ZF, RCHIS)
    for x0 in (15, 24):
        for x in (x0, x0 + 1):
            for z in (ZF - 1, ZF):
                pillar(t, x, z, 13)
    # The marquee over the door: bulbs (froglights) alternating with gold; a few bulbs are dead.
    for x in range(17, 24):
        t.put(x, 8, ZF, REDT)
        t.put(x, 9, ZF - 1, "minecraft:gold_block" if x % 2 else LIGHT, **({} if x % 2 else {"axis": "y"}))
        t.put(x, 10, ZF, REDT)
    t.put(18, 9, ZF - 1, "minecraft:red_terracotta")   # a dead bulb
    for x in range(15, 27, 2):
        t.put(x, 14, ZF, CHIS)

    # ---------------------------------------------------------------- main hall
    t.fill(X0 + 1, X1 - 1, 2, HALL_TOP, ZF + 1, HALL_Z1, "minecraft:air")
    floor(t)
    for x in (14, 26):
        for z in (12, 25):
            pillar(t, x, z, HALL_TOP)
    table(t, 4, 10, 7, 10, "cards")        # card table (west, front)
    table(t, 28, 36, 7, 11, "roulette")    # roulette (east, front)
    table(t, 4, 10, 21, 24, "dice")        # dice table (west, back)
    table(t, 28, 34, 21, 24, "cards")      # card table (east, back)
    for (x, z) in ((7, 8), (32, 9), (7, 22), (31, 22)):
        chandelier(t, x, z)
    chandelier(t, 20, 12)
    # Slot machine rows along both walls (gaps where the real ones stand).
    slot_row(t, 2, "east", range(13, 31, 2), skip=(15,))
    slot_row(t, 38, "west", range(13, 31, 2), skip=(21,))

    # ---------------------------------------------------------------- the bar at the back of the hall
    for x in range(8, 33):
        t.put(x, 2, 30, OAK)
        t.put(x, 3, 30, "minecraft:smooth_quartz_slab", type="bottom", **NOT_WET)
    t.put(8, 2, 31, OAK)                     # the counter turns back at both ends
    t.put(32, 2, 31, OAK)
    t.put(8, 3, 31, "minecraft:smooth_quartz_slab", type="bottom", **NOT_WET)
    t.put(32, 3, 31, "minecraft:smooth_quartz_slab", type="bottom", **NOT_WET)
    for x in range(9, 32, 2):
        fence(t, x, 2, 28)
        t.put(x, 3, 28, "minecraft:red_carpet")
    for x in range(9, 32):                   # shelves behind the bar
        t.put(x, 2, 33, "minecraft:barrel", facing="north", open="false") if x % 3 == 0 else t.put(x, 2, 33, OAK)
        t.put(x, 3, 33, "minecraft:dark_oak_slab", type="bottom", **NOT_WET)
        if x % 3 == 1:
            t.put(x, 4, 33, "minecraft:brewing_stand", has_bottle_0="true", has_bottle_1="false", has_bottle_2="true")
        elif x % 3 == 2:
            t.put(x, 4, 33, "minecraft:potted_dead_bush")
    # The lit canopy over the bar.
    for x in range(7, 34):
        for z in (29, 30, 31):
            if x % 4 == 1 and z == 30:
                t.put(x, 7, z, LIGHT, axis="y")
            else:
                t.put(x, 7, z, "minecraft:red_terracotta")
    for x in (7, 33):
        chain(t, x, 8, HALL_TOP, 30)
    for x in range(11, 31, 6):
        chain(t, x, 8, HALL_TOP, 30)

    # ---------------------------------------------------------------- service wing: corridor, storerooms, vault
    # Wall between the hall and the corridor with two staff doors.
    for x in (10, 30):
        t.put(x, 2, HALL_Z1 + 1, "minecraft:dark_oak_door", facing="south", half="lower", **CLOSED_DOOR)
        t.put(x, 3, HALL_Z1 + 1, "minecraft:dark_oak_door", facing="south", half="upper", **CLOSED_DOOR)
        t.put(x, 2, 33, "minecraft:air")
        t.put(x, 3, 33, "minecraft:air")
        t.put(x, 4, 33, "minecraft:air")
    t.fill(X0 + 1, X1 - 1, 2, SERV_TOP, HALL_Z1 + 2, 37, "minecraft:air")      # corridor
    for x in range(X0 + 1, X1):
        for z in range(HALL_Z1 + 2, 38):
            t.put(x, 1, z, BLACK_T if z == 36 else "minecraft:polished_andesite")
    for x in (6, 20, 34):
        t.put(x, SERV_TOP, 36, "minecraft:lantern", hanging="true", **NOT_WET)
    t.fill(X0 + 1, X1 - 1, 2, SERV_TOP, 38, 38, "minecraft:stone_bricks")      # corridor back wall
    # Storerooms (west and east).
    for (xa, xb, door_x) in ((2, 13, 8), (27, 38, 32)):
        t.fill(xa, xb, 2, SERV_TOP, 39, ZB - 1, "minecraft:air")
        t.fill(xa, xb, 1, 1, 39, ZB - 1, "minecraft:spruce_planks")
        t.put(door_x, 2, 38, "minecraft:spruce_door", facing="south", half="lower", **CLOSED_DOOR)
        t.put(door_x, 3, 38, "minecraft:spruce_door", facing="south", half="upper", **CLOSED_DOOR)
        for x in range(xa, xb + 1):
            if x % 2 == 0:
                t.put(x, 2, ZB - 1, "minecraft:barrel", facing="up", open="false")
                t.put(x, 3, ZB - 1, "minecraft:barrel", facing="up", open="false")
        for z in (41, 43):
            t.put(xa, 2, z, "minecraft:chest", nbt=container("chest", "casino_storage"), facing="east", type="single", **NOT_WET)
        t.put(xb, 2, 42, "minecraft:chest", nbt=container("chest", "casino_storage"), facing="west", type="single", **NOT_WET)
        t.put((xa + xb) // 2, SERV_TOP, 43, "minecraft:lantern", hanging="true", **NOT_WET)
        t.put(xa + 2, 2, 40, "minecraft:cartography_table")
    # The vault: gold-lined walls, an iron-bar window onto the corridor, an iron door with buttons, three chests.
    t.fill(15, 25, 1, SERV_TOP + 1, 38, ZB - 1, "minecraft:polished_blackstone_bricks")
    t.fill(16, 24, 2, SERV_TOP - 1, 39, ZB - 2, "minecraft:air")
    t.fill(16, 24, 1, 1, 39, ZB - 2, "minecraft:gold_block")
    for x in range(16, 25):
        t.put(x, SERV_TOP, 39, "minecraft:gold_block")
        t.put(x, SERV_TOP, ZB - 2, "minecraft:gold_block")
    for x in (17, 18, 22, 23):
        t.put(x, 3, 38, "minecraft:iron_bars", north="false", south="false", east=str(x in (17, 22)).lower(), west=str(x in (18, 23)).lower(), **NOT_WET)
    for y in (2, 3):
        t.put(20, y, 38, "minecraft:iron_door", facing="south", half="lower" if y == 2 else "upper", **CLOSED_DOOR)
    t.put(21, 3, 37, "minecraft:stone_button", face="wall", facing="north", powered="false")
    t.put(19, 3, 39, "minecraft:stone_button", face="wall", facing="south", powered="false")
    for x in (17, 20, 23):
        t.put(x, 2, ZB - 2, "minecraft:chest", nbt=container("chest", "casino_vault"), facing="north", type="single", **NOT_WET)
    t.put(16, 2, ZB - 2, "minecraft:gold_block")
    t.put(24, 2, ZB - 2, "minecraft:gold_block")
    t.put(20, SERV_TOP - 1, 43, "minecraft:lantern", hanging="true", **NOT_WET)

    # ---------------------------------------------------------------- spawners and creatures
    t.put(20, 1, 20, "minecraft:spawner", nbt=spawner("living_card", count=2, nearby=4))   # between the tables
    t.put(26, 1, 17, "minecraft:spawner", nbt=spawner("living_dice", count=1, nearby=2))   # cross aisle
    flag = {"FromCasino": Byte(1)}
    for (x, z, suit) in ((12.5, 9.5, "spades"), (25.5, 9.5, "hearts"), (12.5, 22.5, "clubs"), (25.5, 22.5, "diamonds")):
        t.entity("living_card", x, 2.0, z, yaw=0.0, Suit=String(suit), **flag)
    t.entity("living_dice", 14.5, 2.0, 17.5, **flag)
    t.entity("living_dice", 24.5, 2.0, 14.5, **flag)
    t.entity("slot_machine", 2.5, 2.0, 15.5, yaw=-90.0, **flag)
    t.entity("slot_machine", 38.5, 2.0, 21.5, yaw=90.0, **flag)
    t.entity("slot_machine", 13.5, 2.0, 36.5, yaw=180.0, **flag)

    # ---------------------------------------------------------------- drifted sand
    drifts = [(0, 4, 3), (0, 5, 2), (1, 3, 2), (0, 46, 3), (0, 47, 2), (40, 4, 2), (40, 5, 3), (39, 3, 2), (40, 30, 2), (40, 31, 2),
              (40, 32, 1), (0, 20, 1), (0, 21, 2), (0, 22, 1), (40, 47, 3), (40, 46, 2), (12, 3, 1), (28, 3, 2), (29, 3, 1)]
    for (x, z, h) in drifts:
        t.put(x, 1, z, "minecraft:sandstone")
        for y in range(2, 2 + h):
            t.put(x, y, z, "minecraft:sand")
    for (x0, x1, z0, z1) in ((2, 6, 5, 8), (33, 38, 26, 33), (2, 4, 30, 33)):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x + z) % 3:
                    t.put(x, 13 if t.get(x, 13, z) is None else 14, z, "minecraft:sand")
    t.put(3, 2, 6, "minecraft:dead_bush")
    t.put(3, 1, 6, "minecraft:sand")
    t.save("casino")


if __name__ == "__main__":
    casino()
