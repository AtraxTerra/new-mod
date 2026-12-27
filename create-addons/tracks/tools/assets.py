#!/usr/bin/env python3
"""Takes the look of Create: Tracks+ over from its source, without the files that belong to others.

    python3 tools/assets.py <Create-Tracks-Plus> <Create Fly jar> <Offroad jar>

The models and textures of Create: Tracks+ are under the MIT licence, but some of its images are those of Create and of
Offroad, whose assets are not free. These are read from the mods the player has, which gives the same pixels:

- the belt and the wrench are the files of Create, one texture is a file of Offroad;
- the dyed belts are the belt of Create with other colours: only the tables of colours are kept, for the game to apply;
- the hub of the wheels is a part of the tire of Offroad: the faces that show it use the file of Offroad.

The files of Trackwork in the original (all rights reserved) are not used by it, nor here.
"""
import io
import json
import math
import pathlib
import sys
import zipfile

from PIL import Image

HERE = pathlib.Path(__file__).resolve().parent.parent
OUT = HERE / "src/main/resources/assets"
source = pathlib.Path(sys.argv[1]) / "src/main/resources"
create, offroad = zipfile.ZipFile(sys.argv[2]), zipfile.ZipFile(sys.argv[3])

BLOCK, ITEM = "tracks:block/tire_0", "tracks:item/tracks_wrench_texture"
OFFROAD_TIRE = "offroad:block/tire/tire_0"
DYES = {"lime": "light_green"}
NAMES = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
         "blue", "brown", "green", "red", "black")


def image(data):
    return Image.open(io.BytesIO(data)).convert("RGBA")


def original(path):
    return image((source / "assets/tracks/textures" / path).read_bytes())


def read_json(path):
    return json.loads((source / path).read_text("utf-8-sig"))


def write_json(path, value):
    file = OUT / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(value, indent=2) + "\n")


def write_image(path, picture):
    file = OUT / path
    file.parent.mkdir(parents=True, exist_ok=True)
    picture.save(file, optimize=True)


def same(ours, theirs):
    assert ours.size == theirs.size and ours.tobytes() == theirs.tobytes()


def compact(value, level=0):
    """The way Blockbench writes models: one line for each face"""
    pad = "\t" * (level + 1)
    if isinstance(value, dict) and value and (level < 3 and not {"uv", "axis", "scale"} & set(value)):
        return "{\n" + ",\n".join(f"{pad}{json.dumps(k)}: {compact(v, level + 1)}" for k, v in value.items()) + "\n" + pad[:-1] + "}"
    if isinstance(value, dict) and set(value) <= {"north", "east", "south", "west", "up", "down"} and value:
        return "{\n" + ",\n".join(f"{pad}{json.dumps(k)}: {json.dumps(v)}" for k, v in value.items()) + "\n" + pad[:-1] + "}"
    if isinstance(value, list) and value and isinstance(value[0], dict):
        return "[\n" + ",\n".join(pad + compact(v, level + 1) for v in value) + "\n" + pad[:-1] + "]"
    return json.dumps(value)


def write_model(path, model):
    file = OUT / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(compact(model) + "\n")


# ---- the files of Create and of Offroad, which are only referred to ----
belt = image(create.read("assets/create/textures/block/belt_scroll.png"))
same(original("block/belt_scroll.png"), belt)
same(original("item/tracks_wrench_texture.png"), image(create.read("assets/create/textures/item/wrench.png")))
same(original("block/suspension_mount.png"),
     image(offroad.read("assets/offroad/textures/block/custom_break_particles/suspension_mount.png")))

# ---- the dyed belts ----
colours = sorted(set(belt.getdata()))
key = Image.new("RGBA", (len(colours), 1))
key.putdata(colours)
write_image("tracks/textures/palettes/belt.png", key)
for name in NAMES:
    dyed = original(f"block/belt_{DYES.get(name, name)}_scroll.png")
    table = {}
    for plain, colour in zip(belt.getdata(), dyed.getdata()):
        assert table.setdefault(plain, colour) == colour, name
    palette = Image.new("RGBA", key.size)
    palette.putdata([table[c] for c in colours])
    write_image(f"tracks/textures/palettes/belt_{name}.png", palette)
write_json("minecraft/atlases/blocks.json", {"sources": [
    {"type": "minecraft:paletted_permutations", "textures": ["create:block/belt_scroll"], "palette_key": "tracks:palettes/belt",
     "permutations": {f"tracks_{name}": f"tracks:palettes/belt_{name}" for name in NAMES}}]})

