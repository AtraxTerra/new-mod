# planche.py brut dossier cotes largeur_en_R bas_en_R : les images brutes de film deviennent des planches JPEG
import sys, json, numpy as np
from PIL import Image
raw,out,side,wide,low=sys.argv[1],sys.argv[2],int(sys.argv[3]),float(sys.argv[4]),float(sys.argv[5]); q=int(sys.argv[6]) if len(sys.argv)>6 else 90
import os; os.makedirs(out,exist_ok=True)
with open(raw,'rb') as f:
    n,w,h,ch=np.fromfile(f,'i4',4); size=int(w)*int(h)*int(ch)
    f.seek(16+4*size*int(n)); ts=np.fromfile(f,'f4',n); sc=np.fromfile(f,'f4',n)
D=np.memmap(raw,'f4','r',offset=16,shape=(n,h,w,ch)); assert n<=side*side,(n,side)
if ts[0]>.2: ts=ts-ts[0]
C2=10.06; print(n,'images',w,'x',h,'cadre',sc[0],'->',sc[-1])
# NAPPE : la nappe de poussiere couchee autour d'un champignon n'est qu'un trait vue de cote ; le jeu la refait sur le relief
def flat(i):
    if not os.environ.get('NAPPE'): return 1.
    s=lambda a,b,v:(lambda t:t*t*(3-2*t))(np.clip((v-a)/(b-a),0,1)); W=wide*sc[i]
    x=np.abs((np.arange(w)+.5)/w-.5)*W; y=(1-(np.arange(h)+.5)/h)*W+low*sc[i]
    return 1-s(.7,1.7,x)[None,:]*(1-s(.10,.45,y))[:,None]
def sheet(get,div=1):
    W=w//div; o=np.zeros((side*W,side*W),'f4')
    for i in range(n):
        a=get(D[i],i)
        if div>1: a=a[:h//div*div,:w//div*div].reshape(h//div,div,w//div,div).mean((1,3))
        o[i//side*W:i//side*W+a.shape[0],i%side*W:i%side*W+W]=a
    return o
def save(name,a,qq=q): Image.fromarray((np.clip(a,0,1)*255+.5).astype('u1'),'L').save(f'{out}/{name}.jpg',quality=qq,optimize=True)
# FLOU : les flammes froides gardent des stries de la largeur d'une cellule ; un flou d'autant de pixels les fond
def blur(a):
    s=float(os.environ.get('FLOU',0))
    if s<=0: return a
    r=int(3*s+1); k=np.exp(-.5*(np.arange(-r,r+1)/s)**2); k/=k.sum()
    for axis in (0,1): a=sum(k[j+r]*np.roll(a,j,axis) for j in range(-r,r+1))
    return a
def heat(d,i): # temperature equivalente du rayonnement, de 0 (660 K) a 1 (2420 K)
    E=np.maximum(blur(np.array(d[...,7])),1e-9); T=C2/(C2-np.log(E)); return np.clip((T-.30)/.80,0,1)
save('opacite',sheet(lambda d,i:d[...,6]*flat(i))); save('chaleur',sheet(heat))
enc=lambda k:(lambda d,i:np.sqrt(np.clip(d[...,k]*flat(i),0,1)))
save('haut',sheet(enc(1))); save('face',sheet(enc(2)))
for name,k in (('droite',0),('gauche',3),('bas',4),('dos',5)): save(name,sheet(enc(k),2))
# deplacement jusqu'a l'image suivante, en largeurs de cadre
cells=float(os.environ['CELLS']); dt=np.append(np.diff(ts),ts[-1]-ts[-2])
mx=lambda k:(lambda d,i:np.clip(d[...,k]*dt[i]/(cells*wide*sc[i]),-.15,.15))
a,b=sheet(mx(8),4),sheet(mx(9),4); m=float(np.percentile(np.abs(np.stack([a,b])),99.9))+1e-6; save('vers_x',a/m*.5+.5,95); save('vers_y',b/m*.5+.5,95); save('sol',sheet(lambda d,i:d[...,10],4),85)
json.dump(dict(cote=side,large=wide,bas=low,mouvement=round(m,5),temps=[round(float(t),4) for t in ts],echelles=[round(float(s),4) for s in sc]),open(f'{out}/film.json','w'))
print('mouvement max',round(m,4),' poids',sum(os.path.getsize(f'{out}/{x}') for x in os.listdir(out))//1024,'Ko')
