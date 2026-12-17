#version 330 core

#include "include/pixels_to_position.glsl"

in vec3 a_Position;
in vec4 a_Color;
in vec2 a_RoundingCoord;

out vec4 v_Color;
out vec2 v_RoundingCoord;

void main() {
    gl_Position = pixelsToPosition(a_Position);
    v_Color = a_Color;
    v_RoundingCoord = a_RoundingCoord;
}