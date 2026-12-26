package org.example.tictactoe.web.controller;

import org.example.tictactoe.domain.model.CurrentGame;
import org.example.tictactoe.domain.service.GameService;
import org.example.tictactoe.web.mapper.CurrentGameWebMapper;
import org.example.tictactoe.web.model.CurrentGameDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/game")
public class GameController {
    private final GameService gameService;
    private final CurrentGameWebMapper mapper;

    public GameController(GameService gameService, CurrentGameWebMapper mapper) {
        this.gameService = Objects.requireNonNull(gameService, "Game service must not be null");
        this.mapper = Objects.requireNonNull(mapper, "Mapper must not be null");
    }

    @PostMapping("/{id}")
    public CurrentGameDto makeMove(
            @PathVariable UUID id,
            @RequestBody CurrentGameDto request
    ) {
        if (!id.equals(request.id())) {
            throw new IllegalArgumentException("Game id in path and body must match");
        }

        CurrentGame game = mapper.toDomain(request);
        gameService.validateBoard(game);
        CurrentGame updatedGame = gameService.getNextMove(game);
        return mapper.toWeb(updatedGame);
    }
}
