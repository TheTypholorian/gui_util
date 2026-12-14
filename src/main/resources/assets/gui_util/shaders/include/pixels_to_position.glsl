uniform ivec2 u_ScreenSize;
uniform ivec2 u_Offset = ivec2(0, 0);

vec4 pixelsToPosition(vec3 pos) {
    return vec4((pos.xy + u_Offset) / vec2(u_ScreenSize) * 2 - 1, pos.z, 1.0);
}