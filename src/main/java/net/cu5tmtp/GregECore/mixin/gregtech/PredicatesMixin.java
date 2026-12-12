package net.cu5tmtp.GregECore.mixin.gregtech;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless.WirelessPartAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = Predicates.class, remap = false)
public abstract class PredicatesMixin {

    @ModifyVariable(
            method = "abilities([Lcom/gregtechceu/gtceu/api/machine/multiblock/PartAbility;)Lcom/gregtechceu/gtceu/api/pattern/TraceabilityPredicate;",
            at = @At("HEAD"),
            argsOnly = true
    )
    private static PartAbility[] grege$addWirelessSubstationInput(PartAbility[] abilities) {
        return WirelessPartAbilities.extendSubstationInputs(abilities);
    }
}
