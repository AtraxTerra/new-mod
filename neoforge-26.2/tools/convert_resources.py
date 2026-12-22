#!/usr/bin/env python3
"""Convert the 1.12.2 resources to the 26.2 layout. Re-runnable.

The port covers the companion side of the mod only: sex scenes, nude models,
explicit bones and scene audio are left out here. Kobold and goblin, which had
no clothing, get an outfit baked into their texture.

Ogg sounds are not copied: build.gradle reads them from the 1.12.2 tree.
Structures are not converted yet.
"""
import json, re, shutil, struct, zlib
from pathlib import Path

from PIL import Image, ImageChops  # pip install pillow

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "src/main/resources/assets/sexmod"
OUT = ROOT / "neoforge-26.2/src/main/resources"
ASSETS, DATA = OUT / "assets/sexmod", OUT / "data/sexmod"
# girl id -> (1.12.2 asset folder, model file); clothed variant where one exists.
GIRLS = {
    "jenny": ("jenny", "jennydressed"), "ellie": ("ellie", "dressed"), "bia": ("bia", "biadressed"),
    "slime": ("slime", "dressed"), "bee": ("bee", "bee"), "luna": ("cat", "cat"),
    "allie": ("allie", "allie"), "kobold": ("kobold", "kobold"), "goblin": ("goblin", "goblin"),
    "galath": ("galath", "galath"), "manglelie": ("manglelie", "manglelie"),
}
DROP_BONES = re.compile(r"(steve|vagina|futa|fuckhole|asshole|nipple[LR]?|cum|creampie\w*|cock\w*|ball[LR]|boobPrevi\w*|armor\w*)\d*")
# Runtime-only parts and all but one of the overlapping customisation variants.
DROP_PER_GIRL = {
    "galath": r"coin",
    "goblin": r"hair[1-5]|variant(2|11|22|56|12|13|16|14|4|5)|vairant[23]|crown\d*|preggy|tounge",
    "kobold": r"horn[UD][LR][1-7]|crown|backpack|tailpack|egg|tounge",
}
# 1.12.2 tinted greyscale textures per bone; here each tint is a layer stacked in the texture.
CLOTH = (112, 72, 48)
TINTS = {  # girl: [(bone regex, colour)], first match wins, untinted otherwise
    "goblin": [(r"torso|boob\w*|hip|cheek[LR]|Leg[LR]", CLOTH), (r"band\d*", (241, 69, 49)),
               (r"eyeColor2?", (243, 247, 0)), (r"hair\d*|lash[LR]|closed[LR]|brow[LR]", (103, 39, 123)),
               (r"head|nose|neck|arm[LR]|lowerArm[LR]|shin[LR]|ear[LR]|vairant\d?|variant\d*", (160, 183, 135))],
    "kobold": [(r"torso[LR]|boob[LR]|layer|hip|side[LR]|cheek\w*|innerCheek\w*|midSection[LR]|gay[LR]|assholeCoverUp2?|frecklesH\w*", CLOTH),
               (r"iris[LR]", (100, 163, 206)),
               (r"frontNeck|layer2|down\d?|hornD[LR]3S", (246, 188, 96)),
               (r"neck|head|snout|leg[LR]|shin[LR]|toes[LR]|knee[LR]|curves[LR]|arm[LR]|lowerArm[LR]|ellbow[LR]|hornU[LR]|tail\d?|hornD\w*|frecklesA\w*", (196, 148, 207))],
}
LAYER_PX = 1024
KEEP_ANIMS = {"idle", "idle2", "walk", "fastwalk", "backwards_walk", "run", "running", "sit", "fly", "fly2",
              "idle_flying", "attack", "attack0", "attack1", "attack2", "bowcharge", "blink", "null"}
KEEP_SOUNDS = {"giggle", "huh", "sigh", "hmph", "sadoh", "sad", "hey", "heymaster", "master", "yep", "interested",
               "cutenya", "singing", "owo", "dialog", "scawy", "flap", "jump", "eat", "slide", "belljingle",
               "shatter", "weoweo", "beew", "pyro"}
KEEP_LANG = re.compile(r"(entity|item|block|effect)\.")
# Egg colours from the 1.12.2 ModEntities; the last two had no egg there.
EGGS = {"jenny": (3286592, 12655237), "ellie": (1447446, 9961472), "slime": (13167780, 8244330),
        "bia": (7488816, 7254603), "bee": (16701032, 4400155), "luna": (7881787, 7940422),
        "goblin": (39424, 19456), "galath": (16711680, 3342336), "manglelie": (16382457, 8485574),
        "allie": (15844367, 8073150), "kobold": (4674237, 12632256)}
PORTED_ITEMS = {"tribe_egg", "luna_rod"}
KEY_PREFIX = {"entity": "entity.sexmod.", "item": "item.sexmod.", "tile": "block.sexmod."}


