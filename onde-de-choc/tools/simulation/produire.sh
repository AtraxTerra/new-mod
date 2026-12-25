#!/bin/bash
# produire.sh [film...] : calcule, filme et range les explosions du mod (voir LISEZMOI.md)
set -e
cd "$(dirname "$0")"
OUT=${OUT:-../../src/main/resources/assets/ondedechoc/films}
TMP=${TMPDIR:-/tmp}/ondedechoc
mkdir -p "$TMP"
g++ -O3 -march=native -ffast-math -fopenmp explosion.cpp -o "$TMP/explosion"
g++ -O3 -march=native -ffast-math -fopenmp camera.cpp -o "$TMP/camera"

# film : nom, cellules par rayon, images par cote de planche, pixels par image, largeur du cadre, bas du cadre,
#        reglages du gaz, reglages de la camera
film() {
    local name=$1 cells=$2 side=$3 pixels=$4 wide=$5 low=$6 gas=$7 lens=$8
    if [ ${#WANTED[@]} -gt 0 ] && [[ ! " ${WANTED[*]} " == *" $name "* ]]; then return; fi
    local dir="$TMP/$name"
    mkdir -p "$dir"
    echo "== $name : calcul"
    "$TMP/explosion" "$dir" cells=$cells $gas
    echo "== $name : prises de vue"
    "$TMP/camera" "$dir" "$TMP/$name.raw" raw=1 zoom=1 seen=.10 lost=.008 cells=$cells res=$pixels wide=$wide y0=$low to=999 $lens
    CELLS=$cells python3 planches.py "$TMP/$name.raw" "$OUT/$name" $side $wide ${9:-$low}
    rm -r "$dir" "$TMP/$name.raw"
}

WANTED=("$@")
BLAST="frames=49 rad=1.5 buoy=3.0 mix=.05 turb=.6 conf=2.5 diff=.004"

# une boule de feu large, qui roule dans sa suie
FLOU=1.0 film feu 42 7 448 6.8 -.10 "wide=7.2 tall=7.6 end=4.8 $BLAST burn=.12 fingers=16 tight=.4 fingermass=2.6 drag=22 vol=4.0 seed=12 foci=14"
# un eclatement en doigts, plus sec
FLOU=1.0 film eclat 42 7 448 6.8 -.10 "wide=7.2 tall=7.6 end=4.8 $BLAST burn=.08 fingers=60 tight=.35 fingermass=.9 drag=14 vol=3.0 seed=13 speed=11"
# en plein ciel, dans toutes les directions ; le cadre est pose autour du centre
FLOU=0.9 film ciel 38 7 384 6.4 -.05 "wide=6.7 tall=8 end=4.4 $BLAST height=2.4 bodylow=-1 focilow=-1 fingerlow=-.95 burn=.11 fingers=26 tight=.42 fingermass=1.9 drag=20 vol=3.8 seed=21 foci=16" "zoom=0" -2.45
# la terre qui jaillit, sans feu
film terre 34 6 320 6.6 -.08 "wide=7.4 tall=6.6 frames=36 end=3.4 body=2500 fingers=0 vol=.45 soot=.15 burn=.03 rad=8 buoy=.6 dirt=170000 dirtjets=54 dirtwide=.70 dirtvol=1.9 speed=8.4 turb=.5 conf=2 seed=4 fade=.03 diff=.002" "extd=30"
# une bouffee de poussiere au ras du sol
film poussiere 36 6 288 5.0 -.06 "wide=6.2 tall=3.4 frames=36 end=3.6 body=1200 fingers=0 vol=.25 soot=.1 burn=.03 rad=8 buoy=.4 dirt=120000 dirtjets=60 dirtlow=.02 dirthigh=.42 dirtwide=2.0 dirtfoot=.22 dirtvol=2.0 speed=6 turb=.9 conf=2.4 seed=6 fade=.05 diff=.003" "extd=28"
# le champignon ; la nappe couchee autour de lui est effacee, le jeu la refait sur le relief
FLOU=1.4 NAPPE=1 film champignon 25 8 512 10.6 -.12 "nuke=1 wide=11.4 tall=9.6 frames=64 end=17 pow=1.25 rad=.06 buoy=1.35 mix=.004 turb=.10 conf=2.2 bump=.12 seed=8 fade=.002 weight=.04 ring=1.0 strat=.14 ringlast=5 soot=.70 diff=.003" "ext=15 extd=14"
# une boule de plasma qui bouillonne sur place
film plasma 60 7 320 2.6 .1667 "plasma=1 wide=2.8 tall=2.8 frames=49 begin=1.0 end=2.4 pow=1 body=0 fingers=0 turb=0 rad=0 mix=0 buoy=0 weight=0 conf=2 fade=0 soot=0 stir=5 stirlow=7 stirhigh=18 skin=2.5 outer=200 feed=9" "zoom=0" -1.3
