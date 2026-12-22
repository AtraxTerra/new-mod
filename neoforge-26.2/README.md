# Fapcraft – port NeoForge 26.2

Portage partiel du mod 1.12.2 situé à la racine du dépôt. Crédits : [CREDITS.md](../CREDITS.md). Licence : GPL-3.0.

## Compiler

JDK 25 requis. `./gradlew build` produit `build/libs/fapcraft-neoforge-26.2-<version>.jar`, GeckoLib inclus.
`./gradlew runClient` lance le jeu.

GeckoLib 5.5.8 (licence MIT) est fourni dans `libs-repo/`. Il a été compilé depuis
<https://github.com/bernie-g/geckolib>, branche `26.2`, commit `96e8d457`.

Les ressources sont générées depuis la version 1.12.2 : `python3 tools/convert_resources.py` (Pillow requis).
Ne pas modifier à la main `src/main/resources/assets` ni `src/main/resources/data`.

## Porté

- 11 personnages : modèles habillés, animations de base, sons de voix, butin, œufs d'apparition
- Compagnon (main vide) : clic droit pour recruter, puis attendre / suivre ; accroupi + clic droit pour renvoyer
- Suivi, téléportation, défense du joueur, soin progressif
- Apparition naturelle : slime (marais), abeille (forêt), Manglelie (Nether)
- Œuf de tribu, canne de Luna, potion et sa recette (effet sur les animaux), onglet créatif

## Pas encore porté

- Équipement et inventaire des compagnons, arc, état « à terre », point de retour
- Tribus de kobolds (couleurs, travaux, œufs), reine gobeline, combat et vol de Galath, pêche de Luna
- Lampe d'Allie, bâton de dragon, pièce de Galath, baguette
- Transformation du joueur, effet de la potion sur les villageois
- Structures et repaires, modèles personnalisés, commandes, configuration
- Slime sauvage, Pyrocynical

## Hors périmètre de ce portage

Scènes sexuelles, modèles nus et sons associés.
