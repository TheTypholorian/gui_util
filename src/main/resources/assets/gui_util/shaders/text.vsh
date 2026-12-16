#version 330 core

#include "include/pixels_to_position.glsl"

in vec3 a_Position;
in vec2 a_TexCoord;
in vec4 a_Color;

out vec2 v_TexCoord;
out vec4 v_Color;

void main() {
    gl_Position = pixelsToPosition(a_Position);
    v_TexCoord = a_TexCoord;
    v_Color = a_Color;
}