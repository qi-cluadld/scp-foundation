/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.block;

import com.scpfoundation.ScpFoundation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/** Every block the Foundation builds with. */
public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ScpFoundation.MOD_ID);

    public static final RegistryObject<Block> FOUNDATION_WALL = register("foundation_wall",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.WHITE_CONCRETE).strength(4.0F, 12.0F)));

    public static final RegistryObject<Block> FOUNDATION_FLOOR = register("foundation_floor",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GRAY_CONCRETE).strength(4.0F, 12.0F)));

    public static final RegistryObject<Block> HAZARD_STRIPE = register("hazard_stripe",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.YELLOW_CONCRETE).strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> CONTAINMENT_GLASS = register("containment_glass",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GLASS).strength(1.5F, 6.0F)));

    public static final RegistryObject<Block> SITE_LAMP = register("site_lamp",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F)
                    .lightLevel(state -> 15)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> FOUNDATION_TERMINAL = register("foundation_terminal",
            () -> new FoundationTerminalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 9.0F)
                    .lightLevel(state -> 4)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> CONTAINMENT_POD = register("containment_pod",
            () -> new ContainmentPodBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 9.0F)
                    .lightLevel(state -> 3)
                    .sound(SoundType.METAL)));

    private static RegistryObject<Block> register(String name, Supplier<? extends Block> supplier) {
        return BLOCKS.register(name, supplier);
    }

    private ModBlocks() {
    }
}
