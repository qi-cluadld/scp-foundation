/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.item;

import com.scpfoundation.common.faction.Clearance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A Foundation ID card. The clearance level decides who salutes you, which doors the terminal
 * trusts, and how the anomalies treat you when they read the badge. The tooltip uses the
 * Foundation's own clearance names, e.g. {@code Level 3 · Secret}.
 */
public class IdCardItem extends Item {
    private final int clearance;

    public IdCardItem(int clearance, Properties properties) {
        super(properties);
        this.clearance = clearance;
    }

    public int clearance() {
        return this.clearance;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.scpfoundation.clearance",
                Component.translatable(Clearance.labelKey(this.clearance)))
                .withStyle(ChatFormatting.GRAY));
    }
}
