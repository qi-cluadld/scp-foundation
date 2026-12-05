/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.world;

import com.scpfoundation.common.anomaly.Anomalies;
import com.scpfoundation.common.anomaly.AnomalyDossier;
import com.scpfoundation.common.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * The paperwork for one generated facility: which Site it is, which Sector, and which anomaly is
 * kept in the pod downstairs.
 *
 * <p>The Wiki splits facilities into concealed <b>Sites</b> (public knows the place, not the
 * purpose) and clandestine <b>Areas</b> (nobody knows). The small surface hut with a disguised
 * hatch is a Site, so the designations here are Site numbers only. Everything is derived from the
 * chunk coordinate, so the terminal, the pod and {@code /scp site} all agree without saving state.
 */
public final class SiteDossier {
    private static final String[] DESIGNATIONS = {"Site-19", "Site-17", "Site-15", "Site-11", "Site-64"};
    private static final String[] TYPES = {"CONTAINMENT", "HUMANOID", "RESEARCH", "PROTECTED", "STORAGE"};

    private final String designation;
    private final String type;
    private final int sector;
    private final int containedIndex;

    private SiteDossier(String designation, String type, int sector, int containedIndex) {
        this.designation = designation;
        this.type = type;
        this.sector = sector;
        this.containedIndex = containedIndex;
    }

    /** Deterministic per chunk, so every caller reads the same file. */
    public static SiteDossier of(BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        RandomSource random = RandomSource.create(chunkX * 341873128712L
                + chunkZ * 132897987541L + 0x5C9E4D31L);
        int designation = random.nextInt(DESIGNATIONS.length);
        int sector = 1 + random.nextInt(12);
        int contained = random.nextInt(Anomalies.containedCount());
        return new SiteDossier(DESIGNATIONS[designation], TYPES[designation], sector, contained);
    }

    public String designation() {
        return this.designation;
    }

    public String type() {
        return this.type;
    }

    public int sector() {
        return this.sector;
    }

    /** Zero-padded sector for the door plate, e.g. {@code 02}. */
    public String sectorLabel() {
        return String.format("%02d", this.sector);
    }

    public AnomalyDossier contained() {
        return Anomalies.contained(this.containedIndex);
    }

    public int accessLevel() {
        return this.contained().accessLevel();
    }

    /** Releases whatever is inside the pod. SCP-939 is a pack hunter, so it comes out in pairs. */
    public List<Entity> release(ServerLevel level, BlockPos pos) {
        List<Entity> released = new ArrayList<>();
        int count = this.containedIndex == Anomalies.containedCount() - 1 ? 2 : 1;
        for (int i = 0; i < count; i++) {
            Entity anomaly = this.create(level);
            if (anomaly == null) {
                continue;
            }
            double offsetX = (level.random.nextDouble() - 0.5D) * 2.0D;
            double offsetZ = (level.random.nextDouble() - 0.5D) * 2.0D;
            anomaly.moveTo(pos.getX() + 0.5D + offsetX, pos.getY(),
                    pos.getZ() + 0.5D + offsetZ, level.random.nextFloat() * 360.0F, 0.0F);
            if (anomaly instanceof Mob mob) {
                mob.setPersistenceRequired();
            }
            level.addFreshEntity(anomaly);
            released.add(anomaly);
        }
        return released;
    }

    private Entity create(ServerLevel level) {
        return switch (this.containedIndex) {
            case 1 -> ModEntities.SCP_096.get().create(level);
            case 2 -> ModEntities.SCP_049.get().create(level);
            case 3 -> ModEntities.SCP_939.get().create(level);
            default -> ModEntities.SCP_173.get().create(level);
        };
    }
}
