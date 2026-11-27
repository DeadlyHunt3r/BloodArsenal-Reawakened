package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BloodClotEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BloodClotRenderer extends MobRenderer<BloodClotEntity, BloodClotModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/blood_clot.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/blood_clot_glow.png"));

    public BloodClotRenderer(EntityRendererProvider.Context context) {
        super(context, new BloodClotModel(context.bakeLayer(BloodClotModel.LAYER)), 0.25F);
        this.addLayer(new Glow(this));
        this.addLayer(new Shell(this));
    }

    @Override
    public void render(BloodClotEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        this.shadowRadius = 0.25F * entity.getSize();
        this.getModel().showShell(false);
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    @Override
    protected void scale(BloodClotEntity entity, PoseStack pose, float partial) {
        pose.scale(0.999F, 0.999F, 0.999F);
        pose.translate(0.0F, 0.001F, 0.0F);
        float size = entity.getSize();
        float squish = Mth.lerp(partial, entity.oSquish, entity.squish) / (size * 0.5F + 1.0F);
        float k = 1.0F / (squish + 1.0F);
        pose.scale(k * size, 1.0F / k * size, k * size);
    }

    @Override
    public ResourceLocation getTextureLocation(BloodClotEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<BloodClotEntity, BloodClotModel> {
        Glow(RenderLayerParent<BloodClotEntity, BloodClotModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }

    private static class Shell extends RenderLayer<BloodClotEntity, BloodClotModel> {
        Shell(RenderLayerParent<BloodClotEntity, BloodClotModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, BloodClotEntity entity, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            if (entity.isInvisible()) return;
            BloodClotModel model = getParentModel();
            model.showShell(true);
            model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), light,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
            model.showShell(false);
        }
    }
}
