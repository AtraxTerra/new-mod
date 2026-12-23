#version 330

// Turns a picture of sub-levels into a drawing: few colors with dithering, lines at the edges, and a border that fades out

uniform sampler2D ColorSampler;
uniform sampler2D DepthSampler;
uniform sampler2D PaletteSampler;
uniform sampler2D DitherSampler;

layout(std140) uniform DiagramStyle {
    vec4 LineColor;
    vec4 LineShadowColor;
    vec4 Style; // x: the row of the palette, y: how large the visible part is
};

in vec2 texCoord;

out vec4 fragColor;

const float LEVELS = 32.0;
const float CONTRAST = 1.8;
const float BRIGHTNESS = 0.18;

// Depths are reversed: 0 is where nothing is
float distance_at(ivec2 pixel) {
    ivec2 last = textureSize(DepthSampler, 0) - 1;
    return 1.0 - texelFetch(DepthSampler, clamp(pixel, ivec2(0), last), 0).r;
}

float tone(vec3 color, float gain) {
    float luminosity = dot(color, vec3(0.299, 0.587, 0.114)) * gain;
    luminosity = clamp((luminosity - 0.5 + BRIGHTNESS) * CONTRAST + 0.5, 0.0, 1.0);
    return max(floor(luminosity * LEVELS) / LEVELS - 0.00001, 0.0);
}

// Picks one of the two nearest of the given steps, more often the nearer one
float dither(float value, float steps) {
    vec2 uv = texCoord * vec2(textureSize(ColorSampler, 0)) / vec2(textureSize(DitherSampler, 0));
    float threshold = texture(DitherSampler, uv).r * 0.99 + 0.005;
    float position = value * steps;
    return (floor(position) + step(threshold, fract(position))) / steps;
}

vec4 outline(ivec2 pixel, float center) {
    vec4 differences = abs(center - vec4(
            distance_at(pixel - ivec2(1, 0)), distance_at(pixel + ivec2(1, 0)),
            distance_at(pixel - ivec2(0, 1)), distance_at(pixel + ivec2(0, 1))));
    differences = pow(differences, vec4(1.04));

    float strength = min(clamp(dot(differences, vec4(1.0)), 0.0, 1.0) * 20.0, 1.0);
    bool shadow = differences.x > differences.y || differences.z > differences.w;
    vec4 line = shadow ? LineShadowColor : LineColor;
    return vec4(line.rgb, line.a * strength);
}

float box_distance(vec2 position, vec2 center, vec2 extent) {
    vec2 outside = abs(position - center) - extent;
    return length(max(outside, 0.0)) + min(max(outside.x, outside.y), 0.0);
}

// How far a pixel is out of the visible part, which leaves room for the buttons at the left and the right
float border_distance(vec2 position, vec2 size) {
    float sheet = box_distance(position, size * 0.5, size / vec2(2.3, 2.4) / Style.y);
    float rotationButtons = box_distance(position, vec2(238.0, 175.0), vec2(25.0, 26.0));
    float optionButtons = box_distance(position, vec2(12.0, 161.0), vec2(25.0, 66.0));
    return max(-min(rotationButtons, optionButtons), sheet);
}

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    vec2 size = vec2(textureSize(ColorSampler, 0));
    float center = distance_at(pixel);

    float shade = dither(tone(texelFetch(ColorSampler, pixel, 0).rgb, 1.7), float(textureSize(PaletteSampler, 0).x) * 1.5 - 1.0);
    vec3 color = texture(PaletteSampler, vec2(shade, Style.x)).rgb;
    vec4 line = outline(pixel, center);

    float border = 1.0 - border_distance(texCoord * size, size) * 0.08;
    float visible = dither(tone(vec3(border), 1.0), float(textureSize(PaletteSampler, 0).x) - 1.0);

    fragColor = vec4(mix(color, line.rgb, line.a), center <= 0.99 ? visible : 0.0);
}
