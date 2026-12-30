// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Choose a usable container without leaving the owning window. */
final class WindowSlot {
    interface Node {
        Node parent();
        Node root();
        boolean attached();
        boolean visible();
        int width();
        int height();
    }

    static Node container(Node host, boolean allowAncestor) {
        Node direct = host.parent();
        if (direct == null || !allowAncestor || (direct.width() > 0 && direct.height() > 0)) {
            return direct;
        }
        Node root = host.root();
        if (!host.attached() || root == null || root.width() <= 0 || root.height() <= 0) {
            return direct;
        }
        Node p = direct;
        for (int i = 0; i < 16; i++) {
            p = p.parent();
            if (p == null || p.root() != root) break;
            if (p.attached() && p.visible() && p.width() * 10L >= root.width() * 6L
                    && p.height() * 10L >= root.height() * 6L) return p;
        }
        return direct;
    }

    static boolean sameWindow(Node host, Node overlay, boolean allowAncestor, boolean owner) {
        if (host.parent() == null || overlay.parent() == null) return false;
        if (host.parent() == overlay.parent()) return true;
        return allowAncestor && owner && host.attached() && overlay.attached()
                && host.root() != null && host.root() == overlay.root()
                && container(host, true) == overlay.parent();
    }
}
