package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SeraphSentinelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class SeraphSentinelRenderer extends MobRenderer<SeraphSentinelEntity, SeraphSentinelModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/seraph_sentinel.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/seraph_sentinel_glow.png"));
    private static final float SCALE = 1.15F;

    public SeraphSentinelRenderer(EntityRendererProvider.Context context) {
        super(context, new SeraphSentinelModel(context.bakeLayer(SeraphSentinelModel.LAYER)), 0.6F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(SeraphSentinelEntity entity, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(SeraphSentinelEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<SeraphSentinelEntity, SeraphSentinelModel> {
        Glow(RenderLayerParent<SeraphSentinelEntity, SeraphSentinelModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
