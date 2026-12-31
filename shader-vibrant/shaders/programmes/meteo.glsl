// La pluie et la neige.
#include "/lib/reglages.glsl"

#ifdef SOMMET
out vec2 uv;
out vec4 teinte;
out float clarte;

void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    teinte = gl_Color;
    vec2 l = clamp((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy, 0.0, 1.0);
    clarte = l.y * l.y;
    gl_Position = gl_ProjectionMatrix * (gl_ModelViewMatrix * gl_Vertex);
}
#endif

#ifdef FRAGMENT
uniform sampler2D gtexture;
#ifdef SOLEIL
#if MONDE == PLANETE
uniform float lumCielAir;
#define lumCiel vec3(lumCielAir)
#else
uniform vec3 lumCiel;
#endif
uniform vec3 lumDirecte;
#endif
in vec2 uv;
in vec4 teinte;
in float clarte;

/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 sortie;

void main() {
    vec4 c = texture(gtexture, uv) * teinte;
    if (c.a < 0.01) {
        discard;
    }
    c.rgb *= c.rgb;
    // la pluie est fine et grise, la neige pleine et blanche
    float neige = step(0.6, min(c.r, min(c.g, c.b)));
    c.rgb = mix(vec3(dot(c.rgb, vec3(0.45, 0.45, 0.55))) * vec3(0.92, 1.0, 1.12), c.rgb, neige);
    c.a *= mix(0.30, 0.85, neige);
#ifdef SOLEIL
    c.rgb *= (lumCiel + lumDirecte * 0.3) * clarte + 0.01;
#endif
    sortie = c;
}
#endif
