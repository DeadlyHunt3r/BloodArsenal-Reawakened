package com.deadlyhunter.bloodarsenalreawakened.entity.client;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperEntity;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class SleeperRenderer extends EntityRenderer<SleeperEntity> {
    private static final ResourceLocation TEXTURE = BARMain.id("textures/entity/sleeper.png");
    private static final ResourceLocation GLOW = BARMain.id("textures/entity/sleeper_glow.png");
    private static final float S = SleeperModel.SCALE;
    private static final int HALO_SEGMENTS = 16;
    private static final String[] FINGERS = {"finger_r0", "finger_r1", "finger_r2", "finger_r3", "finger_l0", "finger_l1", "finger_l2", "finger_l3"};

    private final SleeperModel model;
    private final ItemStack spark = new ItemStack(ModItems.REAGENT_DIVINITY_UNAWAKENED.get());

    public SleeperRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SleeperModel(context.bakeLayer(SleeperModel.LAYER));
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(SleeperEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(SleeperEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        float t = entity.ticks() + partial;
        int state = entity.state();
        float petrify = state == SleeperEntity.PETRIFIED ? 1.0F
                : state == SleeperEntity.PETRIFYING ? Mth.clamp((t - entity.stateAt()) / SleeperEntity.PETRIFY_TICKS, 0.0F, 1.0F) : 0.0F;

        model.reset();
        animate(entity, t, partial);

        float bodyYaw = entity.getYRot();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        pose.scale(-S, -S, S);
        float stone = 1.0F - 0.4F * petrify;
        model.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY,
                stone, stone, stone * 1.03F, 1.0F);
        float glow = glow(entity, t);
        VertexConsumer eyes = buffer.getBuffer(RenderType.eyes(GLOW));
        for (int group = 0; group < SleeperModel.GROUPS.length; group++) {
            float fade = state == SleeperEntity.PETRIFYING
                    ? 1.0F - Mth.clamp((t - entity.stateAt() - 40.0F - group * 26.0F) / 30.0F, 0.0F, 1.0F)
                    : state == SleeperEntity.PETRIFIED ? 0.0F : 1.0F;
            float k = glow * fade * (group == 4 ? 1.0F + 0.8F * Math.max(0.0F, entity.lift(partial)) : 1.0F);
            if (k < 0.01F) continue;
            k = Math.min(1.0F, k);
            model.renderGroup(group, pose, eyes, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, k, k, k, 1.0F);
        }
        pose.popPose();

        PoseStack local = new PoseStack();
        local.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        local.scale(-S, -S, S);

        renderChains(entity, t, local, pose, buffer);
        renderHalo(entity, t, partial, local, pose, buffer);
        renderSpark(entity, t, partial, pose, buffer);
        renderBeams(entity, t, partial, local, pose, buffer);
        renderWave(entity, t, pose, buffer);
        super.render(entity, yaw, partial, pose, buffer, light);
    }

    private void animate(SleeperEntity entity, float t, float partial) {
        int state = entity.state();
        boolean alive = state != SleeperEntity.PETRIFIED && state != SleeperEntity.PETRIFYING;
        float lift = entity.lift(partial);
        float open = entity.open(partial);
        float breath = alive ? Mth.sin(t * 0.045F) : 0.0F;
        model.turn("torso", -16.0F * lift + breath * 1.3F, 0.0F, 0.0F);
        model.turn("head", -40.0F * lift + breath * 0.9F, 0.0F, 0.0F);
        float jaw = 6.0F * Math.max(0.0F, lift);
        if (state == SleeperEntity.ERUPTION) jaw = 26.0F;
        if (entity.action() == SleeperEntity.ACTION_BEAM) jaw += 10.0F;
        model.turn("jaw", jaw, 0.0F, 0.0F);

        float plate = 75.0F * open;
        if (state == SleeperEntity.OPENING && open <= 0.0F) {
            float k = Mth.clamp((t - entity.stateAt()) / 34.0F, 0.0F, 1.0F);
            plate = Mth.sin(t * 2.3F) * 2.5F * k;
        }
        model.turn("plate_r", 0.0F, plate, 0.0F);
        model.turn("plate_l", 0.0F, -plate, 0.0F);

        float spread = Math.max(0.0F, lift);
        float flutter = alive ? Mth.sin(t * 0.25F) * 3.0F * spread : 0.0F;
        model.turn("wing_l", 10.0F * spread, -8.0F * spread, 24.0F * spread + flutter);
        model.turn("wing_r", 10.0F * spread, 8.0F * spread, -24.0F * spread - flutter);
        model.turn("wing_l_mid", 0.0F, 0.0F, 14.0F * spread + flutter);
        model.turn("wing_r_mid", 0.0F, 0.0F, -14.0F * spread - flutter);
        model.turn("wing_l_tip", 0.0F, 0.0F, 10.0F * spread + flutter);

        boolean fighting = entity.fighting() || state == SleeperEntity.OPENING;
        for (int i = 0; i < FINGERS.length; i++) {
            float spike = Mth.sin(t * 0.13F + i * 1.7F);
            float twitch = (float) Math.pow(Math.max(0.0F, spike), 8.0D) * (fighting ? 38.0F : 6.0F);
            model.turn(FINGERS[i], twitch * 0.6F, 0.0F, 0.0F);
            model.turn(FINGERS[i] + "_tip", twitch, 0.0F, 0.0F);
        }

        int action = entity.action();
        if (action == SleeperEntity.ACTION_SLAM_RIGHT || action == SleeperEntity.ACTION_SLAM_LEFT) {
            float e = t - entity.actionAt();
            float k = e < SleeperEntity.SLAM_WINDUP ? smooth(e / SleeperEntity.SLAM_WINDUP)
                    : 1.0F - Mth.clamp((e - SleeperEntity.SLAM_WINDUP) / 3.0F, 0.0F, 1.0F);
            String s = action == SleeperEntity.ACTION_SLAM_RIGHT ? "r" : "l";
            float side = action == SleeperEntity.ACTION_SLAM_RIGHT ? 1.0F : -1.0F;
            model.turn("arm_" + s, -72.0F * k, 0.0F, side * 12.0F * k);
            model.turn("forearm_" + s, 28.0F * k, 0.0F, 0.0F);
            model.turn("hand_" + s, 30.0F * k, 0.0F, 0.0F);
            model.turn("torso", -4.0F * k, 0.0F, side * 5.0F * k);
        }
        if (state == SleeperEntity.ERUPTION) {
            float e = (t - entity.stateAt()) / SleeperEntity.ERUPTION_TICKS;
            float k = e < 0.15F ? smooth(e / 0.15F) : e < 0.6F ? 1.0F : 1.0F - smooth((e - 0.6F) / 0.4F);
            model.turn("arm_r", -30.0F * k, 0.0F, 62.0F * k);
            model.turn("arm_l", -30.0F * k, 0.0F, -62.0F * k);
            model.turn("forearm_r", -20.0F * k, 0.0F, 0.0F);
            model.turn("forearm_l", -20.0F * k, 0.0F, 0.0F);
        }
        if (state == SleeperEntity.EXPOSED) {
            float shake = Mth.sin(t * 1.7F) * 1.6F * entity.rip();
            model.turn("torso", shake, 0.0F, shake * 0.5F);
        }
        if (state == SleeperEntity.PETRIFYING || state == SleeperEntity.PETRIFIED) {
            float k = state == SleeperEntity.PETRIFIED ? 1.0F : Mth.clamp((t - entity.stateAt() - 40.0F) / 120.0F, 0.0F, 1.0F);
            model.turn("arm_r", 0.0F, 0.0F, 4.0F * k);
            model.turn("arm_l", 0.0F, 0.0F, -4.0F * k);
            model.turn("wing_l", -8.0F * k, 0.0F, -10.0F * k);
            model.turn("wing_r", -8.0F * k, 0.0F, 10.0F * k);
        }
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float glow(SleeperEntity entity, float t) {
        float e = t - entity.stateAt();
        return switch (entity.state()) {
            case SleeperEntity.DORMANT -> 0.1F + 0.12F * (float) Math.exp(-((t % 90.0F) / 6.0F));
            case SleeperEntity.OPENING -> 0.15F + 0.75F * Mth.clamp(e / SleeperEntity.OPENING_TICKS, 0.0F, 1.0F)
                    + (e > 34.0F && e < 46.0F ? 0.5F : 0.0F);
            case SleeperEntity.AWAKENING, SleeperEntity.EXPOSED -> {
                float meter = entity.meter();
                float interval = Mth.lerp(meter, 60.0F, 12.0F);
                float beat = (float) Math.exp(-((t % interval) / 4.0F));
                yield 0.35F + 0.5F * meter + 0.3F * beat;
            }
            case SleeperEntity.ERUPTION -> 1.0F - 0.75F * Mth.clamp(e / SleeperEntity.ERUPTION_TICKS, 0.0F, 1.0F);
            case SleeperEntity.PETRIFYING -> 0.9F;
            default -> 0.0F;
        };
    }

    private void renderChains(SleeperEntity entity, float t, PoseStack local, PoseStack pose, MultiBufferSource buffer) {
        if (entity.state() == SleeperEntity.PETRIFIED) return;
        Vec3[] ends = {
                model.point(local, "forearm_r", 0.0F, 18.0F, 0.0F),
                model.point(local, "forearm_l", 0.0F, 18.0F, 0.0F),
                model.point(local, "neck", -3.0F, -1.5F, 0.0F),
                model.point(local, "neck", 3.0F, -1.5F, 0.0F)
        };
        Vec3[] tops = {
                local(entity, -5.2D, 19.0D, 2.0D),
                local(entity, 5.2D, 19.0D, 2.0D),
                local(entity, -3.8D, 19.5D, -1.0D),
                local(entity, 3.8D, 19.5D, -1.0D)
        };
        int broken = entity.brokenChains();
        float strain = entity.fighting() ? entity.meter() : 0.0F;
        VertexConsumer chains = RiteChains.buffer(buffer);
        PoseStack.Pose last = pose.last();
        for (int i = 0; i < SleeperEntity.CHAINS; i++) {
            Vec3 top = tops[i], end = ends[i];
            if (i < broken) {
                float swing = Mth.sin(t * 0.08F + i) * 0.6F;
                RiteChains.chain(chains, last, top, top.add(swing, -4.5D, swing * 0.5F), 0.0F, 0.0F, t, i, 0.42F, 0.4F, 0.38F, 1.0F);
                RiteChains.chain(chains, last, end, end.add(-swing * 0.4F, -1.8D, 0.3D), 0.0F, 0.0F, t, i + 7, 0.42F, 0.4F, 0.38F, 1.0F);
                continue;
            }
            RiteChains.chain(chains, last, top, end, 0.15F, 0.04F + 0.25F * strain * strain, t, i, 0.45F, 0.42F, 0.4F, 1.0F);
        }
    }

    private static Vec3 local(SleeperEntity entity, double right, double up, double forward) {
        return entity.local(right, up, forward).subtract(entity.position());
    }

    private void renderHalo(SleeperEntity entity, float t, float partial, PoseStack local, PoseStack pose, MultiBufferSource buffer) {
        int state = entity.state();
        if (state == SleeperEntity.PETRIFIED) return;
        Vec3 center = model.point(local, "head", 0.0F, -26.0F, 0.0F);
        float assembled = switch (state) {
            case SleeperEntity.AWAKENING, SleeperEntity.EXPOSED -> entity.meter();
            case SleeperEntity.ERUPTION -> 1.0F;
            case SleeperEntity.PETRIFYING -> 1.0F - Mth.clamp((t - entity.stateAt()) / 60.0F, 0.0F, 1.0F);
            default -> 0.0F;
        };
        int whole = Math.round(assembled * HALO_SEGMENTS);
        VertexConsumer glow = GlowShapes.buffer(buffer);
        float spin = t * 0.6F;
        for (int i = 0; i < HALO_SEGMENTS; i++) {
            float a = Mth.TWO_PI * i / HALO_SEGMENTS;
            float r = 2.3F;
            double hx = Mth.cos(a + spin * Mth.DEG_TO_RAD) * r, hz = Mth.sin(a + spin * Mth.DEG_TO_RAD) * r;
            float seedA = i * 2.399F;
            float drift = Mth.sin(t * 0.03F + i) * 0.25F;
            Vec3 scattered = new Vec3(Mth.cos(seedA) * (2.8F + (i % 3) * 0.6F), -1.6F - (i % 4) * 0.5F + drift, Mth.sin(seedA) * (2.8F + (i % 3) * 0.6F));
            boolean set = i < whole;
            float k = set ? 1.0F : 0.0F;
            if (i == whole && whole < HALO_SEGMENTS) k = assembled * HALO_SEGMENTS - whole;
            Vec3 at = scattered.lerp(new Vec3(hx, 0.0D, hz), smooth(k));
            pose.pushPose();
            pose.translate(center.x + at.x, center.y + at.y, center.z + at.z);
            pose.mulPose(Axis.YP.rotation(-(a + spin * Mth.DEG_TO_RAD) * (k > 0.5F ? 1.0F : 0.0F) + (1.0F - k) * (t * 0.02F + i)));
            if (k < 0.5F) pose.mulPose(Axis.XP.rotation(t * 0.015F + i));
            Matrix4f m = pose.last().pose();
            float bright = set ? 0.9F : 0.25F + 0.4F * k;
            GlowShapes.box(glow, m, 0.16F, 0.1F, 0.46F, 1.0F * bright, 0.82F * bright, 0.45F * bright, 0.9F);
            pose.popPose();
        }
    }

    private void renderSpark(SleeperEntity entity, float t, float partial, PoseStack pose, MultiBufferSource buffer) {
        int state = entity.state();
        if (state == SleeperEntity.PETRIFIED || state == SleeperEntity.DORMANT) return;
        float open = entity.open(partial);
        if (open <= 0.02F && state == SleeperEntity.OPENING) return;
        Vec3 at = entity.sparkPos(partial).subtract(entity.position());
        float scale = 1.0F;
        if (state == SleeperEntity.PETRIFYING) {
            float e = t - entity.stateAt();
            if (e > 40.0F) return;
            Entity puller = entity.level().getEntity(entity.pullerId());
            if (puller != null) {
                Vec3 target = puller.getPosition(partial).add(0.0D, puller.getBbHeight() * 0.6D, 0.0D).subtract(entity.position());
                float k = smooth(e / 40.0F);
                at = at.lerp(target, k);
                scale = 1.0F - 0.6F * k;
            }
        }
        float intensity = switch (state) {
            case SleeperEntity.OPENING -> open;
            case SleeperEntity.EXPOSED -> 1.0F + entity.rip();
            case SleeperEntity.ERUPTION -> 1.5F;
            default -> 0.5F + 0.5F * entity.meter();
        };
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        int count = state == SleeperEntity.EXPOSED ? 18 : state == SleeperEntity.ERUPTION ? 30 : 10;
        GlowShapes.rays(pose, GlowShapes.buffer(buffer), 9431L, count, 2.6F * intensity * scale, 0.5F * scale, t, 1.0F, 0.85F, 0.5F, 0.55F);
        pose.pushPose();
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        float pulse = 0.85F + 0.15F * Mth.sin(t * 0.3F);
        RiteQuads.flat(pose, buffer, RiteQuads.DISC, 1.1F * pulse * scale * Math.min(1.5F, intensity), 1.0F, 0.86F, 0.55F, 0.8F);
        pose.popPose();
        pose.mulPose(Axis.YP.rotationDegrees(t * 4.0F));
        pose.scale(1.6F * scale, 1.6F * scale, 1.6F * scale);
        pose.translate(0.0D, -0.15D, 0.0D);
        Minecraft.getInstance().getItemRenderer().renderStatic(spark, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        pose.popPose();
    }

    private void renderBeams(SleeperEntity entity, float t, float partial, PoseStack local, PoseStack pose, MultiBufferSource buffer) {
        if (entity.action() != SleeperEntity.ACTION_BEAM) return;
        float e = t - entity.actionAt();
        Vec3[] eyes = {
                model.point(local, "head", -3.1F, -7.4F, -7.6F),
                model.point(local, "head", 3.1F, -7.4F, -7.6F)
        };
        Matrix4f m = pose.last().pose();
        if (e < SleeperEntity.BEAM_WINDUP) {
            float k = e / SleeperEntity.BEAM_WINDUP;
            for (Vec3 eye : eyes) {
                pose.pushPose();
                pose.translate(eye.x, eye.y, eye.z);
                pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                RiteQuads.flat(pose, buffer, RiteQuads.DISC, 0.3F + 0.9F * k, 1.0F, 0.95F, 0.8F, k);
                pose.popPose();
            }
            return;
        }
        float fade = 1.0F - Mth.clamp((e - SleeperEntity.BEAM_TICKS + 8.0F) / 8.0F, 0.0F, 1.0F);
        for (int beam = 0; beam < 2; beam++) {
            Vec3 from = eyes[beam];
            Vec3 to = entity.beamTarget(beam, partial).subtract(entity.position());
            GlowShapes.beam(GlowShapes.buffer(buffer), m, from, to, 0.9F, 1.0F, 0.75F, 0.35F, 0.45F * fade, 0.3F * fade);
            GlowShapes.beam(GlowShapes.buffer(buffer), m, from, to, 0.32F, 1.0F, 0.97F, 0.85F, 0.95F * fade, 0.8F * fade);
            pose.pushPose();
            pose.translate(to.x, to.y + 0.03D, to.z);
            RiteQuads.flat(pose, buffer, RiteQuads.DISC, 1.8F, 1.0F, 0.8F, 0.4F, 0.9F * fade);
            pose.popPose();
        }
    }

    private void renderWave(SleeperEntity entity, float t, PoseStack pose, MultiBufferSource buffer) {
        float e = t - entity.waveAt();
        float radius = e * SleeperEntity.WAVE_SPEED;
        if (e < 0.0F || radius > SleeperEntity.WAVE_RANGE) return;
        Vec3 origin = entity.hand(entity.waveSide()).subtract(entity.position());
        float alpha = 1.0F - radius / SleeperEntity.WAVE_RANGE;
        VertexConsumer glow = GlowShapes.buffer(buffer);
        pose.pushPose();
        pose.translate(origin.x, origin.y + 0.06D, origin.z);
        Matrix4f m = pose.last().pose();
        GlowShapes.ring(glow, m, radius, 1.4F, 0.9F, 72, 1.0F, 0.78F, 0.4F, 0.9F * alpha);
        if (radius > 1.5F) GlowShapes.ring(glow, m, radius * 0.82F, 0.7F, 0.0F, 64, 1.0F, 0.6F, 0.25F, 0.4F * alpha);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SleeperEntity entity) {
        return TEXTURE;
    }
}
