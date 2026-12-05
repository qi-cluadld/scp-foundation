/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.common.anomaly;

import com.scpfoundation.common.entity.Scp939;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Feeds player speech to nearby SCP-939 instances. The Wiki says the creature's mimicry is
 * indistinguishable from the original voice, so the fake line is posted as ordinary chat.
 */
public final class Mimicry {
    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        Scp939.onPlayerChat(event.getPlayer(), event.getRawText());
    }
}
