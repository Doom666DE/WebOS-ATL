// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/**
 * Can one inclusive upper bound explain several observed track selections?
 * Only submit comparable groups. An intersection is a hypothesis, never a setting.
 */
final class SharedCeiling {
    private int lower, upper = Integer.MAX_VALUE;
    private int highGroup = -1, highIndex = -1, lowGroup = -1, lowIndex = -1;
    private int groups;
    private boolean invalid;

    /** Reject the entire comparison if a group is incomplete or ambiguous. */
    void include(int[] values, int... selected) {
        if (invalid) return;
        if (values == null || values.length == 0 || values.length > 96 ||
            selected == null || selected.length == 0 || selected.length > values.length) {
            invalid = true;
            return;
        }
        boolean[] used = new boolean[values.length];
        for (int i : selected) {
            if (i < 0 || i >= values.length || used[i]) {
                invalid = true;
                return;
            }
            used[i] = true;
        }
        for (int i = 0; i < values.length; i++) {
            int v = values[i];
            if (v <= 0) {
                invalid = true;
                return;
            }
            if (used[i] && v > lower) {
                lower = v;
                highGroup = groups;
                highIndex = i;
            } else if (!used[i] && v - 1 < upper) {
                upper = v - 1;
                lowGroup = groups;
                lowIndex = i;
            }
        }
        groups++;
    }

    /** Zero-based group/index of largest inclusion and smallest exclusion. */
    String result() {
        if (invalid || groups == 0) return "unknown";
        if (lowGroup < 0) return "at-least " + lower;
        String witnesses = " included=" + highGroup + "/" + highIndex
                         + " excluded=" + lowGroup + "/" + lowIndex;
        if (lower > upper) return "conflict" + witnesses;
        return "possible " + lower + ".." + upper + witnesses;
    }
}
