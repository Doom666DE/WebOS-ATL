// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** One surface per output lifetime. The caller must supply independently verified state. */
final class OutputBinding {
    private Object owner;
    private boolean revoked;
    private boolean video;
    private boolean audio;

    synchronized void bind(Object surface) {
        if (revoked || surface == null || owner != null) {
            throw new IllegalStateException("Output already bound or invalid");
        }
        owner = surface;
    }

    synchronized boolean matches(Object surface) {
        return !revoked && surface != null && owner == surface;
    }

    synchronized void claim(boolean picture, Object surface, boolean valid,
                            boolean sameSession, boolean supportedProfile) {
        if (!valid || !sameSession || revoked || owner == null
                || (picture ? !matches(surface) || !supportedProfile || video
                            : surface != null || audio)) {
            throw new IllegalStateException("Output mismatch");
        }
        if (picture) video = true;
        else audio = true;
    }

    synchronized void releaseUnused(boolean picture, Object surface) {
        if (revoked) return;
        if (picture) {
            if (!video || !matches(surface)) throw new IllegalStateException("Stale video");
            video = false;
        } else {
            if (!audio || surface != null) throw new IllegalStateException("Stale audio");
            audio = false;
        }
    }

    synchronized void revoke() {
        revoked = true;
        owner = null;
    }
}
