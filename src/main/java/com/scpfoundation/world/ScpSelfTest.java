/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.world;

import com.scpfoundation.ScpFoundation;
import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.block.ModBlocks;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

/**
 * Headless smoke test, active only with {@code -Dscp.selftest=true}: registers every entity,
 * verifies the registries, builds one containment site in the overworld and checks the pod.
 */
public final class ScpSelfTest {
    public static boolean enabled() {
        return Boolean.getBoolean("scp.selftest");
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        int failures = 0;

        boolean entities = true;
        for (EntityType<?> type : new EntityType<?>[]{
                ModEntities.FOUNDATION_GUARD.get(), ModEntities.MTF_OPERATIVE.get(),
                ModEntities.SCP_173.get()}) {
            try {
                Entity created = type.create(server.overworld());
                if (created == null) {
                    ScpFoundation.LOGGER.error("SELFTEST FAIL: cannot create {}", type);
                    entities = false;
                }
            } catch (Throwable throwable) {
                ScpFoundation.LOGGER.error("SELFTEST FAIL: constructing {} threw", type, throwable);
                entities = false;
            }
        }
        failures += check("all three entity types can be constructed", entities);

        boolean blocks = true;
        for (RegistryObject<Block> block : ModBlocks.BLOCKS.getEntries()) {
            if (!ForgeRegistries.BLOCKS.containsKey(block.getId())) {
                blocks = false;
                ScpFoundation.LOGGER.error("SELFTEST FAIL: block {} missing", block.getId());
            }
        }
        failures += check("every block is registered", blocks);

        failures += check("every ID card is registered",
                ModItems.ID_CARD_L1.get() != null && ModItems.ID_CARD_L2.get() != null
                        && ModItems.ID_CARD_L3.get() != null && ModItems.ID_CARD_L4.get() != null
                        && ModItems.ID_CARD_L5.get() != null && ModItems.O5_CARD.get() != null
                        && ModItems.MTF_OPERATIVE_BADGE.get() != null
                        && ModItems.MTF_COMMANDER_BADGE.get() != null);

        failures += check("containment site feature is registered", ForgeRegistries.FEATURES.containsKey(
                new ResourceLocation(ScpFoundation.MOD_ID, "containment_site")));

        failures += check("containment site placed feature loaded from datapack",
                server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE)
                        .containsKey(new ResourceLocation(ScpFoundation.MOD_ID, "containment_site")));

        failures += check("containment site biome modifier loaded from datapack",
                server.registryAccess().registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS)
                        .containsKey(new ResourceLocation(ScpFoundation.MOD_ID, "containment_sites")));

        failures += check("containment site loot table loaded from datapack",
                server.getLootData().getLootTable(new ResourceLocation(ScpFoundation.MOD_ID,
                        "chests/containment_site")) != net.minecraft.world.level.storage.loot.LootTable.EMPTY);

        net.minecraft.world.level.levelgen.placement.PlacedFeature siteFeature = server.registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE)
                .get(new ResourceLocation(ScpFoundation.MOD_ID, "containment_site"));
        boolean inBiome = siteFeature != null && server.overworld()
                .getBiome(new BlockPos(0, 64, 0)).value().getGenerationSettings().hasFeature(siteFeature);
        failures += check("overworld biome generation includes the containment site", inBiome);

        failures += check("backrooms detection reports consistently",
                !BackroomsCompat.isLoaded() || BackroomsCompat.seesBackroomsBlocks());

        ServerLevel overworld = server.overworld();
        BlockPos centre = placeSite(overworld);
        if (centre != null) {
            int surface = centre.getY();
            boolean pod = overworld.getBlockState(new BlockPos(centre.getX(), surface - 7,
                    centre.getZ())).is(ModBlocks.CONTAINMENT_POD.get());
            failures += check("containment pod generated in the chamber", pod);
            failures += check("foundation terminal generated in the hut",
                    overworld.getBlockState(new BlockPos(centre.getX(), surface,
                            centre.getZ() - 3)).is(ModBlocks.FOUNDATION_TERMINAL.get()));
            failures += check("supply chest generated with a block entity",
                    overworld.getBlockEntity(new BlockPos(centre.getX() - 4, surface - 7,
                            centre.getZ() + 4)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity);
        } else {
            failures += check("containment site feature places in the overworld", false);
        }

        if (failures == 0) {
            ScpFoundation.LOGGER.info("SELFTEST OK: registry, entities and containment site verified");
        } else {
            ScpFoundation.LOGGER.error("SELFTEST FAIL: {} checks failed", failures);
        }
        finish(server, failures == 0 ? 0 : 1);
    }

    /** Try a handful of chunks until one accepts the build; returns (centre x, surface, centre z). */
    private static BlockPos placeSite(ServerLevel level) {
        for (int attempt = 0; attempt < 8; attempt++) {
            int base = 32 + attempt * 64;
            BlockPos origin = new BlockPos(base, 0, base);
            int cx = (base >> 4 << 4) + 8;
            int cz = (base >> 4 << 4) + 8;
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
            ContainmentSiteFeature feature = new ContainmentSiteFeature(NoneFeatureConfiguration.CODEC);
            FeaturePlaceContext<NoneFeatureConfiguration> context = new FeaturePlaceContext<>(
                    Optional.empty(), level, level.getChunkSource().getGenerator(), level.getRandom(),
                    origin, NoneFeatureConfiguration.INSTANCE);
            if (feature.place(context)) {
                return new BlockPos(cx, surface, cz);
            }
        }
        return null;
    }

    private static int check(String name, boolean ok) {
        if (ok) {
            ScpFoundation.LOGGER.info("SELFTEST  ok   {}", name);
            return 0;
        }
        ScpFoundation.LOGGER.error("SELFTEST  FAIL {}", name);
        return 1;
    }

    private static void finish(MinecraftServer server, int code) {
        if (Boolean.getBoolean("scp.selftest.exit")) {
            new Thread(() -> {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                server.halt(false);
                Runtime.getRuntime().halt(code);
            }, "scp-selftest-exit").start();
        }
    }
}
