// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class AudioTimelineTest {
    private static void rejects(Runnable r) {
        try {
            r.run();
            throw new AssertionError("Invalid transition accepted");
        } catch (IllegalArgumentException | IllegalStateException expected) {
            // Expected invalid origin or stale track.
        }
    }

    public static void main(String[] args) {
        Object a = new Object(), b = new Object(), c = new Object();
        AudioTimeline clock = new AudioTimeline(1_000_000);
        rejects(() -> clock.replace(a, 1000));
        assert clock.attach(a, 1_020_000) == 20_000;
        rejects(() -> clock.attach(b, 1_040_000));
        rejects(() -> clock.replace(a, 0));
        assert clock.current(a);
        clock.replace(a, 22000);
        assert !clock.current(a);
        rejects(() -> clock.attach(b, 2_999_999));
        rejects(() -> clock.attach(b, 31_000_001));
        assert clock.attach(b, 22_000_000) == 21_000_000;
        rejects(() -> clock.replace(a, 33000));
        assert clock.current(b);
        clock.replace(b, 36000);
        assert clock.attach(c, 37_000_000) == 36_000_000;
        assert !clock.current(b) && clock.current(c);
        rejects(() -> new AudioTimeline(Long.MIN_VALUE).attach(a, Long.MAX_VALUE));
        rejects(() -> new AudioTimeline(Long.MAX_VALUE).attach(b, Long.MIN_VALUE));
        System.out.println("PASS 15 audio replacement checks");
    }
}
