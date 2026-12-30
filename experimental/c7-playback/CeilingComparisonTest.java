// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import static org.webosatl.c7.CeilingComparison.Match.*;

public final class CeilingComparisonTest {
    private static CeilingComparison.Match check(int high, int low, int... pool) {
        return CeilingComparison.compare(new int[]{1280,960,640}, new int[]{720,544,360},
            new int[]{high,low,600000}, pool, 960,544,2500000);
    }
    public static void main(String[] args) {
        assert check(3100000,1600000,2,1) == BOTH;
        assert check(2500001,2500000,1,2) == BOTH;
        assert check(2500000,1600000,2,1) == SIZE_ONLY;
        assert check(2500000,1600000,0,1,2) == RATE_ONLY;
        assert check(3100000,2500001,1,2) == SIZE_ONLY;
        assert check(3100000,2500001,2) == RATE_ONLY;
        assert check(3100000,1600000,0,1,2) == NEITHER;
        assert check(-1,1600000,1,2) == UNKNOWN;
        assert check(3100000,1600000,1,1) == UNKNOWN;
        assert check(3100000,1600000,1,3) == UNKNOWN;
        assert check(3100000,1600000) == UNKNOWN;
        assert CeilingComparison.compare(new int[]{960}, new int[0], new int[]{1000000},
            new int[]{0},960,544,2500000) == UNKNOWN;
        System.out.println("PASS 12 independent size and bitrate comparisons");
    }
}
