/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.world;

import com.scpfoundation.ScpFoundation;
import com.scpfoundation.common.AnomalyScan;
import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.entity.FoundationPersonnel;
import com.scpfoundation.common.faction.Dispatch;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Optional;

/** {@code /scp info | squad | site | salute}. */
public final class ScpCommands {
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("scp")
                .then(Commands.literal("info").executes(ScpCommands::info))
                .then(Commands.literal("squad")
                        .requires(source -> source.hasPermission(2))
                        .executes(ScpCommands::squad))
                .then(Commands.literal("site")
                        .requires(source -> source.hasPermission(2))
                        .executes(ScpCommands::site))
                .then(Commands.literal("salute").executes(ScpCommands::salute)));
    }

    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayer();
        if (player != null) {
            AnomalyScan.report(player);
        }
        source.sendSuccess(() -> Component.literal("[SCP] backrooms mod = "
                + BackroomsCompat.isLoaded()
                + ", backrooms blocks = " + BackroomsCompat.seesBackroomsBlocks()
                + ", entities = " + com.scpfoundation.common.entity.ModEntities.ENTITIES.getEntries().size()),
                false);
        return 1;
    }

    private static int squad(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayerOrException();
        Dispatch.handleTerminal(player, player.level(), player.blockPosition());
        return 1;
    }

    private static int site(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());
        ContainmentSiteFeature feature = new ContainmentSiteFeature(NoneFeatureConfiguration.CODEC);
        FeaturePlaceContext<NoneFeatureConfiguration> placeContext = new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.getRandom(),
                origin, NoneFeatureConfiguration.INSTANCE);
        boolean placed = feature.place(placeContext);
        if (placed) {
            source.sendSuccess(() -> Component.translatable("message.scpfoundation.site_built",
                    origin.toShortString()), true);
            Player player = source.getPlayer();
            if (player != null) {
                SiteReport.show(player, level, origin);
            }
        } else {
            source.sendFailure(Component.literal(
                    "[SCP] Site placement refused (water, steep terrain, or out of bounds)."));
        }
        return placed ? 1 : 0;
    }

    private static int salute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Player player = source.getPlayerOrException();
        List<FoundationPersonnel> personnel = source.getLevel().getEntitiesOfClass(
                FoundationPersonnel.class, player.getBoundingBox().inflate(16.0D),
                member -> member.isAlive());
        if (personnel.isEmpty()) {
            source.sendFailure(Component.literal("[SCP] No Foundation personnel within 16 blocks."));
            return 0;
        }
        personnel.forEach(member -> member.startSalute(player));
        source.sendSuccess(() -> Component.literal("[SCP] " + personnel.size()
                + " Foundation personnel render honours."), false);
        return personnel.size();
    }

    private ScpCommands() {
    }
}
