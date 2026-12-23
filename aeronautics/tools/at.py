# checks access transformer lines against the 26.2 jar
import subprocess,sys,re,functools
jar,at=sys.argv[1:3]
@functools.lru_cache(None)
def cls(c):
    r=subprocess.run(['javap','-p','-s','-cp',jar,c],capture_output=True,text=True); return r.stdout if r.returncode==0 else None
for l in open(at):
    p=l.split('#')[0].split()
    if len(p)<2: continue
    o=cls(p[1])
    if o is None: print('NOCLASS',l.strip()); continue
    if len(p)>2:
        n,_,d=p[2].partition('('); n='' if n in('<init>',p[1].split('.')[-1].split('$')[-1]) and d else n
        name=p[1] if n=='' else n
        L=o.split('\n'); hits=[(L[i].strip(),L[i+1].strip()) for i in range(len(L)-1) if re.search(r'[ .]'+re.escape(name)+(r'\(' if d else r';'),' '+L[i]) and 'descriptor' in L[i+1]]
        if not any(not d or h[1]=='descriptor: ('+d for h in hits): print('MISS',l.strip(),'| now:',[h[0]+' '+h[1][12:] for h in hits])
