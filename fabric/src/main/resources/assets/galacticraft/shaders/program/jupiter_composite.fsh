#version 150

uniform sampler2D DepthSampler;
uniform sampler2D CloudSampler;
uniform sampler2D CloudDepthSampler;
uniform mat4 InverseViewProjection;

in vec2 texCoord;
out vec4 fragColor;

float sampleDepth(vec2 low, vec2 size, vec2 fullSize) {
    return texelFetch(DepthSampler, ivec2((low + 0.5) * fullSize / size), 0).r;
}

void main() {
    float depth = texture(DepthSampler, texCoord).r;
    gl_FragDepth = depth;
    vec2 size = vec2(textureSize(CloudSampler, 0)), fullSize = vec2(textureSize(DepthSampler, 0));
    vec2 point = texCoord * size - 0.5;
    vec2 base = floor(point), f = fract(point);
    // Most pixels contain only clouds and sky after the cube mesh is removed. The filtered read blends four
    // samples, so all must be open, or one that stopped at a cluster thins the cloud around it.
    if (depth >= 0.9999999) {
        float open = 1.0;
        for (int y = 0; y < 2; y++) for (int x = 0; x < 2; x++)
            open = min(open, sampleDepth(clamp(base + vec2(x, y), vec2(0), size - 1.0), size, fullSize));
        if (open >= 0.9999999) {
            fragColor = texture(CloudSampler, texCoord);
            return;
        }
    }
    vec4 clip = InverseViewProjection * vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1);
    float pixelDistance = depth >= 0.9999999 ? 1e6 : length(clip.xyz / clip.w);
    vec4 clouds = vec4(0.0), hidden = vec4(0.0);
    float total = 0.0, best = 0.0;
    for (int y = 0; y < 2; y++) for (int x = 0; x < 2; x++) {
        vec2 low = clamp(base + vec2(x, y), vec2(0), size - 1.0), uv = (low + 0.5) / size;
        float lowDepth = sampleDepth(low, size, fullSize);
        float agreement = 1.0 / (1.0 + abs(depth - lowDepth) * 200.0 / max(1.0 - depth, 1e-6));
        float bilinear = (x == 0 ? 1.0 - f.x : f.x) * (y == 0 ? 1.0 - f.y : f.y);
        vec4 cloud = texture(CloudSampler, uv);
        clouds += cloud * bilinear * agreement;
        total += bilinear * agreement;
        best = max(best, agreement);
        // For thin detail that matches no sample: only the cloud in front of it.
        float cloudDistance = texture(CloudDepthSampler, uv).r * 128.0;
        hidden += cloud * bilinear * clamp(0.5 + (pixelDistance - cloudDistance) * 0.5, 0.0, 1.0);
    }
    if (best > 0.05) {
        fragColor = clouds / max(total, 1e-6);
        return;
    }
    // A gap inside a cluster can be ringed by cluster samples; look one sample further out.
    clouds = vec4(0.0);
    total = 0.0;
    best = 0.0;
    for (int y = -1; y < 3; y++) for (int x = -1; x < 3; x++) {
        if (x >= 0 && x < 2 && y >= 0 && y < 2) continue;
        vec2 low = clamp(base + vec2(x, y), vec2(0), size - 1.0);
        float agreement = 1.0 / (1.0 + abs(depth - sampleDepth(low, size, fullSize)) * 200.0 / max(1.0 - depth, 1e-6));
        vec2 offset = low - point;
        float weight = agreement / (1.0 + dot(offset, offset));
        clouds += texture(CloudSampler, (low + 0.5) / size) * weight;
        total += weight;
        best = max(best, agreement);
    }
    fragColor = best > 0.05 ? clouds / max(total, 1e-6) : hidden;
}
