#!/usr/bin/env python3
"""Convert the 1.12.2 resources to the 26.2 layout. Re-runnable.

Ogg sounds are not copied: build.gradle reads them from the 1.12.2 tree.
Structures are copied verbatim (old DataVersion; the game must upgrade them).
"""
import json, re, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "src/main/resources/assets/sexmod"
OUT = ROOT / "neoforge-26.2/src/main/resources"
ASSETS, DATA = OUT / "assets/sexmod", OUT / "data/sexmod"
# Rendered by code through GeckoLib in 1.12.2 (parent builtin/entity).
CODE_RENDERED = {"allies_lamp", "dragon_staff", "galath_coin", "kobold_egg_item"}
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
                out[lang_key(k.strip())] = v
        dump(ASSETS / "lang" / (f.stem + ".json"), out)


def models():
    for f in sorted((SRC / "models/item").glob("*.json")):
        name, m = f.stem, load(f)
        if name == "stick":  # stray override without textures
            continue
        for junk in ("credit", "texture_size", "forge_marker", "defaults"):
            m.pop(junk, None)
        if m.get("parent") == "builtin/entity":  # removed from the game
            del m["parent"]
        elif "parent" in m:
            m["parent"] = "minecraft:" + m["parent"]
        if "textures" in m:
            m["textures"] = {k: v.replace(":items/", ":item/") for k, v in m["textures"].items()}
        dump(ASSETS / "models/item" / f.name, m)
    # Only textured items get a definition here; CODE_RENDERED ones need the special renderer.
    for name in ("npc_editor_wand", "tribe_egg"):
        dump(ASSETS / "items" / (name + ".json"),
             {"model": {"type": "minecraft:model", "model": f"sexmod:item/{name}"}})


def recipes():
    for f in sorted((SRC / "recipes").glob("*.json")):
        r = load(f)
        r["key"] = {k: v["item"] for k, v in r["key"].items()}
        name = r["result"]["item"].split(":")[1]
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


def copies():
    shutil.copytree(SRC / "geo", ASSETS / "geckolib/models", dirs_exist_ok=True)
    shutil.copytree(SRC / "animations", ASSETS / "geckolib/animations", dirs_exist_ok=True)
    for f in (SRC / "textures").rglob("*.png"):
        rel = f.relative_to(SRC / "textures").as_posix().replace("items/", "item/", 1)
        dst = ASSETS / "textures" / rel
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(f, dst)
    shutil.copytree(SRC / "structures", DATA / "structure", dirs_exist_ok=True)
    dump(ASSETS / "sounds.json", load(SRC / "sounds.json"))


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
    langs(); models(); recipes(); loot(); copies(); check()
    print("ok")
