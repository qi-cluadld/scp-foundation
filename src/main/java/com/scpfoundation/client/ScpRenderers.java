/*
 * SCP Foundation - a Minecraft mod about containing anomalies.
 * Copyright (C) 2026 SCP Foundation contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 */

package com.scpfoundation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scpfoundation.ScpFoundation;
import com.scpfoundation.common.entity.ChaosInsurgency;
import com.scpfoundation.common.entity.FoundationGuard;
import com.scpfoundation.common.entity.ModEntities;
import com.scpfoundation.common.entity.MtfOperative;
import com.scpfoundation.common.entity.Scp049;
import com.scpfoundation.common.entity.Scp049Two;
import com.scpfoundation.common.entity.Scp096;
import com.scpfoundation.common.entity.Scp173;
import com.scpfoundation.common.entity.Scp939;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Every entity in the mod is a humanoid (SCP-173 is a statue, SCP-939 is a bipedal predator), so
 * the vanilla player mesh does the work and only the texture, the salute pose and the scale differ.
 */
@OnlyIn(Dist.CLIENT)
public final class ScpRenderers {
    private static final ResourceLocation GUARD_TEXTURE = texture("foundation_guard.png");
    private static final ResourceLocation MTF_TEXTURE = texture("mtf_operative.png");
    private static final ResourceLocation STATUE_TEXTURE = texture("scp_173.png");
    private static final ResourceLocation SHY_GUY_TEXTURE = texture("scp_096.png");
    private static final ResourceLocation PLAGUE_DOCTOR_TEXTURE = texture("scp_049.png");
    private static final ResourceLocation SPECIMEN_TEXTURE = texture("scp_049_two.png");
    private static final ResourceLocation MANY_VOICES_TEXTURE = texture("scp_939.png");
    private static final ResourceLocation INSURGENCY_TEXTURE = texture("chaos_insurgency.png");

    private ScpRenderers() {
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation(ScpFoundation.MOD_ID, "textures/entity/" + path);
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FOUNDATION_GUARD.get(), GuardRenderer::new);
        event.registerEntityRenderer(ModEntities.MTF_OPERATIVE.get(), MtfRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_173.get(), StatueRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_096.get(), ShyGuyRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_049.get(), PlagueDoctorRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_049_TWO.get(), SpecimenRenderer::new);
        event.registerEntityRenderer(ModEntities.SCP_939.get(), ManyVoicesRenderer::new);
        event.registerEntityRenderer(ModEntities.CHAOS_INSURGENCY.get(), InsurgencyRenderer::new);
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

    private static final class ShyGuyRenderer
            extends HumanoidMobRenderer<Scp096, PlayerModel<Scp096>> {
        ShyGuyRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(Scp096 entity) {
            return SHY_GUY_TEXTURE;
        }

        @Override
        protected void scale(Scp096 entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(1.3F, 1.32F, 1.3F);
        }
    }

    private static final class PlagueDoctorRenderer
            extends HumanoidMobRenderer<Scp049, PlayerModel<Scp049>> {
        PlagueDoctorRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(Scp049 entity) {
            return PLAGUE_DOCTOR_TEXTURE;
        }
    }

    private static final class SpecimenRenderer
            extends HumanoidMobRenderer<Scp049Two, PlayerModel<Scp049Two>> {
        SpecimenRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(Scp049Two entity) {
            return SPECIMEN_TEXTURE;
        }
    }

    private static final class ManyVoicesRenderer
            extends HumanoidMobRenderer<Scp939, PlayerModel<Scp939>> {
        ManyVoicesRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(Scp939 entity) {
            return MANY_VOICES_TEXTURE;
        }

        @Override
        protected void scale(Scp939 entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(1.15F, 1.18F, 1.15F);
        }
    }

    private static final class InsurgencyRenderer
            extends HumanoidMobRenderer<ChaosInsurgency, PlayerModel<ChaosInsurgency>> {
        InsurgencyRenderer(EntityRendererProvider.Context context) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(ChaosInsurgency entity) {
            return INSURGENCY_TEXTURE;
        }
    }
}
