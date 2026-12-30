// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Keep the initial video origin while replacing one audio track. Times are in microseconds. */
final class AudioTimeline {
    private final long videoOrigin;
    private Object audio;
    private long anchor;

    AudioTimeline(long videoOrigin) {
        this.videoOrigin = videoOrigin;
    }

    synchronized long attach(Object track, long audioOrigin) {
        if (track == null || audio != null) throw new IllegalStateException("Track unavailable");
        long delta = audioOrigin - videoOrigin;
        if (((audioOrigin ^ videoOrigin) & (audioOrigin ^ delta)) < 0
                || delta < anchor - 20_000_000L || delta > anchor + 8_000_000L) {
            throw new IllegalArgumentException("Unexpected track origins");
        }
        audio = track;
        return delta;
    }

    synchronized void replace(Object previous, int positionMs) {
        if (positionMs <= 0 || !current(previous)) throw new IllegalStateException("Stale track");
        anchor = positionMs * 1000L;
        audio = null;
    }

    synchronized boolean current(Object track) {
        return track != null && audio == track;
    }
}