def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def load(path):
    text = re.sub(r",(\s*[}\]])", r"\1", path.read_text(encoding="utf-8-sig"))
    return json.loads(text)


def lang_key(key):
    m = re.fullmatch(r"(entity|item|tile)\.(\w+)\.name", key)
    if m:
        return KEY_PREFIX[m[1]] + m[2]
    m = re.fullmatch(r"(potion|splash_potion|lingering_potion|tipped_arrow)\.effect\.(\w+)", key)
    if m:
        return f"item.minecraft.{m[1]}.effect.{m[2]}"
    if key.startswith("effect."):
        return "effect.sexmod." + key[7:]
    return key


def langs():
    for f in sorted((SRC / "lang").glob("*.lang")):
        out = {}
        for line in f.read_text(encoding="utf-8-sig").splitlines():
            if "=" in line and not line.lstrip().startswith("#"):
                k, v = line.split("=", 1)
                k = lang_key(k.strip())
                if KEEP_LANG.match(k):
                    out[k] = v
        for girl in GIRLS:
            name = out.setdefault(f"entity.sexmod.{girl}", girl.capitalize())
            out[f"item.sexmod.{girl}_spawn_egg"] = f"{name} Spawn Egg" if f.stem != "fr_fr" else f"Œuf d'apparition : {name}"
        out["itemGroup.sexmod"] = "Fapcraft"
        dump(ASSETS / "lang" / (f.stem + ".json"), out)


def models():
    for f in sorted((SRC / "models/item").glob("*.json")):
        name, m = f.stem, load(f)
        if name not in PORTED_ITEMS:
            continue
        for junk in ("credit", "texture_size", "forge_marker", "defaults"):
            m.pop(junk, None)
        if m.get("parent") == "builtin/entity":  # removed from the game
            del m["parent"]
        elif "parent" in m:
            m["parent"] = "minecraft:" + m["parent"]
        if "textures" in m:
            m["textures"] = {"layer0": f"sexmod:item/{name}"}
        dump(ASSETS / "models/item" / f.name, m)
    dump(ASSETS / "items/tribe_egg.json", {"model": {"type": "minecraft:model", "model": "sexmod:item/tribe_egg"}})
    dump(ASSETS / "items/luna_rod.json", {"model": {"type": "minecraft:model", "model": "minecraft:item/fishing_rod"}})
    for girl, colors in EGGS.items():
        name = girl + "_spawn_egg"
        egg_png(ASSETS / "textures/item" / (name + ".png"), *colors)
        dump(ASSETS / "models/item" / (name + ".json"),
             {"parent": "minecraft:item/generated", "textures": {"layer0": f"sexmod:item/{name}"}})
        dump(ASSETS / "items" / (name + ".json"), {"model": {"type": "minecraft:model", "model": f"sexmod:item/{name}"}})


def egg_png(path, base, spots):
    """Draw a 16x16 two-colour egg."""
    rows = []
    for y in range(16):
        row = b"\0"
        for x in range(16):
            dx, dy = (x - 7.5) / 5.2, (y - 8.5) / (7 if y < 8.5 else 6)
            r = dx * dx + dy * dy
            if r > 1:
                row += b"\0\0\0\0"
                continue
            c = spots if (x * 5 + y * 3) % 11 < 3 else base
            shade = 0.6 if r > 0.75 else 1.0
            row += bytes(int((c >> n & 255) * shade) for n in (16, 8, 0)) + b"\xff"
        rows.append(row)
    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(b"".join(rows), 9)) + chunk(b"IEND", b""))


def recipes():
    for f in sorted((SRC / "recipes").glob("*.json")):
        r = load(f)
        r["key"] = {k: v["item"] for k, v in r["key"].items()}
        name = r["result"]["item"].split(":")[1]
        if name not in PORTED_ITEMS:
            continue
        r["result"] = {"id": r["result"]["item"], "count": 1}
        dump(DATA / "recipe" / (name + ".json"), r)


def loot():
    for f in sorted((SRC / "loot_tables").glob("*.json")):
        t = load(f)
        for pool in t["pools"]:
            pool.pop("name", None)
            for e in pool["entries"]:
                e["type"] = "minecraft:item"
                for fn in e.get("functions", []):
                    fn["function"] = "minecraft:" + fn["function"]
                    fn["count"] = {"type": "minecraft:uniform", **fn["count"]}
        dump(DATA / "loot_table/entities" / f.name, {"type": "minecraft:entity", **t})


def fix_values(node, key=None):
    """Zero the easing names and NaN that upstream keyframes hold in place of numbers."""
    if isinstance(node, dict):
        return {k: fix_values(v, k) for k, v in node.items()}
    if isinstance(node, list):
        return [fix_values(v, key) for v in node]
    if isinstance(node, str) and key != "easing" and re.search(r"NaN|\bease", node):
        return 0
    return node


