# Create x NTM NEXT

Makes Create and NTM NEXT work together on Minecraft 26.2 (NeoForge). Written for the Berskar server.

| | |
|---|---|
| Needs | NeoForge 26.2.0.93 or newer, NTM NEXT 1.0.5 or newer, and **build 6.0.9-3 or newer of the NeoForge version of Create Fly** (6.0.9-6 is better: a drill on a contraption could duplicate what did not fit in its chest): earlier builds counted fluids 81 times too much or too little between Create and other mods, and a deployer which broke a block could take a server down |
| Optional | [Create: Diesel Generators](../diesel/README.md) 1.3.16.1 or newer, Applied Energistics 2 (26.2.1-alpha), Steam 'n' Rails, the vehicles of Create: Aeronautics and the borehead of Create: Offroad |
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
- The cranes and pipes of NTM see the vaults and tanks of Create, and the engines and tanks of its addons.
- Canisters, tanks and barrels are filled by a spout and emptied by an item drain.

NTM's own rule stays: a tank or a barrel only takes the fluid it was set to with an identifier.

## Mining

NTM hides veins in the bedrock, which its large mining drill works for ever. The drills of Create work them too: the block stays, and each
extraction gives what the vein holds, bedrock ore included.

- **Which drills.** A mechanical drill set on the vein, or on a contraption, a train or a vehicle of Aeronautics which stands over it; and the
  borehead of Create: Offroad.
- **How fast.** 100 seconds for one extraction at 256 RPM on a vein of the first tier, half as long again for each tier above, and three
  times longer where NTM would ask for a drilling fluid. No bit is needed. A drill on a contraption at rest goes at the pace of 100 RPM.
- **Where it goes.** Into the inventory, the funnel or the belt against the drill, or against another drill of the same bank (up to 25); it waits
  there while it is full. Without any, it lies on the vein. On a contraption, into its storage.

## Create: Diesel Generators

Only when it is there. A bucket of diesel is worth the same in both mods: 1.37 million HE in a diesel generator of NTM, 6 144 SU for a thousand
seconds in a diesel engine.

- **Fuels.** The engines run on 28 fluids of NTM, from petroil to balefire fuel, each by the energy NTM gives it and by what its own diesel
  generator makes of its grade: kerosene is worth 3 712 SU in the small engine and 9 984 in the huge one, nitan 18 432 and 49 152. The gases and the
  heating oils only feed the burner, as in NTM. Alt shows the figures on any canister, tank or barrel.
- **The same fluids.** Diesel, gasoline, ethanol, crude oil, biodiesel (biofuel) and plant oil (sunflower oil) of one mod are those of the other, in
  the machines, the pipes and the recipes of both. A tank of NTM set by hand to one exact fluid stays strict.
- **Oil.** A pumpjack stands on an oil bubble, on the Earth or on the planets of NTM Space, and pumps about 33 000 mB a block of it, as a
  derrick would; its pipe may be the one a derrick left. The bubble dries up block by block, in its own chunk. The deposits of natural
  gas and of brine of NTM Space give their own fluid, and the oil of the bedrock never ends.
- **Heat.** Distillation towers and bulk fermenters work on the heaters of NTM (firebox, oven, fluid burner, electric heater...) as a basin
  does: heated from 10 000 TU in store, superheated from 200 000, and as many recipes at once as the store pays for, up to one for each block
  of their base. The burner of Diesel Generators heats the machines of NTM.
- **Chemicals.** The turret and the sprayer throw the fluids of NTM with the effects of its own chemical thrower. The fuels have to be lit.
- **By hand.** The hammer makes the plates of NTM out of ingots, the wire cutters eight fine wires out of a plate. Bitumen makes asphalt, and
  biomass ferments.
- **Trains.** The locomotives of Steam 'n' Rails burn the same 28 fluids.

## Contraptions, trains, vehicles and plans

- The big machines of NTM move with a contraption, turn with it and come back as they were, with what they hold. One face with glue is enough.
  Turned over by a bearing on a wall, they come off as items.
- They also work on the vehicles of Create: Aeronautics, and come back to the ground whole.
- A bomb or a charge of NTM on a vehicle goes off where the vehicle is. Any blast of NTM breaks the vehicles it reaches, and a nuclear
  fireball leaves nothing of them. Charges and mines do not go off any more when a contraption or a vehicle takes them or puts them down.
- A reactor put together out of single blocks (PWR, ICF, Chicago Pile) comes apart when a vehicle takes it: put it together again there.
- The airliner HBM Space can call down no longer takes the game of everybody around down when CrankShaft is there: NTM's own renderer draws
  the planes of its addons.
- Crates, barrels and tanks of NTM can be filled and emptied on the way, by a portable interface for instance. Pipes keep their fluid.
- A schematic holds whole machines: the schematicannon asks for one item each, and puts it down where all of it has room. The fluid of the
  pipes is not in a schematic: set it again with an identifier.
- The Soyuz launch pad is larger than what Create moves by default (`maxBlocksMoved`).

## Applied Energistics 2

Only when it is there.

- The **circuits** are printed by a deployer which holds the press of AE2, and keeps it, or by the circuit stamp in the presses of NTM. The
  **processors** come out of a mechanical press over a basin, or out of the soldering station of NTM: a printed circuit, printed silicon, redstone.
- The **fluix crystal** is mixed in a basin with water. The dusts of certus quartz, fluix, sky stone and ender pearls come out of the
  millstone of Create and the shredder of NTM. The silicon of NTM is silicon for AE2 too.
- A network of AE2 can be carried by a contraption or a vehicle and put down turned: its machines, its cables and the parts on them turn with
  it. AE2 leaves them as they were, and a storage bus let go of its chest.
- The alternator feeds an energy acceptor right against it, and any other machine which takes FE. The mechanical arm takes the machines of
  AE2, from the charger to the interface.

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

`config/create_ntm-server.toml`: the four rates above, the stress of the two machines and `bedrock_vein_hardness`, the pace of the drills on the veins of the
bedrock. Keep the motor above the alternator, or energy comes from nothing.

## Building

With a JDK 25, and the five mods (Create Fly, NTM NEXT, Applied Energistics 2, Create: Diesel Generators, CrankShaft) in a folder (`src/stubs` has the few
signatures of Sable which are used, they are not in the jar):

    ./gradlew build -Pmods_dir=<a folder of mods>

The jar is `build/libs/create-ntm-1.3.0+mc26.2.jar`. `python3 tools/models.py` writes the models again, `python3 tools/data.py` the recipes,
the loot tables and the tags, `python3 tools/diesel.py <jar of NTM NEXT>` what joins it to Diesel Generators.
