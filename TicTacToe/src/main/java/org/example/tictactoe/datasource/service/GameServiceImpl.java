package org.example.tictactoe.datasource.service;

import org.example.tictactoe.datasource.mapper.CurrentGameDataMapper;
import org.example.tictactoe.datasource.model.CurrentGameData;
import org.example.tictactoe.datasource.repository.GameRepository;
import org.example.tictactoe.domain.model.CurrentGame;
import org.example.tictactoe.domain.model.GameBoard;
import org.example.tictactoe.domain.service.GameService;
import org.example.tictactoe.domain.service.InvalidBoardException;

import java.util.Objects;
import java.util.Optional;

public class GameServiceImpl implements GameService {
    private static final int WIN_SCORE = 10;

    private final GameRepository repository;
    private final CurrentGameDataMapper mapper;

    public GameServiceImpl(GameRepository repository, CurrentGameDataMapper mapper) {
        this.repository = Objects.requireNonNull(repository, "Repository must not be null");
        this.mapper = Objects.requireNonNull(mapper, "Mapper must not be null");
    }

    @Override
    public CurrentGame getNextMove(CurrentGame currentGame) {
        Objects.requireNonNull(currentGame, "Game must not be null");

        if (isGameOver(currentGame)) {
            repository.save(mapper.toData(currentGame));
            return currentGame;
        }

        Move move = findBestMove(currentGame.getBoard());
        CurrentGame updatedGame = currentGame.withBoard(currentGame.getBoard().withMove(
                move.row(),
                move.column(),
                GameBoard.COMPUTER_O
        ));

        repository.save(mapper.toData(updatedGame));
        return updatedGame;
    }

    @Override
    public void validateBoard(CurrentGame currentGame) {
        Objects.requireNonNull(currentGame, "Game must not be null");

        Optional<CurrentGameData> storedGame = repository.findById(currentGame.getId());
        GameBoard previousBoard;
        if (storedGame.isPresent()) {
            CurrentGame previousGame = mapper.toDomain(storedGame.get());
            if (isGameOver(previousGame)) {
                throw new InvalidBoardException("Game is already over");
            }
            previousBoard = previousGame.getBoard();
        } else {
            previousBoard = new GameBoard(new int[GameBoard.SIZE][GameBoard.SIZE]);
        }

        validatePlayerMove(previousBoard, currentGame.getBoard());
    }

    @Override
    public boolean isGameOver(CurrentGame currentGame) {
        Objects.requireNonNull(currentGame, "Game must not be null");
        GameBoard board = currentGame.getBoard();
        return hasWinner(board) || board.isFull();
    }

    private void validatePlayerMove(GameBoard previousBoard, GameBoard submittedBoard) {
        int changedCells = 0;
        for (int row = 0; row < GameBoard.SIZE; row++) {
            for (int column = 0; column < GameBoard.SIZE; column++) {
                int previousValue = previousBoard.getCell(row, column);
                int submittedValue = submittedBoard.getCell(row, column);
                if (previousValue == submittedValue) {
                    continue;
                }
                if (previousValue != GameBoard.EMPTY || submittedValue != GameBoard.PLAYER_X) {
                    throw new InvalidBoardException("Previous moves cannot be changed");
                }
                changedCells++;
            }
        }
        if (changedCells != 1) {
            throw new InvalidBoardException("Exactly one new player move is required");
        }
    }

    private Move findBestMove(GameBoard board) {
        int bestScore = Integer.MIN_VALUE;
        Move bestMove = null;
        for (int row = 0; row < GameBoard.SIZE; row++) {
            for (int column = 0; column < GameBoard.SIZE; column++) {
                if (!board.isEmpty(row, column)) {
                    continue;
                }
                GameBoard nextBoard = board.withMove(row, column, GameBoard.COMPUTER_O);
                int score = minimax(nextBoard, false, 0);
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Move(row, column);
                }
            }
        }
        return bestMove;
    }

    private int minimax(GameBoard board, boolean maximizing, int depth) {
        if (hasWinner(board, GameBoard.COMPUTER_O)) {
            return WIN_SCORE - depth;
        }
        if (hasWinner(board, GameBoard.PLAYER_X)) {
            return depth - WIN_SCORE;
        }
        if (board.isFull()) {
            return 0;
        }

        if (maximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int row = 0; row < GameBoard.SIZE; row++) {
                for (int column = 0; column < GameBoard.SIZE; column++) {
                    if (!board.isEmpty(row, column)) {
                        continue;
                    }
                    GameBoard nextBoard = board.withMove(row, column, GameBoard.COMPUTER_O);
                    bestScore = Math.max(bestScore, minimax(nextBoard, false, depth + 1));
                }
            }
            return bestScore;
        }

        int bestScore = Integer.MAX_VALUE;
        for (int row = 0; row < GameBoard.SIZE; row++) {
            for (int column = 0; column < GameBoard.SIZE; column++) {
                if (!board.isEmpty(row, column)) {
                    continue;
                }
                GameBoard nextBoard = board.withMove(row, column, GameBoard.PLAYER_X);
                bestScore = Math.min(bestScore, minimax(nextBoard, true, depth + 1));
            }
        }
        return bestScore;
    }

    private boolean hasWinner(GameBoard board) {
        return hasWinner(board, GameBoard.PLAYER_X) || hasWinner(board, GameBoard.COMPUTER_O);
    }

    private boolean hasWinner(GameBoard board, int player) {
        for (int index = 0; index < GameBoard.SIZE; index++) {
            if (board.getCell(index, 0) == player
                    && board.getCell(index, 1) == player
                    && board.getCell(index, 2) == player) {
                return true;
            }
            if (board.getCell(0, index) == player
                    && board.getCell(1, index) == player
                    && board.getCell(2, index) == player) {
                return true;
            }
        }
        boolean mainDiagonal = board.getCell(0, 0) == player
                && board.getCell(1, 1) == player
                && board.getCell(2, 2) == player;
        boolean secondaryDiagonal = board.getCell(0, 2) == player
                && board.getCell(1, 1) == player
                && board.getCell(2, 0) == player;
        return mainDiagonal || secondaryDiagonal;
    }

    private record Move(int row, int column) {
    }
}