package org.example.tictactoe.datasource.model;

import java.util.Arrays;
import java.util.Objects;

public record GameBoardData(int[][] cells) {
    public GameBoardData {
        cells = copy(Objects.requireNonNull(cells, "Cells must not be null"));
    }

    public int[][] getCells() {
        return copy(cells);
    }

    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int row = 0; row < source.length; row++) {
            result[row] = Arrays.copyOf(source[row], source[row].length);
        }
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GameBoardData gameBoardData)) {
            return false;
        }
        return Arrays.deepEquals(cells, gameBoardData.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(cells);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(cells);
    }
}