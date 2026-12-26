package org.example.tictactoe.datasource.repository;

import org.example.tictactoe.datasource.model.CurrentGameData;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class InMemoryGameRepository implements GameRepository {
    private final GameStorage storage;

    public InMemoryGameRepository(GameStorage storage) {
        this.storage = Objects.requireNonNull(storage, "Storage must not be null");
    }

    @Override
    public Optional<CurrentGameData> findById(UUID id) {
        return storage.findById(id);
    }

    @Override
    public void save(CurrentGameData game) {
        storage.save(game);
    }
}