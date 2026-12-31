// La place du centre du pixel de texture que montre ce fragment. L'ombre et les reflets s'y calculent : ils suivent le dessin
// des blocs, comme sur Bedrock, et tournent avec les vehicules et les creatures, puisque c'est leur propre texture qui decide.
vec3 auPixel(vec3 pos, vec2 uv) {
    vec2 taille = vec2(textureSize(gtexture, 0));
    vec2 a = dFdx(uv);
    vec2 b = dFdy(uv);
    vec3 pa = dFdx(pos);
    vec3 pb = dFdy(pos);
    float det = a.x * b.y - a.y * b.x;
    vec2 large = (abs(a) + abs(b)) * taille;
    // au loin, un pixel de l'ecran en couvre plusieurs de la texture : il n'y a plus rien a caler
    if (max(large.x, large.y) > 1.0 || abs(det) < 1.0e-20) {
        return pos;
    }
    vec2 t = uv * taille;
    vec2 d = (floor(t) + 0.5 - t) / taille;
    return pos + (pa * (d.x * b.y - d.y * b.x) + pb * (a.x * d.y - a.y * d.x)) / det;
}
