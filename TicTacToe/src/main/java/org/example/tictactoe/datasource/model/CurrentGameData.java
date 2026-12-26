package org.example.tictactoe.datasource.model;

import java.util.Objects;
import java.util.UUID;

public record CurrentGameData(UUID id, GameBoardData board) {
    public CurrentGameData {
        Objects.requireNonNull(id, "Id must not be null");
        Objects.requireNonNull(board, "Board must not be null");
    }

    public UUID getId() {
        return id;
    }

    public GameBoardData getBoard() {
        return board;
    }
}