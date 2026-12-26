package org.example.tictactoe.datasource.mapper;

import org.example.tictactoe.datasource.model.GameBoardData;
import org.example.tictactoe.domain.model.GameBoard;

import java.util.Objects;

public final class GameBoardDataMapper {

    public GameBoardData toData(GameBoard board) {
        Objects.requireNonNull(board, "Board must not be null");
        return new GameBoardData(board.toArray());
    }

    public GameBoard toDomain(GameBoardData data) {
        Objects.requireNonNull(data, "Data must not be null");
        return new GameBoard(data.getCells());
    }
}