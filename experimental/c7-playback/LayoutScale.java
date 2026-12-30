// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Cross-check Android layout units. Do not treat dp as a limit on video pixels. */
final class LayoutScale {
    private LayoutScale() {}

    static int dp(int pixels, int dpi) {
        if (pixels <= 0 || pixels > 32768 || dpi < 80 || dpi > 640) return -1;
        return pixels * 160 / dpi;
    }

    static String check(int widthPx, int heightPx, int metricsDpi, int configDpi,
            int widthDp, int heightDp, int smallestDp) {
        int w = dp(widthPx, metricsDpi);
        int h = dp(heightPx, metricsDpi);
        if (w <= 0 || h <= 0 || widthDp <= 0 || heightDp <= 0) return "unknown";
        if (widthDp != w || heightDp != h) return "dimensions";
        if (smallestDp != Math.min(w, h)) return "smallest";
        if (configDpi == 0) return "unspecified";
        return configDpi == metricsDpi ? "consistent" : "density";
    }
}
