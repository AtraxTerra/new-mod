# Berskar Vibrant

Un pack de shaders léger pour Minecraft 26.2, écrit de zéro pour le serveur Berskar : l'allure des « Vibrant Visuals » de Bedrock, sur la
version Java. Il se charge avec [Iris](https://modrinth.com/mod/iris) 1.11.4 ou plus récent. Essayé sur NeoForge 26.2.0.93.

C'est un pack à part de Berskar Léger (`shader-berskar`), dont il est parti : les deux peuvent rester installés, le choix se fait dans la
liste des packs.

- **Ombres en pixels** : le soleil et la lune éclairent chaque pixel de texture d'un seul tenant, sur les blocs, les créatures, les machines et
  les véhicules, quelle que soit la taille de la texture.
- **Lumière dans l'air** : les rayons passent entre les arbres et par les fenêtres, coupés par les vraies ombres ; faisceaux sous l'eau.
- **Eau** : fond plié par les vagues, turquoise près du bord et bleu nuit au large, reflets du ciel et du décor, motifs de lumière au fond.
- **Matières** : métaux, pierres polies et gemmes du jeu et des mods reflètent le ciel, le soleil et les torches, pixel par pixel.
- **Couleurs** : soleil doré, ombres fraîches, ciel pastel, nuits bleues. Le réglage « Allure » en propose de plus sages.
- Et aussi : ciel et brume accordés au biome et à l'heure, halo, vent dans les plantes, blocs lumineux, torche en main, lissage.

Installation et réglages : [LISEZMOI.txt](LISEZMOI.txt).

## Pourquoi il est léger

- L'image est éclairée du premier coup, sans images intermédiaires : une seule image de travail en pleine taille (32 bits par pixel),
  puis une seule passe finale qui fait à la fois le lissage, le halo, l'exposition et les couleurs.
- Tout ce qui ne change pas d'un pixel à l'autre (couleurs du ciel, de la lumière, de la brume) se calcule une fois par image, dans
  `shaders/shaders.properties`.
- Une ombre en pixels se lit en une seule fois : pas de flou à calculer. C'est ce qui paie l'eau et les matières.
- La carte d'ombres est plus fine près du joueur, ne contient que ce qui peut porter une ombre visible, et n'existe pas dans les mondes
  sans soleil.
- Le halo et la lumière dans l'air se calculent au quart de l'image : six prises par rayon.
- Les matières se reconnaissent au numéro du bloc : rien à lire en plus, et les autres blocs ne paient rien.

Temps de calcul des pixels, sur la même scène (un village au bord d'une rivière, 1280 × 720), comparé au jeu sans shader (= 1). La mesure vient d'un
banc d'essai **sans carte graphique** (rendu logiciel llvmpipe) : elle compare les packs entre eux, elle ne dit pas combien d'images par
seconde donnera une vraie carte.

| | Pixels |
|---|---|
| Sans shader | 1 |
| Berskar Vibrant, Ultra léger | 0,8 |
| **Berskar Vibrant, Léger** (d'origine) | **2,4** |
| Berskar Vibrant, Moyen | 2,9 |
| Berskar Vibrant, Beau | 3,4 |
| Berskar Léger 1.0, l'autre pack, réglages d'origine | 2,9 |
| MakeUp Ultra Fast 9.6c, réglages d'origine | 8,6 |
| Complementary Reimagined r5.9.3, réglages d'origine | 9,3 |

La mesure varie d'environ 10 % d'une fois à l'autre. L'allure (Vibrante ou Naturelle) ne change pas le coût.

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
- `python3 outils/genere.py <dossier de mods> <jar du client>` relève aussi les plantes (elles bougent au vent) et les blocs de métal ou de
  pierre polie (ils brillent), du jeu et des mods, d'après leur nom.

Licence MIT.
