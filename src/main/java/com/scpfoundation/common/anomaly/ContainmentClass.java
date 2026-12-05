/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.anomaly;

import net.minecraft.ChatFormatting;

import java.util.Locale;

/**
 * ACS containment class, i.e. how hard an object is to keep in the box.
 *
 * <p>This is <b>not</b> a danger rating: a button that ends the universe when pressed is Safe, a
 * cat that teleports around the world is Keter. See the SCP Wiki object classes guide.</p>
 */
public enum ContainmentClass {
    SAFE,
    EUCLID,
    KETER,
    THAUMIEL,
    APOLLYON,
    ARCHON,
    ARGUS,
    CERNUNNOS,
    TICONDEROGA,
    PENDING,
    NEUTRALIZED,
    EXPLAINED,
    DECOMMISSIONED;

    private final String display;

    ContainmentClass() {
        String lower = name().toLowerCase(Locale.ROOT);
        this.display = Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /** Canon spelling, e.g. {@code Euclid}. Kept in English in every locale, like the Wiki. */
    public String display() {
        return this.display;
    }

    /** Colour used for dossiers and scans; only a UI convenience, the Wiki defines none. */
    public ChatFormatting color() {
        return switch (this) {
            case SAFE -> ChatFormatting.GREEN;
            case EUCLID -> ChatFormatting.YELLOW;
            case KETER -> ChatFormatting.RED;
            case THAUMIEL -> ChatFormatting.AQUA;
            case APOLLYON -> ChatFormatting.DARK_RED;
            case ARCHON -> ChatFormatting.LIGHT_PURPLE;
            case PENDING -> ChatFormatting.GRAY;
            case NEUTRALIZED, EXPLAINED, DECOMMISSIONED -> ChatFormatting.DARK_GRAY;
            default -> ChatFormatting.WHITE;
        };
    }
}
