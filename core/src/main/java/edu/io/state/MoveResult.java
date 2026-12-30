package edu.io.state;

import java.util.List;

// Ответ на ход: что случилось + как теперь выглядит игра
public record MoveResult(List<GameEvent> events, GameSnapshot snapshot) { }