#version 330

layout(std140) uniform ThemeBackgroundData {
    float time;
    vec2 mouse;
    vec2 resolution;
};

layout(location = 0) out vec4 fragColor;

const vec3 CHAMBER_TOP = vec3(0.024, 0.043, 0.078);
const vec3 CHAMBER_BOTTOM = vec3(0.043, 0.102, 0.188);
const vec3 DEEP_ICE = vec3(0.047, 0.227, 0.361);
const vec3 FROST_BLUE = vec3(0.490, 0.827, 0.988);
const vec3 RIME = vec3(0.804, 0.922, 0.980);

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x),
        mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x),
        u.y
    );
}

float fbm(vec2 p) {
    float sum = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        sum += noise(p) * amplitude;
        p = p * 2.03 + 17.1;
        amplitude *= 0.5;
    }
    return sum;
}

float shaft(vec2 uv, float offset, float width) {
    float d = abs(uv.x - offset - (uv.y - 0.5) * 0.45) / width;
    return 1.0 - smoothstep(0.7, 1.0, d);
}

float snow(vec2 p, float scale, float speed, float radius) {
    p *= scale;
    p.y += time * speed;
    float column = floor(p.x);
    p.y += hash(vec2(column, scale)) * 9.0;
    vec2 cell = vec2(column, floor(p.y));
    float seed = hash(cell + scale);
    vec2 center = vec2(0.5 + 0.28 * sin(time * 0.4 + seed * 6.28), 0.3 + 0.4 * hash(cell + 3.7));
    float d = length(fract(p) - center);
    return smoothstep(radius, 0.0, d) * step(0.45, seed);
}

void main() {
    vec2 uv = gl_FragCoord.xy / resolution;
    float aspect = resolution.x / resolution.y;
    vec2 p = vec2((uv.x - 0.5) * aspect, uv.y);
    vec2 drift = (mouse / resolution - 0.5) * 0.02;

    vec3 color = mix(CHAMBER_BOTTOM, CHAMBER_TOP, uv.y);

    vec2 glow = (p - vec2(0.0, 0.64) + drift) / vec2(0.62, 0.42);
    color = mix(color, DEEP_ICE, 0.8 * exp(-dot(glow, glow)));

    float light = shaft(p + drift, -0.44, 0.09) + shaft(p + drift, -0.24, 0.03)
        + shaft(p + drift, 0.31, 0.12) + shaft(p + drift, 0.55, 0.04);
    color = mix(color, FROST_BLUE, light * 0.05 * (0.45 + 0.55 * uv.y));

    float fog = fbm(vec2(p.x * 1.6 - time * 0.03, uv.y * 2.6 + time * 0.015));
    color = mix(color, FROST_BLUE, smoothstep(0.4, 0.85, fog) * 0.3 * pow(1.0 - min(uv.y * 1.8, 1.0), 1.4));

    float flakes = snow(p + drift, 9.0, 0.32, 0.07) * 0.5
        + snow(p + drift * 0.6 + 3.1, 17.0, 0.42, 0.08) * 0.32
        + snow(p + drift * 0.3 + 7.7, 30.0, 0.5, 0.1) * 0.2;
    color += RIME * flakes;

    vec2 edge = abs(uv - 0.5) * 2.0;
    float rim = pow(clamp((max(edge.x, edge.y) - 0.7) / 0.3, 0.0, 1.0), 1.8);
    color = mix(color, RIME, rim * smoothstep(0.35, 0.8, fbm(p * 9.0)) * 0.16);

    color *= 1.0 - 0.3 * dot(edge, edge) * 0.5;
    color += (hash(gl_FragCoord.xy) - 0.5) / 255.0;

    fragColor = vec4(color, 1.0);
}
