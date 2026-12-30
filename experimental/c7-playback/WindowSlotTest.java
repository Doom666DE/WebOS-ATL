// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class WindowSlotTest {
    private static final class Box implements WindowSlot.Node {
        Box parent;
        int w = 1920, h = 1080;
        boolean attached = true, visible = true;
        Box(Box parent) { this.parent = parent; }
        public Box parent() { return parent; }
        public Box root() { return parent == null ? this : parent.root(); }
        public boolean visible() { return visible; }
        public boolean attached() { return attached; }
        public int width() { return w; }
        public int height() { return h; }
    }

    public static void main(String[] args) {
        Box root = new Box(null), full = new Box(root), slot = new Box(full);
        Box host = new Box(slot), overlay = new Box(slot);
        assert WindowSlot.sameWindow(host, overlay, false, false);
        overlay.parent = full;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        slot.w = 0;
        assert WindowSlot.sameWindow(host, overlay, true, true);
        assert !WindowSlot.sameWindow(host, overlay, true, false);
        assert !WindowSlot.sameWindow(host, overlay, false, true);
        overlay.parent = new Box(null);
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        overlay.parent = full;
        full.visible = false;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        full.visible = true;
        overlay.attached = false;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        overlay.attached = true;
        host.attached = false;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        host.attached = true;
        full.w = 1151;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        full.w = 1152;
        assert WindowSlot.sameWindow(host, overlay, true, true);
        root.h = 0;
        assert !WindowSlot.sameWindow(host, overlay, true, true);
        System.out.println("PASS 12 window selection checks");
    }
}
