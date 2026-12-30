// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Convert a measured presentation position into bounded progress. */
final class PlaybackClock {
    private static final long FRAME_TICKS_US = 1001L * 1_000_000L;

    static long presentedUs(int positionMs, long baseUs, int scale, int samples) {
        if (positionMs < 0 || baseUs < 0 || scale <= 0 || samples <= 0) return -1;
        long elapsed = positionMs * 1000L - baseUs;
        if (elapsed <= 0 || elapsed > Long.MAX_VALUE / scale) return -1;
        long frame = Math.min(samples - 1L, elapsed * scale / FRAME_TICKS_US);
        return frame * FRAME_TICKS_US / scale;
    }

    static int timingFrames(boolean active, int ms, int packets, long sent, int ticks) {
        if (!active || ms <= 0 || packets <= 0 || sent < 0
                || (ticks != 1024 && ticks != 1536)) return 0;
        long limit = Math.min(ms * 48L, packets * (long) ticks);
        return (int) Math.max(0, Math.min(4096, limit - sent));
    }
}
