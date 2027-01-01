package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider;

import net.cu5tmtp.GregECore.block.collider.ColliderPipeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class ColliderLinks {

    public static final int DIRECTIONS = 8;

    private static final int[] STEP_X = {0, 1, 1, 1, 0, -1, -1, -1};
    private static final int[] STEP_Z = {-1, -1, 0, 1, 1, 1, 0, -1};

    private ColliderLinks() {}

    public static BlockPos relative(BlockPos pos, int direction) {
        return pos.offset(STEP_X[direction], 0, STEP_Z[direction]);
    }

    public static int opposite(int direction) {
        return direction + 4 & 7;
    }

    public static int turn(int from, int to) {
        int difference = Math.abs(from - to);
        return Math.min(difference, DIRECTIONS - difference);
    }

    public static int fromDirection(Direction direction) {
        return switch (direction) {
            case EAST -> 2;
            case SOUTH -> 4;
            case WEST -> 6;
            default -> 0;
        };
    }

    public static boolean has(int links, int direction) {
        return (links & 1 << direction) != 0;
    }

    public static boolean isStraight(int links) {
        return Integer.bitCount(links) == 2 && (links >> 4 & 15) == (links & 15);
    }

    public static int scan(ColliderPipes pipes, BlockPos pos, ColliderPipeType type) {
        ColliderPipeType[] around = new ColliderPipeType[DIRECTIONS];
        for (int direction = 0; direction < DIRECTIONS; direction++) {
            around[direction] = pipes.typeAt(relative(pos, direction));
        }
        int links = 0;
        for (int direction = 0; direction < DIRECTIONS; direction++) {
            if (around[direction] != null && isLinked(around, direction, type)) {
                links |= 1 << direction;
            }
        }
        return links;
    }

    private static boolean isLinked(ColliderPipeType[] around, int direction, ColliderPipeType type) {
        if (type == ColliderPipeType.SWITCH || around[direction] == ColliderPipeType.SWITCH) {
            return true;
        }
        for (int other = 0; other < DIRECTIONS; other++) {
            if (around[other] == ColliderPipeType.SWITCH && touches(direction, other)) {
                return false;
            }
        }
        boolean diagonal = (direction & 1) == 1;
        return !diagonal || around[direction - 1] == null && around[direction + 1 & 7] == null;
    }

    private static boolean touches(int first, int second) {
        return Math.abs(STEP_X[first] - STEP_X[second]) <= 1 && Math.abs(STEP_Z[first] - STEP_Z[second]) <= 1;
    }
}
