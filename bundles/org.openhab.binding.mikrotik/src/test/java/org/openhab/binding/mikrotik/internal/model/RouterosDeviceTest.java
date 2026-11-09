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

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;

import me.legrange.mikrotik.MikrotikApiException;

/**
 * Tests {@link RouterosDevice} connection handling against a minimal fake RouterOS API server.
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class RouterosDeviceTest {

    /**
     * A rejected login must not leave the TCP connection (and its library reader threads) open.
     */
    @Test
    public void failedLoginClosesConnection() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            CompletableFuture<Boolean> clientClosed = CompletableFuture.supplyAsync(() -> rejectLogin(server));

            RouterosDevice device = new RouterosDevice("127.0.0.1", server.getLocalPort(), "api_user", "wrong");
            MikrotikApiException e = assertThrows(MikrotikApiException.class, device::login);
            assertTrue(String.valueOf(e.getMessage()).contains("invalid user name or password"), e.getMessage());

            assertTrue(clientClosed.get(10, TimeUnit.SECONDS), "connection left open after failed login");
            assertFalse(device.isConnected());
        }
    }

    /** Accepts one client, rejects its /login with !trap, then reports whether the client closes the socket. */
    private static boolean rejectLogin(ServerSocket server) {
        try (Socket client = server.accept()) {
            InputStream in = client.getInputStream();
            OutputStream out = client.getOutputStream();
            String tag = "";
            for (String word : readSentence(in)) {
                if (word.startsWith(".tag=")) {
                    tag = word;
                }
            }
            writeSentence(out, List.of("!trap", "=message=invalid user name or password (6)", tag));
            writeSentence(out, List.of("!done", tag));
            client.setSoTimeout(5000);
            try {
                while (in.read() >= 0) {
                    // drain until the client closes
                }
                return true;
            } catch (SocketTimeoutException e) {
                return false;
            }
        } catch (IOException e) {
            return true; // connection reset by the client also means it was closed
        }
    }

    private static List<String> readSentence(InputStream in) throws IOException {
        List<String> words = new ArrayList<>();
        while (true) {
            int len = in.read();
            if (len < 0) {
                throw new EOFException();
            }
            if (len >= 0x80) {
                throw new IOException("long words not supported by fake server");
            }
            if (len == 0) {
                return words;
            }
            words.add(new String(in.readNBytes(len), StandardCharsets.UTF_8));
        }
    }

    private static void writeSentence(OutputStream out, List<String> words) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        for (String word : words) {
            byte[] b = word.getBytes(StandardCharsets.UTF_8);
            buf.write(b.length);
            buf.write(b);
        }
        buf.write(0);
        out.write(buf.toByteArray());
        out.flush();
    }
}
