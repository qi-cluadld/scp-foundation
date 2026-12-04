/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.backrooms;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Backrooms link.
 *
 * <p>The Foundation treats the Backrooms as one more anomaly to catalogue, but this mod never
 * compiles against it: the Backrooms mod is an <em>optional</em> dependency. Everything below is
 * runtime detection:</p>
 *
 * <ol>
 *     <li>is the {@code thebackrooms} mod loaded at all ({@link ModList});</li>
 *     <li>does the dimension we are standing in belong to it (dimension namespace);</li>
 *     <li>are its blocks really registered (a second, independent proof that the jar is present).</li>
 * </ol>
 *
 * <p>Because of that, SCP Foundation runs fine on its own: every site, squad and card still
 * works, there is just nowhere for the squads to deploy <em>into</em>.</p>
 */
public final class BackroomsCompat {
    public static final String BACKROOMS_MOD_ID = "thebackrooms";
    private static final ResourceLocation KNOWN_BLOCK =
            new ResourceLocation(BACKROOMS_MOD_ID, "yellow_wallpaper");

    private static Boolean loaded;

    /** Detection #1: is the mod on the classpath at all? Cached on first read. */
    public static boolean isLoaded() {
        if (loaded == null) {
            loaded = ModList.get().isLoaded(BACKROOMS_MOD_ID);
        }
        return loaded;
    }

    /** Detection #2: the dimension namespace tells us which level we are in, without touching its code. */
    public static boolean isBackrooms(Level level) {
        return BACKROOMS_MOD_ID.equals(level.dimension().location().getNamespace());
    }

    /** The first Backrooms level the server has loaded, or {@code null} when the mod is absent. */
    public static ServerLevel findAnyLevel(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            if (isBackrooms(level)) {
                return level;
            }
        }
        return null;
    }

    public static int countLevels(MinecraftServer server) {
        int count = 0;
        for (ServerLevel level : server.getAllLevels()) {
            if (isBackrooms(level)) {
                count++;
            }
        }
        return count;
    }

    /** Detection #3: registry-level proof, for scanners that do not trust mod metadata alone. */
    public static boolean seesBackroomsBlocks() {
        return ForgeRegistries.BLOCKS.containsKey(KNOWN_BLOCK);
    }

    private BackroomsCompat() {
    }
}
