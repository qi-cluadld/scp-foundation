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
import net.minecraft.world.entity.monster.Zombie;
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

    public static final RegistryObject<EntityType<Scp096>> SCP_096 =
            register("scp_096", Scp096::new, MobCategory.MONSTER, 0.7F, 2.4F);

    public static final RegistryObject<EntityType<Scp049>> SCP_049 =
            register("scp_049", Scp049::new, MobCategory.MONSTER, 0.6F, 1.95F);

    public static final RegistryObject<EntityType<Scp049Two>> SCP_049_TWO =
            register("scp_049_two", Scp049Two::new, MobCategory.MONSTER, 0.6F, 1.95F);

    public static final RegistryObject<EntityType<Scp939>> SCP_939 =
            register("scp_939", Scp939::new, MobCategory.MONSTER, 0.8F, 2.2F);

    public static final RegistryObject<EntityType<ChaosInsurgency>> CHAOS_INSURGENCY =
            register("chaos_insurgency", ChaosInsurgency::new, MobCategory.MONSTER, 0.6F, 1.95F);

    private static <T extends Mob> RegistryObject<EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, MobCategory category,
            float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category)
                .sized(width, height)
                .clientTrackingRange(12)
                .build(ScpFoundation.MOD_ID + ":" + name));
    }

    /** True for the anomalies themselves, not for the humans that contain them. */
    public static boolean isScp(EntityType<?> type) {
        return type == SCP_173.get() || type == SCP_096.get() || type == SCP_049.get()
                || type == SCP_049_TWO.get() || type == SCP_939.get();
    }

    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(FOUNDATION_GUARD.get(), FoundationGuard.createAttributes().build());
        event.put(MTF_OPERATIVE.get(), MtfOperative.createAttributes().build());
        event.put(SCP_173.get(), Scp173.createAttributes().build());
        event.put(SCP_096.get(), Scp096.createAttributes().build());
        event.put(SCP_049.get(), Scp049.createAttributes().build());
        event.put(SCP_049_TWO.get(), Zombie.createAttributes().build());
        event.put(SCP_939.get(), Scp939.createAttributes().build());
        event.put(CHAOS_INSURGENCY.get(), ChaosInsurgency.createAttributes().build());
    }

    private ModEntities() {
    }
}
