package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BoneWraithEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class BoneWraithRenderer extends MobRenderer<BoneWraithEntity, BoneWraithModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/bone_wraith.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/bone_wraith_glow.png"));

    public BoneWraithRenderer(EntityRendererProvider.Context context) {
        super(context, new BoneWraithModel(context.bakeLayer(BoneWraithModel.LAYER)), 0.4F);
        this.addLayer(new Glow(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BoneWraithEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<BoneWraithEntity, BoneWraithModel> {
        Glow(RenderLayerParent<BoneWraithEntity, BoneWraithModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
