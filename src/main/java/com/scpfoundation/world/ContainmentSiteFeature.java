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
import com.scpfoundation.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import com.mojang.serialization.Codec;

/**
 * A small Foundation containment site: a concrete hut on the surface, a ladder shaft, and one
 * containment chamber below with an SCP-173 pod in a glass cage.
 *
 * <p>The whole build fits inside a single chunk: the feature re-centres itself on the chunk centre
 * before laying the 13x13 pad, so world generation never has to write across a chunk border.</p>
 */
public class ContainmentSiteFeature extends Feature<NoneFeatureConfiguration> {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, ScpFoundation.MOD_ID);

    public static final RegistryObject<Feature<?>> CONTAINMENT_SITE = FEATURES.register("containment_site",
            () -> new ContainmentSiteFeature(NoneFeatureConfiguration.CODEC));

    private static final ResourceLocation LOOT =
            new ResourceLocation(ScpFoundation.MOD_ID, "chests/containment_site");

    private static final int RADIUS = 6;
    private static final int CHAMBER_RADIUS = 5;

    public ContainmentSiteFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int cx = (origin.getX() >> 4 << 4) + 8;
        int cz = (origin.getZ() >> 4 << 4) + 8;
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        if (surface <= level.getMinBuildHeight() + 24 || surface >= level.getMaxBuildHeight() - 12) {
            return false;
        }

        // Reject water and steep slopes: the Foundation does not pour concrete into an ocean.
        int minHeight = surface;
        int maxHeight = surface;
        for (int[] corner : new int[][]{{-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
            int height = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,
                    cx + corner[0], cz + corner[1]);
            minHeight = Math.min(minHeight, height);
            maxHeight = Math.max(maxHeight, height);
        }
        if (maxHeight - minHeight > 5) {
            return false;
        }
        BlockState ground = level.getBlockState(new BlockPos(cx, surface - 1, cz));
        if (ground.isAir() || !ground.getFluidState().isEmpty()) {
            return false;
        }

        build(level, random, cx, surface, cz);
        return true;
    }

    private void build(WorldGenLevel level, RandomSource random, int cx, int surface, int cz) {
        BlockState floor = ModBlocks.FOUNDATION_FLOOR.get().defaultBlockState();
        BlockState wall = ModBlocks.FOUNDATION_WALL.get().defaultBlockState();
        BlockState hazard = ModBlocks.HAZARD_STRIPE.get().defaultBlockState();
        BlockState glass = ModBlocks.CONTAINMENT_GLASS.get().defaultBlockState();
        BlockState lamp = ModBlocks.SITE_LAMP.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState();

        // 1. Clear the pad volume and lay the concrete platform.
        for (int x = cx - RADIUS; x <= cx + RADIUS; x++) {
            for (int z = cz - RADIUS; z <= cz + RADIUS; z++) {
                for (int y = surface; y <= surface + 6; y++) {
                    set(level, x, y, z, air);
                }
                set(level, x, surface - 1, z, floor);
            }
        }

        // 2. Underground chamber, carved out below the pad.
        int chamberFloor = surface - 8;
        int chamberTop = surface - 4;
        int chamberCeiling = surface - 3;
        for (int x = cx - CHAMBER_RADIUS; x <= cx + CHAMBER_RADIUS; x++) {
            for (int z = cz - CHAMBER_RADIUS; z <= cz + CHAMBER_RADIUS; z++) {
                set(level, x, chamberFloor, z, floor);
                set(level, x, chamberCeiling, z, wall);
                boolean edge = x == cx - CHAMBER_RADIUS || x == cx + CHAMBER_RADIUS
                        || z == cz - CHAMBER_RADIUS || z == cz + CHAMBER_RADIUS;
                for (int y = chamberFloor + 1; y <= chamberTop; y++) {
                    set(level, x, y, z, edge ? wall : air);
                }
            }
        }

        // 3. Ladder shaft from the hut down into the chamber.
        int shaftZ = cz + 3;
        for (int y = surface - 1; y >= surface - 7; y--) {
            set(level, cx, y, shaftZ, air);
        }
        for (int y = surface - 1; y >= surface - 7; y--) {
            set(level, cx, y, shaftZ, Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.SOUTH));
        }
        // Hazard rim around the hatch.
        set(level, cx - 1, surface - 1, shaftZ, hazard);
        set(level, cx + 1, surface - 1, shaftZ, hazard);
        set(level, cx, surface - 1, shaftZ - 1, hazard);
        set(level, cx, surface - 1, shaftZ + 1, hazard);

        // 4. The surface hut.
        for (int y = surface; y <= surface + 3; y++) {
            for (int x = cx - 4; x <= cx + 4; x++) {
                for (int z = cz - 4; z <= cz + 4; z++) {
                    boolean edge = x == cx - 4 || x == cx + 4 || z == cz - 4 || z == cz + 4;
                    if (edge) {
                        set(level, x, y, z, wall);
                    }
                }
            }
        }
        for (int x = cx - 4; x <= cx + 4; x++) {
            for (int z = cz - 4; z <= cz + 4; z++) {
                set(level, x, surface + 4, z, wall);
            }
        }
        // South entrance.
        set(level, cx, surface, cz + 4, air);
        set(level, cx, surface + 1, cz + 4, air);
        set(level, cx - 1, surface + 2, cz + 4, hazard);
        set(level, cx + 1, surface + 2, cz + 4, hazard);
        for (int x = cx - 1; x <= cx + 1; x++) {
            set(level, x, surface - 1, cz + 5, hazard);
        }
        // Interior lamp + terminal.
        set(level, cx - 3, surface + 3, cz - 3, lamp);
        set(level, cx + 3, surface + 3, cz + 3, lamp);
        set(level, cx, surface, cz - 3, ModBlocks.FOUNDATION_TERMINAL.get().defaultBlockState());

        // 5. Containment cage, hazard ring and the pod.
        for (int x = cx - 2; x <= cx + 2; x++) {
            for (int z = cz - 2; z <= cz + 2; z++) {
                boolean ring = x == cx - 2 || x == cx + 2 || z == cz - 2 || z == cz + 2;
                if (ring) {
                    set(level, x, chamberFloor + 1, z, glass);
                    set(level, x, chamberFloor + 2, z, glass);
                }
            }
        }
        for (int x = cx - 3; x <= cx + 3; x++) {
            for (int z = cz - 3; z <= cz + 3; z++) {
                boolean ring = x == cx - 3 || x == cx + 3 || z == cz - 3 || z == cz + 3;
                if (ring) {
                    set(level, x, chamberFloor, z, hazard);
                }
            }
        }
        set(level, cx, chamberFloor + 1, cz, ModBlocks.CONTAINMENT_POD.get().defaultBlockState());

        // 6. Chamber lighting and two supply chests.
        set(level, cx - 4, chamberCeiling, cz - 4, lamp);
        set(level, cx + 4, chamberCeiling, cz - 4, lamp);
        set(level, cx - 4, chamberCeiling, cz + 4, lamp);
        set(level, cx + 4, chamberCeiling, cz + 4, lamp);
        placeChest(level, random, cx - 4, chamberFloor + 1, cz + 4, chest);
        placeChest(level, random, cx + 4, chamberFloor + 1, cz + 4, chest);
    }

    private void placeChest(WorldGenLevel level, RandomSource random, int x, int y, int z,
                            BlockState chest) {
        set(level, x, y, z, chest);
        RandomizableContainerBlockEntity.setLootTable(level, random, new BlockPos(x, y, z), LOOT);
    }

    private void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        if (y < level.getMinBuildHeight() + 1 || y > level.getMaxBuildHeight() - 2) {
            return;
        }
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }
}
