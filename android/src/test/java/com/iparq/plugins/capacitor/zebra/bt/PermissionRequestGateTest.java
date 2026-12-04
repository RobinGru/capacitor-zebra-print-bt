package com.iparq.plugins.capacitor.zebra.bt;

import static org.junit.Assert.*;

import org.junit.Test;

public class PermissionRequestGateTest {

    @Test
    public void aSecondRequestCannotOvertakeTheFirst() {
        PermissionRequestGate<Object> gate = new PermissionRequestGate<>();
        Object discover = new Object();
        Object connect = new Object();
        assertTrue(gate.begin(discover));
        assertFalse(gate.begin(connect));
        assertFalse(gate.finish(connect));
        assertTrue(gate.finish(discover));
        assertTrue(gate.begin(connect));
        assertTrue(gate.finish(connect));
    }

    @Test
    public void aLateCallbackCannotReleaseTheNextRequest() {
        PermissionRequestGate<Object> gate = new PermissionRequestGate<>();
        Object first = new Object();
        Object second = new Object();
        assertFalse(gate.finish(null));
        assertTrue(gate.begin(first));
        assertTrue(gate.finish(first));
        assertTrue(gate.begin(second));
        assertFalse(gate.finish(first));
        assertFalse(gate.begin(new Object()));
        assertTrue(gate.finish(second));
    }
}
