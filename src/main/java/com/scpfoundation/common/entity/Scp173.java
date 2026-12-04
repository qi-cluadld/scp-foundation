/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * SCP-173. It does not move while it is being watched, and it does not need to move quickly while
 * nobody is watching. Line of sight is sampled through transparent blocks, so containment glass
 * does not hide it from you - glass is not an eye.
 */
public class Scp173 extends Monster {
    private static final double OBSERVE_RANGE = 48.0D;
    /** cos of the half-angle of the cone in which a player counts as "looking at it". */
    private static final double VIEW_DOT = 0.55D;
    private static final double STEP = 0.42D;

    private int attackCooldown;

    public Scp173(EntityType<? extends Scp173> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.addTag(com.scpfoundation.common.backrooms.BackroomsCompat.VISITOR_TAG);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        // Deliberately empty: movement, attacks and observation are all handled in tick().
    }

    @Override
    public boolean isPushable() {
        return false;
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
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }

        boolean observed = this.isObserved();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);

        Player target = this.level().getNearestPlayer(this, OBSERVE_RANGE);
        if (target == null) {
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.0001D) {
            return;
        }

        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.setYHeadRot(yaw);

        if (distance < 2.0D) {
            if (!observed && this.attackCooldown <= 0) {
                this.neckSnap(target);
                this.attackCooldown = 40;
            }
            return;
        }
        if (observed) {
            return;
        }

        double sx = dx / distance * STEP;
        double sz = dz / distance * STEP;
        if (this.level().noCollision(this, this.getBoundingBox().move(sx, 0.0D, sz))) {
            this.setPos(this.getX() + sx, this.getY(), this.getZ() + sz);
        } else if (this.level().noCollision(this, this.getBoundingBox().move(sx, 0.0D, 0.0D))) {
            this.setPos(this.getX() + sx, this.getY(), this.getZ());
        } else if (this.level().noCollision(this, this.getBoundingBox().move(0.0D, 0.0D, sz))) {
            this.setPos(this.getX(), this.getY(), this.getZ() + sz);
        } else if (this.onGround()) {
            this.getJumpControl().jump();
        }
    }

    private void neckSnap(Player target) {
        target.hurt(this.damageSources().mobAttack(this), 9.0F);
        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0), this);
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), this);
        this.level().playSound(null, this.blockPosition(), SoundEvents.STONE_BREAK,
                this.getSoundSource(), 1.5F, 0.6F);
    }

    /** True if any player is looking straight at it through nothing but air, water or glass. */
    public boolean isObserved() {
        for (Player player : this.level().players()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.distanceTo(this) > OBSERVE_RANGE) {
                continue;
            }
            Vec3 eye = player.getEyePosition();
            Vec3 delta = this.getEyePosition().subtract(eye);
            if (delta.lengthSqr() < 0.01D) {
                return true;
            }
            if (delta.normalize().dot(player.getViewVector(1.0F)) < VIEW_DOT) {
                continue;
            }
            if (this.hasClearSight(eye, this.getEyePosition())) {
                return true;
            }
        }
        return false;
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
            BlockState state = this.level().getBlockState(pos);
            if (!state.isAir() && state.getLightBlock(this.level(), pos) > 0) {
                return false;
            }
        }
        return true;
    }
}
