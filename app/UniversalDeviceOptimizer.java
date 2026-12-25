package com.neonglass.player;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

public final class UniversalDeviceOptimizer {
    static {
        try {
            System.loadLibrary("uniplayer_native");
        } catch (Throwable ignored) {
        }
    }

    public static native float nativeQualityScore(int ramMb, int cores, boolean is64Bit);
    public static native float nativeRecommendedSharpen(int ramMb, boolean is64Bit);
    public static native int nativeRecommendedVdQueueMb(int ramMb, boolean is64Bit);
    public static native int nativeRecommendedLavcThreads(int cores, boolean is64Bit);

    public static boolean is64BitDevice() {
        return Build.SUPPORTED_64_BIT_ABIS != null && Build.SUPPORTED_64_BIT_ABIS.length > 0;
    }

    public static String getPrimaryAbi() {
        return (Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0)
                ? Build.SUPPORTED_ABIS[0]
                : "universal";
    }

    public static String getSupportedAbisSummary() {
        if (Build.SUPPORTED_ABIS == null || Build.SUPPORTED_ABIS.length == 0) return "universal";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Build.SUPPORTED_ABIS.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(Build.SUPPORTED_ABIS[i]);
        }
        return sb.toString();
    }

    public static int getTotalRamMb(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) {
            am.getMemoryInfo(mi);
            return (int) (mi.totalMem / (1024L * 1024L));
        }
        return 4096;
    }

    public static String recommendedCacheSize(Context context) {
        int totalMb = getTotalRamMb(context);
        boolean is64 = is64BitDevice();
        if (!is64) return (totalMb >= 3000) ? "96MiB" : "64MiB";
        if (totalMb >= 7500) return "220MiB";
        if (totalMb >= 4000) return "150MiB";
        return "96MiB";
    }

    public static String recommendedBackCacheSize(Context context) {
        int totalMb = getTotalRamMb(context);
        boolean is64 = is64BitDevice();
        if (!is64) return "24MiB";
        if (totalMb >= 7500) return "75MiB";
        if (totalMb >= 4000) return "50MiB";
        return "32MiB";
    }

    public static String recommendedVdQueueSize(Context context) {
        int ramMb = getTotalRamMb(context);
        boolean is64 = is64BitDevice();
        try {
            int mb = nativeRecommendedVdQueueMb(ramMb, is64);
            return mb + "MiB";
        } catch (Throwable t) {
            return is64 ? "128MiB" : "48MiB";
        }
    }

    public static int recommendedLavcThreads() {
        int cores = Math.max(2, Runtime.getRuntime().availableProcessors());
        boolean is64 = is64BitDevice();
        try {
            return nativeRecommendedLavcThreads(cores, is64);
        } catch (Throwable t) {
            return is64 ? Math.min(8, cores) : Math.min(4, cores);
        }
    }

    public static String recommendedScaler(Context context) {
        int totalMb = getTotalRamMb(context);
        if (is64BitDevice() && totalMb >= 6000) return "bilinear";
        return "bilinear";
    }

    public static float getDeviceScore(Context context) {
        int ramMb = getTotalRamMb(context);
        boolean is64 = is64BitDevice();
        try {
            return nativeQualityScore(ramMb, Runtime.getRuntime().availableProcessors(), is64);
        } catch (Throwable t) {
            return is64 ? 75f : 45f;
        }
    }
}
