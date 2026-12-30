// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class OutputBindingTest {
    private static void rejects(Runnable r) {
        try {
            r.run();
            throw new AssertionError("Invalid ownership accepted");
        } catch (IllegalStateException expected) {
            // Expected.
        }
    }

    public static void main(String[] args) {
        Object a = new Object(), b = new Object();
        OutputBinding site = new OutputBinding();
        rejects(() -> site.claim(true, a, true, true, true));
        rejects(() -> site.bind(null));
        site.bind(a);
        assert site.matches(a) && !site.matches(b);
        rejects(() -> site.bind(b));
        rejects(() -> site.claim(true, a, false, true, true));
        rejects(() -> site.claim(true, a, true, false, true));
        rejects(() -> site.claim(true, a, true, true, false));
        rejects(() -> site.claim(true, b, true, true, true));
        rejects(() -> site.claim(false, b, true, true, true));
        site.claim(true, a, true, true, true);
        site.claim(false, null, true, true, true);
        rejects(() -> site.releaseUnused(true, b));
        rejects(() -> site.releaseUnused(false, a));
        site.releaseUnused(false, null);
        rejects(() -> site.releaseUnused(false, null));
        site.claim(false, null, true, true, true);
        rejects(() -> site.claim(true, a, true, true, true));
        site.releaseUnused(true, a);
        site.claim(true, a, true, true, true);
        site.revoke();
        assert !site.matches(a);
        rejects(() -> site.bind(a));
        rejects(() -> site.claim(false, null, true, true, true));
        System.out.println("PASS surface ownership, track replacement and revocation");
    }
}
