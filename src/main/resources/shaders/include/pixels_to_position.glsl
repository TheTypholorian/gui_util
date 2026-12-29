layout(std140) uniform PixelInfo {
    mat4 transform;
    ivec2 screenSize;
} u_PixelInfo;

vec4 pixelsToPosition(vec3 pixels) {
    vec4 transformed = u_PixelInfo.transform * vec4(pixels, 1.0);
    transformed.y = u_PixelInfo.screenSize.y - transformed.y;
    transformed.xy /= vec2(u_PixelInfo.screenSize);
    transformed.xy = transformed.xy * 2 - 1;
    return transformed;
}