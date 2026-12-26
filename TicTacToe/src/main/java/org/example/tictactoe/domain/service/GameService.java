package org.example.tictactoe.domain.service;

import org.example.tictactoe.domain.model.CurrentGame;

public interface GameService {
    CurrentGame getNextMove(CurrentGame currentGame);

    void validateBoard(CurrentGame currentGame);

    boolean isGameOver(CurrentGame currentGame);
}