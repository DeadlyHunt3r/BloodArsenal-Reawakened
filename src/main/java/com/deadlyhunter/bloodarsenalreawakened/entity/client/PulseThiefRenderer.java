package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;

public class PulseThiefRenderer extends VexRenderer {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/pulse_thief.png");

    public PulseThiefRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(Vex entity, PoseStack pose, float partialTick) {
        pose.scale(1.3F, 1.3F, 1.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(Vex entity) {
        return TEXTURE;
    }
}
