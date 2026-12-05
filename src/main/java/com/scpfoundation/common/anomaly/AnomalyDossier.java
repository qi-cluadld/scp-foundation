/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.anomaly;

import com.scpfoundation.common.faction.Clearance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

/**
 * One Foundation file line, in the shape of the ACS header:
 * {@code Item #: SCP-173  Euclid / Dark / Danger}.
 *
 * @param id          catalogue number, e.g. {@code SCP-173}
 * @param containment ACS containment class
 * @param disruption  ACS disruption class
 * @param risk        ACS risk class
 * @param accessLevel minimum clearance needed to read the file
 */
public record AnomalyDossier(String id, ContainmentClass containment, DisruptionClass disruption,
                             RiskClass risk, int accessLevel) {

    /** Flat one-liner used by the anomaly detector. */
    public String acs() {
        return this.id + "  " + this.containment.display() + " / "
                + this.disruption.display() + " / " + this.risk.display();
    }

    /** Wiki style header: {@code Item #: SCP-173    Level 3 · Secret}. */
    public MutableComponent header() {
        return Component.translatable("message.scpfoundation.dossier_header", this.id,
                Component.translatable(Clearance.labelKey(this.accessLevel)));
    }

    /** The class row: {@code Containment Class: Euclid    Disruption: Dark    Risk: Danger}. */
    public MutableComponent classRow() {
        return Component.translatable("message.scpfoundation.dossier_classes",
                this.containment.display(), this.disruption.display(), this.risk.display());
    }

    /** Special containment procedures, written in the Foundation's flat register. */
    public Component procedure() {
        return Component.translatable("scpfoundation.procedure."
                + this.id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""));
    }
}
