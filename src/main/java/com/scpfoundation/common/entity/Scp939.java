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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * SCP-939, "With Many Voices".
 *
 * <p>A pack hunter with no eyes at all. It hunts by sound and heat, and it lures prey by
 * repeating voices it has heard - so whenever somebody talks near a 939, the thing will eventually
 * say it back in the same words. It exhales trace amounts of Class C amnestic, which is why its
 * victims come away with the wrong idea of where they are. Strong light makes it withdraw.</p>
 */
public class Scp939 extends Monster {
    private static final double VOICE_RANGE = 48.0D;
    private static final double ECHO_RANGE = 32.0D;
    private static final int MIMIC_DELAY = 70;
    private static final int LIGHT_THRESHOLD = 12;

    private String mimicName;
    private String mimicLine;
    private int mimicTicks;
    private int fleeCooldown;

    public Scp939(EntityType<? extends Scp939> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        this.addTag(BackroomsCompat.VISITOR_TAG);
        this.setCustomName(Component.translatable("entity.scpfoundation.scp_939"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
        if (this.fleeCooldown > 0) {
            this.fleeCooldown--;
        }
        this.lightTick();
        if (this.mimicTicks > 0 && --this.mimicTicks == 0 && this.mimicLine != null) {
            this.speakBack();
        }
    }

    /** It has no eyes and hates light: in a lit room it cannot work. */
    private void lightTick() {
        if (this.level().getMaxLocalRawBrightness(this.blockPosition()) < LIGHT_THRESHOLD) {
            return;
        }
        this.setTarget(null);
        if (this.fleeCooldown > 0) {
            return;
        }
        this.fleeCooldown = 20;
        Player nearest = this.level().getNearestPlayer(this, 16.0D);
        if (nearest == null) {
            return;
        }
        Vec3 away = this.position().subtract(nearest.position());
        away = new Vec3(away.x, 0.0D, away.z);
        if (away.lengthSqr() < 0.01D) {
            return;
        }
        away = away.normalize().scale(8.0D);
        this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, 1.1D);
    }

    /** Called by the chat handler: the nearest 939 records what it heard. */
    public static void onPlayerChat(ServerPlayer speaker, String message) {
        if (!(speaker.level() instanceof ServerLevel level)) {
            return;
        }
        String line = message.length() > 120 ? message.substring(0, 120) : message;
        for (Scp939 listener : level.getEntitiesOfClass(Scp939.class,
                speaker.getBoundingBox().inflate(VOICE_RANGE))) {
            listener.queueMimic(speaker.getScoreboardName(), line);
        }
    }

    private void queueMimic(String name, String line) {
        if (this.mimicTicks > 0) {
            return;
        }
        this.mimicName = name;
        this.mimicLine = line;
        this.mimicTicks = MIMIC_DELAY;
    }

    /** Repeats the voice back in the player's own chat, indistinguishable from the original. */
    private void speakBack() {
        for (Player player : this.level().players()) {
            if (player.distanceTo(this) <= ECHO_RANGE) {
                player.sendSystemMessage(Component.literal("<" + this.mimicName + "> " + this.mimicLine));
            }
        }
        this.level().playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_AMBIENT,
                SoundSource.HOSTILE, 1.0F, 0.6F);
        this.mimicLine = null;
    }

    /** The Class C amnestic it exhales: no idea where you are or where you were going. */
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 260, 0));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            player.displayClientMessage(Component.translatable("message.scpfoundation.scp939_amnesia"),
                    true);
            this.level().playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_STARE,
                    SoundSource.HOSTILE, 1.2F, 0.5F);
        }
        return hit;
    }
}
