# Onde de Choc

Addon **non officiel** pour [NTM NEXT](https://modrinth.com/mod/ntm-next) (Minecraft 26.2, NeoForge 26.2.0.93 ou plus récent).
Il refait les effets des explosions de NTM. Il n'est ni fait ni approuvé par l'équipe de NTM NEXT : ne lui signalez pas les
défauts de cet addon.

Il se met **chez le joueur seulement**. Le serveur n'en a pas besoin, et les dégâts, les cratères et la radiation restent ceux
de NTM.

## Ce qui change

| Explosion | Effet |
|---|---|
| Charges, grenades, roquettes, obus, missiles | Éclair, boule de feu qui noircit, éclats qui traînent leur fumée, étincelles, poussière qui suit le relief et prend la couleur du sol, colonne de fumée |
| Dans l'eau | Gerbe blanche, sans feu |
| Bombes nucléaires, balefire, réacteurs | Champignon complet : boule de feu, anneau qui s'enroule, tige, vague de poussière, mur de l'onde de choc, vapeur par temps humide, cendre et braises |
| Champignons de Leafia (digamma, froid) et de NTM Space (antimatière) | Le même champignon, à leurs couleurs |
| Antimatière, schrabidium, solinium, IEM | Sphère de plasma qui enfle, s'effondre et lâche son onde |
| TNT, creepers, machines de NTM qui sautent | Comme les charges (réglable) |

Autour de l'explosion : la lumière du feu éclaire le terrain, l'onde déforme l'air, la caméra tremble quand elle arrive, et le
son arrive après l'image.

## Réglages

Menu Mods → Onde de Choc → Configuration, ou `config/ondedechoc-client.toml`.

| Réglage | Par défaut | Rôle |
|---|---|---|
| `qualite` | `HAUTE` | `BASSE`, `NORMALE`, `HAUTE`, `ULTRA` : nombre de bouffées et finesse du calcul |
| `explosions`, `nucleaire`, `energie`, `jeu` | oui | Quelles explosions sont refaites |
| `lumiere`, `onde`, `sons` | oui | Lueur sur le décor, déformation de l'air, sons ajoutés |
| `eclair` | 80 | Force de l'éblouissement, en % (0 en cas de sensibilité aux lumières vives) |
| `secousse` | 100 | Force des secousses, en % |
| `fumee` | 100 | Durée de la fumée, en % |

## Voir un effet sans rien casser

`/ondedechoc <effet> [taille]` le montre là où l'on regarde, chez soi seulement : `grenade`, `charge`, `obus`, `missile`,
`ogive`, `nucleaire`, `balefire`, `digamma`, `froid`, `antimatiere`, `eclat`, `schrabidium`, `solinium`, `arcenciel`, `iem`.
`/ondedechoc arret` efface les effets en cours, `/ondedechoc mesure` donne leur coût.

## Compatibilité

Essayé en jeu avec :

- NTM NEXT 1.0.5 (CrankShaft 1.7.1) et 1.1.0 (CrankShaft 1.7.2) ;
- Leafia 1.0.1 et NTM Space 1.0.2 : l'addon reprend le champignon et les sphères de Leafia, et laisse à NTM Space son explosion
  dans le vide ;
- Sodium 0.9.2, ImmediatelyFast 1.16.5, EntityCulling 1.12.1 ;
- Distant Horizons 3.3.3 : la fumée passe derrière son relief, l'éclair l'éclaire, et un champignon reste entier au bord du
  terrain chargé ;
- les moteurs OpenGL et Vulkan du jeu.

Non essayé : Iris et ses packs de shaders. Les essais ont été faits avec un rendu logiciel : le coût sur une vraie carte
graphique n'a pas été mesuré. Si le jeu ralentit pendant une explosion, baisser `qualite`.

Si la carte graphique refuse les shaders de l'addon, il se retire de lui-même et NTM reprend ses effets (le journal le dit).

## Comment c'est fait

Chaque effet est une fonction de son âge : rien ne s'accumule, et un joueur qui arrive au milieu d'une explosion la voit telle
qu'elle est. À chaque image, le décor est mesuré une fois (`decor`), puis les bouffées sont placées, triées et envoyées en un
seul dessin (`render/Renderer`). Le shader `puff` leur donne un relief, les éclaire par le soleil et par le feu, et les fond dans
le décor. La fumée est calculée à part, à la moitié de la définition de l'écran en qualité haute, puis posée sur l'image.

Aucune image n'est livrée : le relief de la fumée et les couleurs des feux sont calculés au lancement. Les sons sont fabriqués
par `tools/sons.py` (numpy et ffmpeg).

## Compiler

JDK 25 requis.

    ./gradlew build

Le jar est dans `build/libs/`.
