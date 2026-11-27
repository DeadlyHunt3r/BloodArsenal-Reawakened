package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.SanguineWispEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class SanguineWispRenderer extends MobRenderer<SanguineWispEntity, SanguineWispModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/sanguine_wisp.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/sanguine_wisp_glow.png"));

    public SanguineWispRenderer(EntityRendererProvider.Context context) {
        super(context, new SanguineWispModel(context.bakeLayer(SanguineWispModel.LAYER)), 0.35F);
        this.addLayer(new Glow(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SanguineWispEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<SanguineWispEntity, SanguineWispModel> {
        Glow(RenderLayerParent<SanguineWispEntity, SanguineWispModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
