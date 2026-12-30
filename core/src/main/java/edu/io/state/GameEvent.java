package edu.io.state;

public enum GameEvent {
    MOVED,             // игрок сделал шаг
    BLOCKED,           // упёрся в край поля
    IGNORED,           // ход не принят: игра окончена или направление NONE
    GOLD_FOUND,        // собрал настоящее золото
    PYRITE_FOUND,      // наступил на пирит
    WATER_DRUNK,       // выпил воду
    PICKAXE_TAKEN,     // подобрал кирку
    PICKAXE_REPAIRED,  // починил кирку на наковальне
    GAME_WON,
    GAME_LOST
}