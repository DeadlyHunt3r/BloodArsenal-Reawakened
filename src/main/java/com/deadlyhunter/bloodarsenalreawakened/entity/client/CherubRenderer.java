package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.CherubEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

public class CherubRenderer extends MobRenderer<CherubEntity, CherubModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/cherub.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/cherub_glow.png"));

    public CherubRenderer(EntityRendererProvider.Context context) {
        super(context, new CherubModel(context.bakeLayer(CherubModel.LAYER)), 0.3F);
        this.addLayer(new Glow(this));
    }

    @Override
    public void render(CherubEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        Monster ally = entity.tetherTarget();
        if (ally == null) return;
        Vec3 origin = entity.getPosition(partial);
        Vec3 from = entity.tetherOrigin(partial).subtract(origin);
        Vec3 to = CherubEntity.tetherEnd(ally, partial).subtract(origin);
        float pulse = 0.7F + 0.3F * Mth.sin((entity.tickCount + partial) * 0.6F);
        var consumer = GlowShapes.buffer(buffer);
        GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.22F, 1.0F, 0.85F, 0.4F, 0.35F * pulse, 0.25F * pulse);
        GlowShapes.beam(consumer, pose.last().pose(), from, to, 0.07F, 1.0F, 0.98F, 0.85F, 0.9F * pulse, 0.7F * pulse);
    }

    @Override
    protected int getBlockLightLevel(CherubEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(CherubEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<CherubEntity, CherubModel> {
        Glow(RenderLayerParent<CherubEntity, CherubModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
