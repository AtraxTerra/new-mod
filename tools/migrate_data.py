#!/usr/bin/env python3
"""Migrates 1.21.1 data pack json files to 26.2, in place. Running it twice changes nothing.
usage: migrate_data.py <resource-dir>..."""
import json, pathlib, sys

RENAMED = {'minecraft:chain': 'minecraft:iron_chain', 'minecraft:fire_resistant': 'minecraft:damage_resistant',
           '#minecraft:concrete_powder': '#minecraft:concrete_powders'}
# item tags without a successor, replaced by their former content
REMOVED_TAGS = {'#minecraft:trim_templates': [f'minecraft:{n}_armor_trim_smithing_template' for n in (
    'bolt', 'coast', 'dune', 'eye', 'flow', 'host', 'raiser', 'rib', 'sentry', 'shaper', 'silence', 'snout', 'spire', 'tide', 'vex', 'ward', 'wayfinder', 'wild')]}
# item components without a successor, only named in the item matching list
REMOVED_COMPONENTS = {'minecraft:hide_additional_tooltip'}
COOKING = ('minecraft:smelting', 'minecraft:blasting', 'minecraft:smoking', 'minecraft:campfire_cooking')


def ingredient(value):
    """Ingredients are plain ids now, custom ones got their own type key."""
    if isinstance(value, list):
        parts = [ingredient(v) for v in value]
        if all(isinstance(p, str) and not p.startswith('#') for p in parts):
            return parts
        return parts[0] if len(parts) == 1 else {'neoforge:ingredient_type': 'neoforge:compound', 'children': parts}
    if isinstance(value, dict):
        if set(value) == {'item'}:
            return value['item']
        if set(value) == {'tag'}:
            return '#' + value['tag']
        if 'type' in value:
            value = {'neoforge:ingredient_type': value['type'], **{k: v for k, v in value.items() if k != 'type'}}
    return value


def recipe(j):
    kind = j.get('type')
    if 'key' in j:
        j['key'] = {k: ingredient(v) for k, v in j['key'].items()}
    if 'ingredients' in j:
        j['ingredients'] = [ingredient(v) for v in j['ingredients']]
    if kind in COOKING:
        j['ingredient'] = ingredient(j['ingredient'])
    if kind == 'minecolonies:composting':
        j['input'] = ingredient(j['input']) if isinstance(j['input'], list) else ingredient([j['input']])


def research(j):
    for cost in j.get('costs', []):
        if 'ingredient' not in cost:
            kind = {k: cost.pop(k) for k in ('item', 'tag') if k in cost}
            cost['ingredient'] = ingredient(kind)


def rename(value):
    if isinstance(value, dict):
        value = {RENAMED.get(k, k): rename(v) for k, v in value.items()}
        # entity predicates are keyed by the id of the part they test
        if value.get('condition') == 'minecraft:entity_properties' and set(value['predicate']) == {'type'}:
            value['predicate'] = {'minecraft:entity_type': value['predicate']['type']}
        stored = value.get('minecraft:stored_enchantments')
        if isinstance(stored, dict) and 'levels' in stored:
            value['minecraft:stored_enchantments'] = stored['levels']
        return value
    if isinstance(value, list):
        out = []
        for v in value:
            if isinstance(v, str) and v in REMOVED_TAGS:
                out += REMOVED_TAGS[v]
            elif not isinstance(v, str) or v not in REMOVED_COMPONENTS:
                out.append(rename(v))
        return out
    return RENAMED.get(value, value) if isinstance(value, str) else value


def migrate(path):
    text = path.read_text()
    old = json.loads(text)
    new = rename(json.loads(text))
    if 'recipe' in path.parts and 'advancement' not in path.parts:
        recipe(new)
    if 'researches' in path.parts:
        research(new)
    if new != old:
        path.write_text(json.dumps(new, indent=2, ensure_ascii=False) + '\n')
        return 1
    return 0


print(sum(migrate(f) for d in sys.argv[1:] for f in sorted(pathlib.Path(d).rglob('*.json')) if 'data' in f.parts), 'files changed')
