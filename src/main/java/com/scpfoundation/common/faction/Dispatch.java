/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.faction;

import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.entity.FoundationGuard;
import com.scpfoundation.common.entity.FoundationPersonnel;
import com.scpfoundation.common.entity.MtfOperative;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Containment dispatch.
 *
 * <p>Using a Foundation terminal with a Level 4+ card sends out a mixed team: site security plus a
 * Nine-Tailed Fox element.</p>
 *
 * <p>How the Backrooms entry works: the squad is spawned next to the player, tagged as both a
 * visitor (so The Backrooms' SpawnGuard leaves it alone) and a breach team. When the player
 * crosses into a Backrooms level, {@link BreachEvents} brings the squad across with them. The old
 * behaviour - teleporting the squad into a level the player was not in - left them standing in
 * unloaded chunks, which players correctly read as "the squad disappeared".</p>
 */
public final class Dispatch {
    public static final int GUARDS = 3;
    public static final int OPERATIVES = 3;
    /** Marks the personnel spawned by a terminal, so the breach handler can find them again. */
    public static final String SQUAD_TAG = "scpfoundation:breach_team";

    public static void handleTerminal(Player player, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (Clearance.of(player) < Clearance.DISPATCH) {
            player.displayClientMessage(Component.translatable(
                    "message.scpfoundation.clearance_denied", Clearance.DISPATCH), true);
            level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1.0F, 0.8F);
            return;
        }

        player.getCooldowns().addCooldown(ModItems.FOUNDATION_TERMINAL.get(), 60);
        player.displayClientMessage(Component.translatable(
                "message.scpfoundation.squad_deployed", GUARDS, OPERATIVES), true);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7F, 1.3F);

        spawnSquad(serverLevel, player);

        ServerLevel backrooms = BackroomsCompat.isLoaded()
                ? BackroomsCompat.findAnyLevel(serverLevel.getServer())
                : null;
        if (backrooms == null) {
            player.displayClientMessage(Component.translatable(
                    "message.scpfoundation.squad_no_backrooms"), false);
            return;
        }
        if (BackroomsCompat.isBackrooms(serverLevel)) {
            player.displayClientMessage(Component.translatable(
                    "message.scpfoundation.squad_backrooms",
                    serverLevel.dimension().location().toString()), false);
            return;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            BreachEvents.arm(serverPlayer);
        }
        player.displayClientMessage(Component.translatable(
                "message.scpfoundation.squad_standby"), false);
    }

    /** Spawns one guard element and one Nine-Tailed Fox element around the player. */
    public static List<FoundationPersonnel> spawnSquad(ServerLevel level, Player player) {
        List<FoundationPersonnel> squad = new ArrayList<>();
        for (int i = 0; i < GUARDS; i++) {
            FoundationGuard guard = ModEntities.FOUNDATION_GUARD.get().create(level);
            if (guard != null) {
                spawnAround(level, guard, player);
                squad.add(guard);
            }
        }
        for (int i = 0; i < OPERATIVES; i++) {
            MtfOperative operative = ModEntities.MTF_OPERATIVE.get().create(level);
            if (operative != null) {
                spawnAround(level, operative, player);
                squad.add(operative);
            }
        }
        return squad;
    }

    private static void spawnAround(ServerLevel level, FoundationPersonnel member, Player player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double radius = 2.0D + level.random.nextDouble() * 2.0D;
        member.moveTo(player.getX() + Math.cos(angle) * radius, player.getY(),
                player.getZ() + Math.sin(angle) * radius,
                level.random.nextFloat() * 360.0F, 0.0F);
        member.setPersistenceRequired();
        member.addTag(SQUAD_TAG);
        member.addTag(BackroomsCompat.VISITOR_TAG);
        level.addFreshEntity(member);
    }

    private Dispatch() {
    }
}
