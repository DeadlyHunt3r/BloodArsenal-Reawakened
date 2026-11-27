package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeTrailEntity;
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

public class UnmadeTrailRenderer extends LivingEntityRenderer<UnmadeTrailEntity, PlayerModel<UnmadeTrailEntity>> {
    private final PlayerModel<UnmadeTrailEntity> wide;
    private final PlayerModel<UnmadeTrailEntity> slim;

    public UnmadeTrailRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.0F);
        this.wide = this.model;
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(UnmadeTrailEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        PlayerInfo info = info(entity);
        String modelName = info != null ? info.getModelName() : DefaultPlayerSkin.getSkinModelName(id(entity));
        this.model = "slim".equals(modelName) ? slim : wide;
        this.model.setAllVisible(true);
        float age = entity.tickCount + partial;
        float alpha = 0.45F + 0.15F * Mth.sin(age * 0.5F);
        float swing = age * 0.7F;
        pose.pushPose();
        this.setupRotations(entity, pose, age, Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot), partial);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        this.model.prepareMobModel(entity, swing, 1.0F, partial);
        this.model.setupAnim(entity, swing, 1.0F, age, 0.0F, 0.0F);
        this.model.renderToBuffer(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(entity))),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.7F, 0.3F, 1.0F, alpha);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(UnmadeTrailEntity entity) {
        PlayerInfo info = info(entity);
        return info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(id(entity));
    }

    @Override
    protected boolean shouldShowName(UnmadeTrailEntity entity) {
        return false;
    }

    private static UUID id(UnmadeTrailEntity entity) {
        return entity.owner().orElse(entity.getUUID());
    }

    @Nullable
    private static PlayerInfo info(UnmadeTrailEntity entity) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getPlayerInfo(id(entity));
    }
}
