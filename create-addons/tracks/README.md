# Create: Tracks+ on NeoForge 26.2

Unofficial port of [Create: Tracks+](https://modrinth.com/mod/create-tracks-plus) 1.0.6b7 to Minecraft 26.2 for the Berskar server: tank
tracks for the vehicles of Create: Aeronautics.
Please do not report problems of this port to the original authors.

| | |
|---|---|
| Origin | <https://modrinth.com/mod/create-tracks-plus>, version 1.0.6b7; its repository <https://github.com/ChiyahaRe/Create-Tracks-Plus> stops at 1.0.3 (commit `4e9d179`) |
| Authors | **ChiyahaRe**, after **Create: Tracks** by **qwxon** (<https://modrinth.com/mod/create-tracks>) |
| Licence | MIT, like both originals (`LICENSE`, also in the jar) |
| Models and textures | those of the original by qwxon and ChiyahaRe, see below |
| Idea | *Trackwork* by Endalion, whose files (all rights reserved) are not used |
| Suspension | drawn with the parts of *Create: Offroad* by the Creators of Aeronautics, whose wheel mount the code comes from (MIT) |
| Needs | NeoForge 26.2.0.93 or newer, the NeoForge version of Create Fly 6.0.9, Sable, Simulated and Offroad for 26.2 |

The mod id is still `tracks`, with the same blocks, items, properties and block entity data.

## Playing

1. Put **track mounts** side by side along the vehicle, all facing out.
2. Put a **track drive wheel** on the mounts at the ends and **suspension tracks** on the ones between: right click.
3. Turn a drive wheel from behind the mount: it pulls the whole track. Two tracks with their own speeds steer the vehicle.
   More speed is more force: a vehicle of 30 blocks climbs a slope of 26 degrees at 128 RPM, not at 64.
4. A redstone signal on top of a mount brakes it. A dye colours the track, a water bucket washes it.
5. The **suspension key** tunes the track: a click in the air changes the setting, a click on a mount changes its value, down when sneaking;
   holding the click shows a board. It also works on the wheel mounts of Offroad.
6. Sneaking, a click on the top of a mount hides it, and a click on its front hides the suspension.

The items are in the creative tab of Simulated, in their own section.

## Building

    ./gradlew build -Pmods_dir=<a mods folder>

with a JDK 25. The jar is `build/libs/create-tracks-plus-1.0.6b7+mc26.2.jar`, for the clients and the server.
It is compiled against the NeoForge jars of Create Fly, Simulated, Offroad and Sable in `mods_dir`.

## The images

`tools/assets.py` takes them over from the original. Some of its files are images of other mods, which are not free: they are read from
the mods the player has instead, for the same pixels in the game.

- The belt and the wrench are those of Create.
- The dyed belts are the belt of Create in other colours: the port only holds the tables of colours, the game makes the textures when it starts.
- The hub of the wheels and the back of the mounts are those of Offroad.

## What changed

- The belt is one closed band around the wheels. The original puts stretched pieces next to each other, with gaps on bumps.
- Corrected on the way:
  - a drive wheel in front of a step looked for its top in the wrong place unless the vehicle was headed south or east;
  - "Reset" gives back the values of a new mount, and "Bump Clearance" and "Bump Force" do something;
  - the redstone brake is read like the one of wheel mounts, so that dust on top of the mount works;
  - putting a wheel on a mount that already turns updates the stress;
  - a wheel of Offroad moved out or in is drawn where it is;
  - a short click with the suspension key on a mount is one step up, as it is one step down when sneaking.
- Hidden mounts don't collide with the ground, through the interface of Sable instead of a look at the call stack.

## Left out

- The screen to move the models by hand, a tool of the author, and the "All Position" setting, which had no effect.
- The bigger wheels are there but have no recipe and are not in the creative tab, as in the original.
