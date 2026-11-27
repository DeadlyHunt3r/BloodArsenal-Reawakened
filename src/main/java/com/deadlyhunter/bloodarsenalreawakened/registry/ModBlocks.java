package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.block.AbyssalAltarBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.BloodObeliskBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.CelestialAltarBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.CelestialPlantBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.CloudBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.LightPrismBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.SacrificialPillarBlock;
import com.deadlyhunter.bloodarsenalreawakened.block.VeinSproutsBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> REGISTER =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BARMain.MOD_ID);

    public static final RegistryObject<Block> BLACK_UNBREAKABLE_GLASS =
            REGISTER.register("black_unbreakable_glass",
                    () -> new GlassBlock(glassProps(MapColor.COLOR_BLACK)));

    public static final RegistryObject<Block> WHITE_UNBREAKABLE_GLASS =
            REGISTER.register("white_unbreakable_glass",
                    () -> new GlassBlock(glassProps(MapColor.SNOW)));

    public static final RegistryObject<Item> BLACK_UNBREAKABLE_GLASS_ITEM = registerBlockItem(BLACK_UNBREAKABLE_GLASS);
    public static final RegistryObject<Item> WHITE_UNBREAKABLE_GLASS_ITEM = registerBlockItem(WHITE_UNBREAKABLE_GLASS);

    public static final RegistryObject<LiquidBlock> ABYSSAL_BLOOD = REGISTER.register("abyssal_blood",
            () -> new LiquidBlock(ModFluids.ABYSSAL_BLOOD, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .replaceable()
                    .noCollission()
                    .strength(100.0F)
                    .lightLevel(s -> 2)
                    .pushReaction(PushReaction.DESTROY)
                    .noLootTable()
                    .liquid()
                    .sound(SoundType.EMPTY)));

    public static final RegistryObject<Block> BLOODSTONE = stone("bloodstone");
    public static final RegistryObject<Block> POLISHED_BLOODSTONE = stone("polished_bloodstone");
    public static final RegistryObject<Block> BLOODSTONE_BRICKS = stone("bloodstone_bricks");
    public static final RegistryObject<Block> CRACKED_BLOODSTONE_BRICKS = stone("cracked_bloodstone_bricks");
    public static final RegistryObject<Block> CHISELED_BLOODSTONE = stone("chiseled_bloodstone");

    public static final RegistryObject<Block> BLOODSTONE_BRICK_STAIRS = REGISTER.register("bloodstone_brick_stairs",
            () -> new StairBlock(() -> BLOODSTONE_BRICKS.get().defaultBlockState(), stoneProps()));
    public static final RegistryObject<Block> BLOODSTONE_BRICK_SLAB = REGISTER.register("bloodstone_brick_slab",
            () -> new SlabBlock(stoneProps()));
    public static final RegistryObject<Block> BLOODSTONE_BRICK_WALL = REGISTER.register("bloodstone_brick_wall",
            () -> new WallBlock(stoneProps().forceSolidOn()));

    public static final RegistryObject<Block> COAGULATED_BLOOD = REGISTER.register("coagulated_blood",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.6F)
                    .speedFactor(0.45F)
                    .jumpFactor(0.6F)
                    .sound(SoundType.HONEY_BLOCK)));

    public static final RegistryObject<Block> VEIN_STEM = REGISTER.register("vein_stem",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_STEM)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.STEM)));

    public static final RegistryObject<Block> VEIN_WART_BLOCK = REGISTER.register("vein_wart_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.0F)
                    .sound(SoundType.WART_BLOCK)));

    public static final RegistryObject<Block> PULSING_VEIN = REGISTER.register("pulsing_vein",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.0F)
                    .sound(SoundType.SHROOMLIGHT)
                    .lightLevel(s -> 12)));

    public static final RegistryObject<Block> VEIN_SPROUTS = REGISTER.register("vein_sprouts",
            () -> new VeinSproutsBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .replaceable()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.ROOTS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> HEMORITE_ORE = REGISTER.register("hemorite_ore",
            () -> new DropExperienceBlock(stoneProps().strength(3.0F, 3.0F).sound(SoundType.NETHER_ORE),
                    UniformInt.of(1, 3)));

    public static final RegistryObject<Block> ICHORITE_ORE = REGISTER.register("ichorite_ore",
            () -> new DropExperienceBlock(stoneProps().strength(4.5F, 6.0F).sound(SoundType.NETHER_GOLD_ORE)
                    .lightLevel(s -> 5), UniformInt.of(3, 7)));

    public static final RegistryObject<Block> HEMORITE_BLOCK = REGISTER.register("hemorite_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> ABYSSAL_ALTAR = REGISTER.register("abyssal_altar",
            () -> new AbyssalAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 7)
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Block> BLOOD_OBELISK = REGISTER.register("blood_obelisk",
            () -> new BloodObeliskBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(4.0F, 6.0F)
                    .lightLevel(s -> s.getValue(BloodObeliskBlock.AWAKENED) ? 15 : 6)
                    .sound(SoundType.AMETHYST)
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<LiquidBlock> LIQUID_LIGHT = REGISTER.register("liquid_light",
            () -> new LiquidBlock(ModFluids.LIQUID_LIGHT, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .replaceable()
                    .noCollission()
                    .strength(100.0F)
                    .lightLevel(s -> 15)
                    .pushReaction(PushReaction.DESTROY)
                    .noLootTable()
                    .liquid()
                    .sound(SoundType.EMPTY)));

    public static final RegistryObject<Block> HALLOWED_MARBLE = marble("hallowed_marble");
    public static final RegistryObject<Block> POLISHED_HALLOWED_MARBLE = marble("polished_hallowed_marble");
    public static final RegistryObject<Block> HALLOWED_MARBLE_BRICKS = marble("hallowed_marble_bricks");
    public static final RegistryObject<Block> CHISELED_HALLOWED_MARBLE = marble("chiseled_hallowed_marble");
    public static final RegistryObject<Block> GILDED_HALLOWED_MARBLE = marble("gilded_hallowed_marble");

    public static final RegistryObject<Block> HALLOWED_MARBLE_BRICK_STAIRS = REGISTER.register("hallowed_marble_brick_stairs",
            () -> new StairBlock(() -> HALLOWED_MARBLE_BRICKS.get().defaultBlockState(), marbleProps()));
    public static final RegistryObject<Block> HALLOWED_MARBLE_BRICK_SLAB = REGISTER.register("hallowed_marble_brick_slab",
            () -> new SlabBlock(marbleProps()));
    public static final RegistryObject<Block> HALLOWED_MARBLE_BRICK_WALL = REGISTER.register("hallowed_marble_brick_wall",
            () -> new WallBlock(marbleProps().forceSolidOn()));

    public static final RegistryObject<Block> HALLOWED_TURF = REGISTER.register("hallowed_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.6F)
                    .sound(SoundType.MOSS)));

    public static final RegistryObject<Block> CLOUD = REGISTER.register("cloud",
            () -> new CloudBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.3F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false)
                    .isValidSpawn((s, l, p, e) -> false)));

    public static final RegistryObject<Block> CRYSTAL_STEM = REGISTER.register("crystal_stem",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 6)));

    public static final RegistryObject<Block> RADIANT_CRYSTAL = REGISTER.register("radiant_crystal",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(1.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(s -> 15)
                    .noOcclusion()
                    .isViewBlocking((s, l, p) -> false)));

    public static final RegistryObject<Block> FEATHERGRASS = REGISTER.register("feathergrass",
            () -> new CelestialPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .replaceable()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> SERAPHITE_ORE = REGISTER.register("seraphite_ore",
            () -> new DropExperienceBlock(marbleProps().strength(3.0F, 3.0F).sound(SoundType.AMETHYST), UniformInt.of(2, 4)));

    public static final RegistryObject<Block> AURELITE_ORE = REGISTER.register("aurelite_ore",
            () -> new DropExperienceBlock(marbleProps().strength(4.5F, 6.0F).sound(SoundType.AMETHYST)
                    .lightLevel(s -> 7), UniformInt.of(4, 8)));

    public static final RegistryObject<Block> SERAPHITE_BLOCK = REGISTER.register("seraphite_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .lightLevel(s -> 8)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> RELIQUARY_SEAL = REGISTER.register("reliquary_seal",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 9)
                    .sound(SoundType.AMETHYST)
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Block> CELESTIAL_ALTAR = REGISTER.register("celestial_altar",
            () -> new CelestialAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> 12)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));

    public static final RegistryObject<Item> HALLOWED_MARBLE_ITEM = registerBlockItem(HALLOWED_MARBLE);
    public static final RegistryObject<Item> CELESTIAL_ALTAR_ITEM = registerBlockItem(CELESTIAL_ALTAR);

    public static final RegistryObject<Block> SACRIFICIAL_PILLAR = REGISTER.register("sacrificial_pillar",
            () -> new SacrificialPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 5)
                    .noOcclusion()
                    .sound(SoundType.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> LIGHT_PRISM = REGISTER.register("light_prism",
            () -> new LightPrismBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(2.0F, 6.0F)
                    .lightLevel(s -> 9)
                    .noOcclusion()
                    .sound(SoundType.AMETHYST)));
    public static final RegistryObject<Item> SACRIFICIAL_PILLAR_ITEM = registerBlockItem(SACRIFICIAL_PILLAR);
    public static final RegistryObject<Item> LIGHT_PRISM_ITEM = registerBlockItem(LIGHT_PRISM);
    public static final RegistryObject<Item> POLISHED_HALLOWED_MARBLE_ITEM = registerBlockItem(POLISHED_HALLOWED_MARBLE);
    public static final RegistryObject<Item> HALLOWED_MARBLE_BRICKS_ITEM = registerBlockItem(HALLOWED_MARBLE_BRICKS);
    public static final RegistryObject<Item> CHISELED_HALLOWED_MARBLE_ITEM = registerBlockItem(CHISELED_HALLOWED_MARBLE);
    public static final RegistryObject<Item> GILDED_HALLOWED_MARBLE_ITEM = registerBlockItem(GILDED_HALLOWED_MARBLE);
    public static final RegistryObject<Item> HALLOWED_MARBLE_BRICK_STAIRS_ITEM = registerBlockItem(HALLOWED_MARBLE_BRICK_STAIRS);
    public static final RegistryObject<Item> HALLOWED_MARBLE_BRICK_SLAB_ITEM = registerBlockItem(HALLOWED_MARBLE_BRICK_SLAB);
    public static final RegistryObject<Item> HALLOWED_MARBLE_BRICK_WALL_ITEM = registerBlockItem(HALLOWED_MARBLE_BRICK_WALL);
    public static final RegistryObject<Item> HALLOWED_TURF_ITEM = registerBlockItem(HALLOWED_TURF);
    public static final RegistryObject<Item> CLOUD_ITEM = registerBlockItem(CLOUD);
    public static final RegistryObject<Item> CRYSTAL_STEM_ITEM = registerBlockItem(CRYSTAL_STEM);
    public static final RegistryObject<Item> RADIANT_CRYSTAL_ITEM = registerBlockItem(RADIANT_CRYSTAL);
    public static final RegistryObject<Item> FEATHERGRASS_ITEM = registerBlockItem(FEATHERGRASS);
    public static final RegistryObject<Item> SERAPHITE_ORE_ITEM = registerBlockItem(SERAPHITE_ORE);
    public static final RegistryObject<Item> AURELITE_ORE_ITEM = registerBlockItem(AURELITE_ORE);
    public static final RegistryObject<Item> SERAPHITE_BLOCK_ITEM = registerBlockItem(SERAPHITE_BLOCK);

    private static RegistryObject<Block> marble(String name) {
        return REGISTER.register(name, () -> new Block(marbleProps()));
    }

    private static BlockBehaviour.Properties marbleProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.8F, 6.0F)
                .sound(SoundType.CALCITE);
    }

    public static final RegistryObject<Item> BLOODSTONE_ITEM = registerBlockItem(BLOODSTONE);
    public static final RegistryObject<Item> ABYSSAL_ALTAR_ITEM = registerBlockItem(ABYSSAL_ALTAR);
    public static final RegistryObject<Item> BLOOD_OBELISK_ITEM = registerBlockItem(BLOOD_OBELISK);
    public static final RegistryObject<Item> POLISHED_BLOODSTONE_ITEM = registerBlockItem(POLISHED_BLOODSTONE);
    public static final RegistryObject<Item> BLOODSTONE_BRICKS_ITEM = registerBlockItem(BLOODSTONE_BRICKS);
    public static final RegistryObject<Item> CRACKED_BLOODSTONE_BRICKS_ITEM = registerBlockItem(CRACKED_BLOODSTONE_BRICKS);
    public static final RegistryObject<Item> CHISELED_BLOODSTONE_ITEM = registerBlockItem(CHISELED_BLOODSTONE);
    public static final RegistryObject<Item> BLOODSTONE_BRICK_STAIRS_ITEM = registerBlockItem(BLOODSTONE_BRICK_STAIRS);
    public static final RegistryObject<Item> BLOODSTONE_BRICK_SLAB_ITEM = registerBlockItem(BLOODSTONE_BRICK_SLAB);
    public static final RegistryObject<Item> BLOODSTONE_BRICK_WALL_ITEM = registerBlockItem(BLOODSTONE_BRICK_WALL);
    public static final RegistryObject<Item> COAGULATED_BLOOD_ITEM = registerBlockItem(COAGULATED_BLOOD);
    public static final RegistryObject<Item> VEIN_STEM_ITEM = registerBlockItem(VEIN_STEM);
    public static final RegistryObject<Item> VEIN_WART_BLOCK_ITEM = registerBlockItem(VEIN_WART_BLOCK);
    public static final RegistryObject<Item> PULSING_VEIN_ITEM = registerBlockItem(PULSING_VEIN);
    public static final RegistryObject<Item> VEIN_SPROUTS_ITEM = registerBlockItem(VEIN_SPROUTS);
    public static final RegistryObject<Item> HEMORITE_ORE_ITEM = registerBlockItem(HEMORITE_ORE);
    public static final RegistryObject<Item> ICHORITE_ORE_ITEM = registerBlockItem(ICHORITE_ORE);
    public static final RegistryObject<Item> HEMORITE_BLOCK_ITEM = registerBlockItem(HEMORITE_BLOCK);

    private static RegistryObject<Block> stone(String name) {
        return REGISTER.register(name, () -> new Block(stoneProps()));
    }

    private static BlockBehaviour.Properties stoneProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.CRIMSON_NYLIUM)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.8F, 6.0F)
                .sound(SoundType.DEEPSLATE_BRICKS);
    }

    private static BlockBehaviour.Properties glassProps(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(-1.0F, 3600000.0F)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK)
                .isValidSpawn((s, l, p, e) -> false)
                .isRedstoneConductor((s, l, p) -> false)
                .isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p) -> false);
    }

    private static RegistryObject<Item> registerBlockItem(RegistryObject<Block> block) {
        return ModItems.REGISTER.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private ModBlocks() {}
}
