# Create: Connected on NeoForge 26.2 (unofficial port)

Unofficial port of [Create: Connected](https://github.com/hlysine/create_connected) 1.3.4 to Minecraft 26.2 for the Berskar
server: gearboxes, clutches, kinetic batteries and bridges, horizontal tanks, vertical vaults, linked buttons and levers,
a pulse generator, a dashboard... for Create.
Please do not report problems of this port to the original author.

| | |
|---|---|
| Origin | <https://github.com/hlysine/create_connected>, branch `main`, commit `741c951` |
| Author | Lysine, with the contributors on GitHub, the translators on Crowdin, the Create mod Discord and redditors |
| Licence | GNU AGPL v3 with the additional terms of the original (`LICENSE`, also in the jar) |
| Music | Kevin MacLeod (incompetech.com): "Casa Bossa Nova" and "Local Forecast - Elevator", [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) |
| Needs | NeoForge 26.2.0.93 or newer and the NeoForge version of Create Fly 6.0.9 |
| Source of this port | `create-addons/connected` in the repository AtraxTerra/new-mod |

As the licence asks, the name and the icon differ from the ones of the original. The mod id is still `create_connected`, with
the same blocks, properties and block entity data: worlds and schematics of the original load.

## Building

    ./gradlew build -Pmods_dir=<a mods folder>

with a JDK 25. The jar is `build/libs/create_connected-1.3.4+mc26.2.jar`, for the clients and the server.
The other one, `-sources`, holds the source code the licence asks to offer to whoever gets the mod.

It is compiled against the NeoForge jars of Create Fly, JEI, Simulated and Sable in `mods_dir`, whose default is in
`gradle.properties`. Each can also be given alone: `create_jar`, `jei_jar`, `simulated_jar`, `sable_jar`. The Create Fly of Modrinth
is the one for Fabric and is not enough. Players only need Create Fly, the other three are optional.

## What changed

- The registration of NeoForge and Create Fly is used in place of Registrate; the generated files of the original are kept,
  in the formats of 26.2. The structures of the ponder scenes went through Create Fly's converter for old data.
- What the original kept on both sides is split between common and client classes, as in Create Fly.
- Vessels, silos, access ports, bridges and brass chutes are seen by other mods through the item and fluid capabilities of 26.2.
- With Create: Diesel Generators, the silo has no recipe in the crafting grid: it is the one of the oil barrel. It is made from an item
  vault, as before.
- The config screen is the one of NeoForge. The files keep their names and values.
- New: the pale oak button can be linked.
- Corrected on the way: a battery without a network, or a disc taken out of a jukebox on a contraption, no longer stops the
  server; crank wheels keep their axis when a structure is rotated or mirrored, and use their own stress value; the filters
  of a bridge follow it when a wrench turns it; a clipboard with more than four lines can be put on a dashboard; empty folders
  of uploaded schematics are deleted.
- Deployers saved by an older Create (in a schematic, a world, or the ponder scenes of this mod) have an owner without a name,
  which stops the game with Create Fly 6.0.9: they are given one.

## Other mods

- Simulated: its throttle lever can be linked. Sable: wildcards respect the range of links on moving structures.
- Steam 'n' Rails: its version of the workstations on contraptions is used when it is there.
- JEI: features which are turned off in the config are hidden.

## Left out

- The old copycat blocks and what they need: Copycats+ has replaced them.
- The fan catalysts which only serve mods without a 26.2 version (Dragons Plus, Dreams & Desires, Garnished, Nuclear, More
  Catalysts, Shimmer, Nether Industry, Dye Depot): freezing, seething, sanding, enriched, ending, withering, chocolate and honey
  coating, exploding, resonance, sculking, purifying, transmutation, glooming, soul stripping and all the dyeing ones.
- The generators of the JSON files and the game tests.
- Mixins of the original which have no use here:
  `ManualApplicationRecipeMixin` and its option `applicationRemainingItemFix` (Create Fly gives the bucket back itself),
  `ItemUseOverridesMixin` (Create Fly has no such list, clicks are precise), `SubMenuConfigScreenMixin` (other config screen),
  `FluidTankBlockEntityMixin` and `ThrottleLeverBlockMixin` (done in the blocks of this mod), the accessors of the chute, the
  gearshift and its screen, and the two repairs of contraptions saved with silos by early versions of the mod.

## Known limits

- The blocks of the list above which a schematic or a world holds are lost.
- Placed from a structure file, a vessel keeps at most the fluid of one of its blocks, like the tank of Create.
- Sneaking with a block in the hand on a linked button or lever places the block, as on the ones of the game.
