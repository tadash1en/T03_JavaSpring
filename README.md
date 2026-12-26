# TicTacToe

A Tic-Tac-Toe game built with Spring Boot 4, Java 21 and Gradle.

The server exposes a REST API (POST /game/{id}): the player submits their move as X, and the backend responds with the computer's optimal move as O, computed by the minimax algorithm.

## Architecture

The project follows a layered structure:

- web — REST controllers, DTOs, mappers
- domain — game models and rules
- datasource — in-memory game storage and service implementation
- di — manual dependency injection configuration

Board state is validated on every request: exactly one new move per turn, previous moves cannot be changed, and finished games are rejected.

## Running

Start the server:

./gradlew bootRun

Start the console client (in another terminal):

./gradlew runConsole

The client plays against the REST API over HTTP, so you can play in the terminal against the server.
