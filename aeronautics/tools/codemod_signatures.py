#!/usr/bin/env python3
"""Second migration pass: method overrides whose parameters changed between 1.21.1 and 26.2.
usage: codemod_signatures.py <java-dir>..."""
import re, sys, pathlib

def close(s, i, a='(', b=')'):
    d = 0; q = None
    while i < len(s):
        c = s[i]
        if q:
            if c == '\\': i += 1
            elif c == q: q = None
        elif c in '"\'': q = c
        elif s.startswith('//', i): i = s.find('\n', i)
        elif s.startswith('/*', i): i = s.find('*/', i) + 1
        elif c == a: d += 1
        elif c == b:
            d -= 1
            if d == 0: return i
        i += 1
    return -1

def split(p):
    out, d, cur = [], 0, ''
    for c in p:
        if c in '(<[{': d += 1
        if c in ')>]}': d -= 1
        if c == ',' and d == 0: out.append(cur.strip()); cur = ''
        else: cur += c
    if cur.strip(): out.append(cur.strip())
    return out
name = lambda p: p.split()[-1]

def decls(s, method):
    """yield (start of params, end of params, body start, body end) of declarations, last one first"""
    r = []
    for m in re.finditer(r'(?:public|protected|private)[\w\s<>,?.@]*?\s' + method + r'\s*\(', s):
        a = m.end() - 1; b = close(s, a); k = b + 1
        t = re.match(r'\s*(?:throws [\w., ]+)?\s*\{', s[k:])
        if t: o = k + t.end() - 1; r.append((a, b, o, close(s, o, '{', '}')))
    return reversed(r)

def calls(s, pat, fn):
    pos = 0
    while True:
        m = re.compile(pat + r'\(').search(s, pos)
        if not m: return s
        a = m.end() - 1; b = close(s, a)
        new = fn(m, split(s[a + 1:b]))
        if new is None: pos = m.end(); continue
        s = s[:m.start()] + new + s[b + 1:]; pos = m.start() + len(new)

def imports(s, *names):
    for n in names:
        if f'import {n};' not in s: s = re.sub(r'^import ', f'import {n};\nimport ', s, count=1, flags=re.M)
    return s
IO = 'net.minecraft.world.level.storage.'
TAGIO = 'dev.ryanhcode.sable.compat.TagIO'
review = []

