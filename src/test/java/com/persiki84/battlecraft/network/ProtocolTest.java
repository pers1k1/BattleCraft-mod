package com.persiki84.battlecraft.network;

import org.junit.Test;

import static org.junit.Assert.*;

public final class ProtocolTest {
    @Test
    public void rejectsOldWireLayout() {
        assertTrue(PacketHandler.Protocol.accepts("9"));
        assertFalse(PacketHandler.Protocol.accepts("8"));
        assertFalse(PacketHandler.Protocol.accepts(null));
    }
}
