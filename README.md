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
**« All Rights Reserved »** en amont. Ils ne sont **pas** inclus dans ce dépôt, et un jar qui les contient
ne doit pas être redistribué sans l'accord de LDTTeam.

## Compilation

JDK 25 requis.

    ./gradlew :blockui:build :domum-ornamentum:build
