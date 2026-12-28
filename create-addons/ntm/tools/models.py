"""Writes the models of the electric motor and of the alternator, and their block states.

The boxes are given with the shaft along Z, its end at z = 0 ; the standing models are the same ones turned up, on a flange instead of
feet. The textures are those of NTM NEXT and Create, read from the mods of the player: none is in this repository.

    python3 tools/models.py
"""
import json
import pathlib

OUT = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources/assets/create_ntm'
DARK, PLATE, FINS, COIL = '#dark', '#plate', '#fins', '#coil'
ROUND = ((3, 6, 13, 10), (4, 4, 12, 6), (4, 10, 12, 12), (6, 3, 10, 4), (6, 12, 10, 13))


class Model:
    def __init__(self, standing):
        self.standing = standing
        self.elements = []

    def box(self, a, b, sides, front=None, back=None, along=None, glow=0, crop=None, skip='', contact=''):
        """A box from a to b. along: 'z' when the lines of the texture follow the shaft, 'r' when they go around it."""
        self.elements.append((a, b, {'sides': sides, 'front': front or sides, 'back': back or sides}, along, glow, crop, skip, contact))

    def tube(self, z0, z1, sides, front=None, back=None, along=None, rects=ROUND):
        for x0, y0, x1, y1 in rects:
            self.box((x0, y0, z0), (x1, y1, z1), sides, front, back, along)

    def json(self, textures):
        made = []
        for a, b, tex, along, glow, crop, skip, contact in self.elements:
            if self.standing:
                a, b = (a[0], 16 - b[2], a[1]), (b[0], 16 - a[2], b[1])
            faces = {}
            for face in ('north', 'south', 'east', 'west', 'up', 'down'):
                kind = {'north': 'front', 'south': 'back'}.get(face, 'sides')
                if self.standing:
                    kind = {'up': 'front', 'down': 'back'}.get(face, 'sides')
                name = tex[kind]
                if name == '-' or face[0] in skip:
                    continue
                uv = crop or self.uv(face, a, b)
                if face[0] == contact:
                    name, uv = '#contact', [5, 5, 11, 11]
                entry = {'uv': uv, 'texture': name}
                if along and kind == 'sides' and not crop:
                    axis = 'y' if self.standing else 'z'
                    lines = 'x' if face in ('up', 'down', 'north', 'south') else 'z'
                    if (lines == axis) != (along == 'z'):
                        u0, v0, u1, v1 = uv
                        entry = {'uv': [v0, u0, v1, u1], 'texture': name, 'rotation': 90}
                if self.flush(face, a, b):
                    entry['cullface'] = face
                faces[face] = entry
            element = {'from': list(a), 'to': list(b), 'faces': faces}
            if glow:
                element['light_emission'] = glow
            made.append(element)
        return {'parent': 'block/block', 'ambientocclusion': True, 'textures': textures, 'elements': made}

    @staticmethod
    def uv(face, a, b):
        (x0, y0, z0), (x1, y1, z1) = a, b
        return {'up': [x0, z0, x1, z1], 'down': [x0, 16 - z1, x1, 16 - z0], 'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0],
                'south': [x0, 16 - y1, x1, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[face]

    @staticmethod
    def flush(face, a, b):
        return {'up': b[1] == 16, 'down': a[1] == 0, 'north': a[2] == 0, 'south': b[2] == 16, 'west': a[0] == 0, 'east': b[0] == 16}[face]


def sockets(m, depth=4):
    """Where the cables arrive: a sleeve on both sides, a little wider than the cable of NTM, with its contact at the end."""
    for x0, x1 in ((0, depth), (16 - depth, 16)):
        m.box((x0, 5, 5), (x1, 11, 11), DARK, contact='w' if x0 == 0 else 'e')


def lamp(m, x, y, z):
    m.box((x, y, z), (x + 2, y + 2, z + 1), '#lamp', along=None, crop=[6, 6, 10, 10], glow=m.lit)


def motor(standing, lit):
    m = Model(standing)
    m.lit = 12 if lit else 0
    if standing:
        m.box((3, 3, 15), (13, 13, 16), DARK)
    else:
        m.box((3, 0, 3), (13, 1, 14), DARK)
        for x in (3, 11):
            for z in (4, 10):
                m.box((x, 1, z), (x + 2, 4, z + 2), DARK, skip='ud')
    m.tube(3, 13, FINS, '-', '-', 'z')
    m.tube(2, 3, PLATE, PLATE, '-')
    m.box((5, 5, 1), (11, 11, 2), '#brass', back='-')
    m.tube(13, 15, DARK, DARK, '#fan')
    m.box((4, 13, 5), (12, 16, 11), '#box')
    lamp(m, 5, 13, 4)
    sockets(m)
    return m


def alternator(standing, lit):
    m = Model(standing)
    m.lit = 12 if lit else 0
    if standing:
        m.box((3, 3, 14), (13, 13, 16), DARK)
    else:
        m.box((1, 0, 1), (15, 1, 15), DARK)
    low = 2 if standing else 1
    for z in (2, 13):
        m.box((2, low, z), (14, 14, z + 1), PLATE)
    for z0, z1 in ((3, 7), (9, 13)):
        m.tube(z0, z1, COIL, '-', '-', 'r', ((3, 5, 13, 11), (4, 4, 12, 5), (4, 11, 12, 12), (5, 3, 11, 4), (5, 12, 11, 13)))
    m.box((3, 3, 7), (13, 13, 9), FINS, FINS, FINS, 'r')
    m.box((5, 5, 1), (11, 11, 2), '#brass', back='-')
    for x in (4, 7, 10):
        m.box((x, 13, 7), (x + 2, 14, 9), DARK)
        m.box((x, 14, 7), (x + 2, 16, 9), '#pin')
    lamp(m, 11, 11, 1)
    sockets(m, 3)
    return m


COMMON = {'dark': 'hbm:block/deco_tungsten_plain', 'plate': 'hbm:block/cm_block_steel', 'brass': 'create:block/brass_block', 'contact': 'hbm:block/red_cable_base',
          'fins': 'hbm:block/block_steel', 'particle': 'hbm:block/block_steel'}
MACHINES = {
    'electric_motor': (motor, {**COMMON, 'box': 'hbm:block/deco_steel', 'fan': 'hbm:block/machine_turbine_top'}),
    'alternator': (alternator, {**COMMON, 'coil': 'hbm:block/capacitor_copper_inner_side', 'pin': 'hbm:block/deco_aluminium'}),
}


def write(path, data):
    path = OUT / path
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')


for name, (build, textures) in MACHINES.items():
    states = {}
    for lit in (False, True):
        end = '_on' if lit else ''
        lamp_texture = {'lamp': 'hbm:block/cable_switch_' + ('on' if lit else 'off')}
        for standing in (False, True):
            write(f'models/block/{name}/{"vertical" if standing else "horizontal"}{end}.json', build(standing, lit).json({**textures, **lamp_texture}))
        for facing, turn in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            states[f'facing={facing},lit={str(lit).lower()}'] = {'model': f'create_ntm:block/{name}/horizontal{end}', **({'y': turn} if turn else {})}
        states[f'facing=up,lit={str(lit).lower()}'] = {'model': f'create_ntm:block/{name}/vertical{end}'}
        states[f'facing=down,lit={str(lit).lower()}'] = {'model': f'create_ntm:block/{name}/vertical{end}', 'x': 180}
    write(f'blockstates/{name}.json', {'variants': states})
    # in hand, the shaft that the game turns in the world has to be in the model
    item = build(False, False)
    item.box((6, 6, 0), (10, 10, 1), '#axis', '#axis_top', '-', 'z')
    write(f'models/item/{name}.json', item.json({**textures, 'lamp': 'hbm:block/cable_switch_off', 'axis': 'create:block/axis', 'axis_top': 'create:block/axis_top'}))
    write(f'items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'create_ntm:item/{name}'}})
