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
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Containment dispatch.
 *
 * <p>Using a Foundation terminal with a Level 4+ card sends out a mixed team: site security plus a
 * Nine-Tailed Fox element. If the Backrooms mod is installed the team walks through the first
 * Backrooms level it can find. If it is not installed the team simply patrols, which is exactly
 * the "works without the mod" behaviour the Foundation promised.</p>
 */
public final class Dispatch {
    public static final int GUARDS = 3;
    public static final int OPERATIVES = 3;
    private static final int BACKROOMS_INSERT_DELAY = 80;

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

        for (int i = 0; i < GUARDS; i++) {
            FoundationGuard guard = ModEntities.FOUNDATION_GUARD.get().create(serverLevel);
            if (guard != null) {
                spawnAround(serverLevel, guard, player);
            }
        }
        for (int i = 0; i < OPERATIVES; i++) {
            MtfOperative operative = ModEntities.MTF_OPERATIVE.get().create(serverLevel);
            if (operative != null) {
                spawnAround(serverLevel, operative, player);
            }
        }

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

        MinecraftServer server = serverLevel.getServer();
        server.tell(new TickTask(server.getTickCount() + BACKROOMS_INSERT_DELAY,
                () -> sendSquadToBackrooms(serverLevel, backrooms, player)));
    }

    private static void sendSquadToBackrooms(ServerLevel from, ServerLevel backrooms, Player player) {
        List<FoundationPersonnel> squad = from.getEntitiesOfClass(FoundationPersonnel.class,
                player.getBoundingBox().inflate(32.0D), member -> member.isAlive());
        if (squad.isEmpty()) {
            return;
        }
        BlockPos landing = safeLanding(backrooms);
        for (FoundationPersonnel member : squad) {
            member.stopRiding();
            member.teleportTo(backrooms, landing.getX() + 0.5D, landing.getY() + 0.5D,
                    landing.getZ() + 0.5D, java.util.EnumSet.noneOf(RelativeMovement.class),
                    member.getYRot(), member.getXRot());
        }
        player.sendSystemMessage(Component.translatable("message.scpfoundation.squad_backrooms",
                backrooms.dimension().location().toString()).withStyle(ChatFormatting.GOLD));
        backrooms.playSound(null, landing, SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    /** First floor with two blocks of air above it, around the level spawn. */
    private static BlockPos safeLanding(ServerLevel level) {
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(spawn.getX(),
                level.getMinBuildHeight() + 1, spawn.getZ());
        for (int y = level.getMinBuildHeight() + 1; y < level.getMaxBuildHeight() - 3; y++) {
            cursor.setY(y);
            if (level.getBlockState(cursor).isSolid()
                    && level.getBlockState(cursor.above()).isAir()
                    && level.getBlockState(cursor.above(2)).isAir()) {
                return cursor.above().immutable();
            }
        }
        return new BlockPos(spawn.getX(), 64, spawn.getZ());
    }

    private static void spawnAround(ServerLevel level, FoundationPersonnel member, Player player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double radius = 2.0D + level.random.nextDouble() * 2.0D;
        member.moveTo(player.getX() + Math.cos(angle) * radius, player.getY(),
                player.getZ() + Math.sin(angle) * radius,
                level.random.nextFloat() * 360.0F, 0.0F);
        member.setPersistenceRequired();
        level.addFreshEntity(member);
    }

    private Dispatch() {
    }
}
