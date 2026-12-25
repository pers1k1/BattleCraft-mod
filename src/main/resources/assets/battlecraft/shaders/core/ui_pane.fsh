#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform float PaneDetail;
uniform float PaneLift;

uniform vec4 ColorModulator;
uniform vec2 ScreenSize;

uniform vec4 PaneTop;
uniform vec4 PaneBottom;
uniform vec4 PaneShape;
uniform vec4 PaneLens;
uniform vec4 PaneEdge;
uniform vec4 PaneGrade;
uniform vec4 PaneFlow;
uniform vec4 PaneBend;
uniform vec2 PaneCentre;
uniform mat3 PaneWarp;

in vec2 localPoint;
in vec4 vertexColor;

out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);
const float RED_INDEX = 0.985;
const float BLUE_INDEX = 1.015;
const float PROBE_TRAVEL = 200.0;

// Derivatives of distance alone share a normal across each 2x2 fragment block.
// Differentiate the shape analytically and transform its gradient into screen space.
float squircleDistance(vec2 point, vec2 halfSize, float radius, float power, out vec2 gradient) {
    vec2 d = abs(point) - halfSize + radius;
    vec2 corner = max(d, 0.0);
    float scale = max(corner.x, corner.y);
    if (scale < 0.0001) {
        gradient = sign(point) * (d.x > d.y ? vec2(1.0, 0.0) : vec2(0.0, 1.0));
        return max(d.x, d.y) - radius;
    }
    vec2 unit = corner / scale;
    float reach = power <= 2.01 ? length(corner)
            : scale * pow(pow(unit.x, power) + pow(unit.y, power), 1.0 / power);
    gradient = sign(point) * pow(corner / reach, vec2(max(1.0, power - 1.0)));
    return reach - radius;
}

vec4 backdrop(vec2 uv) {
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 coord = uv * size - 0.5;
    vec2 base = floor(coord);
    vec2 f = coord - base;

    vec2 square = f * f;
    vec2 cube = square * f;
    vec2 w0 = (1.0 - 3.0 * f + 3.0 * square - cube) / 6.0;
    vec2 w1 = (4.0 - 6.0 * square + 3.0 * cube) / 6.0;
    vec2 w2 = (1.0 + 3.0 * f + 3.0 * square - 3.0 * cube) / 6.0;
    vec2 w3 = cube / 6.0;

    vec2 near = w0 + w1;
    vec2 far = w2 + w3;
    vec2 lower = (base + w1 / near - 1.0 + 0.5) / size;
    vec2 upper = (base + w3 / far + 1.0 + 0.5) / size;

    vec4 top = mix(texture(Sampler0, vec2(upper.x, lower.y)),
            texture(Sampler0, vec2(lower.x, lower.y)), near.x);
    vec4 bottom = mix(texture(Sampler0, vec2(upper.x, upper.y)),
            texture(Sampler0, vec2(lower.x, upper.y)), near.x);
    return mix(bottom, top, near.y);
}

// WHY: панель догорает в мировой позе, а фрагмент знает только координату снятия; без переноса
// WHY: стекло читает кусок кадра, прибитый к экрану, и рука игрока из него никуда не девается
vec2 warp(vec2 uv) {
    vec3 carried = PaneWarp * vec3(uv, 1.0);
    return carried.z <= 1.0e-5 ? uv : carried.xy / carried.z;
}

float chaosAt(vec2 point, float amount, float drift) {
    if (amount <= 0.001) {
        return 1.0;
    }
    float turn = atan(point.y, point.x);
    float wobble = sin(turn * 3.0 + drift) * 0.62 + sin(turn * 7.0 - drift * 0.7) * 0.38;
    return 1.0 - amount * 0.5 + amount * 0.5 * wobble;
}

float smoothFade(float travel) {
    float clamped = clamp(travel, 0.0, 1.0);
    return clamped * clamped * (3.0 - 2.0 * clamped);
}

float bendAt(float depth, float thickness, float index, float profile) {
    if (depth >= thickness) {
        return 0.0;
    }
    float share = 1.0 - depth / max(thickness, 1.0e-4);
    float incoming = asin(clamp(pow(share, max(profile, 0.05)), 0.0, 1.0));
    float leaving = asin(clamp(sin(incoming) / max(index, 1.0e-4), -1.0, 1.0));
    return -tan(leaving - incoming);
}

