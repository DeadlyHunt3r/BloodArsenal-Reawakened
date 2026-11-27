package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGeyserEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodGlobEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.BloodPoolEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.HaloEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightBoltEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.LightSpearEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.CherubEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.GildedStatueEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.LumenWispEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SeraphSentinelEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SkyrayEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.SoulAnchorEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.SacrificialRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscensionRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.DimensionGateEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.AbyssalForgeRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscendantForgeRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.ConvergenceRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.ApotheosisRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.HeartRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.PulseThiefEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.GuillotineEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.HarvestOrbEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.EnderEchoEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeFinalEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeTrailEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseSeraphEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperSealEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperShadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BloodClotEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BoneWraithEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.SanguineWispEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.VeinStalkerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BARMain.MOD_ID);

    public static final RegistryObject<EntityType<SoulAnchorEntity>> SOUL_ANCHOR = ENTITIES.register("soul_anchor",
        () -> EntityType.Builder.<SoulAnchorEntity>of(SoulAnchorEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f)
            .clientTrackingRange(10)
            .build("soul_anchor"));

    public static final RegistryObject<EntityType<SacrificialRitualEntity>> SACRIFICIAL_RITUAL =
            ENTITIES.register("sacrificial_ritual",
                    () -> EntityType.Builder
                            .<SacrificialRitualEntity>of(SacrificialRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build("sacrificial_ritual"));

    public static final RegistryObject<EntityType<AscensionRitualEntity>> ASCENSION_RITUAL =
            ENTITIES.register("ascension_ritual",
                    () -> EntityType.Builder
                            .<AscensionRitualEntity>of(AscensionRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build("ascension_ritual"));

    public static final RegistryObject<EntityType<DimensionGateEntity>> DIMENSION_GATE =
            ENTITIES.register("dimension_gate",
                    () -> EntityType.Builder
                            .<DimensionGateEntity>of(DimensionGateEntity::new, MobCategory.MISC)
                            .sized(1.0f, 0.8f)
                            .clientTrackingRange(16)
                            .updateInterval(20)
                            .build("dimension_gate"));

    public static final RegistryObject<EntityType<FallenAngelEntity>> FALLEN_ANGEL =
            ENTITIES.register("fallen_angel",
                    () -> EntityType.Builder
                            .<FallenAngelEntity>of(FallenAngelEntity::new, MobCategory.MONSTER)
                            .sized(1.4F, 3.9F)
                            .clientTrackingRange(10)
                            .fireImmune()
                            .build("fallen_angel"));

    public static final RegistryObject<EntityType<RisenDevilEntity>> RISEN_DEVIL =
            ENTITIES.register("risen_devil",
                    () -> EntityType.Builder
                            .<RisenDevilEntity>of(RisenDevilEntity::new, MobCategory.MONSTER)
                            .sized(1.8F, 4.6F)
                            .clientTrackingRange(10)
                            .fireImmune()
                            .build("risen_devil"));

    public static final RegistryObject<EntityType<AbyssalForgeRitualEntity>> ABYSSAL_FORGE_RITUAL =
            ENTITIES.register("abyssal_forge_ritual",
                    () -> EntityType.Builder
                            .<AbyssalForgeRitualEntity>of(AbyssalForgeRitualEntity::new, MobCategory.MISC)
                            .sized(1.0f, 1.0f)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build("abyssal_forge_ritual"));

    public static final RegistryObject<EntityType<AscendantForgeRitualEntity>> ASCENDANT_FORGE_RITUAL =
            ENTITIES.register("ascendant_forge_ritual",
                    () -> EntityType.Builder
                            .<AscendantForgeRitualEntity>of(AscendantForgeRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(10)
                            .updateInterval(1)
                            .build("ascendant_forge_ritual"));

    public static final RegistryObject<EntityType<ConvergenceRitualEntity>> CONVERGENCE_RITUAL =
            ENTITIES.register("convergence_ritual",
                    () -> EntityType.Builder
                            .<ConvergenceRitualEntity>of(ConvergenceRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(20)
                            .updateInterval(1)
                            .build("convergence_ritual"));

    public static final RegistryObject<EntityType<ApotheosisRitualEntity>> APOTHEOSIS_RITUAL =
            ENTITIES.register("apotheosis_ritual",
                    () -> EntityType.Builder
                            .<ApotheosisRitualEntity>of(ApotheosisRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(32)
                            .updateInterval(1)
                            .build("apotheosis_ritual"));

    public static final RegistryObject<EntityType<HeartRitualEntity>> HEART_RITUAL =
            ENTITIES.register("heart_ritual",
                    () -> EntityType.Builder
                            .<HeartRitualEntity>of(HeartRitualEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .build("heart_ritual"));

    public static final RegistryObject<EntityType<GuillotineEntity>> GUILLOTINE = ENTITIES.register("guillotine",
            () -> EntityType.Builder.<GuillotineEntity>of(GuillotineEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("guillotine"));

    public static final RegistryObject<EntityType<HarvestOrbEntity>> HARVEST_ORB = ENTITIES.register("harvest_orb",
            () -> EntityType.Builder.<HarvestOrbEntity>of(HarvestOrbEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(1).build("harvest_orb"));

    public static final RegistryObject<EntityType<UnmadeEntity>> UNMADE = mob("unmade",
            EntityType.Builder.<UnmadeEntity>of(UnmadeEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune());

    public static final RegistryObject<EntityType<UnmadeFinalEntity>> UNMADE_FINAL = mob("unmade_final",
            EntityType.Builder.<UnmadeFinalEntity>of(UnmadeFinalEntity::new, MobCategory.MONSTER).sized(1.4F, 3.8F).fireImmune());

    public static final RegistryObject<EntityType<UnmadeTrailEntity>> UNMADE_TRAIL = ENTITIES.register("unmade_trail",
            () -> EntityType.Builder.<UnmadeTrailEntity>of(UnmadeTrailEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(8).updateInterval(1).build("unmade_trail"));

    public static final RegistryObject<EntityType<EnderEchoEntity>> ENDER_ECHO = ENTITIES.register("ender_echo",
            () -> EntityType.Builder.<EnderEchoEntity>of(EnderEchoEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(8).build("ender_echo"));

    public static final RegistryObject<EntityType<PulseThiefEntity>> PULSE_THIEF = mob("pulse_thief",
            EntityType.Builder.<PulseThiefEntity>of(PulseThiefEntity::new, MobCategory.MONSTER).sized(0.55F, 1.1F));

    public static final RegistryObject<EntityType<BloodGlobEntity>> BLOOD_GLOB = ENTITIES.register("blood_glob",
            () -> EntityType.Builder.<BloodGlobEntity>of(BloodGlobEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(5).build("blood_glob"));

    public static final RegistryObject<EntityType<BloodOrbEntity>> BLOOD_ORB = ENTITIES.register("blood_orb",
            () -> EntityType.Builder.<BloodOrbEntity>of(BloodOrbEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(2).build("blood_orb"));

    public static final RegistryObject<EntityType<HollowThrallEntity>> HOLLOW_THRALL = mob("hollow_thrall",
            EntityType.Builder.<HollowThrallEntity>of(HollowThrallEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F));

    public static final RegistryObject<EntityType<BoneWraithEntity>> BONE_WRAITH = mob("bone_wraith",
            EntityType.Builder.<BoneWraithEntity>of(BoneWraithEntity::new, MobCategory.MONSTER).sized(0.6F, 1.99F));

    public static final RegistryObject<EntityType<VeinStalkerEntity>> VEIN_STALKER = mob("vein_stalker",
            EntityType.Builder.<VeinStalkerEntity>of(VeinStalkerEntity::new, MobCategory.MONSTER).sized(1.4F, 0.9F));

    public static final RegistryObject<EntityType<BloodClotEntity>> BLOOD_CLOT = mob("blood_clot",
            EntityType.Builder.<BloodClotEntity>of(BloodClotEntity::new, MobCategory.MONSTER).sized(2.04F, 2.04F));

    public static final RegistryObject<EntityType<SanguineWispEntity>> SANGUINE_WISP = mob("sanguine_wisp",
            EntityType.Builder.<SanguineWispEntity>of(SanguineWispEntity::new, MobCategory.MONSTER).sized(0.9F, 1.3F).fireImmune());

    public static final RegistryObject<EntityType<HaloEntity>> HALO = ENTITIES.register("halo",
            () -> EntityType.Builder.<HaloEntity>of(HaloEntity::new, MobCategory.MISC)
                    .sized(1.2F, 0.4F).clientTrackingRange(8).updateInterval(1).build("halo"));

    public static final RegistryObject<EntityType<LightBoltEntity>> LIGHT_BOLT = ENTITIES.register("light_bolt",
            () -> EntityType.Builder.<LightBoltEntity>of(LightBoltEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(2).build("light_bolt"));

    public static final RegistryObject<EntityType<SeraphSentinelEntity>> SERAPH_SENTINEL = mob("seraph_sentinel",
            EntityType.Builder.<SeraphSentinelEntity>of(SeraphSentinelEntity::new, MobCategory.MONSTER).sized(0.8F, 2.3F));

    public static final RegistryObject<EntityType<GildedStatueEntity>> GILDED_STATUE = mob("gilded_statue",
            EntityType.Builder.<GildedStatueEntity>of(GildedStatueEntity::new, MobCategory.MONSTER).sized(0.8F, 2.2F).fireImmune());

    public static final RegistryObject<EntityType<LumenWispEntity>> LUMEN_WISP = mob("lumen_wisp",
            EntityType.Builder.<LumenWispEntity>of(LumenWispEntity::new, MobCategory.MONSTER).sized(0.9F, 1.3F).fireImmune());

    public static final RegistryObject<EntityType<CherubEntity>> CHERUB = mob("cherub",
            EntityType.Builder.<CherubEntity>of(CherubEntity::new, MobCategory.MONSTER).sized(0.7F, 0.9F).fireImmune());

    public static final RegistryObject<EntityType<SkyrayEntity>> SKYRAY = mob("skyray",
            EntityType.Builder.<SkyrayEntity>of(SkyrayEntity::new, MobCategory.AMBIENT).sized(2.4F, 0.8F));

    public static final RegistryObject<EntityType<SleeperEntity>> SLEEPER = ENTITIES.register("sleeper",
            () -> EntityType.Builder.<SleeperEntity>of(SleeperEntity::new, MobCategory.MISC)
                    .sized(5.0F, 12.0F).clientTrackingRange(16).updateInterval(1).fireImmune().build("sleeper"));

    public static final RegistryObject<EntityType<SleeperSealEntity>> SLEEPER_SEAL = ENTITIES.register("sleeper_seal",
            () -> EntityType.Builder.<SleeperSealEntity>of(SleeperSealEntity::new, MobCategory.MISC)
                    .sized(1.3F, 1.3F).clientTrackingRange(12).updateInterval(2).fireImmune().build("sleeper_seal"));

    public static final RegistryObject<EntityType<SleeperShadeEntity>> SLEEPER_SHADE = mob("sleeper_shade",
            EntityType.Builder.<SleeperShadeEntity>of(SleeperShadeEntity::new, MobCategory.MONSTER).sized(0.7F, 2.3F));

    public static final RegistryObject<EntityType<EclipseRitualEntity>> ECLIPSE_RITUAL = ENTITIES.register("eclipse_ritual",
            () -> EntityType.Builder.<EclipseRitualEntity>of(EclipseRitualEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(32).updateInterval(1).fireImmune().build("eclipse_ritual"));

    public static final RegistryObject<EntityType<EclipseSeraphEntity>> ECLIPSE_SERAPH = mob("eclipse_seraph",
            EntityType.Builder.<EclipseSeraphEntity>of(EclipseSeraphEntity::new, MobCategory.MONSTER).sized(0.9F, 2.6F).fireImmune());

    public static final RegistryObject<EntityType<LightSpearEntity>> LIGHT_SPEAR = ENTITIES.register("light_spear",
            () -> EntityType.Builder.<LightSpearEntity>of(LightSpearEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(2).fireImmune().build("light_spear"));

    public static final RegistryObject<EntityType<BloodGeyserEntity>> BLOOD_GEYSER = ENTITIES.register("blood_geyser",
            () -> EntityType.Builder.<BloodGeyserEntity>of(BloodGeyserEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(2).fireImmune().build("blood_geyser"));

    public static final RegistryObject<EntityType<BloodPoolEntity>> BLOOD_POOL = ENTITIES.register("blood_pool",
            () -> EntityType.Builder.<BloodPoolEntity>of(BloodPoolEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.2F).clientTrackingRange(10).updateInterval(10).fireImmune().build("blood_pool"));

    private static <T extends Entity> RegistryObject<EntityType<T>> mob(String name, EntityType.Builder<T> builder) {
        return ENTITIES.register(name, () -> builder.clientTrackingRange(8).build(name));
    }
}
