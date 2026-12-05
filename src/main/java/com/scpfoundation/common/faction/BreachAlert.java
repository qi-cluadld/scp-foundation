/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.faction;

import com.scpfoundation.common.anomaly.AnomalyDossier;
import com.scpfoundation.common.entity.ChaosInsurgency;
import com.scpfoundation.common.entity.MtfOperative;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.world.SiteDossier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * What happens when a pod opens for the wrong person: the site-wide breach broadcast, the
 * Epsilon-11 response element, and - because chaos always finds a breach - the occasional Chaos
 * Insurgency looter who came to steal what the Foundation just lost.
 */
public final class BreachAlert {
    private static final double BROADCAST_RADIUS = 128.0D;
    private static final int RESPONSE_SIZE = 2;
    private static final int LOOTERS = 2;
    /** The Chaos Insurgency shows up at roughly one breach in four. */
    private static final float INSURGENCY_CHANCE = 0.25F;

    public static void onBreach(ServerLevel level, BlockPos pos, SiteDossier site) {
        AnomalyDossier dossier = site.contained();

        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(pos) > BROADCAST_RADIUS * BROADCAST_RADIUS) {
                continue;
            }
            player.sendSystemMessage(Component.translatable("message.scpfoundation.breach_header")
                    .withStyle(ChatFormatting.RED));
            player.sendSystemMessage(Component.translatable("message.scpfoundation.breach_body",
                    site.designation(), site.sectorLabel(), dossier.id())
                    .withStyle(ChatFormatting.GRAY));
            player.sendSystemMessage(Component.translatable("message.scpfoundation.breach_instructions",
                    dossier.procedure()).withStyle(ChatFormatting.DARK_GRAY));
        }

        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.6F);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.5F);

        BlockPos surface = pos.above(8);
        for (int i = 0; i < RESPONSE_SIZE; i++) {
            MtfOperative operative = ModEntities.MTF_OPERATIVE.get().create(level);
            if (operative == null) {
                continue;
            }
            operative.moveTo(surface.getX() + 0.5D + level.random.nextInt(5) - 2, surface.getY(),
                    surface.getZ() + 0.5D + level.random.nextInt(5) - 2,
                    level.random.nextFloat() * 360.0F, 0.0F);
            operative.setPersistenceRequired();
            operative.addTag(Dispatch.SQUAD_TAG);
            level.addFreshEntity(operative);
        }

        if (level.random.nextFloat() < INSURGENCY_CHANCE) {
            for (int i = 0; i < LOOTERS; i++) {
                ChaosInsurgency looter = ModEntities.CHAOS_INSURGENCY.get().create(level);
                if (looter == null) {
                    continue;
                }
                looter.moveTo(surface.getX() + 0.5D + level.random.nextInt(17) - 8, surface.getY(),
                        surface.getZ() + 0.5D + level.random.nextInt(17) - 8,
                        level.random.nextFloat() * 360.0F, 0.0F);
                looter.setPersistenceRequired();
                level.addFreshEntity(looter);
            }
        }
    }

    private BreachAlert() {
    }
}
