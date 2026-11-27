package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperSealEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperShadeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SleeperShadeRenderer extends MobRenderer<SleeperShadeEntity, SleeperShadeModel> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/sleeper_shade.png");
    private static final RenderType EYES = RenderType.eyes(BARMain.id("textures/entity/sleeper_shade_eyes.png"));

    public SleeperShadeRenderer(EntityRendererProvider.Context context) {
        super(context, new SleeperShadeModel(context.bakeLayer(SleeperShadeModel.LAYER)), 0.4F);
        this.addLayer(new Eyes(this));
    }

    @Override
    public void render(SleeperShadeEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        this.getModel().setChannel(entity.channelAmount(partial));
        super.render(entity, yaw, partial, pose, buffer, light);
        if (!entity.channeling() || !(entity.level().getEntity(entity.mendingSeal()) instanceof SleeperSealEntity seal)) return;
        float body = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 from = new Vec3(-Mth.sin(body) * 1.0D, 1.05D, Mth.cos(body) * 1.0D);
        Vec3 to = seal.getPosition(partial).add(0.0D, 0.65D, 0.0D).subtract(entity.getPosition(partial));
        float flicker = 0.6F + 0.4F * Mth.sin((entity.tickCount + partial) * 0.8F);
        GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.5F, 0.1F, 0.7F, 0.75F, 0.5F * flicker, 0.3F * flicker);
        GlowShapes.beam(GlowShapes.buffer(buffer), pose.last().pose(), from, to, 0.18F, 0.4F, 1.0F, 1.0F, 0.9F * flicker, 0.7F * flicker);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(SleeperShadeEntity entity, boolean visible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(TEXTURE);
    }

    @Override
    public ResourceLocation getTextureLocation(SleeperShadeEntity entity) {
        return TEXTURE;
    }

    private static class Eyes extends EyesLayer<SleeperShadeEntity, SleeperShadeModel> {
        Eyes(RenderLayerParent<SleeperShadeEntity, SleeperShadeModel> parent) {
            super(parent);
        }

        @Override
        public RenderType renderType() {
            return EYES;
        }
    }
}
