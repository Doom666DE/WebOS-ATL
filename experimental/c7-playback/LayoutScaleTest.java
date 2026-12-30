// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class LayoutScaleTest {
    public static void main(String[] args) {
        assert LayoutScale.dp(1920, 320) == 960;
        assert LayoutScale.dp(1080, 320) == 540;
        assert LayoutScale.dp(1920, 240) == 1280;
        assert LayoutScale.dp(1080, 240) == 720;
        assert LayoutScale.dp(1920, 280) == 1097;
        assert LayoutScale.dp(0, 320) == -1;
        assert LayoutScale.dp(1920, 0) == -1;
        assert LayoutScale.dp(Integer.MAX_VALUE, 640) == -1;
        assert LayoutScale.check(1920,1080,320,320,960,540,540).equals("consistent");
        assert LayoutScale.check(1920,1080,240,240,1280,720,720).equals("consistent");
        assert LayoutScale.check(1920,1080,240,320,1280,720,720).equals("density");
        assert LayoutScale.check(1920,1080,320,0,960,540,540).equals("unspecified");
        assert LayoutScale.check(1920,1080,240,240,960,540,540).equals("dimensions");
        assert LayoutScale.check(1920,1080,240,240,1280,720,540).equals("smallest");
        assert LayoutScale.check(0,1080,240,240,1280,720,720).equals("unknown");
        System.out.println("PASS 15 Android layout scale checks");
    }
}
