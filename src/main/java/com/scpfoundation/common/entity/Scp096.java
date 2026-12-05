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
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * SCP-096, "The Shy Guy".
 *
 * <p>It is docile until somebody sees its face. The Wiki is explicit about the order of events:
 * an episode of screaming and weeping, one to two minutes of it, and only then the run. It cannot
 * be reasoned with, stopped or hidden from once that happens, so the enraged phase walks straight
 * at its witness and tears through anything softer than reinforced concrete on the way.</p>
 *
 * <p>Looking at it through an external camera, a photograph or a painting does <b>not</b> trigger
 * it - the Wiki says artistic depictions are exempt. That detail is deliberately kept.</p>
 */
public class Scp096 extends Monster {
    /** Gameplay-compressed version of the one-to-two minute distress window. */
    private static final int DISTRESS_TICKS = 200;
    private static final double OBSERVE_RANGE = 64.0D;
    /** cos of the cone in which a player counts as seeing its face. */
    private static final double VIEW_DOT = 0.62D;
    private static final double RAGE_SPEED = 0.42D;
    private static final double KILL_RANGE = 2.4D;
    private static final int BREAK_INTERVAL = 4;
    private static final int ATTACK_INTERVAL = 15;

    private int phase;
    private UUID rageTarget;
    private int distressTicks;
    private int attackCooldown;
    private int breakCooldown;
    private BlockPos home;

    public Scp096(EntityType<? extends Scp096> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        this.addTag(BackroomsCompat.VISITOR_TAG);
        this.setCustomName(Component.translatable("entity.scpfoundation.scp_096"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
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
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        switch (this.phase) {
            case 1 -> this.distressTick();
            case 2 -> this.rageTick();
            default -> this.calmTick();
        }
    }

    // --- calm phase -------------------------------------------------------------------------

    private void calmTick() {
        Player witness = this.findWitness();
        if (witness != null) {
            this.beginDistress(witness);
        }
    }

    /** The only trigger: a player whose view ray lands on its face with nothing opaque between. */
    private Player findWitness() {
        for (Player player : this.level().players()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.distanceTo(this) > OBSERVE_RANGE) {
                continue;
            }
            Vec3 eye = player.getEyePosition();
            Vec3 face = this.getEyePosition();
            Vec3 delta = face.subtract(eye);
            if (delta.lengthSqr() < 0.01D) {
                return player;
            }
            if (delta.normalize().dot(player.getViewVector(1.0F)) < VIEW_DOT) {
                continue;
            }
            if (this.hasClearSight(eye, face)) {
                return player;
            }
        }
        return null;
    }

    private void beginDistress(Player witness) {
        this.phase = 1;
        this.rageTarget = witness.getUUID();
        this.distressTicks = DISTRESS_TICKS;
        this.getNavigation().stop();
        this.level().playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_SCREAM,
                SoundSource.HOSTILE, 2.0F, 0.7F);
        witness.displayClientMessage(Component.translatable("message.scpfoundation.scp096_distress"), true);
        witness.sendSystemMessage(Component.translatable("message.scpfoundation.scp096_distress_chat")
                .withStyle(ChatFormatting.RED));
    }

    // --- distress phase ---------------------------------------------------------------------

    private void distressTick() {
        this.getNavigation().stop();
        this.lookAtTarget();
        if (this.distressTicks % 40 == 0) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_SCREAM,
                    SoundSource.HOSTILE, 1.5F, 0.6F);
        }
        if (--this.distressTicks <= 0) {
            this.phase = 2;
            this.broadcast("message.scpfoundation.scp096_rage");
        }
    }

    // --- rage phase -------------------------------------------------------------------------

    private void rageTick() {
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.breakCooldown > 0) {
            this.breakCooldown--;
        }

        Player target = this.findRageTarget();
        if (target == null) {
            this.calmDown();
            return;
        }
        this.lookAtTarget();

        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);

        if (distance > KILL_RANGE) {
            this.getNavigation().moveTo(target, 2.4D);
            if (distance > 3.0D) {
                this.setDeltaMovement(dx / distance * RAGE_SPEED, this.getDeltaMovement().y,
                        dz / distance * RAGE_SPEED);
            }
        } else if (this.attackCooldown <= 0) {
            this.attackCooldown = ATTACK_INTERVAL;
            this.getNavigation().stop();
            target.hurt(this.damageSources().mobAttack(this), 30.0F);
            this.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT,
                    SoundSource.HOSTILE, 1.0F, 0.5F);
        }

        // Nothing stops it. Anything softer than reinforced concrete is simply walked through.
        if (this.breakCooldown <= 0 && this.horizontalCollision) {
            this.breakCooldown = BREAK_INTERVAL;
            this.tearThrough(target);
        }
    }

    private Player findRageTarget() {
        if (this.rageTarget == null || this.level().getServer() == null) {
            return null;
        }
        Player candidate = this.level().getServer().getPlayerList().getPlayer(this.rageTarget);
        if (candidate == null || !candidate.isAlive() || candidate.isSpectator()
                || candidate.level() != this.level()) {
            return null;
        }
        return candidate;
    }

    private void lookAtTarget() {
        Player target = this.findRageTarget();
        if (target == null) {
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz < 0.0001D) {
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
    }

    private void tearThrough(Player target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.0001D) {
            return;
        }
        double stepX = dx / length;
        double stepZ = dz / length;
        this.destroy(BlockPos.containing(this.getX() + stepX, this.getY(), this.getZ() + stepZ));
        this.destroy(BlockPos.containing(this.getX() + stepX, this.getY() + 1.0D, this.getZ() + stepZ));
    }

    private void destroy(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        float hardness = state.getDestroySpeed(this.level(), pos);
        if (hardness < 0.0F || hardness > 3.5F) {
            return;
        }
        this.level().destroyBlock(pos, false);
    }

    private void calmDown() {
        this.phase = 0;
        this.rageTarget = null;
        if (this.home != null) {
            this.getNavigation().moveTo(this.home.getX() + 0.5D, this.home.getY(),
                    this.home.getZ() + 0.5D, 1.0D);
        }
    }

    private void broadcast(String key) {
        for (Player player : this.level().players()) {
            if (player.distanceTo(this) <= 64.0D) {
                player.sendSystemMessage(Component.translatable(key).withStyle(ChatFormatting.RED));
            }
        }
    }

    /** Ray samples, ignoring blocks that do not block light (air, glass, water, leaves). */
    private boolean hasClearSight(Vec3 from, Vec3 to) {
        Vec3 delta = to.subtract(from);
        double distance = delta.length();
        if (distance < 0.1D) {
            return true;
        }
        Vec3 direction = delta.normalize();
        int samples = (int) Math.ceil(distance / 0.4D);
        for (int i = 1; i < samples; i++) {
            Vec3 point = from.add(direction.scale(i * 0.4D));
            BlockPos pos = BlockPos.containing(point.x, point.y, point.z);
            if (this.level().getBlockState(pos).getLightBlock(this.level(), pos) > 0) {
                return false;
            }
        }
        return true;
    }
}
