#version 330 core

in vec4 v_Color;
in vec2 v_RoundingCoord;

out vec4 f_Color;

void main() {
    float distance = length(v_RoundingCoord);

    f_Color = v_Color;
    f_Color.a *= 1.0 - smoothstep(1.0 - fwidth(distance), 1.0 + fwidth(distance), distance);
}
