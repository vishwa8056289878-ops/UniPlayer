//!HOOK MAIN
//!BIND HOOKED
//!DESC UniPlayer Fast Bilateral Denoise

vec4 hook() {
    vec2 pt = HOOKED_pt;
    vec4 c = HOOKED_tex(HOOKED_pos);
    vec3 sum = c.rgb;
    float wSum = 1.0;

    vec2 offsets[4] = vec2[4](
        vec2(pt.x, 0.0), vec2(-pt.x, 0.0),
        vec2(0.0, pt.y), vec2(0.0, -pt.y)
    );
    for (int i = 0; i < 4; i++) {
        vec3 s = HOOKED_tex(HOOKED_pos + offsets[i]).rgb;
        float diff = length(s - c.rgb);
        float w = exp(-diff * diff * 28.0);
        sum += s * w;
        wSum += w;
    }
    return vec4(sum / wSum, c.a);
}
