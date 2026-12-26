package org.example.tictactoe.datasource.repository;

import org.example.tictactoe.datasource.model.CurrentGameData;

import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    Optional<CurrentGameData> findById(UUID id);

    void save(CurrentGameData game);
}