#version 330 core

#include "include/pixels_to_position.glsl"

in vec3 a_Position;
in vec4 a_Color;

out vec4 v_Color;

void main() {
    gl_Position = pixelsToPosition(a_Position);
    v_Color = a_Color;
}