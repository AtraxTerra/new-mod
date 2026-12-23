#!/usr/bin/env python3
"""Third migration pass: moved or renamed members. usage: codemod_members.py <java-dir>..."""
import re, sys, pathlib
sys.argv, dirs = [sys.argv[0]], sys.argv[1:]
src = (pathlib.Path(__file__).parent / 'codemod_signatures.py').read_text().split('IO = ')[0]
exec(src)
CP = 'com.ldtteam.common.compat.'
RE = [
 (r'\.readResourceLocation\(\)', '.readIdentifier()', ()), (r'\.writeResourceLocation\(', '.writeIdentifier(', ()),
 (r'::writeResourceLocation\b', '::writeIdentifier', ()), (r'::readResourceLocation\b', '::readIdentifier', ()),
 (r'(BuiltInRegistries\.\w+)\.asLookup\(\)', r'\1', ()), (r'(BuiltInRegistries\.\w+)\.get\(', r'\1.getValue(', ()),
 (r'(BuiltInRegistries\.\w+)\.(?:getTag|getHolder)\(', r'\1.get(', ()),
 (r'(BuiltInRegistries\.\w+)::get\b', r'\1::getValue', ()),
 (r'\.getCurrentVersion\(\)\.getDataVersion\(\)\.getVersion\(\)', '.getCurrentVersion().dataVersion().version()', ()),
 (r'\bBlockEntityType\.Builder\.of\((.*?)\)\s*\.build\(null\)', r'new BlockEntityType<>(\1)', ()),
 (r'\bChatFormatting\.(\w+)\.getColor\(\)', r'TextColor.\1.getValue()', ('net.minecraft.network.chat.TextColor',)),
 (r'\bFarmBlock\b', 'FarmlandBlock', ()), (r'\s*\.setNoRepair\(\)', '', ()),
 (r'\bFMLEnvironment\.dist\b', 'FMLEnvironment.getDist()', ()), (r'\bFMLEnvironment\.production\b', 'FMLEnvironment.isProduction()', ()),
 (r'\.dimension\(\)\.location\(\)', '.dimension().identifier()', ()),
 (r'\bScreen\.has(Control|Shift|Alt)Down\(\)', r'Minecraft.getInstance().has\1Down()', ('net.minecraft.client.Minecraft',)),
 (r'\bEntityType\.by\(', 'EntityIO.type(world.registryAccess(), ', (CP + 'EntityIO',)),
 (r'((?:[cC]hunk\w*|[pP]os|getPos\(\)|chunkPosition\(\))(?<!\bpos))\.([xz])\b(?!\()', r'\1.\2()', ()),
 (r'\.getGameProfile\(\)\.getName\(\)', '.getGameProfile().name()', ()), (r'\.getGameProfile\(\)\.getId\(\)', '.getGameProfile().id()', ()),
 (r'(\w*[pP]layer\w*(?:\(\))?)\.getServer\(\)', r'\1.level().getServer()', ()),
 (r'\.getCapability\(ItemHandler\.ENTITY_AUTOMATION,', '.getCapability(AUTOMATION,', ()),
]
def step(s):
    for a, b, imp in RE:
        s, n = re.subn(a, b, s)
        if n and imp: s = imports(s, *imp)
    def wrap(helper, fmt, arity):
        nonlocal s
        rec = r'([\w.]+(?:\(\))?(?:\.\w+\([^()]*\))*)'
        t = calls(s, rec + fmt[0], lambda m, p: fmt[1](m, p) if len(p) in arity else None)
        if t != s: s = imports(t, CP + helper)
    wrap('PlayerSounds', (r'\.playNotifySound', lambda m, p: f'PlayerSounds.play({m[1]}, {", ".join(p)})'), (4,))
    wrap('StackIO', (r'\.saveOptional', lambda m, p: f'StackIO.save({p[0]}, {m[1]})'), (1,))
    t = re.sub(r'\bItemStack\.parseOptional\(', 'StackIO.parse(', s)
    if t != s: s = imports(t, CP + 'StackIO')
    return s
n = 0
for d in dirs:
    for f in sorted(pathlib.Path(d).rglob('*.java')):
        o = f.read_text(); s = step(o)
        if s != o: f.write_text(s); n += 1
print(n, 'files changed')
