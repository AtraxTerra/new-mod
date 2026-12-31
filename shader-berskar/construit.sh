#!/bin/bash
# construit.sh [dossier shaderpacks] : range le pack dans build/, et le copie dans ce dossier
set -e
cd "$(dirname "$0")"; V=$(cat VERSION); mkdir -p build; Z=build/Berskar-Vibrant-$V.zip; rm -f "$Z"
python3 outils/genere.py
find shaders -type f | LC_ALL=C sort | python3 -c "
import sys,zipfile
with zipfile.ZipFile('$Z','w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
    for f in sys.stdin.read().split('\n'):
        if f:
            i=zipfile.ZipInfo(f,(2026,12,31,0,0,0)); i.compress_type=zipfile.ZIP_DEFLATED; i.external_attr=0o644<<16; z.writestr(i,open(f,'rb').read())
    for f in ('LICENSE','LISEZMOI.txt'):
        i=zipfile.ZipInfo(f,(2026,12,31,0,0,0)); i.compress_type=zipfile.ZIP_DEFLATED; i.external_attr=0o644<<16
        try: z.writestr(i,open(f,'rb').read())
        except FileNotFoundError: pass
"
[ -n "$1" ] && cp "$Z" "$1/"
ls -la "$Z" | awk '{print $5, $9}'
