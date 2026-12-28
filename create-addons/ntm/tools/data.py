"""Writes the recipes, the loot tables and the tags of this mod. Run it from anywhere: python3 tools/data.py"""
import json
import pathlib
import shutil

DATA = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources/data'
OWN = DATA / 'create_ntm'


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + '\n')


def recipe(name, content):
    write(OWN / 'recipe' / f'{name}.json', content)


def craft(item, pattern, key, unlocked_by):
    recipe(f'crafting/{item}', {
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'key': key, 'pattern': pattern,
        'result': {'count': 1, 'id': f'create_ntm:{item}'},
    })
    write(OWN / f'advancement/recipes/misc/crafting/{item}.json', {
        'parent': 'minecraft:recipes/root',
        'criteria': {
            'has_item': {'conditions': {'items': [{'items': unlocked_by}]}, 'trigger': 'minecraft:inventory_changed'},
            'has_the_recipe': {'conditions': {'recipe': f'create_ntm:crafting/{item}'}, 'trigger': 'minecraft:recipe_unlocked'},
        },
        'requirements': [['has_the_recipe', 'has_item']],
        'rewards': {'recipes': [f'create_ntm:crafting/{item}']},
    })


def own_drop(block):
    write(OWN / f'loot_table/blocks/{block}.json', {
        'type': 'minecraft:block',
        'pools': [{
            'rolls': 1, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
            'entries': [{'type': 'minecraft:item', 'name': f'create_ntm:{block}'}],
        }],
        'random_sequence': f'create_ntm:blocks/{block}',
    })


for folder in ('recipe', 'loot_table', 'advancement'):
    shutil.rmtree(OWN / folder, ignore_errors=True)

# The two machines: a casing of steel, a shaft of Create, and the coils and cable of NTM.
STEEL = {'P': '#c:plates/steel', 'S': 'create:shaft', 'W': 'hbm:cable'}
craft('electric_motor', ['PSP', 'CMC', 'PWP'], {**STEEL, 'C': 'hbm:coil_copper', 'M': 'hbm:motor'}, 'hbm:motor')
craft('alternator', ['PSP', 'TGT', 'PWP'], {**STEEL, 'T': 'hbm:coil_copper_torus', 'G': 'hbm:gear_large'}, 'hbm:coil_copper_torus')
own_drop('electric_motor')
own_drop('alternator')

# What the plate stamp and the flat stamp of NTM make, under the press of Create. Iron, gold and copper have the sheets of Create.
PRESSED = {
    '#c:ingots/aluminum': 'plate_aluminium', '#c:ingots/cmbsteel': 'plate_combine_steel', '#c:ingots/dura_steel': 'plate_dura_steel',
    '#c:ingots/gun_metal': 'plate_gunmetal', '#c:ingots/lead': 'plate_lead', '#c:ingots/saturnite': 'plate_saturnite',
    '#c:ingots/schrabidium': 'plate_schrabidium', '#c:ingots/steel': 'plate_steel', '#c:ingots/titanium': 'plate_titanium',
    '#c:ingots/weapon_steel': 'plate_weaponsteel',
    '#c:dusts/coal': 'briquette_coal', '#c:dusts/lignite': 'briquette_lignite', 'hbm:powder_sawdust': 'briquette_wood',
    'hbm:biomass': 'biomass_compressed', '#hbm:gems/any_coke': 'ingot_graphite',
}
for ingredient, result in PRESSED.items():
    recipe(f'pressing/{result}', {'type': 'create:pressing', 'ingredient': ingredient, 'results': [{'id': f'hbm:{result}'}]})

# Zinc and brass in the machines of NTM, at the rates of copper there. Zinc comes out crushed as Create does it, and lead comes with it.
ORDER = 1_000_000


def ntm(name, kind, **content):
    recipe(f'{kind}/{name}', {'type': f'hbm:{kind}', **content})


