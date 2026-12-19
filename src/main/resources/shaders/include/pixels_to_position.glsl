layout(std140) uniform PixelInfo {
    ivec2 screenSize;
    ivec2 screenOffset;
} u_PixelInfo;

vec4 pixelsToPosition(vec3 pixels) {
    return vec4((pixels.xy + u_PixelInfo.screenOffset) / vec2(u_PixelInfo.screenSize) * 2 - 1, pixels.z, 1.0);
}