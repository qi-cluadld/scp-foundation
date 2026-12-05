/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.faction;

/**
 * Reads the operator's clearance out of their pockets. Carrying a card is enough: the Foundation
 * does not check whether the photo on it is actually you.
 */
public final class Clearance {
    /** Lowest card level a site guard will salute. */
    public static final int SALUTE_GUARD = 3;
    /** Lowest card level a Nine-Tailed Fox operative will render honours to. */
    public static final int SALUTE_MTF = 4;
    /** Lowest card level a terminal accepts for a containment dispatch. */
    public static final int DISPATCH = 4;
    public static final int O5 = 6;

    public static int of(net.minecraft.world.entity.player.Player player) {
        int best = bestOf(player.getInventory().items);
        best = Math.max(best, bestOf(player.getInventory().offhand));
        return best;
    }

    private static int bestOf(java.util.List<net.minecraft.world.item.ItemStack> stacks) {
        int best = 0;
        for (net.minecraft.world.item.ItemStack stack : stacks) {
            if (!stack.isEmpty() && stack.getItem() instanceof com.scpfoundation.common.item.IdCardItem card) {
                best = Math.max(best, card.clearance());
            }
        }
        return best;
    }

    /**
     * The Wiki's official name for a clearance level: Level 0 "For Official Use Only" through
     * Level 5 "Thaumiel", with the O5 Council above all of them.
     */
    public static String labelKey(int level) {
        int clamped = Math.max(0, Math.min(O5, level));
        return "scpfoundation.clearance." + clamped;
    }

    private Clearance() {
    }
}
