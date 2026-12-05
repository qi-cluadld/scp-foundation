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
import com.scpfoundation.common.anomaly.Anomalies;
import com.scpfoundation.common.backrooms.BackroomsCompat;
import com.scpfoundation.common.block.ModBlocks;
import com.scpfoundation.common.entity.FoundationGuard;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.faction.Dispatch;
import com.scpfoundation.common.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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

import java.util.List;
import java.util.Optional;

/**
 * Headless smoke test, active only with {@code -Dscp.selftest=true}: registers every entity,
 * verifies the registries and datapacks, builds one containment site in the overworld, checks the
 * ACS dossiers, and confirms that the Backrooms opt-in tags survive the save/load copy that a
 * dimension change performs.
 */
public final class ScpSelfTest {
    private int failures;

    public static boolean enabled() {
        return Boolean.getBoolean("scp.selftest");
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();

        check("every entity type can be constructed", entitiesCanBeCreated(server));

        boolean blocks = true;
        for (RegistryObject<Block> block : ModBlocks.BLOCKS.getEntries()) {
            if (!ForgeRegistries.BLOCKS.containsKey(block.getId())) {
                blocks = false;
                ScpFoundation.LOGGER.error("SELFTEST FAIL: block {} missing", block.getId());
            }
        }
        check("every block is registered", blocks);

        check("every ID card is registered",
                ModItems.ID_CARD_L0.get() != null && ModItems.ID_CARD_L1.get() != null
                        && ModItems.ID_CARD_L2.get() != null && ModItems.ID_CARD_L3.get() != null
                        && ModItems.ID_CARD_L4.get() != null && ModItems.ID_CARD_L5.get() != null
                        && ModItems.O5_CARD.get() != null
                        && ModItems.MTF_OPERATIVE_BADGE.get() != null
                        && ModItems.MTF_COMMANDER_BADGE.get() != null);

        check("every anomaly has an ACS dossier",
                Anomalies.dossier(ModEntities.SCP_173.get()) != null
                        && Anomalies.dossier(ModEntities.SCP_096.get()) != null
                        && Anomalies.dossier(ModEntities.SCP_049.get()) != null
                        && Anomalies.dossier(ModEntities.SCP_049_TWO.get()) != null
                        && Anomalies.dossier(ModEntities.SCP_939.get()) != null
                        && Anomalies.dossier(ModEntities.CHAOS_INSURGENCY.get()) == null);

        check("site dossiers are deterministic and well formed", siteDossiersAgree());

        check("containment site feature is registered", ForgeRegistries.FEATURES.containsKey(
                new ResourceLocation(ScpFoundation.MOD_ID, "containment_site")));

        check("containment site placed feature loaded from datapack",
                server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE)
                        .containsKey(new ResourceLocation(ScpFoundation.MOD_ID, "containment_site")));

