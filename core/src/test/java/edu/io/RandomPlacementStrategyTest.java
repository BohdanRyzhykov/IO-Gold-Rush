package edu.io;

import edu.io.token.EmptyToken;
import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RandomPlacementStrategyTest {

    @Test
    void same_seed_gives_same_square() {
        Board board = new Board();
        // две стратегии с ОДИНАКОВЫМ seed
        PlacementStrategy first  = new RandomPlacementStrategy(new Random(42));
        PlacementStrategy second = new RandomPlacementStrategy(new Random(42));

        Board.Coords a = first.findAvailableSquare(board);
        Board.Coords b = second.findAvailableSquare(board);

        assertEquals(a, b);
    }

    @Test
    void never_returns_occupied_square() {
        Board board = new Board();
        // занимаем все клетки, кроме одной: (4, 4)
        for (int row = 0; row < board.size(); row++) {
            for (int col = 0; col < board.size(); col++) {
                if (!(col == 4 && row == 4)) {
                    board.placeToken(col, row, new edu.io.token.WaterToken());
                }
            }
        }
        PlacementStrategy strategy = new RandomPlacementStrategy(new Random(1));

        Board.Coords free = strategy.findAvailableSquare(board);

        assertEquals(new Board.Coords(4,4), free);
    }
}