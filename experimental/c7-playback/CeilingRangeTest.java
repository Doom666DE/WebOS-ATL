// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class CeilingRangeTest {
    private static void expect(int[] values, int min, int max) {
        CeilingRange r = CeilingRange.possible(values, 4, 3, 2);
        if (r == null || r.minimum != min || r.maximum != max) throw new AssertionError();
    }

    public static void main(String[] args) {
        expect(new int[]{1920,1280,416,640,960,2560,3840}, 960, 1279);
        expect(new int[]{1080,720,240,360,544,1440,2160}, 544, 719);
        expect(new int[]{5000,3000,250,650,1600,8000,16000}, 1600, 2999);
        int[] v = {1, 2, 3};
        assert CeilingRange.possible(v, 0, 2) == null;
        assert CeilingRange.possible(new int[]{24,24}, 0) == null;
        assert CeilingRange.possible(new int[]{-1,2}, 0) == null;
        assert CeilingRange.possible(v, 1, 1) == null;
        assert CeilingRange.possible(v, -1) == null;
        assert CeilingRange.possible(v, 3) == null;
        assert CeilingRange.possible(v, 0, 1, 2) == null;
        assert CeilingRange.possible(v) == null;
        assert CeilingRange.possible(null, 0) == null;
        assert CeilingRange.possible(new int[]{1,Integer.MAX_VALUE}, 0).maximum == Integer.MAX_VALUE - 1;
        System.out.println("CeilingRange: 13 checks passed");
    }
}
