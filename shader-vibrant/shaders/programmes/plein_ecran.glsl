// Un triangle... le jeu donne un rectangle : on ne fait que passer.
out vec2 uv;
void main() {
    uv = gl_MultiTexCoord0.xy;
    gl_Position = ftransform();
}
