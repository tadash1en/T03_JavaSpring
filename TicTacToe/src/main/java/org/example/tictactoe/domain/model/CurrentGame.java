package org.example.tictactoe.domain.model;

import java.util.Objects;
import java.util.UUID;

public final class CurrentGame {
    private final UUID id;
    private final GameBoard board;

    public CurrentGame(UUID id, GameBoard board) {
        this.id = Objects.requireNonNull(id, "Id must not be null");
        this.board = Objects.requireNonNull(board, "Board must not be null");
    }

    public UUID getId() {
        return id;
    }

    public GameBoard getBoard() {
        return board;
    }

    public CurrentGame withBoard(GameBoard board) {
        return new CurrentGame(id, board);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CurrentGame currentGame)) {
            return false;
        }
        return id.equals(currentGame.id) && board.equals(currentGame.board);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, board);
    }

    @Override
    public String toString() {
        return "CurrentGame{id=" + id + ", board=" + board + '}';
    }
}