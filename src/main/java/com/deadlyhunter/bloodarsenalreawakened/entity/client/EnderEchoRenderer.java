package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.EnderEchoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class EnderEchoRenderer extends LivingEntityRenderer<EnderEchoEntity, PlayerModel<EnderEchoEntity>> {
    private final PlayerModel<EnderEchoEntity> wide;
    private final PlayerModel<EnderEchoEntity> slim;

    public EnderEchoRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.0F);
        this.wide = this.model;
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(EnderEchoEntity entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light) {
        PlayerInfo info = info(entity);
        String modelName = info != null ? info.getModelName() : DefaultPlayerSkin.getSkinModelName(id(entity));
        this.model = "slim".equals(modelName) ? slim : wide;
        this.model.setAllVisible(true);
        float alpha = 0.35F + 0.1F * Mth.sin((entity.tickCount + partialTicks) * 0.3F);
        pose.pushPose();
        this.setupRotations(entity, pose, entity.tickCount + partialTicks, Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot), partialTicks);
        pose.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entity, pose, partialTicks);
        pose.translate(0.0F, -1.501F, 0.0F);
        this.model.prepareMobModel(entity, 0.0F, 0.0F, partialTicks);
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        this.model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(entity))),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.6F, 0.3F, 0.95F, alpha);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EnderEchoEntity entity) {
        PlayerInfo info = info(entity);
        return info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(id(entity));
    }

    @Override
    protected boolean shouldShowName(EnderEchoEntity entity) {
        return false;
    }

    private static UUID id(EnderEchoEntity entity) {
        return entity.owner().orElse(entity.getUUID());
    }

    @Nullable
    private static PlayerInfo info(EnderEchoEntity entity) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getPlayerInfo(id(entity));
    }
}
