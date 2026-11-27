package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

public class ShotRenderer<T extends Entity> extends EntityRenderer<T> {
    private final ModelPart root;
    private final ResourceLocation texture;
    private final RenderType glow;
    private final BiConsumer<ModelPart, Float> animator;
    private final float scale;

    public ShotRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float scale, BiConsumer<ModelPart, Float> animator) {
        super(context);
        this.root = context.bakeLayer(layer);
        this.texture = BARMain.id("textures/entity/" + name + ".png");
        this.glow = RenderType.eyes(BARMain.id("textures/entity/" + name + "_glow.png"));
        this.scale = scale;
        this.animator = animator;
    }

    @Override
    public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        Vec3 v = entity.getDeltaMovement();
        if (v.lengthSqr() > 1.0E-6D) {
            float heading = (float) (Mth.atan2(v.x, v.z) * Mth.RAD_TO_DEG);
            float pitch = (float) (Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG);
            pose.mulPose(Axis.YP.rotationDegrees(heading + 180.0F));
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
        }
        pose.scale(scale, scale, scale);
        root.getAllParts().forEach(ModelPart::resetPose);
        animator.accept(root, entity.tickCount + partial);
        root.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        root.render(pose, buffer.getBuffer(glow), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