vec3 probeColor(float mode, float depth, float thickness, float sweep,
        float reveal, float shown, vec2 spot) {
    float band = clamp(depth / thickness, 0.0, 1.0);
    float travel = clamp(sweep / PROBE_TRAVEL, 0.0, 1.0);
    if (mode < 1.5) {
        return vec3(band, travel, reveal);
    }
    if (mode < 2.5) {
        return vec3(band);
    }
    if (mode < 3.5) {
        return vec3(travel);
    }
    if (mode < 4.5) {
        return backdrop(spot).rgb;
    }
    return vec3(shown);
}

float rimGlow(float outside, float range, float hardness) {
    float reach = max(range, 1.0e-4);
    float base = 1.0 + outside / 1500.0 * pow(500.0 / reach, 2.0) + hardness;
    return clamp(pow(max(base, 0.0), 5.0), 0.0, 1.0);
}

void main() {
    vec2 halfSize = PaneShape.xy;
    vec2 gradient;
    float edge = squircleDistance(localPoint, halfSize, PaneShape.z, PaneEdge.w, gradient);
    bool polished = PaneBend.z > 0.5;
    float unit = max(0.5, PaneBend.w);
    float skirt = max(0.0, PaneEdge.x * chaosAt(localPoint, PaneEdge.y, PaneEdge.z));
    vec2 axisX = dFdx(localPoint);
    vec2 axisY = dFdy(localPoint);
    vec2 slope = vec2(dot(gradient, axisX), dot(gradient, axisY));
    float feather = max(1.05, 1.14 * (abs(slope.x) + abs(slope.y)));
    float steep = length(slope);
    vec2 normal = steep < 1.0e-5 ? vec2(0.0, 0.0) : slope / steep;

    float thickness = max(1.0, PaneLens.x);
    float lifted = polished && PaneLens.y > 1.0 && abs(PaneBend.x * PaneBend.y) > 0.0001 ? PaneLift : 0.0;
    float reachOutside = lifted > 0.0 ? thickness : 0.0;
    if (edge > max(skirt + feather, reachOutside)) {
        discard;
    }

    float depth = -edge;
    float span = PaneLens.w + skirt;
    float reveal = span <= 0.01 ? 1.0 : smoothFade((depth + skirt) / span);
    reveal *= clamp((skirt - edge) / feather + 0.5, 0.0, 1.0);

    vec2 offset;

    float shortSide = min(halfSize.x, halfSize.y);
    float zoom = PaneLens.z * smoothFade(max(0.0, depth) / max(1.0, halfSize.x));
    if (polished) {
        // WHY: ширина полосы уже ограничена высотой. Повторное ослабление съедало линзу на тонких плашках.
        float t = clamp(depth / thickness, 0.0, 1.0);
        float roll = pow(1.0 - t, max(1.0, PaneGrade.w * 0.68));
        float angle = 0.91 * mix(roll, 1.0 - smoothFade(t), 0.52);
        // A lifted pane displaces the background on BOTH sides of its boundary.
        // Limit the gradient so small glyphs stretch instead of folding back into a second copy.
        if (lifted > 0.0) angle = mix(angle, 0.91, lifted);
        float incident = asin(angle);
        float transmitted = asin(clamp(angle / max(1.0, PaneLens.y), 0.0, 1.0));
        float bend = tan(incident - transmitted) * PaneBend.x * PaneBend.y;
        if (lifted > 0.0) {
            float envelope = 1.0 - smoothFade(abs(depth) / thickness);
            float travel = 0.48 * tanh(bend / 0.78) * envelope;
            bend = depth < 0.0 ? travel * lifted : mix(bend, travel, lifted);
        }
        float strength = smoothstep(1.0, 5.5, shortSide / unit);

        // WHY: нормаль маски скачет по диагонали за центром малого угла. У линзы плечо шире полосы.
        float reach = min(shortSide, max(PaneShape.z, 1.6 * thickness));
        vec2 shoulder = sign(localPoint) * max(abs(localPoint) - halfSize + reach, vec2(0.0));
        vec2 direction = vec2(dot(shoulder, axisX), dot(shoulder, axisY));
        direction /= max(length(direction), 0.0001);
        vec2 radial = localPoint / max(halfSize, vec2(1.0));
        vec2 curve = vec2(dot(radial, axisX), dot(radial, axisY));
        vec2 tangent = curve - direction * dot(direction, curve);
        offset = (direction + 0.34 * tangent) * (bend * strength * thickness) / ScreenSize;
        zoom = PaneLens.z * strength * smoothFade(depth / max(1.0, shortSide));
    } else {
        float carry = bendAt(max(0.0, depth), thickness, PaneLens.y, PaneGrade.w);
        offset = normal * carry * PaneBend.x * PaneBend.y * thickness / ScreenSize;
    }
    vec2 straight = gl_FragCoord.xy / ScreenSize;
    vec2 spot = mix(straight, PaneCentre / ScreenSize, zoom);

    // The full-resolution layer is captured before the card and its shadow.
    // Replace the pixels under the moving lens. Never tint or blur the neighbouring UI.
    if (lifted > 0.0 && reveal <= 0.0 && PaneFlow.w < 0.5) {
        if (edge >= thickness) discard;
        vec3 under = texture(Sampler1, warp(spot + offset)).rgb;
        float shade = 0.105 * (1.0 - smoothFade(edge / thickness)) * (1.0 - 0.45 * normal.y);
        fragColor = vec4(under * (1.0 - shade * lifted), vertexColor.a * ColorModulator.a);
        return;
    }
    float spread = PaneGrade.x * 20.0;
    vec3 glass = backdrop(warp(spot + offset)).rgb;
    // The flat interior has a single sample position shared by all three channels.
    if (depth < thickness && spread > 0.0) {
        glass.r = backdrop(warp(spot + offset * (1.0 - (RED_INDEX - 1.0) * spread))).r;
        glass.b = backdrop(warp(spot + offset * (1.0 - (BLUE_INDEX - 1.0) * spread))).b;
    }

    // WHY: кромка вбирает детали исходной сцены, но середина за текстом остаётся матовой.
    if (PaneDetail > 0.0 && depth < thickness) {
        float detail = 1.0 - smoothstep(0.10, 0.95, depth / thickness);
        glass = mix(glass, texture(Sampler1, warp(spot + offset)).rgb, 0.64 * detail);
    }
    float grey = dot(glass, LUMA);
    glass = clamp(mix(vec3(grey), glass, PaneGrade.y) * PaneGrade.z, 0.0, 1.0);

    float rise = clamp((localPoint.y + halfSize.y) / max(1.0, halfSize.y * 2.0), 0.0, 1.0);
    vec4 body = mix(PaneTop, PaneBottom, rise);
    float bodyAlpha = clamp(body.a * PaneShape.w * reveal, 0.0, 1.0);
    vec3 blended = mix(glass, body.rgb, bodyAlpha);

    float sheen = rimGlow(min(edge, 0.0), PaneFlow.x, PaneFlow.y) * PaneFlow.z * 0.7
            * min(1.0, steep) * (1.0 - smoothstep(-0.5 * feather, 0.5 * feather, edge));
    if (polished) {
        float inside = max(0.0, depth);
        float rim = max(0.84, 0.52 * unit);
        float reflection = dot(normal, vec2(-0.57, 0.82164));
        float line = 1.0 - smoothstep(rim - 0.5 * feather, rim + 0.5 * feather, inside);
        float falloff = exp(-inside / max(1.0, thickness * 0.44));
        float grazing = pow(abs(reflection), 3.0);
        float light = 0.34 + grazing * (reflection > 0.0 ? 1.18 : 0.78);
        sheen = PaneFlow.z * light * (line + 0.30 * falloff) + sheen * 0.18;
        // A shaded inner lip and luminance-dependent veil hold contrast over bright scenery.
        blended *= 1.0 - 0.19 * falloff * (1.0 - line) - 0.24 * smoothstep(0.46, 0.92, grey);
        blended += vec3(0.013, 0.016, 0.021) * (1.0 - rise);
        float noise = fract(52.982 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
        blended += (noise - 0.5) / 255.0;
    }
    vec3 sheenTint = mix(vec3(1.0), body.rgb, bodyAlpha * 0.5);
    blended = mix(blended, sheenTint, clamp(sheen, 0.0, 1.0));

    float shown = reveal * vertexColor.a * ColorModulator.a;
    if (lifted > 0.0) {
        vec3 under = texture(Sampler1, warp(spot + offset)).rgb;
        blended = mix(under, blended, reveal);
        shown = vertexColor.a * ColorModulator.a;
    }
    if (PaneFlow.w > 0.5) {
        fragColor = vec4(probeColor(PaneFlow.w, max(0.0, depth), thickness,
                length(offset * ScreenSize), reveal, shown, warp(straight)), 1.0);
        return;
    }
    fragColor = vec4(blended * vertexColor.rgb * ColorModulator.rgb, shown);
}
