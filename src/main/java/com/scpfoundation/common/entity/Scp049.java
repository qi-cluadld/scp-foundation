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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * SCP-049, the Plague Doctor.
 *
 * <p>Its "cure" stops every biological function on skin contact; what it leaves behind are
 * SCP-049-2 instances, barely ambulatory cadavers. It does not consider itself hostile - it will
 * only come for players it reads as infected, and lavender (lilac here) keeps it calm.</p>
 */
public class Scp049 extends Monster {
    private static final double PESTILENCE_RANGE = 24.0D;
    private static final double LAVENDER_RANGE = 8.0D;
    private static final int SCAN_PERIOD = 20;

    private int scanCooldown;

    public Scp049(EntityType<? extends Scp049> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        this.addTag(BackroomsCompat.VISITOR_TAG);
        this.setCustomName(Component.translatable("entity.scpfoundation.scp_049"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (--this.scanCooldown > 0) {
            return;
        }
        this.scanCooldown = SCAN_PERIOD;

        if (this.lavenderNearby()) {
            this.setTarget(null);
            this.getNavigation().stop();
            return;
        }
        if (this.getTarget() == null || !this.getTarget().isAlive()) {
            Player infected = this.nearestInfectedPlayer();
            if (infected != null) {
                this.setTarget(infected);
            }
        }
    }

    /** It can see the pestilence on anyone already suffering from something. */
    private Player nearestInfectedPlayer() {
        Player best = null;
        double bestDistance = PESTILENCE_RANGE;
        for (Player player : this.level().players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()) {
                continue;
            }
            double distance = player.distanceTo(this);
            if (distance < bestDistance && isInfected(player)) {
                best = player;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean isInfected(Player player) {
        return player.hasEffect(MobEffects.POISON) || player.hasEffect(MobEffects.WITHER)
                || player.hasEffect(MobEffects.DARKNESS) || player.hasEffect(MobEffects.HUNGER)
                || player.hasEffect(MobEffects.CONFUSION) || player.hasEffect(MobEffects.WEAKNESS)
                || player.hasEffect(MobEffects.DIG_SLOWDOWN) || player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
    }

    /** Lilac stands in for lavender: the Wiki says the scent of L. multifida calms it. */
    private boolean lavenderNearby() {
        BlockPos origin = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -3, -4), origin.offset(4, 3, 4))) {
            if (this.blockPosition().distSqr(pos) > LAVENDER_RANGE * LAVENDER_RANGE) {
                continue;
            }
            BlockState state = this.level().getBlockState(pos);
            if (state.is(Blocks.LILAC) || state.is(Blocks.PEONY) || state.is(Blocks.ROSE_BUSH)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Skin contact stops every biological function. The victim does not survive the touch, and the
     * body is repurposed as SCP-049-2.
     */
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (!hit || !(target instanceof LivingEntity victim) || !victim.isAlive()) {
            return hit;
        }
        if (victim instanceof Scp049Two) {
            return hit;
        }
        victim.hurt(this.damageSources().mobAttack(this), victim.getMaxHealth() * 4.0F + 100.0F);
        if (victim.isDeadOrDying()) {
            this.convert(victim);
        }
        return true;
    }

    private void convert(LivingEntity victim) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Scp049Two specimen = ModEntities.SCP_049_TWO.get().create(level);
        if (specimen == null) {
            return;
        }
        specimen.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), 0.0F);
        specimen.setPersistenceRequired();
        level.addFreshEntity(specimen);
        level.playSound(null, victim.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE,
                SoundSource.HOSTILE, 1.0F, 0.5F);
        for (Player player : level.players()) {
            if (player.distanceTo(victim) <= 24.0D) {
                player.sendSystemMessage(Component.translatable(
                        "message.scpfoundation.scp049_surgery"));
            }
        }
    }
}
