/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.anomaly;

import com.scpfoundation.common.entity.ModEntities;
import net.minecraft.world.entity.EntityType;

/**
 * The Foundation's catalogue. Every class here comes from the object classes and ACS guides on
 * the SCP Wiki; the access levels follow the standard "staff need Level 3 to read a file" habit.
 */
public final class Anomalies {
    public static final AnomalyDossier SCP_173 = new AnomalyDossier("SCP-173",
            ContainmentClass.EUCLID, DisruptionClass.DARK, RiskClass.DANGER, 3);
    public static final AnomalyDossier SCP_096 = new AnomalyDossier("SCP-096",
            ContainmentClass.EUCLID, DisruptionClass.VLAM, RiskClass.DANGER, 3);
    public static final AnomalyDossier SCP_049 = new AnomalyDossier("SCP-049",
            ContainmentClass.EUCLID, DisruptionClass.VLAM, RiskClass.WARNING, 3);
    public static final AnomalyDossier SCP_049_2 = new AnomalyDossier("SCP-049-2",
            ContainmentClass.EUCLID, DisruptionClass.DARK, RiskClass.WARNING, 3);
    public static final AnomalyDossier SCP_939 = new AnomalyDossier("SCP-939",
            ContainmentClass.KETER, DisruptionClass.VLAM, RiskClass.DANGER, 4);
    public static final AnomalyDossier SCP_682 = new AnomalyDossier("SCP-682",
            ContainmentClass.KETER, DisruptionClass.EKHI, RiskClass.CRITICAL, 5);

    /** Anomalies a random surface site is allowed to contain, in site-gen order. */
    private static final AnomalyDossier[] CONTAINED = {SCP_173, SCP_096, SCP_049, SCP_939};

    /** Resolves the file for an entity, or {@code null} for non-anomalous entities. */
    public static AnomalyDossier dossier(EntityType<?> type) {
        if (type == ModEntities.SCP_173.get()) {
            return SCP_173;
        }
        if (type == ModEntities.SCP_096.get()) {
            return SCP_096;
        }
        if (type == ModEntities.SCP_049.get()) {
            return SCP_049;
        }
        if (type == ModEntities.SCP_049_TWO.get()) {
            return SCP_049_2;
        }
        if (type == ModEntities.SCP_939.get()) {
            return SCP_939;
        }
        return null;
    }

    public static int containedCount() {
        return CONTAINED.length;
    }

    public static AnomalyDossier contained(int index) {
        return CONTAINED[Math.floorMod(index, CONTAINED.length)];
    }

    private Anomalies() {
    }
}