# ---- the wheels ----
tire = original("block/tire_0.png")
theirs = image(offroad.read("assets/offroad/textures/block/tire/tire_0.png"))
kept = set()


def pixels(uv):
    (left, right), (top, bottom) = sorted((uv[0] * 2, uv[2] * 2)), sorted((uv[1] * 2, uv[3] * 2))
    return [(x, y) for x in range(math.floor(left + 0.01), math.ceil(right - 0.01))
            for y in range(math.floor(top + 0.01), math.ceil(bottom - 0.01))]


for name in ("wheels", "cogs"):
    model = read_json(f"assets/tracks/models/block/{name}.json")
    slot = next(k for k, v in model["textures"].items() if v == BLOCK and k != "particle")
    borrowed = False
    for element in model["elements"]:
        for face in element["faces"].values():
            if face["texture"] != "#" + slot:
                continue
            area = pixels(face["uv"])
            if all(tire.getpixel(p) == theirs.getpixel(p) for p in area):
                face["texture"], borrowed = "#hub", True
            else:
                kept.update(area)
    if borrowed:
        model["textures"]["hub"] = OFFROAD_TIRE
    model.pop("groups", None)
    write_model(f"tracks/models/block/{name}.json", model)
for x in range(tire.width):
    for y in range(tire.height):
        if (x, y) not in kept:
            tire.putpixel((x, y), (0, 0, 0, 0))
write_image("tracks/textures/block/tire_0.png", tire)

# ---- the mount of a suspension wheel: the one of Offroad, without the hole for the shaft at the back ----
mount = read_json("assets/tracks/models/block/suspension_mount.json")
known = [(e["from"], e["to"]) for e in json.loads(offroad.read("assets/offroad/models/block/wheel_mount/block.json"))["elements"]]
back = [e for e in mount["elements"] if (e["from"], e["to"]) not in known]
assert len(back) == 1
back[0]["faces"] = {"south": back[0]["faces"]["south"]}
textures = {back[0]["faces"]["south"]["texture"][1:]: None}
write_model("tracks/models/block/suspension_mount.json", {
    "textures": {k: mount["textures"][k] for k in textures} | {"particle": "offroad:block/custom_break_particles/suspension_mount"},
    "elements": back})

# ---- the items ----
wrench = read_json("assets/tracks/models/item/suspension_key.json")
wrench["textures"] = {k: "create:item/wrench" if v == ITEM else v for k, v in wrench["textures"].items()}
wrench.pop("groups", None)
write_model("tracks/models/item/suspension_key.json", wrench)
write_image("tracks/textures/item/tracks_wrench.png", original("item/tracks_wrench.png"))
for size in ("small_", "", "large_"):
    for name in ("suspension_track", "track_drive_wheel"):
        write_model(f"tracks/models/item/{size}{name}.json", read_json(f"assets/tracks/models/item/{size}{name}.json"))
write_model("tracks/models/item/track_mount.json", read_json("assets/tracks/models/item/track_mount.json"))
for item in ("small_suspension_track", "suspension_track", "large_suspension_track", "small_track_drive_wheel",
             "track_drive_wheel", "large_track_drive_wheel", "suspension_key", "track_mount"):
    write_json(f"tracks/items/{item}.json", {"model": {"type": "minecraft:model", "model": f"tracks:item/{item}"}})

# ---- the section of the creative tab ----
write_image("tracks/textures/gui/sprites/tracks.png", original("gui/sprites/tracks.png"))
write_json("tracks/textures/gui/sprites/tracks.png.mcmeta", read_json("assets/tracks/textures/gui/sprites/tracks.png.mcmeta"))
write_json("tracks/simulated/sections/tracks.json", read_json("assets/tracks/simulated/sections/tracks.json"))
for alias in ("suspension", "tracks"):
    write_json(f"tracks/simulated/search_aliases/{alias}.json", read_json(f"assets/tracks/simulated/search_aliases/{alias}.json"))

icon = image((source / "icon.png").read_bytes())
icon = icon.crop(icon.getbbox())
side = max(icon.size)
square = Image.new("RGBA", (side, side))
square.paste(icon, ((side - icon.width) // 2, (side - icon.height) // 2))
square.resize((256, 256), Image.LANCZOS).save(HERE / "src/main/resources/tracks_icon.png", optimize=True)
print("tire_0:", len(kept), "pixels of its own;", len(colours), "colours in the belt of Create")
