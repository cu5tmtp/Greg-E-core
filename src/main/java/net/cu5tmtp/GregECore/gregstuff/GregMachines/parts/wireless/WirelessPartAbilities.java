package net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.wireless;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import java.util.Arrays;

public final class WirelessPartAbilities {

    public static final PartAbility WIRELESS_SUBSTATION_INPUT = new PartAbility("wireless_substation_input");

    private WirelessPartAbilities() {
    }

    public static PartAbility[] extendSubstationInputs(PartAbility[] abilities) {
        if (abilities == null || abilities.length != 3) return abilities;
        if (abilities[0] != PartAbility.INPUT_ENERGY ||
                abilities[1] != PartAbility.SUBSTATION_INPUT_ENERGY ||
                abilities[2] != PartAbility.INPUT_LASER) {
            return abilities;
        }
        PartAbility[] extended = Arrays.copyOf(abilities, abilities.length + 1);
        extended[abilities.length] = WIRELESS_SUBSTATION_INPUT;
        return extended;
    }
}
