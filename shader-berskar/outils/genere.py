#!/usr/bin/env python3
"""Ecrit les programmes de chaque monde (shaders/world0, world-1, world1, ailleurs, espace, planete) et block.properties.

Un programme n'est qu'une liste de reglages et un renvoi vers shaders/programmes : le code n'existe qu'une fois.
genere.py [dossier de mods] [blocs du jeu]   avec un dossier de mods, releve aussi leurs plantes et leurs blocs qui brillent ;
                                            blocs du jeu : le jar du client, ou un dossier de ses blockstates.
"""
import os, re, sys, zipfile

ICI = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = os.path.join(ICI, 'shaders')
MONDES = {'world0': 'TERRE', 'world-1': 'NETHER', 'world1': 'FIN', 'ailleurs': 'AILLEURS', 'espace': 'ESPACE',
          'planete': 'PLANETE'}
NUMEROS = {'TERRE': 0, 'NETHER': 1, 'FIN': 2, 'AILLEURS': 3, 'ESPACE': 4, 'PLANETE': 5}
SOLEIL = ('world0', 'espace', 'planete')
VOUTE = ('espace', 'planete', 'world1')
DECOR = SOLEIL + ('ailleurs',)
FOND = ('world-1', 'ailleurs')

# nom du programme : (code, reglages)
PROGRAMMES = {
    'gbuffers_terrain': ('terrain', ['DECOUPE']),
    'gbuffers_terrain_solid': ('terrain', []),
    'gbuffers_terrain_cutout': ('terrain', ['DECOUPE']),
    'gbuffers_water': ('eau', []),
    'gbuffers_textured_lit': ('objet', []),
    'gbuffers_textured': ('objet', ['SANS_NORMALE']),
    'gbuffers_block': ('objet', []),
    'gbuffers_item': ('objet', []),
    'gbuffers_entities': ('objet', ['ENTITE']),
    'gbuffers_hand': ('objet', []),
    'gbuffers_particles': ('objet', ['SANS_NORMALE']),
    'gbuffers_basic': ('simple', ['SANS_TEXTURE', 'ECLAT 1.0']),
    'gbuffers_beaconbeam': ('simple', ['ECLAT 2.2']),
    'gbuffers_lightning': ('simple', ['SANS_TEXTURE', 'ECLAT 5.0']),
    'gbuffers_spidereyes': ('simple', ['ECLAT 1.8', 'AJOUTE']),
    'gbuffers_armor_glint': ('simple', ['ECLAT 0.55', 'AJOUTE']),
    'gbuffers_damagedblock': ('simple', ['ECLAT 1.0', 'MULTIPLIE']),
    'gbuffers_skybasic': ('ciel', []),
    'gbuffers_skytextured': ('astre', []),
    'gbuffers_clouds': ('nuages', []),
    'gbuffers_weather': ('meteo', []),
    'dh_terrain': ('loin', []),
    'dh_water': ('loin', ['LOINTAIN_EAU']),
    'dh_generic': ('nuages', ['LOINTAIN']),
    'composite': ('halo1', []),
    'composite1': ('halo2', []),
    'final': ('image', []),
}
OMBRES = {
    'shadow': ('ombre', []),
    'shadow_solid': ('ombre', ['PLEIN']),
    'shadow_cutout': ('ombre', ['DECOUPE']),
}


def ecrit(chemin, texte):
    if not os.path.exists(chemin) or open(chemin, encoding='utf-8').read() != texte:
        with open(chemin, 'w', encoding='utf-8') as f:
            f.write(texte)


def programmes():
    for dossier, monde in MONDES.items():
        os.makedirs(os.path.join(S, dossier), exist_ok=True)
        # les ombres partout, meme ou rien ne les lit : sans elles, Crankshaft renonce a son moteur pour toute la partie
        liste = dict(PROGRAMMES, **OMBRES)
        if dossier in DECOR:
            liste['deferred1'] = ('copie', [])
        if dossier in VOUTE:
            liste['deferred'] = ('voute', [])
        if dossier in FOND:
            liste['prepare'] = ('fond', [])
        voulus = set()
        for nom, (code, reglages) in liste.items():
            for suite, etape in (('vsh', 'SOMMET'), ('fsh', 'FRAGMENT')):
                lignes = ['#version 430 compatibility', '#define MONDE %d' % NUMEROS[monde], '#define ' + etape]
                lignes += ['#define ' + r for r in reglages]
                lignes.append('#include "/programmes/%s.glsl"' % code)
                ecrit(os.path.join(S, dossier, nom + '.' + suite), '\n'.join(lignes) + '\n')
                voulus.add(nom + '.' + suite)
        for f in os.listdir(os.path.join(S, dossier)):
            if f not in voulus:
                os.remove(os.path.join(S, dossier, f))


