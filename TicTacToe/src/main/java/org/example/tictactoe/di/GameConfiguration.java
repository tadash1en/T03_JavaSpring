package org.example.tictactoe.di;

import org.example.tictactoe.datasource.mapper.CurrentGameDataMapper;
import org.example.tictactoe.datasource.mapper.GameBoardDataMapper;
import org.example.tictactoe.datasource.repository.GameRepository;
import org.example.tictactoe.datasource.repository.GameStorage;
import org.example.tictactoe.datasource.repository.InMemoryGameRepository;
import org.example.tictactoe.datasource.service.GameServiceImpl;
import org.example.tictactoe.domain.service.GameService;
import org.example.tictactoe.web.mapper.CurrentGameWebMapper;
import org.example.tictactoe.web.mapper.GameBoardWebMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameConfiguration {

    @Bean
    public GameStorage gameStorage() {
        return new GameStorage();
    }

    @Bean
    public GameBoardDataMapper gameBoardDataMapper() {
        return new GameBoardDataMapper();
    }

    @Bean
    public CurrentGameDataMapper currentGameDataMapper(GameBoardDataMapper boardMapper) {
        return new CurrentGameDataMapper(boardMapper);
    }

    @Bean
    public GameRepository gameRepository(GameStorage storage) {
        return new InMemoryGameRepository(storage);
    }

    @Bean
    public GameService gameService(GameRepository repository, CurrentGameDataMapper mapper) {
        return new GameServiceImpl(repository, mapper);
    }

    @Bean
    public GameBoardWebMapper gameBoardWebMapper() {
        return new GameBoardWebMapper();
    }

    @Bean
    public CurrentGameWebMapper currentGameWebMapper(GameBoardWebMapper boardMapper) {
        return new CurrentGameWebMapper(boardMapper);
    }
}