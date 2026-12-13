package net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.gui.ResearchNetworkPage;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.ResearchLinkPortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchMaterials;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research.ResearchNetwork;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureErrorText;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static net.cu5tmtp.GregECore.gregstuff.GregUtils.GregECore.REGISTRATE;

public class KadathResearchBase extends WorkableElectricMultiblockMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            KadathResearchBase.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    private final CustomItemStackHandler sampleSlot;

    private final List<Component> results = new ArrayList<>();
    private boolean updatingSample = false;

    public KadathResearchBase(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        this.sampleSlot = new CustomItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                if (!updatingSample) {
                    results.clear();
                }
            }
        };
        this.sampleSlot.setFilter(stack -> ResearchMaterials.isResearchMaterial(getLevel(), stack));
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private void replaceSample(ItemStack stack) {
        updatingSample = true;
        try {
            sampleSlot.setStackInSlot(0, stack);
        } finally {
            updatingSample = false;
        }
    }

    private void research() {
        if (!isFormed() || !(getLevel() instanceof ServerLevel level)) return;
        ItemStack sample = sampleSlot.getStackInSlot(0);
        ResourceLocation material = ResearchMaterials.getItemId(sample);
        if (material == null || !ResearchMaterials.isResearchMaterial(level, sample)) return;

        RandomSource random = level.getRandom();
        ResearchNetwork.Result network = ResearchNetwork.scan(this);
        int supercomputers = network.usableSupercomputers();
        int tests = ResearchMaterials.getTests(sample);
        double breakChance = ResearchMaterials.breakChance(tests, network.usableLaboratories());
        results.clear();

        if (breakChance > 0 && random.nextDouble() * 100.0 < breakChance) {
            replaceSample(ItemStack.EMPTY);
            results.add(Component.translatable("gregecore.research_base.destroyed").withStyle(ChatFormatting.DARK_RED));
            return;
        }

        ItemStack updated = sample.copy();
        ResearchMaterials.setTests(updated, tests + 1);
        replaceSample(updated);

        int[] values = ResearchMaterials.getValues(level, material);
        double nothing = ResearchMaterials.nothingChance(supercomputers);
        double range = ResearchMaterials.rangeChance(supercomputers);
        for (int i = 0; i < ResearchMaterials.PROPERTY_COUNT; i++) {
            Component name = ResearchMaterials.propertyName(i);
            double roll = random.nextDouble() * 100.0;
            if (roll < nothing) {
                results.add(Component.translatable("gregecore.research_base.result.nothing", name)
                        .withStyle(ChatFormatting.GRAY));
            } else if (roll < nothing + range) {
                int low = ResearchMaterials.rangeLow(values[i], random);
                results.add(Component.translatable("gregecore.research_base.result.range", name,
                        String.valueOf(low), String.valueOf(low + ResearchMaterials.RANGE_SPAN))
                        .withStyle(ChatFormatting.YELLOW));
            } else {
                results.add(Component.translatable("gregecore.research_base.result.exact", name,
                        String.valueOf(values[i])).withStyle(ChatFormatting.GREEN));
            }
        }
    }

    @Override
    public void addDisplayText(@NotNull List<Component> textList) {
        if (!isFormed()) {
            textList.add(Component.translatable("gtceu.multiblock.invalid_structure").withStyle(ChatFormatting.RED));
            return;
        }
        ResearchNetwork.Result network = ResearchNetwork.scan(this);
        int supercomputers = network.usableSupercomputers();
        int laboratories = network.usableLaboratories();
        if (!network.hasPort()) {
            textList.add(Component.translatable("gregecore.research_network.no_port").withStyle(ChatFormatting.GRAY));
        } else if (network.conflict()) {
            textList.add(Component.translatable("gregecore.research_network.conflict").withStyle(ChatFormatting.RED));
        } else {
            textList.add(Component.translatable("gregecore.research_base.network",
                    String.valueOf(supercomputers), String.valueOf(laboratories)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        textList.add(Component.translatable("gregecore.research_base.odds",
                ResearchMaterials.percent(ResearchMaterials.nothingChance(supercomputers)),
                ResearchMaterials.percent(ResearchMaterials.rangeChance(supercomputers)),
                ResearchMaterials.percent(ResearchMaterials.exactChance(supercomputers))).withStyle(ChatFormatting.YELLOW));
        ItemStack sample = sampleSlot.getStackInSlot(0);
        if (sample.isEmpty()) {
            textList.add(Component.translatable("gregecore.research_base.insert").withStyle(ChatFormatting.GRAY));
        } else {
            int tests = ResearchMaterials.getTests(sample);
            double chance = ResearchMaterials.breakChance(tests, laboratories);
            textList.add(Component.translatable("gregecore.research_base.sample", sample.getHoverName())
                    .withStyle(ChatFormatting.GOLD));
            textList.add(Component.translatable("gregecore.research_base.tests", String.valueOf(tests))
                    .withStyle(ChatFormatting.AQUA));
            if (chance <= 0) {
                textList.add(Component.translatable("gregecore.research_base.safe").withStyle(ChatFormatting.GREEN));
            } else {
                textList.add(Component.translatable("gregecore.research_base.chance", ResearchMaterials.percent(chance))
                        .withStyle(ChatFormatting.RED));
            }
        }
        textList.addAll(results);
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup group = new WidgetGroup(0, 0, 182 + 8, 117 + 8);
        group.addWidget(new DraggableScrollableWidgetGroup(4, 4, 182, 95).setBackground(getScreenTexture())
                .addWidget(new LabelWidget(4, 5, self().getBlockState().getBlock().getDescriptionId()))
                .addWidget(new ComponentPanelWidget(4, 17, this::addDisplayText)
                        .textSupplier(this.getLevel().isClientSide ? null : textList -> {
                            addDisplayText(textList);
                            StructureErrorText.append(this, textList);
                        })
                        .setMaxWidthLimit(170)));
        group.addWidget(new SlotWidget(sampleSlot, 0, 4, 103, true, true)
                .setBackgroundTexture(GuiTextures.SLOT));
        group.addWidget(new ButtonWidget(26, 103, 70, 18,
                new GuiTextureGroup(GuiTextures.BUTTON, new TextTexture("gregecore.gui.research_base.button")),
                clickData -> {
                    if (!clickData.isRemote) {
                        research();
                    }
                }));
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    @Override
    public void attachSideTabs(TabsWidget sideTabs) {
        super.attachSideTabs(sideTabs);
        sideTabs.attachSubTab(new ResearchNetworkPage(this));
    }

    @Override
    public ModularUI createUI(Player entityPlayer) {
        ModularUI ui = super.createUI(entityPlayer);
        ui.registerCloseListener(results::clear);
        return ui;
    }

    @Override
    public void onMachineRemoved() {
        clearInventory(sampleSlot);
    }

    public static final MachineDefinition KADATH_RESEARCH_BASE = REGISTRATE
            .multiblock("kadath_research_base", KadathResearchBase::new)
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GregERecipeTypes.DUMMYRECIPE)
            .appearanceBlock(GTBlocks.HIGH_POWER_CASING)
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("CCC", "CCC", "CCC")
                    .aisle("CCC", "C#C", "CCC")
                    .aisle("CCC", "CSC", "CCC")
                    .where('S', Predicates.controller(Predicates.blocks(definition.getBlock())))
                    .where('C', Predicates.blocks(GTBlocks.HIGH_POWER_CASING.get())
                            .or(Predicates.abilities(ResearchLinkPortPartMachine.RESEARCH_LINK).setMaxGlobalLimited(1)))
                    .where('#', Predicates.any())
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/hpca/high_power_casing"),
                    GTCEu.id("block/multiblock/research_station"))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.kadath_research_base1").withStyle(style -> style.withColor(0xFFD700)))
            .tooltips(Component.translatable("info.gregecore.dashline"))
            .tooltips(Component.translatable("info.gregecore.kadath_research_base2").withStyle(ChatFormatting.AQUA))
            .tooltips(Component.translatable("info.gregecore.kadath_research_base3").withStyle(ChatFormatting.RED))
            .tooltips(Component.translatable("info.gregecore.kadath_research_base4").withStyle(ChatFormatting.GRAY))
            .register();

    public static void init() {
    }
}
