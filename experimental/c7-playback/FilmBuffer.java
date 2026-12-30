// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Two size classes for the C7 element's direct input buffer. */
final class FilmBuffer {
    private static final int SMALL = 512 << 10;
    private static final int LARGE = 2 << 20;

    // Include the adaptive maximum even when a session begins at low resolution.
    static int capacity(int width, int height, int maxWidth, int maxHeight, int requested) {
        return width > 1920 || height > 1088 || maxWidth > 1920 || maxHeight > 1088
                || requested > SMALL ? LARGE : SMALL;
    }

    // Reject oversized samples rather than relying on a truncated copy.
    static boolean fits(int bytes, int capacity) {
        return bytes >= 0 && bytes <= capacity && (capacity == SMALL || capacity == LARGE);
    }
}
