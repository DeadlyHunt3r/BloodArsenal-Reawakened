package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.entity.SoulAnchorEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.PulseThiefEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.EnderEchoEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeFinalEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.UnmadeTrailEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.eclipse.EclipseSeraphEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.sleeper.SleeperShadeEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.FallenAngelEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.boss.RisenDevilEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.CherubEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.DayMobSpawning;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.GildedStatueEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.LumenWispEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SeraphSentinelEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.daymob.SkyrayEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BloodClotEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.BoneWraithEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.HollowThrallEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.SanguineWispEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.voidmob.VeinStalkerEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BARMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntityAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.SOUL_ANCHOR.get(), SoulAnchorEntity.createAttributes().build());
        event.put(ModEntities.FALLEN_ANGEL.get(), FallenAngelEntity.createAttributes().build());
        event.put(ModEntities.RISEN_DEVIL.get(), RisenDevilEntity.createAttributes().build());
        event.put(ModEntities.HOLLOW_THRALL.get(), HollowThrallEntity.createAttributes().build());
        event.put(ModEntities.BONE_WRAITH.get(), BoneWraithEntity.createAttributes().build());
        event.put(ModEntities.VEIN_STALKER.get(), VeinStalkerEntity.createAttributes().build());
        event.put(ModEntities.BLOOD_CLOT.get(), Monster.createMonsterAttributes().build());
        event.put(ModEntities.SANGUINE_WISP.get(), SanguineWispEntity.createAttributes().build());
        event.put(ModEntities.PULSE_THIEF.get(), PulseThiefEntity.createAttributes().build());
        event.put(ModEntities.UNMADE.get(), UnmadeEntity.createAttributes().build());
        event.put(ModEntities.UNMADE_FINAL.get(), UnmadeFinalEntity.createAttributes().build());
        event.put(ModEntities.UNMADE_TRAIL.get(), UnmadeTrailEntity.createAttributes().build());
        event.put(ModEntities.ENDER_ECHO.get(), EnderEchoEntity.createAttributes().build());
        event.put(ModEntities.SERAPH_SENTINEL.get(), SeraphSentinelEntity.createAttributes().build());
        event.put(ModEntities.GILDED_STATUE.get(), GildedStatueEntity.createAttributes().build());
        event.put(ModEntities.LUMEN_WISP.get(), LumenWispEntity.createAttributes().build());
        event.put(ModEntities.CHERUB.get(), CherubEntity.createAttributes().build());
        event.put(ModEntities.SKYRAY.get(), SkyrayEntity.createAttributes().build());
        event.put(ModEntities.SLEEPER_SHADE.get(), SleeperShadeEntity.createAttributes().build());
        event.put(ModEntities.ECLIPSE_SERAPH.get(), EclipseSeraphEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.HOLLOW_THRALL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.BONE_WRAITH.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.VEIN_STALKER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.BLOOD_CLOT.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BloodClotEntity::checkSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.SANGUINE_WISP.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.SERAPH_SENTINEL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DayMobSpawning::check,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.GILDED_STATUE.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DayMobSpawning::check,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.LUMEN_WISP.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DayMobSpawning::check,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.CHERUB.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DayMobSpawning::check,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.SKYRAY.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING, SkyrayEntity::checkSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private ModEntityAttributes() {}
}
