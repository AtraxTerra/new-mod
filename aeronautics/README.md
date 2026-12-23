# Create: Simulated, Aeronautics and Offroad on NeoForge 26.2

Unofficial port of [Simulated-Project](https://github.com/Creators-of-Aeronautics/Simulated-Project) 1.3.3
(commit `1080f2a`) and of the libraries it needs, from Minecraft 1.21.1 to 26.2.
Please do not report problems of this port to the original authors.

| Folder | Upstream | Licence |
|---|---|---|
| `sable/` | Sable 2.0.7, physics of moving blocks | PolyForm Shield 1.0.0 (`sable/LICENSE.md`) |
| `veil/` | Veil 4.6.0, reduced to its network, registration and platform parts, shipped inside Sable | LGPL-3.0 (`veil/LICENSE`) |
| `simulated/`, `aeronautics/`, `offroad/` | the three mods | code: MIT; images, models, sounds: All Rights Reserved (`LICENSE.md` of each) |

Needs NeoForge 26.2.0.93 or newer and the NeoForge version of Create Fly 6.0.9
([AtraxTerra/Mod-ported](https://github.com/AtraxTerra/Mod-ported)).

## Building

    ./gradlew :sable:jar :simulated:jar :aeronautics:jar :offroad:jar

with a JDK 25. The jars are in `<folder>/build/libs`; all four go into `mods/` of the clients and of the server.

The images, models and sounds are not in this repository: `gradle/assets.gradle` downloads them from the authors'
repository when building. The jars contain them, so do not publish the jars without the agreement of the authors.

## Other mods

- Blocks drawn by CrankShaft (HBM's Nuclear Tech Mod for instance) follow the moving structures; EntityCulling works.
- Left out, as they had no 26.2 version or were tied to the old renderer: ComputerCraft, JEI pages of these mods,
  compass mods, Sodium and Iris specific rendering, the sky light shadow option of Sable.
- Distant Horizons + CrankShaft + Create Fly stop drawing distant terrain with `Unknown target: 33006`. This happens
  without these mods too: `GlBufferType.fromTarget` of Create Fly does not know `GL_PARAMETER_BUFFER`.

`tools/` holds the scripts used to convert and check the sources.
