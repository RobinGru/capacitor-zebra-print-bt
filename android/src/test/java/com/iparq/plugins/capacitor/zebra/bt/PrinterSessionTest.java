package com.iparq.plugins.capacitor.zebra.bt;

import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class PrinterSessionTest {

    private static final String ADDRESS = "01:23:45:67:89:AB";
    private final PrinterSession<String, IOException> session = new PrinterSession<>();

    @Test
    public void disconnectedStatusIsEmptyAndCannotPrint() throws IOException {
        assertFalse(session.isConnected());
        assertNull(session.readStatus());
        assertThrows(IllegalStateException.class, () -> session.print("PRINT"));
    }

    @Test
    public void connectsReadsStatusAndWritesUnchangedUtf8Bytes() throws IOException {
        FakeTransport printer = new FakeTransport();
        session.connect(ADDRESS, printer);
        assertTrue(session.isConnectedTo("01:23:45:67:89:ab"));
        assertFalse(session.isConnectedTo("01:23:45:67:89:AC"));
        assertEquals("ready", session.readStatus());
        String cpcl = "! 0 200 200 100 1\r\nTEXT 4 0 10 10 Grüße\r\nPRINT\r\n";
        session.print(cpcl);
        assertArrayEquals(cpcl.getBytes(StandardCharsets.UTF_8), printer.written);
        assertThrows(IllegalArgumentException.class, () -> session.print("  \n"));
        assertArrayEquals(cpcl.getBytes(StandardCharsets.UTF_8), printer.written);
    }

    @Test
    public void failedStatusPropagatesRatherThanReturningDisconnected() throws IOException {
        FakeTransport printer = new FakeTransport();
        printer.statusError = new IOException("status failure");
        session.connect(ADDRESS, printer);
        assertSame(printer.statusError, assertThrows(IOException.class, session::readStatus));
        assertEquals(1, printer.statusReads);
        assertTrue(session.isConnected());
    }

    @Test
    public void replacingConnectionClosesOldAndCleansUpPartiallyOpenedCandidate() throws IOException {
        FakeTransport previous = new FakeTransport();
        session.connect(ADDRESS, previous);
        FakeTransport failing = new FakeTransport();
        failing.openError = new IOException("initialization failure");
        failing.closeError = new IOException("cleanup failure");
        assertSame(failing.openError, assertThrows(IOException.class, () -> session.connect(ADDRESS, failing)));
        assertEquals(1, previous.closes);
        assertEquals(1, failing.closes);
        assertArrayEquals(new Throwable[] { failing.closeError }, failing.openError.getSuppressed());
        assertFalse(session.isConnected());
    }

    @Test
    public void closeFailureClearsStateAndSecondDisconnectDoesNotCloseTwice() throws IOException {
        FakeTransport printer = new FakeTransport();
        printer.closeError = new IOException("close failure");
        session.connect(ADDRESS, printer);
        assertSame(printer.closeError, assertThrows(IOException.class, session::disconnect));
        assertFalse(session.isConnected());
        assertNull(session.readStatus());
        session.disconnect();
        assertEquals(1, printer.closes);
    }

    private static final class FakeTransport implements PrinterSession.Transport<String, IOException> {

        boolean connected;
        IOException openError;
        IOException closeError;
        IOException statusError;
        int closes;
        int statusReads;
        byte[] written;

        @Override
        public void open() throws IOException {
            connected = true;
            if (openError != null) {
                throw openError;
            }
        }

        @Override
        public boolean isConnected() {
            return connected;
        }

        @Override
        public String readStatus() throws IOException {
            statusReads++;
            if (statusError != null) {
                throw statusError;
            }
            return "ready";
        }

        @Override
        public void write(byte[] bytes) {
            written = bytes;
        }

        @Override
        public void close() throws IOException {
            closes++;
            connected = false;
            if (closeError != null) {
                throw closeError;
            }
        }
    }
}