HERBES = ('short_grass fern dead_bush bush firefly_bush short_dry_grass tall_dry_grass wheat carrots potatoes beetroots '
          'nether_sprouts crimson_roots warped_roots sweet_berry_bush torchflower_crop sugar_cane').split()
HAUTES = 'tall_grass large_fern sunflower lilac rose_bush peony pitcher_plant'.split()
MOT_HERBE = re.compile(r'(grass|flower|fern|sapling|bush|reed|cattail|barley|clover|lavender|sprout|bloom|lily|thistle|violet|daffodil|'
                       r'goldenrod|hydrangea|orchid|heather|wheat|crop|ivy|foliage|mayapple|fiddlehead|bracken|roots)(_|$)')
PAS_HERBE = re.compile(r'(block|potted|path|slab|stairs|wall|planks|door|sign|glass|grass_block|moss|carpet|petals|leaf_litter|patch|'
                       r'box|crate|bag|seed_oil|machine|lily_pad|waterlily|log|wood|button|fence|plate|torch|lantern|lamp|hanging)')


# Ce qui brille : les metaux refletent dans leur couleur, les pierres polies et les gemmes dans celle de la lumiere.
METAUX = ('iron|gold|golden|copper|steel|brass|zinc|bronze|netherite|titanium|tungsten|aluminium|aluminum|lead|silver|tin|nickel|cobalt|'
          'platinum|osmium|osmiridium|beryllium|magnesium|chrome|chromium|electrum|invar|constantan|manyullyn|hepatizon|queens_slime_metal|'
          'rose_gold|pig_iron|amethyst_bronze|slimesteel|tinkers_bronze|cast_steel|desh|saturnite|ferrouranium|tcalloy|cdalloy|cmb|dnt|'
          'red_copper|advanced_alloy|magnetized_tungsten|combine_steel|starmetal|schrabidium|schrabidate|euphemium|ferric_schrabidate|'
          'andesite_alloy|industrial_iron|railway|paladium|titane|endium|arcanium|glacial|mun|stainless|duralumin|sturdy|shadow_steel|refined_radiance')
METAL = re.compile(r'^(block_(%s)|(waxed_|exposed_|weathered_|oxidized_|cut_|chiseled_|smooth_|polished_)*(%s)_?(block|bricks|plating|plate|panel|'
                   r'casing|sheet|sheetmetal|bars|trapdoor|door|grate|bulb|tiles|scaffold|scaffolding|girder|beam|ladder|chain|block_[a-z0-9]+)'
                   r'(_slab|_stairs|_wall|_vertical_slab)?|cut_copper|anvil|chipped_anvil|damaged_anvil|cauldron|iron_bars|chain|heavy_core|'
                   r'metal_(girder|bracket)|deco_(steel|titanium|tungsten|aluminium|lead|beryllium|red_copper|rusty_steel)|steel_[a-z]+)$'
                   % (METAUX, METAUX))
POLI = re.compile(r'^(polished_[a-z0-9_]+|[a-z0-9_]+_polished|smooth_(stone|quartz|basalt)[a-z_]*|quartz_(block|bricks|pillar|slab|stairs)|chiseled_quartz_block|'
                  r'(diamond|emerald|lapis|amethyst|amethyste|ruby|sapphire|topaz|fluix|certus_quartz|quartz|jade|onyx|opal|peridot)_block|amethyst_block|'
                  r'[a-z_]+_(glazed_terracotta|concrete)|packed_ice|blue_ice|obsidian|crying_obsidian|purpur_(block|pillar)|prismarine_bricks|'
                  r'dark_prismarine|sea_lantern|marble[a-z_]*|[a-z_]*_marble|porcelain[a-z_]*|[a-z_]*_porcelain|sky_stone_block|smooth_sky_stone[a-z_]*|'
                  r'fluix_block|quartz_glass|terracotta_glazed|cut_[a-z_]+_(asurine|crimsite|ochrum|veridium|scorchia|scoria|limestone|granite|diorite|andesite)|'
                  r'(granite|diorite|andesite|deepslate|blackstone|basalt)_polished|brick_(light|marble|obsidian)|glass_[a-z_]+block)$')
