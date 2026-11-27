package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.GildedStatueEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class GildedStatueRenderer extends MobRenderer<GildedStatueEntity, GildedStatueModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/gilded_statue.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/gilded_statue_glow.png"));
    private static final float SCALE = 1.1F;

    public GildedStatueRenderer(EntityRendererProvider.Context context) {
        super(context, new GildedStatueModel(context.bakeLayer(GildedStatueModel.LAYER)), 0.55F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(GildedStatueEntity entity, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(GildedStatueEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<GildedStatueEntity, GildedStatueModel> {
        Glow(RenderLayerParent<GildedStatueEntity, GildedStatueModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
