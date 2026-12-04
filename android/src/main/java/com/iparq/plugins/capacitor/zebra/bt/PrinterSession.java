package com.iparq.plugins.capacitor.zebra.bt;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Owns at most one connection. Access is serialized by Capacitor's plugin thread. */
final class PrinterSession<S, E extends Exception> {

    interface Transport<S, E extends Exception> {
        void open() throws E;

        boolean isConnected();

        S readStatus() throws E;

        void write(byte[] bytes) throws E;

        void close() throws E;
    }

    private Transport<S, E> transport;
    private String address;

    boolean isConnected() {
        return transport != null && transport.isConnected();
    }

    boolean isConnectedTo(String candidate) {
        return isConnected() && address.equalsIgnoreCase(candidate);
    }

    void connect(String newAddress, Transport<S, E> candidate) throws E {
        Objects.requireNonNull(newAddress);
        Objects.requireNonNull(candidate);
        disconnect();
        try {
            candidate.open();
            if (!candidate.isConnected()) {
                throw new IllegalStateException("Die Druckerverbindung wurde nicht geöffnet.");
            }
        } catch (Exception failure) {
            try {
                candidate.close();
            } catch (Exception cleanupFailure) {
                if (cleanupFailure != failure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            throw failure;
        }
        address = newAddress;
        transport = candidate;
    }

    void disconnect() throws E {
        Transport<S, E> previous = transport;
        transport = null;
        address = null;
        if (previous != null) {
            previous.close();
        }
    }

    S readStatus() throws E {
        if (!isConnected()) {
            return null;
        }
        try {
            return transport.readStatus();
        } catch (Exception failure) {
            clearAfterFailure(failure);
            throw failure;
        }
    }

    void print(String cpcl) throws E {
        if (cpcl == null || cpcl.trim().isEmpty()) {
            throw new IllegalArgumentException("CPCL-Druckdaten fehlen.");
        }
        if (!isConnected()) {
            throw new IllegalStateException("Kein Drucker verbunden.");
        }
        try {
            transport.write(cpcl.getBytes(StandardCharsets.UTF_8));
        } catch (Exception failure) {
            // Der Drucker kann einen Teil der Daten erhalten haben. Nie automatisch wiederholen.
            clearAfterFailure(failure);
            throw failure;
        }
    }

    private void clearAfterFailure(Exception failure) {
        try {
            disconnect();
        } catch (Exception cleanupFailure) {
            if (cleanupFailure != failure) {
                failure.addSuppressed(cleanupFailure);
            }
        }
    }
}