CRUSHED = 'create:crushed_raw_zinc'
ntm('brass_sheet', 'press', input_items=[{'ingredient': '#c:ingots/brass'}], order=ORDER, output_items=['create:brass_sheet'], stamp='plate')
ntm('zinc_ore', 'shredder', input_items=[{'ingredient': '#c:ores/zinc'}], order=ORDER, output_items=[{'count': 2, 'id': CRUSHED}])
ntm('raw_zinc', 'shredder', input_items=[{'ingredient': '#c:raw_materials/zinc'}], order=ORDER + 1, output_items=[
    [{'data': {'id': CRUSHED}, 'weight': 2}, {'data': {'count': 2, 'id': CRUSHED}, 'weight': 1}]
])
for simple in (False, True):
    first = {'count': 2, 'id': CRUSHED} if simple else CRUSHED
    outputs = [first, CRUSHED, 'hbm:powder_lead', 'minecraft:gravel']
    for raw in (False, True):
        ntm(('raw_zinc' if raw else 'zinc_ore') + ('_simple' if simple else ''), 'centrifuge', **{
            'neoforge:conditions': [{'type': 'hbm:flag', 'name': ('' if simple else '!') + 'lbsm_simple_centrifuge'}],
        }, duration=200, input_items=[{'ingredient': '#c:raw_materials/zinc' if raw else '#c:ores/zinc'}], order=ORDER + 2 * simple + raw,
            output_items=[{'chance': 0.667, **(o if isinstance(o, dict) else {'id': o})} for o in outputs] if raw else outputs, power=200)

# The fuels of NTM which burn like a Blaze Cake.
write(DATA / 'create/tags/item/blaze_burner_fuel/special.json', {'values': [
    {'id': f'hbm:{fuel}', 'required': False} for fuel in ('rocket_fuel', 'solid_fuel_bf', 'solid_fuel_presto_bf', 'solid_fuel_presto_triplet_bf')
]})

# Applied Energistics 2, when it is there. The dusts and the fluix crystal are the recipes Create has for it, which Create Fly leaves out.
AE2 = {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'ae2'}]}


def network(name, kind, **content):
    recipe(f'ae2/{name}', {**AE2, 'type': kind, **content})


for name, ingredient, dust, time in (
    ('certus_quartz_dust', '#c:gems/certus_quartz', 'certus_quartz_dust', 200), ('ender_dust', '#c:ender_pearls', 'ender_dust', 100),
    ('fluix_dust', 'ae2:fluix_crystal', 'fluix_dust', 200), ('sky_dust', 'ae2:sky_stone_block', 'sky_dust', 300),
):
    network(f'milling/{name}', 'create:milling', ingredient=ingredient, processing_time=time, results=[{'id': f'ae2:{dust}'}])
    network(f'shredder/{name}', 'hbm:shredder', input_items=[{'ingredient': ingredient}], order=ORDER + 10, output_items=[f'ae2:{dust}'])
network('mixing/fluix_crystal', 'create:mixing', ingredients=['#c:dusts/redstone', 'ae2:charged_certus_quartz_crystal', '#c:gems/quartz'],
        fluid_ingredients=[{'type': 'fluid_stack', 'amount': 27000, 'fluid': 'minecraft:water'}], results=[{'count': 2, 'id': 'ae2:fluix_crystal'}])

# The circuits: a deployer holds the press of AE2 and keeps it, or the circuit stamp of NTM does the four of them.
PRINTS = {
    'silicon': ('#c:silicon', 'silicon_press'), 'logic_processor': ('#c:ingots/gold', 'logic_processor_press'),
    'calculation_processor': ('ae2:certus_quartz_crystal', 'calculation_processor_press'),
    'engineering_processor': ('#c:gems/diamond', 'engineering_processor_press'),
}
for circuit, (material, press) in PRINTS.items():
    network(f'deploying/printed_{circuit}', 'create:deploying', keep_held_item=True, target=material, ingredient=f'ae2:{press}',
            results=[{'id': f'ae2:printed_{circuit}'}])
    network(f'press/printed_{circuit}', 'hbm:press', input_items=[{'ingredient': material}], order=ORDER + 20, output_items=[f'ae2:printed_{circuit}'],
            stamp='circuit')
    if circuit != 'silicon':
        network(f'compacting/{circuit}', 'create:compacting', ingredients=[f'ae2:printed_{circuit}', '#c:dusts/redstone', 'ae2:printed_silicon'],
                results=[{'id': f'ae2:{circuit}'}])
        network(f'soldering/{circuit}', 'hbm:soldering', duration=60, input_items=[{'ingredient': f'ae2:printed_{circuit}'}], order=ORDER + 30,
                output_items=[f'ae2:{circuit}'], pcb=[{'ingredient': 'ae2:printed_silicon'}], power=100, solder=[{'ingredient': '#c:dusts/redstone'}])

# The silicon of NTM is silicon.
write(DATA / 'c/tags/item/silicon.json', {'values': [{'id': 'hbm:ingot_silicon', 'required': False}]})
