// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class SharedCeilingTest {
    private static int checks;
    private static void expect(SharedCeiling c, String expected) {
        if (!expected.equals(c.result())) throw new AssertionError(c.result());
        checks++;
    }

    public static void main(String[] args) {
        SharedCeiling c = new SharedCeiling();
        expect(c, "unknown");
        c.include(new int[]{10, 4}, 1, 0);
        expect(c, "at-least 10");
        c.include(new int[]{30, 8, 12}, 1);
        expect(c, "possible 10..11 included=0/0 excluded=1/2");
        c.include(new int[]{42, 12}, 1);
        expect(c, "conflict included=2/1 excluded=1/2");
        c.include(new int[]{0, 7}, 1);
        expect(c, "unknown");
        for (int[] ids : new int[][]{null, {}, {0, 0}, {-1}, {2}, {0, 1, 2}}) {
            c = new SharedCeiling();
            c.include(new int[]{1, 2}, ids);
            expect(c, "unknown");
        }
        c = new SharedCeiling();
        c.include(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE - 1}, 1);
        expect(c, "possible 2147483646..2147483646 included=0/1 excluded=0/0");
        c = new SharedCeiling();
        c.include(new int[]{1, 2}, 1);
        expect(c, "conflict included=0/1 excluded=0/0");
        c = new SharedCeiling();
        c.include(new int[]{1, 2}, 0);
        c.include(new int[]{1, -1}, 0);
        expect(c, "unknown");
        System.out.println("PASS " + checks + " shared ceiling checks");
    }
}
