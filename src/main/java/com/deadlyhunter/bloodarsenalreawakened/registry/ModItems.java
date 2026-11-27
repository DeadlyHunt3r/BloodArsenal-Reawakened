package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.gear.BloodArmorItems;
import com.deadlyhunter.bloodarsenalreawakened.gear.ModArmorMaterials;
import com.deadlyhunter.bloodarsenalreawakened.item.AscendantCoreItem;
import com.deadlyhunter.bloodarsenalreawakened.item.BloodBoundExecutionerItem;
import com.deadlyhunter.bloodarsenalreawakened.item.BloodGuideBookItem;
import com.deadlyhunter.bloodarsenalreawakened.item.DormantAbyssalCoreItem;
import com.deadlyhunter.bloodarsenalreawakened.item.ReagentDivinityItem;
import com.deadlyhunter.bloodarsenalreawakened.item.ReagentDivinityUnawakenedItem;
import com.deadlyhunter.bloodarsenalreawakened.item.ResurrectionFruitItem;
import com.deadlyhunter.bloodarsenalreawakened.item.SanguineScytheItem;
import com.deadlyhunter.bloodarsenalreawakened.item.SoulAnchorItem;
import com.deadlyhunter.bloodarsenalreawakened.item.StarEyeItem;
import com.deadlyhunter.bloodarsenalreawakened.item.TooltipItem;
import com.deadlyhunter.bloodarsenalreawakened.item.TotemOfBloodShieldingItem;
import com.deadlyhunter.bloodarsenalreawakened.item.UsedTotemOfBloodShieldingItem;
import com.deadlyhunter.bloodarsenalreawakened.item.heart.HeartItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.BloodLustSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.DivinitySigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.EnderSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.FlightSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.LightningSigilItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.SigilOfDecayedBloodItem;
import com.deadlyhunter.bloodarsenalreawakened.item.sigil.SigilOfTheBloodMoonItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeSpawnEggItem;
import org.jetbrains.annotations.Nullable;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(ForgeRegistries.ITEMS, BARMain.MOD_ID);

    public static final RegistryObject<Item> TOTEM_OF_BLOOD_SHIELDING = REGISTER.register("totem_of_blood_shielding",
            () -> new TotemOfBloodShieldingItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> USED_TOTEM_OF_BLOOD_SHIELDING = REGISTER.register("used_totem_of_blood_shielding",
            () -> new UsedTotemOfBloodShieldingItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> DRAGON_CLAW = REGISTER.register("dragon_claw",
            () -> new TooltipItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE), "dragon_claw"));

    public static final RegistryObject<Item> BLEEDING_DRAGON = REGISTER.register("bleeding_dragon",
            () -> new TooltipItem(new Item.Properties().stacksTo(64).rarity(Rarity.EPIC), "bleeding_dragon"));

    public static final RegistryObject<Item> ESSENCE_OF_DECAY = REGISTER.register("essence_of_decay",
            () -> new TooltipItem(new Item.Properties().stacksTo(64).rarity(Rarity.RARE), "essence_of_decay"));

    public static final RegistryObject<Item> REAGENT_FLIGHT = REGISTER.register("reagent_flight",
            () -> new TooltipItem(new Item.Properties(), "reagent_flight"));

    public static final RegistryObject<Item> REAGENT_ENDER = REGISTER.register("reagent_ender",
            () -> new TooltipItem(new Item.Properties(), "reagent_ender"));

    public static final RegistryObject<Item> REAGENT_LIGHTNING = REGISTER.register("reagent_lightning",
            () -> new TooltipItem(new Item.Properties(), "reagent_lightning"));

    public static final RegistryObject<Item> REAGENT_DIVINITY = REGISTER.register("reagent_divinity",
            () -> new ReagentDivinityItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> REAGENT_DIVINITY_UNAWAKENED = REGISTER.register("reagent_divinity_unawakened",
            () -> new ReagentDivinityUnawakenedItem(new Item.Properties()));

    public static final RegistryObject<Item> REAGENT_BLOODLUST = REGISTER.register("reagent_bloodlust",
            () -> new TooltipItem(new Item.Properties(), "reagent_bloodlust"));

    public static final RegistryObject<Item> REAGENT_DECAY = REGISTER.register("reagent_decay",
            () -> new TooltipItem(new Item.Properties(), "reagent_decay"));

    public static final RegistryObject<Item> SOUL_ANCHOR = REGISTER.register("soul_anchor",
            () -> new SoulAnchorItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> ESSENCE_OF_TORMENT = REGISTER.register("essence_of_torment",
            () -> new TooltipItem(new Item.Properties(), "essence_of_torment"));

    public static final RegistryObject<Item> ESSENCE_OF_PURITY = REGISTER.register("essence_of_purity",
            () -> new TooltipItem(new Item.Properties(), "essence_of_purity"));

    public static final RegistryObject<Item> DORMANT_ABYSSAL_CORE = REGISTER.register("dormant_abyssal_core",
            () -> new DormantAbyssalCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> ASCENDANT_CORE = REGISTER.register("ascendant_core",
            () -> new AscendantCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> RESURRECTION_FRUIT = REGISTER.register("resurrection_fruit",
            () -> new ResurrectionFruitItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> DIVINITY_SIGIL = REGISTER.register("divinity_sigil",
            () -> new DivinitySigilItem(new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> FLIGHT_SIGIL = REGISTER.register("flight_sigil",
            () -> new FlightSigilItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> LIGHTNING_SIGIL = REGISTER.register("lightning_sigil",
            () -> new LightningSigilItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> SIGIL_OF_DECAYED_BLOOD = REGISTER.register("sigil_of_decayed_blood",
            () -> new SigilOfDecayedBloodItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> ENDER_SIGIL = REGISTER.register("ender_sigil",
            () -> new EnderSigilItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SIGIL_OF_THE_BLOODMOON = REGISTER.register("sigil_of_the_bloodmoon",
            () -> new SigilOfTheBloodMoonItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BLOODLUST_SIGIL = REGISTER.register("bloodlust_sigil",
            () -> new BloodLustSigilItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> CRIMSON_HEART = REGISTER.register("crimson_heart",
            () -> new HeartItem(new Item.Properties().rarity(Rarity.UNCOMMON), HeartItem.Type.CRIMSON));

    public static final RegistryObject<Item> SANGUINE_HEART = REGISTER.register("sanguine_heart",
            () -> new HeartItem(new Item.Properties().rarity(Rarity.RARE), HeartItem.Type.SANGUINE));

    public static final RegistryObject<Item> HEART_OF_ASCENSION = REGISTER.register("heart_of_ascension",
            () -> new HeartItem(new Item.Properties().rarity(Rarity.EPIC), HeartItem.Type.ASCENSION));

    public static final RegistryObject<Item> HELM_OF_BLOODSIGHT = REGISTER.register("helm_of_bloodsight",
            () -> new BloodArmorItems.HelmOfBloodsight(ModArmorMaterials.BLOOD_TRANSCENDENCE, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BREASTPLATE_OF_FURY = REGISTER.register("breastplate_of_fury",
            () -> new BloodArmorItems.BreastplateOfFury(ModArmorMaterials.BLOOD_TRANSCENDENCE, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> HUNTERS_GREAVES = REGISTER.register("hunters_greaves",
            () -> new BloodArmorItems.HuntersGreaves(ModArmorMaterials.BLOOD_TRANSCENDENCE, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BOOTS_OF_THE_FROSTBLOOD = REGISTER.register("boots_of_the_frostblood",
            () -> new BloodArmorItems.BootsOfTheFrostblood(ModArmorMaterials.BLOOD_TRANSCENDENCE, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> BLOOD_BOUND_EXECUTIONER = REGISTER.register("blood_bound_executioner",
            () -> new BloodBoundExecutionerItem(Tiers.NETHERITE, 7, -2.4F,
                    new Item.Properties().fireResistant().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SANGUINE_SCYTHE = REGISTER.register("sanguine_scythe",
            () -> new SanguineScytheItem(Tiers.DIAMOND, 6, -2.4F,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> BLOOD_GUIDE_BOOK = REGISTER.register("blood_guide_book",
            () -> new BloodGuideBookItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HEMORITE_SHARD = REGISTER.register("hemorite_shard",
            () -> new TooltipItem(new Item.Properties(), "hemorite_shard"));

    public static final RegistryObject<Item> ICHOR_CRYSTAL = REGISTER.register("ichor_crystal",
            () -> new TooltipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "ichor_crystal"));

    public static final RegistryObject<Item> BLOOD_CLOT = REGISTER.register("blood_clot",
            () -> new TooltipItem(new Item.Properties(), "blood_clot"));

    public static final RegistryObject<Item> WISP_EMBER = REGISTER.register("wisp_ember",
            () -> new TooltipItem(new Item.Properties(), "wisp_ember") {
                @Override
                public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
                    return 2400;
                }
            });

    public static final RegistryObject<Item> ABYSSAL_BLOOD_BUCKET = REGISTER.register("abyssal_blood_bucket",
            () -> new BucketItem(ModFluids.ABYSSAL_BLOOD,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final RegistryObject<Item> GILDED_EFFIGY = REGISTER.register("gilded_effigy",
            () -> new TooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), "gilded_effigy"));

    public static final RegistryObject<Item> SHATTERED_HALO = REGISTER.register("shattered_halo",
            () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC), "shattered_halo"));

    public static final RegistryObject<Item> SERAPH_HALO = REGISTER.register("seraph_halo",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SERAPHITE_SHARD = REGISTER.register("seraphite_shard",
            () -> new TooltipItem(new Item.Properties(), "seraphite_shard"));

    public static final RegistryObject<Item> AURELITE_CRYSTAL = REGISTER.register("aurelite_crystal",
            () -> new TooltipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "aurelite_crystal"));

    public static final RegistryObject<Item> LIQUID_LIGHT_BUCKET = REGISTER.register("liquid_light_bucket",
            () -> new BucketItem(ModFluids.LIQUID_LIGHT,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final RegistryObject<Item> SERAPH_SENTINEL_SPAWN_EGG = egg("seraph_sentinel", ModEntities.SERAPH_SENTINEL, 0xE8E2D0, 0xE0B040);
    public static final RegistryObject<Item> LUMEN_WISP_SPAWN_EGG = egg("lumen_wisp", ModEntities.LUMEN_WISP, 0xFFF4C0, 0xFFFFFF);
    public static final RegistryObject<Item> CHERUB_SPAWN_EGG = egg("cherub", ModEntities.CHERUB, 0xF6E6D0, 0xF0C060);
    public static final RegistryObject<Item> GILDED_STATUE_SPAWN_EGG = egg("gilded_statue", ModEntities.GILDED_STATUE, 0xD8D4CC, 0xB89030);
    public static final RegistryObject<Item> SKYRAY_SPAWN_EGG = egg("skyray", ModEntities.SKYRAY, 0xBFD8F0, 0xFFFFFF);

    public static final RegistryObject<Item> BLEEDING_EFFIGY = REGISTER.register("bleeding_effigy",
            () -> new TooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), "bleeding_effigy"));

    public static final RegistryObject<Item> DEVIL_HEART = REGISTER.register("devil_heart",
            () -> new TooltipItem(new Item.Properties().rarity(Rarity.EPIC), "devil_heart"));

    public static final RegistryObject<Item> HOLLOW_THRALL_SPAWN_EGG = egg("hollow_thrall", ModEntities.HOLLOW_THRALL, 0x5A1E1E, 0xC9B8A8);
    public static final RegistryObject<Item> BONE_WRAITH_SPAWN_EGG = egg("bone_wraith", ModEntities.BONE_WRAITH, 0xD8D0C0, 0x6B0F14);
    public static final RegistryObject<Item> VEIN_STALKER_SPAWN_EGG = egg("vein_stalker", ModEntities.VEIN_STALKER, 0x3A0A0E, 0xD0202A);
    public static final RegistryObject<Item> BLOOD_CLOT_SPAWN_EGG = egg("blood_clot", ModEntities.BLOOD_CLOT, 0x8A0E14, 0x3A0306);
    public static final RegistryObject<Item> SANGUINE_WISP_SPAWN_EGG = egg("sanguine_wisp", ModEntities.SANGUINE_WISP, 0xB0141C, 0xFFB070);

    public static final RegistryObject<Item> ECLIPSE_PRISM = REGISTER.register("eclipse_prism",
            () -> new TooltipItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC), "eclipse_prism"));

    public static final RegistryObject<Item> STAR_EYE = REGISTER.register("star_eye",
            () -> new StarEyeItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SLEEPER_SHADE_SPAWN_EGG = egg("sleeper_shade", ModEntities.SLEEPER_SHADE, 0x10181C, 0xF0C860);
    public static final RegistryObject<Item> ECLIPSE_SERAPH_SPAWN_EGG = egg("eclipse_seraph", ModEntities.ECLIPSE_SERAPH, 0xF2EEE2, 0x1A1420);

    private static RegistryObject<Item> egg(String name, RegistryObject<? extends EntityType<? extends Mob>> type,
                                            int background, int highlight) {
        return REGISTER.register(name + "_spawn_egg",
                () -> new ForgeSpawnEggItem(type, background, highlight, new Item.Properties()));
    }

    private ModItems() {}
}
