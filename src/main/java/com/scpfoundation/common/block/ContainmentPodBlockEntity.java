/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.block;

import com.scpfoundation.ScpFoundation;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.entity.Scp173;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The pod watches for the first warm body that comes close. It does not care whether that body
 * carries a Level 3 card.
 */
public class ContainmentPodBlockEntity extends BlockEntity {
    private static final double TRIGGER_RADIUS = 12.0D;

    private boolean opened;

    public ContainmentPodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONTAINMENT_POD.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ContainmentPodBlockEntity pod) {
        if (pod.opened || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (level.getGameTime() % 10L != 0L) {
            return;
        }
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                TRIGGER_RADIUS, false);
        if (player == null) {
            return;
        }

        pod.opened = true;
        pod.setChanged();

        Scp173 anomaly = ModEntities.SCP_173.get().create(serverLevel);
        if (anomaly != null) {
            BlockPos spawnPos = findSpawnPos(level, pos);
            anomaly.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                    serverLevel.random.nextFloat() * 360.0F, 0.0F);
            anomaly.setPersistenceRequired();
            serverLevel.addFreshEntity(anomaly);
        } else {
            ScpFoundation.LOGGER.error("Could not release SCP-173 at {}", pos);
        }

        serverLevel.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.6F);
        player.displayClientMessage(Component.translatable("message.scpfoundation.pod_opened"), true);
    }

    /** Prefer a free neighbouring cell (the cage interior), fall back to standing on the pod. */
    private static BlockPos findSpawnPos(Level level, BlockPos podPos) {
        BlockPos[] candidates = {
                podPos.east(), podPos.west(), podPos.north(), podPos.south(), podPos.above()};
        for (BlockPos candidate : candidates) {
            if (level.getBlockState(candidate).getCollisionShape(level, candidate).isEmpty()) {
                return candidate;
            }
        }
        return podPos.above();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Opened", this.opened);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.opened = tag.getBoolean("Opened");
    }
}
