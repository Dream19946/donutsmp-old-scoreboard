package dev.oldboard;

import org.jetbrains.annotations.Nullable;

/**
 * DonutSMP's overworld region map: +-225000 blocks split into a 9x9 grid of 50000-block cells.
 * Cell: col = (x + 225000) / 50000, row = (z + 225000) / 50000.
 */
public final class Regions {
    private static final int HALF_SIZE = 225000;
    private static final int CELL_SIZE = 50000;

    // One string per row (north to south), one letter per column (west to east).
    // C = EU Central, W = EU West, E = NA East, N = NA West, A = Asia, O = Oceania
    private static final String[] GRID = {
            "ONNNEEEEE",
            "ONNNEEEEE",
            "ONNNEEEEE",
            "OOONEEEEE",
            "AAAAEEEEE",
            "AWWCCCCCE",
            "AWWCCCCCC",
            "CWCCCCCCC",
            "CWWWWWWWC",
    };

    private Regions() {
    }

    /** Region name at the given block position, or null outside the map. */
    public static @Nullable String at(double x, double z) {
        int col = Math.floorDiv((int) Math.floor(x) + HALF_SIZE, CELL_SIZE);
        int row = Math.floorDiv((int) Math.floor(z) + HALF_SIZE, CELL_SIZE);
        if (row < 0 || row >= GRID.length || col < 0 || col >= GRID[row].length()) {
            return null;
        }
        return switch (GRID[row].charAt(col)) {
            case 'C' -> "EU Central";
            case 'W' -> "EU West";
            case 'E' -> "NA East";
            case 'N' -> "NA West";
            case 'A' -> "Asia";
            case 'O' -> "Oceania";
            default -> null;
        };
    }
}
