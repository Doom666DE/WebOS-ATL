// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import java.util.Arrays;

public final class SelectionExportTest {
    private static final int M = Integer.MAX_VALUE;
    private static final String KEYS = "6789abcdefp2ij4qr";
    private static final int[] INPUT = {960,544,60,2000000,0,0,0,0,3840,2160,0,0,2,M,0,0,0};
    private static final int[] WANT = {960,544,60,2000000,3840,2160,2,M};
    private static final SelectionExport s = new SelectionExport();
    private static final Object a = new Object();
    private static final Object b = new Object();

    private static void feed(int skip, int bad) {
        for (int i = 0; i < KEYS.length(); i++) {
            if (i != skip) s.integer(a, KEYS.substring(i,i+1), i == bad ? -1 : INPUT[i]);
        }
    }

    public static void main(String[] args) {
        feed(-1,-1);
        assert s.end(b,"o") == null;
        assert Arrays.equals(s.end(a,"o"), WANT);
        assert s.end(a,"o") == null;
        for (int i = 0; i < KEYS.length(); i++) {
            feed(i,-1);
            assert s.end(a,"o") == null;
            feed(-1,i);
            assert s.end(a,"o") == null;
        }
        feed(-1,-1);
        assert s.end(a,"x") == null;
        feed(-1,-1);
        s.integer(a,"q",0);
        assert s.end(a,"o") == null;
        feed(-1,-1);
        s.integer(b,"6",0);
        assert s.end(a,"o") == null;
        feed(-1,-1);
        assert Arrays.equals(s.end(a,"o"), WANT);
        System.out.println("PASS 41 selection export checks");
    }
}
