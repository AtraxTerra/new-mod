#version 330

#define ONDE_PI 3.14159265

// Ce qui vaut pour toute l'image ; rempli par Renderer.java, dans le meme ordre.
layout(std140) uniform OndeFrame {
    vec4 SunDir;      // vers le soleil (ou la lune), a : hauteur de 0 a 1
    vec4 SunColor;    // lumiere directe
    vec4 SkyLight;    // lumiere venue d'en haut
    vec4 GroundLight; // lumiere renvoyee par le sol
    vec4 Haze;        // couleur du lointain, a : distance en blocs ou il l'emporte
    vec4 DepthInfo;   // a, b : distance = b / (a + profondeur) ; c : distance maximale vue ; d : opacite maximale de la brume
    vec4 Screen;      // largeur et hauteur de la cible, et leurs inverses
    vec4 Clock;       // secondes, exposition, eblouissement, part de l'ecran calculee
    vec4 CamUp;
    vec4 CamForward;
    vec4 Lights[16];  // deux par lumiere : place et portee ; couleur
    vec4 Shocks[16];  // deux par onde : place et rayon ; epaisseur, force, blancheur
    ivec4 Counts;     // lumieres, ondes
};

// La distance le long de l'axe de vue d'une profondeur lue dans la scene (0 : le ciel).
float onde_view_depth(float depth) {
    return depth <= 0.0 ? 1.0e9 : DepthInfo.y / (DepthInfo.x + depth);
}
