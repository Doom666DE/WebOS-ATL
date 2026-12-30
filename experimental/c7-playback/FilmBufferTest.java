// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class FilmBufferTest {
    public static void main(String[] args) {
        int[][] cases = {
            {640, 360, 0, 0, 0, 512}, {1920, 1088, 1920, 1088, 524288, 512},
            {640, 360, 3840, 2160, 0, 2048}, {640, 360, 0, 0, 524289, 2048},
            {3840, 2160, 0, 0, 0, 2048}, {960, 540, 0, 0, Integer.MAX_VALUE, 2048},
            {640, 360, 0, 2160, 0, 2048}, {960, 540, 0, 0, -1, 512}
        };
        for (int[] x : cases) {
            int cap = FilmBuffer.capacity(x[0], x[1], x[2], x[3], x[4]);
            assert cap == x[5] * 1024;
            assert FilmBuffer.fits(cap, cap);
            assert !FilmBuffer.fits(cap + 1, cap);
            assert !FilmBuffer.fits(-1, cap);
        }
        System.out.println("PASS 8 input sizes and bounds");
    }
}
