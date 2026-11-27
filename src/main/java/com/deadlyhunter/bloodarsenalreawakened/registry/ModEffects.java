package com.deadlyhunter.bloodarsenalreawakened.registry;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.effect.AscensionEffect;
import com.deadlyhunter.bloodarsenalreawakened.effect.BleedingEffect;
import com.deadlyhunter.bloodarsenalreawakened.effect.BloodRageEffect;
import com.deadlyhunter.bloodarsenalreawakened.effect.LightWardEffect;
import com.deadlyhunter.bloodarsenalreawakened.effect.PurificationEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, BARMain.MOD_ID);

    public static final RegistryObject<MobEffect> ASCENSION =
            EFFECTS.register("ascension", AscensionEffect::new);

    public static final RegistryObject<MobEffect> BLEEDING =
            EFFECTS.register("bleeding", BleedingEffect::new);

    public static final RegistryObject<MobEffect> BLOOD_RAGE =
            EFFECTS.register("blood_rage", BloodRageEffect::new);

    public static final RegistryObject<MobEffect> PURIFICATION =
            EFFECTS.register("purification", PurificationEffect::new);

    public static final RegistryObject<MobEffect> LIGHT_WARD =
            EFFECTS.register("light_ward", LightWardEffect::new);

    private ModEffects() {}
}
