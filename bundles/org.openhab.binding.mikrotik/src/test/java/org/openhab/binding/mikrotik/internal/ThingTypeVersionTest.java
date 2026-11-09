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

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Every thing type with update instructions must declare a {@code thingTypeVersion} equal to the highest
 * instruction-set target version. Otherwise newly created things already carry the added channels but report
 * version 0, and openHAB re-applies the instructions on every start, failing with "Duplicate channels".
 *
 * @author Claude - Initial contribution
 */
@NonNullByDefault
public class ThingTypeVersionTest {

    private static final String OH_INF = "src/main/resources/OH-INF/";

    @Test
    public void everyUpdatedThingTypeDeclaresLatestThingTypeVersion() throws Exception {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

        Map<String, Integer> targetVersions = new HashMap<>();
        Document updates = builder.parse(new File(OH_INF + "update/instructions.xml"));
        NodeList updateTypes = updates.getElementsByTagName("thing-type");
        for (int i = 0; i < updateTypes.getLength(); i++) {
            Element type = (Element) updateTypes.item(i);
            String id = type.getAttribute("uid").substring("mikrotik:".length());
            NodeList sets = type.getElementsByTagName("instruction-set");
            for (int j = 0; j < sets.getLength(); j++) {
                int target = Integer.parseInt(((Element) sets.item(j)).getAttribute("targetVersion"));
                targetVersions.merge(id, target, Math::max);
            }
        }
        assertFalse(targetVersions.isEmpty(), "no update instructions found");

        Document things = builder.parse(new File(OH_INF + "thing/thing-types.xml"));
        Map<String, String> declaredVersions = new HashMap<>();
        for (String tag : new String[] { "thing-type", "bridge-type" }) {
            NodeList types = things.getElementsByTagName(tag);
            for (int i = 0; i < types.getLength(); i++) {
                Element type = (Element) types.item(i);
                NodeList props = type.getElementsByTagName("property");
                for (int j = 0; j < props.getLength(); j++) {
                    Element prop = (Element) props.item(j);
                    if ("thingTypeVersion".equals(prop.getAttribute("name"))) {
                        declaredVersions.put(type.getAttribute("id"), prop.getTextContent().trim());
                    }
                }
            }
        }

        targetVersions.forEach((id, target) -> assertEquals(String.valueOf(target), declaredVersions.get(id),
                "thingTypeVersion of mikrotik:" + id));
    }
}
