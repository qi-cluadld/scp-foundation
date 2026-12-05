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
 * ACS disruption class: how far an anomaly would spread if nobody stopped it.
 * Wiki order: Dark, Vlam, Keneq, Ekhi, Amida.
 */
public enum DisruptionClass {
    DARK,
    VLAM,
    KENEQ,
    EKHI,
    AMIDA;

    private final String display;

    DisruptionClass() {
        String lower = name().toLowerCase(Locale.ROOT);
        this.display = Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public String display() {
        return this.display;
    }
}
