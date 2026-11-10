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
 * Tests that dynamic SSTP server tunnels ({@code sstp-in}) are recognised as interfaces.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosSstpServerInterfaceTest {

    private static final Map<String, String> SSTP_IN_PROPS = Map.of( //
            ".id", "*F0000D", //
            "name", "<sstp-remote-user>", //
            "type", "sstp-in", //
            "running", "true", //
            "dynamic", "true", //
            "client-address", "203.0.113.20", //
            "encoding", "AES256-CBC", //
            "uptime", "1d2h3m4s");

    @Test
    public void sstpInInterfaceIsCreatedAsSstpServer() {
        RouterosInterfaceBase iface = RouterosDevice.createTypedInterface(SSTP_IN_PROPS).orElseThrow();

        assertInstanceOf(RouterosSSTPSrvInterface.class, iface);
        assertEquals(RouterosInterfaceType.SSTP_SERVER, iface.getDesignedType());
        assertTrue(iface.validate());
        assertEquals("sstp-server", iface.getApiType());
        assertTrue(iface.hasDetailedReport());
        assertTrue(iface.isConnected());
    }

    @Test
    public void sstpServerExposesTunnelDetails() {
        RouterosSSTPSrvInterface iface = new RouterosSSTPSrvInterface(SSTP_IN_PROPS);

        assertEquals("Encoding: AES256-CBC", iface.getEncoding());
        assertEquals("203.0.113.20", iface.getClientAddress());
        assertNotNull(iface.getUptimeStart());
    }
}
