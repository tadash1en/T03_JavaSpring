package org.example.tictactoe.web.model;

import java.util.UUID;

public record CurrentGameDto(UUID id, GameBoardDto board) {
}
