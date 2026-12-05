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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * SCP-049-2: a corpse the Plague Doctor has "cured". It keeps only basic motor function and
 * turns violent when disturbed or ordered, so the vanilla zombie brain is the right fit.
 */
public class Scp049Two extends Zombie {
    public Scp049Two(EntityType<? extends Scp049Two> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        this.addTag(BackroomsCompat.VISITOR_TAG);
        this.setCustomName(Component.translatable("entity.scpfoundation.scp_049_two"));
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }
}
