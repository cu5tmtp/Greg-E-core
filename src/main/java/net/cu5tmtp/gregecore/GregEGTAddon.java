package net.cu5tmtp.gregecore;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.addon.events.KJSRecipeKeyEvent;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.cu5tmtp.gregecore.registry.GreggyBlocks;
import net.cu5tmtp.gregecore.block.collider.ColliderBlocks;
import net.cu5tmtp.gregecore.registry.GreggyItems;
import net.minecraft.world.item.Items;
import net.minecraft.data.recipes.FinishedRecipe;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import net.cu5tmtp.gregecore.machine.part.endgame.IntentionHatchPartMachine;
import net.cu5tmtp.gregecore.machine.part.endgame.MEDemandHatchPartMachine;
import net.cu5tmtp.gregecore.machine.multiblock.endgame.worldeater.WorldEaterReport;
import net.cu5tmtp.gregecore.machine.multiblock.endgame.worldeater.WorldEaterScanDomain;
import net.cu5tmtp.gregecore.machine.multiblock.endgame.worldeater.WorldEaterTamerRecipeLogic;
import net.cu5tmtp.gregecore.recipe.GregERecipeTypes;
import java.util.Map;
import java.util.function.Consumer;

@SuppressWarnings("unused")
@GTAddon
public class GregEGTAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return GregECore.REGISTRATE;
    }

    @Override
    public void initializeAddon() {
        GreggyBlocks.init();
        ColliderBlocks.init();
    }

    @Override
    public String addonModId() {
        return GregECore.MOD_ID;
    }

    @Override
    public void registerTagPrefixes() {}

    @Override
    public void addRecipes(Consumer<FinishedRecipe> provider) {
    }

    @Override
    public void registerElements() {
        IGTAddon.super.registerElements();
    }

    @Override
    public void registerRecipeCapabilities() {
    }

    @Override
    public void registerRecipeKeys(KJSRecipeKeyEvent event) {
    }
}
