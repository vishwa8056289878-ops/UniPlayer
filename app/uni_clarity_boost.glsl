//!HOOK MAIN
//!BIND HOOKED
//!DESC UniPlayer Local Clarity Boost

vec4 hook() {
    vec2 pt = HOOKED_pt * 2.0;
    vec4 c = HOOKED_tex(HOOKED_pos);
    vec3 blur = (
        HOOKED_tex(HOOKED_pos + vec2(-pt.x, -pt.y)).rgb +
        HOOKED_tex(HOOKED_pos + vec2( pt.x, -pt.y)).rgb +
        HOOKED_tex(HOOKED_pos + vec2(-pt.x,  pt.y)).rgb +
        HOOKED_tex(HOOKED_pos + vec2( pt.x,  pt.y)).rgb
    ) * 0.25;

    vec3 detail = c.rgb - blur;
    vec3 enhanced = c.rgb + detail * 0.35;
    return vec4(clamp(enhanced, vec3(0.0), vec3(1.0)), c.a);
}
