/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation;

import com.scpfoundation.client.ScpClient;
import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.block.ModBlockEntities;
import com.scpfoundation.common.block.ModBlocks;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.item.ModCreativeTabs;
import com.scpfoundation.common.item.ModItems;
import com.scpfoundation.world.ContainmentSiteFeature;
import com.scpfoundation.world.ScpCommands;
import com.scpfoundation.world.ScpSelfTest;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SCP Foundation - Secure. Contain. Protect.
 *
 * <p>The Foundation builds small containment sites under the surface of the overworld, sends
 * Nine-Tailed Fox teams after anomalies, and has learned to read the Backrooms signature even
 * when the Backrooms mod is not installed.</p>
 */
@Mod(ScpFoundation.MOD_ID)
public final class ScpFoundation {
    public static final String MOD_ID = "scpfoundation";
    public static final Logger LOGGER = LoggerFactory.getLogger("SCPFoundation");

    public ScpFoundation() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ContainmentSiteFeature.FEATURES.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(ModEntities::onAttributes);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ScpClient.bind(modBus));

        MinecraftForge.EVENT_BUS.addListener(ScpCommands::register);
        MinecraftForge.EVENT_BUS.register(new com.scpfoundation.common.faction.BreachEvents());
        MinecraftForge.EVENT_BUS.register(new com.scpfoundation.common.anomaly.Mimicry());
        if (ScpSelfTest.enabled()) {
            MinecraftForge.EVENT_BUS.register(new ScpSelfTest());
            LOGGER.info("SCP Foundation self-test armed.");
        }

        LOGGER.info("SCP Foundation online. Secure. Contain. Protect.");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> LOGGER.info(
                "SCP Foundation ready: {} blocks, {} items, {} entities; backrooms compatibility = {}",
                ModBlocks.BLOCKS.getEntries().size(),
                ModItems.ITEMS.getEntries().size(),
                ModEntities.ENTITIES.getEntries().size(),
                BackroomsCompat.isLoaded() ? "armed" : "standalone"));
    }
}
