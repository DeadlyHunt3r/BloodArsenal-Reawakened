package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.client.book.BloodGuide;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.AbyssalForgeRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ApotheosisRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.AscendantForgeRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.AscensionRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.DimensionGateRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ConvergenceRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.FallenAngelRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.HeartRiteModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ForgeCoreModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ConvergenceScaleModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SigilVisualLayer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SigilVisualModels;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.HeartRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.PulseThiefRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.UnmadeRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.EnderEchoRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.GuillotineRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.RisenDevilRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SacrificialRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SoulAnchorRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.EclipseRitualRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodClotModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodClotRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BoneWraithModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BoneWraithRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.CherubModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.CherubRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.EclipseSeraphModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.GildedStatueModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.GildedStatueRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.HollowThrallModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.HollowThrallRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodGlobModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodOrbModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.LightBoltModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.LumenWispModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.UnmadeFinalModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.UnmadeFinalRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.UnmadeHornsModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.UnmadeTrailRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ShotRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SkyrayModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SkyrayRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SanguineWispModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SanguineWispRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.VeinStalkerModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.VeinStalkerRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.LumenWispRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SeraphSentinelModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SeraphSentinelRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.EclipseSeraphRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SleeperModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.FallenAngelModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.RisenDevilModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodArmorModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ExecutionerModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.ScytheModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodGeyserRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.BloodPoolRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.HaloRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.LightSpearRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SleeperRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SleeperSealRenderer;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SleeperShadeModel;
import com.deadlyhunter.bloodarsenalreawakened.entity.client.SleeperShadeRenderer;
import com.deadlyhunter.bloodarsenalreawakened.item.StarEyeItem;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SOUL_ANCHOR.get(), SoulAnchorRenderer::new);
        event.registerEntityRenderer(ModEntities.SACRIFICIAL_RITUAL.get(), SacrificialRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.ASCENSION_RITUAL.get(), AscensionRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.DIMENSION_GATE.get(), DimensionGateRenderer::new);
        event.registerEntityRenderer(ModEntities.FALLEN_ANGEL.get(), FallenAngelRenderer::new);
        event.registerEntityRenderer(ModEntities.RISEN_DEVIL.get(), RisenDevilRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSSAL_FORGE_RITUAL.get(), AbyssalForgeRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.ASCENDANT_FORGE_RITUAL.get(), AscendantForgeRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.CONVERGENCE_RITUAL.get(), ConvergenceRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.APOTHEOSIS_RITUAL.get(), ApotheosisRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.HEART_RITUAL.get(), HeartRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.PULSE_THIEF.get(), PulseThiefRenderer::new);
        event.registerEntityRenderer(ModEntities.UNMADE.get(), UnmadeRenderer::new);
        event.registerEntityRenderer(ModEntities.UNMADE_FINAL.get(), UnmadeFinalRenderer::new);
        event.registerEntityRenderer(ModEntities.UNMADE_TRAIL.get(), UnmadeTrailRenderer::new);
        event.registerEntityRenderer(ModEntities.ENDER_ECHO.get(), EnderEchoRenderer::new);
        event.registerEntityRenderer(ModEntities.GUILLOTINE.get(), GuillotineRenderer::new);
        event.registerEntityRenderer(ModEntities.HARVEST_ORB.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_ORB.get(), ctx -> new ShotRenderer<>(ctx, BloodOrbModel.LAYER, "blood_orb", 1.0F, BloodOrbModel::animate));
        event.registerEntityRenderer(ModEntities.LIGHT_BOLT.get(), ctx -> new ShotRenderer<>(ctx, LightBoltModel.LAYER, "light_bolt", 1.0F, LightBoltModel::animate));
        event.registerEntityRenderer(ModEntities.HALO.get(), HaloRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHT_SPEAR.get(), LightSpearRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_GEYSER.get(), BloodGeyserRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_POOL.get(), BloodPoolRenderer::new);
        event.registerEntityRenderer(ModEntities.SERAPH_SENTINEL.get(), SeraphSentinelRenderer::new);
        event.registerEntityRenderer(ModEntities.GILDED_STATUE.get(), GildedStatueRenderer::new);
        event.registerEntityRenderer(ModEntities.LUMEN_WISP.get(), LumenWispRenderer::new);
        event.registerEntityRenderer(ModEntities.CHERUB.get(), CherubRenderer::new);
        event.registerEntityRenderer(ModEntities.SKYRAY.get(), SkyrayRenderer::new);
        event.registerEntityRenderer(ModEntities.HOLLOW_THRALL.get(), HollowThrallRenderer::new);
        event.registerEntityRenderer(ModEntities.BONE_WRAITH.get(), BoneWraithRenderer::new);
        event.registerEntityRenderer(ModEntities.VEIN_STALKER.get(), VeinStalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_CLOT.get(), BloodClotRenderer::new);
        event.registerEntityRenderer(ModEntities.SANGUINE_WISP.get(), SanguineWispRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_GLOB.get(), ctx -> new ShotRenderer<>(ctx, BloodGlobModel.LAYER, "blood_glob", 1.0F, BloodGlobModel::animate));
        event.registerEntityRenderer(ModEntities.SLEEPER.get(), SleeperRenderer::new);
        event.registerEntityRenderer(ModEntities.SLEEPER_SEAL.get(), SleeperSealRenderer::new);
        event.registerEntityRenderer(ModEntities.SLEEPER_SHADE.get(), SleeperShadeRenderer::new);
        event.registerEntityRenderer(ModEntities.ECLIPSE_RITUAL.get(), EclipseRitualRenderer::new);
        event.registerEntityRenderer(ModEntities.ECLIPSE_SERAPH.get(), EclipseSeraphRenderer::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModItems.STAR_EYE.get(), new ResourceLocation("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> StarEyeItem.target(stack))));
    }

    @SubscribeEvent
    public static void onConfigChanged(net.minecraftforge.fml.event.config.ModConfigEvent.Reloading event) {
        if (event.getConfig().getModId().equals(BARMain.MOD_ID)) {
            BloodGuide.invalidate();
        }
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HeartRiteModel.LAYER, HeartRiteModel::createLayer);
        event.registerLayerDefinition(LumenWispModel.LAYER, LumenWispModel::createLayer);
        event.registerLayerDefinition(UnmadeFinalModel.LAYER, UnmadeFinalModel::createLayer);
        event.registerLayerDefinition(UnmadeHornsModel.LAYER, UnmadeHornsModel::createLayer);
        event.registerLayerDefinition(SkyrayModel.LAYER, SkyrayModel::createLayer);
        event.registerLayerDefinition(LightBoltModel.LAYER, LightBoltModel::createLayer);
        event.registerLayerDefinition(BloodOrbModel.LAYER, BloodOrbModel::createLayer);
        event.registerLayerDefinition(BloodGlobModel.LAYER, BloodGlobModel::createLayer);
        event.registerLayerDefinition(SanguineWispModel.LAYER, SanguineWispModel::createLayer);
        event.registerLayerDefinition(BloodClotModel.LAYER, BloodClotModel::createLayer);
        event.registerLayerDefinition(VeinStalkerModel.LAYER, VeinStalkerModel::createLayer);
        event.registerLayerDefinition(BoneWraithModel.LAYER, BoneWraithModel::createLayer);
        event.registerLayerDefinition(HollowThrallModel.LAYER, HollowThrallModel::createLayer);
        event.registerLayerDefinition(SleeperShadeModel.LAYER, SleeperShadeModel::createLayer);
        event.registerLayerDefinition(GildedStatueModel.LAYER, GildedStatueModel::createLayer);
        event.registerLayerDefinition(CherubModel.LAYER, CherubModel::createLayer);
        event.registerLayerDefinition(SeraphSentinelModel.LAYER, SeraphSentinelModel::createLayer);
        event.registerLayerDefinition(ForgeCoreModel.LAYER, ForgeCoreModel::createLayer);
        event.registerLayerDefinition(ConvergenceScaleModel.LAYER, ConvergenceScaleModel::createLayer);
        event.registerLayerDefinition(SigilVisualModels.WINGS, SigilVisualModels::wings);
        event.registerLayerDefinition(SigilVisualModels.HALO, SigilVisualModels::halo);
        event.registerLayerDefinition(SleeperModel.LAYER, SleeperModel::createLayer);
        event.registerLayerDefinition(FallenAngelModel.LAYER, FallenAngelModel::createLayer);
        event.registerLayerDefinition(RisenDevilModel.LAYER, RisenDevilModel::createLayer);
        event.registerLayerDefinition(BloodArmorModel.LAYER, BloodArmorModel::createLayer);
        event.registerLayerDefinition(ExecutionerModel.LAYER, ExecutionerModel::createLayer);
        event.registerLayerDefinition(ScytheModel.LAYER, ScytheModel::createLayer);
        event.registerLayerDefinition(EclipseSeraphModel.LAYER, EclipseSeraphModel::createLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new SigilVisualLayer(renderer, event.getEntityModels()));
            }
        }
    }

    private ModClientSetup() {}
}
