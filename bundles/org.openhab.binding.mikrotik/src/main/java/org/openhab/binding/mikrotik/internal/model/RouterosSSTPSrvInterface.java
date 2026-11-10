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

import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * The {@link RouterosSSTPSrvInterface} is a model class for `sstp-in` interface models (dynamic SSTP server tunnels).
 * RouterOS reports the same tunnel details as for `l2tp-in`, so it reuses {@link RouterosL2TPSrvInterface} and only
 * changes the interface type and the API menu ({@code /interface/sstp-server}).
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosSSTPSrvInterface extends RouterosL2TPSrvInterface {
    public RouterosSSTPSrvInterface(Map<String, String> props) {
        super(props);
    }

    @Override
    public RouterosInterfaceType getDesignedType() {
        return RouterosInterfaceType.SSTP_SERVER;
    }

    @Override
    public String getApiType() {
        return "sstp-server";
    }
}
