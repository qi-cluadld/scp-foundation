/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.entity;

import com.scpfoundation.ScpFoundation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ScpFoundation.MOD_ID);

    public static final RegistryObject<EntityType<FoundationGuard>> FOUNDATION_GUARD =
            register("foundation_guard", FoundationGuard::new, MobCategory.MISC, 0.6F, 1.95F);

    public static final RegistryObject<EntityType<MtfOperative>> MTF_OPERATIVE =
            register("mtf_operative", MtfOperative::new, MobCategory.MISC, 0.6F, 1.95F);

    public static final RegistryObject<EntityType<Scp173>> SCP_173 =
            register("scp_173", Scp173::new, MobCategory.MONSTER, 0.6F, 1.99F);

    private static <T extends Mob> RegistryObject<EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, MobCategory category,
            float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category)
                .sized(width, height)
                .clientTrackingRange(12)
                .build(ScpFoundation.MOD_ID + ":" + name));
    }

    /** True for every entity this mod registers, used by scanners and commands. */
    public static boolean isScp(EntityType<?> type) {
        return type == FOUNDATION_GUARD.get() || type == MTF_OPERATIVE.get() || type == SCP_173.get();
    }

    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(FOUNDATION_GUARD.get(), FoundationGuard.createAttributes().build());
        event.put(MTF_OPERATIVE.get(), MtfOperative.createAttributes().build());
        event.put(SCP_173.get(), Scp173.createAttributes().build());
    }

    private ModEntities() {
    }
}
