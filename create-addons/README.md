# Extensions de Create pour NeoForge 26.2

Trois portages **non officiels**, faits pour le serveur Berskar : les blocs qu'il manquait en 26.2 pour poser les constructions
de la communauté de Create. Ne signalez pas leurs défauts aux auteurs d'origine.

| Dossier | Ce que c'est | Origine | Licence |
|---|---|---|---|
| `connected/` | **Create: Connected** 1.3.4, de Lysine | [hlysine/create_connected](https://github.com/hlysine/create_connected), commit `741c951` | AGPL-3.0 |
| `interiors/` | **Create: Interiors** 0.6.1, de sudolev, rdh et Aes Efficio | [aesefficio/CreateInteriorsMod](https://github.com/aesefficio/CreateInteriorsMod), commit `1df2d53` | MIT |
| `copycats/` | un module de copycats **écrit ici**, à partir des anciens copycats de Create: Connected | le même dépôt de Lysine, commit `741c951` | AGPL-3.0 |

*Create: Copycats+* (Lysine, Bennyboy1695, Redcat_XVIII) est sous droits réservés : il n'est ni porté ni repris. `copycats/` n'en a que les
noms des blocs et de leurs données, pour que les schémas faits avec lui se chargent. Retirez ce module si un Copycats+ officiel sort pour la 26.2.

Create lui-même est l'œuvre des Creators of Create ; en 26.2, c'est Create Fly, de ZurrTum. Aucun de ses fichiers n'est copié ici.

## Installer

Les trois jars vont dans `mods/`, sur le serveur et chez chaque joueur, avec la version NeoForge de Create Fly 6.0.9 et NeoForge 26.2.0.93
ou plus récent. Chacun se passe des deux autres.

## Compiler

JDK 25. Create Fly et les autres mods qu'il faut pour compiler viennent de Modrinth.

    cd copycats && ./gradlew build

Le jar est dans `build/libs/` du module. `copycats` fait aussi un jar de sources, à donner avec le mod à qui le demande : c'est sa licence.

## Vérifié

- Serveur dédié et client avec les 79 mods du serveur : démarrage, entrée en jeu, aucune erreur venant de ces trois mods.
- Chaque bloc et chaque objet regardé en jeu : modèles, textures connectées, pièces qui tournent, icônes.
- La construction *DUNE Ornithopter / Survival friendly* de Niko Beniko (createmod.com), posée en jeu : ses 113 blocs venant de ces mods sont là, à
  l'identique, avec les matières de leurs copycats.
