package com.deadlyhunter.bloodarsenalreawakened.client.book;

import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.entity.AscensionRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.entity.SacrificialRitualEntity;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import com.deadlyhunter.bloodarsenalreawakened.recipe.CountedIngredient;
import com.deadlyhunter.bloodarsenalreawakened.recipe.GroundRitualRecipe;
import com.deadlyhunter.bloodarsenalreawakened.recipe.RitualRecipes;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModBlocks;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.RegistryObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class BloodGuide {
    public static final String TITLE = "Tome of Forbidden Vitality";
    public static final String SUBTITLE = "Blood Arsenal Reawakened";
    private static final int ARCHMAGE_CAPACITY = 10_000_000;

    private static List<BookCategory> cached;

    private BloodGuide() {
    }

    public static List<BookCategory> categories() {
        if (cached == null) {
            cached = build();
            GuideLocks.apply(cached);
        }
        return cached;
    }

    public static void invalidate() {
        cached = null;
    }

    private static <T> T cfg(ForgeConfigSpec.ConfigValue<T> value) {
        return SyncedConfig.get(value);
    }

    private static String num(int value) {
        return NumberFormat.getInstance(Locale.US).format(value);
    }

    private static String seconds(int ticks) {
        double s = ticks / 20.0D;
        if (s >= 60.0D) {
            long minutes = Math.round(s / 60.0D);
            return minutes + (minutes == 1 ? " minute" : " minutes");
        }
        long whole = Math.round(s);
        return whole + (whole == 1 ? " second" : " seconds");
    }

    private static ItemStack stack(net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> item) {
        return new ItemStack(item.get());
    }

    private static ItemStack stack(net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> item, int count) {
        return new ItemStack(item.get(), count);
    }

    private static BookEntry entry(String name, ItemStack icon, List<BookPage> extra, BookPage... pages) {
        List<BookPage> all = new ArrayList<>(List.of(pages));
        all.addAll(extra);
        return new BookEntry(name, icon, all);
    }

    @SafeVarargs
    private static List<BookPage> recipes(RegistryObject<Item>... outputs) {
        List<BookPage> pages = new ArrayList<>();
        for (RegistryObject<Item> output : outputs) {
            String name = new ItemStack(output.get()).getHoverName().getString();
            for (BookRecipes.View view : BookRecipes.producing(output.get())) {
                pages.add(BookPage.recipe(name, recipeText(view), view));
            }
            for (GroundRitualRecipe recipe : BookRecipes.ritualsProducing(output.get())) {
                pages.add(BookPage.offering(name, ritualText(recipe), ritualItems(recipe, catalystOf(recipe))));
            }
        }
        return pages;
    }

    private static List<BookPage> uses(RegistryObject<Item> input) {
        List<BookPage> pages = new ArrayList<>();
        for (BookRecipes.View view : BookRecipes.using(input.get())) {
            pages.add(BookPage.recipe(view.output().getHoverName().getString(), recipeText(view), view));
        }
        return pages;
    }

    private static String ritualText(GroundRitualRecipe recipe) {
        String catalyst = catalystOf(recipe).isEmpty() ? "" : catalystOf(recipe).getHoverName().getString();
        return switch (recipe.ritual()) {
            case RitualRecipes.SOUL_ANCHOR_FORGE -> "§7Forged by a planted §6Soul Anchor§7. Drop these beside it and stand back.";
            case RitualRecipes.CRIMSON_HEART, RitualRecipes.SANGUINE_HEART, RitualRecipes.ASCENSION_HEART ->
                    "§7Drop these, then hold the §6" + catalyst + "§7 and sneak-right-click.";
            default -> "§7Drop these, then hold the §6" + catalyst + "§7 and sneak-right-click. The Great Rituals chapter has the rest.";
        };
    }

    private static ItemStack catalystOf(GroundRitualRecipe recipe) {
        return recipe.hasCatalyst() && recipe.catalyst().getItems().length > 0
                ? recipe.catalyst().getItems()[0].copy() : ItemStack.EMPTY;
    }

    private static String recipeText(BookRecipes.View view) {
        return switch (view.kind()) {
            case ALTAR -> "§7Lay the offering in a §6Blood Altar§7 of tier §6" + roman(view.tier()) +
                    "§7 or higher and let it drink §c" + num(view.lp()) + " LP§7.";
            case ARRAY -> "§7Draw an §6alchemy array§7 with Arcane Ashes. Give it the first item, then the second.";
            case CRAFTING -> "§7Shaped at an ordinary §6crafting table§7.";
        };
    }

    private static BookPage ritual(String ritual, String title, String body) {
        List<GroundRitualRecipe> recipes = BookRecipes.rituals(ritual);
        if (recipes.isEmpty()) {
            return BookPage.titled(title, "§8This rite has been removed from this world.");
        }
        GroundRitualRecipe recipe = recipes.get(0);
        ItemStack catalyst = recipe.hasCatalyst() && recipe.catalyst().getItems().length > 0
                ? recipe.catalyst().getItems()[0].copy() : ItemStack.EMPTY;
        String catalystName = catalyst.isEmpty() ? "catalyst" : catalyst.getHoverName().getString();
        return BookPage.offering(title, body.replace("{catalyst}", catalystName), ritualItems(recipe, catalyst));
    }

    private static List<BookPage> forgePages() {
        List<BookPage> pages = new ArrayList<>();
        for (GroundRitualRecipe recipe : BookRecipes.rituals(RitualRecipes.SOUL_ANCHOR_FORGE)) {
            pages.add(BookPage.offering(recipe.result().getHoverName().getString(),
                    "§7Drop these beside a planted Soul Anchor.", ritualItems(recipe, ItemStack.EMPTY)));
        }
        if (pages.isEmpty()) {
            pages.add(BookPage.titled("Forgings", "§8The anchor forges nothing on this world."));
        }
        return pages;
    }

    private static ItemStack[] ritualItems(GroundRitualRecipe recipe, ItemStack catalyst) {
        List<ItemStack> items = new ArrayList<>();
        for (CountedIngredient offering : recipe.offerings()) {
            ItemStack shown = offering.display();
            if (!shown.isEmpty()) items.add(shown);
        }
        if (!catalyst.isEmpty()) items.add(catalyst);
        return items.toArray(new ItemStack[0]);
    }

    @SafeVarargs
    private static List<BookPage> join(List<BookPage>... parts) {
        List<BookPage> all = new ArrayList<>();
        for (List<BookPage> part : parts) all.addAll(part);
        return all;
    }

    private static String capitalise(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static List<BookCategory> build() {
        List<BookCategory> list = new ArrayList<>();
        list.add(beginnings());
        list.add(sigils());
        list.add(hearts());
        list.add(armoury());
        list.add(protection());
        list.add(greatRituals());
        list.add(trials());
        list.add(spoils());
        return List.copyOf(list);
    }

    private static BookCategory beginnings() {
        return new BookCategory("Beginnings",
                "Where the arsenal starts, and what it will cost you.",
                stack(ModItems.BLOOD_GUIDE_BOOK),

                entry("The Reawakening", stack(ModItems.BLOOD_GUIDE_BOOK), recipes(ModItems.BLOOD_GUIDE_BOOK),
                        BookPage.text("§7Blood Magic taught you that power has a price and that the price is paid in §cblood§7.§r\n\n" +
                                "This arsenal takes that lesson further than the altar ever intended. Nothing here is crafted at a bench and forgotten. Everything is §cchannelled§7, §cfed§7, or §cbought with something living§7."),
                        BookPage.titled("How to read this tome",
                                "§7Pick a chapter on the left. Each entry runs across several pages; use the arrows below to turn them.§r\n\n" +
                                        "Where a rite needs offerings, they are shown as §6items with counts§7. Hover any of them to read its name.§r\n\n" +
                                        "Every number in this book is read live from your §6configuration§7. If your server changed a price, the page changes with it."),
                        BookPage.titled("The soul network",
                                "§7Everything in this mod draws on the same §cLife Essence§7 pool that Blood Magic gave you.§r\n\n" +
                                        "Two things matter. Your §6current essence§7 is what you can spend right now. Your §6Blood Orb tier§7 caps how much the network will hold, and how much any single harvest can put back into it.§r\n\n" +
                                        "Sigils that syphon per second will drain a small network in moments. Build the orb before you build the arsenal."),
                        BookPage.titled("Bound to you",
                                "§7Every sigil in this arsenal is §6bound§7 the first time it is used. From then on it draws on its §cowner's§7 network, no matter whose hand it is in.§r\n\n" +
                                        "Lend a sigil to a friend and you are paying for their flight. The owner's name is written on the sigil.")),

                new BookEntry("First Steps", stack(ModItems.ENDER_SIGIL),
                        BookPage.text("§7Three things are worth having before anything else here becomes interesting.§r\n\n" +
                                "§6An Ender Sigil.§7 Cheap, constant, and it keeps your Ender Chest a right-click away.§r\n\n" +
                                "§6A Totem of Blood Shielding.§7 One free death, from anywhere in the pack.§r\n\n" +
                                "§6A Crimson Heart.§7 The first permanent heart, and the gateway to the other two."),
                        BookPage.offering("Reagents",
                                "§7Most sigils begin as a §6reagent§7, bound on a Blood Magic alchemy array. The reagent is inert on its own; it is the shape the sigil is poured into.",
                                stack(ModItems.REAGENT_FLIGHT), stack(ModItems.REAGENT_ENDER),
                                stack(ModItems.REAGENT_LIGHTNING), stack(ModItems.REAGENT_BLOODLUST),
                                stack(ModItems.REAGENT_DECAY), stack(ModItems.REAGENT_DIVINITY_UNAWAKENED))));
    }

    private static BookCategory sigils() {
        return new BookCategory("Sigils",
                "Bound will, spent essence, repeatable power.",
                stack(ModItems.DIVINITY_SIGIL),

                entry("Ender Sigil", stack(ModItems.ENDER_SIGIL), recipes(ModItems.REAGENT_ENDER, ModItems.ENDER_SIGIL),
                        BookPage.text("§7The quietest sigil in the arsenal, and the one you will use most.§r\n\n" +
                                "§7Hold it and a §5ring§7 shows where you will land, up to " + Math.round(cfg(Config.ENDER_RANGE)) + " blocks away. §6Right-click§7 to blink there.§r\n\n" +
                                "You leave an §5echo§7 behind for " + cfg(Config.ENDER_ECHO_SECONDS) + " seconds - whatever was hunting you turns on it instead.§r\n\n" +
                                "§6Shift-right-click§7 to open your Ender Chest wherever you stand."),
                        BookPage.titled("Cost",
                                "§7Teleport: §c" + num(cfg(Config.ENDER_TELEPORT)) + " LP§7.\n" +
                                        "Ender Chest: §c" + num(cfg(Config.ENDER_CHEST)) + " LP§7.§r\n\n" +
                                        "The blink always looks for open air above the target, so you will not be pushed into stone.")),

                entry("Lightning Sigil", stack(ModItems.LIGHTNING_SIGIL), recipes(ModItems.REAGENT_LIGHTNING, ModItems.LIGHTNING_SIGIL),
                        BookPage.text("§7A storm on a leash.§r\n\n" +
                                "§6Hold right-click§7 to charge it - the sparks grow with every level, up to " + cfg(Config.LIGHTNING_MAX_LEVEL) + ".§r\n\n" +
                                "§6Release§7 and lightning strikes what you look at, then §bleaps§7 from foe to foe - one leap per level, up to " +
                                Math.round(cfg(Config.LIGHTNING_CHAIN_RANGE)) + " blocks each."),
                        BookPage.titled("Cost",
                                "§7The price climbs sharply: §c" + num(cfg(Config.LIGHTNING_BASE)) + " LP x level squared§7.§r\n\n" +
                                        "At level 1 that is §c" + num(cfg(Config.LIGHTNING_BASE)) + " LP§7. At level " + cfg(Config.LIGHTNING_MAX_LEVEL) + " it is §c" +
                                        num(cfg(Config.LIGHTNING_BASE) * cfg(Config.LIGHTNING_MAX_LEVEL) * cfg(Config.LIGHTNING_MAX_LEVEL)) + " LP§7.§r\n\n" +
                                        "§7With no foe in your sights the charge fizzles out and costs nothing.")),

                entry("Sigil of Decayed Blood", stack(ModItems.SIGIL_OF_DECAYED_BLOOD), recipes(ModItems.REAGENT_DECAY, ModItems.SIGIL_OF_DECAYED_BLOOD),
                        BookPage.text("§7A thread tied between here and somewhere you would rather be.§r\n\n" +
                                "§6Shift-right-click§7 to store your position and dimension in the sigil.§r\n\n" +
                                "§6Hold right-click§7 and you crumble into ash over " + seconds(cfg(Config.DECAYED_CHANNEL_TICKS)) + " - then you are pulled back, across dimensions if need be.§r\n\n" +
                                "§cAny hit breaks the decay.§7 While you hold the sigil, a column of ash marks the stored place."),
                        BookPage.titled("Cost",
                                "§7Storing: §c" + num(cfg(Config.DECAYED_SAVE)) + " LP§7.\n" +
                                        "Returning: §c" + num(cfg(Config.DECAYED_TELEPORT)) + " LP§7.§r\n\n" +
                                        "The location lives in the sigil itself. Give the sigil away and you give the door away with it.")),

                entry("Sigil of the Bloodmoon", stack(ModItems.SIGIL_OF_THE_BLOODMOON), recipes(ModItems.SIGIL_OF_THE_BLOODMOON),
                        BookPage.text("§7When the blood of the earth touches the sky, the light gives way to eternal night.§r\n\n" +
                                "§6Hold it up§7. By day the sky is dragged down into night - and that night is a §cBlood Moon§7.§r\n\n" +
                                "By night it calls the sun back and ends the Blood Moon."),
                        BookPage.titled("The Blood Moon",
                                "§7The fog turns red and monsters come §cstronger and in greater numbers§7.§r\n\n" +
                                        "Every monster you kill under it feeds §a" + num(cfg(Config.BLOODMOON_KILL_LP)) + " LP§7 into your network.§r\n\n" +
                                        "It lasts until the sun rises."),
                        BookPage.titled("A warning",
                                "§7This is not your private night. The sky belongs to §ceveryone§7 sharing the world with you.§r\n\n" +
                                        "Cost: §c" + num(cfg(Config.BLOODMOON_COST)) + " LP§7, then a cooldown of " + seconds(cfg(Config.BLOODMOON_COOLDOWN)) + ".")),

                entry("Flight Sigil", stack(ModItems.FLIGHT_SIGIL), recipes(ModItems.REAGENT_FLIGHT, ModItems.FLIGHT_SIGIL),
                        BookPage.text("§7Right-click to light it and the ground lets go of you - on §cwings of blood§7.§r\n\n" +
                                "It works from anywhere in your inventory. While flying, §6right-click§7 to §cdash§7 forward (§c" + num(cfg(Config.FLIGHT_DASH_LP)) +
                                " LP§7); §6sneak-right-click§7 to put it out.§r\n\n" +
                                "Drop from high enough and you land with a §cshockwave§7."),
                        BookPage.titled("Cost",
                                "§7§c" + num(cfg(Config.FLIGHT_PER_TICK) * 20) + " LP per second§7, drained for as long as it burns. You need at least §c" +
                                        num(cfg(Config.FLIGHT_MIN_ACTIVATION)) + " LP§7 to light it at all.§r\n\n" +
                                        "When the network runs dry the sigil switches itself off and §cthe sky stops holding you§7. Watch your altitude.")),

                entry("Bloodlust Sigil", stack(ModItems.BLOODLUST_SIGIL), recipes(ModItems.REAGENT_BLOODLUST, ModItems.BLOODLUST_SIGIL),
                        BookPage.text("§7" + capitalise(seconds(cfg(Config.BLOODLUST_POWER_TICKS))) + " of glory, " +
                                seconds(cfg(Config.BLOODLUST_CRASH_TICKS)) + " of ruin, then a long silence.§r\n\n" +
                                "There is no off switch. Once you right-click it, all three phases happen.§r\n\n" +
                                "§cEvery kill in the power phase feeds the rage§7 - it lasts " + seconds(cfg(Config.BLOODLUST_KILL_EXTEND_TICKS)) +
                                " longer, and so does the crash that follows."),
                        BookPage.titled("The three phases",
                                "§6Power§7 - " + seconds(cfg(Config.BLOODLUST_POWER_TICKS)) + " of "
                                        + effectList(cfg(Config.BLOODLUST_STRENGTH_LEVEL), "Strength",
                                        cfg(Config.BLOODLUST_RESISTANCE_LEVEL), "Resistance",
                                        cfg(Config.BLOODLUST_REGEN_LEVEL), "Regeneration",
                                        cfg(Config.BLOODLUST_SPEED_LEVEL), "Speed",
                                        cfg(Config.BLOODLUST_JUMP_LEVEL), "Jump Boost") +
                                        (cfg(Config.BLOODLUST_SATURATION) ? " and Saturation" : "") + ", all at once.§r\n\n" +
                                        "§5Crash§7 - " + seconds(cfg(Config.BLOODLUST_CRASH_TICKS)) + " of "
                                        + effectList(cfg(Config.BLOODLUST_WEAKNESS_LEVEL), "Weakness",
                                        cfg(Config.BLOODLUST_SLOWNESS_LEVEL), "Slowness",
                                        cfg(Config.BLOODLUST_FATIGUE_LEVEL), "Mining Fatigue") +
                                        ". Do not spend it in a fight.§r\n\n" +
                                        "§8Rest§7 - " + seconds(cfg(Config.BLOODLUST_COOLDOWN_TICKS)) + " before the sigil will answer again."),
                        BookPage.titled("Cost",
                                "§7§c" + num(cfg(Config.BLOODLUST_ACTIVATION)) + " LP§7 up front, and nothing after. The rest of the price is paid with your body.§r\n\n" +
                                        "§7Dying clears all three phases at once. It is an expensive way to skip the crash.")),

                new BookEntry("Divinity Sigil", stack(ModItems.DIVINITY_SIGIL),
                        BookPage.text("§7To hold the Divinity Sigil is to step outside the rules the rest of the world plays by.§r\n\n" +
                                "While it is lit, §charm does not reach you§7 and a §6halo§7 burns above your head.§r\n\n" +
                                "Every blow it swallows charges it. After §6" + Math.round(cfg(Config.DIVINITY_BURST_CHARGE)) +
                                " damage§7 it bursts into light and hurls everything around you away.§r\n\n" +
                                "§8But godhood is rented, not owned.§r"),
                        BookPage.titled("The price", divinityPricePage()),
                        BookPage.titled("Where it ends",
                                "§7The moment your network cannot pay the upkeep, the sigil §cgoes out§7 - and the next blow finds you as mortal as anyone.§r\n\n" +
                                        "A single blow heavier than " + Math.round(cfg(Config.DIVINITY_MAX_ABSORBED_PER_HIT)) + " damage passes through regardless.§r\n\n" +
                                        "And no sigil has ever stopped the §8void§7, or a word spoken by one who shapes the world."),
                        BookPage.titled("How to get one",
                                "§7You do not craft it. It is what the §6Apotheosis§7 leaves behind, and the Apotheosis is the last thing this tome describes.")));
    }

    private static BookCategory hearts() {
        double per = cfg(Config.HEART_HEALTH_PER);
        int crimsonMax = cfg(Config.CRIMSON_MAX_USES);
        int sanguineMax = cfg(Config.SANGUINE_MAX_USES);
        int ascensionMax = cfg(Config.ASCENSION_MAX_USES);
        int total = (int) Math.round((crimsonMax + sanguineMax + ascensionMax) * per / 2.0D);
        int lifesteal = (int) Math.round(cfg(Config.SANGUINE_LIFESTEAL_PER_HEART) * 100);

        return new BookCategory("Hearts",
                "Permanent flesh, bought with rites.",
                stack(ModItems.CRIMSON_HEART),

                new BookEntry("On Eating Hearts", stack(ModItems.SANGUINE_HEART),
                        BookPage.text("§7A heart is not a potion. What it gives, it gives §cpermanently§7, and it survives your death.§r\n\n" +
                                "Each heart grants §6" + trimNumber(per / 2.0D) + " heart" + (per == 2.0D ? "" : "s") + "§7 of maximum health - and each kind carries a gift of its own."),
                        BookPage.titled("The ceiling",
                                "§7You may eat §6" + crimsonMax + " Crimson§7, §6" + sanguineMax + " Sanguine§7 and §6" + ascensionMax +
                                        " Ascension§7 hearts - §6" + total + " extra hearts§7 in all.§r\n\n" +
                                        "§cDo not be greedy.§7 Try to eat past the limit and the heart takes " +
                                        cfg(Config.HEART_OVEREAT_DAMAGE) + " damage out of you instead of giving anything back."),
                        BookPage.titled("How the rites work",
                                "§61.§7 Drop the offerings on the ground around you.\n" +
                                        "§62.§7 Hold the catalyst and §6sneak-right-click§7.§r\n\n" +
                                        "A circle opens in front of you and a heart begins to form above it. §cStay near the circle§7 - wander off and it collapses.§r\n\n" +
                                        "A collapsed rite §ahands your offerings straight back§7. You only lose the essence already spent.")),

                new BookEntry("Rite of the Beating Core", stack(ModItems.CRIMSON_HEART),
                        BookPage.text("§7The first heart is not made. It is §ctaught to beat§7 - and you are the one who keeps the rhythm."),
                        ritual(RitualRecipes.CRIMSON_HEART, "Offerings",
                                "§7Drop these on the ground, then hold a §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("Keep the beat",
                                "§7A ring closes in on the heart. When it meets the small inner ring and flashes white, §6sneak§7.§r\n\n" +
                                        "Hit the beat and your blood feeds the heart. Miss it - or sneak out of time - and the heart §ctears the blood out of you§7.§r\n\n" +
                                        "Three phases, each faster than the last. Miss more than §c" + cfg(Config.CRIMSON_RITUAL_MAX_MISSES) + "§7 times and the heart rejects you."),
                        BookPage.titled("Cost and gift",
                                "§7Cost: §c" + num(cfg(Config.CRIMSON_RITUAL_LP)) + " LP§7, drawn beat by beat.§r\n\n" +
                                        "The rite will hurt you, but it will never be the thing that kills you.§r\n\n" +
                                        "§6Gift:§7 one more heart. Nothing else - it is the foundation the others are built on.")),

                new BookEntry("Rite of the Stolen Pulse", stack(ModItems.SANGUINE_HEART),
                        BookPage.text("§7The second heart is grown from every pulse around it - and something down there wants it more than you do."),
                        ritual(RitualRecipes.SANGUINE_HEART, "Offerings",
                                "§7Drop these, then hold a §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("The thief",
                                "§7When the heart is full it is §ctorn apart§7, and a §cPulse Thief§7 flees with it.§r\n\n" +
                                        "You have §c" + cfg(Config.SANGUINE_THIEF_SECONDS) + " seconds§7. Follow the blood trail and the heartbeat. It drinks from every creature it passes to heal, and it dashes when you get close.§r\n\n" +
                                        "Kill it and the heart is yours. Let it go and it sinks into the earth - with your heart."),
                        BookPage.titled("Cost and gift",
                                "§7Cost: §c" + num(cfg(Config.SANGUINE_RITUAL_LP)) + " LP§7 while the heart grows.§r\n\n" +
                                        "§6Gift:§7 one more heart, and §c" + lifesteal + "% lifesteal§7 on every blow you land - per Sanguine Heart eaten.")),

                new BookEntry("Rite of the Crowned Sky", stack(ModItems.HEART_OF_ASCENSION),
                        BookPage.text("§7The third heart is charged by the storm itself - and you are the lightning rod.§r\n\n" +
                                "It needs the §cEssence of Torment§7, torn from the Risen Devil. Only this heart opens the way to the White Day."),
                        ritual(RitualRecipes.ASCENSION_HEART, "Offerings",
                                "§7Drop these under open sky in a thunderstorm, then hold the §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("Catch the lightning",
                                "§7Golden rings mark where the next bolt will fall. §6Stand in them§7 when it lands.§r\n\n" +
                                        "Every bolt you catch charges the heart - and burns you a little. Every bolt you miss drains a charge away.§r\n\n" +
                                        "§6" + cfg(Config.ASCENSION_RITUAL_CHARGES) + " charges§7 crown the heart. The storm only has §c" +
                                        cfg(Config.ASCENSION_RITUAL_MAX_STRIKES) + " bolts§7 to give."),
                        BookPage.titled("Cost and gift",
                                "§7Cost: §c" + num(cfg(Config.ASCENSION_RITUAL_LP)) + " LP§7, charge by charge.§r\n\n" +
                                        "§6Gift:§7 one more heart, and a §6lightning shield§7: a killing blow becomes a storm around you instead. " +
                                        "It returns after " + cfg(Config.ASCENSION_SHIELD_COOLDOWN) + " seconds, divided by the Ascension hearts you have eaten.")));
    }

    private static BookCategory armoury() {
        return new BookCategory("Armoury",
                "What you wear and what you swing.",
                stack(ModItems.BREASTPLATE_OF_FURY),

                entry("Blood Transcendence", stack(ModItems.BREASTPLATE_OF_FURY),
                        recipes(ModItems.HELM_OF_BLOODSIGHT, ModItems.BREASTPLATE_OF_FURY, ModItems.HUNTERS_GREAVES, ModItems.BOOTS_OF_THE_FROSTBLOOD),
                        BookPage.text("§7Four pieces of netherite, drowned in the Soul Anchor's rite and pulled back out as something else.§r\n\n" +
                                "The set never breaks, never needs repair, and still takes enchantments."),
                        BookPage.offering("The set",
                                "§7Each piece is forged separately, and each one needs the full offering again.",
                                stack(ModItems.HELM_OF_BLOODSIGHT), stack(ModItems.BREASTPLATE_OF_FURY),
                                stack(ModItems.HUNTERS_GREAVES), stack(ModItems.BOOTS_OF_THE_FROSTBLOOD)),
                        BookPage.titled("Worn alone",
                                "§7§6Helm of Bloodsight§7 - Night Vision.\n" +
                                        "§6Breastplate of Fury§7 - Haste " + roman(cfg(Config.ARMOR_CHEST_HASTE_LEVEL)) + ".\n" +
                                        "§6Hunter's Greaves§7 - Speed " + roman(cfg(Config.ARMOR_LEGS_SPEED_LEVEL)) + ".\n" +
                                        "§6Boots of the Frostblood§7 - the water freezes under you."),
                        BookPage.titled("Worn together",
                                "§7All four at once adds:§r\n\n" +
                                        effectLine("Strength", cfg(Config.ARMOR_STRENGTH_LEVEL)) +
                                        effectLine("Regeneration", cfg(Config.ARMOR_REGEN_LEVEL)) +
                                        effectLine("Resistance", cfg(Config.ARMOR_RESISTANCE_LEVEL)) +
                                        (cfg(Config.ARMOR_LIFESTEAL) > 0.0D
                                                ? "§cLifesteal " + Math.round(cfg(Config.ARMOR_LIFESTEAL) * 100.0D) + "%\n" : "") +
                                        (cfg(Config.ARMOR_FIRE_RES) ? "§7Fire Resistance\n" : "") +
                                        (cfg(Config.ARMOR_SATURATION) ? "§7Saturation\n" : "") +
                                        (cfg(Config.ARMOR_WATER_BREATHING) ? "§7Water Breathing\n" : "") +
                                        (cfg(Config.ARMOR_NEGATES_FALL) ? "§7No fall damage\n" : "")),
                        BookPage.titled("The price", armourPricePage())),

                entry("Blood-Bound Executioner", stack(ModItems.BLOOD_BOUND_EXECUTIONER), recipes(ModItems.BLOOD_BOUND_EXECUTIONER),
                        BookPage.text("§7A headsman's blade, drowned with a §6Bleeding Dragon's Eye§7 and a sentient sword.§r\n\n" +
                                "It is slow and it is heavy. Every blow it lands is a §csentence§7."),
                        BookPage.titled("Blood marks",
                                "§7Every full-strength blow brands the target with a §cblood mark§7. You can see them circle above its head.§r\n\n" +
                                        "At §c" + cfg(Config.EXECUTIONER_MARKS) + " marks§7 the verdict falls: a giant blade drops from the sky onto the condemned.§r\n\n" +
                                        "§8Marks fade after " + cfg(Config.EXECUTIONER_MARK_SECONDS) + " seconds without a new blow.§r"),
                        BookPage.titled("The guillotine",
                                "§7The falling blade deals §c" + Math.round(cfg(Config.GUILLOTINE_DAMAGE)) + " damage§7 plus §c" +
                                        Math.round(cfg(Config.GUILLOTINE_MISSING_HEALTH) * 100) + "%§7 of the health the target has already lost.§r\n\n" +
                                        "Kill with it and you are paid §a" + num(cfg(Config.EXECUTE_LP_GAIN)) + " LP§7.§r\n\n" +
                                        "§8Bosses feel it too - but their lost health only counts up to " + Math.round(cfg(Config.GUILLOTINE_BOSS_MISSING_CAP)) + ".§r"),
                        BookPage.titled("Calling the verdict",
                                "§7§6Right-click§7 a target up to " + Math.round(cfg(Config.GUILLOTINE_CALL_RANGE)) + " blocks away to call the blade down at once.§r\n\n" +
                                        "Every mark already on it makes the blade §c" + Math.round(cfg(Config.GUILLOTINE_MARK_BONUS) * 100) + "% heavier§7.§r\n\n" +
                                        "It costs you §c" + trimNumber(cfg(Config.GUILLOTINE_CALL_HEALTH)) + " health§7 and " + seconds(cfg(Config.GUILLOTINE_CALL_COOLDOWN)) + " of cooldown.")),

                entry("Sanguine Scythe", stack(ModItems.SANGUINE_SCYTHE), recipes(ModItems.SANGUINE_SCYTHE),
                        BookPage.text("§7A sentient scythe, drowned with an §6Essence of Decay§7.§r\n\n" +
                                "Where the Executioner judges one, the scythe §oharvests§r§7 many."),
                        BookPage.titled("Reaping",
                                "§7Every full-strength swing cuts through §call enemies in a wide arc§7 in front of you, and everything it cuts §cbleeds§7.§r\n\n" +
                                        "Bleeding stacks up to " + cfg(Config.BLEED_MAX_STACKS) + " times and lasts " + cfg(Config.BLEED_SECONDS) + " seconds."),
                        BookPage.titled("The harvest",
                                "§7Whatever dies while bleeding releases a §cblood orb§7 that flies back to you.§r\n\n" +
                                        "Each orb returns §a" + num(cfg(Config.SCYTHE_LP_PER_KILL)) + " LP§7 and heals you a little.§r\n\n" +
                                        "§8The harvest respects your Blood Orb capacity.§r"),
                        BookPage.titled("Blood Vortex",
                                "§7§6Hold right-click§7 to spin. Everything within " + Math.round(cfg(Config.VORTEX_RADIUS)) +
                                        " blocks is §cdragged in§7, cut and set bleeding.§r\n\n" +
                                        "Spinning costs you §c" + trimNumber(cfg(Config.VORTEX_SELF_DAMAGE)) + " health§7 every second, for at most " +
                                        seconds(cfg(Config.VORTEX_MAX_TICKS)) + ". The longer you spin, the longer the cooldown.§r\n\n" +
                                        "§8The vortex will never be the thing that kills you. It stops at half a heart.§r")));
    }

    private static BookCategory protection() {
        return new BookCategory("Protection",
                "Two different answers to dying.",
                stack(ModItems.TOTEM_OF_BLOOD_SHIELDING),

                entry("Totem of Blood Shielding", stack(ModItems.TOTEM_OF_BLOOD_SHIELDING), recipes(ModItems.TOTEM_OF_BLOOD_SHIELDING),
                        BookPage.text("§7One death, refused.§r\n\n" +
                                "Unlike a vanilla totem it does §6not§7 need to be held. Anywhere in your inventory, your offhand or your armour slots will do."),
                        BookPage.titled("What happens",
                                "§7The blow is cancelled. You are left at half a heart with Regeneration, Absorption and Fire Resistance, and any fire on you is put out.§r\n\n" +
                                        "The totem becomes a §8Used Totem of Blood Shielding§7 in the same slot.§r\n\n" +
                                        "§8It measures the damage that would actually land, after your armour and resistances. It will not waste itself on a hit you would have walked away from.§r")),

                entry("Soul Anchor", stack(ModItems.SOUL_ANCHOR), recipes(ModItems.SOUL_ANCHOR),
                        BookPage.text("§7Not a totem. A §6place§7.§r\n\n" +
                                "Drop the anchor on the ground and it plants itself, bound to whoever threw it."),
                        BookPage.titled("Dying with an anchor",
                                "§7Die anywhere, in any dimension, and the anchor drags you back to itself instead of letting you fall.§r\n\n" +
                                        "You arrive at §afull health§7, cleansed of effects and fire.§r\n\n" +
                                        "Cost: §c" + num(cfg(Config.SOUL_ANCHOR_REVIVE_LP)) + " LP§7." +
                                        (cfg(Config.SOUL_ANCHOR_CONSUMED_ON_USE) ? " The anchor is §cdestroyed§7 saving you." : " The anchor survives.")),
                        BookPage.titled("It is not safe there",
                                "§7A planted anchor §cscreams§7. Every hostile thing within 32 blocks turns on it and comes running.§r\n\n" +
                                        "While it is working a rite it also pushes living things out of a 4-block bubble around itself, and hurts anything that keeps pushing back.§r\n\n" +
                                        "If something attacks your anchor, §oyou§r§7 feel it - wherever you are.§r\n\n" +
                                        "§7Right-click your own anchor to pick it back up.")));
    }

    private static BookCategory greatRituals() {
        return new BookCategory("Great Rituals",
                "Things you build on the ground and step back from.",
                stack(ModItems.REAGENT_DIVINITY),

                new BookEntry("Offerings on the Ground", stack(ModItems.DORMANT_ABYSSAL_CORE),
                        BookPage.text("§7The largest rites in this arsenal are not crafted. They are §6assembled on the floor§7.§r\n\n" +
                                "Drop the catalyst. Drop the offerings near it. If the conditions hold, the rite begins on its own."),
                        BookPage.titled("Two kinds of rite",
                                "§7Most of them resolve where they stand: the offerings are consumed and the reward drops.§r\n\n" +
                                        "§6The two dimension cores are different.§7 They need something built around them first - a well or a ring of prisms - " +
                                        "and what they leave behind is a §6gate that stays§7.§r\n\n" +
                                        "Read the chapter on the Forbidden Trials before you spend a core."),
                        BookPage.titled("If nothing happens",
                                "§7A rite that is watching and waiting will §6tell you what it is missing§7 over your hotbar. If it says nothing at all, the catalyst is not on the ground, or nothing is close enough.§r\n\n" +
                                        "§8Items check for their offerings every few ticks rather than every single one. Give a rite a moment before deciding it is broken.§r")),

                new BookEntry("The Soul Anchor's Forge", stack(ModItems.SOUL_ANCHOR), join(
                        List.of(BookPage.text("§7A planted Soul Anchor is more than a respawn point. Drop the right things beside it and it will §6forge§7.")),
                        forgePages(),
                        List.of(BookPage.titled("Feeding the forge",
                                "§7The anchor pulls the offerings into itself and opens its dome. It forges with §bsouls§7 - §6" + cfg(Config.SOUL_FORGE_SOULS) + "§7 of them.§r\n\n" +
                                        "Everything you kill §6inside the dome§7 gives one up. The anchor calls monsters to it and raises lost souls of its own to feed it.§r\n\n" +
                                        "§cEvery blow a monster lands on the anchor tears a soul back out.§7 Starve it for " + seconds(cfg(Config.SOUL_FORGE_SECONDS) * 20) +
                                        " and the forge goes cold.§r\n\n" +
                                        "§8The anchor survives the forging.§r")))),

                new BookEntry("The Abyssal Forge", stack(ModItems.DORMANT_ABYSSAL_CORE),
                        ritual(RitualRecipes.ABYSSAL_FORGE, "Offerings",
                                "§7Drop the offerings, then hold the §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("Strike while it glows",
                                "§7A pit of blood opens and the raw core hangs above it in chains.§r\n\n" +
                                        "It heats in waves. When it glows §6white-hot§7, §6hit it§7 - every strike in the glow forges it further. Strike it cold and the sparks burn you.§r\n\n" +
                                        "§6" + cfg(Config.ABYSSAL_FORGE_STRIKES) + " strikes§7 finish the core."),
                        BookPage.titled("The thralls",
                                "§7The pit calls up §cHollow Thralls§7. They do not want you - they want the core.§r\n\n" +
                                        "Every thrall that reaches it drinks away one of your strikes. Hammer and defend.§r\n\n" +
                                        "§8When the core is done it is quenched in the blood and left as a §6Dormant Abyssal Core§8 - the key to the dark below.§r")),

                new BookEntry("The Ascendant Forge", stack(ModItems.ASCENDANT_CORE),
                        ritual(RitualRecipes.ASCENDANT_FORGE, "Offerings",
                                "§7Drop the offerings under open sky, then hold the §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("The ascent",
                                "§7A pillar of light rises and the forge §6lends you flight§7.§r\n\n" +
                                        "Rings of light appear around the pillar, each one higher than the last. §6Fly through them§7 - every ring feeds the core.§r\n\n" +
                                        "A ring that fades before you reach it simply moves elsewhere. The light lasts §c" + cfg(Config.ASCENDANT_FORGE_SECONDS) + " seconds§7."),
                        BookPage.titled("The lit core",
                                "§7After §6" + cfg(Config.ASCENDANT_FORGE_RINGS) + " rings§7 the core ignites at the top of the pillar and drifts down to you as an §6Ascendant Core§7 - the key to the light above.§r\n\n" +
                                        "§8The flight ends with the rite. You are given a slow fall to get home.§r")),

                new BookEntry("The Eclipse", stack(ModItems.STAR_EYE),
                        BookPage.text("§7The spark that becomes divinity is not found. It is §6stolen§7 - from a god that sleeps far below the Deep Dark.§r\n\n" +
                                "To find it you need an eye that fell from the sun. To get the eye, you have to put the sun out."),
                        ritual(RitualRecipes.ECLIPSE, "Offerings",
                                "§7Drop the offerings under open sky §6while the sun is up§7, then hold the §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("The sun goes dark",
                                "§7The whole world sees the sun turn black. A §6star§7 tears loose from it and sinks towards your rite, held by chains from §6four pillars of light§7.§r\n\n" +
                                        "Three waves of §eSeraphim§7 come down after it. Some hunt you with bolts and dives - the others hover over a pillar and §cdrain its light§7."),
                        BookPage.titled("Hold the pillars",
                                "§7Every Seraph that falls drags the star lower. A pillar drained dry §cbreaks§7 and the star rises again; it rebuilds itself after half a minute.§r\n\n" +
                                        "If every pillar is down at once, the star returns to the sun and §cthe offerings are lost§7."),
                        BookPage.titled("Catch it",
                                "§7When the last wave falls the chains snap and the star §6falls§7 somewhere near the rite. §6Touch it before it hits the ground§7 - fly, jump, whatever it takes.§r\n\n" +
                                        "Catch it and it becomes a §6Star Eye§7. Miss it and it shatters, and everything you offered goes with it.")),

                new BookEntry("The Sleeper", stack(ModItems.REAGENT_DIVINITY_UNAWAKENED),
                        BookPage.text("§7Deep in the §3Deep Dark§7, below everything, kneels a god in chains. It is not dead. It is §6asleep§7 - and its heart is the spark you need."),
                        BookPage.titled("The Star Eye",
                                "§7Right-click the §6Star Eye§7 to search for a sleeper. It costs §c" + num(cfg(Config.STAR_EYE_LP)) + " LP§7.§r\n\n" +
                                        "Its pupil turns towards the nearest crypt like a compass needle, and it beats faster the closer you get.§r\n\n" +
                                        "§8Every crypt holds one spark. A crypt that has been emptied is never shown again.§r"),
                        BookPage.titled("Waking it",
                                "§7Hold the eye against the Sleeper's chest and §6sneak-right-click§7. The chest breaks open and the §6awakening§7 begins - you have about " +
                                        Math.round(cfg(Config.SLEEPER_AWAKEN_SECONDS) / 60.0D) + " minutes.§r\n\n" +
                                        "§6Six seals§7 chain the spark in place. Break them all. A seal that §bglows blue§7 is warded - strike it then and it strikes back.§r\n\n" +
                                        "A seal left alone slowly heals. The §6last two§7 are bound too deep to break until it has woken past the first third."),
                        BookPage.titled("Its dreams",
                                "§7The deeper it wakes, the worse it gets.§r\n\n" +
                                        "§6Hands§7 slam the floor and shockwaves roll outward - §6jump§7 them.§r\n" +
                                        "Its §6eyes§7 open and burn trails across the hall.§r\n" +
                                        "§3Shades§7 rise from the floor and hurry the waking. Every one you kill pushes it back down - and some §3kneel at broken seals and mend them§7. Hit them to break the mending.§r\n" +
                                        "At the end the §cceiling§7 comes down - watch the floor for marks."),
                        BookPage.titled("Tear it out",
                                "§7With the last seal gone the spark sinks out of its chest. §6Sneak beside it and look at it§7 to tear it free - a second pair of hands is faster.§r\n\n" +
                                        "If it fully wakes, you are thrown out, the eye comes back to you, and it sleeps lightly for a while. Win, and the god turns to stone for good.")),

                new BookEntry("The Convergence", stack(ModItems.REAGENT_DIVINITY_UNAWAKENED),
                        ritual(RitualRecipes.CONVERGENCE, "Offerings",
                                "§7Drop the offerings under open sky, then hold the §6{catalyst}§7 and sneak-right-click."),
                        BookPage.titled("The scale",
                                "§7A great scale rises. Purity and the halo on the §6light§7 side, torment and the devil's heart on the §cblood§7 side - and the reagent above them both.§r\n\n" +
                                        "Servants pour out of both pillars, and §cevery living servant drags its side down§7.§r\n\n" +
                                        "§6Kill the servants of the heavier side§7 to keep the beam level."),
                        BookPage.titled("Balance",
                                "§7While the scale stays near level, the ring around it fills. About §6forty seconds§7 of balance awaken the reagent.§r\n\n" +
                                        "If the beam tips all the way, the reagent is §ctorn apart§7 and the rite fails - your offerings are returned.§r\n\n" +
                                        "§8Purity and torment, forced into the same shape. The pillars merge and the reagent wakes violet.§r")),

                new BookEntry("The Apotheosis", stack(ModItems.DIVINITY_SIGIL),
                        BookPage.text("§7The last thing in this tome.§r\n\n" +
                                "To become divine, you must overcome the last thing still standing in your way: §dyourself§7."),
                        ritual(RitualRecipes.APOTHEOSIS, "Offerings",
                                "§7Drop the offerings under open sky, then hold the §6{catalyst}§7 and sneak-right-click. Your network must hold §c" +
                                        num(cfg(Config.APOTHEOSIS_TOTAL_LP)) + " LP§7 - it is the price of entry."),
                        BookPage.titled("The Unmade",
                                "§7A ring of violet light seals you in. From the light steps §dThe Unmade§7 - your own reflection, wearing your armour and carrying your weapon.§r\n\n" +
                                        "§dFirst it mirrors you§7: it dashes when you dash, and an §decho§7 of yourself walks the path you just took. Do not run in circles.§r\n\n" +
                                        "Every blow cracks it a little more."),
                        BookPage.titled("Blood, then light",
                                "§7Cracked open, it becomes what you slew in the dark: §chorns, blood wings, blood orbs, geysers§7, and it drinks from every hit.§r\n\n" +
                                        "Then the blood burns away: §6halo and wings of light§7, blinks, halos, bolts - and a beam. Watch the thin line, step out before it locks."),
                        BookPage.titled("Two halves",
                                "§7Broken, it splits into a §cblood§7 half and a §6light§7 half.§r\n\n" +
                                        "§dBoth must fall within five seconds of each other§7 - a half left standing alone raises the other."),
                        BookPage.titled("Whole",
                                "§7The halves fold back into one: §5The Unmade - Whole§7, a towering void with one angel wing and one devil wing. The ring closes in while it fights.§r\n\n" +
                                        "Bring it down and it kneels, turns to stone and shatters.§r\n\n" +
                                        "Die, and the rite fails and returns your offerings. Win, and you rise holding the §6Divinity Sigil§7.")));
    }

    private static BookCategory trials() {
        return new BookCategory("Forbidden Trials",
                "Two doors, two things behind them.",
                stack(ModItems.ESSENCE_OF_TORMENT),

                entry("The Black Void", new ItemStack(ModBlocks.BLACK_UNBREAKABLE_GLASS.get()), recipes(ModBlocks.SACRIFICIAL_PILLAR_ITEM),
                        BookPage.text("§7A drowned world under a sky with no sun, its lowlands flooded by a §csea of blood§7.§r\n\n" +
                                "The way down is a §cwell§7. You dig it, you fill it, and you defend it while it fills."),
                        BookPage.titled("Digging the Crimson Well",
                                "§7Dig a §63x3 pit§7, one block deep, into solid ground. The floor and the ring of blocks around it must be solid.§r\n\n" +
                                        "Set a §6Sacrificial Pillar§7 on each of the four corners, two blocks out from the middle - " +
                                        "on the ground, diagonal to the pit.§r\n\n" +
                                        "Then drop the §6Dormant Abyssal Core§7 into the pit."),
                        BookPage.titled("Filling it",
                                "§7The well wakes and starts to thirst. §cEverything that dies within " + (int) SacrificialRitualEntity.SACRIFICE_RADIUS +
                                        " blocks of it bleeds into the pit§7.§r\n\n" +
                                        "Villagers, witches and illagers give §c" + SacrificialRitualEntity.VILLAGER_BLOOD + "§7 blood each. Anything else gives a little, more the bigger it was.§r\n\n" +
                                        "It needs §c" + cfg(Config.CRIMSON_WELL_BLOOD) + " blood§7. You see the pit fill as it drinks."),
                        BookPage.titled("Defending it",
                                "§7While you are near, §6Hollow Thralls§7 claw their way out of the ground around the well, more as it fills.§r\n\n" +
                                        "They want the blood. §cA thrall that reaches the pit drinks " + SacrificialRitualEntity.THRALL_THEFT +
                                        " blood back out§7 and is gone. Cut them down before they get there - they give nothing.§r\n\n" +
                                        "§8Sneak-right-click the well to give up and get the core back.§r"),
                        BookPage.titled("The gate",
                                "§7When the pit is full, the well takes §c" + num(cfg(Config.CRIMSON_WELL_LP)) + " LP§7 from your network and becomes a §cgate§7 - for good.§r\n\n" +
                                        "§6Step into the blood§7 and it pulls you under. Anyone may use it.§r\n\n" +
                                        "On the other side a twin well is waiting. Step into that one to come home.§r\n\n" +
                                        "§8Break a pillar and the gate sleeps until you put it back.§r"),
                        BookPage.titled("Down there",
                                "§7There are no beds and no respawn anchors. If you die here you wake up wherever you last slept in the world above.§r\n\n" +
                                        "Somewhere in the dark is an §carena§7 - and the arena is not empty."),
                        BookPage.titled("The four reaches",
                                "§cThe Blood Sea§7 - abyssal blood as far as the fog lets you see. It saps your strength and your hunger. Clots drift in it.§r\n\n" +
                                        "§8The Ashen Wastes§7 - basalt, blackstone and pools of blood under falling ash.§r\n\n" +
                                        "§fThe Bone Fields§7 - soul soil, old fossils and spines of bone.§r\n\n" +
                                        "§4The Vein Thicket§7 - a forest that grew from arteries. Its crowns pulse with light."),
                        BookPage.titled("What was left behind",
                                "§7Something lived here before the blood rose. Its buildings remain:§r\n\n" +
                                        "§6Sanguine Shrines§7 and §6Thrall Camps§7 in the wastes, §6Drowned Chapels§7 under the sea, " +
                                        "§6Ossuary Pits§7 in the bone fields, §6Vein Hearts§7 in the thicket, and the §6Black Spires§7 above them all.§r\n\n" +
                                        "§8The spires keep their best for the summit.§r")),

                new BookEntry("Denizens of the Void", stack(ModItems.HOLLOW_THRALL_SPAWN_EGG),
                        BookPage.text("§7Nothing down here is native. Everything is §cwhat the blood made of it§7."),
                        BookPage.titled("Hollow Thralls",
                                "§7What is left of the ones who were offered at the door. They walk the wastes in packs.§r\n\n" +
                                        "Every blow makes you §cbleed§7 and fills the hole in their chest. Three, and the thrall is §4gorged§7 - faster and harder for a while. Kill them before they drink."),
                        BookPage.titled("Bone Wraiths",
                                "§7Archers of the Bone Fields. Their arrows carry §5Wither§7, and when the ember in their ribs flares they loose a §cfan of three§7.§r\n\n" +
                                        "Close in and they scatter into smoke - follow the trail.§r\n\n" +
                                        "§8Fight them from cover, or not at all.§r"),
                        BookPage.titled("Vein Stalkers",
                                "§7Spiders grown from the thicket's arteries. When the sac on its back swells, it spits a §cbinding vein§7 that holds you fast for the pounce.§r\n\n" +
                                        "§8Step aside while it swells.§r"),
                        BookPage.titled("Blood Clots and Wisps",
                                "§7§6Blood Clots§7 crawl out of the sea and split when struck - and §cflow back together§7 when the pieces touch. Their landings leave slowing puddles. The smallest leave §6Blood Clots§7 behind.§r\n\n" +
                                        "§6Sanguine Wisps§7 drift above the wastes. When their heartbeat races, a glob of blood is coming - and it leaves a §cbleeding puddle§7. They drop §6Wisp Embers§7.")),

                entry("Gifts of the Void", stack(ModItems.HEMORITE_SHARD),
                        join(uses(ModItems.HEMORITE_SHARD), uses(ModItems.ICHOR_CRYSTAL)),
                        BookPage.text("§7The bloodstone that makes up the Void is laced with two crystals.§r\n\n" +
                                "§6Hemorite§7 is common. §6Ichorite§7 hides deep, near the floor of the world, and needs iron to mine."),
                        BookPage.titled("Into the altar",
                                "§7A Blood Altar refines them into what Blood Magic usually makes you work for: §6Reinforced Slate§7 from Hemorite, a §6Weak Blood Shard§7 from Ichor. The recipes follow."),
                        BookPage.titled("Building with blood",
                                "§7Bloodstone cuts into polished stone, bricks, chiseled blocks, stairs, slabs and walls.§r\n\n" +
                                        "§8Pulsing Vein gives off light. Coagulated Blood slows anything that walks on it.§r")),

                entry("The Risen Devil", stack(ModItems.DEVIL_HEART), recipes(ModItems.BLEEDING_EFFIGY),
                        BookPage.text("§7Somewhere in the Blood Sea stands an §cisland altar§7, ringed by broken pillars and four obelisks. " +
                                "Set foot on it and §cthe Risen Devil§7 climbs out of the blood.§r\n\n" +
                                "It has " + Math.round(cfg(Config.RISEN_DEVIL_HEALTH)) + " health and hits for " +
                                Math.round(cfg(Config.RISEN_DEVIL_DAMAGE)) + ". Every blow it lands feeds it."),
                        BookPage.titled("No way out",
                                "§7While it lives, §cthe blood walls the island in§7. Try to leave and it throws you back.§r\n\n" +
                                        "Leave it alone long enough - or die - and it sinks back into the sea to wait for you."),
                        BookPage.titled("Phase one - the rising",
                                "§7It hovers over you, spitting §cblood orbs§7 and calling up §6Hollow Thralls§7 and §6Sanguine Wisps§7.§r\n\n" +
                                        "Watch the ground: a §4red ring§7 under your feet is a §cblood geyser§7 about to erupt for §c" +
                                        Math.round(cfg(Config.DEVIL_GEYSER_DAMAGE)) + " damage§7. Step off it.§r\n\n" +
                                        "Every so often it §6lands§7. That is your window."),
                        BookPage.titled("Phase two - bound in blood",
                                "§7Below two thirds it §ctears off its own wings§7 and never flies again.§r\n\n" +
                                        "When it §6raises both arms§7 and a ring forms around it, a §cslam§7 is coming - §c" +
                                        Math.round(cfg(Config.DEVIL_SLAM_DAMAGE)) + " damage§7 within five blocks - and it leaves a §4pool of blood§7 that slows and burns. Back off.§r\n\n" +
                                        "Keep your distance for too long and it hooks you with §4chains of blood§7. §6Sprint away from it§7 to tear the chain, or it yanks you in."),
                        BookPage.titled("Phase three - exsanguination",
                                "§7Below one third it §cgrows§7, its crown catches fire, and §cthe four obelisks awaken§7.§r\n\n" +
                                        "While even one obelisk stands, §6nothing can hurt it§7 and it heals from them. Each obelisk holds a §cblood heart§7 - §6strike it four times§7 with fists, blades or arrows and it bursts.§r\n\n" +
                                        "Its §cnova§7 charges in a shrinking ring and hits for §c" + Math.round(cfg(Config.DEVIL_NOVA_DAMAGE)) +
                                        "§7. When it raises its arms over the floor, a §4wall of blood§7 rolls out from the centre - §6stand in the glowing gap§7."),
                        BookPage.titled("The spoils",
                                "§7It drops the §6Essence of Torment§7, a still-beating §6Devil's Heart§7" +
                                        (cfg(Config.DROP_RESURRECTION_FRUIT) ? " and a §6Resurrection Fruit§7" : "") + ".§r\n\n" +
                                        "§8The minions it summons leave nothing behind.§r"),
                        BookPage.titled("Calling it back",
                                "§7Once beaten, the devil does not rise on its own again.§r\n\n" +
                                        "Bring a §6Bleeding Effigy§7 to the §6Abyssal Altar§7 at the island's heart and use it. " +
                                        "The obelisks restore themselves and the devil climbs back out of the sea.")),

                entry("The White Day", new ItemStack(ModBlocks.WHITE_UNBREAKABLE_GLASS.get()), recipes(ModBlocks.LIGHT_PRISM_ITEM),
                        BookPage.text("§7Islands of hallowed marble adrift over a §esea of liquid light§7, under a sun that never moves.§r\n\n" +
                                "Where the Void below wants blood, this door wants §6light, patience and nerve§7. You climb up on a ladder made of sun."),
                        BookPage.titled("Raising the Sky Ladder",
                                "§7Pick a spot under open sky. Place a §6Light Prism§7 four blocks to the north, east, south and west of it.§r\n\n" +
                                        "Drop the §6Ascendant Core§7 in the middle."),
                        BookPage.titled("Catching the sun",
                                "§7By day, under a clear sky, sunlight falls into every prism.§r\n\n" +
                                        "§6Right-click a prism to turn it§7, sneak to turn it back. A prism shows where its beam goes - §egold§7 when it hits the core, grey when it misses.§r\n\n" +
                                        "When all four beams meet, §ea column of light§7 rises from the core."),
                        BookPage.titled("The trial",
                                "§7Step into the column. The light §cjudges you§7 for " + seconds(cfg(Config.SKY_LADDER_TRIAL_TICKS)) + ".§r\n\n" +
                                        "§eGlowing rings§7 mark where it will strike - §c" + Math.round(cfg(Config.SKY_LADDER_SMITE_DAMAGE)) +
                                        " damage§7 each. Keep moving, but §cstay within " + (int) AscensionRitualEntity.ARENA_RADIUS + " blocks§7. It also bleeds you slowly the whole way.§r\n\n" +
                                        "§cBlood armor§7 makes every strike hurt worse."),
                        BookPage.titled("Failing and passing",
                                "§7Run, die, or lose the sun, and the trial starts again from nothing.§r\n\n" +
                                        "Pass it and the ladder takes §c" + num(cfg(Config.SKY_LADDER_LP)) + " LP§7 from your network and stays - §ea pillar of light, for good§7.§r\n\n" +
                                        "§6Step into it§7 and it carries you up into the sky. Above, a twin pillar carries you home.§r\n\n" +
                                        "§8Turn a prism away and the gate sleeps until you turn it back.§r"),
                        BookPage.titled("Up there",
                                "§7Like the Void below, nothing sleeps here.§r\n\n" +
                                        "Fall from an island and you will not die - §ethe light catches you§7 and slowly lifts you back up, glowing for everything to see.§r\n\n" +
                                        "Somewhere in the white, a choir still sings."),
                        BookPage.titled("The four reaches",
                                "§eThe Sea of Light§7 - clouds you can walk on, and stray shards of land.§r\n\n" +
                                        "§fThe Hallowed Highlands§7 - terraces of marble and old columns.§r\n\n" +
                                        "§dThe Feather Fields§7 - soft, white and full of graves.§r\n\n" +
                                        "§6The Crystal Groves§7 - trees of crystal whose crowns burn like the sun."),
                        BookPage.titled("Light against blood",
                                "§7The White Day remembers what blood is for, and §ehates it§7.§r\n\n" +
                                        "Every piece of §cBlood Transcendence§7 you wear §cburns§7 under its open sky. Stand in shade, go indoors - or wear divinity instead.§r\n\n" +
                                        "§8A lit Divinity Sigil spares you entirely.§r"),
                        BookPage.titled("What was left behind",
                                "§7§6Choir Ruins§7, great §6Halo Gates§7, " +
                                        "§6Angel Graveyards§7 and the §6Sun Spires§7.§r\n\n" +
                                        "Somewhere under a small marble shrine, a §6Reliquary§7 lies sealed. Four bells wait inside. " +
                                        "§eCount the candles.§r")),

                new BookEntry("Denizens of the Light", stack(ModItems.GILDED_STATUE_SPAWN_EGG),
                        BookPage.text("§7Up here, even the monsters look holy. They are not."),
                        BookPage.titled("Gilded Statues",
                                "§7Marble angels that §conly move when nobody is looking§7.§r\n\n" +
                                        "While any eye is on them they are stone - slow to harm and perfectly still. " +
                                        "Look away, even for a moment, and they are already behind you - and never in the pose you left them in.§r\n\n" +
                                        "§8Never fight one alone. Have someone watch it.§r"),
                        BookPage.titled("Seraph Sentinels",
                                "§7Knights in gold who never left their posts. Their §6tower shield§7 turns away nearly everything from the front - strike from the side or behind.§r\n\n" +
                                        "§7When one draws its spear back, step aside. A thrust that lands throws you up and §emarks you§7 for everything else in the sky."),
                        BookPage.titled("Lumen Wisps and Cherubs",
                                "§7§6Lumen Wisps§7 charge a beam of light - watch for the thin line and step out of it. Each hit §epurifies§7 you, and the third burns §cLP§7 straight out of your soul network.§r\n\n" +
                                        "§6Cherubs§7 are weak - but they §aheal§7 a wounded ally through a thread of light and wrap it in a §6Light Ward§7. Run through the thread to tear it and stun the Cherub."),
                        BookPage.titled("Skyrays",
                                "§7Great gentle rays that glide between the islands. They will never attack you.§r\n\n" +
                                        "§8Whether you return the favour is your business.§r")),

                entry("Gifts of the Light", stack(ModItems.SERAPHITE_SHARD),
                        join(uses(ModItems.SERAPHITE_SHARD), uses(ModItems.AURELITE_CRYSTAL)),
                        BookPage.text("§7The marble of the islands is laced with two crystals.§r\n\n" +
                                "§bSeraphite§7 is common. §6Aurelite§7 is rare and needs iron to mine."),
                        BookPage.titled("Into the altar",
                                "§7Where the Void gives you the first slates, the White Day gives you the later ones: " +
                                        "§6Imbued Slate§7 from Seraphite, §6Demonic Slate§7 from Aurelite. The recipes follow."),
                        BookPage.titled("Building with light",
                                "§7Hallowed Marble cuts into polished stone, bricks, chiseled and gilded blocks, stairs, slabs and walls.§r\n\n" +
                                        "§8Clouds break your fall. Radiant Crystal shines brighter than glowstone.§r")),

                entry("The Fallen Seraph", stack(ModItems.SHATTERED_HALO), recipes(ModItems.GILDED_EFFIGY),
                        BookPage.text("§7High above every island stands a ring of marble under a §epillar of light§7 - §6the Last Choir§7. " +
                                "A stair of clouds winds up to it.§r\n\n" +
                                "Step onto the plaza and §eThe Fallen Seraph§7 descends. It has " + Math.round(cfg(Config.FALLEN_ANGEL_HEALTH)) +
                                " health and hits for " + Math.round(cfg(Config.FALLEN_ANGEL_DAMAGE)) + "."),
                        BookPage.titled("A wall of light",
                                "§7While it lives, §elight seals the plaza§7. Try to leave and it throws you back.§r\n\n" +
                                        "The colonnade's roof is the only shade from the sun. §8Blood armor will thank you for it.§r"),
                        BookPage.titled("Phase one - judgment from above",
                                "§7It hovers out of reach. A §eglowing circle§7 under your feet marks a §cspear of light§7 about to fall for §c" +
                                        Math.round(cfg(Config.ANGEL_SMITE_DAMAGE)) + " damage§7. Step off it.§r\n\n" +
                                        "It hurls its §6halo§7 like a blade - §c" + Math.round(cfg(Config.ANGEL_HALO_DAMAGE)) +
                                        " damage§7 on the way out §cand again on the way back§7.§r\n\n" +
                                        "§6Cherubs§7 heal it. Kill them first."),
                        BookPage.titled("Phase two - fallen",
                                "§7Below two thirds its wings catch fire and it §ccrashes into the plaza§7 - get away from the impact.§r\n\n" +
                                        "On the ground it fights with a §eblade of light§7. A §eglowing fan§7 on the floor is a sweep about to land; a §eglowing line§7 is a lunge.§r\n\n" +
                                        "When a §ering of light§7 gathers around it, a §cradiant burst§7 is coming - §c" +
                                        Math.round(cfg(Config.ANGEL_BURST_DAMAGE)) + " damage§7 within five blocks.§r\n\n" +
                                        "§cThe four statues in the colonnade awaken.§7 Remember: they only move when you look away."),
                        BookPage.titled("Phase three - eclipse",
                                "§7Below one third it rises again on §ewings of pure light§7 and hides behind §6a shield nothing can pierce§7.§r\n\n" +
                                        "It points a beam of light at the §6four bells§7, one after another. §eRing them in that order§7 and the shield shatters - " +
                                        "it is stunned and takes extra damage, and its halo cracks a little more.§r\n\n" +
                                        "§cRing the wrong bell and judgment falls on you§7 for §c" + Math.round(cfg(Config.ANGEL_JUDGMENT_DAMAGE)) + "§7."),
                        BookPage.titled("Do not look",
                                "§7When it raises its arms and starts to §eshine and hum§7, §cturn away§7 - the edges of your sight burn white if you are still looking.§r\n\n" +
                                        "Whoever is looking at it when the flash comes is §cblinded§7 and takes §c" +
                                        Math.round(cfg(Config.ANGEL_FLASH_DAMAGE)) + " damage§7.§r\n\n" +
                                        "§8It calls up to " + cfg(Config.ANGEL_MAX_MINIONS) + " minions. They die with it.§r"),
                        BookPage.titled("The spoils",
                                "§7Its halo shatters and the loot falls onto the §6Celestial Altar§7: the §6Essence of Purity§7, " +
                                        "a §6Shattered Halo§7" + (cfg(Config.DROP_RESURRECTION_FRUIT) ? " and a §6Resurrection Fruit§7" : "") + ".§r\n\n" +
                                        "With both essences in hand, the §6Convergence§7 becomes possible - and after it, the Apotheosis."),
                        BookPage.titled("Calling it back",
                                "§7Once beaten, the seraph does not return on its own.§r\n\n" +
                                        "Bring a §6Gilded Effigy§7 to the §6Celestial Altar§7 at the heart of the Last Choir and use it.")),

                new BookEntry("Resurrection Fruit", stack(ModItems.RESURRECTION_FRUIT),
                        BookPage.text("§7Eat it and the ground lets go.§r\n\n" +
                                "You are carried §6upward§7 for a few seconds, trailing light, entirely unable to steer.§r\n\n" +
                                "When it ends you are set down at your §6bed§7, or at the world spawn if you have none.§r\n\n" +
                                "§8A slow, undignified, completely reliable way home.§r")));
    }

    private static BookCategory spoils() {
        return new BookCategory("Spoils",
                "What the world gives up, and where.",
                stack(ModItems.BLEEDING_DRAGON),

                new BookEntry("Dragon Claw", stack(ModItems.DRAGON_CLAW),
                        BookPage.text("§7Torn from the §6Ender Dragon§7 when it dies.§r\n\n" +
                                "The catalyst of the Rite of the Stolen Pulse, and part of what the Ascendant Forge demands."),
                        BookPage.titled("Where to look",
                                "§7Kill the dragon. It is that simple and that expensive.")),

                new BookEntry("Bleeding Dragon's Eye", stack(ModItems.BLEEDING_DRAGON),
                        BookPage.text("§7The rarer half of what the dragon leaves behind.§r\n\n" +
                                "It is the catalyst of the Rite of the Crowned Sky, and the seed of the Blood-Bound Executioner.")),

                new BookEntry("Essence of Decay", stack(ModItems.ESSENCE_OF_DECAY),
                        BookPage.text("§7Rot given a shape solid enough to carry.§r\n\n" +
                                "It falls from things that were already dead before you met them.§r\n\n" +
                                "The Soul Anchor hungers for it - one for a scythe, §6four§7 for a piece of armour.")),

                new BookEntry("Boss Essences", stack(ModItems.ESSENCE_OF_PURITY),
                        BookPage.offering("The two halves",
                                "§7One from each trial. They are the gate to everything past this chapter.",
                                stack(ModItems.ESSENCE_OF_PURITY), stack(ModItems.ESSENCE_OF_TORMENT)),
                        BookPage.text("§7Each boss drops §6" + cfg(Config.BOSS_ESSENCE_COUNT) +
                                "§7 of its essence.§r\n\n" +
                                "The Essence of Torment crowns the Heart of Ascension, and you will need both again for the Convergence. §cPlan for two runs of the devil.§r")),

                new BookEntry("Unbreakable Glass", new ItemStack(ModBlocks.BLACK_UNBREAKABLE_GLASS.get()),
                        BookPage.text("§7The shell the two dimensions were once built from.§r\n\n" +
                                "It cannot be broken by hand, tool or blast, and nothing will spawn on it.§r\n\n" +
                                "§8It is kept in the arsenal so that older worlds do not fall apart. If you find it, you are standing on something old.§r")));
    }

    private static String divinityPricePage() {
        String base = "§7Igniting it costs §c" + num(cfg(Config.DIVINITY_ACTIVATION)) + " LP§7.§r\n\n" +
                "Simply keeping it lit costs §c" + num(cfg(Config.DIVINITY_UPKEEP) * 20) + " LP per second§7.§r\n\n";
        int perDamage = cfg(Config.DIVINITY_LP_PER_DAMAGE);
        if (perDamage > 0) {
            return base + "And every single point of damage it devours costs §c" + num(perDamage) +
                    " LP§7 on top of that. §8Standing in a fire will bleed the network dry in seconds.§r";
        }
        int upkeep = cfg(Config.DIVINITY_UPKEEP);
        String archmage = upkeep <= 0
                ? "a lit sigil costs nothing to keep burning on this world."
                : "a full Archmage network buys you about " + seconds(ARCHMAGE_CAPACITY / upkeep) + " of it.";
        return base + "§8What it swallows costs nothing extra. The clock is the whole price - " + archmage + "§r";
    }

    private static String effectList(Object... levelsAndNames) {
        StringBuilder out = new StringBuilder();
        int written = 0;
        for (int i = 0; i + 1 < levelsAndNames.length; i += 2) {
            int level = (Integer) levelsAndNames[i];
            if (level <= 0) continue;
            if (written > 0) out.append(", ");
            out.append((String) levelsAndNames[i + 1]);
            if (level > 1) out.append(' ').append(roman(level));
            written++;
        }
        return written == 0 ? "nothing at all" : out.toString();
    }

    private static String armourPricePage() {
        double value = cfg(Config.ARMOR_HEALTH_VALUE);
        double hearts = value / 2.0D;
        return switch (cfg(Config.ARMOR_HEALTH_MODE)) {
            case SET -> "§cThe Blood Price.§r\n\n" +
                    "§7While the full set is worn, your maximum health is cut down to §c" +
                    trimNumber(hearts) + (hearts == 1.0D ? " heart" : " hearts") + "§7 - no matter how many " +
                    "hearts you have eaten.§r\n\n" +
                    "§7Nothing you give is wasted. Every heart the armour takes is burned into your blows: §c+" +
                    Math.round(cfg(Config.ARMOR_BLOOD_PRICE_PER_HEART) * 100.0D) + "% damage§7 per heart, up to §c+" +
                    Math.round(cfg(Config.ARMOR_BLOOD_PRICE_MAX_BONUS) * 100.0D) + "%§7. " +
                    "The more hearts you have earned, the harder you hit.§r\n\n" +
                    "Take one piece off and your blood returns at once.§r\n\n" +
                    "§8You are not tougher in this armour. You are deadlier, and much easier to kill.§r";
            case ADD -> "§7While the full set is worn you carry §6" + trimNumber(hearts) +
                    (hearts == 1.0D ? " extra heart" : " extra hearts") + "§7 on top of your normal maximum.";
            case NONE -> "§7On this world the set leaves your health pool alone.";
        };
    }

    private static String effectLine(String name, int level) {
        return level > 0 ? "§7" + name + " " + roman(level) + "\n" : "";
    }

    private static String trimNumber(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private static String roman(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(level);
        };
    }
}
