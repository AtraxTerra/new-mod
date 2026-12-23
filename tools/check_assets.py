#!/usr/bin/env python3
"""Follows item definitions and block states of the built resources down to the textures and reports what is missing.
usage: check_assets.py <directory or jar with the vanilla assets>   (run ./gradlew processResources first)"""
import collections, json, pathlib, sys, zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
MODS = {'blockui': 'blockui', 'domum_ornamentum': 'domum-ornamentum', 'structurize': 'structurize', 'minecolonies': 'minecolonies'}
vanilla = pathlib.Path(sys.argv[1])
archive = zipfile.ZipFile(vanilla) if vanilla.is_file() else None
names = set(archive.namelist()) if archive else None
problems = collections.defaultdict(set)


def read(kind, location, suffix):
    """content of assets/<ns>/<kind>/<path><suffix>, None if there is none"""
    ns, _, path = location.rpartition(':')
    ns = ns or 'minecraft'
    file = f'assets/{ns}/{kind}/{path}{suffix}'
    for project in MODS.values():
        candidate = ROOT / project / 'build/resources/main' / file
        if candidate.is_file():
            return candidate.read_bytes()
    if archive:
        return archive.read(file) if file in names else None
    return (vanilla / file).read_bytes() if (vanilla / file).is_file() else None


copies = {source['sprite'] for project in MODS.values() for file in (ROOT / project / 'src/main/resources/assets/minecraft/atlases').glob('*.json')
          for source in json.loads(file.read_text())['sources'] if 'sprite' in source}


def model(location, user, seen=()):
    if location.partition(':')[2].startswith('builtin/') and location != 'minecraft:builtin/generated':
        problems[f'model {location}'].add(user)
        return {}, {}
    if location in seen or location.endswith('builtin/generated'):
        return {}, {}
    if ':' not in location:
        location = 'minecraft:' + location
    raw = read('models', location, '.json')
    if raw is None:
        problems[f'missing model {location}'].add(user)
        return {}, {}
    data = json.loads(raw)
    if 'loader' in data:
        problems[f'loader {data["loader"]}'].add(location)
    textures, extra = model(data['parent'], location, (*seen, location)) if 'parent' in data else ({}, {})
    return {**textures, **data.get('textures', {})}, {'elements': data.get('elements', extra.get('elements', []))}


def check_model(location, user):
    textures, extra = model(location, user)
    used = {face['texture'] for element in extra.get('elements', []) for face in element.get('faces', {}).values()}
    used |= {'#' + k for k in textures if k.startswith('layer')}
    for name in used:
        for _ in range(20):
            if not (isinstance(name, str) and name.startswith('#')):
                break
            name = textures.get(name[1:])
        if isinstance(name, dict):
            name = name.get('sprite')
        if name is None or name.startswith('#'):
            problems[f'unresolved texture of {location}'].add(user)
        elif read('textures', name, '.png') is None and name not in copies:
            problems[f'missing texture {name}'].add(location)


def item_models(value):
    if isinstance(value, dict):
        for key, child in value.items():
            if key in ('model', 'base') and isinstance(child, str):
                yield child
            else:
                yield from item_models(child)
    elif isinstance(value, list):
        for child in value:
            yield from item_models(child)


count = 0
for ns, project in MODS.items():
    assets = ROOT / project / 'build/resources/main/assets' / ns
    for folder in ('items', 'blockstates'):
        for file in sorted((assets / folder).glob('*.json')):
            count += 1
            for location in set(item_models(json.loads(file.read_text()))):
                check_model(location, f'{ns}/{folder}/{file.stem}')
for problem, users in sorted(problems.items()):
    print(f'{problem}: {len(users)}x, {", ".join(sorted(users)[:3])}')
print(count, 'definitions checked,', len(problems), 'problems')
sys.exit(bool(problems))
