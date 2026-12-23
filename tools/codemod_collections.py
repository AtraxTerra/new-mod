#!/usr/bin/env python3
"""Rewrite removed Blocks.X / Items.X constants (per-colour, per-oxidation) to the 26.2 collections.
usage: codemod_collections.py <minecraft-sources-dir> <java-dir>..."""
import re, sys, pathlib
mc = pathlib.Path(sys.argv[1])
decl = re.compile(r'public static final (\S+(?:<\w+>)?) (\w+) =')
known = {}
for cls, p in (('Blocks', 'net/minecraft/world/level/block/Blocks.java'), ('Items', 'net/minecraft/world/item/Items.java')):
    known[cls] = {m[2]: m[1] for m in decl.finditer((mc / p).read_text())}
COL = ['LIGHT_BLUE', 'LIGHT_GRAY', 'WHITE', 'ORANGE', 'MAGENTA', 'YELLOW', 'LIME', 'PINK', 'GRAY', 'CYAN', 'PURPLE', 'BLUE', 'BROWN', 'GREEN', 'RED', 'BLACK']
camel = lambda s: re.sub(r'_(\w)', lambda m: m[1].upper(), s.lower())
unresolved = set()

def conv(m):
    cls, n = m[1], m[2]
    k = known[cls]
    if n in k:
        return m[0]
    for c in COL:
        if n.startswith(c + '_'):
            r = n[len(c) + 1:]
            for cand in (r, 'DYED_' + r):
                if k.get(cand, '').startswith('ColorCollection'):
                    return f'{cls}.{cand}.{camel(c)}()'
    r, group, state = n, 'weathering', 'unaffected'
    if r.startswith('WAXED_'):
        r, group = r[6:], 'waxed'
    for s in ('EXPOSED', 'WEATHERED', 'OXIDIZED'):
        if r.startswith(s + '_'):
            r, state = r[len(s) + 1:], s.lower()
            break
    for cand in (r, r + '_BLOCK'):
        if k.get(cand, '').startswith('WeatheringCopper'):
            return f'{cls}.{cand}.{group}().{state}()'
    unresolved.add(m[0])
    return m[0]

pat = re.compile(r'(?<![\w.])(Blocks|Items)\.([A-Z][A-Z0-9_]+)\b')
# a bare collection constant used as a single block (e.g. Blocks.COPPER_BLOCK) means the unwaxed, unoxidised one
bare = re.compile(r'(?<![\w.])(Blocks|Items)\.([A-Z][A-Z0-9_]+)\b(?!\s*\.\s*(?:weathering|waxed|pick|asList|forEach|map)\b)')
def conv_bare(m):
    if known[m[1]].get(m[2], '').startswith('WeatheringCopper'):
        return m[0] + '.weathering().unaffected()'
    return m[0]
n = 0
for d in sys.argv[2:]:
    for f in pathlib.Path(d).rglob('*.java'):
        s = f.read_text()
        t = bare.sub(conv_bare, pat.sub(conv, s))
        if t != s:
            f.write_text(t); n += 1
print(n, 'files changed; unresolved:', sorted(unresolved))
