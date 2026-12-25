#include <jni.h>

extern "C" {
    float uni_compute_quality_score(int ram_mb, int cpu_cores, int is_64bit);
    float uni_recommend_sharpen(int ram_mb, int is_64bit);
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_neonglass_player_UniversalDeviceOptimizer_nativeQualityScore(
        JNIEnv*, jclass, jint ramMb, jint cores, jboolean is64Bit) {
    return uni_compute_quality_score(ramMb, cores, is64Bit ? 1 : 0);
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_neonglass_player_UniversalDeviceOptimizer_nativeRecommendedSharpen(
        JNIEnv*, jclass, jint ramMb, jboolean is64Bit) {
    return uni_recommend_sharpen(ramMb, is64Bit ? 1 : 0);
}
