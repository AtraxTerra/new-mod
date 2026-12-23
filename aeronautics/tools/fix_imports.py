#!/usr/bin/env python3
"""Adds the imports of classes that javac can't find, when only one source has a class of that name.
usage: fix_imports.py <javac-log> <source-root>..."""
import re,sys,pathlib,collections
idx=collections.defaultdict(set)
for r in sys.argv[2:]:
    for f in pathlib.Path(r).rglob('*.java'):
        if f.stem=='package-info': continue
        with open(f,errors='replace') as h: m=re.search(r'^package ([\w.]+);',h.read(4000),re.M)
        if m: idx[f.stem].add(m[1]+'.'+f.stem)
L=open(sys.argv[1]).read().split('\n'); want=collections.defaultdict(set); amb=collections.Counter()
for i,l in enumerate(L):
    m=re.match(r'^(/.*?\.java):\d+: error: (?:cannot find symbol|package (\w+) does not exist)',l)
    if not m: continue
    n=m[2]
    if not n:
        for x in L[i+1:i+6]:
            k=re.match(r'\s+symbol:\s+(?:class|variable) (\w+)$',x)
            if k: n=k[1]; break
    if n and n[0].isupper(): want[m[1]].add(n)
c=0
for f,ns in want.items():
    s=o=open(f).read()
    for n in ns:
        k=idx.get(n,())
        old=re.search(r'import (?:static )?([\w.]+\.'+n+r');\n',s)
        if len(k)!=1: amb[n+' '+' '.join(sorted(k))]+=1; continue
        imp=next(iter(k))
        if old:
            if old[1]==imp: continue
            s=s.replace(old[0],'import '+imp+';\n')
        else: s=re.sub(r'(?m)^import ','import '+imp+';\nimport ',s,count=1)
        c+=1
    if s!=o: open(f,'w').write(s)
print(c,'imports'); print('\n'.join(f'{v} {k}' for k,v in amb.most_common(90)))
