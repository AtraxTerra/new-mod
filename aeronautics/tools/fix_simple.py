#!/usr/bin/env python3
"""Small textual changes from Create 6 with Registrate on 1.21.1 to Create Fly on 26.2. Can be run again.
usage: fix_simple.py <java-dir>..."""
import re,sys,pathlib
def close(s,i):
    n=0
    while i<len(s):
        n+=(s[i] in '({[')-(s[i] in ')}]')
        if n==0: return i
        i+=1
ALL=r'\b(All(?:Blocks|Items|Fluids)\.[A-Z_0-9]+(?:\.get\([\w.]+\))?)'
def call(s,meth,fn):
    pos=0
    while True:
        m=re.compile(ALL+r'\s*\.'+meth+r'\(').search(s,pos)
        if not m: return s
        e=close(s,m.end()-1); r=fn(m[1],s[m.end():e].strip()); s=s[:m.start()]+r+s[e+1:]; pos=m.start()+1
def wrap(a): return a if re.fullmatch(r'[\w.]+(\(.*\))?',a,re.S) else '('+a+')'
n=0
for d in sys.argv[1:]:
    for f in pathlib.Path(d).rglob('*.java'):
        s=o=f.read_text()
        s=re.sub(r'\.is\(((?:Sim|Aero|Offroad)(?:Blocks|Items)\.[A-Z_0-9]+)\)',r'.is(\1.get())',s)
        s=call(s,'getDefaultState',lambda b,a:b+'.defaultBlockState()')
        s=call(s,'has',lambda b,a:wrap(a)+'.is('+b+')')
        s=call(s,'isIn',lambda b,a:wrap(a)+'.is('+b+')')
        s=call(s,'asStack',lambda b,a:b+'.getDefaultInstance()' if not a else f'new ItemStack({b}, {a})')
        s=call(s,'asItem',lambda b,a:b+('.asItem()' if 'Blocks' in b else ''))
        s=re.sub(r'(this\.getBlockPos\(\)|\b\w+)\.Vec3\.atCenterOf\(',r'Vec3.atCenterOf(\1.',s)
        s=re.sub(r'InteractionResult\.sidedSuccess\([^;]*?\);','InteractionResult.SUCCESS;',s)
        s=re.sub(r'\bCreate\.RANDOM\b','RandomSource.create()',s) if 'level' not in s else re.sub(r'\bCreate\.RANDOM\b','this.level.getRandom()',s)
        s=re.sub(r'(\w+)\.getDyeColor\(\)',r'\1.getDyeColor()',s)
        s=re.sub(r'\.writeBlockPos\(',r'.writeBlockPos(',s)
        s=re.sub(r'\bNbtUtils\.writeBlockPos\(','TagIO.writeBlockPos(',s); s=re.sub(r'\bNbtUtils\.readBlockPos\(','TagIO.readBlockPos(',s)
        s=re.sub(r'Minecraft\.getInstance\(\)\.getTimer\(\)','Minecraft.getInstance().getDeltaTracker()',s); s=re.sub(r'\b(mc|minecraft|client)\.getTimer\(\)',r'\1.getDeltaTracker()',s)
        s=re.sub(r'\bprotected boolean allowsLabeling\(','public boolean allowsLabeling(',s)
        s=re.sub(r'GameRules\.RULE_DOBLOCKDROPS','GameRules.BLOCK_DROPS',s)
        s=re.sub(r'\.cameraEntity\b(?!\()','.getCameraEntity()',s)
        s=re.sub(r'\.getSprite\(\)(?=[^\n]*)','.getSprite()',s)
        s=re.sub(r'(\bscene|\bsubScene|\bponderScene|this\.scene)\.getWorld\(\)',r'\1.getLevel()',s)
        s=re.sub(r'\bItemStack\.parseOptional\(',"TagIO.readItem(",s)
        s=re.sub(r'([\w.]+(?:\(\))?)\.(?:saveOptional|save)\((registries|provider)\)',r'TagIO.writeItem(\2, \1)',s) if 'ItemStack' in s else s
        s=re.sub(r'(new DustParticleOptions\(new Color\([^()]*\))\.asVectorF\(\)',r'\1.getRGB()',s)
        if re.search(r'\bTagIO\.',s) and 'compat.TagIO;' not in s: s=re.sub(r'(?m)^import ','import dev.ryanhcode.sable.compat.TagIO;\nimport ',s,count=1)
        if s!=o: f.write_text(s); n+=1
print(n,'files')
