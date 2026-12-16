#version 330 core

uniform sampler2D u_Texture;

in vec2 v_TexCoord;
in vec4 v_Color;

out vec4 f_Color;

void main() {
    f_Color = v_Color;
    f_Color.a *= texture(u_Texture, v_TexCoord).r;
}