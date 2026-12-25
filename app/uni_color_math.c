#include <math.h>

float uni_compute_quality_score(int ram_mb, int cpu_cores, int is_64bit) {
    float base = (ram_mb / 1024.0f) * 12.0f + (cpu_cores * 4.5f) + (is_64bit ? 20.0f : 0.0f);
    if (base > 100.0f) return 100.0f;
    if (base < 15.0f) return 15.0f;
    return base;
}

float uni_recommend_sharpen(int ram_mb, int is_64bit) {
    if (is_64bit && ram_mb >= 6000) return 0.30f;
    if (ram_mb >= 4000) return 0.15f;
    return 0.0f;
}

int uni_recommend_vd_queue_mb(int ram_mb, int is_64bit) {
    if (!is_64bit) {
        // 32-bit ARM (armeabi-v7a / x86): keep virtual memory safe from OOM
        return (ram_mb >= 3000) ? 64 : 40;
    }
    if (ram_mb >= 7500) return 180;
    if (ram_mb >= 5000) return 128;
    if (ram_mb >= 3500) return 96;
    return 64;
}

int uni_recommend_lavc_threads(int cpu_cores, int is_64bit) {
    if (!is_64bit) {
        return (cpu_cores >= 4) ? 4 : cpu_cores;
    }
    if (cpu_cores >= 8) return 8;
    return (cpu_cores > 0) ? cpu_cores : 4;
}
