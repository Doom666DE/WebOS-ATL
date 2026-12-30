// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class SecureInputPolicyTest {
    public static void main(String[] args) {
        assert SecureInputPolicy.explicit("video.secure", false);
        assert SecureInputPolicy.explicit("video", true);
        assert !SecureInputPolicy.explicit("video.secure.other", false);
        assert !SecureInputPolicy.explicit(null, false);
        for (int mask = 0; mask < 32; mask++) {
            boolean required = (mask & 1) != 0;
            boolean provider = (mask & 2) != 0;
            boolean reserved = (mask & 4) != 0;
            boolean owns = (mask & 8) != 0;
            boolean bound = (mask & 16) != 0;
            boolean rejected = false;
            try {
                SecureInputPolicy.check(required, provider, reserved, owns, bound);
            } catch (IllegalStateException expected) {
                rejected = true;
            }
            if (rejected != (required && mask != 27)) throw new AssertionError(mask);
        }
        System.out.println("PASS 36 explicit protected input checks");
    }
}
