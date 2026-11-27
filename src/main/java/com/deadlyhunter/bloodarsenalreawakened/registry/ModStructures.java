package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.BlackVoidPiece;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.BlackVoidStructure;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.SleeperCryptPiece;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.SleeperCryptStructure;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.WhiteDayPiece;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.WhiteDayStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, BARMain.MOD_ID);
    public static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, BARMain.MOD_ID);

    public static final RegistryObject<StructureType<BlackVoidStructure>> BLACK_VOID_STRUCTURE =
            TYPES.register("black_void_structure", () -> () -> BlackVoidStructure.CODEC);

    public static final RegistryObject<StructurePieceType> BLACK_VOID_PIECE =
            PIECES.register("black_void_piece", () -> (StructurePieceType.ContextlessType) BlackVoidPiece::new);

    public static final RegistryObject<StructureType<WhiteDayStructure>> WHITE_DAY_STRUCTURE =
            TYPES.register("white_day_structure", () -> () -> WhiteDayStructure.CODEC);

    public static final RegistryObject<StructurePieceType> WHITE_DAY_PIECE =
            PIECES.register("white_day_piece", () -> (StructurePieceType.ContextlessType) WhiteDayPiece::new);

    public static final RegistryObject<StructureType<SleeperCryptStructure>> SLEEPER_CRYPT =
            TYPES.register("sleeper_crypt", () -> () -> SleeperCryptStructure.CODEC);

    public static final RegistryObject<StructurePieceType> SLEEPER_CRYPT_PIECE =
            PIECES.register("sleeper_crypt_piece", () -> (StructurePieceType.ContextlessType) SleeperCryptPiece::new);

    private ModStructures() {}
}
