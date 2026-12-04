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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ScpFoundation.MOD_ID);

    public static final RegistryObject<BlockEntityType<ContainmentPodBlockEntity>> CONTAINMENT_POD =
            BLOCK_ENTITIES.register("containment_pod", () -> BlockEntityType.Builder
                    .of(ContainmentPodBlockEntity::new, ModBlocks.CONTAINMENT_POD.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
