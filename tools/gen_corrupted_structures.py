#!/usr/bin/env python3
"""Builds the 1.0.0 part 6 Corrupted Sector templates (data/crazyalloy_revival/structure/*.nbt).

Revival designs from the project owner's description (compact, one goal each):
- Fragmented Archive (17 x 11 x 17): a damaged Aero building with a duplicated facade and broken floors. One local
  objective: the Archive Panel at the back wants 3 Record Fragments, one in each data cache (a chest on the ground,
  one on a ledge reached over Fault Platforms with a Fault Stabilizer beside them, one in the cellar guarded by a
  Hungry Archive). Restoring the record shows a log and the direction of the nearest Quarantine Spire, opens the
  vault (Quarantine Barriers) and the direct exit in the back wall. A Duplicator and a Glitch wander inside.
- Quarantine Spire (41 x 58 x 41): a white tower with grey stains and magenta spikes on a tiled plaza.
  * Plaza: three corrupted Restoration Stations (each calls a guard sentinel). Restoring all three with Circuit
    Boards opens the Quarantine Gate's door (north face).
  * Inside: four storeys climbed along the walls, solid steps alternating with Fault Platforms (cycle A on two
    storeys, cycle B on the others), a Fault Stabilizer at the foot of every climb, Quarantine Sentinels on the
    first two floors and a Hungry Archive on the third. Falls are at most 8 blocks, onto the floor below.
  * Prep room (floor y 33): stable, with a chest and the Spire Relay. The relay opens the shortcut (a caged Transit
    Pad pair: down in the prep room, up on the ground floor) and the arena hatch (a clearly marked barrier in the roof
    above the stairs).
  * Arena (roof, y 41): main floor (radius 8, never moves), a ring of arena Fault Platforms (radius 9 to 13, two
    alternating layouts the Administrator switches), solid spokes north and south, a rim and a low glass parapet, a
    catch ring 3 blocks below the platforms with ladders back up, the Administration Console on the north spoke
    11 blocks from the middle (the encounter starts only when it is used), magenta spikes round the rim. A caged exit
    pad on the south spoke and its partner on the plaza open when the Administrator is defeated.
Front = north (z 0) in template space. Run: python3 tools/gen_corrupted_structures.py   (requires nbtlib)
"""
import math
from gen_stage4_structures import Template, container, spawner, NOT_WET

TILE = "corrupted_tile"
INLAY = "corrupted_inlay"
GRID = "fault_grid"
NULL = "null_block"
GLASS = "corrupted_glass"
QUARTZ = "minecraft:smooth_quartz"
BARRIER = "quarantine_barrier"
LAMP = "minecraft:sea_lantern"


def clear(t, x0, x1, y0, y1, z0, z1, keep=None):
    """Air in every unset position of the box, so terrain and trees inside the structure are cleared."""
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if (x, y, z) not in t.blocks and (keep is None or keep(x, y, z)):
                    t.put(x, y, z, "minecraft:air")


def chest(t, x, y, z, loot, facing="north"):
    t.put(x, y, z, "minecraft:chest", nbt=container("chest", loot), facing=facing, type="single", **NOT_WET)


def platform(t, x, y, z, mode):
    state = "off" if mode in ("arena_b",) else "solid"
    t.put(x, y, z, "fault_platform", mode=mode, state=state)


def barrier(t, x, y, z):
    t.put(x, y, z, BARRIER, open="false")


def machine(t, x, y, z, name, facing, **props):
    t.put(x, y, z, name, facing=facing, **props)


