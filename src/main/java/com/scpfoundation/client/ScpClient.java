/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client-only wiring, reached through DistExecutor so a dedicated server never loads it. */
@OnlyIn(Dist.CLIENT)
public final class ScpClient {
    private ScpClient() {
    }

    public static void bind(IEventBus modBus) {
        modBus.addListener(ScpRenderers::register);
    }
}
