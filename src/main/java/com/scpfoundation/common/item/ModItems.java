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
import com.scpfoundation.common.block.ModBlocks;
import com.scpfoundation.common.entity.ModEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ScpFoundation.MOD_ID);

    // --- blocks ------------------------------------------------------------
    public static final RegistryObject<Item> FOUNDATION_WALL = block("foundation_wall", ModBlocks.FOUNDATION_WALL);
    public static final RegistryObject<Item> FOUNDATION_FLOOR = block("foundation_floor", ModBlocks.FOUNDATION_FLOOR);
    public static final RegistryObject<Item> HAZARD_STRIPE = block("hazard_stripe", ModBlocks.HAZARD_STRIPE);
    public static final RegistryObject<Item> CONTAINMENT_GLASS = block("containment_glass", ModBlocks.CONTAINMENT_GLASS);
    public static final RegistryObject<Item> SITE_LAMP = block("site_lamp", ModBlocks.SITE_LAMP);
    public static final RegistryObject<Item> FOUNDATION_TERMINAL = block("foundation_terminal", ModBlocks.FOUNDATION_TERMINAL);
    public static final RegistryObject<Item> CONTAINMENT_POD = block("containment_pod", ModBlocks.CONTAINMENT_POD);

    // --- ID cards ----------------------------------------------------------
    public static final RegistryObject<Item> ID_CARD_L0 = card("id_card_l0", 0, Rarity.COMMON);
    public static final RegistryObject<Item> ID_CARD_L1 = card("id_card_l1", 1, Rarity.COMMON);
    public static final RegistryObject<Item> ID_CARD_L2 = card("id_card_l2", 2, Rarity.COMMON);
    public static final RegistryObject<Item> ID_CARD_L3 = card("id_card_l3", 3, Rarity.UNCOMMON);
    public static final RegistryObject<Item> ID_CARD_L4 = card("id_card_l4", 4, Rarity.RARE);
    public static final RegistryObject<Item> ID_CARD_L5 = card("id_card_l5", 5, Rarity.EPIC);
    public static final RegistryObject<Item> O5_CARD = card("o5_card", 6, Rarity.EPIC);
    public static final RegistryObject<Item> MTF_OPERATIVE_BADGE = card("mtf_operative_badge", 4, Rarity.RARE);
    public static final RegistryObject<Item> MTF_COMMANDER_BADGE = card("mtf_commander_badge", 5, Rarity.EPIC);

    // --- equipment ---------------------------------------------------------
    public static final RegistryObject<Item> ANOMALY_DETECTOR = ITEMS.register("anomaly_detector",
            () -> new AnomalyDetectorItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    // --- spawn eggs --------------------------------------------------------
    public static final RegistryObject<Item> FOUNDATION_GUARD_SPAWN_EGG = ITEMS.register("foundation_guard_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FOUNDATION_GUARD, 0xE8E8E8, 0x1B3A6B, new Item.Properties()));
    public static final RegistryObject<Item> MTF_OPERATIVE_SPAWN_EGG = ITEMS.register("mtf_operative_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MTF_OPERATIVE, 0x1A1A1A, 0xE07B00, new Item.Properties()));
    public static final RegistryObject<Item> SCP_173_SPAWN_EGG = ITEMS.register("scp_173_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SCP_173, 0x8A8A82, 0x5C3A1E, new Item.Properties()));
    public static final RegistryObject<Item> SCP_096_SPAWN_EGG = ITEMS.register("scp_096_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SCP_096, 0xE8E4DC, 0x555555, new Item.Properties()));
    public static final RegistryObject<Item> SCP_049_SPAWN_EGG = ITEMS.register("scp_049_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SCP_049, 0x1C1C1C, 0xD9CDB0, new Item.Properties()));
    public static final RegistryObject<Item> SCP_939_SPAWN_EGG = ITEMS.register("scp_939_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SCP_939, 0x7A2B2B, 0xC24B4B, new Item.Properties()));
    public static final RegistryObject<Item> CHAOS_INSURGENCY_SPAWN_EGG = ITEMS.register("chaos_insurgency_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CHAOS_INSURGENCY, 0x2B2B2B, 0x8B1A1A, new Item.Properties()));

    private static RegistryObject<Item> block(String name, RegistryObject<? extends Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> card(String name, int clearance, Rarity rarity) {
        return ITEMS.register(name, () -> new IdCardItem(clearance,
                new Item.Properties().stacksTo(1).rarity(rarity)));
    }

    private ModItems() {
    }
}
