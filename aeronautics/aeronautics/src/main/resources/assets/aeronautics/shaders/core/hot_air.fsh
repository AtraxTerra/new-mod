#version 330

uniform sampler2D SideSampler;
uniform sampler2D TopSampler;

in vec2 texCoord0;
in vec4 vertexColor;
flat in float horizontal;

out vec4 fragColor;

void main() {
    vec4 color = (horizontal > 0.5 ? texture(TopSampler, texCoord0) : texture(SideSampler, texCoord0)) * vertexColor;
    if (color.a < 0.01) {
        discard;
    }
    fragColor = color;
}
