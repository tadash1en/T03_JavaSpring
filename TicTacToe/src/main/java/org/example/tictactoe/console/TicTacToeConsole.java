package org.example.tictactoe.console;

import org.example.tictactoe.web.model.CurrentGameDto;
import org.example.tictactoe.web.model.ErrorResponseDto;
import org.example.tictactoe.web.model.GameBoardDto;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.Scanner;
import java.util.UUID;

public final class TicTacToeConsole {
    private static final int SIZE = 3;
    private static final int EMPTY = 0;
    private static final int PLAYER_X = 1;
    private static final int COMPUTER_O = 2;
    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private final String baseUrl;
    private final Scanner scanner;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private TicTacToeConsole(String baseUrl, Scanner scanner) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.scanner = scanner;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        this.objectMapper = new ObjectMapper();
    }

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : DEFAULT_BASE_URL;
        try (Scanner scanner = new Scanner(System.in)) {
            new TicTacToeConsole(baseUrl, scanner).run();
        }
    }

    private void run() {
        printBanner();
        UUID gameId = UUID.randomUUID();
        int[][] board = emptyBoard();

        while (true) {
            printBoard(board);

            if (isGameOver(board)) {
                printResult(board);
                System.out.print("Новая игра? (Enter — да, q — выход): ");
                System.out.flush();
                if (!scanner.hasNextLine()) {
                    return;
                }
                String answer = scanner.nextLine().trim();
                if (answer.equalsIgnoreCase("q")) {
                    System.out.println("Выход.");
                    return;
                }
                gameId = UUID.randomUUID();
                board = emptyBoard();
                System.out.println("Начата новая игра: " + gameId);
                continue;
            }

            Move move = readMove(board);
            if (move == null) {
                System.out.println("Выход.");
                return;
            }

            board[move.row()][move.column()] = PLAYER_X;
            CurrentGameDto request = new CurrentGameDto(gameId, new GameBoardDto(board));

            try {
                HttpResponse<String> response = send(request);
                if (response.statusCode() != 200) {
                    System.out.println("Ошибка сервера: HTTP " + response.statusCode());
                    System.out.println(errorMessage(response.body()));
                    board[move.row()][move.column()] = EMPTY;
                    continue;
                }

                CurrentGameDto updatedGame = objectMapper.readValue(response.body(), CurrentGameDto.class);
                if (updatedGame.board() == null || updatedGame.board().cells() == null) {
                    System.out.println("Сервер вернул некорректную доску.");
                    return;
                }
                board = copy(updatedGame.board().cells());
                System.out.println("Компьютер сделал ход.");
            } catch (ConnectException exception) {
                System.out.println("Не удалось подключиться к серверу " + baseUrl + ".");
                System.out.println("Сначала запусти TicTacToeApplication.");
                return;
            } catch (IOException exception) {
                System.out.println("Ошибка сети: " + exception.getMessage());
                return;
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.out.println("Запрос был прерван.");
                return;
            } catch (JacksonException exception) {
                System.out.println("Не удалось разобрать ответ сервера: " + exception.getMessage());
                return;
            }
        }
    }

    private HttpResponse<String> send(CurrentGameDto game) throws IOException, InterruptedException {
        String body = objectMapper.writeValueAsString(game);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(baseUrl + "/game/" + game.id())).timeout(Duration.ofSeconds(10)).header("Content-Type", "application/json").header("Accept", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private Move readMove(int[][] board) {
        while (true) {
            System.out.print("Введите строку и столбец (1-3) или q для выхода: ");
            System.out.flush();
            if (!scanner.hasNextLine()) {
                return null;
            }

            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("q")) {
                return null;
            }

            String[] parts = line.replace(',', ' ').split("\\s+");
            if (parts.length != 2) {
                System.out.println("Нужно ввести два числа, например: 2 2.");
                continue;
            }

            try {
                int row = Integer.parseInt(parts[0]) - 1;
                int column = Integer.parseInt(parts[1]) - 1;
                if (row < 0 || row >= SIZE || column < 0 || column >= SIZE) {
                    System.out.println("Координаты должны быть от 1 до 3.");
                    continue;
                }
                if (board[row][column] != EMPTY) {
                    System.out.println("Эта клетка уже занята.");
                    continue;
                }
                return new Move(row, column);
            } catch (NumberFormatException exception) {
                System.out.println("Строка и столбец должны быть числами.");
            }
        }
    }

    private void printBanner() {
        System.out.println("Крестики-нолики в терминале");
        System.out.println("Вы играете за X, компьютер — за O.");
        System.out.println("Сервер: " + baseUrl);
        System.out.println();
    }

    private void printBoard(int[][] board) {
        System.out.println("    1   2   3");
        System.out.println("  +---+---+---+");
        for (int row = 0; row < SIZE; row++) {
            System.out.printf("%d | %s | %s | %s |%n", row + 1, symbol(board[row][0]), symbol(board[row][1]), symbol(board[row][2]));
            System.out.println("  +---+---+---+");
        }
        System.out.println();
    }

    private String errorMessage(String body) {
        if (body == null || body.isBlank()) {
            return "Сервер не вернул описание ошибки.";
        }
        try {
            ErrorResponseDto error = objectMapper.readValue(body, ErrorResponseDto.class);
            return error.message() == null ? body : error.message();
        } catch (JacksonException exception) {
            return body;
        }
    }

    private void printResult(int[][] board) {
        if (hasWinner(board, PLAYER_X)) {
            System.out.println("Вы победили!");
        } else if (hasWinner(board, COMPUTER_O)) {
            System.out.println("Компьютер победил.");
        } else {
            System.out.println("Ничья.");
        }
    }

    private boolean isGameOver(int[][] board) {
        return hasWinner(board, PLAYER_X) || hasWinner(board, COMPUTER_O) || isFull(board);
    }

    private boolean hasWinner(int[][] board, int player) {
        for (int index = 0; index < SIZE; index++) {
            if (board[index][0] == player && board[index][1] == player && board[index][2] == player) {
                return true;
            }
            if (board[0][index] == player && board[1][index] == player && board[2][index] == player) {
                return true;
            }
        }
        return (board[0][0] == player && board[1][1] == player && board[2][2] == player) || (board[0][2] == player && board[1][1] == player && board[2][0] == player);
    }

    private boolean isFull(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    private String symbol(int cell) {
        return switch (cell) {
            case PLAYER_X -> "X";
            case COMPUTER_O -> "O";
            default -> " ";
        };
    }

    private int[][] emptyBoard() {
        return new int[SIZE][SIZE];
    }

    private int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int row = 0; row < source.length; row++) {
            result[row] = Arrays.copyOf(source[row], source[row].length);
        }
        return result;
    }

    private record Move(int row, int column) {
    }
}