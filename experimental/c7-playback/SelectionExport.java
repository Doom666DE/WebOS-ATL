// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import java.lang.ref.WeakReference;

/**
 * Recognize the integer sequence in Media3 1.5.1 TrackSelectionParameters.toBundle().
 * Feed a single thread's integer writes and the final disabled-types array marker.
 * A match is a serialized candidate, never proof that a player applied it.
 * The wire layout is version-specific. Ignore other versions on mismatch.
 */
final class SelectionExport {
    private static final String ORDER = "6789abcdefp2ij4qr";
    private WeakReference<Object> owner;
    private int step;
    private final int[] fields = new int[ORDER.length()];

    private void clear() {
        owner = null;
        step = 0;
        java.util.Arrays.fill(fields, 0);
    }

    void integer(Object bundle, String key, int value) {
        if (bundle == null) return;
        if ("6".equals(key)) {
            clear();
            owner = new WeakReference<>(bundle);
        }
        if (owner == null || owner.get() != bundle) return;
        if (key == null || key.length() != 1 || step >= ORDER.length()
                || ORDER.charAt(step) != key.charAt(0) || value < 0) {
            clear();
            return;
        }
        fields[step++] = value;
    }

    int[] end(Object bundle, String key) {
        if (bundle == null || owner == null || owner.get() != bundle) return null;
        try {
            if (!"o".equals(key) || step != ORDER.length()) return null;
            for (int i = 0; i < 4; i++) {
                if (fields[i] == 0 || fields[i] < fields[i + 4]) return null;
            }
            if (fields[8] == 0 || fields[9] == 0 || fields[12] == 0 || fields[13] == 0) return null;
            return new int[]{fields[0], fields[1], fields[2], fields[3],
                    fields[8], fields[9], fields[12], fields[13]};
        } finally {
            clear();
        }
    }
}
