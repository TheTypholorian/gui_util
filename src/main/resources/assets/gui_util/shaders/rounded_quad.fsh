#version 330 core

uniform vec2 u_RectangleSize;
uniform vec2 u_CornerRadius;

in vec4 v_Color;
in vec2 v_RoundingCoord;

out vec4 f_Color;

void main() {
    vec2 q = abs(v_RoundingCoord) - u_RectangleSize + u_CornerRadius;
    float value = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - min(u_CornerRadius.x, u_CornerRadius.y);

    if (value > 0) {
        discard;
    }

    f_Color = v_Color;
}