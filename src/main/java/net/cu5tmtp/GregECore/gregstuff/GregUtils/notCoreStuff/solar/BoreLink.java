package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.solar;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import net.cu5tmtp.GregECore.block.solar.BorePipeBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarDrill;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.solar.SolarExtractor;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.solar.BorePortPartMachine;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.misc.PipeLine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public record BoreLink(@Nullable SolarDrill drill, boolean conflict) {

    public static final BoreLink NONE = new BoreLink(null, false);

    public static BoreLink scan(SolarExtractor extractor) {
        Level level = extractor.getLevel();
        if (level == null || level.isClientSide) {
            return NONE;
        }
        Set<BlockPos> ports = new HashSet<>();
        for (IMultiPart part : extractor.getParts()) {
            if (part instanceof BorePortPartMachine port) {
                ports.add(port.getPos());
            }
        }
        PipeLine line = PipeLine.scan(level, ports, BorePipeBlock::isPipe, BorePortPartMachine::isPort);
        Set<SolarDrill> drills = new HashSet<>();
        Set<SolarExtractor> extractors = new HashSet<>();
        for (BlockPos pos : line.ports()) {
            if (!level.isLoaded(pos) || !(MetaMachine.getMachine(level, pos) instanceof BorePortPartMachine port)) {
                continue;
            }
            for (IMultiController controller : port.getControllers()) {
                BlockPos controllerPos = controller.self().getPos();
                if (!controller.isFormed() || !level.isLoaded(controllerPos) ||
                        MetaMachine.getMachine(level, controllerPos) != controller.self()) {
                    continue;
                }
                if (controller instanceof SolarDrill drill) {
                    drills.add(drill);
                } else if (controller instanceof SolarExtractor other) {
                    extractors.add(other);
                }
            }
        }
        if (extractors.size() > 1 || drills.size() > 1) {
            return new BoreLink(null, true);
        }
        return drills.isEmpty() ? NONE : new BoreLink(drills.iterator().next(), false);
    }
}
