#version 150

uniform vec4 Bounds;  // quad half-size, track half-size
uniform vec4 State;   // kind, travel, pressure, focus
uniform vec4 Tint;
uniform vec2 Switch;
uniform vec4 Satellite; // offset from the island centre, half-width and radius
uniform vec4 ColorModulator;
in vec2 texCoord0;
out vec4 fragColor;

float capsule(vec2 p, vec2 h, float radius) {
    vec2 d = abs(p) - h + radius;
    return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - radius;
}

float coverage(float d, float aa) {
    return clamp(0.5 - d / aa, 0.0, 1.0);
}

// Compose in premultiplied space, unpremultiply once for the standard GUI blend.
vec4 over(vec4 dst, vec3 color, float a) {
    return mix(dst, vec4(color, 1.0), clamp(a, 0.0, 1.0));
}

float islandDistance(vec2 p, vec2 size, float radius) {
    float a = capsule(p, size, radius);
    if (Satellite.w <= 0.0) return a;
    float b = capsule(p - Satellite.xy, Satellite.zw, Satellite.w);
    // Keep a soft neck until the statistics capsule actually separates.
    float k = Satellite.w * 0.68;
    float bridge = max(0.0, k - abs(a - b));
    return min(a, b) - bridge * bridge / (4.0 * k);
}

vec4 island(vec2 p, vec2 size, float pixel) {
    float radius = min(State.y, min(size.x, size.y));
    float edge = islandDistance(p, size, radius);
    float aa = max(pixel, 1.08 * fwidth(edge));
    float shifted = islandDistance(p - vec2(0.0, 1.4 + State.z * 2.4), size, radius);
    float shade = exp(-max(0.0, shifted) / (2.4 + State.z * 4.0));
    shade *= 1.0 - smoothstep(13.0, 19.0, shifted);
    float penumbra = exp(-max(0.0, edge) / 10.0) * (1.0 - smoothstep(13.0, 22.0, edge));
    vec4 result = vec4(0.0, 0.0, 0.0, shade * (0.25 + State.z * 0.25) + penumbra * State.z * 0.10);
    float border = coverage(edge - 0.68 * pixel, aa);
    float top = clamp(0.5 - 0.5 * p.y / size.y, 0.0, 1.0);
    result = over(result, vec3(0.45, 0.47, 0.52), border * (0.18 + 0.22 * top + 0.12 * State.w));
    return over(result, vec3(0.002, 0.002, 0.004), coverage(edge, aa));
}

float profile(vec2 spoke, float power, out vec2 normal) {
    if (power <= 2.001) {
        float len = length(spoke);
        normal = spoke / max(len, 0.001);
        return len;
    }
    vec2 q = abs(spoke) / max(0.001, max(abs(spoke.x), abs(spoke.y)));
    vec2 g = sign(spoke) * pow(q, vec2(power - 1.0));
    normal = g / max(length(g), 0.001);
    return max(abs(spoke.x), abs(spoke.y)) * pow(max(0.0, dot(q, abs(g))), 1.0 / power);
}

