#!/usr/bin/env python3
"""Ecrit les programmes de chaque monde (shaders/world0, world-1, world1, ailleurs, espace, planete) et block.properties.

Un programme n'est qu'une liste de reglages et un renvoi vers shaders/programmes : le code n'existe qu'une fois.
genere.py [dossier de mods]   avec un dossier de mods, releve aussi leurs herbes, leurs fleurs et leurs hautes plantes.
"""
import os, re, sys, zipfile

ICI = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = os.path.join(ICI, 'shaders')
MONDES = {'world0': 'TERRE', 'world-1': 'NETHER', 'world1': 'FIN', 'ailleurs': 'AILLEURS', 'espace': 'ESPACE',
          'planete': 'PLANETE'}
NUMEROS = {'TERRE': 0, 'NETHER': 1, 'FIN': 2, 'AILLEURS': 3, 'ESPACE': 4, 'PLANETE': 5}
SOLEIL = ('world0', 'espace', 'planete')
VOUTE = ('espace', 'planete', 'world1')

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
        if dossier in SOLEIL:
            liste['deferred1'] = ('copie', [])
        if dossier in VOUTE:
            liste['deferred'] = ('voute', [])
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


def blocs(dossier):
    herbes, hautes = releve(dossier) if dossier else ([], [])
    bas = ['minecraft:' + h for h in HERBES] + ['%minecraft:small_flowers', '%minecraft:saplings'] + herbes
    bas += [h + ':half=lower' for h in ['minecraft:' + x for x in HAUTES] + hautes]
    haut = [h + ':half=upper' for h in ['minecraft:' + x for x in HAUTES] + hautes]
    texte = ('# Ecrit par outils/genere.py : ne pas modifier a la main.\n'
             '# 10 : les feuilles ; 11 : les herbes, pied au sol ; 12 : le haut des hautes plantes ; 20 : l\'eau\n'
             'block.10 = %%minecraft:leaves\nblock.11 = %s\nblock.12 = %s\nblock.20 = minecraft:water minecraft:flowing_water\n'
             % (' '.join(bas), ' '.join(haut)))
    ecrit(os.path.join(S, 'block.properties'), texte)
    print(len(herbes), 'herbes et', len(hautes), 'hautes plantes relevees dans les mods')


programmes()
if len(sys.argv) > 1 or not os.path.exists(os.path.join(S, 'block.properties')):
    blocs(sys.argv[1] if len(sys.argv) > 1 else None)
