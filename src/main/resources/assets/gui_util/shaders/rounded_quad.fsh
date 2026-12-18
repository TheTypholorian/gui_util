#version 330 core

layout(std140) uniform RectangleInfo {
    vec2 rectangleSize;
    vec2 cornerRadius;
} u_RectangleInfo;

in vec4 v_Color;
in vec2 v_RoundingCoord;

out vec4 f_Color;

void main() {
    vec2 radius = clamp(u_RectangleInfo.cornerRadius, vec2(0.0001), u_RectangleInfo.rectangleSize);
    vec2 delta = abs(v_RoundingCoord - u_RectangleInfo.rectangleSize) - u_RectangleInfo.rectangleSize + radius;
    float distance = length(max(delta, 0.0) / radius) + min(max(delta.x / radius.x, delta.y / radius.y), 0.0) - 1.0;

    f_Color = v_Color;
    f_Color.a *= 1.0 - smoothstep(0.0, fwidth(distance), distance);
}