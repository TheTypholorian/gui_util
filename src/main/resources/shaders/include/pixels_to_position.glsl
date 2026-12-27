layout(std140) uniform PixelInfo {
    ivec2 screenSize;
    ivec2 screenOffset;
} u_PixelInfo;

vec4 pixelsToPosition(vec3 pixels) {
    vec2 topLeft = (pixels.xy + u_PixelInfo.screenOffset) / vec2(u_PixelInfo.screenSize);
    return vec4(vec2(topLeft.x, 1 - topLeft.y) * 2 - 1, pixels.z, 1.0);
}