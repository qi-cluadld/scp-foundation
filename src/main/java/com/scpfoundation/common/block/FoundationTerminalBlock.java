/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.block;

import com.scpfoundation.common.faction.Dispatch;
import com.scpfoundation.world.SiteReport;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The command terminal inside every containment site. It prints the facility dossier first, then
 * a Level 4+ card can send a containment team out; the team is smart enough to walk into the
 * Backrooms when one exists.
 */
public class FoundationTerminalBlock extends Block {
    public FoundationTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            SiteReport.show(player, level, pos);
            Dispatch.handleTerminal(player, level, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
