package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.VeinStalkerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class VeinStalkerRenderer extends MobRenderer<VeinStalkerEntity, VeinStalkerModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/vein_stalker.png");
    private static final RenderType GLOW = RenderType.eyes(BARMain.id("textures/entity/vein_stalker_glow.png"));
    private static final float SCALE = 1.15F;

    public VeinStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new VeinStalkerModel(context.bakeLayer(VeinStalkerModel.LAYER)), 0.8F);
        this.addLayer(new Glow(this));
    }

    @Override
    protected void scale(VeinStalkerEntity entity, PoseStack pose, float partial) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected float getFlipDegrees(VeinStalkerEntity entity) {
        return 180.0F;
    }

    @Override
    public void render(VeinStalkerEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partial, pose, buffer, light);
        int state = entity.state();
        if (state != VeinStalkerEntity.FLIGHT && state != VeinStalkerEntity.TETHER && state != VeinStalkerEntity.RETRACT) return;
        Vec3 origin = entity.getPosition(partial);
        Vec3 from = entity.mouth(partial);
        Vec3 end;
        float t = entity.timer() + partial;
        if (state == VeinStalkerEntity.TETHER) {
            Entity bound = entity.bound();
            if (bound == null) return;
            end = bound.getPosition(partial).add(0.0D, bound.getBbHeight() * 0.5D, 0.0D);
        } else if (state == VeinStalkerEntity.FLIGHT) {
            end = from.lerp(entity.aim(), Math.min(1.0F, t / VeinStalkerEntity.FLIGHT_TICKS));
        } else {
            end = entity.aim().lerp(from, Math.min(1.0F, t / VeinStalkerEntity.RETRACT_TICKS));
        }
        float throb = 0.8F + 0.2F * Mth.sin((entity.tickCount + partial) * 0.9F);
        var consumer = GlowShapes.buffer(buffer);
        GlowShapes.beam(consumer, pose.last().pose(), from.subtract(origin), end.subtract(origin), 0.16F, 0.55F, 0.02F, 0.05F, 0.9F, 0.8F);
        GlowShapes.beam(consumer, pose.last().pose(), from.subtract(origin), end.subtract(origin), 0.06F, 1.0F, 0.2F, 0.2F, 0.8F * throb, 0.6F * throb);
    }

    @Override
    public ResourceLocation getTextureLocation(VeinStalkerEntity entity) {
        return TEXTURE;
    }

    private static class Glow extends EyesLayer<VeinStalkerEntity, VeinStalkerModel> {
        Glow(RenderLayerParent<VeinStalkerEntity, VeinStalkerModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
