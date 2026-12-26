package org.example.tictactoe.web.mapper;

import org.example.tictactoe.domain.model.GameBoard;
import org.example.tictactoe.web.model.GameBoardDto;

import java.util.Objects;

public final class GameBoardWebMapper {

    public GameBoardDto toWeb(GameBoard board) {
        Objects.requireNonNull(board, "Board must not be null");
        return new GameBoardDto(board.toArray());
    }

    public GameBoard toDomain(GameBoardDto dto) {
        Objects.requireNonNull(dto, "Board must not be null");
        return new GameBoard(dto.cells());
    }
}
