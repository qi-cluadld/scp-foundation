/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.client;

import com.scpfoundation.common.entity.Saluting;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * The vanilla player model, plus one extra animation: while the entity is saluting, the right arm
 * snaps up to the temple.
 */
@OnlyIn(Dist.CLIENT)
public class SalutingPlayerModel<T extends LivingEntity> extends PlayerModel<T> {
    public SalutingPlayerModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (entity instanceof Saluting saluting && saluting.isSaluting()) {
            this.rightArm.xRot = -2.7F;
            this.rightArm.yRot = 0.1F;
            this.rightArm.zRot = 0.6F;
        }
    }
}
