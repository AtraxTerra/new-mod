# Create: Diesel Generators on NeoForge 26.2 (unofficial port)

Unofficial port of the official [Create: Diesel Generators](https://github.com/george8188625/Create-Diesel-Generators) 1.3.16 to
Minecraft 26.2, for the Berskar server: oil prospecting and pumpjacks, distillation and fermentation, the three diesel engines, the
chemical turret and sprayer, fueled tools, molds, cement and asphalt. Please do not report problems of this port to the original author.

| | |
|---|---|
| Origin | <https://github.com/george8188625/Create-Diesel-Generators>, branch `1.21.1`, commit `150ff6e` (1.3.16) |
| Author | George VI |
| Started from | [chaevsfe's port](https://github.com/chaevsfe/Create-Diesel-Generators) to Create Fly on Fabric |
| Licence | MIT (`LICENSE`); what the assets owe to Create and Minecraft is in `NOTICE`. Both are in the jar |
| Needs | NeoForge 26.2.0.93 or newer and the NeoForge version of Create Fly 6.0.9 |
| Optional | JEI, Sable and the vehicles of Create: Aeronautics, CC: Tweaked |
| Source of this port | `create-addons/diesel` in the repository AtraxTerra/new-mod |

It takes the place of `CreateDieselGenerators-1.3.15.3+neoforge-mc26.2.jar`: remove that one, both have the id `createdieselgenerators`.
Worlds, items and config files are kept.

## Building

    ./gradlew build -Pmods_dir=<a mods folder>

with a JDK 25 and git. The jar is `build/libs/create-diesel-generators-1.3.16+mc26.2.jar`, for the clients and the server.

The textures, models, sounds, scenes and texts are not in this repository: the build takes them from the official one, at the commit
above, then applies the changes of `src/main/patches`. `-Pupstream=<a checkout>` avoids the download.

It is compiled against the NeoForge jars of Create Fly, JEI and Sable in `mods_dir`. Each can also be given alone: `create_jar`,
`jei_jar`, `sable_jar`. The Create Fly of Modrinth is the one for Fabric and is not enough.
