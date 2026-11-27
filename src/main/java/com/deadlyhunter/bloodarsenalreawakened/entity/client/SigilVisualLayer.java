package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.client.SigilVisualState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

public class SigilVisualLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WINGS = BARMain.id("textures/entity/blood_wings.png");
    private static final ResourceLocation WINGS_GLOW = BARMain.id("textures/entity/blood_wings_glow.png");
    private static final ResourceLocation METAL = BARMain.id("textures/entity/rite_metal.png");

    private final ModelPart wings;
    private final Wing right;
    private final Wing left;
    private final Map<Integer, Float> dashes = new HashMap<>();
    private final ModelPart halo;

    public SigilVisualLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.wings = models.bakeLayer(SigilVisualModels.WINGS);
        this.right = new Wing(wings, "r", -1.0F);
        this.left = new Wing(wings, "l", 1.0F);
        this.halo = models.bakeLayer(SigilVisualModels.HALO);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        float wingsOpen = SigilVisualState.wings(player.getId(), partialTicks);
        if (wingsOpen > 0.0F) renderWings(pose, buffer, player, light, ageInTicks, wingsOpen);
        else dashes.remove(player.getId());
        float haloOn = SigilVisualState.halo(player.getId(), partialTicks);
        if (haloOn > 0.0F) renderHalo(pose, buffer, player, ageInTicks, haloOn);
    }

    private void renderWings(PoseStack pose, MultiBufferSource buffer, AbstractClientPlayer player, int light, float age, float open) {
        double dx = player.getX() - player.xo, dy = player.getY() - player.yo, dz = player.getZ() - player.zo;
        float horizontal = (float) Math.sqrt(dx * dx + dz * dz);
        Float dashAt = dashes.get(player.getId());
        if (horizontal > 1.5F && (dashAt == null || age - dashAt > 15.0F)) {
            dashAt = age;
            dashes.put(player.getId(), age);
        }

        boolean fast = player.isSprinting() || horizontal > 0.5F;
        float dive = Mth.clamp((float) (-dy - 0.25D) / 0.5F, 0.0F, 1.0F);
        float amp = (fast ? 28.0F : 14.0F) * (1.0F - dive * 0.85F);
        float phase = age * (fast ? 0.5F : 0.2F);
        float beat = Mth.sin(phase);
        float lag = Mth.sin(phase - 0.7F);

        float sweep = (fast ? -8.0F : 4.0F) + dive * 45.0F;
        float lift = -beat * amp + dive * 12.0F;
        float elbow = lag * amp * 0.45F - dive * 35.0F;
        float spread = 1.0F - 0.15F * Math.max(0.0F, beat) - dive * 0.35F;

        if (dashAt != null && age - dashAt < 10.0F) {
            float t = (age - dashAt) / 10.0F;
            float swell = Mth.sin(t * Mth.PI);
            float stroke = Mth.sin(t * Mth.TWO_PI);
            sweep -= 25.0F * swell;
            lift -= 40.0F * stroke;
            elbow += 20.0F * stroke;
            spread += 0.1F * swell;
        }

        float unfolded = open * open * (3.0F - 2.0F * open);
        float fold = 1.0F - unfolded;
        sweep += 70.0F * fold;
        lift += 30.0F * fold;
        elbow -= 115.0F * fold;
        spread *= 1.0F - 0.85F * fold;
        if (SigilVisualState.wingsOn(player.getId())) lift -= 15.0F * Mth.sin(unfolded * Mth.PI);
        else lift += 40.0F * Mth.sin(fold * Mth.PI);

        left.pose(sweep, lift, elbow, spread);
        right.pose(sweep, lift, elbow, spread);

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.scale(0.9F, 0.9F, 0.9F);
        wings.render(pose, buffer.getBuffer(RenderType.entityTranslucent(WINGS)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        float pulse = 0.7F + 0.3F * Mth.sin(age * 0.12F);
        wings.render(pose, buffer.getBuffer(RenderType.eyes(WINGS_GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1.0F);
        pose.popPose();
    }

    private void renderHalo(PoseStack pose, MultiBufferSource buffer, AbstractClientPlayer player, float age, float on) {
        float charge = SigilVisualState.charge(player.getId());
        float pulse = charge >= 0.9F ? 0.5F + 0.5F * Mth.sin(age * 0.8F) : 0.0F;
        float r = 1.0F;
        float g = Mth.lerp(charge, 0.88F, 0.55F) + pulse * 0.2F;
        float b = Mth.lerp(charge, 0.45F, 0.12F) + pulse * 0.3F;

        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        pose.translate(0.0D, -0.72D - 0.3D * (1.0F - on) + Mth.sin(age * 0.1F) * 0.025D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(age * 2.0F));
        float scale = on * (1.0F + charge * 0.15F);
        pose.scale(scale, scale, scale);
        halo.render(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(METAL)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, r, Math.min(1.0F, g), Math.min(1.0F, b), on);
        pose.scale(1.12F, 1.6F, 1.12F);
        halo.render(pose, buffer.getBuffer(RenderType.entityTranslucentEmissive(METAL)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 1.0F, 0.9F, 0.5F, 0.25F * on + pulse * 0.25F);
        pose.popPose();
    }

    private static final class Wing {
        private final float side;
        private final ModelPart root;
        private final ModelPart arm;
        private final ModelPart fore;
        private final ModelPart[] fingers = new ModelPart[4];
        private final ModelPart[] panels = new ModelPart[3];
        private final float rootY;
        private final float armZ;
        private final float foreZ;
        private final float[] fingerZ = new float[4];

        private Wing(ModelPart wings, String s, float side) {
            this.side = side;
            this.root = wings.getChild("wing_" + s);
            this.arm = root.getChild("wing_" + s + "_arm");
            this.fore = arm.getChild("wing_" + s + "_fore");
            ModelPart hand = fore.getChild("wing_" + s + "_hand");
            for (int i = 0; i < 4; i++) {
                fingers[i] = hand.getChild("wing_" + s + "_f" + (i + 1));
                fingerZ[i] = fingers[i].zRot;
            }
            for (int i = 0; i < 3; i++) panels[i] = fingers[i].getChild("wing_" + s + "_m" + (i + 1));
            this.rootY = root.yRot;
            this.armZ = arm.zRot;
            this.foreZ = fore.zRot;
        }

        private void pose(float sweep, float lift, float elbow, float spread) {
            root.yRot = rootY - sweep * side * Mth.DEG_TO_RAD;
            arm.zRot = armZ + lift * side * Mth.DEG_TO_RAD;
            fore.zRot = foreZ + elbow * side * Mth.DEG_TO_RAD;
            for (int i = 0; i < 4; i++) fingers[i].zRot = fingerZ[0] + (fingerZ[i] - fingerZ[0]) * spread;
            for (ModelPart panel : panels) panel.yScale = Math.max(0.01F, spread);
        }
    }
}
