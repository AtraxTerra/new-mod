# Extensions de Create pour NeoForge 26.2

Quatre portages **non officiels**, faits pour le serveur Berskar : les blocs qu'il manquait en 26.2 pour poser les constructions
de la communauté de Create, et des chenilles pour les véhicules. Ne signalez pas leurs défauts aux auteurs d'origine.

| Dossier | Ce que c'est | Origine | Licence |
|---|---|---|---|
| `connected/` | **Create: Connected** 1.3.4, de Lysine | [hlysine/create_connected](https://github.com/hlysine/create_connected), commit `741c951` | AGPL-3.0 |
| `interiors/` | **Create: Interiors** 0.6.1, de sudolev, rdh et Aes Efficio | [aesefficio/CreateInteriorsMod](https://github.com/aesefficio/CreateInteriorsMod), commit `1df2d53` | MIT |
| `tracks/` | **Create: Tracks+** 1.0.6b7, de ChiyahaRe, d'après **Create: Tracks** de qwxon | [Modrinth](https://modrinth.com/mod/create-tracks-plus) ; [ChiyahaRe/Create-Tracks-Plus](https://github.com/ChiyahaRe/Create-Tracks-Plus), commit `4e9d179` | MIT |
| `copycats/` | un module de copycats **écrit ici**, à partir des anciens copycats de Create: Connected | le même dépôt de Lysine, commit `741c951` | AGPL-3.0 |

*Create: Copycats+* (Lysine, Bennyboy1695, Redcat_XVIII) est sous droits réservés : il n'est ni porté ni repris. `copycats/` n'en a que les
noms des blocs et de leurs données, pour que les schémas faits avec lui se chargent. Retirez ce module si un Copycats+ officiel sort pour la 26.2.

Les chenilles ont les modèles et les textures de qwxon et de ChiyahaRe. L'idée vient de *Trackwork*, d'Endalion, dont les fichiers sont sous
droits réservés : aucun n'est repris. Le détail est dans [`tracks/README.md`](tracks/README.md).

Create lui-même est l'œuvre des Creators of Create ; en 26.2, c'est Create Fly, de ZurrTum. Aucun de ses fichiers n'est copié ici.

## Installer

Les quatre jars vont dans `mods/`, sur le serveur et chez chaque joueur, avec la version NeoForge de Create Fly 6.0.9 et NeoForge 26.2.0.93
ou plus récent. Chacun se passe des trois autres. Les chenilles demandent aussi Sable, Simulated et Offroad (dossier `aeronautics/`), dans leur
dernière version.

## Compiler

JDK 25. `interiors` et `copycats` prennent Create Fly sur Modrinth ; `connected` et `tracks` ont besoin de sa version NeoForge, avec JEI,
Simulated, Offroad et Sable, dans un dossier de mods.

    cd copycats && ./gradlew build
    cd connected && ./gradlew build -Pmods_dir=<un dossier de mods>
    cd tracks && ./gradlew build -Pmods_dir=<un dossier de mods>

Le jar est dans `build/libs/` du module. `connected` et `copycats` font aussi un jar de sources, à donner avec le mod à qui le demande : c'est
leur licence (AGPL).

## Vérifié

- Serveur dédié et client avec les 80 mods du serveur : démarrage, entrée en jeu, aucune erreur venant de ces quatre mods.
- Chaque bloc et chaque objet regardé en jeu : modèles, textures connectées, pièces qui tournent, icônes.
- Les 18 scènes d'explication (« ponder ») de Create: Connected, jouées jusqu'au bout, et ses écrans : décaleur et générateur d'impulsions
  séquencés, lien d'affichage d'une batterie, lunettes d'ingénieur.
- La construction *DUNE Ornithopter / Survival friendly* de Niko Beniko (createmod.com), posée en jeu : ses 113 blocs venant de ces mods sont là, à
  l'identique, avec les matières de leurs copycats.
- La même construction, posée puis imprimée avec le schéma de Create.
- Des véhicules à chenilles de 30 blocs : ligne droite, pivot sur place, frein au redstone, marche d'un bloc, côte de 26 degrés, chute, serveur
  arrêté et relancé pendant qu'ils roulent. Les seize teintures, le lavage, la clé de suspension sur les chenilles et sur les roues d'Offroad,
  les supports cachés, les recettes et la section créative.
