// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import java.util.BitSet;

/** Compare indices only after the caller has verified the same track group and renderer. */
final class SelectionBoundary {
    private SelectionBoundary() {}

    private static BitSet members(int size, int[] indices) {
        if (size < 1 || size > 96 || indices == null ||
                indices.length == 0 || indices.length > size) return null;
        BitSet bits = new BitSet(size);
        for (int id : indices) {
            if (id < 0 || id >= size || bits.get(id)) return null;
            bits.set(id);
        }
        return bits;
    }

    static String compare(int size, int[] initial, int[] delivered) {
        BitSet a = members(size, initial);
        BitSet b = members(size, delivered);
        if (a == null || b == null) return "unknown";
        if (a.equals(b)) return "same";
        if (!a.intersects(b)) return "replaced";
        BitSet common = (BitSet) a.clone();
        common.and(b);
        if (common.equals(b)) return "narrowed";
        if (common.equals(a)) return "expanded";
        return "mixed";
    }
}
