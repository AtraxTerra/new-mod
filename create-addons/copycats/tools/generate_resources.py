#!/usr/bin/env python3
"""Writes the JSON files of the mod (models, recipes, loot, tags, physics, texts) into src/main/resources.

    python3 tools/generate_resources.py [folder of the models of Create: Connected]

The item models of the block, slab, beam, vertical step, stairs, fence, fence gate, wall, board, box and catwalk are the ones of
Create: Connected by Lysine (AGPL-3.0, assets/create_connected/models/block/copycat_base). They are only copied again when their folder is given.
"""
import itertools
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources'
ASSETS, DATA = ROOT / 'assets/copycats', ROOT / 'data'
BASE = 'create:block/copycat_base'


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')


# name: (blocks for one zinc ingot, English, French)
BLOCKS = {
    'block': (1, 'Copycat Block', 'Bloc de copie'),
    'slab': (2, 'Copycat Slab', 'Dalle de copie'),
    'stairs': (1, 'Copycat Stairs', 'Escalier de copie'),
    'vertical_stairs': (1, 'Copycat Vertical Stairs', 'Escalier vertical de copie'),
    'slope': (2, 'Copycat Slope', 'Pente de copie'),
    'vertical_slope': (2, 'Copycat Vertical Slope', 'Pente verticale de copie'),
    'slope_layer': (8, 'Copycat Slope Layer', 'Couche en pente de copie'),
    'beam': (4, 'Copycat Beam', 'Poutre de copie'),
    'vertical_step': (4, 'Copycat Vertical Step', 'Marche verticale de copie'),
    'slice': (8, 'Copycat Slice', 'Tranche de copie'),
    'vertical_slice': (8, 'Copycat Vertical Slice', 'Tranche verticale de copie'),
    'corner_slice': (8, 'Copycat Corner Slice', "Tranche d'angle de copie"),
    'byte': (8, 'Copycat Byte', 'Octet de copie'),
    'byte_panel': (16, 'Copycat Byte Panel', "Panneau d'octets de copie"),
    'half_panel': (8, 'Copycat Half Panel', 'Demi-panneau de copie'),
    'board': (8, 'Copycat Board', 'Planche de copie'),
    'layer': (8, 'Copycat Layer', 'Couche de copie'),
    'half_layer': (16, 'Copycat Half Layer', 'Demi-couche de copie'),
    'stacked_half_layer': (16, 'Copycat Stacked Half Layer', 'Demi-couche empilée de copie'),
    'vertical_half_layer': (16, 'Copycat Vertical Half Layer', 'Demi-couche verticale de copie'),
    'fence': (1, 'Copycat Fence', 'Barrière de copie'),
    'fence_gate': (1, 'Copycat Fence Gate', 'Portillon de copie'),
    'wall': (1, 'Copycat Wall', 'Muret de copie'),
    'trapdoor': (4, 'Copycat Trapdoor', 'Trappe de copie'),
}
# made of boards: (pattern, English, French)
STRUCTURES = {
    'box': (['## ', '# #', ' ##'], 'Copycat Box', 'Boîte de copie'),
    'catwalk': (['# #', ' # '], 'Copycat Catwalk', 'Passerelle de copie'),
}

# ---------------------------------------------------------------- item models


def framed(low, high):
    """Cuts a box out of the corners of the block, like the class Pieces: pairs of (corner in the block, corner in the item)"""
    pieces = [([], [])]

    for axis in range(3):
        size = high[axis] - low[axis]
        half = size // 2
        cuts = [(0, 16, low[axis])] if size == 16 else [(0, half, low[axis]), (16 - size + half, 16, low[axis] + half)]
        pieces = [(source + [(start, end)], target + [(at, at + end - start)]) for source, target in pieces for start, end, at in cuts if end > start]

    return pieces


