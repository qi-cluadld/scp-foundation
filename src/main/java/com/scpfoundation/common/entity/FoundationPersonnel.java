/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.entity;

import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.faction.Clearance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Shared foundation personnel behaviour: patrol, fight anomalies, and render honours when an
 * operator carrying a high-clearance ID card gets close.
 */
public abstract class FoundationPersonnel extends PathfinderMob implements Saluting {
    private static final int SALUTE_LENGTH = 60;
    private static final int SALUTE_SCAN_PERIOD = 40;
    private static final double SALUTE_RANGE = 12.0D;

    private int saluteTicks;
    private int saluteScan;
    private Player saluteTarget;

    protected FoundationPersonnel(EntityType<? extends FoundationPersonnel> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        this.setPersistenceRequired();
        // Public opt-in tag: The Backrooms' SpawnGuard never sweeps tagged visitors out of its levels.
        this.addTag(BackroomsCompat.VISITOR_TAG);
    }

    protected static AttributeSupplier.Builder personnelAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 4.0D);
    }

    /** The clearance level that makes this unit salute. */
    protected abstract int saluteThreshold();

    /** Translation key of the action-bar line shown to the saluted player. */
    protected abstract String saluteMessageKey();

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        if (this.saluteTicks > 0) {
            this.saluteTicks--;
            this.getNavigation().stop();
            if (this.saluteTarget != null && this.saluteTarget.isAlive()) {
                this.getLookControl().setLookAt(this.saluteTarget, 30.0F, 30.0F);
            }
            return;
        }

        if (--this.saluteScan <= 0) {
            this.saluteScan = SALUTE_SCAN_PERIOD;
            Player player = this.level().getNearestPlayer(this, SALUTE_RANGE);
            if (player != null && !player.isSpectator() && Clearance.of(player) >= this.saluteThreshold()) {
                this.startSalute(player);
            }
        }
    }

    public void startSalute(Player player) {
        if (this.saluteTicks > 0) {
            return;
        }
        this.saluteTicks = SALUTE_LENGTH;
        this.saluteTarget = player;
        this.getNavigation().stop();
        this.getLookControl().setLookAt(player, 30.0F, 30.0F);
        this.level().playSound(null, this.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON,
                this.getSoundSource(), 0.5F, 1.4F);
        player.displayClientMessage(Component.translatable(this.saluteMessageKey()), true);
    }

    @Override
    public boolean isSaluting() {
        return this.saluteTicks > 0;
    }

    @Override
    public int saluteTicks() {
        return this.saluteTicks;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && Clearance.of(player) >= this.saluteThreshold()) {
            this.startSalute(player);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
