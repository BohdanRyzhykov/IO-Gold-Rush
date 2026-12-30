package edu.io.state;

import edu.io.Board;
import edu.io.GameStatus;

import java.util.List;

public record GameSnapshot(
        List<List<CellType>> cells,   // поле: cells.get(row).get(col)
        Board.Coords player,          // где стоит игрок
        int hydration,                // вода
        double gold,                  // собранное золото
        boolean hasPickaxe,           // есть ли кирка в сарае
        GameStatus status             // идёт / победа / поражение
) { }