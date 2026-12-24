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
package org.openhab.binding.mikrotik.internal.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openhab.binding.mikrotik.internal.MikrotikBindingConstants;
import org.openhab.binding.mikrotik.internal.config.RouterosThingConfig;
import org.openhab.binding.mikrotik.internal.model.RouterosDevice;
import org.openhab.binding.mikrotik.internal.model.RouterosSSTPSrvInterface;
import org.openhab.core.config.core.Configuration;
import org.openhab.core.library.types.OpenClosedType;
import org.openhab.core.library.types.StringType;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.ThingUID;
import org.openhab.core.thing.binding.ThingHandlerCallback;
import org.openhab.core.thing.binding.builder.BridgeBuilder;
import org.openhab.core.thing.binding.builder.ThingBuilder;
import org.openhab.core.types.UnDefType;

/**
 * Dynamic VPN server interfaces ({@code <sstp-user>}) exist only while the client is connected. Their absence means
 * "disconnected" and must not stop polling, otherwise the thing never recovers when the client returns.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class DynamicInterfaceThingTest {
    private static final String DYNAMIC_NAME = "<sstp-remote-user>";
    private static final ThingUID BRIDGE_UID = new ThingUID(MikrotikBindingConstants.THING_TYPE_ROUTEROS, "rb");
    private static final ThingUID THING_UID = new ThingUID(MikrotikBindingConstants.THING_TYPE_INTERFACE, BRIDGE_UID,
            "vpn");
    private static final Map<String, String> CONNECTED_PROPS = Map.of("name", DYNAMIC_NAME, "type", "sstp-in",
            "running", "true", "client-address", "203.0.113.20", "encoding", "AES256-GCM", "uptime", "2m6s");

    private final RouterosDevice device = mock(RouterosDevice.class);
    private final ThingHandlerCallback callback = mock(ThingHandlerCallback.class);
    private final Thing thing = ThingBuilder.create(MikrotikBindingConstants.THING_TYPE_INTERFACE, THING_UID)
            .withBridge(BRIDGE_UID).build();
    private final MikrotikInterfaceThingHandler handler = new MikrotikInterfaceThingHandler(thing);

    private void start(String interfaceName) {
        Bridge bridge = BridgeBuilder.create(MikrotikBindingConstants.THING_TYPE_ROUTEROS, BRIDGE_UID).build();
        MikrotikRouterosBridgeHandler bridgeHandler = mock(MikrotikRouterosBridgeHandler.class);
        when(bridgeHandler.getRouteros()).thenReturn(device);
        when(bridgeHandler.getBridgeConfig()).thenReturn(new RouterosThingConfig());
        bridge.setHandler(bridgeHandler);
        when(callback.getBridge(BRIDGE_UID)).thenReturn(bridge);
        doAnswer(call -> {
            thing.setStatusInfo(call.getArgument(1));
            return null;
        }).when(callback).statusUpdated(any(), any());
        thing.getConfiguration().setProperties(new Configuration(Map.of("name", interfaceName)).getProperties());
        handler.setCallback(callback);
        handler.initialize();
    }

    private void poll(String... channels) {
        handler.verifiedRefreshModels();
        for (String channel : channels) {
            handler.refreshChannel(new ChannelUID(THING_UID, channel));
        }
    }

    @AfterEach
    public void tearDown() {
        handler.dispose();
    }

    @Test
    public void dynamicInterfaceSurvivesDisconnectAndReconnect() {
        ChannelUID connected = new ChannelUID(THING_UID, "connected");
        ChannelUID clientAddress = new ChannelUID(THING_UID, "clientAddress");
        start(DYNAMIC_NAME);

        when(device.findInterface(DYNAMIC_NAME)).thenReturn(new RouterosSSTPSrvInterface(CONNECTED_PROPS));
        poll("connected", "clientAddress");
        verify(callback).stateUpdated(connected, OpenClosedType.OPEN);
        verify(callback).stateUpdated(clientAddress, new StringType("203.0.113.20"));

        when(device.findInterface(DYNAMIC_NAME)).thenReturn(null);
        poll("connected", "clientAddress");
        assertEquals(ThingStatus.ONLINE, thing.getStatus());
        verify(callback).stateUpdated(connected, OpenClosedType.CLOSED);
        verify(callback).stateUpdated(clientAddress, UnDefType.NULL);

        when(device.findInterface(DYNAMIC_NAME)).thenReturn(new RouterosSSTPSrvInterface(CONNECTED_PROPS));
        poll("connected", "clientAddress");
        verify(callback, times(2)).stateUpdated(connected, OpenClosedType.OPEN);
    }

    @Test
    public void missingStaticInterfaceIsStillReportedAsGone() {
        start("ether9");
        when(device.findInterface("ether9")).thenReturn(null);

        poll("connected");

        assertEquals(ThingStatus.OFFLINE, thing.getStatus());
        assertEquals(ThingStatusDetail.GONE, thing.getStatusInfo().getStatusDetail());
    }
}
