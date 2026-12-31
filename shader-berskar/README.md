# Berskar Léger

Un pack de shaders léger pour Minecraft 26.2, écrit de zéro pour le serveur Berskar. Il se charge avec
[Iris](https://modrinth.com/mod/iris) 1.11.4 ou plus récent. Essayé sur NeoForge 26.2.0.93.

Ombres du soleil et de la lune, ciel et brume accordés au biome et à l'heure, eau, halo, rayons du soleil, vent dans les plantes,
blocs lumineux, torche en main, lissage des bords. Installation et réglages : [LISEZMOI.txt](LISEZMOI.txt).

## Pourquoi il est léger

- L'image est éclairée du premier coup, sans images intermédiaires : une seule image de travail en pleine taille (32 bits par pixel),
  puis une seule passe finale qui fait à la fois le lissage, le halo, l'exposition et les couleurs.
- Tout ce qui ne change pas d'un pixel à l'autre (couleurs du ciel, de la lumière, de la brume) se calcule une fois par image, dans
  `shaders/shaders.properties`.
- Une ombre se lit en une fois, adoucie par la carte graphique. La carte d'ombres est plus fine près du joueur, ne contient que ce qui
  peut porter une ombre visible, et n'existe pas dans les mondes sans soleil.
- Le halo et les rayons du soleil se calculent au quart de l'image.

Temps de calcul des pixels, sur la même scène en 1920 × 1080, comparé au jeu sans shader (= 1). La mesure vient d'un banc d'essai **sans
carte graphique** (rendu logiciel llvmpipe) : elle compare les packs entre eux, elle ne dit pas combien d'images par seconde donnera une vraie carte.

| | Pixels | Sommets et jeu |
|---|---|---|
| Sans shader | 1 | 1 |
| Berskar, Ultra léger | 0,9 | 1,1 |
| **Berskar, Léger** | **2,0** | **1,8** |
| Berskar, Moyen | 2,3 | 1,9 |
| Berskar, Beau | 3,0 | 2,2 |
| MakeUp Ultra Fast 9.6c, réglages d'origine | 4,8 | 3,0 |
| Complementary Reimagined r5.9.3, réglages d'origine | 9,0 | 2,7 |

(Les deux autres packs n'ont été que lancés, comme repères : aucune ligne n'en vient.)

## Les mondes

| Dossier | Mondes |
|---|---|
| `world0` | la surface, et tout monde de mod qui a le ciel de la surface |
| `world-1`, `world1` | le Nether, l'End (son ciel est dessiné par le pack) |
| `planete` | les planètes de NTM Space qui ont un air (Duna, Eve, Laythe, Tekto) : la couleur vient de leur mod |
| `espace` | celles qui n'en ont pas, et l'orbite : ciel noir, soleil blanc, ombres dures |
| `ailleurs` | le reste, éclairé comme son mod l'a voulu |

## Avec les autres mods

Essayé dans le pack de mods complet de Berskar (88 mods) : Distant Horizons 3.3.3 (relief, eau et nuages lointains), Crankshaft 1.7.1, Create,
Create Aeronautics, NTM NEXT, NTM Space, Leafia, Onde de Choc, Applied Energistics 2, Book of Dragons, Twilight Forest.

Iris ne dessine que ce qu'il connaît. Trois mods du serveur ont été complétés pour cela :

- **Create Fly** 6.0.9-7 : les machines ;
- **Sable** (`aeronautics/sable`) : les véhicules ;
- **Berskar** : ses propres effets, les pipelines inconnus d'Iris, et un plantage de NTM quand une machine est dessinée sans Crankshaft.

Limite connue : le voile coloré de la lévitite d'Aeronautics ne s'affiche pas toujours sous un shader ; le bloc, si.

## Le code

- `shaders/programmes/` : le code, une seule fois ; `shaders/lib/` : ce qu'il partage.
- `shaders/world*/`, `planete/`, `espace/`, `ailleurs/` : écrits par `outils/genere.py`, ne pas les modifier à la main.
- `./construit.sh [dossier shaderpacks]` : range le pack dans `build/`.
- `python3 outils/genere.py <dossier de mods>` relève aussi les herbes et les fleurs des mods, pour qu'elles bougent au vent.

Licence MIT.
