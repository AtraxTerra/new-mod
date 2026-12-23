#!/usr/bin/env python3
"""Removes the calls of registration chains that only generate resources: the generated files are shipped instead.
usage: strip_datagen.py <java-dir>..."""
import re,sys,pathlib
sys.path.insert(0,str(pathlib.Path(__file__).parent))
from codemod_signatures import close
DROP='recipe|blockstate|tag|lang|loot|model|addMiscData|addLayer|simpleBlockstate|defaultBlockstate|defaultLoot|defaultLang'
GEN=r'transform\((?:TagGen\.)?(?:axeOrPickaxe|pickaxeOnly|axeOnly|tagBlockAndItem)\(|onRegister\(connectedTextures\('
for d in sys.argv[1:]:
    for f in pathlib.Path(d).rglob('*.java'):
        s=o=f.read_text()
        if 'egistrate' not in s or not re.search(r'\.(block|item|entity|register|fluid)\(',s): continue
        pos=0
        while True:
            m=re.compile(r'(\s*)\.(?:<[^>]*>)?(?:'+DROP+r')\(|(\s*)\.(?='+GEN+')').search(s,pos)
            if not m: break
            a=s.index('(',m.end()-1); b=close(s,a); body=s[a:b]
            stmt=s[max(s.rfind(';',0,m.start()),s.rfind('{',0,m.start()),0):m.start()]
            if b<0 or not re.search(r'REGISTRATE|registrate|\.block\(|\.item\(|create[A-Z]\w*\(|builder|\bb\b|\bi\b',stmt): pos=m.end(); continue
            s=s[:m.start()]+s[b+1:]; pos=m.start()
        while True:
            m=re.search(r'\.transform\((?:ModelGen\.)?customItemModel\(',s)
            if not m: break
            a=s.index('(',m.start()); s=s[:m.start()]+'.build()'+s[close(s,a)+1:]
        if s!=o: f.write_text(s)
