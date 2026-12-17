#version 330 core

layout(std140) uniform u_RectangleInfo {
    vec2 rectangleSize;
    vec2 cornerRadius;
} u_RectangleInfo;

in vec4 v_Color;
in vec2 v_RoundingCoord;

out vec4 f_Color;

void main() {
    vec2 q = abs(v_RoundingCoord - u_RectangleInfo.rectangleSize) - u_RectangleInfo.rectangleSize + u_RectangleInfo.cornerRadius;
    float distance = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - min(u_RectangleInfo.cornerRadius.x, u_RectangleInfo.cornerRadius.y);

    f_Color = v_Color;
    f_Color.a *= 1.0 - smoothstep(0.0, fwidth(distance), distance);
}