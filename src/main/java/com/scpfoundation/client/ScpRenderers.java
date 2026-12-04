/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.client;

import com.scpfoundation.ScpFoundation;
import com.scpfoundation.common.entity.FoundationGuard;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.entity.MtfOperative;
import com.scpfoundation.common.entity.Scp173;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * All three entities are humanoids, so the vanilla player mesh does the work and only the texture
 * and the salute pose differ.
 */
@OnlyIn(Dist.CLIENT)
public final class ScpRenderers {
    private static final ResourceLocation GUARD_TEXTURE = texture("foundation_guard.png");
    private static final ResourceLocation MTF_TEXTURE = texture("mtf_operative.png");
    private static final ResourceLocation STATUE_TEXTURE = texture("scp_173.png");

    private ScpRenderers() {
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation(ScpFoundation.MOD_ID, "textures/entity/" + path);
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FOUNDATION_GUARD.get(), GuardRenderer::new);
        event.registerEntityRenderer(ModEntities.MTF_OPERATIVE.get(), MtfRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_173.get(), StatueRenderer::new);
    }

    private static final class GuardRenderer
            extends HumanoidMobRenderer<FoundationGuard, SalutingPlayerModel<FoundationGuard>> {
        GuardRenderer(EntityRendererProvider.Context context) {
            super(context, new SalutingPlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(FoundationGuard entity) {
            return GUARD_TEXTURE;
        }
    }

    private static final class MtfRenderer
            extends HumanoidMobRenderer<MtfOperative, SalutingPlayerModel<MtfOperative>> {
        MtfRenderer(EntityRendererProvider.Context context) {
            super(context, new SalutingPlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(MtfOperative entity) {
            return MTF_TEXTURE;
        }
    }

    private static final class StatueRenderer
            extends HumanoidMobRenderer<Scp173, PlayerModel<Scp173>> {
        StatueRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(Scp173 entity) {
            return STATUE_TEXTURE;
        }
    }
}
