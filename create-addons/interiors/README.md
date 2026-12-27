# Create: Interiors on NeoForge 26.2

Unofficial port of [Create: Interiors](https://github.com/aesefficio/CreateInteriorsMod) 0.6.1 to Minecraft 26.2 for the
Berskar server: chairs, floor chairs, cushions, a kelp seat, seatwood planks and tables on walls, for Create.
Please do not report problems of this port to the original authors.

| | |
|---|---|
| Origin | <https://github.com/aesefficio/CreateInteriorsMod>, branch `multiversion`, commit `1df2d53` |
| Authors | sudolev, rdh, © Aes Efficio. Logo by Luna, translations by AsseyGithub, rim4oo and other contributors |
| Licence | MIT, like the original (`LICENSE`, also in the jar) |
| Data, models and textures | from the published jar of 0.6.1 for 1.21.1 (MIT): the repository only generates them |
| Needs | NeoForge 26.2.0.93 or newer and the NeoForge version of Create Fly 6.0.9 |

The mod id is still `interiors`, with the same blocks, properties and entity: worlds and schematics of the original load.

## Building

    ./gradlew build

with a JDK 25. The jar is `build/libs/interiors-0.6.1+mc26.2.jar`, for the clients and the server. It is compiled against
Create Fly from Modrinth, or against the jar given by `create_jar` in `gradle.properties`.

## What changed

- The registration of Create Fly and NeoForge is used in place of Registrate.
- A mixin of the original which dyed the chairs is gone: they answer to dyes themselves, with the tags `c:dyes/<color>`.
- The seat of the big chairs is the entity `interiors:big_seat`. The original gave it the type of the seat of Create and raised
  those who sit on it twice on the server.
- Chairs and tables can stand in water. A mirrored chair has its armrest on the other side.
- The recipes of the kelp chairs, of the seatwood planks and of the table are read: they were in a folder the game does not use.
- The kelp floor chair has its own model in the inventory, and the models have no hidden side without texture any more.
- The texture `create:block/belt_offset` is not in Create Fly: it is cut out of its belt texture when the game starts.
- The seats stay on the moving structures of Sable.
- French translation.

## Left out

- The generators of the JSON files, and the versions for Fabric and Forge.
- As in the original, a display link shows no name for who sits on a kelp chair.