def run(f, s):
    o = s
    for meth, ent in (('loadAdditional', 0), ('readAdditionalSaveData', 1), ('handleUpdateTag', 0)):
        for a, b, x, y in decls(s, meth):
            p = split(s[a + 1:b])
            if not p or 'CompoundTag' not in p[0]: continue
            body = s[x + 1:y]
            pre = f'\n        final CompoundTag {name(p[0])} = TagIO.read(input);'
            if len(p) > 1: pre += f'\n        final HolderLookup.Provider {name(p[1])} = input.lookup();'
            body = re.sub(r'super\.' + meth + r'\([^()]*\)', f'super.{meth}(input)', body)
            s = s[:a] + '(final ValueInput input)' + s[b + 1:x + 1] + pre + body + s[y:]
            s = imports(s, IO + 'ValueInput', TAGIO)
    for meth, ent in (('saveAdditional', 0), ('addAdditionalSaveData', 1)):
        for a, b, x, y in decls(s, meth):
            p = split(s[a + 1:b])
            if not p or 'CompoundTag' not in p[0]: continue
            body = s[x + 1:y]
            if re.search(r'\breturn\s*;', body): review.append(f'{f}: early return in {meth}')
            pre = f'\n        final CompoundTag {name(p[0])} = new CompoundTag();'
            if len(p) > 1: pre += f'\n        final HolderLookup.Provider {name(p[1])} = TagIO.provider(level);'
            body = re.sub(r'super\.' + meth + r'\([^()]*\)', f'super.{meth}(output)', body)
            s = s[:a] + '(final ValueOutput output)' + s[b + 1:x + 1] + pre + body.rstrip() + f'\n        TagIO.write(output, {name(p[0])});\n    ' + s[y:]
            s = imports(s, IO + 'ValueOutput', TAGIO)
    for a, b, x, y in decls(s, 'onDataPacket'):
        p = split(s[a + 1:b])
        if len(p) != 3: continue
        body = re.sub(name(p[1]) + r'\.getTag\(\)', 'TagIO.read(input)', s[x + 1:y])
        body = re.sub(r'super\.onDataPacket\([^()]*\)', f'super.onDataPacket({name(p[0])}, input)', body)
        s = s[:a] + f'({p[0]}, final ValueInput input)' + s[b + 1:x + 1] + f'\n        final HolderLookup.Provider {name(p[2])} = input.lookup();' + body + s[y:]
        s = imports(s, IO + 'ValueInput', TAGIO)
    def direct(m, p):
        return f'{m[1]}loadAdditional(TagIO.input({p[1]}, {p[0]}))' if len(p) == 2 and 'final' not in p[0] else None
    s2 = calls(s, r'(?<!void )(?<![\w.])(this\.|)loadAdditional', direct)
    if s2 != s: s = imports(s2, TAGIO)
    # tooltips
    for a, b, x, y in decls(s, 'appendHoverText'):
        p = split(s[a + 1:b])
        if len(p) != 4 or 'List<' not in p[2]: continue
        t = name(p[2]); body = re.sub(r'\b' + t + r'\.add\(', t + '.accept(', s[x + 1:y])
        body = re.sub(r'(super\.appendHoverText\([^,()]+,[^,()]+,)', r'\1 display,', body)
        s = s[:a] + f'({p[0]}, {p[1]}, final TooltipDisplay display, final Consumer<Component> {t}, {p[3]})' + s[b + 1:x + 1] + body + s[y:]
        s = imports(s, 'java.util.function.Consumer', 'net.minecraft.world.item.component.TooltipDisplay')
    # shape updates: (state, dir, otherState, level, pos, otherPos) -> (state, level, ticks, pos, dir, otherPos, otherState, random)
    for a, b, x, y in decls(s, 'updateShape'):
        p = split(s[a + 1:b])
        if len(p) != 6: continue
        lvl = name(p[3])
        body = re.sub(r'\b' + lvl + r'\.scheduleTick\(', 'ticks.scheduleTick(', s[x + 1:y])
        body = calls(body, r'super\.updateShape', lambda m, q: f'super.updateShape({q[0]}, {q[3]}, ticks, {q[4]}, {q[1]}, {q[5]}, {q[2]}, random)' if len(q) == 6 else None)
        s = s[:a] + f'({p[0]}, final LevelReader {lvl}, final ScheduledTickAccess ticks, {p[4]}, {p[1]}, {p[5]}, {p[2]}, final RandomSource random)' + s[b + 1:x + 1] + body + s[y:]
        s = imports(s, 'net.minecraft.world.level.LevelReader', 'net.minecraft.world.level.ScheduledTickAccess', 'net.minecraft.util.RandomSource')
    for a, b, x, y in decls(s, 'propagatesSkylightDown'):
        p = split(s[a + 1:b])
        if len(p) == 3: s = s[:a] + f'({p[0]})' + s[b + 1:]
    for a, b, x, y in decls(s, 'inventoryTick'):
        p = split(s[a + 1:b])
        if len(p) == 5:
            body = re.sub(r'super\.inventoryTick\([^()]*\)', f'super.inventoryTick({name(p[0])}, {name(p[1])}, {name(p[2])}, slot)', s[x + 1:y])
            s = s[:a] + f'({p[0]}, final ServerLevel {name(p[1])}, {p[2]}, @Nullable final EquipmentSlot slot)' + s[b + 1:x + 1] + body + s[y:]
            s = imports(s, 'net.minecraft.server.level.ServerLevel', 'net.minecraft.world.entity.EquipmentSlot')
    # chat
    s = calls(s, r'\.displayClientMessage', lambda m, p: ('.sendOverlayMessage(' if p[-1] == 'true' else '.sendSystemMessage(') + ', '.join(p[:-1]) + ')' if p[-1] in ('true', 'false') else None)
    s, n = re.subn(r'[\w.()]*\.getProfiler\(\)', 'Profiler.get()', s)
    if n: s = imports(s, 'net.minecraft.util.profiling.Profiler')
    s = re.sub(r'\.moveTo\((?=[^;]*,[^;]*,[^;]*,[^;]*,)', '.snapTo(', s)
    s = re.sub(r'\.getCommandSenderWorld\(\)', '.level()', s)
    s = re.sub(r'\.getInventory\(\)\.getSelected\(\)', '.getInventory().getSelectedItem()', s)
    s = re.sub(r'\.getInventory\(\)\.selected\b(?!\s*=[^=])', '.getInventory().getSelectedSlot()', s)
    s = re.sub(r'\.getInventory\(\)\.items\b', '.getInventory().getNonEquipmentItems()', s)
    s = re.sub(r'(Minecraft\.getInstance\(\)|\bmc|\bminecraft)\.screen\b', r'\1.gui.screen()', s)
    s = re.sub(r'(Minecraft\.getInstance\(\)|\bmc|\bminecraft)\.setScreen\(', r'\1.gui.setScreen(', s)
    return s if s != o else None
n = 0
for d in (sys.argv[1:] if __name__ == "__main__" else []):
    for f in sorted(pathlib.Path(d).rglob('*.java')):
        s = run(f, f.read_text())
        if s: f.write_text(s); n += 1
if __name__ == "__main__": print(n, "files changed"); print("\n".join(review))
