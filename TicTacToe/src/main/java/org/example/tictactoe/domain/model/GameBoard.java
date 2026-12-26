package org.example.tictactoe.domain.model;

import java.util.Arrays;

public final class GameBoard {
    public static final int SIZE = 3;
    public static final int EMPTY = 0;
    public static final int PLAYER_X = 1;
    public static final int COMPUTER_O = 2;

    private final int[][] cells;

    public GameBoard(int[][] cells) {
        validateCells(cells);
        this.cells = copy(cells);
    }

    public int getCell(int row, int column) {
        checkCoordinates(row, column);
        return cells[row][column];
    }

    public boolean isEmpty(int row, int column) {
        return getCell(row, column) == EMPTY;
    }

    public boolean isFull() {
        for (int[] row : cells) {
            for (int cell : row) {
                if (cell == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public GameBoard withMove(int row, int column, int value) {
        checkCoordinates(row, column);
        if (value != PLAYER_X && value != COMPUTER_O) {
            throw new IllegalArgumentException("Move value must be PLAYER_X or COMPUTER_O");
        }
        int[][] updatedCells = copy(cells);
        updatedCells[row][column] = value;
        return new GameBoard(updatedCells);
    }

    public int[][] toArray() {
        return copy(cells);
    }

    private static void validateCells(int[][] cells) {
        if (cells == null) {
            throw new IllegalArgumentException("Cells must not be null");
        }
        if (cells.length != SIZE) {
            throw new IllegalArgumentException("Board must have " + SIZE + " rows");
        }
        for (int row = 0; row < SIZE; row++) {
            if (cells[row] == null || cells[row].length != SIZE) {
                throw new IllegalArgumentException("Each row must have " + SIZE + " cells");
            }
            for (int cell : cells[row]) {
                if (cell != EMPTY && cell != PLAYER_X && cell != COMPUTER_O) {
                    throw new IllegalArgumentException("Cell value must be EMPTY, PLAYER_X or COMPUTER_O");
                }
            }
        }
    }

    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int row = 0; row < source.length; row++) {
            result[row] = Arrays.copyOf(source[row], source[row].length);
        }
        return result;
    }

    private static void checkCoordinates(int row, int column) {
        if (row < 0 || row >= SIZE || column < 0 || column >= SIZE) {
            throw new IllegalArgumentException("Coordinates are outside the board");
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GameBoard gameBoard)) {
            return false;
        }
        return Arrays.deepEquals(cells, gameBoard.cells);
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