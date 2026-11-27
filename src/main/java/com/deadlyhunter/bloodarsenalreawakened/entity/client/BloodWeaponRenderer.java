package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BloodWeaponRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation EXECUTIONER = BARMain.id("textures/entity/executioner.png");
    private static final ResourceLocation EXECUTIONER_GLOW = BARMain.id("textures/entity/executioner_glow.png");
    private static final ResourceLocation SCYTHE = BARMain.id("textures/entity/scythe.png");
    private static final ResourceLocation SCYTHE_GLOW = BARMain.id("textures/entity/scythe_glow.png");

    private static BloodWeaponRenderer instance;

    private ExecutionerModel executioner;
    private ScytheModel scythe;

    public BloodWeaponRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static BloodWeaponRenderer get() {
        if (instance == null) instance = new BloodWeaponRenderer();
        return instance;
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        executioner = null;
        scythe = null;
    }

    private void bake() {
        if (executioner == null) executioner = new ExecutionerModel(Minecraft.getInstance().getEntityModels().bakeLayer(ExecutionerModel.LAYER));
        if (scythe == null) scythe = new ScytheModel(Minecraft.getInstance().getEntityModels().bakeLayer(ScytheModel.LAYER));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        bake();
        boolean isScythe = stack.is(ModItems.SANGUINE_SCYTHE.get());
        ResourceLocation texture = isScythe ? SCYTHE : EXECUTIONER;
        ResourceLocation glow = isScythe ? SCYTHE_GLOW : EXECUTIONER_GLOW;
        pose.pushPose();
        pose.scale(1.0F, -1.0F, -1.0F);
        var consumer = ItemRenderer.getFoilBufferDirect(buffer, RenderType.entityCutoutNoCull(texture), false, stack.hasFoil());
        if (isScythe) scythe.render(pose, consumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        else executioner.render(pose, consumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        float pulse = 0.75F + 0.25F * (float) Math.sin((Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime()) * 0.15D);
        var eyes = buffer.getBuffer(RenderType.eyes(glow));
        if (isScythe) scythe.render(pose, eyes, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1.0F);
        else executioner.render(pose, eyes, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1.0F);
        pose.popPose();
    }
}
