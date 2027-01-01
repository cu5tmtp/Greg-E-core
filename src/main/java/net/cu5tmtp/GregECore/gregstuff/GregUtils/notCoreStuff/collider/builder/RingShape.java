package net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.builder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class RingShape {

    record Cell(int u, int v) {

        Cell plus(int du, int dv) {
            return new Cell(u + du, v + dv);
        }

        Cell plus(Cell other) {
            return plus(other.u, other.v);
        }

        Cell opposite() {
            return new Cell(-u, -v);
        }

        Cell turned(int quarters) {
            Cell cell = this;
            for (int i = 0; i < quarters; i++) {
                cell = new Cell(cell.v, -cell.u);
            }
            return cell;
        }
    }

    private static final Map<Integer, List<Cell>> RINGS = new ConcurrentHashMap<>();

    private RingShape() {}

    static List<Cell> ring(int diameter) {
        return RINGS.computeIfAbsent(diameter, RingShape::create);
    }

    static Cell tunnel(int diameter) {
        return new Cell(1 - diameter % 2, diameter - 1);
    }

    static int topRow(int diameter) {
        return 1 - diameter;
    }

    static List<Integer> flat(int diameter) {
        List<Integer> flat = new ArrayList<>();
        for (Cell cell : ring(diameter)) {
            if (cell.v() == topRow(diameter)) {
                flat.add(cell.u());
            }
        }
        flat.sort(Comparator.naturalOrder());
        return flat.subList(1, flat.size() - 1);
    }

    private static List<Cell> create(int diameter) {
        List<Cell> cells = new ArrayList<>();
        for (int u = 1 - diameter; u < diameter; u += 2) {
            for (int v = 1 - diameter; v < diameter; v += 2) {
                if (isInside(u, v, diameter) && !(isInside(u - 2, v, diameter) && isInside(u + 2, v, diameter) &&
                        isInside(u, v - 2, diameter) && isInside(u, v + 2, diameter))) {
                    cells.add(new Cell(u, v));
                }
            }
        }
        cells.sort(Comparator.comparingDouble(cell -> -Math.atan2(cell.v(), cell.u())));
        return List.copyOf(cells);
    }

    private static boolean isInside(int u, int v, int diameter) {
        return u * u + v * v < diameter * diameter;
    }
}
