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
import com.scpfoundation.common.entity.FoundationPersonnel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The "squad follows you through the rift" half of a containment dispatch.
 *
 * <p>A terminal squad is armed here when it is sent from the overworld. The moment the player
 * enters a Backrooms level the waiting squad is retired and an identical Epsilon-11 element is
 * deployed at the player's side. Deployment is always done with a fresh spawn in the player's own
 * (loaded) chunk; the squad is never dumped into a level the player is not in, which used to
 * strand it in unloaded chunks.</p>
 *
 * <p>The squad itself carries the {@code thebackrooms:visitor} tag, so the Backrooms' SpawnGuard
 * will not sweep it out after arrival.</p>
 */
public final class BreachEvents {
    private static final Set<UUID> AWAITING = new HashSet<>();
    private static final Map<UUID, BlockPos> LAST_POSITION = new HashMap<>();
    private static final Map<UUID, ResourceKey<Level>> LAST_LEVEL = new HashMap<>();

    /** Arms the current squad so it follows the player into the next Backrooms level. */
    public static void arm(ServerPlayer player) {
        AWAITING.add(player.getUUID());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level) || BackroomsCompat.isBackrooms(level)) {
            return;
        }
        LAST_POSITION.put(player.getUUID(), player.blockPosition());
        LAST_LEVEL.put(player.getUUID(), level.dimension());
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!BackroomsCompat.isLoaded() || !BackroomsCompat.isBackrooms(event.getTo())) {
            return;
        }
        if (!AWAITING.remove(player.getUUID()) || player.getServer() == null) {
            return;
        }
        ServerLevel destination = player.getServer().getLevel(event.getTo());
        if (destination == null) {
            return;
        }

        retireWaitingSquad(player, event.getFrom());

        Dispatch.spawnSquad(destination, player);
        destination.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D,
                player.getZ(), 40, 1.5D, 1.0D, 1.5D, 0.15D);
        destination.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, 0.9F);
        player.sendSystemMessage(Component.translatable("message.scpfoundation.squad_backrooms",
                destination.dimension().location().toString()).withStyle(ChatFormatting.GOLD));
    }

    /** Removes the overworld squad that was waiting for the player, so it is not left behind. */
    private void retireWaitingSquad(ServerPlayer player, ResourceKey<Level> fromKey) {
        BlockPos anchor = LAST_POSITION.get(player.getUUID());
        ResourceKey<Level> lastLevel = LAST_LEVEL.get(player.getUUID());
        if (anchor == null || lastLevel == null || !lastLevel.equals(fromKey)
                || player.getServer() == null) {
            return;
        }
        ServerLevel from = player.getServer().getLevel(fromKey);
        if (from == null) {
            return;
        }
        List<FoundationPersonnel> waiting = from.getEntitiesOfClass(FoundationPersonnel.class,
                new AABB(anchor).inflate(64.0D),
                member -> member.isAlive() && member.getTags().contains(Dispatch.SQUAD_TAG));
        waiting.forEach(net.minecraft.world.entity.Entity::discard);
    }

    public BreachEvents() {
    }
}
