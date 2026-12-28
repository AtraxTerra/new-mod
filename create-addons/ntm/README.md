# Create x NTM NEXT

Makes Create and NTM NEXT work together on Minecraft 26.2 (NeoForge). Written for the Berskar server.

| | |
|---|---|
| Needs | NeoForge 26.2.0.93 or newer, NTM NEXT 1.0.5 or newer, and **build 6.0.9-2 or newer of the NeoForge version of Create Fly**: earlier builds counted fluids 81 times too much or too little between Create and other mods, and hid the item vault from them |
| Where | on the server and on every client |
| Licence | MIT for this code (`LICENSE`, also in the jar) |
| Textures | none of its own: the two machines show textures of Create and of NTM NEXT, read from the mods the player has |

NTM NEXT is a port by movblock of HBM's Nuclear Tech Mod, by The Bobcat and its contributors (LGPL-3.0). Create is by the Creators of
Create, and Create Fly by ZurrTum. None of them is behind this addon: do not report its problems to them.

## Energy

One coal is worth the same in both mods: a heat level of a boiler (16 384 SU), 200 TU a tick and 200 HE a tick are the same power. Each of the
two machines loses a fifth of it, so no loop feeds itself.

| Machine | At 256 RPM | Notes |
|---|---|---|
| **Electric motor** | takes 250 HE a tick, bears 16 384 SU | The speed is set on its sides like a creative motor. It takes 10 % when nothing pulls on it, and more with the load. A redstone signal stops it |
| **Alternator** | takes 16 384 SU, makes 160 HE a tick | Less in proportion at a lower speed |

Both plug into the cables of NTM by every side except the shaft, and into FE cables at the rate of NTM (5 HE for 1 FE). Engineer's goggles show
what they draw and make. The radio of NTM can read them, and set the speed of a motor.

## Heat

- A **boiler of Create on a heater of NTM** (firebox, oven, fluid burner, electric heater...) is heated: one level for 200 TU a tick. The heat
  comes out through the middle of the top of the heater, so centre the tank on it.
- A **basin on a heater of NTM** is heated from 10 000 TU in store, and superheated from 200 000. A heated recipe takes 8 000 TU, a
  superheated one 16 000.
- A **Blaze Burner under a machine of NTM** gives 200 TU a tick, and 400 with a Blaze Cake. That is too much for a small Stirling engine,
  which breaks above 300, as it does in NTM.
- Rocket fuel and the balefire solid fuels of NTM make a Blaze Burner seethe.

## Items and fluids

- Funnels, chutes, arms, pipes and pumps of Create work on the machines of NTM. The mechanical arm takes any block of a big machine.
- A conveyor of NTM ends on a belt, a depot, a basin, a chute, a funnel... and items wait there while it is full. A belt ends on a conveyor.
- The cranes and pipes of NTM see the vaults and tanks of Create, and the engines and tanks of its addons: the diesel of NTM runs the engines
  of Create Diesel Generators through the pipes of NTM.
- Canisters, tanks and barrels are filled by a spout and emptied by an item drain.

NTM's own rule stays: a tank or a barrel only takes the fluid it was set to with an identifier.

## Contraptions, trains, vehicles and plans

- The big machines of NTM move with a contraption, turn with it and come back as they were, with what they hold. One face with glue is enough.
  Turned over by a bearing on a wall, they come off as items.
- They also work on the vehicles of Create: Aeronautics, and come back to the ground whole.
- Crates, barrels and tanks of NTM can be filled and emptied on the way, by a portable interface for instance. Pipes keep their fluid.
- A schematic holds whole machines: the schematicannon asks for one item each, and puts it down where all of it has room. The fluid of the
  pipes is not in a schematic: set it again with an identifier.
- The Soyuz launch pad is larger than what Create moves by default (`maxBlocksMoved`).

## Displays, recipes, radiation

- A display link on a machine of NTM shows its readings, all of them or one: heat of a reactor, charge of a battery, content of a tank,
  radiation at a Geiger counter...
- The mixer and the press of Create, and the factory gauges, know the shapeless recipes of NTM (668 of them): mixed powders, cement,
  fertilizer, nuclear fuels. When several fit what is in a basin, its filter chooses. Those which empty a canister or keep a tool stay on
  the crafting table.
- The press makes the plates of NTM, its briquettes, compressed biomass and graphite. Zinc goes through the shredder and the centrifuge, and brass
  through the press of NTM.
- Uranium in a package or in a toolbox radiates as in the hands. Not with the Leafia addon, which has its own radiation and does not look into
  containers, whatever they are.

## Settings

`config/create_ntm-server.toml`: the four rates above and the stress of the two machines. Keep the motor above the alternator, or energy comes
from nothing.

## Building

With a JDK 25, and the two mods in a folder (`src/stubs` has the few signatures of Sable which are used, they are not in the jar):

    ./gradlew build -Pmods_dir=<a folder of mods>

The jar is `build/libs/create-ntm-1.0.0+mc26.2.jar`. `python3 tools/models.py` writes the models again, `python3 tools/data.py` the recipes,
the loot tables and the tags.
