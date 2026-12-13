#version 330 core

in vec3 a_Position;
in vec4 a_Color;

out vec4 v_Color;

uniform ivec2 u_ScreenSize;

void main() {
    gl_Position = vec4(a_Position.xy / vec2(u_ScreenSize) * 2 - 1, a_Position.z, 1.0);
    v_Color = a_Color;
}