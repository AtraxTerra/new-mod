#!/usr/bin/env python3
"""Turns the CompoundTag based read and write methods of Create's block entities and behaviours into the ones with
ValueInput and ValueOutput. usage: value_io.py <java-dir>..."""
import re,sys,pathlib
def close(s,i):
    n=0
    while i<len(s):
        n+=(s[i] in '({')-(s[i] in ')}')
        if n==0: return i
        i+=1
def add(s,imp):
    return s if 'import '+imp+';' in s else re.sub(r'(?m)^import ','import '+imp+';\nimport ',s,count=1)
P=r'(?:final )?'
RW=re.compile(r'(?m)^([ \t]*)((?:public|protected) (?:final )?void )(write|read|writeSafe)\('+P+r'CompoundTag (\w+),\s*'+P+r'HolderLookup\.Provider (\w+)(?:,\s*'+P+r'boolean (\w+))?\)\s*\{')
WC=re.compile(r'(?m)^([ \t]*)public boolean (writeToClipboard|readFromClipboard)\('+P+r'(?:@NotNull )?HolderLookup\.Provider (\w+),\s*'+P+r'CompoundTag (\w+),\s*([^)]*)\)\s*\{')
n=0
for d in sys.argv[1:]:
    for f in pathlib.Path(d).rglob('*.java'):
        s=o=f.read_text(); pos=0
        while True:
            m=RW.search(s,pos)
            if not m: break
            ind,vis,name,tag,reg,packet=m.groups(); e=close(s,m.end()-1); b=s[m.end():e]; i2=ind+('\t' if '\t' in ind else '    ')
            w=name!='read'; view='view'
            b=re.sub(r'super\.(write|read|writeSafe)\(\s*'+tag+r',\s*'+reg+r'\s*(,\s*\w+)?\)',lambda k:f'super.{k[1]}({view}{k[2] or ""})',b)
            pre=''
            if re.search(r'\b'+tag+r'\b',b): pre+=f'\n{i2}final CompoundTag {tag} = '+('new CompoundTag();' if w else f'TagIO.read({view});')
            if re.search(r'\b'+reg+r'\b',b): pre+=f'\n{i2}final HolderLookup.Provider {reg} = '+('TagIO.registries(this.getLevel());' if w else f'{view}.lookup();')
            if w and re.search(r'\b'+tag+r'\b',b):
                b=re.sub(r'\n([ \t]*)return;',lambda k:f'\n{k[1]}TagIO.write({view}, {tag});\n{k[1]}return;',b).rstrip()+f'\n{i2}TagIO.write({view}, {tag});\n{ind}'
            sig=f'{ind}{vis}{name}(final {"ValueOutput" if w else "ValueInput"} {view}'+(f', final boolean {packet}' if packet else '')+') {'
            s=s[:m.start()]+sig+pre+b+s[e:]; pos=m.start()+len(sig)
        def clip(m):
            ind,name,reg,tag,rest=m.groups(); w=name[0]=='w'; i2=ind+('\t' if '\t' in ind else '    '); rest=re.sub(r'\s+',' ',rest)
            args=', '.join(a.split()[-1] for a in rest.split(','))
            if w: body=f'{i2}final CompoundTag tag = new CompoundTag();\n\n{i2}if (!this.writeTagToClipboard(TagIO.registries(this.getLevel()), tag, {args})) {{\n{i2}{i2[len(ind):]}return false;\n{i2}}}\n\n{i2}TagIO.write(view, tag);\n{i2}return true;\n'
            else: body=f'{i2}return this.readTagFromClipboard(view.lookup(), TagIO.read(view), {args});\n'
            return f'{ind}public boolean {name}(final {"ValueOutput" if w else "ValueInput"} view, {rest}) {{\n{body}{ind}}}\n\n{ind}private boolean {"writeTagToClipboard" if w else "readTagFromClipboard"}(final HolderLookup.Provider {reg}, final CompoundTag {tag}, {rest}) {{'
        s=WC.sub(clip,s)
        s=re.sub(r'\bList<BlockEntityBehaviour>','List<BlockEntityBehaviour<?>>',s)
        if s!=o:
            for c,i in (('TagIO','dev.ryanhcode.sable.compat.TagIO'),('ValueInput','net.minecraft.world.level.storage.ValueInput'),('ValueOutput','net.minecraft.world.level.storage.ValueOutput')):
                if re.search(r'\b'+c+r'\b',s): s=add(s,i)
            f.write_text(s); n+=1
print(n,'files')
