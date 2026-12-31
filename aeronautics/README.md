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
  compass mods, Sodium specific rendering, the sky light shadow option of Sable.
- Iris (1.11.4 for 26.2): with a shader pack, moving structures are lit by the pack and cast their shadow. Their blocks are built
  in the vertex format of the packs and drawn with the pipelines of the moving blocks (`compatibility/iris`). The levitite overlay
  and the hot air of balloons keep their own shader, which a pack may cover.
- HBM's Nuclear Tech Mod works on moving structures: cables, pipes, foundry channels and pneumatic tubes join their
  networks, pipes keep their fluid, and machines that look for players or animals find them where they are.
- Book of Dragons and its library FAUNA Engine: creatures touch the ground again (with Sable none ever did, and a ridden
  dragon could not take off), roosts can be assembled, moved, cut in two and disassembled with their creatures, and
  creatures find the roosts of the structures around. Its attacks break and burn structures if its options allow it.
- Create's rails work on moving structures: they join the railway network once assembled, so stations, signals and trains
  can be used there. A train is assembled at a station of the structure; one already on the rails when the structure is
  assembled or taken apart derails.
- Steam 'n' Rails: the server starts (both mods changed the same method), its rails, couplers and bogies work on moving
  structures, conductors leave vents where they should and reach blocks when a player sees through them.
- Create Diesel Generators: the engines, tanks and machines keep working on moving structures, the chemical turret aims
  at what is around, and the shaft of a huge engine starts again after an assembly. The pumpjack stays on the ground, as
  it needs bedrock below.
- Riding any animal on a moving structure no longer kicks the player for flying when `allow-flight` is off.
- Lithium: its replacement of explosions is turned off, as explosions ignored moving structures with it.
- Tickets on chunks of a moving structure (`/forceload`, chunk loaders) are ignored: they made vanilla chunks load
  around it, and the server never stopped.
- Distant Horizons + CrankShaft stop drawing distant terrain with `Unknown target: 33006`, and a Create mixer can crash
  Flywheel, with a Create Fly older than the branch `fix/unknown-gl-buffer-target` of Mod-ported.

`tools/` holds the scripts used to convert and check the sources.