vec4 control(vec2 p, vec2 track, float px) {
    bool toggle = State.x < 0.5;
    float t = clamp(State.y, 0.0, 1.0);
    float pressure = clamp(State.z, 0.0, 1.0);
    float focus = State.w;
    float height = toggle ? track.y : 5.3;
    float rest = toggle ? height * 0.84 : height * 0.88;
    float radius = mix(rest, height * (toggle ? 1.40 : 1.33), pressure) + 0.17 * focus;
    float aspect = toggle ? 1.54 : 1.46;
    float hw = radius * mix(aspect, toggle ? 1.42 : 1.59, pressure);
    float travel = toggle ? max(track.x - rest * aspect - 0.94, 0.0) : track.x;
    vec2 q = p - vec2(mix(-travel, travel, t), 0.0);
    vec2 halfKnob = vec2(hw, radius);
    vec2 spoke = vec2(q.x - clamp(q.x, radius - hw, hw - radius), q.y);
    vec2 n;
    float power = toggle ? max(Switch.x, 2.0) : 2.0;
    float d = profile(spoke, power, n) - radius;
    float aa = max(px, fwidth(d) * 1.05);
    float face = coverage(d, aa);
    float shoulder = smoothstep(0.15, 1.0, clamp(1.0 + d / radius, 0.0, 1.0));
    float shadow = capsule(q - vec2(0.0, 0.85), halfKnob, radius);
    float drop = exp(-max(0.0, shadow) / (1.35 + 0.86 * pressure));
    float contact = exp(-abs(d) / max(px, 0.51));
    vec4 result = vec4(0.0, 0.0, 0.0, drop * 0.31 + contact * (0.09 + 0.10 * pressure));

    // Sample the actual local rail shape through the glass. It bends away at the lip.
    float lip = smoothstep(0.50, 1.0, shoulder);
    float lens = toggle ? Switch.y : 1.0;
    float gain = 2.0 * lens / (1.0 + lens);
    vec2 refracted = p + pressure * gain * (n * radius * (0.30 * shoulder + 0.30 * lip) - q * 0.12);
    vec2 sampleAt = refracted;
    vec2 unused;
    float span = max(0.0, track.x - track.y);
    float edge = profile(sampleAt - vec2(clamp(sampleAt.x, -span, span), 0.0), power, unused) - track.y;
    float outer = profile(p - vec2(clamp(p.x, -span, span), 0.0), power, unused) - track.y;
    float mask = mix(coverage(outer, px * 1.1), coverage(edge, px * 1.1 + pressure * (0.42 + 0.52 * px)), face);
    edge = mix(outer, edge, face);
    sampleAt = mix(p, refracted, face);
    vec3 neutral = toggle ? vec3(0.285, 0.287, 0.31) : vec3(0.215, 0.22, 0.24);
    float amount = smoothstep(0.08, 0.92, t);
    if (!toggle) {
        float end = mix(-track.x, track.x, t);
        float fillEdge = length(vec2(max(0.0, sampleAt.x - end + track.y), sampleAt.y)) - track.y;
        amount = coverage(fillEdge, px) * smoothstep(0.0, 0.002, t);
    }
    vec3 rail = mix(neutral, Tint.rgb, amount);
    rail *= 1.0 - 0.12 * exp(-abs(edge) / max(0.25, px)) - 0.04 * pressure * face;
    result = over(result, rail, mask);
    float shoulderShade = exp(-abs(d + 1.5 * px) / max(px * 1.3, 0.6));
    float lipShade = 0.20 + 0.16 * max(0.0, -n.y);
    result = over(result, vec3(0.015), face * pressure * (0.035 + lipShade * shoulderShade));
    if (toggle && lens < 1.0) pressure *= lens;
    vec3 frost = mix(vec3(0.995), vec3(0.80, 0.82, 0.85), pressure);
    float inner = 1.0 - pressure;
    result = over(result, frost, face * (0.075 + 0.925 * inner));
    // The compressed reflection changes colour with the rail behind the lens.
    float caustic = exp(-abs(d + 0.55) / (0.42 + 0.42 * px));
    vec3 bounce = toggle ? mix(neutral, Tint.rgb, amount) : mix(neutral, rail, 0.45);
    result = over(result, bounce, caustic * pressure * face * (toggle ? 0.78 : 0.28));
    float key = dot(n, vec2(-0.49, -0.87172));
    float specular = 0.085 + 0.60 * pow(abs(key), 5.0);
    float reflection = pow(max(0.0, key), 3.0) * shoulder;
    result = over(result, vec3(0.86, 0.94, 1.0), face * pressure * 0.13 * reflection);
    float rim = coverage(abs(d + 0.39 * px) - 0.46 * px, px);
    result = over(result, mix(vec3(1.0), bounce, toggle ? 0.58 : 0.25), rim * specular * (0.25 + pressure * 0.75));
    return result;
}

void main() {
    vec2 p = (texCoord0 * 2.0 - 1.0) * Bounds.xy;
    float px = max(0.001, max(length(dFdx(p)), length(dFdy(p))));
    vec4 color = State.x > 1.5 ? island(p, Bounds.zw, px) : control(p, Bounds.zw, px);
    fragColor = vec4(color.rgb / max(color.a, 0.0001), color.a * Tint.a) * ColorModulator;
}
