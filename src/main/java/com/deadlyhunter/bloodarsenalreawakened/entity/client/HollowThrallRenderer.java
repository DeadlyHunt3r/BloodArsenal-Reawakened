package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class HollowThrallRenderer extends MobRenderer<HollowThrallEntity, HollowThrallModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/hollow_thrall.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/hollow_thrall_glow.png"));

    public HollowThrallRenderer(EntityRendererProvider.Context context) {
        super(context, new HollowThrallModel(context.bakeLayer(HollowThrallModel.LAYER)), 0.5F);
        this.addLayer(new Glow(this));
    }

    @Override
    public ResourceLocation getTextureLocation(HollowThrallEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<HollowThrallEntity, HollowThrallModel> {
        Glow(RenderLayerParent<HollowThrallEntity, HollowThrallModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
