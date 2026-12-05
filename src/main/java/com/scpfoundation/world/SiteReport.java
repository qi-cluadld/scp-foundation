/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.world;

import com.scpfoundation.common.anomaly.AnomalyDossier;
import com.scpfoundation.common.faction.Clearance;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Prints the facility dossier when a player uses a terminal: Site number, Sector, the item held
 * downstairs, its ACS classes and its containment procedure. Reading is a Level 2 privilege; the
 * dispatch itself still needs Level 4.
 */
public final class SiteReport {
    public static void show(Player player, Level level, BlockPos pos) {
        SiteDossier site = SiteDossier.of(pos);
        player.sendSystemMessage(Component.translatable("message.scpfoundation.site_header")
                .withStyle(ChatFormatting.AQUA));
        player.sendSystemMessage(Component.translatable("message.scpfoundation.site_name",
                site.designation(), site.type(), site.sectorLabel()).withStyle(ChatFormatting.WHITE));

        if (Clearance.of(player) < 2) {
            player.sendSystemMessage(Component.translatable("message.scpfoundation.site_denied")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        AnomalyDossier dossier = site.contained();
        player.sendSystemMessage(dossier.header().withStyle(ChatFormatting.GRAY));
        if (Clearance.of(player) < dossier.accessLevel()) {
            player.sendSystemMessage(Component.translatable("message.scpfoundation.site_redacted",
                    dossier.id()).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        player.sendSystemMessage(dossier.classRow().withStyle(dossier.containment().color()));
        player.sendSystemMessage(Component.translatable("message.scpfoundation.site_procedure",
                dossier.procedure()).withStyle(ChatFormatting.GRAY));
    }

    private SiteReport() {
    }
}
