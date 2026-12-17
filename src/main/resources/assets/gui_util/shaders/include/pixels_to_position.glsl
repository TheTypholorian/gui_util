layout(std140) uniform u_PixelInfo {
    mat4 transform;
    ivec2 screenSize;
    ivec2 screenOffset;
} u_PixelInfo;

vec4 pixelsToPosition(vec3 pos) {
    return u_PixelInfo.transform * vec4((pos.xy + u_PixelInfo.screenOffset) / vec2(u_PixelInfo.screenSize) * 2 - 1, pos.z, 1.0);
}