# =============================================================================================== Fragmented Archive
def fragmented_archive():
    W, H, D = 17, 11, 17
    t = Template(W, H, D)
    # Cellar (y 0..2) and ground floor (y 3).
    for x in range(W):
        for z in range(D):
            t.put(x, 0, z, TILE)
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            t.put(x, 3, z, INLAY if (x + z) % 7 == 0 else TILE, **({"hue": "1"} if (x + z) % 7 == 0 else {}))
    for y in range(1, 3):
        for x in range(W):
            for z in (0, D - 1):
                t.put(x, y, z, TILE)
        for z in range(D):
            for x in (0, W - 1):
                t.put(x, y, z, TILE)
    # Walls (y 4..8): grey tiles, a band of corrupted glass, broken in places; the north facade is duplicated:
    # the same window pattern repeated twice, one copy slightly offset.
    for y in range(4, 9):
        for i in range(W):
            for (x, z) in ((i, 0), (i, D - 1), (0, i), (W - 1, i)):
                broken = y >= 7 and (x * 3 + z * 5 + y) % 4 == 0
                if broken:
                    continue
                window = y in (5, 6) and (i % 4 in (1, 2)) and 0 < i < W - 1
                t.put(x, y, z, GLASS if window else TILE)
    for i in range(2, 15, 4):
        t.put(i, 6, 1, GLASS); t.put(i + 1, 7, 1, GLASS)          # the duplicated facade, one block in and offset
        t.put(i, 4, 1, TILE); t.put(i + 1, 5, 1, TILE)
    # Entrance (north, middle).
    for y in (4, 5, 6):
        for x in (7, 8, 9):
            t.put(x, y, 0, "minecraft:air")
            t.put(x, y, 1, "minecraft:air")
    # Interrupted roof: half of it, with holes.
    for x in range(W):
        for z in range(D // 2, D):
            if (x * 7 + z * 3) % 5:
                t.put(x, 9, z, TILE)
    # Ground floor: a hole down to the cellar with a ladder, lamps, null patches.
    for (x, z) in ((3, 12), (4, 12)):
        t.put(x, 3, z, "minecraft:air")
    for y in range(1, 4):
        t.put(3, y, 14, TILE)
        t.put(3, y, 13, "minecraft:ladder", facing="north", **NOT_WET)
    for (x, z) in ((5, 5), (11, 5), (5, 11), (11, 11)):
        t.put(x, 8, z, LAMP)
        t.put(x, 9, z, TILE)
    for (x, z) in ((7, 6), (12, 9), (4, 8)):
        t.put(x, 3, z, NULL)
    # Cache 1: on the ground floor, behind a broken shelf.
    chest(t, 13, 4, 3, "fragmented_archive_cache", facing="west")
    t.put(13, 4, 4, GLASS); t.put(13, 5, 4, GLASS)
    # Cache 2: on a ledge at y 7 along the east wall, reached over Fault Platforms (with a stabilizer by them).
    for z in range(9, 15):
        t.put(15, 6, z, TILE)
    chest(t, 15, 7, 13, "fragmented_archive_cache", facing="west")
    t.put(12, 4, 9, TILE)
    platform(t, 13, 5, 9, "cycle_a")
    t.put(14, 6, 9, TILE)
    machine(t, 11, 4, 8, "fault_stabilizer", "north", active="false")
    # Cache 3: in the cellar, guarded by a Hungry Archive.
    chest(t, 13, 1, 13, "fragmented_archive_cache", facing="west")
    for (x, z) in ((2, 2), (14, 2), (2, 14)):
        t.put(x, 1, z, LAMP)
    t.entity("hungry_archive", 9.5, 1.0, 9.5)
    # The Archive Panel at the back wall, facing north (into the room), and the vault + exit behind barriers.
    machine(t, 8, 4, 13, "archive_panel", "north", fragments="0")
    for x in (7, 9):
        t.put(x, 4, 13, TILE); t.put(x, 5, 13, TILE)
    t.put(8, 5, 13, GLASS)
    t.fill(6, 10, 6, 6, 13, 13, TILE)
    t.fill(5, 11, 4, 6, 14, 14, TILE); t.fill(5, 11, 4, 6, 15, 15, TILE)
    t.fill(5, 11, 7, 7, 13, 16, TILE)
    # Vault: a small room behind the panel's wall, closed by barriers on both sides of the panel.
    for x in range(6, 11):
        for y in range(4, 7):
            t.put(x, y, 14, "minecraft:air")
            t.put(x, y, 15, "minecraft:air")
    for x in (6, 10):
        for y in (4, 5):
            barrier(t, x, y, 13)
    chest(t, 8, 4, 15, "fragmented_archive_vault", facing="north")
    # Direct exit: barriers in the back wall next to the vault.
    for x in (6, 7):
        for y in (4, 5):
            barrier(t, x, y, D - 1)
    t.entity("duplicator", 6.5, 5.0, 8.5)
    t.entity("glitch", 10.5, 4.0, 6.5)
    clear(t, 0, W - 1, 1, H - 1, 0, D - 1)
    t.save("fragmented_archive")


# =============================================================================================== Quarantine Spire
W = D = 41
H = 58
CX = CZ = 20
FLOORS = [0, 8, 16, 24]
PREP = 33
ROOF = 41
SHAFT = (24, 20)              # shortcut column (x, z)
EXIT = (20, 31)               # defeat exit column (x, z)


def spire():
    t = Template(W, H, D)
    # --- Plaza ---------------------------------------------------------------------------------------------------------
    for x in range(W):
        for z in range(D):
            r = math.hypot(x - CX, z - CZ)
            if r <= 20.5:
                stripe = (x - CX) % 6 == 0 or (z - CZ) % 6 == 0
                t.put(x, 0, z, GRID if stripe and r > 9 else TILE)
    # Restoration stations (each on a pedestal under a small glass canopy).
    for (x, z, facing) in ((6, 6, "south"), (34, 6, "south"), (20, 36, "north")):
        t.fill(x - 1, x + 1, 0, 0, z - 1, z + 1, INLAY, hue="2")
        machine(t, x, 1, z, "restoration_station", facing, restored="false", guarded="false")
        for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
            t.put(x + dx, 1, z + dz, QUARTZ); t.put(x + dx, 2, z + dz, QUARTZ)
        t.fill(x - 1, x + 1, 3, 3, z - 1, z + 1, GLASS)
    # --- Tower shell (x, z 14..26), walls up to the roof ---------------------------------------------------------------
    for y in range(1, ROOF):
        for i in range(14, 27):
            for (x, z) in ((i, 14), (i, 26), (14, i), (26, i)):
                band = y % 8 == 4
                stain = (x * 3 + y * 5 + z) % 13 == 0
                corner = x in (14, 26) and z in (14, 26)
                window = y % 8 in (5, 6) and i in (17, 20, 23) and not corner
                t.put(x, y, z, GLASS if window else NULL if band and not corner else TILE if stain else QUARTZ)
    # Floors.
    for f in FLOORS + [PREP, ROOF]:
        for x in range(15, 26):
            for z in range(15, 26):
                t.put(x, f, z, TILE if f != 0 else INLAY if (x + z) % 5 == 0 else TILE, **({"hue": "0"} if f == 0 and (x + z) % 5 == 0 else {}))
    # Lamps on every storey.
    for f in FLOORS + [PREP]:
        top = (f + 7) if f != PREP else PREP + 7
        for (x, z) in ((16, 24), (24, 16), (16, 16)):
            t.put(x, top, z, LAMP)
    # Gate and door (north face).
    for x in (19, 20, 21):
        for y in range(1, 5):
            barrier(t, x, y, 14)
    t.fill(18, 22, 5, 5, 14, 14, INLAY, hue="2")
    for y in range(1, 5):
        t.put(18, y, 14, INLAY, hue="2"); t.put(22, y, 14, INLAY, hue="2")
    machine(t, 17, 1, 13, "quarantine_gate", "north", restored="0", open="false")
    # --- Climbs: 7 steps per storey (8 to the prep room), solid and Fault Platforms alternating ------------------------
    climbs = [(0, 15, 1, 16, "cycle_a"), (8, 25, -1, 24, "cycle_b"), (16, 15, 1, 16, "cycle_a"), (24, 25, -1, 16, "cycle_b")]
    for n, (f, z, step, x0, mode) in enumerate(climbs):
        rise = (PREP - f) if n == 3 else 8
        if n == 3:
            x0, step = 24, -1
        xs = []
        for i in range(1, rise):
            x = x0 + step * (i - 1)
            y = f + i
            xs.append(x)
            if i % 2 == 0:
                platform(t, x, y, z, mode)
            else:
                t.put(x, y, z, TILE)
        # Headroom: holes in the floor above over the last two steps, and the landing next to the top step.
        top_floor = f + rise
        for x in xs[-2:]:
            t.put(x, top_floor, z, "minecraft:air")
        # Stabilizer at the foot of the climb, on the floor next to the first step.
        sx = x0 - step
        machine(t, sx, f + 1, z, "fault_stabilizer", "south" if z == 15 else "north", active="false")
    # --- Shortcut shaft: down pad in the prep room floor, up pad caged on the ground floor -----------------------------
    sx, sz = SHAFT
    for f in FLOORS[1:]:
        t.put(sx, f, sz, "minecraft:air")
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if (dx, dz) != (0, 0) and t.get(sx + dx, f + 1, sz + dz) is None:
                    t.put(sx + dx, f + 1, sz + dz, GLASS)
    t.put(sx, PREP, sz, "transit_pad", mode="down")
    t.put(sx, 1, sz, "transit_pad", mode="up")
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            for y in (1, 2, 3):
                if (dx, dz) != (0, 0) and sx + dx < 26:
                    barrier(t, sx + dx, y, sz + dz)
            barrier(t, sx + dx, 4, sz + dz) if sx + dx < 26 else None
    # --- Guards ----------------------------------------------------------------------------------------------------------
    t.entity("quarantine_sentinel", 20.5, 9.0, 20.5, yaw=180.0)
    t.entity("quarantine_sentinel", 18.5, 17.0, 21.5)
    t.entity("hungry_archive", 19.5, 25.5, 20.5)
    chest(t, 16, 1, 24, "quarantine_spire", facing="east")
    # --- Prep room ---------------------------------------------------------------------------------------------------------
    chest(t, 16, PREP + 1, 24, "quarantine_spire", facing="east")
    machine(t, 22, PREP + 1, 21, "spire_relay", "west", used="false")
    # Stairs to the roof along z 17..18: steps x 16..22 at y 34..40, hatch in the roof over the last three.
    for i in range(1, 8):
        for z in (17, 18):
            t.put(15 + i, PREP + i, z, TILE)
    for x in (20, 21, 22):
        for z in (17, 18):
            barrier(t, x, ROOF, z)                   # the arena door: a marked hatch
    for x in range(19, 24):
        for z in (16, 19):
            t.put(x, ROOF, z, INLAY, hue="2")
    for z in range(16, 20):
        t.put(19, ROOF, z, INLAY, hue="2"); t.put(23, ROOF, z, INLAY, hue="2")
    # --- Arena ---------------------------------------------------------------------------------------------------------------
    spokes = lambda x, z: (abs(x - CX) <= 1 and (z < CZ or z > CZ))
    for x in range(W):
        for z in range(D):
            r = math.hypot(x - CX, z - CZ)
            if 14 <= x <= 26 and 14 <= z <= 26 and r < 8.5:
                continue                              # the roof (already laid) is the middle of the main floor
            if r < 8.5:
                t.put(x, ROOF, z, TILE)
            elif r < 13.5:
                if spokes(x, z):
                    t.put(x, ROOF, z, INLAY, hue="0")
                else:
                    sector = int((math.atan2(z - CZ, x - CX) + math.pi) / (math.pi / 4)) % 8
                    platform(t, x, ROOF, z, "arena_a" if sector % 2 == 0 else "arena_b")
                t.put(x, ROOF - 3, z, TILE)          # catch ring
            elif r < 15.5:
                t.put(x, ROOF, z, TILE)
                t.put(x, ROOF - 3, z, TILE)
                if r >= 14.5:
                    t.put(x, ROOF + 1, z, GLASS)     # parapet
    # Ladders from the catch ring back up (east, west, south of the ring, just inside the rim).
    for (x, z, facing, wx, wz) in ((33, 21, "west", 34, 21), (7, 21, "east", 6, 21), (23, 33, "north", 23, 34)):
        for y in range(ROOF - 2, ROOF + 1):
            t.put(wx, y, wz, TILE)
            t.put(x, y, z, "minecraft:ladder", facing=facing, **NOT_WET)
    # Supports under the catch ring.
    for a in range(8):
        ang = a * math.pi / 4 + math.pi / 8
        x, z = round(CX + math.cos(ang) * 12), round(CZ + math.sin(ang) * 12)
        for y in range(ROOF - 10, ROOF - 3):
            t.put(x, y, z, QUARTZ)
        for k in range(1, 4):
            xx, zz = round(CX + math.cos(ang) * (12 - k)), round(CZ + math.sin(ang) * (12 - k))
            if not (14 <= xx <= 26 and 14 <= zz <= 26):
                t.put(xx, ROOF - 10 - k, zz, NULL)
    # Console: north spoke, 11 blocks from the middle, facing north (the middle behind it).
    machine(t, CX, ROOF + 1, CZ - 11, "admin_console", "north", status="ready")
    # Defeat exit: caged down pad on the south spoke over an open drop, caged up pad on the plaza.
    ex, ez = EXIT
    t.put(ex, ROOF, ez, "transit_pad", mode="down")
    t.put(ex, ROOF - 3, ez, "minecraft:air")
    t.put(ex, 1, ez, "transit_pad", mode="up")
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            for y in (ROOF + 1, ROOF + 2):
                if (dx, dz) != (0, 0):
                    barrier(t, ex + dx, y, ez + dz)
            barrier(t, ex + dx, ROOF + 3, ez + dz)
            for y in (1, 2, 3):
                if (dx, dz) != (0, 0):
                    barrier(t, ex + dx, y, ez + dz)
            barrier(t, ex + dx, 4, ez + dz)
    # Spikes and a broken ring above the rim: the spire's silhouette.
    for a in range(8):
        ang = a * math.pi / 4
        x, z = round(CX + math.cos(ang) * 16.5), round(CZ + math.sin(ang) * 16.5)
        x, z = max(0, min(W - 1, x)), max(0, min(D - 1, z))
        tall = 10 if a % 2 == 0 else 6
        for y in range(ROOF - 4, ROOF + tall):
            t.put(x, y, z, NULL if y < ROOF + tall - 2 else GRID)
    for a in range(48):
        if a % 6 in (4, 5):
            continue                                  # interrupted
        ang = a * math.pi / 24
        x, z = round(CX + math.cos(ang) * 18), round(CZ + math.sin(ang) * 18)
        if 0 <= x < W and 0 <= z < D:
            t.put(x, ROOF + 8, z, GRID)
    # Clear the terrain: the plaza up to 7 blocks, the whole tower inside, and the space over the arena.
    clear(t, 0, W - 1, 1, 7, 0, D - 1, keep=lambda x, y, z: math.hypot(x - CX, z - CZ) <= 20.5)
    clear(t, 15, 25, 1, ROOF - 1, 15, 25)
    clear(t, 0, W - 1, ROOF - 2, ROOF + 6, 0, D - 1, keep=lambda x, y, z: math.hypot(x - CX, z - CZ) <= 15.5)
    t.save("quarantine_spire")


if __name__ == "__main__":
    fragmented_archive()
    spire()
