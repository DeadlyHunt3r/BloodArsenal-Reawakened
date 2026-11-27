package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

import java.util.function.Consumer;

public final class ModFluids {
    public static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, BARMain.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, BARMain.MOD_ID);

    private static final ResourceLocation STILL = new ResourceLocation("bloodmagic", "block/lifeessencestill");
    private static final ResourceLocation FLOWING = new ResourceLocation("bloodmagic", "block/lifeessenceflowing");

    public static final RegistryObject<FluidType> ABYSSAL_BLOOD_TYPE = TYPES.register("abyssal_blood",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type." + BARMain.MOD_ID + ".abyssal_blood")
                    .density(1600)
                    .viscosity(2400)
                    .temperature(310)
                    .lightLevel(2)
                    .motionScale(0.0045D)
                    .fallDistanceModifier(0.0F)
                    .canExtinguish(true)
                    .supportsBoating(true)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOWING;
                        }

                        @Override
                        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                       int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                            return new Vector3f(0.32F, 0.02F, 0.03F);
                        }

                        @Override
                        public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                                                    float partialTick, float nearDistance, float farDistance, FogShape shape) {
                            RenderSystem.setShaderFogStart(-1.0F);
                            RenderSystem.setShaderFogEnd(5.0F);
                        }
                    });
                }
            });

    public static final RegistryObject<FlowingFluid> ABYSSAL_BLOOD = FLUIDS.register("abyssal_blood",
            () -> new ForgeFlowingFluid.Source(properties()));

    public static final RegistryObject<FlowingFluid> FLOWING_ABYSSAL_BLOOD = FLUIDS.register("flowing_abyssal_blood",
            () -> new ForgeFlowingFluid.Flowing(properties()));

    private static final ResourceLocation WATER_STILL = new ResourceLocation("minecraft", "block/water_still");
    private static final ResourceLocation WATER_FLOW = new ResourceLocation("minecraft", "block/water_flow");

    public static final RegistryObject<FluidType> LIQUID_LIGHT_TYPE = TYPES.register("liquid_light",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type." + BARMain.MOD_ID + ".liquid_light")
                    .density(300)
                    .viscosity(600)
                    .temperature(300)
                    .lightLevel(15)
                    .motionScale(0.01D)
                    .fallDistanceModifier(0.0F)
                    .canExtinguish(true)
                    .canDrown(false)
                    .canSwim(true)
                    .supportsBoating(true)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return WATER_STILL;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return WATER_FLOW;
                        }

                        @Override
                        public int getTintColor() {
                            return 0xE6FFE9A8;
                        }

                        @Override
                        public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                       int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                            return new Vector3f(1.0F, 0.95F, 0.72F);
                        }

                        @Override
                        public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                                                    float partialTick, float nearDistance, float farDistance, FogShape shape) {
                            RenderSystem.setShaderFogStart(0.0F);
                            RenderSystem.setShaderFogEnd(9.0F);
                        }
                    });
                }
            });

    public static final RegistryObject<FlowingFluid> LIQUID_LIGHT = FLUIDS.register("liquid_light",
            () -> new ForgeFlowingFluid.Source(lightProperties()));

    public static final RegistryObject<FlowingFluid> FLOWING_LIQUID_LIGHT = FLUIDS.register("flowing_liquid_light",
            () -> new ForgeFlowingFluid.Flowing(lightProperties()));

    private static ForgeFlowingFluid.Properties lightProperties() {
        return new ForgeFlowingFluid.Properties(LIQUID_LIGHT_TYPE, LIQUID_LIGHT, FLOWING_LIQUID_LIGHT)
                .block(ModBlocks.LIQUID_LIGHT)
                .bucket(ModItems.LIQUID_LIGHT_BUCKET)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .explosionResistance(100.0F);
    }

    private static ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(ABYSSAL_BLOOD_TYPE, ABYSSAL_BLOOD, FLOWING_ABYSSAL_BLOOD)
                .block(ModBlocks.ABYSSAL_BLOOD)
                .bucket(ModItems.ABYSSAL_BLOOD_BUCKET)
                .slopeFindDistance(2)
                .levelDecreasePerBlock(2)
                .tickRate(15)
                .explosionResistance(100.0F);
    }

    private ModFluids() {}
}
