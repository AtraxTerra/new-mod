"""Writes the data which joins Create: Diesel Generators and NTM NEXT. Run it from anywhere: python3 tools/diesel.py <jar of NTM NEXT>

The fuels of NTM get their strength from the energy NTM gives them, and from what its own diesel generator makes of each grade:
diesel is worth the same in both mods, 1.37 million HE a bucket against 6 144 SU for a thousand seconds."""
import json
import math
import pathlib
import shutil
import sys
import zipfile

DATA = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources/data'
OWN = DATA / 'create_ntm'
FUELS = OWN / 'createdieselgenerators/fuel_type'
RECIPES = OWN / 'recipe/diesel'
TRAINS = OWN / 'railways_liquid_fuel'
WITH_DIESEL = [{'type': 'neoforge:mod_loaded', 'modid': 'createdieselgenerators'}]

# What the diesel generator of NTM makes of a grade (machine_config/dieselgen.json), diesel being of the high one
EFFICIENCY = {'HIGH': 1, 'MEDIUM': 0.5 / 0.75, 'AERO': 0.1 / 0.75}
# The diesel of Diesel Generators: speed, stress and mB a tick for the engine, the modular one and the huge one
DIESEL = {'normal': (96, 6144), 'modular': (96, 8192), 'huge': (224, 16384)}
BURN = 0.05
# Already known by their tag, or not a fuel anyone would pour into an engine
SKIPPED = {'diesel', 'gasoline', 'ethanol', 'biofuel', 'hydrogen', 'deuterium', 'tritium', 'oxyhydrogen'}
# How hot the burner gets: gasoline is at 1.1, diesel at 0.6. The gases and the heating oils are made for it
BURNER = {'GAS': 1.2, 'LOW': 1.0, 'MEDIUM': 0.9, 'HIGH': 0.8, 'AERO': 1.1}
HOTTER = {'balefire_fuel': 2, 'nitan': 1.5, 'reformgas': 1.5, 'petroleum': 1.4, 'lpg': 1.4, 'heatingoil': 1.2, 'heatingoil_vacuum': 1.3}


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + '\n')


def round_to(value, digits):
    return round(value, digits - 1 - math.floor(math.log10(value)))


def fuel(name, trait, tag):
    grade, energy = trait['grade'], trait['energy']
    burner = HOTTER.get(name, BURNER[grade])
    engines = {}
    for engine, (speed, stress) in DIESEL.items():
        worth = energy * EFFICIENCY.get(grade, 0) / DIESEL_ENERGY
        if worth == 0:
            engines[engine] = {'speed': 0, 'strength': 0, 'burn_rate': 0}
            continue
        # A richer fuel pushes harder, up to a point, and the rest of its energy makes it last longer
        push = min(max(math.sqrt(worth), 0.4), 3 if name in ('nitan', 'balefire_fuel') else 2)
        engines[engine] = {'speed': speed, 'strength': round(stress * push / 128) * 128, 'burn_rate': round_to(BURN * push / worth, 3)}
    return {'fluid': f'#{tag}' if tag else f'hbm:{name}', **engines, 'sound_pitch': 1, 'burner_multiplier': burner}


def train(fuel):
    """What a tenth of a bucket is worth in the fuel tank of a train of Steam 'n' Rails: 1 200 ticks for diesel, the others by the energy
    they give in an engine, as Diesel Generators does for its own."""
    engine = fuel['normal']
    worth = engine['burn_rate'] and engine['strength'] / engine['burn_rate'] / (DIESEL['normal'][1] / BURN)
    return worth and {'fluids': [fuel['fluid']], 'fuel_ticks': max(20, round(1200 * worth / 20) * 20)}


with zipfile.ZipFile(sys.argv[1]) as jar:
    properties = {pathlib.PurePath(n).stem: json.loads(jar.read(n)) for n in jar.namelist() if n.startswith('data/hbm/fluid_property/') and n.endswith('.json')}
DIESEL_ENERGY = properties['diesel']['traits']['combustible']['energy']

shutil.rmtree(FUELS, ignore_errors=True)
shutil.rmtree(RECIPES, ignore_errors=True)
shutil.rmtree(TRAINS, ignore_errors=True)
for name, content in sorted(properties.items()):
    trait = content.get('traits', {}).get('combustible')
    if trait and name not in SKIPPED:
        shared = content.get('shares')
        made = fuel(name, trait, shared[1:] if isinstance(shared, str) else None)
        write(FUELS / f'{name}.json', made)
        if train(made):
            write(TRAINS / f'{name}.json', train(made))

# The fluids which are the same thing: both ways, one through the tags, the other through the patches of NTM
for tag, name in (('biodiesel', 'biofuel'), ('plantoil', 'sunfloweroil')):
    write(DATA / f'c/tags/fluid/{tag}.json', {'values': [f'hbm:{name}']})
    write(OWN / f'fluid_property_patch/hbm/{name}.json', {'shares': f'#c:{tag}'})

# A pumpjack stands on a bubble of oil, gas or brine, on this planet or on another, and its pipe may be the one a derrick left there
PLANETS = ['dres', 'duna', 'eve', 'ike', 'kerbin', 'laythe', 'minmus', 'moho', 'mun', 'tekto']
write(DATA / 'createdieselgenerators/tags/block/oil_deposit.json', {'values': ['hbm:ore_oil', 'hbm:ore_oil_empty', 'hbm:ore_bedrock_oil'] + [
    {'id': f'hbmspace:{ore}_{planet}', 'required': False} for ore in (
        'ore_oil', 'ore_oil_empty', 'ore_bedrock_oil', 'ore_gas', 'ore_gas_empty', 'ore_brine', 'ore_brine_empty', 'ore_tekto', 'ore_tekto_empty')
    for planet in PLANETS]})
write(DATA / 'createdieselgenerators/tags/block/pumpjack_pipe.json', {'values': ['hbm:oil_pipe']})
write(DATA / 'createdieselgenerators/tags/item/fermentable.json', {'values': ['hbm:biomass']})


def recipe(name, content):
    write(RECIPES / f'{name}.json', {'neoforge:conditions': WITH_DIESEL, **content})


# By hand, what the stamps of NTM do in its press: one plate or eight wires for an ingot
for metal, plate in (('aluminum', 'plate_aluminium'), ('lead', 'plate_lead'), ('steel', 'plate_steel'), ('titanium', 'plate_titanium')):
    recipe(f'hammering/{plate}', {'type': 'createdieselgenerators:hammering', 'ingredient': f'#c:ingots/{metal}', 'results': [{'id': f'hbm:{plate}'}]})
for metal in ('aluminum', 'copper', 'gold', 'lead', 'steel'):
    recipe(f'wire_cutting/wire_fine_{metal}', {
        'type': 'createdieselgenerators:wire_cutting', 'ingredient': f'#c:plates/{metal}', 'results': [{'id': f'hbm:wire_fine_{metal}', 'count': 8}]})
# Bitumen needs no fire to hold gravel together: as much for a block as in the chemical plant of NTM
recipe('mixing/asphalt_block', {
    'type': 'create:mixing', 'ingredients': ['minecraft:gravel', 'minecraft:gravel', 'minecraft:sand', 'minecraft:sand'],
    'fluid_ingredients': [{'type': 'fluid_stack', 'fluid': 'hbm:bitumen', 'amount': 250 * 81}],
    'results': [{'id': 'createdieselgenerators:asphalt_block', 'count': 4}]})
print(len(list(FUELS.iterdir())), 'fuels,', len(list(TRAINS.iterdir())), 'of them for trains')
