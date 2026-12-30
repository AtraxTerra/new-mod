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
| Needs | NeoForge 26.2.0.93 or newer and **build 6.0.9-4 or newer of the NeoForge version of Create Fly**: with an earlier one, opening a filter disconnects the player |
| Where | on the server and on every client |
| Source of this port | `create-addons/diesel` in the repository AtraxTerra/new-mod |

It takes the place of `CreateDieselGenerators-1.3.15.3+neoforge-mc26.2.jar`: remove that one, both have the id `createdieselgenerators`.
Worlds, items and config files are kept.

## With other mods

Nothing to set up; each only matters when the mod is there.

| Mod | What works |
|---|---|
| NTM NEXT | With [Create x NTM NEXT](../ntm/README.md) 1.2.0 or newer: its oil bubbles, its fuels, its heaters and burners, its fluids in the turret and the sprayer, its plates and wires |
| Steam 'n' Rails | Its trains burn the five fuels, from its fuel tank: 1 200 ticks of driving for 100 mB of diesel, 800 for gasoline and biodiesel, 400 for ethanol and plant oil. Its semaphores stand on the andesite girder |
| Create: Aeronautics, Sable | Every block works on a vehicle and comes back to the ground as it was, the multiblocks too. The turret aims and fires from a vehicle |
| Applied Energistics 2, and any mod with pipes | They fill and empty the barrels, tanks, engines, canisters, tools and buckets, by the capabilities of NeoForge |
| CC: Tweaked | The chemical turret is a peripheral, `CDG_ChemicalTurret`, with the five functions of the official mod |
| JEI | Eight categories, and the fuels of the engines |
| Protected land | The flames and the fluids of a turret or of a sprayer do nothing where the one who shoots may not build, and a turret alone sets no fire there |

KubeJS, Strut Your Stuff and Every Compat, which the official mod works with, have no version for NeoForge 26.2. What KubeJS scripts could
change is open to mods instead, in `com.jesz.createdieselgenerators.api`: `OilAmountEvent` (the oil of a chunk), `PumpjackStrokeEvent` (a
pumpjack over something else than its own oil, and the fluid it lifts then: natural gas, brine...) and `HeatSources` (another heater than the blaze burner). The truss strut of Strut Your
Stuff is the only block which is missing.

## What differs from the official mod

- The lever of a **huge engine** counts once. It counts twice in the official mod: at half throttle, the engine has a quarter of its stress.
- **Plant oil** also comes out of the mixer, and not only of the press.
- The fuel statistics (Alt) are shown on **everything which holds a fuel**, the containers of other mods too, and not only on buckets.
- The sprayers, the lighter and the canister can be filled and emptied by other mods.
- `/cdg oil locate` looks around, the nearest chunk first, and without stopping the server. The official one looks at 441 chunks due
  north, never at the one you stand in, and the server waits for it (6 seconds measured).
- The French translation is complete.

Everything else is meant to be the same: if something is not, it is a defect of this port.

## Building

    ./gradlew build -Pmods_dir=<a mods folder>

with a JDK 25 and git. The jar is `build/libs/create-diesel-generators-1.3.16.1+mc26.2.jar`, for the clients and the server.

The textures, models, sounds, scenes and texts are not in this repository: the build takes them from the official one, at the commit
above, then applies the changes of `src/main/patches`. `-Pupstream=<a checkout>` avoids the download.

It is compiled against the NeoForge jars of Create Fly, JEI and Sable in `mods_dir`. Each can also be given alone: `create_jar`,
`jei_jar`, `sable_jar`. The Create Fly of Modrinth is the one for Fabric and is not enough.

## Checked

On dedicated servers and with real clients, alone, with NTM NEXT, with Create: Aeronautics, and with the 82 mods of the Berskar server.

- Speed, stress and consumption of the three engines with the five fuels, the modular one alone and in a row of four, the turbocharger, the
  silencer and the lever, measured in game.
- Distillation towers, fermenters, covered basins, presses with their molds, mixers, spouts, and pumpjacks with both cranks, on a chunk which
  runs dry and on one which does not.
- The tools through a player's hand, the turret alone, on redstone and served by a villager, with its filter and its lighter.
- Every machine turned by a contraption, on a vehicle there and back, and a locomotive which leaves, comes back to its station and is taken
  apart: same blocks, same contents, nothing on the ground. The engine of the locomotive is heard, higher as it speeds up.
- A world made with version 1.3.15.3, opened again: same machines, same contents, same amounts of oil.
- The 59 items, the blocks, the eight categories of JEI, the 15 ponder scenes, the goggles, the settings and the entity filter, looked at in
  game, in French.
