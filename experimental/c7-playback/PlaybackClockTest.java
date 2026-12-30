// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class PlaybackClockTest {
    public static void main(String[] args) {
        assert PlaybackClock.presentedUs(0, 0, 24000, 1) == -1;
        assert PlaybackClock.presentedUs(42, 0, 24000, 3) == 41708;
        assert PlaybackClock.presentedUs(90, 0, 24000, 2) == 41708;
        assert PlaybackClock.presentedUs(42, 2000, 24000, 2) == 0;
        assert PlaybackClock.presentedUs(Integer.MAX_VALUE, 0, Integer.MAX_VALUE, 2) == -1;
        assert PlaybackClock.timingFrames(false, 500, 40, 0, 1024) == 0;
        assert PlaybackClock.timingFrames(true, 100, 1, 0, 1024) == 1024;
        assert PlaybackClock.timingFrames(true, 100, 1, 0, 1536) == 1536;
        assert PlaybackClock.timingFrames(true, 100, 40, 0, 512) == 0;
        assert PlaybackClock.timingFrames(true, 100, 40, 0, 1024) == 4096;
        assert PlaybackClock.timingFrames(true, 100, 40, 4096, 1024) == 704;
        assert PlaybackClock.timingFrames(true, 50, 40, 4800, 1024) == 0;
        for (int ticks : new int[]{1024, 1536}) {
            long sent = 0;
            for (int ms : new int[]{1, 250, 500, 498, 500, 12012, 23000, 78000}) {
                int n;
                while ((n = PlaybackClock.timingFrames(true, ms, 5000, sent, ticks)) > 0) sent += n;
                assert sent == (ms == 498 ? 500 : ms) * 48L;
            }
        }
        System.out.println("PASS 28 playback clock checks");
    }
}
