package net.cu5tmtp.GregECore.mixin.gregtech;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.structure.StructureErrorText;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;
import java.util.function.Consumer;

@Mixin(value = WorkableElectricMultiblockMachine.class, remap = false)
public abstract class WorkableElectricMultiblockMachineMixin {

    @ModifyArg(
            method = "createUIWidget",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/lowdragmc/lowdraglib/gui/widget/ComponentPanelWidget;textSupplier(Ljava/util/function/Consumer;)Lcom/lowdragmc/lowdraglib/gui/widget/ComponentPanelWidget;"
            )
    )
    private Consumer<List<Component>> grege$appendStructureDetails(Consumer<List<Component>> original) {
        if (original == null) return null;
        WorkableElectricMultiblockMachine self = (WorkableElectricMultiblockMachine) (Object) this;
        return textList -> {
            original.accept(textList);
            StructureErrorText.append(self, textList);
        };
    }
}
