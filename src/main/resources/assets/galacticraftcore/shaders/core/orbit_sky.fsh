#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 0) out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord0) * ColorModulator;
#ifdef PLANET_DISC
    float radius = length(texCoord0 * 2.0 - 1.0);
    float edge = max(fwidth(radius), 0.001);
    fragColor.a *= 1.0 - smoothstep(1.0 - edge, 1.0, radius);
#endif
#ifdef SUN_GLOW
    // The legacy glow textures have an opaque black or near-black border.
    const float blackLevel = 3.0 / 255.0;
    fragColor.rgb = max(fragColor.rgb - blackLevel, 0.0) / (1.0 - blackLevel);
#endif
    if (fragColor.a == 0.0) {
        discard;
    }
    // Minecraft uses reversed depth. The sky appears only over cleared pixels.
    gl_FragDepth = 0.0;
}