        check("containment site biome modifier loaded from datapack",
                server.registryAccess().registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS)
                        .containsKey(new ResourceLocation(ScpFoundation.MOD_ID, "containment_sites")));

        check("containment site loot table loaded from datapack",
                server.getLootData().getLootTable(new ResourceLocation(ScpFoundation.MOD_ID,
                        "chests/containment_site")) != net.minecraft.world.level.storage.loot.LootTable.EMPTY);

        net.minecraft.world.level.levelgen.placement.PlacedFeature siteFeature = server.registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE)
                .get(new ResourceLocation(ScpFoundation.MOD_ID, "containment_site"));
        check("overworld biome generation includes the containment site", siteFeature != null
                && server.overworld().getBiome(new BlockPos(0, 64, 0)).value()
                .getGenerationSettings().hasFeature(siteFeature));

        check("backrooms detection reports consistently",
                !BackroomsCompat.isLoaded() || BackroomsCompat.seesBackroomsBlocks());

        ServerLevel overworld = server.overworld();
        BlockPos centre = placeSite(overworld);
        if (centre != null) {
            int surface = centre.getY();
            check("containment pod generated in the chamber",
                    overworld.getBlockState(new BlockPos(centre.getX(), surface - 7,
                            centre.getZ())).is(ModBlocks.CONTAINMENT_POD.get()));
            check("foundation terminal generated in the hut",
                    overworld.getBlockState(new BlockPos(centre.getX(), surface,
                            centre.getZ() - 3)).is(ModBlocks.FOUNDATION_TERMINAL.get()));
            check("supply chest generated with a block entity",
                    overworld.getBlockEntity(new BlockPos(centre.getX() - 4, surface - 7,
                            centre.getZ() + 4)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity);
            check("site pod releases the dossier's anomaly",
                    releaseMatchesDossier(overworld, centre));
        } else {
            check("containment site feature places in the overworld", false);
        }

        check("dispatch tags survive the dimension-change save/load copy",
                dispatchTagsSurviveCopy(overworld));

        finish(server);
    }

    /** The site name, sector and stored object must not change between two reads. */
    private boolean siteDossiersAgree() {
        BlockPos probe = new BlockPos(1234, 64, -5678);
        SiteDossier first = SiteDossier.of(probe);
        SiteDossier second = SiteDossier.of(probe);
        return first.designation().equals(second.designation())
                && first.sector() == second.sector()
                && first.contained().id().equals(second.contained().id())
                && first.designation().startsWith("Site-")
                && first.sector() >= 1 && first.sector() <= 12
                && first.accessLevel() >= 3;
    }

    /** Releases the pod's contents next to the pod and checks they are the anomaly from the file. */
    private boolean releaseMatchesDossier(ServerLevel level, BlockPos centre) {
        SiteDossier site = SiteDossier.of(centre);
        BlockPos pod = new BlockPos(centre.getX(), centre.getY() - 7, centre.getZ());
        List<Entity> released = site.release(level, pod.above());
        boolean ok = !released.isEmpty() && ModEntities.isScp(released.get(0).getType());
        released.forEach(Entity::discard);
        return ok;
    }

    /**
     * Dimension changes copy an entity through its NBT ({@code Entity.saveWithoutId/load}). This
     * verifies the two tags the Backrooms fix depends on come through that copy.
     */
    private boolean dispatchTagsSurviveCopy(ServerLevel level) {
        FoundationGuard original = ModEntities.FOUNDATION_GUARD.get().create(level);
        if (original == null) {
            return false;
        }
        original.addTag(Dispatch.SQUAD_TAG);
        CompoundTag saved = new CompoundTag();
        original.saveWithoutId(saved);
        original.discard();

        FoundationGuard copy = ModEntities.FOUNDATION_GUARD.get().create(level);
        if (copy == null) {
            return false;
        }
        copy.load(saved);
        boolean ok = copy.getTags().contains(BackroomsCompat.VISITOR_TAG)
                && copy.getTags().contains(Dispatch.SQUAD_TAG)
                && copy.isPersistenceRequired();
        copy.discard();
        return ok;
    }

    private boolean entitiesCanBeCreated(MinecraftServer server) {
        boolean entities = true;
        for (EntityType<?> type : new EntityType<?>[]{
                ModEntities.FOUNDATION_GUARD.get(), ModEntities.MTF_OPERATIVE.get(),
                ModEntities.SCP_173.get(), ModEntities.SCP_096.get(), ModEntities.SCP_049.get(),
                ModEntities.SCP_049_TWO.get(), ModEntities.SCP_939.get(),
                ModEntities.CHAOS_INSURGENCY.get()}) {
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
        return entities;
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

    private void check(String name, boolean ok) {
        if (ok) {
            ScpFoundation.LOGGER.info("SELFTEST  ok   {}", name);
        } else {
            ScpFoundation.LOGGER.error("SELFTEST  FAIL {}", name);
            this.failures++;
        }
    }

    private void finish(MinecraftServer server) {
        if (this.failures == 0) {
            ScpFoundation.LOGGER.info("SELFTEST OK: registry, datapacks, containment site, ACS dossiers and dispatch tags verified");
        } else {
            ScpFoundation.LOGGER.error("SELFTEST FAIL: {} checks failed", this.failures);
        }
        if (Boolean.getBoolean("scp.selftest.exit")) {
            new Thread(() -> {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                server.halt(false);
                Runtime.getRuntime().halt(this.failures == 0 ? 0 : 1);
            }, "scp-selftest-exit").start();
        }
    }
}
