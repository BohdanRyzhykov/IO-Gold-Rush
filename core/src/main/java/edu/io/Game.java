package edu.io;

import edu.io.player.Gold;
import edu.io.player.Player;
import edu.io.token.*;

import java.util.Random;
import java.util.function.Supplier;

public class Game {

    public static final int GOLD_COUNT    = 3;
    public static final int PYRITE_COUNT  = 2;
    public static final int WATER_COUNT   = 2;
    public static final int PICKAXE_COUNT = 1;
    public static final int ANVIL_COUNT   = 1;

    private Board board;
    private Player player;
    private final PlacementStrategy placement;

    public Game(PlacementStrategy placement) {
        this.placement = placement;
    }

    public Game() {
        this(new RandomPlacementStrategy());
    }

    public Board board() {
        return board;
    }

    public void join(Player player) {
        this.player = player;
        this.board = new Board();
        PlayerToken token = new PlayerToken(player, board);
        player.assignToken(token);
    }

    public void start() {
        placeRandomly(GOLD_COUNT,    GoldToken::new);
        placeRandomly(PYRITE_COUNT,  PyriteToken::new);                 // ⑤
        placeRandomly(WATER_COUNT,   WaterToken::new);                 // ⑥
        placeRandomly(PICKAXE_COUNT, PickaxeToken::new);                 // ⑦
        placeRandomly(ANVIL_COUNT,   AnvilToken::new);                 // ⑧
    }

    // кладёт count новых фишек в случайные свободные клетки
    private void placeRandomly(int count, Supplier<Token> factory) {
        for (int i = 0; i < count; i++) {
            Board.Coords c = placement.findAvailableSquare(board);
            board.placeToken(c.col(), c.row(), factory.get());   // ⑨ как получить НОВУЮ фишку из поставщика?
        }
    }

    public void displayBoard() {
        if (board != null)
            board.display();
    }

}
