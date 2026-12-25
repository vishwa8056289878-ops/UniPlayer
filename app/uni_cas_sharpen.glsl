//!HOOK MAIN
//!BIND HOOKED
//!DESC UniPlayer CAS Detail Sharpen

#define SHARPEN_STRENGTH 0.55

vec4 hook() {
    vec2 pt = HOOKED_pt;
    vec4 c = HOOKED_tex(HOOKED_pos);
    vec4 n = HOOKED_tex(HOOKED_pos + vec2(0.0, -pt.y));
    vec4 s = HOOKED_tex(HOOKED_pos + vec2(0.0,  pt.y));
    vec4 w = HOOKED_tex(HOOKED_pos + vec2(-pt.x, 0.0));
    vec4 e = HOOKED_tex(HOOKED_pos + vec2( pt.x, 0.0));

    vec3 mn = min(c.rgb, min(min(n.rgb, s.rgb), min(w.rgb, e.rgb)));
    vec3 mx = max(c.rgb, max(max(n.rgb, s.rgb), max(w.rgb, e.rgb)));
    vec3 amp = clamp(min(mn, vec3(1.0) - mx) / max(mx, vec3(0.001)), vec3(0.0), vec3(1.0));
    vec3 weight = sqrt(amp) * (-SHARPEN_STRENGTH * 0.25);

    vec3 outRgb = (c.rgb + (n.rgb + s.rgb + w.rgb + e.rgb) * weight) / (vec3(1.0) + 4.0 * weight);
    return vec4(clamp(outRgb, vec3(0.0), vec3(1.0)), c.a);
}
