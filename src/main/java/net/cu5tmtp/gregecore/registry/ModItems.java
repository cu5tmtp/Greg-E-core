package net.cu5tmtp.gregecore.registry;

import net.cu5tmtp.gregecore.item.CalibrationCardItem;
import net.cu5tmtp.gregecore.item.ChronoStasisAnchorItem;
import net.cu5tmtp.gregecore.item.CrucibleLiningItem;
import net.cu5tmtp.gregecore.item.SolarDrillPartItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static net.cu5tmtp.gregecore.GregECore.MOD_ID;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static final RegistryObject<Item> PARALLEL_BACTERIA = ITEMS.register("parallel_bacteria",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ENERGY_BACTERIA = ITEMS.register("energy_bacteria",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SPEED_BACTERIA = ITEMS.register("speed_bacteria",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ULTIMATE_BACTERIA = ITEMS.register("ultimate_bacteria",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SOLAR_SAIL = ITEMS.register("solar_sail",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SOLAR_ACTIVATOR = ITEMS.register("solar_activator",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> QUANTUM_ACCELERATOR = ITEMS.register("quantum_accelerator",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SERVER_RACK = ITEMS.register("server_rack",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ROCKET_CONE = ITEMS.register("rocket_cone",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> BRASS_PELLET = ITEMS.register("brass_pellet",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> NEUTRONIUM_PELLET = ITEMS.register("neutronium_pellet",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> AMERICIUM_PELLET = ITEMS.register("americium_pellet",
            () -> new Item(new Item.Properties()));

    //Tomes
    public static final RegistryObject<Item> TOME1 = ITEMS.register("tome1",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TOME2 = ITEMS.register("tome2",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TOME3 = ITEMS.register("tome3",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TOME4 = ITEMS.register("tome4",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TOME5 = ITEMS.register("tome5",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PURPLEEYE = ITEMS.register("purpleeye",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> REDEYE = ITEMS.register("redeye",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> GREENEYE = ITEMS.register("greeneye",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> UNSTABLE = ITEMS.register("unstable",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SPACESHIP1 = ITEMS.register("spaceship1",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SPACESHIP2 = ITEMS.register("spaceship2",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SPACESHIP3 = ITEMS.register("spaceship3",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TINYBLOOD = ITEMS.register("tinyblood",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> MEDIUMBLOOD = ITEMS.register("mediumblood",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> LARGEBLOOD = ITEMS.register("largeblood",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CALIBRATION_CARD = ITEMS.register("calibration_card",
            () -> new CalibrationCardItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SOLAR_SLAG = ITEMS.register("solar_slag",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CHRONO_STASIS_ANCHOR = ITEMS.register("chrono_stasis_anchor",
            () -> new ChronoStasisAnchorItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CONVECTIVE_DRILL_HEAD = drillPart("convective_drill_head", SolarDrillPartItem.Part.HEAD, 1);
    public static final RegistryObject<Item> RADIATIVE_DRILL_HEAD = drillPart("radiative_drill_head", SolarDrillPartItem.Part.HEAD, 2);
    public static final RegistryObject<Item> CORE_MATTER_DRILL_HEAD = drillPart("core_matter_drill_head", SolarDrillPartItem.Part.HEAD, 3);

    public static final RegistryObject<Item> SOLAR_DRILL_CORE_1 = drillPart("solar_drill_core_1", SolarDrillPartItem.Part.CORE, 1);
    public static final RegistryObject<Item> SOLAR_DRILL_CORE_2 = drillPart("solar_drill_core_2", SolarDrillPartItem.Part.CORE, 2);
    public static final RegistryObject<Item> SOLAR_DRILL_CORE_3 = drillPart("solar_drill_core_3", SolarDrillPartItem.Part.CORE, 3);

    public static final RegistryObject<Item> COOLING_PIPES_1 = drillPart("cooling_pipes_1", SolarDrillPartItem.Part.COOLING, 1);
    public static final RegistryObject<Item> COOLING_PIPES_2 = drillPart("cooling_pipes_2", SolarDrillPartItem.Part.COOLING, 2);
    public static final RegistryObject<Item> COOLING_PIPES_3 = drillPart("cooling_pipes_3", SolarDrillPartItem.Part.COOLING, 3);

    public static final RegistryObject<Item> CRUCIBLE_LINING_1 = ITEMS.register("crucible_lining_1",
            () -> new CrucibleLiningItem(1));

    public static final RegistryObject<Item> CRUCIBLE_LINING_2 = ITEMS.register("crucible_lining_2",
            () -> new CrucibleLiningItem(2));

    public static final RegistryObject<Item> CRUCIBLE_LINING_3 = ITEMS.register("crucible_lining_3",
            () -> new CrucibleLiningItem(3));

    public static final RegistryObject<Item> DREAM_DROSS = ITEMS.register("dream_dross",
            () -> new Item(new Item.Properties()));

    private static RegistryObject<Item> drillPart(String id, SolarDrillPartItem.Part part, int tier) {
        return ITEMS.register(id, () -> new SolarDrillPartItem(part, tier));
    }
    
}

