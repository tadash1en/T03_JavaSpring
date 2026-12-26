package org.example.tictactoe.datasource.repository;

import org.example.tictactoe.datasource.model.CurrentGameData;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class GameStorage {
    private final ConcurrentMap<UUID, CurrentGameData> games = new ConcurrentHashMap<>();

    public Optional<CurrentGameData> findById(UUID id) {
        return Optional.ofNullable(games.get(Objects.requireNonNull(id, "Id must not be null")));
    }

    public void save(CurrentGameData game) {
        Objects.requireNonNull(game, "Game must not be null");
        games.put(game.getId(), game);
    }
}