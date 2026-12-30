// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class SelectionBoundaryTest {
    private static void check(String expected, int n, int[] a, int... b) {
        String actual = SelectionBoundary.compare(n, a, b);
        if (!expected.equals(actual)) throw new AssertionError(actual);
    }

    public static void main(String[] args) {
        int[] low = {2, 3, 4};
        check("same", 7, low, 4, 3, 2);
        check("expanded", 7, low, 6, 5, 0, 1, 4, 3, 2);
        check("narrowed", 7, new int[]{0, 1, 2, 3, 4, 5, 6}, low);
        check("replaced", 7, low, 6, 5);
        check("mixed", 7, low, 2, 5);
        check("same", 96, new int[]{95}, 95);
        check("unknown", 7, low, 2, 2);
        check("unknown", 7, new int[]{2, 2}, 2);
        check("unknown", 7, low, -1);
        check("unknown", 7, low, 7);
        check("unknown", 7, low);
        check("unknown", 7, null, 2);
        check("unknown", 97, low, low);
        check("unknown", 0, low, low);
        System.out.println("SelectionBoundary: 14 checks passed");
    }
}
