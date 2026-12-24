/*
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.mikrotik.internal.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

/**
 * Tests that dynamic PPTP server tunnels ({@code pptp-in}) are recognised as interfaces.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosPptpServerInterfaceTest {

    private static final Map<String, String> PPTP_IN_PROPS = Map.of( //
            ".id", "*F0000D", //
            "name", "<pptp-remote-user>", //
            "type", "pptp-in", //
            "running", "true", //
            "dynamic", "true", //
            "client-address", "203.0.113.20", //
            "encoding", "MPPE128 stateless", //
            "uptime", "1d2h3m4s");

    @Test
    public void pptpInInterfaceIsCreatedAsPptpServer() {
        RouterosInterfaceBase iface = RouterosDevice.createTypedInterface(PPTP_IN_PROPS).orElseThrow();

        assertInstanceOf(RouterosPPTPSrvInterface.class, iface);
        assertEquals(RouterosInterfaceType.PPTP_SERVER, iface.getDesignedType());
        assertTrue(iface.validate());
        assertEquals("pptp-server", iface.getApiType());
        assertTrue(iface.hasDetailedReport());
        assertTrue(iface.isConnected());
    }

    @Test
    public void pptpServerExposesTunnelDetails() {
        RouterosPPTPSrvInterface iface = new RouterosPPTPSrvInterface(PPTP_IN_PROPS);

        assertEquals("Encoding: MPPE128 stateless", iface.getEncoding());
        assertEquals("203.0.113.20", iface.getClientAddress());
        assertNotNull(iface.getUptimeStart());
    }
}
