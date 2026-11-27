package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.GuillotineEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class GuillotineRenderer extends EntityRenderer<GuillotineEntity> {
    private static final float SCALE = 4.5F;

    public GuillotineRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(GuillotineEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(GuillotineEntity entity, float yaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        float time = entity.ticksElapsed() + partialTicks;
        boolean hovering = time < GuillotineEntity.HOVER_TICKS;

        LivingEntity target = entity.target();
        if (hovering && target != null) {
            double entityY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double targetY = Mth.lerp(partialTicks, target.yo, target.getY());
            float f = time / GuillotineEntity.HOVER_TICKS;
            pose.pushPose();
            pose.translate(Mth.lerp(partialTicks, target.xo, target.getX()) - Mth.lerp(partialTicks, entity.xo, entity.getX()),
                    targetY - entityY + 0.05D,
                    Mth.lerp(partialTicks, target.zo, target.getZ()) - Mth.lerp(partialTicks, entity.zo, entity.getZ()));
            float radius = Mth.lerp(f, 1.8F, 0.7F) * Math.max(1.0F, target.getBbWidth());
            RiteQuads.flat(pose, buffer, RiteQuads.RING, radius, 1.0F, 0.1F, 0.1F, 0.4F + 0.6F * f);
            pose.mulPose(Axis.YP.rotationDegrees(time * 6.0F));
            RiteQuads.flat(pose, buffer, RiteQuads.CIRCLE, radius * 0.9F, 0.8F, 0.0F, 0.05F, 0.3F + 0.4F * f);
            pose.popPose();
        }

        pose.pushPose();
        if (hovering) {
            float shake = time / GuillotineEntity.HOVER_TICKS * 0.06F;
            pose.translate(Mth.sin(time * 3.1F) * shake, Mth.sin(time * 0.4F) * 0.1F, Mth.cos(time * 2.7F) * shake);
        }
        pose.translate(0.0D, SCALE * 0.35D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(hovering ? time * 4.0F : GuillotineEntity.HOVER_TICKS * 4.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(135.0F));
        pose.scale(SCALE, SCALE, SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(ModItems.BLOOD_BOUND_EXECUTIONER.get()),
                ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer,
                entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTicks, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GuillotineEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
