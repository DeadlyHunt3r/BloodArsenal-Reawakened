package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeEntity;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class UnmadeRenderer extends LivingEntityRenderer<UnmadeEntity, PlayerModel<UnmadeEntity>> {
    private final PlayerModel<UnmadeEntity> wide;
    private final PlayerModel<UnmadeEntity> slim;

    public UnmadeRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.wide = this.model;
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new Glow(this));
        this.addLayer(new Aspect(this, context));
    }

    @Override
    public void render(UnmadeEntity entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light) {
        this.model = isSlim(entity) ? slim : wide;
        this.model.crouching = entity.fallen();
        super.render(entity, yaw, partialTicks, pose, buffer, LightTexture.FULL_BRIGHT);
        int c = entity.beam();
        if (c <= 0) return;
        Vec3 origin = entity.getPosition(partialTicks);
        Vec3 from = entity.beamOrigin(partialTicks).subtract(origin);
        Vec3 to = entity.aim().subtract(origin);
        var consumer = GlowShapes.buffer(buffer);
        if (c > UnmadeEntity.BEAM_CHARGE) {
            float k = 1.0F - (c - UnmadeEntity.BEAM_CHARGE + partialTicks) / UnmadeEntity.BEAM_FLASH;
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.45F * k, 1.0F, 0.85F, 0.4F, 0.6F * k, 0.4F * k);
            GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.18F * k, 1.0F, 1.0F, 0.95F, k, 0.8F * k);
            return;
        }
        float progress = Math.min(1.0F, (c + partialTicks) / UnmadeEntity.BEAM_CHARGE);
        boolean locked = c >= UnmadeEntity.BEAM_LOCK;
        float flicker = locked ? 0.75F + 0.25F * Mth.sin((entity.tickCount + partialTicks) * 2.5F) : 1.0F;
        GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.02F + 0.05F * progress, 1.0F, locked ? 1.0F : 0.8F, locked ? 0.85F : 0.35F,
                (0.25F + 0.6F * progress) * flicker, 0.15F + 0.4F * progress);
    }

    @Override
    public ResourceLocation getTextureLocation(UnmadeEntity entity) {
        UUID id = entity.owner().orElse(entity.getUUID());
        PlayerInfo info = info(id);
        return info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(id);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(UnmadeEntity entity, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(getTextureLocation(entity));
    }

    @Override
    protected boolean shouldShowName(UnmadeEntity entity) {
        return false;
    }

    private static boolean isSlim(UnmadeEntity entity) {
        UUID id = entity.owner().orElse(entity.getUUID());
        PlayerInfo info = info(id);
        String model = info != null ? info.getModelName() : DefaultPlayerSkin.getSkinModelName(id);
        return "slim".equals(model);
    }

    @Nullable
    private static PlayerInfo info(UUID id) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getPlayerInfo(id);
    }

    private static final class Aspect extends RenderLayer<UnmadeEntity, PlayerModel<UnmadeEntity>> {
        private static final ResourceLocation CRACKS = BARMain.id("textures/entity/unmade_cracks.png");
        private static final ResourceLocation HORNS = BARMain.id("textures/entity/unmade_horns.png");
        private static final ResourceLocation HORNS_GLOW = BARMain.id("textures/entity/unmade_horns_glow.png");
        private static final ResourceLocation BLOOD_WINGS = BARMain.id("textures/entity/blood_wings.png");
        private static final ResourceLocation BLOOD_WINGS_GLOW = BARMain.id("textures/entity/blood_wings_glow.png");
        private static final ResourceLocation LIGHT_WINGS = BARMain.id("textures/entity/light_wings.png");
        private static final ResourceLocation LIGHT_WINGS_GLOW = BARMain.id("textures/entity/light_wings_glow.png");
        private static final ResourceLocation HALO = BARMain.id("textures/entity/rite_metal.png");

        private final ModelPart horns;
        private final ModelPart wings;
        private final ModelPart halo;
        private final ModelPart[] wingArms;
        private final float[] wingBase;

        Aspect(UnmadeRenderer renderer, EntityRendererProvider.Context context) {
            super(renderer);
            this.horns = context.bakeLayer(UnmadeHornsModel.LAYER);
            this.wings = context.bakeLayer(SigilVisualModels.WINGS);
            this.halo = context.bakeLayer(SigilVisualModels.HALO);
            this.wingArms = new ModelPart[]{wings.getChild("wing_l").getChild("wing_l_arm"), wings.getChild("wing_r").getChild("wing_r_arm")};
            this.wingBase = new float[]{wingArms[0].zRot, wingArms[1].zRot};
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, UnmadeEntity entity, float limbSwing,
                           float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            float cracks = entity.cracks();
            if (cracks > 0.01F) {
                pose.pushPose();
                pose.scale(1.02F, 1.01F, 1.02F);
                getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(CRACKS)),
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, cracks);
                pose.popPose();
            }
            boolean blood = entity.bloodSide();
            boolean light2 = entity.lightSide();
            if (blood) {
                pose.pushPose();
                getParentModel().head.translateAndRotate(pose);
                horns.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(HORNS)), light, OverlayTexture.NO_OVERLAY);
                horns.render(pose, buffer.getBuffer(RenderType.eyes(HORNS_GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            if (light2) {
                pose.pushPose();
                getParentModel().head.translateAndRotate(pose);
                pose.translate(0.0D, -0.72D + Mth.sin(ageInTicks * 0.1F) * 0.025D, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(ageInTicks * 2.0F));
                halo.render(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(HALO)), LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, 1.0F, 0.88F, 0.45F, 1.0F);
                pose.popPose();
            }
            if (blood || light2 || entity.mimicWings()) {
                float beat = Mth.sin(ageInTicks * 0.3F) * 0.25F;
                wingArms[0].zRot = wingBase[0] - beat;
                wingArms[1].zRot = wingBase[1] + beat;
                pose.pushPose();
                getParentModel().body.translateAndRotate(pose);
                pose.scale(0.9F, 0.9F, 0.9F);
                ResourceLocation tex = light2 ? LIGHT_WINGS : BLOOD_WINGS;
                ResourceLocation glow = light2 ? LIGHT_WINGS_GLOW : BLOOD_WINGS_GLOW;
                wings.render(pose, buffer.getBuffer(RenderType.entityTranslucent(tex)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                wings.render(pose, buffer.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }

    private static final class Glow extends RenderLayer<UnmadeEntity, PlayerModel<UnmadeEntity>> {
        private final UnmadeRenderer renderer;

        Glow(UnmadeRenderer renderer) {
            super(renderer);
            this.renderer = renderer;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, UnmadeEntity entity, float limbSwing,
                           float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            float r, g, b;
            if (entity.bloodSide()) {
                r = 0.9F; g = 0.08F; b = 0.12F;
            } else if (entity.lightSide()) {
                r = 1.0F; g = 0.85F; b = 0.4F;
            } else {
                r = 0.7F; g = 0.3F; b = 0.95F;
            }
            if (entity.half() == UnmadeEntity.WHOLE && entity.phase() != UnmadeEntity.MIRROR) {
                float k = 0.5F + 0.5F * Mth.sin(ageInTicks * 0.1F);
                r = Mth.lerp(k * 0.5F, r, 0.7F);
                g = Mth.lerp(k * 0.5F, g, 0.3F);
                b = Mth.lerp(k * 0.5F, b, 0.95F);
            }
            float alpha = entity.fallen() ? 0.25F + 0.25F * Mth.sin(ageInTicks * 0.6F) : 0.35F;
            pose.pushPose();
            pose.scale(1.04F, 1.02F, 1.04F);
            pose.translate(0.0D, -0.01D, 0.0D);
            getParentModel().renderToBuffer(pose,
                    buffer.getBuffer(RenderType.entityTranslucentEmissive(renderer.getTextureLocation(entity))),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, alpha);
            pose.popPose();
        }
    }
}
