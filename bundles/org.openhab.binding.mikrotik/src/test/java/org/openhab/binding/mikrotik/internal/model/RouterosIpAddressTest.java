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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

/**
 * Tests mapping of RouterOS {@code /ip/address/print} rows onto interfaces.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosIpAddressTest {

    @Test
    public void addressesAreGroupedByInterfaceWithoutPrefix() {
        Map<String, String> result = RouterosDevice
                .ipAddressesByInterface(List.of(
                        Map.of("interface", "eth1-wan", "address", "203.0.113.10/24", "disabled", "false", "invalid",
                                "false"),
                        Map.of("interface", "bridge", "address", "192.168.1.1/24"),
                        Map.of("interface", "bridge", "address", "192.168.2.1/24")));

        assertEquals("203.0.113.10", result.get("eth1-wan"));
        assertEquals("192.168.1.1, 192.168.2.1", result.get("bridge"));
    }

    @Test
    public void disabledAndInvalidAddressesAreSkipped() {
        Map<String, String> result = RouterosDevice.ipAddressesByInterface(
                List.of(Map.of("interface", "eth1-wan", "address", "10.0.0.1/8", "disabled", "true"),
                        Map.of("interface", "eth1-wan", "address", "10.0.0.2/8", "invalid", "true"),
                        Map.of("address", "10.0.0.3/8")));

        assertTrue(result.isEmpty(), result.toString());
    }

    @Test
    public void interfaceExposesMergedIpAddress() {
        RouterosEthernetInterface iface = new RouterosEthernetInterface(
                new HashMap<>(Map.of("name", "eth1-wan", "type", "ether")));
        assertNull(iface.getIpAddress());

        iface.setIpAddress("203.0.113.10");

        assertEquals("203.0.113.10", iface.getIpAddress());
    }
}