def bake_tints(geometry, rules, src, dst):
    desc = geometry["description"]
    height = desc["texture_height"]
    base = Image.open(src).convert("RGBA").resize((LAYER_PX, LAYER_PX), Image.Resampling.NEAREST)
    colors = list(dict.fromkeys(c for _, c in rules))
    sheet = Image.new("RGBA", (LAYER_PX, LAYER_PX * (len(colors) + 1)))
    sheet.paste(base, (0, 0))
    for i, color in enumerate(colors, 1):
        sheet.paste(ImageChops.multiply(base, Image.new("RGBA", base.size, color + (255,))), (0, LAYER_PX * i))
    sheet.save(dst, optimize=True)
    desc["texture_height"] = height * (len(colors) + 1)
    for bone in geometry["bones"]:
        color = next((c for pattern, c in rules if re.fullmatch(pattern, bone["name"])), None)
        if color:
            for cube in bone.get("cubes", []):
                for face in cube["uv"].values():
                    face["uv"][1] += height * (colors.index(color) + 1)


def girls():
    for girl, (folder, model) in GIRLS.items():
        geo = load(SRC / f"geo/{folder}/{model}.geo.json")
        g = geo["minecraft:geometry"][0]
        geo["minecraft:geometry"] = [g]
        dropped, kept = set(), []
        extra_drop = re.compile(DROP_PER_GIRL.get(girl, "(?!)"))
        for bone in g["bones"]:  # parents come first
            if extra_drop.fullmatch(bone["name"]) or DROP_BONES.fullmatch(bone["name"]) or bone.get("parent") in dropped:
                dropped.add(bone["name"])
            else:
                kept.append(bone)
        g["bones"] = kept
        names = {b["name"] for b in kept}
        assert all(b.get("parent") in names for b in kept if "parent" in b), girl
        tex = ASSETS / f"textures/entity/{girl}.png"
        tex.parent.mkdir(parents=True, exist_ok=True)
        src_tex = SRC / f"textures/entity/{folder}/{folder}.png"
        if girl in TINTS:
            bake_tints(g, TINTS[girl], src_tex, tex)
        else:
            shutil.copyfile(src_tex, tex)
        dump(ASSETS / f"geckolib/models/entity/{girl}.geo.json", geo)

        anim = load(SRC / f"animations/{folder}/{folder}.animation.json")
        out = {}
        for key, a in anim["animations"].items():
            short = key.split(".", 2)[2]
            if short in KEEP_ANIMS:
                a["bones"] = fix_values({n: v for n, v in a.get("bones", {}).items() if n in names})
                for extra in ("sound_effects", "particle_effects", "timeline"):
                    a.pop(extra, None)
                out[short] = a
        assert "idle" in out or "null" in out, girl
        anim["animations"] = out
        dump(ASSETS / f"geckolib/animations/entity/{girl}.animation.json", anim)
        print(girl, sorted(out))


def misc():
    shutil.copyfile(SRC / "textures/entity/kobold/egg.png", ASSETS / "textures/item/tribe_egg.png")
    sounds = {k: v for k, v in load(SRC / "sounds.json").items() if k.split(".")[-2] in KEEP_SOUNDS}
    for v in sounds.values():
        v.pop("subtitle", None)  # raw folder names, not translation keys
        for x in v["sounds"]:
            x.pop("stream", None)  # short clips
    dump(ASSETS / "sounds.json", sounds)
    for girl, biome, weight in (("slime", ["minecraft:swamp", "minecraft:mangrove_swamp"], 10),
                                ("bee", ["minecraft:forest", "minecraft:flower_forest"], 5),
                                ("manglelie", ["minecraft:nether_wastes"], 5)):
        dump(DATA / f"neoforge/biome_modifier/{girl}_spawns.json", {
            "type": "neoforge:add_spawns", "biomes": biome,
            "spawners": {"type": f"sexmod:{girl}", "weight": weight, "minCount": 1, "maxCount": 1}})


def check():
    bad = [p for p in OUT.rglob("*") if p.is_file() and "META-INF" not in p.parts
           and re.search(r"[^a-z0-9/._-]", p.relative_to(OUT).as_posix())]
    assert not bad, bad
    missing = [s["name"] for e in load(ASSETS / "sounds.json").values() for s in e["sounds"]
               if not (SRC / "sounds" / (s["name"].split(":")[1] + ".ogg")).exists()]
    assert not missing, missing
    for m in (ASSETS / "models/item").glob("*.json"):
        for t in load(m).get("textures", {}).values():
            assert (ASSETS / "textures" / (t.split(":")[1] + ".png")).exists(), (m, t)


if __name__ == "__main__":
    for d in ("lang", "models", "items", "geckolib", "textures"):
        shutil.rmtree(ASSETS / d, ignore_errors=True)
    shutil.rmtree(DATA, ignore_errors=True)
    langs(); models(); recipes(); loot(); girls(); misc(); check()
    print("ok")
