package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BARMain.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = REGISTER.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + BARMain.MOD_ID))
                    .icon(() -> new ItemStack(ModItems.TOTEM_OF_BLOOD_SHIELDING.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.DIVINITY_SIGIL.get());
                        output.accept(ModItems.BLOODLUST_SIGIL.get());
                        output.accept(ModItems.FLIGHT_SIGIL.get());
                        output.accept(ModItems.LIGHTNING_SIGIL.get());
                        output.accept(ModItems.SIGIL_OF_DECAYED_BLOOD.get());
                        output.accept(ModItems.ENDER_SIGIL.get());
                        output.accept(ModItems.SIGIL_OF_THE_BLOODMOON.get());

                        output.accept(ModItems.TOTEM_OF_BLOOD_SHIELDING.get());
                        output.accept(ModItems.USED_TOTEM_OF_BLOOD_SHIELDING.get());
                        output.accept(ModItems.SOUL_ANCHOR.get());

                        output.accept(ModItems.CRIMSON_HEART.get());
                        output.accept(ModItems.SANGUINE_HEART.get());
                        output.accept(ModItems.HEART_OF_ASCENSION.get());

                        output.accept(ModItems.HELM_OF_BLOODSIGHT.get());
                        output.accept(ModItems.BREASTPLATE_OF_FURY.get());
                        output.accept(ModItems.HUNTERS_GREAVES.get());
                        output.accept(ModItems.BOOTS_OF_THE_FROSTBLOOD.get());
                        output.accept(ModItems.BLOOD_BOUND_EXECUTIONER.get());
                        output.accept(ModItems.SANGUINE_SCYTHE.get());

                        output.accept(ModItems.DRAGON_CLAW.get());
                        output.accept(ModItems.BLEEDING_DRAGON.get());
                        output.accept(ModItems.ESSENCE_OF_DECAY.get());
                        output.accept(ModItems.ESSENCE_OF_PURITY.get());
                        output.accept(ModItems.ESSENCE_OF_TORMENT.get());

                        output.accept(ModItems.REAGENT_FLIGHT.get());
                        output.accept(ModItems.REAGENT_ENDER.get());
                        output.accept(ModItems.REAGENT_LIGHTNING.get());
                        output.accept(ModItems.REAGENT_DIVINITY.get());
                        output.accept(ModItems.REAGENT_DIVINITY_UNAWAKENED.get());
                        output.accept(ModItems.ECLIPSE_PRISM.get());
                        output.accept(ModItems.STAR_EYE.get());
                        output.accept(ModItems.REAGENT_BLOODLUST.get());
                        output.accept(ModItems.REAGENT_DECAY.get());

                        output.accept(ModItems.DORMANT_ABYSSAL_CORE.get());
                        output.accept(ModItems.ASCENDANT_CORE.get());
                        output.accept(ModBlocks.SACRIFICIAL_PILLAR_ITEM.get());
                        output.accept(ModBlocks.LIGHT_PRISM_ITEM.get());
                        output.accept(ModItems.RESURRECTION_FRUIT.get());

                        output.accept(ModItems.HEMORITE_SHARD.get());
                        output.accept(ModItems.ICHOR_CRYSTAL.get());
                        output.accept(ModItems.BLOOD_CLOT.get());
                        output.accept(ModItems.WISP_EMBER.get());
                        output.accept(ModItems.ABYSSAL_BLOOD_BUCKET.get());

                        output.accept(ModBlocks.BLOODSTONE_ITEM.get());
                        output.accept(ModBlocks.POLISHED_BLOODSTONE_ITEM.get());
                        output.accept(ModBlocks.BLOODSTONE_BRICKS_ITEM.get());
                        output.accept(ModBlocks.CRACKED_BLOODSTONE_BRICKS_ITEM.get());
                        output.accept(ModBlocks.CHISELED_BLOODSTONE_ITEM.get());
                        output.accept(ModBlocks.BLOODSTONE_BRICK_STAIRS_ITEM.get());
                        output.accept(ModBlocks.BLOODSTONE_BRICK_SLAB_ITEM.get());
                        output.accept(ModBlocks.BLOODSTONE_BRICK_WALL_ITEM.get());
                        output.accept(ModBlocks.COAGULATED_BLOOD_ITEM.get());
                        output.accept(ModBlocks.VEIN_STEM_ITEM.get());
                        output.accept(ModBlocks.VEIN_WART_BLOCK_ITEM.get());
                        output.accept(ModBlocks.PULSING_VEIN_ITEM.get());
                        output.accept(ModBlocks.VEIN_SPROUTS_ITEM.get());
                        output.accept(ModBlocks.HEMORITE_ORE_ITEM.get());
                        output.accept(ModBlocks.ICHORITE_ORE_ITEM.get());
                        output.accept(ModBlocks.HEMORITE_BLOCK_ITEM.get());

                        output.accept(ModItems.SERAPHITE_SHARD.get());
                        output.accept(ModItems.AURELITE_CRYSTAL.get());
                        output.accept(ModItems.LIQUID_LIGHT_BUCKET.get());
                        output.accept(ModBlocks.HALLOWED_MARBLE_ITEM.get());
                        output.accept(ModBlocks.POLISHED_HALLOWED_MARBLE_ITEM.get());
                        output.accept(ModBlocks.HALLOWED_MARBLE_BRICKS_ITEM.get());
                        output.accept(ModBlocks.CHISELED_HALLOWED_MARBLE_ITEM.get());
                        output.accept(ModBlocks.GILDED_HALLOWED_MARBLE_ITEM.get());
                        output.accept(ModBlocks.HALLOWED_MARBLE_BRICK_STAIRS_ITEM.get());
                        output.accept(ModBlocks.HALLOWED_MARBLE_BRICK_SLAB_ITEM.get());
                        output.accept(ModBlocks.HALLOWED_MARBLE_BRICK_WALL_ITEM.get());
                        output.accept(ModBlocks.HALLOWED_TURF_ITEM.get());
                        output.accept(ModBlocks.CLOUD_ITEM.get());
                        output.accept(ModBlocks.CRYSTAL_STEM_ITEM.get());
                        output.accept(ModBlocks.RADIANT_CRYSTAL_ITEM.get());
                        output.accept(ModBlocks.FEATHERGRASS_ITEM.get());
                        output.accept(ModBlocks.SERAPHITE_ORE_ITEM.get());
                        output.accept(ModBlocks.AURELITE_ORE_ITEM.get());
                        output.accept(ModBlocks.SERAPHITE_BLOCK_ITEM.get());
                        output.accept(ModItems.GILDED_EFFIGY.get());
                        output.accept(ModItems.SHATTERED_HALO.get());
                        output.accept(ModBlocks.CELESTIAL_ALTAR_ITEM.get());
                        output.accept(ModItems.SERAPH_SENTINEL_SPAWN_EGG.get());
                        output.accept(ModItems.LUMEN_WISP_SPAWN_EGG.get());
                        output.accept(ModItems.CHERUB_SPAWN_EGG.get());
                        output.accept(ModItems.SLEEPER_SHADE_SPAWN_EGG.get());
                        output.accept(ModItems.ECLIPSE_SERAPH_SPAWN_EGG.get());
                        output.accept(ModItems.GILDED_STATUE_SPAWN_EGG.get());
                        output.accept(ModItems.SKYRAY_SPAWN_EGG.get());

                        output.accept(ModItems.BLEEDING_EFFIGY.get());
                        output.accept(ModItems.DEVIL_HEART.get());
                        output.accept(ModBlocks.ABYSSAL_ALTAR_ITEM.get());
                        output.accept(ModBlocks.BLOOD_OBELISK_ITEM.get());

                        output.accept(ModItems.HOLLOW_THRALL_SPAWN_EGG.get());
                        output.accept(ModItems.BONE_WRAITH_SPAWN_EGG.get());
                        output.accept(ModItems.VEIN_STALKER_SPAWN_EGG.get());
                        output.accept(ModItems.BLOOD_CLOT_SPAWN_EGG.get());
                        output.accept(ModItems.SANGUINE_WISP_SPAWN_EGG.get());

                        output.accept(ModBlocks.BLACK_UNBREAKABLE_GLASS_ITEM.get());
                        output.accept(ModBlocks.WHITE_UNBREAKABLE_GLASS_ITEM.get());

                        output.accept(ModItems.BLOOD_GUIDE_BOOK.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
