#!/usr/bin/env python3
"""Writes the item definitions (assets/<ns>/items) which 1.21.1 did not have, for every item model of MineColonies and Structurize.
usage: gen_item_definitions.py   (run ./gradlew processResources first)"""
import json, pathlib, struct, zlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
# models without item: remains of old versions and models only used by other models
SKIP = {'buildtoolplusplus', 'blockgrave', 'blockgravedecayed', 'blockhutcartographer', 'blockhutdeclarations', 'blocknamedgrave', 'blockrackempty', 'blockrackemptydouble', 'composteddirt', 'digsite', 'farmland_moist', 'largequarry', 'mercegg',
        'minecolonies:caliper', 'minecolonies:sceptergold', 'minecolonies:sceptersteel',
        'blockbarreldeco_onside', 'blockbarreldeco_standing', 'blocktimberframe', 'multiblock', 'spear_in_hand', 'spear_throwing', 'spear_flat', 'build_goggles_disabled', 'spawn_egg'}
COLORS = {'black': 0x000000, 'green': 0x008000, 'yellow': 0xFFFF00, 'white': 0xFFFFFF, 'orange': 0xFFA500, 'red': 0xFF0000, 'blue': 0x0000FF}
EGGS = {'barbarianegg': 'orange black', 'barbarcheregg': 'orange green', 'barbchiefegg': 'orange yellow',
        'pirateegg': 'red white', 'piratearcheregg': 'red green', 'piratecaptainegg': 'red yellow',
        'mummyegg': 'yellow white', 'mummyarcheregg': 'yellow green', 'pharaoegg': 'yellow yellow',
        'shieldmaidenegg': 'black white', 'norsemenarcheregg': 'black green', 'norsemenchiefegg': 'black yellow',
        'amazonegg': 'green white', 'amazonspearmanegg': 'green green', 'amazonchiefegg': 'green yellow',
        'drownedpirateegg': 'blue white', 'drownedpiratearcheregg': 'blue green', 'drownedpiratecaptainegg': 'blue yellow'}


def model(location, **more):
    return {'type': 'minecraft:model', 'model': location, **more}


def special(base, kind, **more):
    return {'type': 'minecraft:special', 'base': base, 'model': {'type': kind, **more}}


# entity models are upside down compared to item models
FLIPPED = {'left_rotation': [0, 0, 0, 1], 'right_rotation': [0, 0, 0, 1], 'scale': [1, -1, -1], 'translation': [0, 0, 0]}

SPECIAL = {
    'minecolonies:spear': {
        'type': 'minecraft:select', 'property': 'minecraft:display_context',
        'cases': [{'when': ['gui', 'ground', 'on_shelf'], 'model': model('minecolonies:item/spear_flat')}],
        'fallback': {
            'type': 'minecraft:condition', 'property': 'minecraft:using_item', 'transformation': FLIPPED,
            'on_true': special('minecolonies:item/spear_throwing', 'minecolonies:spear'),
            'on_false': special('minecolonies:item/spear_in_hand', 'minecolonies:spear')}},
    'minecolonies:build_goggles': {
        'type': 'minecraft:condition', 'property': 'minecolonies:goggles_disabled',
        'on_true': model('minecolonies:item/build_goggles_disabled'), 'on_false': model('minecolonies:item/build_goggles')},
    'minecolonies:colony_banner': {
        **special('minecolonies:item/colony_banner', 'minecraft:banner', color='white'),
        'transformation': {'left_rotation': [0, 0, 0, 1], 'right_rotation': [0, 0, 0, 1], 'scale': [2 / 3, -2 / 3, -2 / 3], 'translation': [0.5, 0, 0.5]}},
    'structurize:blocktagsubstitution': {
        'type': 'minecraft:composite',
        'models': [model('structurize:item/blocktagsubstitution'), special('structurize:item/blocktagsubstitution', 'structurize:captured_block')]},
    **{f'minecolonies:{egg}': model('minecolonies:item/spawn_egg', tints=[{'type': 'minecraft:constant', 'value': COLORS[c] - (1 << 24)} for c in colors.split()])
       for egg, colors in EGGS.items()},
}


def png(file, rows):
    """8 bit grayscale + alpha"""
    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in rows)
    chunk = lambda kind, data: struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', len(rows[0]), len(rows), 8, 4, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


def egg_textures(folder):
    widths = [0, 2, 3, 4, 4, 5, 5, 6, 6, 6, 6, 6, 5, 4, 2, 0]
    spots = {(6, 4), (7, 4), (6, 5), (10, 6), (10, 7), (4, 8), (5, 8), (4, 9), (5, 9), (8, 9), (9, 10), (8, 10), (11, 10), (6, 12), (7, 12), (9, 2)}
    base, overlay = [], []
    for y in range(16):
        base.append([]), overlay.append([])
        for x in range(16):
            distance = abs(x - 7.5) - widths[y]
            inside = widths[y] and distance < 0
            shade = 110 if distance > -1 or not (widths[y - 1] and widths[(y + 1) % 16]) else 255 - max(0, x + y - 12) * 7
            base[y].append((shade, 255) if inside else (0, 0))
            overlay[y].append((shade, 255) if inside and (x, y) in spots else (0, 0))
    png(folder / 'spawn_egg.png', base)
    png(folder / 'spawn_egg_overlay.png', overlay)


def write(file, content):
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(content, indent=2) + '\n')


own = ROOT / 'minecolonies/src/main/resources/assets/minecolonies'
write(own / 'models/item/spear_flat.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'minecolonies:item/spear'}})
write(own / 'models/item/spawn_egg.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'minecolonies:item/spawn_egg', 'layer1': 'minecolonies:item/spawn_egg_overlay'}})
egg_textures(own / 'textures/item')
for ns in ('minecolonies', 'structurize'):
    for file in sorted((ROOT / ns / f'build/resources/main/assets/{ns}/models/item').glob('*.json')):
        if file.stem not in SKIP and f'{ns}:{file.stem}' not in SKIP:
            write(ROOT / ns / f'src/main/resources/assets/{ns}/items/{file.name}', {'model': SPECIAL.get(f'{ns}:{file.stem}', model(f'{ns}:item/{file.stem}'))})
