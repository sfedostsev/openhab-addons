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
package org.openhab.binding.mikrotik.internal;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ResultListener;

/**
 * Guards that the binding is built against the praktimarc fork of mikrotik-java.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosLibraryTest {

    @Test
    public void praktimarcLibraryIsOnClasspath() throws Exception {
        // executeWords(List<String>, ResultListener) exists only in praktimarc >= 3.0.8-praktimarc.5
        assertNotNull(ApiConnection.class.getMethod("executeWords", List.class, ResultListener.class));
    }
}
