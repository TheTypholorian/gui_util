#version 330 core

in vec3 a_Position;
in vec2 a_TexCoord;
in vec4 a_Color;

out vec2 v_TexCoord;
out vec4 v_Color;

uniform ivec2 u_ScreenSize;
uniform ivec2 u_Offset;

void main() {
    gl_Position = vec4((a_Position.xy + u_Offset) / vec2(u_ScreenSize) * 2 - 1, a_Position.z, 1.0);
    v_TexCoord = a_TexCoord;
    v_Color = a_Color;
}