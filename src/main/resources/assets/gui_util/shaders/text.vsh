#version 330 core

#include "include/pixels_to_position.glsl"

in vec3 a_Position;
in vec2 a_TexCoord;

out vec2 v_TexCoord;

void main() {
    gl_Position = pixelsToPosition(a_Position);
    v_TexCoord = a_TexCoord;
}