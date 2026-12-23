# MineColonies – portage non officiel NeoForge 26.2

Fork **non officiel** des mods de [LDTTeam](https://github.com/ldtteam), porté vers Minecraft 26.2 / NeoForge 26.2.
Il n'est ni maintenu ni approuvé par LDTTeam : ne leur signalez pas les bugs de ce portage.
Le travail de portage est réalisé avec l'aide d'une IA (Claude Code) ; LDTTeam décourage les contributions
générées par IA dans son propre dépôt (voir leur `AGENTS.md`).

## Origine des sources

| Module | Dépôt d'origine | Branche | Commit |
|---|---|---|---|
| `blockui` | ldtteam/BlockUI | `port/26` | `bc14ca5688c220f10fc93e7f759cde941fee994b` |
| `domum-ornamentum` | ldtteam/Domum-Ornamentum | `port/26.1` | `0e29cbb629ff6d07366236b8c070b03a67e507c5` |
| `structurize` | ldtteam/Structurize | `version/1.21` | `4748f223d18165a0f39dba9675daa062fff34137` |
| `minecolonies` | ldtteam/minecolonies | `version/1.21` | `d3c4576e841c518f99ebfa8b4f060ea44f75e060` |

## Licence

Le code est sous GPL-3.0, comme l'original (voir le fichier `LICENSE` de chaque module).

Les assets de MineColonies (`assets/minecolonies` : textures, modèles, sons, interfaces) sont
**« All Rights Reserved »** en amont. Ils ne sont **pas** inclus dans ce dépôt : la compilation les télécharge
depuis le dépôt officiel (environ 71 Mo) et les convertit au format 26.2 (`minecolonies/upstream-assets.gradle`).
**Le jar `minecolonies` obtenu contient donc ces assets et ne doit pas être redistribué sans l'accord de LDTTeam.**

## Compilation

JDK 25 requis.

    ./gradlew build

Les quatre jars à placer dans `mods/` sont `<module>/build/libs/<module>-26.2-0.1.0.jar`
(NeoForge 26.2.0.93 ou plus récent).

Avec un clone local de `ldtteam/minecolonies` au commit ci-dessus, le téléchargement est évité par
`-Pminecolonies_upstream=<chemin du clone>`.

Lancer le client de développement : `./gradlew :minecolonies:runClient`, le serveur : `./gradlew :minecolonies:runServer`

## État du portage

Vérifié automatiquement par `./gradlew test` :

- les quatre mods se chargent et s'enregistrent ;
- toutes les données (recettes, butins, tags, recherches, quêtes, etc.) se chargent sans erreur ni avertissement ;
- les 9 454 plans de bâtiments sont lus et convertis ;
- chaque objet a une définition et chaque bloc un `blockstate`.

Vérifié en jeu, avec un serveur dédié et un client sur la même machine (monde plat, style « Colonial ») :

- une colonie se fonde, se sauvegarde et se recharge après redémarrage du serveur ;
- les 51 types de bâtiments se posent avec leur structure ; les citoyens apparaissent, se déplacent, mangent
  et prennent chacun des métiers ;
- un constructeur bâtit la mairie du premier au dernier bloc (matériaux fournis automatiquement pour le test) ;
- un raid complet, jusqu'à la victoire ;
- environ 250 fenêtres, les écrans d'inventaire et de recettes, l'affichage de tous les objets et entités.

**Pas encore vérifié** : le son, plusieurs joueurs à la fois, les autres styles de bâtiments posés dans un monde,
les parties longues et l'ouverture d'un monde créé en 1.21.1. Faites une sauvegarde avant d'ouvrir un monde existant.

Non porté :

- intégrations JEI, JourneyMap et Dynamic Trees ;
- générateurs de données de MineColonies : les fichiers JSON générés en amont sont migrés par `tools/migrate_data.py` ;
- les œufs d'apparition utilisent une texture propre à ce portage, la texture teintable de Minecraft n'existant plus.

Déjà absents en amont : les sons des métiers `marksman` et `huscarl`, et les blocs du mod facultatif MultiPiston
utilisés par 41 plans.

## Outils

| Script | Rôle |
|---|---|
| `tools/migrate_data.py` | met les JSON de données 1.21.1 au format 26.2 |
| `tools/gen_item_definitions.py` | génère `assets/<mod>/items/*.json` |
| `tools/check_assets.py` | suit les modèles jusqu'aux textures et liste ce qui manque |
