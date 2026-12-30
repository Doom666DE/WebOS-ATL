// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

/** Dispatch guard for an explicitly protected codec request.
 * This check never authorizes output or advertises a decoder capability.
 * The provider still verifies the session, surface, format and grants.
 */
final class SecureInputPolicy {
    private SecureInputPolicy() {}

    static boolean explicit(String name, boolean feature) {
        return feature || (name != null && name.endsWith(".secure"));
    }

    static void check(boolean explicit, boolean provider, boolean reserved,
            boolean sessionOwned, boolean boundOutput) {
        if (explicit && (!provider || reserved || !sessionOwned || !boundOutput)) {
            throw new IllegalStateException("Protected codec requires a bound session");
        }
    }
}
