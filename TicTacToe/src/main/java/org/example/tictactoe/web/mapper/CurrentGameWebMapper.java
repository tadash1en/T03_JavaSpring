package org.example.tictactoe.web.mapper;

import org.example.tictactoe.domain.model.CurrentGame;
import org.example.tictactoe.web.model.CurrentGameDto;

import java.util.Objects;

public final class CurrentGameWebMapper {
    private final GameBoardWebMapper boardMapper;

    public CurrentGameWebMapper(GameBoardWebMapper boardMapper) {
        this.boardMapper = Objects.requireNonNull(boardMapper, "Board mapper must not be null");
    }

    public CurrentGame toDomain(CurrentGameDto dto) {
        Objects.requireNonNull(dto, "Game must not be null");
        if (dto.id() == null) {
            throw new IllegalArgumentException("Game id must not be null");
        }
        if (dto.board() == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        return new CurrentGame(dto.id(), boardMapper.toDomain(dto.board()));
    }

    public CurrentGameDto toWeb(CurrentGame game) {
        Objects.requireNonNull(game, "Game must not be null");
        return new CurrentGameDto(game.getId(), boardMapper.toWeb(game.getBoard()));
    }
}
