package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.ConvergenceRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ConvergenceRitualRenderer extends EntityRenderer<ConvergenceRitualEntity> {
    private static final ResourceLocation METAL = BARMain.id("textures/entity/rite_metal.png");
    private static final float[] GOLD = {1.0F, 0.86F, 0.45F};
    private static final float[] BLOOD = {0.8F, 0.05F, 0.07F};
    private static final float[] VIOLET = {0.72F, 0.32F, 1.0F};
    private static final float MAX_ANGLE = 25.0F;
    private static final int SEGMENTS = 24;

    private final ConvergenceScaleModel model;

    public ConvergenceRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ConvergenceScaleModel(context.bakeLayer(ConvergenceScaleModel.LAYER));
    }

    @Override
    public boolean shouldRender(ConvergenceRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(ConvergenceRitualEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.ticksElapsed() + partialTicks;
        int stage = entity.stage();
        float rise = Mth.clamp(time / ConvergenceRitualEntity.RISE_TICKS, 0.0F, 1.0F);
        float tilt = entity.tilt();
        float finale = stage == ConvergenceRitualEntity.STAGE_FINALE
                ? Mth.clamp((time - entity.stageAt()) / ConvergenceRitualEntity.FINALE_TICKS, 0.0F, 1.0F) : 0.0F;
        boolean balanced = Math.abs(tilt) < ConvergenceRitualEntity.BALANCED;

        renderGround(entity, time, rise, tilt, balanced, finale, pose, buffer);
        renderPillars(entity, partialTicks, rise, finale, pose, buffer);

        pose.pushPose();
        pose.translate(0.0D, (rise - 1.0F) * 3.0F, 0.0D);
        VertexConsumer metal = buffer.getBuffer(RenderType.entityTranslucent(METAL));
        pose.pushPose();
        model.renderPole(pose, metal, light, OverlayTexture.NO_OVERLAY, 0.32F, 0.28F, 0.36F, 1.0F);
        pose.popPose();

        float angle = -tilt * MAX_ANGLE;
        float rad = angle * Mth.DEG_TO_RAD;
        pose.pushPose();
        pose.translate(0.0D, ConvergenceScaleModel.PIVOT, 0.0D);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        model.renderBeam(pose, metal, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.78F, 0.7F, 0.55F, 1.0F);
        pose.popPose();

        float danger = balanced ? 0.0F : (Math.abs(tilt) - ConvergenceRitualEntity.BALANCED) / (1.0F - ConvergenceRitualEntity.BALANCED);
        float flash = danger > 0.6F ? 0.5F + 0.5F * Mth.sin(time * 0.8F) : 0.0F;
        renderPan(entity, time, partialTicks, 1, rad, flash * (tilt > 0 ? 1 : 0), finale, pose, buffer, metal);
        renderPan(entity, time, partialTicks, -1, rad, flash * (tilt < 0 ? 1 : 0), finale, pose, buffer, metal);

        renderReagent(entity, time, tilt, finale, pose, buffer);
        pose.popPose();
        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    private void renderGround(ConvergenceRitualEntity entity, float time, float rise, float tilt, boolean balanced, float finale,
                              PoseStack pose, MultiBufferSource buffer) {
        float t = Mth.clamp(tilt, -1.0F, 1.0F);
        float r = t >= 0 ? Mth.lerp(t, VIOLET[0], GOLD[0]) : Mth.lerp(-t, VIOLET[0], BLOOD[0]);
        float g = t >= 0 ? Mth.lerp(t, VIOLET[1], GOLD[1]) : Mth.lerp(-t, VIOLET[1], BLOOD[1]);
        float b = t >= 0 ? Mth.lerp(t, VIOLET[2], GOLD[2]) : Mth.lerp(-t, VIOLET[2], BLOOD[2]);
        pose.pushPose();
        pose.translate(0.0D, 0.02D, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * (balanced ? 1.2F : 0.4F)));
        RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, 4.5F * rise, r, g, b, 0.85F);
        pose.popPose();
        if (balanced) {
            pose.translate(0.0D, 0.01D, 0.0D);
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 2.0F + 0.1F * Mth.sin(time * 0.3F), VIOLET[0], VIOLET[1], VIOLET[2], 0.9F);
        }
        int lit = finale > 0.0F ? SEGMENTS : Math.round(entity.progress() * SEGMENTS);
        for (int i = 0; i < SEGMENTS; i++) {
            double a = Math.PI * 2.0D * i / SEGMENTS - Math.PI / 2.0D;
            pose.pushPose();
            pose.translate(Math.cos(a) * 5.3D, 0.02D, Math.sin(a) * 5.3D);
            boolean on = i < lit;
            RiteQuads.flat(pose, buffer, RiteQuads.RING, on ? 0.32F : 0.24F, on ? VIOLET[0] : 0.3F, on ? VIOLET[1] : 0.25F,
                    on ? VIOLET[2] : 0.35F, on ? 1.0F : 0.5F * rise);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void renderPillars(ConvergenceRitualEntity entity, float partialTicks, float rise, float finale,
                                      PoseStack pose, MultiBufferSource buffer) {
        float merge = Mth.clamp((finale - 0.3F) / 0.4F, 0.0F, 1.0F);
        int height = (int) (6 + 50 * rise);
        if (merge < 1.0F) {
            double offset = ConvergenceRitualEntity.PILLAR_OFFSET * (1.0F - merge);
            pose.pushPose();
            pose.translate(offset, 0.0D, 0.0D);
            LightBeam.render(entity, partialTicks, pose, buffer, height, 0.25F, GOLD);
            pose.popPose();
            pose.pushPose();
            pose.translate(-offset, 0.0D, 0.0D);
            LightBeam.render(entity, partialTicks, pose, buffer, height, 0.25F, BLOOD);
            pose.popPose();
        }
        if (merge > 0.0F) {
            LightBeam.render(entity, partialTicks, pose, buffer, 64, 0.2F + 0.3F * merge, VIOLET);
        }
    }

    private void renderPan(ConvergenceRitualEntity entity, float time, float partialTicks, int side, float rad, float flash,
                           float finale, PoseStack pose, MultiBufferSource buffer, VertexConsumer metal) {
        double endX = side * ConvergenceScaleModel.ARM * Math.cos(rad);
        double endY = ConvergenceScaleModel.PIVOT + side * ConvergenceScaleModel.ARM * Math.sin(rad);
        Vec3 end = new Vec3(endX, endY, 0.0D);
        Vec3 pan = end.add(0.0D, -1.4D, 0.0D);

        VertexConsumer chains = RiteChains.buffer(buffer);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4.0D + i * Math.PI / 2.0D;
            Vec3 corner = pan.add(Math.cos(a) * 0.55D, 0.12D, Math.sin(a) * 0.55D);
            RiteChains.chain(chains, pose.last(), end, corner, 0.0F, 0.0F, time, i, 0.75F, 0.7F, 0.6F, 1.0F);
        }

        float[] tint = side > 0 ? GOLD : BLOOD;
        float base = 0.55F + 0.45F * flash;
        pose.pushPose();
        pose.translate(pan.x, pan.y, pan.z);
        pose.pushPose();
        model.renderPan(pose, metal, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                tint[0] * base + (1 - base) * 0.3F, tint[1] * base + (1 - base) * 0.3F, tint[2] * base + (1 - base) * 0.3F, 1.0F);
        pose.popPose();

        float empty = Mth.clamp((finale - 0.25F) / 0.4F, 0.0F, 1.0F);
        if (empty < 1.0F) {
            Item first = side > 0 ? ModItems.ESSENCE_OF_PURITY.get() : ModItems.ESSENCE_OF_TORMENT.get();
            Item second = side > 0 ? ModItems.SHATTERED_HALO.get() : ModItems.DEVIL_HEART.get();
            float s = 0.7F * (1.0F - empty);
            item(entity, first, -0.22D, time * 2.0F, s, pose, buffer);
            item(entity, second, 0.22D, -time * 1.5F, s, pose, buffer);
        }
        pose.popPose();
    }

    private static void item(ConvergenceRitualEntity entity, Item item, double dz, float spin, float scale,
                             PoseStack pose, MultiBufferSource buffer) {
        pose.pushPose();
        pose.translate(0.0D, 0.35D, dz);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(item), ItemDisplayContext.GROUND,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        pose.popPose();
    }

    private static void renderReagent(ConvergenceRitualEntity entity, float time, float tilt, float finale,
                                      PoseStack pose, MultiBufferSource buffer) {
        boolean awakened = finale > 0.66F;
        float t = Mth.clamp(tilt, -1.0F, 1.0F);
        float[] side = t >= 0 ? GOLD : BLOOD;
        float k = Math.abs(t);
        float r = awakened ? VIOLET[0] : Mth.lerp(k, VIOLET[0], side[0]);
        float g = awakened ? VIOLET[1] : Mth.lerp(k, VIOLET[1], side[1]);
        float b = awakened ? VIOLET[2] : Mth.lerp(k, VIOLET[2], side[2]);
        double y = ConvergenceScaleModel.PIVOT + 0.95D + Mth.sin(time * 0.1F) * 0.08F + finale * 0.6D;
        pose.pushPose();
        pose.translate(0.0D, y, 0.0D);
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, 0.55F + finale * 0.6F, r, g, b, 0.55F);
        pose.popPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * 4.0F));
        float s = 1.1F + finale * 0.5F;
        pose.scale(s, s, s);
        ItemStack stack = new ItemStack(awakened ? ModItems.REAGENT_DIVINITY.get() : ModItems.REAGENT_DIVINITY_UNAWAKENED.get());
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(ConvergenceRitualEntity entity) {
        return METAL;
    }
}
