package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.block.BloodObeliskBlock;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.deadlyhunter.bloodarsenalreawakened.world.DevilArena;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RisenDevilRenderer extends MobRenderer<RisenDevilEntity, RisenDevilModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/risen_devil.png");
    private static final ResourceLocation GLOW = BARMain.id("textures/entity/risen_devil_glow.png");
    private static final float[] BLOOD = {0.95F, 0.12F, 0.08F};

    public RisenDevilRenderer(EntityRendererProvider.Context context) {
        super(context, new RisenDevilModel(context.bakeLayer(RisenDevilModel.LAYER)), 1.1F);
        this.addLayer(new Glow(this));
    }

    @Override
    public boolean shouldRender(RisenDevilEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    protected void scale(RisenDevilEntity entity, PoseStack pose, float partial) {
        float s = RisenDevilModel.SCALE * (1.0F + 0.25F * entity.growth());
        pose.scale(s, s, s);
    }

    @Override
    protected void setupRotations(RisenDevilEntity entity, PoseStack pose, float bob, float yaw, float partial) {
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        if (entity.action() == RisenDevilEntity.DEATH) {
            float sink = Mth.clamp((entity.actionTime(partial) - 50.0F) / 50.0F, 0.0F, 1.0F);
            pose.translate(0.0D, -sink * 2.4D, 0.0D);
        }
    }

    @Nullable
    @Override
    protected RenderType getRenderType(RisenDevilEntity entity, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityCutoutNoCull(TEXTURE);
    }

    @Override
    public ResourceLocation getTextureLocation(RisenDevilEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(RisenDevilEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        float t = entity.actionTime(partial);
        float time = entity.tickCount + partial;
        float scale = 1.0F + 0.25F * entity.growth();
        int action = entity.action();
        Vec3 origin = entity.getPosition(partial);
        Vec3 chest = new Vec3(0.0D, 3.0D * scale, 0.0D);

        pose.pushPose();
        pose.translate(0.0D, 0.05D, 0.0D);
        if (action == RisenDevilEntity.SLAM) {
            float k = Mth.clamp(t / RisenDevilEntity.SLAM_WINDUP, 0.0F, 1.0F);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), 5.0F * k, 0.6F, 0.5F, 48, BLOOD[0], BLOOD[1], BLOOD[2], 0.4F + 0.5F * k);
        }
        if (action == RisenDevilEntity.NOVA) {
            float k = Mth.clamp(t / RisenDevilEntity.NOVA_WINDUP, 0.0F, 1.0F);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), (float) RisenDevilEntity.NOVA_RADIUS * (1.0F - k * 0.85F), 0.8F, 1.6F, 64,
                    BLOOD[0], BLOOD[1], BLOOD[2], 0.3F + 0.6F * k);
        }
        pose.popPose();
        if (action == RisenDevilEntity.NOVA) {
            float k = Mth.clamp(t / RisenDevilEntity.NOVA_WINDUP, 0.0F, 1.0F);
            pose.pushPose();
            pose.translate(chest.x, chest.y, chest.z);
            GlowShapes.rays(pose, GlowShapes.buffer(buffer), 6601L, 14, 1.0F + 3.5F * k, 0.6F, time, BLOOD[0], BLOOD[1] + 0.2F, BLOOD[2], 0.4F + 0.4F * k);
            pose.popPose();
        }
        if (action == RisenDevilEntity.TIDE) renderTide(entity, t, origin, pose, buffer);
        if (entity.shielded()) renderObelisks(entity, time, origin, chest, pose, buffer);
        renderTethers(entity, partial, time, origin, scale, pose, buffer);
    }

    private void renderTide(RisenDevilEntity entity, float t, Vec3 origin, PoseStack pose, MultiBufferSource buffer) {
        Vec3 center = entity.tideCenter().subtract(origin);
        float gap = entity.tideGap();
        pose.pushPose();
        pose.translate(center.x, center.y + 0.06D, center.z);
        if (t < RisenDevilEntity.TIDE_WINDUP) {
            float k = t / RisenDevilEntity.TIDE_WINDUP;
            GlowShapes.sector(GlowShapes.buffer(buffer), pose.last().pose(), DevilArena.RADIUS, gap, RisenDevilEntity.TIDE_GAP, 16,
                    1.0F, 0.8F, 0.3F, 0.25F + 0.35F * k);
            GlowShapes.ring(GlowShapes.buffer(buffer), pose.last().pose(), 2.0F, 0.6F, 0.8F * k, 32, BLOOD[0], BLOOD[1], BLOOD[2], 0.6F);
        } else {
            float radius = (float) entity.tideRadius(t);
            float fade = 1.0F - Mth.clamp((t - RisenDevilEntity.TIDE_WINDUP - RisenDevilEntity.TIDE_TRAVEL + 6.0F) / 6.0F, 0.0F, 1.0F);
            GlowShapes.arcWall(GlowShapes.buffer(buffer), pose.last().pose(), radius, 2.6F, gap + RisenDevilEntity.TIDE_GAP,
                    gap + 360.0F - RisenDevilEntity.TIDE_GAP, 96, BLOOD[0], BLOOD[1], BLOOD[2], 0.85F * fade);
            GlowShapes.arcWall(GlowShapes.buffer(buffer), pose.last().pose(), radius - 0.3F, 1.6F, gap + RisenDevilEntity.TIDE_GAP,
                    gap + 360.0F - RisenDevilEntity.TIDE_GAP, 96, 0.5F, 0.02F, 0.03F, 0.6F * fade);
        }
        pose.popPose();
    }

    private void renderObelisks(RisenDevilEntity entity, float time, Vec3 origin, Vec3 chest, PoseStack pose, MultiBufferSource buffer) {
        if (entity.altar().isEmpty()) return;
        BlockPos altar = entity.altar().get();
        float pulse = 0.7F + 0.3F * Mth.sin(time * 0.3F);
        for (BlockPos core : DevilArena.standingObelisks(entity.level(), altar)) {
            int hits = entity.level().getBlockState(core).getValue(BloodObeliskBlock.HITS);
            float flicker = hits == 0 ? 1.0F : Math.max(0.15F, 1.0F - hits * 0.22F + 0.25F * Mth.sin(time * (1.5F + hits)));
            pulse = (0.7F + 0.3F * Mth.sin(time * 0.3F)) * flicker;
            Vec3 from = Vec3.atCenterOf(core).subtract(origin);
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, chest, 0.9F, BLOOD[0], BLOOD[1], BLOOD[2], 0.5F * pulse, 0.7F * pulse);
            GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, chest, 0.3F, 1.0F, 0.45F, 0.3F, 0.9F * pulse, 0.9F * pulse);
        }
        pose.pushPose();
        pose.translate(chest.x, chest.y, chest.z);
        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(time * (1.5F + i) + i * 60.0F));
            pose.mulPose(Axis.XP.rotationDegrees(60.0F * i + time * 0.7F));
            RiteQuads.flat(pose, buffer, RiteQuads.RING, 3.4F, BLOOD[0], BLOOD[1] + 0.1F, BLOOD[2], 0.6F);
            pose.popPose();
        }
        pose.popPose();
    }

    private void renderTethers(RisenDevilEntity entity, float partial, float time, Vec3 origin, float scale, PoseStack pose, MultiBufferSource buffer) {
        for (int i = 0; i < 2; i++) {
            int id = entity.tether(i);
            if (id < 0) continue;
            Entity target = entity.level().getEntity(id);
            if (target == null) continue;
            Vec3 hand = new Vec3(0.0D, 2.8D * scale, 0.0D);
            Vec3 to = target.getPosition(partial).add(0.0D, target.getBbHeight() * 0.55D, 0.0D).subtract(origin);
            float strain = entity.strain(i) / 20.0F;
            RiteChains.chain(RiteChains.buffer(buffer), pose.last(), hand, to, 0.6F * (1.0F - strain), 0.05F + 0.35F * strain, time, i,
                    0.75F, 0.08F + 0.3F * strain, 0.08F, 1.0F);
        }
    }

    private static class Glow extends EyesLayer<RisenDevilEntity, RisenDevilModel> {
        private static final RenderType TYPE = RenderType.eyes(GLOW);

        Glow(RenderLayerParent<RisenDevilEntity, RisenDevilModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return TYPE;
        }
    }
}
