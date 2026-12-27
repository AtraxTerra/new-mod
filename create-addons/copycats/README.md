# Copycats, version Berskar

Blocks of many shapes for Create on Minecraft 26.2, which take the look of any other full block.

**This is not Create: Copycats+.** It is an independent rewrite for the Berskar server: no code, model, texture or text comes
from that mod, which is all rights reserved. Only the names of the blocks, of their properties and of their data are the same,
so that schematics made with it can be loaded. Remove this mod if an official build of Create: Copycats+ for 26.2 comes out.

| | |
|---|---|
| Based on | the copycats of [Create: Connected](https://github.com/hlysine/create_connected) by Lysine, commit `741c951`: how stairs, fences, fence gates, walls and boards are cut, the item models of the older shapes, the beam, the vertical step, the board, the box and the catwalk |
| Everything else | written for this mod |
| Licence | GNU AGPL 3.0 with the additional terms of Create: Connected (`LICENSE`, also in the jar) |
| Sources | this folder, and `copycats-berskar-…-sources.jar` which is built with the mod: give both to those who ask |
| Needs | NeoForge 26.2.0.93 or newer and the NeoForge version of Create Fly 6.0.9. Works with Sable, Simulated and Aeronautics |

An empty copycat has the texture of the copycats of Create, which is read from Create itself.

## Building

    ./gradlew build

with a JDK 25. The jar is `build/libs/copycats-berskar-1.0.0+mc26.2.jar`, for the clients and the server. It is compiled against
Create Fly from Modrinth, or against the jar given by `create_jar` in `gradle.properties`.
`src/stubs` has the few signatures of Sable which are used when Sable is there. They are not in the jar.

`python3 tools/generate_resources.py` writes the models, recipes, tags, texts and weights again.

## Blocks

`block`, `slab`, `stairs`, `vertical_stairs`, `slope`, `vertical_slope`, `slope_layer`, `beam`, `vertical_step`, `slice`, `vertical_slice`,
`corner_slice`, `byte`, `byte_panel`, `half_panel`, `board`, `layer`, `half_layer`, `stacked_half_layer`, `vertical_half_layer`, `fence`,
`fence_gate`, `wall`, `trapdoor`, all named `copycats:copycat_…`, and the items `copycat_box` and `copycat_catwalk` which place several
boards. They are made of zinc ingots in a stonecutter, one ingot for about one whole block.

- A click with a block gives its look to the part which is clicked, another one turns it. The rules for the blocks are the ones
  of Create (`create:copycat_allow` and `create:copycat_deny`). The first part takes an item, the others with the same look are free.
- The wrench gives the block back. While sneaking, it removes a part, or the whole block when there is only one.
- A click with the same copycat adds a slab, a byte, a layer or a board, or makes a beam longer.
- A copycat is placed with the look of the block in the other hand.
- Sneaking with empty hands, a click connects the texture of a part to the ones around, or stops that. This is not for
  trapdoors and fence gates, which open.
- Slabs, bytes, byte panels and the three kinds of half layers have a look for each part.
- Light, sound, friction and hardness come from the blocks they look like.
- Contraptions of Create and structures of Sable move and turn them with their looks. Their weight for Sable follows their size.

## Differences and limits

- Not everything of Create: Copycats+ is here, only the blocks above.
- Checked with a real schematic: `byte`, `byte_panel`, `corner_slice`, `half_layer`, `layer`, `slab`, `slice`, `slope`, `slope_layer`,
  `stacked_half_layer`, `stairs`, `trapdoor`, `vertical_half_layer`, `vertical_stairs`. The properties of `block`, `beam`, `vertical_step`,
  `board`, `fence`, `fence_gate` and `wall` are the ones of Create: Connected. `vertical_slope` and `vertical_slice` (`facing`, `layers`) and
  `half_panel` (`facing`, `offset`) were in no schematic at hand: a property with another name would be ignored there.
- The corners of the vertical stairs are made when one is placed next to horizontal stairs. They do not change afterwards.
- A structure which is turned about a horizontal axis leaves a shape as it was if there is no such block (a slope on its side).
- The weight for Sable depends on the shape and not on the material.
- When a mod is removed, the copycats which look like one of its blocks become empty.
