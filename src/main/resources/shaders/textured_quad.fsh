#version 330 core

uniform sampler2D u_Texture;

in vec4 v_Color;
in vec2 v_TexCoord;

out vec4 f_Color;

void main() {
    f_Color = v_Color;

    #ifdef SINGLE_CHANNEL
    f_Color.a *= texture(u_Texture, v_TexCoord).r;
    #else
    f_Color *= texture(u_Texture, v_TexCoord);
    #endif
}