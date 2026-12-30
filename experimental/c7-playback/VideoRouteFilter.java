// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/**
 * Diagnostic opt-out for alternate video routes. Never introduces a format,
 * renames a decoder, changes its capabilities or touches session policy.
 */
final class VideoRouteFilter {
    private VideoRouteFilter() {}

    static String[][] subset(String[][] available, String mode) {
        boolean skipHevc = "avc".equals(mode);
        if (available == null || (!skipHevc && !"nodv".equals(mode))) return available;
        int n = 0;
        for (String[] row : available) {
            if (!omit(row, skipHevc)) n++;
        }
        if (n == available.length) return available;
        String[][] out = new String[n][];
        int i = 0;
        for (String[] row : available) {
            if (!omit(row, skipHevc)) out[i++] = row;
        }
        return out;
    }

    private static boolean omit(String[] row, boolean skipHevc) {
        return row != null && row.length == 2 &&
            ("video/dolby-vision".equalsIgnoreCase(row[1]) ||
             (skipHevc && "video/hevc".equalsIgnoreCase(row[1])));
    }
}
