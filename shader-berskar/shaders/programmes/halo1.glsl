// Le halo, premiere passe, au quart de l'image : ne garde que ce qui eblouit.
#include "/lib/reglages.glsl"
#ifdef SOMMET
#include "/programmes/plein_ecran.glsl"
#endif
#ifdef FRAGMENT
uniform sampler2D colortex0;
uniform float viewWidth;
uniform float viewHeight;
in vec2 uv;
/* RENDERTARGETS: 2 */
layout(location = 0) out vec4 sortie;
void main() {
    vec2 px = 1.0 / vec2(viewWidth, viewHeight);
    // quatre prises lissees : les seize pixels sous celui-ci, sans en sauter un
    vec3 c = textureLod(colortex0, uv + vec2(-px.x, -px.y), 0.0).rgb + textureLod(colortex0, uv + vec2(px.x, -px.y), 0.0).rgb
            + textureLod(colortex0, uv + vec2(-px.x, px.y), 0.0).rgb + textureLod(colortex0, uv + px, 0.0).rgb;
    c = min(c * 0.25, vec3(24.0));
    float l = dot(c, vec3(0.25, 0.60, 0.15));
    sortie = vec4(c * (max(l - 0.85, 0.0) / (l + 0.35)), 1.0);
}
#endif
