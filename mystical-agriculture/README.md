# Mystical Agriculture – portage non officiel NeoForge 26.2

Fork **non officiel** des mods de [BlakeBr0](https://github.com/BlakeBr0), porté de Minecraft 26.1 vers 26.2.
Il n'est ni maintenu ni approuvé par l'auteur : ne lui signalez pas les bugs de ce portage.

| Module | Dépôt d'origine | Branche | Commit |
|---|---|---|---|
| `mysticalagriculture` 9.0.12 | BlakeBr0/MysticalAgriculture | `26.1` | `c1597f2b879291f5e69b5096c972061476af95ff` |
| `cucumber` 9.0.8 (bibliothèque requise) | BlakeBr0/Cucumber | `26.1` | `4f284ff00b08c43fd0c6deb7c7e4785f1277c3ed` |

Licence MIT, comme l'original (`LICENSE` de chaque module).

## Compilation

JDK 25 requis.

    ./gradlew build

Les deux jars à placer dans `mods/`, côté client et côté serveur (NeoForge 26.2.0.95 ou plus récent) :

- `cucumber/build/libs/Cucumber-26.2-9.0.8.jar`
- `mysticalagriculture/build/libs/MysticalAgriculture-26.2-9.0.12.jar`

JEI est facultatif. Essais : `./gradlew :mysticalagriculture:runClient` et `:mysticalagriculture:runServer`.

## Différences avec l'original

- Adaptation à l'API 26.2 (rendu, recul des attaques, tags, critères).
- Le générateur de soulium ne fait plus planter le client : l'entité affichée reçoit un identifiant,
  et les monstres impossibles à créer en difficulté Paisible sont ignorés.
- Jade : intégration non compilée, faute de version connue pour 26.2.
- Almost Unified : appelé par réflexion, non testé.
- Le guide en jeu dépend de Patchouli, qui n'a pas de version 26.2 sur son dépôt Maven.
