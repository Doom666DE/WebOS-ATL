// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Feasibility of a single upper bound. Never infer a configured limit from this interval. */
final class CeilingRange {
    final int minimum;
    final int maximum;

    private CeilingRange(int minimum, int maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
    }

    /** Returns null for incomplete input, no exclusions or a contradictory subset. */
    static CeilingRange possible(int[] values, int... included) {
        if (values == null || included == null || included.length == 0 ||
                included.length >= values.length || values.length > 96) return null;
        boolean[] keep = new boolean[values.length];
        for (int i : included) {
            if (i < 0 || i >= values.length || keep[i]) return null;
            keep[i] = true;
        }
        int low = 0;
        int high = Integer.MAX_VALUE;
        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0) return null;
            if (keep[i]) low = Math.max(low, values[i]);
            else high = Math.min(high, values[i] - 1);
        }
        return low > high ? null : new CeilingRange(low, high);
    }
}
