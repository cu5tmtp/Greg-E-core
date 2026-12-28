package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.research;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import net.cu5tmtp.GregECore.block.ResearchConduitBlock;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ResearchBase;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ResearchSupercomputer;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.kadath.research.ResearchSupportMachine;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.parts.research.ResearchLinkPortPartMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ResearchNetwork {

    public static final int MAX_CONDUITS = 1024;

    public enum DeviceType {
        BASE, SUPERCOMPUTER, LABORATORY
    }

    public record Device(DeviceType type, IMultiController controller, BlockPos pos, boolean online) {
    }

    public record Result(boolean hasPort, int bases, int supercomputers, int laboratories, int conduits,
                         List<Device> devices) {

        public static final Result NONE = new Result(false, 0, 0, 0, 0, List.of());

        public boolean conflict() {
            return bases > 1;
        }

        public int usableSupercomputers() {
            return conflict() ? 0 : supercomputers;
        }

        public int usableLaboratories() {
            return conflict() ? 0 : laboratories;
        }
    }

    private ResearchNetwork() {
    }

    public static Result scan(IMultiController controller) {
        Level level = controller.self().getLevel();
        if (level == null || level.isClientSide) {
            return Result.NONE;
        }
        Set<BlockPos> ports = new HashSet<>();
        for (IMultiPart part : controller.getParts()) {
            if (part instanceof ResearchLinkPortPartMachine port) {
                ports.add(port.getPos());
            }
        }
        if (ports.isEmpty()) {
            return Result.NONE;
        }
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos start : Set.copyOf(ports)) {
            visit(level, start, false, visited, queue, ports);
        }
        int walked = 0;
        while (!queue.isEmpty() && walked < MAX_CONDUITS) {
            BlockPos pos = queue.poll();
            walked++;
            visit(level, pos, true, visited, queue, ports);
        }
        Set<IMultiController> controllers = new HashSet<>();
        for (BlockPos pos : ports) {
            if (level.isLoaded(pos) && MetaMachine.getMachine(level, pos) instanceof ResearchLinkPortPartMachine port) {
                controllers.addAll(port.getControllers());
            }
        }
        int bases = 0;
        int supercomputers = 0;
        int laboratories = 0;
        List<Device> devices = new ArrayList<>();
        for (IMultiController found : controllers) {
            if (!found.isFormed()) {
                continue;
            }
            BlockPos pos = found.self().getPos();
            if (found instanceof ResearchBase) {
                bases++;
                devices.add(new Device(DeviceType.BASE, found, pos, true));
            } else if (found instanceof ResearchSupportMachine support) {
                boolean supercomputer = support instanceof ResearchSupercomputer;
                boolean online = support.isOnline();
                devices.add(new Device(supercomputer ? DeviceType.SUPERCOMPUTER : DeviceType.LABORATORY, found, pos, online));
                if (online && supercomputer) {
                    supercomputers++;
                } else if (online) {
                    laboratories++;
                }
            }
        }
        devices.sort(Comparator.comparing(Device::type).thenComparing(Device::pos));
        return new Result(true, bases, supercomputers, laboratories, visited.size(),
                List.copyOf(devices));
    }

    private static void visit(Level level, BlockPos pos, boolean fromConduit, Set<BlockPos> visited,
                              Deque<BlockPos> queue, Set<BlockPos> ports) {
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (!level.isLoaded(next)) {
                continue;
            }
            BlockState state = level.getBlockState(next);
            if (state.getBlock() instanceof ResearchConduitBlock) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            } else if (fromConduit && ResearchLinkPortPartMachine.isPort(state)) {
                ports.add(next);
            }
        }
    }
}
