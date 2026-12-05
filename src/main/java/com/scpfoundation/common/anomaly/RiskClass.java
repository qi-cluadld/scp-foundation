/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.anomaly;

import java.util.Locale;

/**
 * ACS risk class: how badly an anomaly hurts the individual standing next to it.
 * Wiki order: Notice, Caution, Warning, Danger, Critical.
 */
public enum RiskClass {
    NOTICE,
    CAUTION,
    WARNING,
    DANGER,
    CRITICAL;

    private final String display;

    RiskClass() {
        String lower = name().toLowerCase(Locale.ROOT);
        this.display = Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public String display() {
        return this.display;
    }
}
