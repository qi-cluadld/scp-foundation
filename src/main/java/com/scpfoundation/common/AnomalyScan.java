/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common;

import com.scpfoundation.common.anomaly.Anomalies;
import com.scpfoundation.common.anomaly.AnomalyDossier;
import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.faction.Clearance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

/** The readout the anomaly detector prints: Backrooms signature, dimension, clearance, entities. */
public final class AnomalyScan {
    public static void report(Player player) {
        Level level = player.level();
        player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_header")
                .withStyle(ChatFormatting.AQUA));

        player.sendSystemMessage(Component.translatable(BackroomsCompat.isLoaded()
                ? "message.scpfoundation.scan_backrooms_loaded"
                : "message.scpfoundation.scan_backrooms_missing"));

        String dimension = level.dimension().location().toString();
        if (BackroomsCompat.isLoaded() && level.getServer() != null) {
            dimension += " (+" + BackroomsCompat.countLevels(level.getServer()) + " backrooms levels)";
        }
        player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_dimension", dimension));
        player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_clearance",
                Component.translatable(Clearance.labelKey(Clearance.of(player)))));

        List<Entity> anomalies = level.getEntitiesOfClass(Entity.class,
                player.getBoundingBox().inflate(24.0D),
                entity -> ModEntities.isScp(entity.getType()));
        if (anomalies.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_clear"));
        } else {
            player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_anomalies",
                    "24", Integer.toString(anomalies.size())).withStyle(ChatFormatting.YELLOW));
            for (Entity anomaly : anomalies) {
                AnomalyDossier dossier = Anomalies.dossier(anomaly.getType());
                if (dossier == null) {
                    continue;
                }
                player.sendSystemMessage(Component.literal("  · " + dossier.acs())
                        .withStyle(dossier.containment().color()));
            }
        }

        if (BackroomsCompat.isBackrooms(level)) {
            player.sendSystemMessage(Component.translatable("message.scpfoundation.scan_in_backrooms")
                    .withStyle(ChatFormatting.RED));
        }
    }

    private AnomalyScan() {
    }
}
