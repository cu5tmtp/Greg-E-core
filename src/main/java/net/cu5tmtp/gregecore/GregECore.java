package net.cu5tmtp.gregecore;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialRegistryEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.mojang.logging.LogUtils;
import net.cu5tmtp.gregecore.recipe.BraveryBookIngredient;
import net.cu5tmtp.gregecore.registry.ModBlocks;
import net.cu5tmtp.gregecore.network.ModNetwork;
import net.cu5tmtp.gregecore.registry.ModParticles;
import net.cu5tmtp.gregecore.recipe.GregERecipeTypes;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.cu5tmtp.gregecore.registry.GregEStuffInit;
import net.cu5tmtp.gregecore.machine.part.wireless.WirelessEnergyNetwork;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.cu5tmtp.gregecore.registry.ModCreativeModTabs;
import net.cu5tmtp.gregecore.registry.GreggyItems;
import net.cu5tmtp.gregecore.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@SuppressWarnings("removal")
@Mod(GregECore.MOD_ID)
public class GregECore {
    public static final String MOD_ID = "gregecore";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final GTRegistrate REGISTRATE = GTRegistrate.create(MOD_ID);

    public GregECore() {
        REGISTRATE.registerRegistrate();

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModCreativeModTabs.register(modEventBus);
        modEventBus.addListener(this::addMaterialRegistries);
        modEventBus.addListener(this::addMaterials);
        modEventBus.addListener(this::addDemandMaterialForms);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModParticles.register(modEventBus);

        modEventBus.addGenericListener(GTRecipeType.class, this::registerGregERecipeTypes);
        modEventBus.addGenericListener(MachineDefinition.class, this::registerMachines);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);

        MinecraftForge.EVENT_BUS.register(this);
    }

    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void registerGregERecipeTypes(GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeType> event) {
        GregERecipeTypes.init();
    }

    private void registerMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        GregEStuffInit.initGregEParts();
        GregEStuffInit.initHPCAParts();
        GregEStuffInit.initGregERenderRegistries();
        GregEStuffInit.initGregEMulti();
    }
    private void addMaterialRegistries(MaterialRegistryEvent event) {
        GTCEuAPI.materialManager.createRegistry(MOD_ID);
    }

    private void addMaterials(MaterialEvent event) {
        GreggyItems.register();
    }

    private void addDemandMaterialForms(PostMaterialEvent event) {
        GTMaterials.Aluminium.addFlags(MaterialFlags.GENERATE_ROTOR);
        GTMaterials.Neutronium.addFlags(MaterialFlags.GENERATE_ROTOR);
        GTMaterials.RhodiumPlatedPalladium.addFlags(MaterialFlags.GENERATE_GEAR);
        GTMaterials.Darmstadtium.addFlags(MaterialFlags.GENERATE_GEAR);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        event.enqueueWork(() -> CraftingHelper.register(BraveryBookIngredient.ID, BraveryBookIngredient.SERIALIZER));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        WirelessEnergyNetwork.clear();
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerParticles(net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.WORLD_EATER_SCAN.get(),
                    net.cu5tmtp.gregecore.client.particle.WorldEaterScanParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerDimensionEffects(net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
            event.register(id("sun"), new net.cu5tmtp.gregecore.client.sky.SunSkyEffects());
        }
    }

}
