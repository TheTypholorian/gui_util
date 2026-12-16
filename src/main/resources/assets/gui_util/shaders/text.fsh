#version 330 core

uniform sampler2D u_Texture;
uniform vec4 u_ColorMultiplier;

in vec2 v_TexCoord;

out vec4 f_Color;

void main() {
    f_Color = vec4(u_ColorMultiplier.rgb, u_ColorMultiplier.a * texture(u_Texture, v_TexCoord).r);
}