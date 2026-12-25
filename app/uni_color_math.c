#include <math.h>

float uni_compute_quality_score(int ram_mb, int cpu_cores, int is_64bit) {
    float base = (ram_mb / 1024.0f) * 12.0f + (cpu_cores * 4.5f) + (is_64bit ? 20.0f : 0.0f);
    if (base > 100.0f) return 100.0f;
    if (base < 15.0f) return 15.0f;
    return base;
}

float uni_recommend_sharpen(int ram_mb, int is_64bit) {
    if (is_64bit && ram_mb >= 6000) return 0.35f;
    if (ram_mb >= 4000) return 0.20f;
    return 0.0f;
}
