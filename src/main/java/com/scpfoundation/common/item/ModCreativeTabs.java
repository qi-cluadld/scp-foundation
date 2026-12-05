/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.item;

import com.scpfoundation.ScpFoundation;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ScpFoundation.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.scpfoundation"))
                    .icon(() -> new ItemStack(ModItems.MTF_COMMANDER_BADGE.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.ID_CARD_L0.get());
                        output.accept(ModItems.ID_CARD_L1.get());
                        output.accept(ModItems.ID_CARD_L2.get());
                        output.accept(ModItems.ID_CARD_L3.get());
                        output.accept(ModItems.ID_CARD_L4.get());
                        output.accept(ModItems.ID_CARD_L5.get());
                        output.accept(ModItems.MTF_OPERATIVE_BADGE.get());
                        output.accept(ModItems.MTF_COMMANDER_BADGE.get());
                        output.accept(ModItems.O5_CARD.get());
                        output.accept(ModItems.ANOMALY_DETECTOR.get());
                        output.accept(ModItems.FOUNDATION_GUARD_SPAWN_EGG.get());
                        output.accept(ModItems.MTF_OPERATIVE_SPAWN_EGG.get());
                        output.accept(ModItems.SCP_173_SPAWN_EGG.get());
                        output.accept(ModItems.SCP_096_SPAWN_EGG.get());
                        output.accept(ModItems.SCP_049_SPAWN_EGG.get());
                        output.accept(ModItems.SCP_939_SPAWN_EGG.get());
                        output.accept(ModItems.CHAOS_INSURGENCY_SPAWN_EGG.get());
                        output.accept(ModItems.FOUNDATION_WALL.get());
                        output.accept(ModItems.FOUNDATION_FLOOR.get());
                        output.accept(ModItems.HAZARD_STRIPE.get());
                        output.accept(ModItems.CONTAINMENT_GLASS.get());
                        output.accept(ModItems.SITE_LAMP.get());
                        output.accept(ModItems.FOUNDATION_TERMINAL.get());
                        output.accept(ModItems.CONTAINMENT_POD.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
