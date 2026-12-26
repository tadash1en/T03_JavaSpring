package org.example.tictactoe.datasource.mapper;

import org.example.tictactoe.datasource.model.CurrentGameData;
import org.example.tictactoe.domain.model.CurrentGame;

import java.util.Objects;

public final class CurrentGameDataMapper {
    private final GameBoardDataMapper boardMapper;

    public CurrentGameDataMapper(GameBoardDataMapper boardMapper) {
        this.boardMapper = Objects.requireNonNull(boardMapper, "Board mapper must not be null");
    }

    public CurrentGameData toData(CurrentGame game) {
        Objects.requireNonNull(game, "Game must not be null");
        return new CurrentGameData(game.getId(), boardMapper.toData(game.getBoard()));
    }

    public CurrentGame toDomain(CurrentGameData data) {
        Objects.requireNonNull(data, "Data must not be null");
        return new CurrentGame(data.getId(), boardMapper.toDomain(data.getBoard()));
    }
}