// Les reglages du menu. Entre crochets, les choix proposes.

// -- Allure --
#define STYLE 1 // [0 1]
#define MATIERES

// -- Ombres --
#define OMBRES
#define OMBRES_PIXELS
#define OMBRES_DOUCES 0 // [0 1 2]
#define OMBRES_ENTITES
//#define OMBRES_MACHINES
const int shadowMapResolution = 1024; // [512 768 1024 1536 2048 3072 4096]
const float shadowDistance = 96.0; // [48.0 64.0 80.0 96.0 128.0 160.0 192.0 256.0]

// -- Eau --
#define VAGUES
#define REFLETS 2 // [0 1 2]
#define REFLETS_PAS 10 // [6 8 10 14 20]
#define CAUSTIQUES

// -- Vegetation --
#define FEUILLAGE

// -- Lumiere --
#define TORCHE_MAIN
#define NUITS 1.0 // [0.4 0.6 0.8 1.0 1.3 1.7 2.2 3.0]
#define TORCHES 1.0 // [0.5 0.7 0.85 1.0 1.2 1.5 2.0]
#define EMISSION

// -- Air --
#define BRUME 1.0 // [0.0 0.25 0.5 0.75 1.0 1.5 2.0 3.0]

// -- Image --
#define HALO
#define HALO_FORCE 1.0 // [0.3 0.5 0.75 1.0 1.5 2.0]
#define RAYONS 2 // [0 1 2]
#define RAYONS_PAS 6 // [4 6 8 12 16]
#define RAYONS_FORCE 1.0 // [0.4 0.6 0.8 1.0 1.3 1.7 2.2 3.0]
#define LISSAGE
#define EXPOSITION 1.0 // [0.6 0.7 0.8 0.9 1.0 1.1 1.2 1.35 1.5]
#define SATURATION 1.08 // [0.7 0.85 1.0 1.08 1.15 1.25 1.4]
#define CONTRASTE 1.0 // [0.8 0.9 1.0 1.1 1.2]

// -- Ce qui ne se regle pas --
const bool shadowHardwareFiltering = true;
const float shadowDistanceRenderMul = 1.0;
// les creatures ne projettent leur ombre que de pres : c'est la que se voit qu'elles touchent le sol
const float entityShadowDistanceMul = 0.35;
const float shadowIntervalSize = 2.0;
const float ambientOcclusionLevel = 1.0;
const float eyeBrightnessHalflife = 8.0;
const float wetnessHalflife = 120.0;

// Les images de travail : trois couleurs sur 32 bits, sans plafond de clarte (le soleil et les lampes depassent 1)
/*
const int colortex0Format = R11F_G11F_B10F;
const int colortex2Format = R11F_G11F_B10F;
const int colortex3Format = R11F_G11F_B10F;
const int colortex4Format = R11F_G11F_B10F;
const int colortex5Format = R16F;
const bool colortex2Clear = false;
const bool colortex3Clear = false;
const bool colortex4Clear = false;
const bool colortex5Clear = false;
*/

// Les mondes : la surface et son ciel, le Nether, l'End, les autres (leur propre lumiere), l'espace (sans air),
// les planetes (leur air a la couleur que leur mod lui donne)
#define TERRE 0
#define NETHER 1
#define FIN 2
#define AILLEURS 3
#define ESPACE 4
#define PLANETE 5

#if MONDE == TERRE || MONDE == ESPACE || MONDE == PLANETE
#define SOLEIL
#endif
#if MONDE == TERRE || MONDE == PLANETE
#define AIR
#endif
// Sur Terre, la course du soleil penche ; ailleurs elle suit celle que le mod dessine, et la lumiere change de teinte
#if MONDE == TERRE
const float sunPathRotation = -28.0;
#else
const float sunPathRotation = 0.0;
#define dirSoleil dirSoleilDroit
#define dirLumiere dirLumiereDroite
#endif
#if MONDE == ESPACE
#define lumCiel lumCielVide
#define lumDirecte lumDirecteVide
#elif MONDE == PLANETE
#define lumDirecte lumDirecteAir
#endif
#ifdef OMBRES
#ifdef SOLEIL
#define OMBRES_PORTEES
#endif
#endif
// L'eau voit une copie du decor : elle le reflete, et laisse voir un fond plie par les vagues
#if REFLETS == 2 && (defined(SOLEIL) || MONDE == AILLEURS)
#define DECOR
#endif
// Les rayons du soleil : 2, la lumiere dans l'air, coupee par les ombres ; 1, une trainee autour du soleil a l'ecran
#ifdef AIR
#if RAYONS == 2 && defined(OMBRES_PORTEES)
#define RAYONS_AIR
#elif RAYONS > 0
#define RAYONS_IMAGE
#endif
#endif
// ceux-la ne servent que dans shaders.properties, mais Iris ne montre que les options qu'un programme lit
#ifdef OMBRES_ENTITES
#endif
#ifdef OMBRES_MACHINES
#endif

// Les blocs reconnus (block.properties)
#define FEUILLES 10.0
#define HERBE 11.0
#define HERBE_HAUTE 12.0
#define EAU 20.0
#define METAL 30.0
#define POLI 31.0
