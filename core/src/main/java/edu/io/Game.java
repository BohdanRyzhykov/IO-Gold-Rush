package edu.io;

import edu.io.player.Gold;
import edu.io.player.Player;
import edu.io.token.*;

import java.util.Random;
import java.util.function.Supplier;

public class Game {

    public static final int GOLD_COUNT = 3;
    public static final int PYRITE_COUNT = 2;
    public static final int WATER_COUNT = 2;
    public static final int PICKAXE_COUNT = 1;
    public static final int ANVIL_COUNT = 1;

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
        placeRandomly(GOLD_COUNT, GoldToken::new);
        placeRandomly(PYRITE_COUNT, PyriteToken::new);
        placeRandomly(WATER_COUNT, WaterToken::new);
        placeRandomly(PICKAXE_COUNT, PickaxeToken::new);
        placeRandomly(ANVIL_COUNT, AnvilToken::new);
    }

    private void placeRandomly(int count, Supplier<Token> factory) {
        for (int i = 0; i < count; i++) {
            Board.Coords c = placement.findAvailableSquare(board);
            board.placeToken(c.col(), c.row(), factory.get());
        }
    }

    public void displayBoard() {
        if (board != null)
            board.display();
    }

    public void move(PlayerToken.Move direction) {
        if (direction == PlayerToken.Move.NONE) return;      // "стой на месте" — ничего не делаем

        // 1. где игрок сейчас
        Board.Coords pos = player.token().pos();
        int col = pos.col();
        int row = pos.row();

        // 2. куда он хочет шагнуть
        switch (direction) {
            case UP -> row--;
            case DOWN -> row++;
            case LEFT -> col--;
            case RIGHT -> col++;
            default -> {
            }
        }

        // 3. если это за краем поля — ход игнорируем
        if (col < 0 || row < 0 || col >= board.size() || row >= board.size()) {
            return;
        }

        // 4. запоминаем, что лежит в той клетке (после шага там будет уже игрок)
        Token target = board.peekToken(col, row);

        // 5. шагаем
        player.token().move(direction);

        // 6. игрок "получает" то, что лежало в клетке: золото, воду, кирку...
        player.interactWithToken(target);
    }
}