PAS_BRILLANT = re.compile(r'(oxidized|weathered|ore|raw_|_raw|log|wood|planks|leaves|powder|pressure_plate|button|torch|lantern|rail|track|pane|cable|duct|pipe|'
                          r'crate|bed|carpet|wool|banner|candle|fence|sign|hanging|door_|sand|gravel|dirt|moss|coral)')


def brillants(dossier, vanille):
    """Les metaux et les pierres polies du jeu (vanille : la liste de ses blocs) et des mods, d'apres leur nom."""
    noms = set(vanille)
    for jar in sorted(os.listdir(dossier)) if dossier else []:
        if jar.endswith('.jar'):
            with zipfile.ZipFile(os.path.join(dossier, jar)) as z:
                for n in z.namelist():
                    m = re.fullmatch(r'assets/([a-z0-9_.-]+)/blockstates/([a-z0-9_]+)\.json', n)
                    if m and m[1] != 'minecraft':
                        noms.add('%s:%s' % (m[1], m[2]))
    metal, poli = set(), set()
    for n in noms:
        court = n.split(':')[1]
        if PAS_BRILLANT.search(court):
            continue
        if METAL.match(court):
            metal.add(n)
        elif POLI.match(court):
            poli.add(n)
    return sorted(metal), sorted(poli)


def releve(dossier):
    """Les plantes des mods, d'apres leurs modeles : en croix, une tige qui plie."""
    herbes, hautes = set(), set()
    for jar in sorted(os.listdir(dossier)):
        if not jar.endswith('.jar'):
            continue
        with zipfile.ZipFile(os.path.join(dossier, jar)) as z:
            noms = z.namelist()
            tout = set(noms)
            for n in noms:
                m = re.fullmatch(r'assets/([a-z0-9_.-]+)/blockstates/([a-z0-9_]+)\.json', n)
                if not m or m[1] == 'minecraft' or not MOT_HERBE.search(m[2]) or PAS_HERBE.search(m[2]):
                    continue
                etat = z.read(n).decode('utf-8', 'replace')
                modeles = re.findall(r'"model"\s*:\s*"([a-z0-9_.-]+):([a-z0-9_/.-]+)"', etat)
                croix = False
                for espace, chemin in modeles[:4]:
                    f = 'assets/%s/models/%s.json' % (espace, chemin)
                    if f in tout:
                        t = z.read(f).decode('utf-8', 'replace')
                        croix |= 'cross' in t or 'crop' in t
                if croix:
                    (hautes if 'half=' in etat else herbes).add('%s:%s' % (m[1], m[2]))
    return sorted(herbes), sorted(hautes)


def blocs(dossier, vanille):
    herbes, hautes = releve(dossier) if dossier else ([], [])
    metal, poli = brillants(dossier, vanille)
    bas = ['minecraft:' + h for h in HERBES] + ['%minecraft:small_flowers', '%minecraft:saplings'] + herbes
    bas += [h + ':half=lower' for h in ['minecraft:' + x for x in HAUTES] + hautes]
    haut = [h + ':half=upper' for h in ['minecraft:' + x for x in HAUTES] + hautes]
    texte = ('# Ecrit par outils/genere.py : ne pas modifier a la main.\n'
             '# 10 : les feuilles ; 11 : les herbes, pied au sol ; 12 : le haut des hautes plantes ; 20 : l\'eau ; 30 : les metaux ;\n'
             '# 31 : les pierres polies et les gemmes\n'
             'block.10 = %%minecraft:leaves\nblock.11 = %s\nblock.12 = %s\nblock.20 = minecraft:water minecraft:flowing_water\n'
             'block.30 = %s\nblock.31 = %s\n'
             % (' '.join(bas), ' '.join(haut), ' '.join(metal), ' '.join(poli)))
    ecrit(os.path.join(S, 'block.properties'), texte)
    print(len(herbes), 'herbes et', len(hautes), 'hautes plantes relevees dans les mods ;', len(metal), 'metaux,', len(poli), 'pierres polies')


def jeu(chemin):
    if os.path.isdir(chemin):
        l = os.listdir(chemin)
    else:
        with zipfile.ZipFile(chemin) as z:
            l = [n.rsplit('/', 1)[1] for n in z.namelist() if n.startswith('assets/minecraft/blockstates/')]
    return ['minecraft:' + n[:-5] for n in l if n.endswith('.json')]


programmes()
if len(sys.argv) > 2:
    blocs(sys.argv[1], jeu(sys.argv[2]))
