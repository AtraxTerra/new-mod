# Extensions de Create pour NeoForge 26.2

Cinq portages **non officiels**, faits pour le serveur Berskar : les moteurs diesel, les blocs qu'il manquait en 26.2 pour poser les
constructions de la communauté de Create, et des chenilles pour les véhicules. Et un module écrit ici, qui fait marcher Create et NTM NEXT
ensemble. Ne signalez pas leurs défauts aux auteurs d'origine.

| Dossier | Ce que c'est | Origine | Licence |
|---|---|---|---|
| `diesel/` | **Create: Diesel Generators** 1.3.16, de George VI, à partir du portage de chaevsfe | [george8188625/Create-Diesel-Generators](https://github.com/george8188625/Create-Diesel-Generators), commit `150ff6e` ; [chaevsfe/Create-Diesel-Generators](https://github.com/chaevsfe/Create-Diesel-Generators) | MIT |
| `connected/` | **Create: Connected** 1.3.4, de Lysine | [hlysine/create_connected](https://github.com/hlysine/create_connected), commit `741c951` | AGPL-3.0 |
| `interiors/` | **Create: Interiors** 0.6.1, de sudolev, rdh et Aes Efficio | [aesefficio/CreateInteriorsMod](https://github.com/aesefficio/CreateInteriorsMod), commit `1df2d53` | MIT |
| `tracks/` | **Create: Tracks+** 1.0.6b7, de ChiyahaRe, d'après **Create: Tracks** de qwxon | [Modrinth](https://modrinth.com/mod/create-tracks-plus) ; [ChiyahaRe/Create-Tracks-Plus](https://github.com/ChiyahaRe/Create-Tracks-Plus), commit `4e9d179` | MIT |
| `copycats/` | un module de copycats **écrit ici**, à partir des anciens copycats de Create: Connected | le même dépôt de Lysine, commit `741c951` | AGPL-3.0 |
| `ntm/` | **Create x NTM NEXT** 1.2.1, **écrit ici** : courant et rotation, chaleur, engins, convoyeurs, afficheurs, recettes ; et Diesel Generators et AE2, s'ils sont là | ce dépôt | MIT |

*Create: Copycats+* (Lysine, Bennyboy1695, Redcat_XVIII) est sous droits réservés : il n'est ni porté ni repris. `copycats/` n'en a que les
noms des blocs et de leurs données, pour que les schémas faits avec lui se chargent. Retirez ce module si un Copycats+ officiel sort pour la 26.2.

Les chenilles ont les modèles et les textures de qwxon et de ChiyahaRe. L'idée vient de *Trackwork*, d'Endalion, dont les fichiers sont sous
droits réservés : aucun n'est repris. Le détail est dans [`tracks/README.md`](tracks/README.md).

Les textures, les modèles et les sons de `diesel/` ne sont pas ici : la compilation les prend dans le dépôt de l'officiel. Une partie vient de
Create et de Minecraft ; le détail est dans [`diesel/NOTICE`](diesel/NOTICE), et le portage dans [`diesel/README.md`](diesel/README.md).

`ntm/` n'a aucune texture : ses deux machines montrent celles de Create et de NTM NEXT, lues dans les mods du joueur. NTM NEXT est le portage par
movblock du *Nuclear Tech Mod* de HBM (The Bobcat et ses contributeurs), LGPL-3.0. Le détail est dans [`ntm/README.md`](ntm/README.md).

Create lui-même est l'œuvre des Creators of Create ; en 26.2, c'est Create Fly, de ZurrTum. Aucun de ses fichiers n'est copié ici.

## Installer

Les jars vont dans `mods/`, sur le serveur et chez chaque joueur, avec la version NeoForge de Create Fly 6.0.9 et NeoForge 26.2.0.93
ou plus récent. Chacun se passe des autres. Les chenilles demandent aussi Sable, Simulated et Offroad (dossier `aeronautics/`), dans leur
dernière version ; `ntm` demande NTM NEXT 1.0.5 ou plus récent, et Create Fly **6.0.9-3** ; `diesel` demande Create Fly **6.0.9-4**, et
remplace le `CreateDieselGenerators-1.3.15.3` d'avant.

## Compiler

JDK 25. `interiors` et `copycats` prennent Create Fly sur Modrinth ; `connected` et `tracks` ont besoin de sa version NeoForge, avec JEI,
Simulated, Offroad et Sable, dans un dossier de mods ; `diesel`, de sa version NeoForge, de JEI et de Sable ; `ntm`, de sa version NeoForge, de
NTM NEXT, d'Applied Energistics 2 et de `diesel`.

    cd copycats && ./gradlew build
    cd connected && ./gradlew build -Pmods_dir=<un dossier de mods>
    cd tracks && ./gradlew build -Pmods_dir=<un dossier de mods>
    cd diesel && ./gradlew build -Pmods_dir=<un dossier de mods>
    cd ntm && ./gradlew build -Pmods_dir=<un dossier de mods>

Le jar est dans `build/libs/` du module. `connected` et `copycats` font aussi un jar de sources, à donner avec le mod à qui le demande : c'est
leur licence (AGPL).

## Vérifié

- Serveur dédié et client avec les 80 mods du serveur : démarrage, entrée en jeu, aucune erreur venant de ces mods.
- Chaque bloc et chaque objet regardé en jeu : modèles, textures connectées, pièces qui tournent, icônes.
- Les 18 scènes d'explication (« ponder ») de Create: Connected, jouées jusqu'au bout, et ses écrans : décaleur et générateur d'impulsions
  séquencés, lien d'affichage d'une batterie, lunettes d'ingénieur.
- La construction *DUNE Ornithopter / Survival friendly* de Niko Beniko (createmod.com), posée en jeu : ses 113 blocs venant de ces mods sont là, à
  l'identique, avec les matières de leurs copycats.
- La même construction, posée puis imprimée avec le schéma de Create.
- Des véhicules à chenilles de 30 blocs : ligne droite, pivot sur place, frein au redstone, marche d'un bloc, côte de 26 degrés, chute, serveur
  arrêté et relancé pendant qu'ils roulent. Les seize teintures, le lavage, la clé de suspension sur les chenilles et sur les roues d'Offroad,
  les supports cachés, les recettes et la section créative.
- Create x NTM NEXT, mesuré en jeu : 198 machines de NTM sur 199 emportées par un engin, tournées, reposées et identiques à une machine qui n'a
  pas bougé (la 199e, le pas de tir Soyouz, dépasse la taille que Create déplace) ; six machines, leur contenu et leurs tuyaux sur un
  véhicule d'Aeronautics, à l'aller et au retour ; 16 000 mB partis et 16 000 mB arrivés, par les tuyaux de l'un ou de l'autre ; 250 HE pris par un moteur et
  160 rendus par un alternateur à pleine charge ; du charbon au courant par un foyer de NTM, une chaudière et une machine à vapeur de Create ;
  20 objets sur 20 d'un coffre-fort à l'autre par grues, convoyeurs et tapis ; 668 recettes de NTM lues par le mélangeur ; les écrans, les
  lunettes, l'afficheur, le bras et JEI, regardés avec un vrai client.
- Create: Diesel Generators, mesuré en jeu : les trois moteurs et leurs cinq carburants, la distillation, la fermentation, les chevalets, les outils
  et la tourelle ; chaque machine tournée par un engin, sur un véhicule à l'aller et au retour, et sur une locomotive ; un monde de la version
  d'avant rouvert à l'identique ; avec NTM NEXT, 28 carburants dans les moteurs, ses bulles de pétrole, ses foyers sous les tours, ses jets. La
  liste est dans [`diesel/README.md`](diesel/README.md).
- Create x NTM NEXT et Applied Energistics 2, mesuré en jeu : un réseau ME de six nœuds, tourné de 90, 180 et 270 degrés par un engin ou
  reposé tourné par un véhicule, garde ses six nœuds, son contenu et ses bus en face de leurs coffres ; les 23 recettes chargées, et chaque
  machine essayée (meule, déployeur, presse, mélangeur, broyeur, presse et station de soudure de NTM) ; 22 AE par tic d'un alternateur collé
  à un accepteur ; un cristal porté au chargeur par le bras.