def uv(side, source):
    """The part of the texture which is on a side of the block, as the game does it"""
    (x0, x1), (y0, y1), (z0, z1) = source
    return {
        'down': [x0, 16 - z1, x1, 16 - z0], 'up': [x0, z0, x1, z1],
        'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0],
        'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0],
    }[side]


SIDES = {'west': (0, 0), 'east': (0, 16), 'down': (1, 0), 'up': (1, 16), 'north': (2, 0), 'south': (2, 16)}


def element(source, target):
    # only the sides of the block have a texture, and nothing is seen of the others
    faces = {side: {'uv': uv(side, source), 'texture': '#0'} for side, (axis, border) in SIDES.items() if source[axis][border // 16] == border}
    return {'from': [t[0] for t in target], 'to': [t[1] for t in target], 'faces': faces}


def item_model(elements):
    return {'parent': 'minecraft:block/block', 'textures': {'0': BASE, 'particle': BASE}, 'elements': elements}


def box(low, high):
    return item_model([element(source, target) for source, target in framed(low, high)])


def turned_stairs():
    """The pieces of straight stairs (see the class Pieces), lying on their side with the gap in the north east"""
    pieces = [  # source and target: x, y, z
        ([(0, 16), (0, 4), (0, 8)], [(0, 16), (0, 4), (0, 8)]),
        ([(0, 16), (12, 16), (0, 8)], [(0, 16), (4, 8), (0, 8)]),
        ([(0, 16), (0, 8), (8, 16)], [(0, 16), (0, 8), (8, 16)]),
        ([(0, 16), (8, 16), (0, 4)], [(0, 16), (8, 16), (8, 12)]),
        ([(0, 16), (8, 16), (12, 16)], [(0, 16), (8, 16), (12, 16)]),
    ]

    def turn(corners):
        # the bottom goes to the south, the south to the west
        x, y, z = corners
        flip = lambda pair: (16 - pair[1], 16 - pair[0])
        return [flip(z), x, flip(y)]

    return item_model([element(turn(source), turn(target)) for source, target in pieces])


ITEM_BOXES = {
    'slice': ((0, 0, 0), (16, 6, 6)),
    'vertical_slice': ((10, 0, 0), (16, 16, 6)),
    'corner_slice': ((10, 0, 0), (16, 6, 6)),
    'byte': ((4, 4, 4), (12, 12, 12)),
    'byte_panel': ((4, 4, 6), (12, 12, 9)),
    'half_panel': ((0, 4, 6), (16, 12, 9)),
    'layer': ((0, 0, 0), (16, 2, 16)),
    'half_layer': ((0, 0, 4), (16, 2, 12)),
    'stacked_half_layer': ((0, 4, 7), (16, 12, 9)),
    'vertical_half_layer': ((4, 0, 7), (12, 16, 9)),
    'trapdoor': ((0, 0, 0), (16, 3, 16)),
}
FROM_CONNECTED = ['block', 'slab', 'beam', 'vertical_step', 'stairs', 'fence', 'fence_gate', 'wall', 'board', 'box', 'catwalk']


def wedge(low, high, upright):
    """A block which is cut from the height low in the north to high in the south, as an OBJ model"""
    # corners by name: bottom and top, north and south, west and east
    points = {(x, y, z): (x, y and (high if z else low), z) for x in (0, 1) for y in (0, 1) for z in (0, 1)}
    faces = [  # seen from outside, against the clock
        ('down', [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
        ('up', [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)]),
        ('north', [(1, 0, 0), (0, 0, 0), (0, 1, 0), (1, 1, 0)]),
        ('south', [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        ('west', [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
        ('east', [(1, 0, 1), (1, 0, 0), (1, 1, 0), (1, 1, 1)]),
    ]
    lines = ['# made by tools/generate_resources.py', 'mtllib slope.mtl', 'usemtl base']
    count = 0

    for side, corners in faces:
        solid = []

        for corner in corners:
            point = points[corner]
            if point not in [p for p, _ in solid]:
                solid.append((point, corner))

        if len(solid) < 3:
            continue

        for (x, y, z), _ in solid:
            # the place in the texture, as uv() does it. The slanted side has the one of the flat side above it
            u, v = {'down': (x, 1 - z), 'up': (x, z), 'north': (1 - x, 1 - y), 'south': (x, 1 - y), 'west': (z, 1 - y), 'east': (1 - z, 1 - y)}[side]

            if upright:
                # lying on its side: the bottom goes to the west and the north to the north, the slanted side is seen from the north east
                px, py, pz = y, 1 - x, z
            else:
                px, py, pz = x, y, z

            lines += [f'v {px:g} {py:g} {pz:g}', f'vt {u:g} {1 - v:g}']

        lines.append('f ' + ' '.join(f'{count + i + 1}/{count + i + 1}' for i in range(len(solid))))
        count += len(solid)

    return '\n'.join(lines) + '\n'


def models():
    for name in BLOCKS:
        # the real model is made in the game from the material. This one is for the particles, before the material is known
        write(ASSETS / f'blockstates/copycat_{name}.json', {'variants': {'': {'model': 'create:block/copycat_base/block'}}})

    for name in [*BLOCKS, *STRUCTURES]:
        write(ASSETS / f'items/copycat_{name}.json', {'model': {'type': 'minecraft:model', 'model': f'copycats:item/copycat_{name}'}})

    folder = ASSETS / 'models/item'

    for name, corners in ITEM_BOXES.items():
        write(folder / f'copycat_{name}.json', box(*corners))

    write(folder / 'copycat_vertical_stairs.json', turned_stairs())

    for name, low, high, upright in [('slope', 0, 1, False), ('slope_layer', 0, 0.5, False), ('vertical_slope', 0, 1, True)]:
        write(folder / f'copycat_{name}.json', {
            'parent': 'minecraft:block/block', 'loader': 'neoforge:obj', 'model': f'copycats:models/item/{name}.obj', 'flip_v': True,
            'automatic_culling': False, 'emissive_ambient': False, 'textures': {'0': BASE, 'particle': BASE}})
        (folder / f'{name}.obj').write_text(wedge(low, high, upright))

    (folder / 'slope.mtl').write_text('newmtl base\nmap_Kd #0\n')

    if len(sys.argv) > 1:
        for name in FROM_CONNECTED:
            model = json.loads((pathlib.Path(sys.argv[1]) / f'{name}.json').read_text())
            model['credit'] = 'From Create: Connected by Lysine (AGPL-3.0)'
            write(folder / f'copycat_{name}.json', model)


# ---------------------------------------------------------------- recipes, loot and tags


def data():
    for name, (count, _, _) in BLOCKS.items():
        write(DATA / f'copycats/recipe/stonecutting/copycat_{name}.json', {
            'type': 'minecraft:stonecutting', 'ingredient': '#c:ingots/zinc', 'result': {'id': f'copycats:copycat_{name}', 'count': count}})
        write(DATA / f'copycats/loot_table/blocks/copycat_{name}.json', {
            'type': 'minecraft:block',
            'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'copycats:copycat_{name}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
            'random_sequence': f'copycats:blocks/copycat_{name}'})

    for name, (pattern, _, _) in STRUCTURES.items():
        write(DATA / f'copycats/recipe/crafting/copycat_{name}.json', {
            'type': 'minecraft:crafting_shaped', 'category': 'building', 'key': {'#': 'copycats:copycat_board'}, 'pattern': pattern,
            'result': {'id': f'copycats:copycat_{name}', 'count': 1}})

    every = [f'copycats:copycat_{name}' for name in BLOCKS]

    for tool in ('axe', 'pickaxe'):
        write(DATA / f'minecraft/tags/block/mineable/{tool}.json', {'values': every})

    for tag, name in {'slabs': 'slab', 'stairs': 'stairs', 'fences': 'fence', 'fence_gates': 'fence_gate', 'walls': 'wall', 'trapdoors': 'trapdoor'}.items():
        for kind in ('block', 'item'):
            write(DATA / f'minecraft/tags/{kind}/{tag}.json', {'values': [f'copycats:copycat_{name}']})

    for tag, name in {'fences': 'fence', 'fence_gates': 'fence_gate'}.items():
        for kind in ('block', 'item'):
            write(DATA / f'c/tags/{kind}/{tag}.json', {'values': [f'copycats:copycat_{name}']})


# ---------------------------------------------------------------- physics of Sable


def number(value):
    return round(value, 4)


def physics(name, volume, overrides=()):
    """@param overrides pairs of (conditions, volume)"""
    def properties(part):
        return {'sable:mass': number(max(part, 0.05)), 'sable:volume': number(part)}

    write(DATA / f'copycats/physics_block_properties/copycat_{name}.json', {
        # after the ones which are given to all slabs, stairs and fences
        'priority': 1002, 'selector': f'copycats:copycat_{name}', 'properties': properties(volume),
        **({'overrides': {conditions: properties(part) for conditions, part in overrides}} if overrides else {})})


def counted(names, each):
    """All the ways to have some parts, with the volume of all of them. The one with a single part is the usual one"""
    for flags in itertools.product((False, True), repeat=len(names)):
        if sum(flags) != 1:
            yield ','.join(f'{name}={str(flag).lower()}' for name, flag in zip(names, flags)), sum(flags) * each


def weights():
    physics('block', 1)
    physics('slab', 0.5, [('type=double', 1)])
    physics('stairs', 0.75, [(f'shape={kind}_{side}', part) for kind, part in (('inner', 0.875), ('outer', 0.625)) for side in ('left', 'right')])
    physics('vertical_stairs', 0.75, [(f'vertical_stair_shape={kind}_{side}', part) for kind, part in (('inner', 0.875), ('outer', 0.625)) for side in ('top', 'bottom')])
    physics('slope', 0.5)
    physics('vertical_slope', 0.5)
    physics('beam', 0.25)
    physics('vertical_step', 0.25)
    physics('half_panel', 3 / 32)
    physics('trapdoor', 3 / 16)
    physics('fence', 0.15)
    physics('fence_gate', 0.12)
    physics('wall', 0.35)

    for name, power in {'slope_layer': 1, 'layer': 1, 'slice': 2, 'vertical_slice': 2, 'corner_slice': 3}.items():
        physics(name, 1 / 8 ** power, [(f'layers={n}', (n / 8) ** power) for n in range(2, 9)])

    for name in ('half_layer', 'stacked_half_layer', 'vertical_half_layer'):
        physics(name, 1 / 16, [(f'negative_layers={n},positive_layers={p}', (n + p) / 16) for n in range(9) for p in range(9) if n + p != 1])

    physics('byte', 1 / 8, list(counted([f'{y}_{z}{x}' for y in ('bottom', 'top') for z in ('north', 'south') for x in ('west', 'east')], 1 / 8)))
    physics('byte_panel', 3 / 64, list(counted([f'{y}_{x}' for y in ('top', 'bottom') for x in ('left', 'right')], 3 / 64)))
    physics('board', 1 / 16, list(counted(['down', 'up', 'north', 'south', 'west', 'east'], 1 / 16)))


# ---------------------------------------------------------------- texts


def texts():
    english = {
        'itemGroup.copycats': 'Copycats, version Berskar',
        'copycats.connected_textures.on': 'Connected textures: on',
        'copycats.connected_textures.off': 'Connected textures: off',
        'block.copycats.copycat.tooltip.summary': 'Takes the look of _any full block_.',
        'block.copycats.copycat.tooltip.condition1': 'R-Click with a Block',
        'block.copycats.copycat.tooltip.behaviour1': 'The part you click takes its _look_. Click _again_ to _turn_ it.',
        'block.copycats.copycat.tooltip.condition2': 'R-Click with a Wrench',
        'block.copycats.copycat.tooltip.behaviour2': 'Gives the block _back_. While _sneaking_, picks the _copycat_ up.',
        'block.copycats.copycat.tooltip.condition3': 'R-Click with empty Hands while Sneaking',
        'block.copycats.copycat.tooltip.behaviour3': '_Connects_ the texture to the ones around, or _stops_ that.',
        'item.copycats.copycat_box.tooltip.summary': 'Places _six boards_: one on each side of a block.',
        'item.copycats.copycat_catwalk.tooltip.summary': 'Places _three boards_: a floor and both sides of the way.',
    }
    french = {
        'itemGroup.copycats': 'Copycats, version Berskar',
        'copycats.connected_textures.on': 'Textures connectées : activées',
        'copycats.connected_textures.off': 'Textures connectées : désactivées',
        'block.copycats.copycat.tooltip.summary': "Prend l'apparence de _n'importe quel bloc plein_.",
        'block.copycats.copycat.tooltip.condition1': 'Clic droit avec un bloc',
        'block.copycats.copycat.tooltip.behaviour1': 'La partie cliquée prend son _apparence_. Cliquer _encore_ pour la _tourner_.',
        'block.copycats.copycat.tooltip.condition2': 'Clic droit avec une clé',
        'block.copycats.copycat.tooltip.behaviour2': '_Rend_ le bloc. En étant _accroupi_, ramasse le _bloc de copie_.',
        'block.copycats.copycat.tooltip.condition3': 'Clic droit à mains vides, accroupi',
        'block.copycats.copycat.tooltip.behaviour3': '_Connecte_ la texture à ses voisines, ou _arrête_ de le faire.',
        'item.copycats.copycat_box.tooltip.summary': "Pose _six planches_ : une sur chaque côté d'un bloc.",
        'item.copycats.copycat_catwalk.tooltip.summary': 'Pose _trois planches_ : un sol et les deux bords du passage.',
    }
    # the ones which can have several parts
    growing = {
        'en': {
            'behaviour2': 'Gives the block _back_. While _sneaking_, removes the _part_ you click.',
            'condition4': 'R-Click with the same Copycat',
            'behaviour4': '_Adds_ a part or a layer where you click, if there is _room_. It gets the look of the others.',
        },
        'fr': {
            'behaviour2': '_Rend_ le bloc. En étant _accroupi_, enlève la _partie_ cliquée.',
            'condition4': 'Clic droit avec le même bloc de copie',
            'behaviour4': "_Ajoute_ une partie ou une couche à l'endroit cliqué, s'il y a de la _place_. Elle prend l'apparence des autres.",
        },
    }

    for lang, code in ((english, 'en'), (french, 'fr')):
        shared = {key.rsplit('.', 1)[1]: text for key, text in lang.items() if key.startswith('block.copycats.copycat.')}

        for key, text in {**shared, **growing[code]}.items():
            lang[f'block.copycats.growing_copycat.tooltip.{key}'] = text

        # the ones which open answer to empty hands that way
        for key, text in shared.items():
            if not key.endswith('3'):
                lang[f'block.copycats.opening_copycat.tooltip.{key}'] = text

    for name, (_, en, fr) in BLOCKS.items():
        english[f'block.copycats.copycat_{name}'], french[f'block.copycats.copycat_{name}'] = en, fr

    for name, (_, en, fr) in STRUCTURES.items():
        english[f'item.copycats.copycat_{name}'], french[f'item.copycats.copycat_{name}'] = en, fr

    write(ASSETS / 'lang/en_us.json', english)
    write(ASSETS / 'lang/fr_fr.json', french)


if __name__ == '__main__':
    models()
    data()
    weights()
    texts()
