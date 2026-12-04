package com.iparq.plugins.capacitor.zebra.bt;

import java.util.Objects;

/** Lässt pro Plugin-Instanz nur eine laufende Anfrage zu. Zugriff nur auf dem Plugin-Thread. */
final class PermissionRequestGate<T> {

    private T pending;

    boolean begin(T call) {
        Objects.requireNonNull(call);
        if (pending != null) {
            return false;
        }
        pending = call;
        return true;
    }

    boolean finish(T call) {
        if (pending == null || pending != call) {
            return false;
        }
        pending = null;
        return true;
    }
}
