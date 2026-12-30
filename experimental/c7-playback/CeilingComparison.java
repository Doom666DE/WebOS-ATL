// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/**
 * Test two independent, inclusive filters against a single observed video group.
 * No assumption about ordering, network throughput or decoder support.
 * A match is consistency with a hypothesis, never evidence of a configured cap.
 */
final class CeilingComparison {
    enum Match { UNKNOWN, BOTH, SIZE_ONLY, RATE_ONLY, NEITHER }

    static Match compare(int[] width, int[] height, int[] bitrate, int[] chosen,
                         int maxWidth, int maxHeight, int maxBitrate) {
        if (width == null || height == null || bitrate == null || chosen == null ||
                width.length != height.length || width.length != bitrate.length ||
                width.length > 96 || chosen.length == 0 || chosen.length > width.length ||
                maxWidth <= 0 || maxHeight <= 0 || maxBitrate <= 0) return Match.UNKNOWN;
        boolean[] selected = new boolean[width.length];
        for (int i : chosen) {
            if (i < 0 || i >= selected.length || selected[i]) return Match.UNKNOWN;
            selected[i] = true;
        }
        boolean size = true;
        boolean rate = true;
        for (int i = 0; i < width.length; i++) {
            if (width[i] <= 0 || height[i] <= 0 || bitrate[i] <= 0) return Match.UNKNOWN;
            size &= selected[i] == (width[i] <= maxWidth && height[i] <= maxHeight);
            rate &= selected[i] == (bitrate[i] <= maxBitrate);
        }
        if (size) return rate ? Match.BOTH : Match.SIZE_ONLY;
        return rate ? Match.RATE_ONLY : Match.NEITHER;
    }
}
