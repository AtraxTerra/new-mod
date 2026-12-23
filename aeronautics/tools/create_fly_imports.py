#!/usr/bin/env python3
"""Points the imports of Create, Catnip, Ponder and Flywheel to their packages in Create Fly.
usage: create_fly_imports.py <create-fly-sources> <java-dir>..."""
import re,sys,pathlib,collections
idx=collections.defaultdict(list)
for f in pathlib.Path(sys.argv[1]).rglob('*.java'):
    m=re.search(r'^package ([\w.]+);',f.read_text(errors='replace'),re.M)
    if m: idx[f.stem].append(m[1]+'.'+f.stem)
OLD=r'(?:com\.simibubi\.create|dev\.engine_room|net\.createmod)'
miss=collections.Counter(); amb=collections.Counter()
def tail(a,b):
    a,b=a.split('.'),b.split('.'); return len(set(a)&set(b))
def conv(c):
    k=idx.get(c.rsplit('.',1)[1],[])
    if not k: miss[c]+=1; return c
    if len(k)>1: k=sorted(k,key=lambda q:-tail(c,q)); amb[c+' -> '+k[0]]+=1
    return k[0]
for d in sys.argv[2:]:
    for f in pathlib.Path(d).rglob('*.java'):
        s=o=f.read_text()
        s=re.sub(r'(?<![\w.])('+OLD+r'(?:\.[a-z][A-Za-z_0-9]*)*\.[A-Z]\w*)',lambda m:conv(m[1]),s)
        s=re.sub(r'(?<![\w.])L('+OLD.replace(r'\.','/')+r'(?:/[a-z][A-Za-z_0-9]*)*/[A-Z]\w*)',lambda m:'L'+conv(m[1].replace('/','.')).replace('.','/'),s)
        if s!=o: f.write_text(s)
print(len(miss),'missing',sum(miss.values())); print(*amb,sep='\n')
