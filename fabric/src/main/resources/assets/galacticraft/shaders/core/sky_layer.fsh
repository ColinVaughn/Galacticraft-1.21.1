#version 150

uniform sampler2D Sampler0;
// Shader packs keep their color buffers in linear light; the sky was drawn for the screen.
uniform float Gamma;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord);
    fragColor = vec4(pow(color.rgb, vec3(Gamma)), color.a);
}
