package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder.RingShape.Cell;

final class LauncherRoom {

    static final int TUNNEL_REACH = 1;

    private static final int SIDE = 2;
    private static final int FRONT = 4;

    private LauncherRoom() {}

    static boolean contains(Cell cell) {
        int x = Math.abs(cell.u() / 2);
        int z = cell.v() / 2;
        return x <= TUNNEL_REACH && Math.abs(z) == 1 || x <= SIDE && z > 0 && z <= FRONT;
    }
}
