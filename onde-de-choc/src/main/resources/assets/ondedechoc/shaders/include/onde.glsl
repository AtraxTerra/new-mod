#version 330

// Ce qui vaut pour toute l'image ; rempli par Renderer.java, dans le meme ordre.
layout(std140) uniform OndeFrame {
    vec4 Sun;         // d'ou vient la lumiere ; a : 1 en plein jour, 0 la nuit
    vec4 Haze;        // couleur du lointain ; a : distance en blocs ou il gagne
    vec4 DepthInfo;   // a, b : distance = b / (a + profondeur)
    vec4 FarInfo;     // le relief lointain : a, b, sa profondeur vide, et 1 s'il existe (2 : son image est connue)
    vec4 Fade;        // ou le relief du jeu s'efface : debut, fin, mesures a plat (0) ou a vol d'oiseau (1)
    vec4 Murk;        // le brouillard epais, dans l'eau ou le Nether : debut, fin
    vec4 CamUp;
    vec4 CamForward;
    vec4 CamGrain;    // la place de la camera dans son bloc
    vec4 Lights[16];  // deux par lumiere : place et portee ; couleur
    ivec4 Counts;     // lumieres
};

// Ce que le brouillard epais cache a cette distance, de 0 a 1.
float onde_murk(float dist) {
    return Murk.y > Murk.x ? clamp((dist - Murk.x) / (Murk.y - Murk.x), 0.0, 1.0) : 0.0;
}

// Le decor sous un pixel : sa distance le long de l'axe de vue, celle de ce qu'on voit derriere lui
// (le relief lointain ou le ciel), et la part de lui que le bord du monde charge efface.
// depth, far, paint : la profondeur du jeu (0 : le ciel), celle du relief lointain, l'opacite de son image.
// ray : la direction du pixel, de longueur 1 le long de l'axe de vue.
vec3 onde_decor(float depth, float far, float paint, vec3 ray) {
    float back = FarInfo.w < 0.5 || abs(far - FarInfo.z) < 1.0e-7 ? 1.0e9 : FarInfo.y / (FarInfo.x + far);
    if (depth <= 0.0) {
        return vec3(back, back, 0.0);
    }
    float front = DepthInfo.y / (DepthInfo.x + depth);
    vec3 at = ray * front;
    float dist = Fade.z > 0.5 ? length(at) : max(length(at.xz), abs(at.y));
    // Distant Horizons n'estompe rien la ou lui-meme n'a rien peint
    float gone = FarInfo.w > 1.5 && paint <= 0.0 ? 0.0 : smoothstep(Fade.x, Fade.y, dist);
    return vec3(front, back, gone);
}

// La profondeur d'un point a cette distance ; au-dela du plan lointain, juste devant le ciel.
float onde_depth(float along) {
    return along > 1.0e8 ? 0.0 : clamp(DepthInfo.y / along - DepthInfo.x, 1.0e-7, 1.0);
}
