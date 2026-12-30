package edu.io;

import edu.io.player.Gold;
import edu.io.player.Player;
import edu.io.state.CellType;
import edu.io.state.GameSnapshot;
import edu.io.token.*;

import java.util.ArrayList;
import java.util.List;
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
    private Token standingOn = new EmptyToken();   // что лежит под игроком (сначала — ничего)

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

        if (status() != GameStatus.IN_PROGRESS) return;

        if (direction == PlayerToken.Move.NONE) return;

        Board.Coords pos = player.token().pos();
        int col = pos.col();
        int row = pos.row();

        switch (direction) {
            case UP -> row--;
            case DOWN -> row++;
            case LEFT -> col--;
            case RIGHT -> col++;
            default -> {
            }
        }

        if (col < 0 || row < 0 || col >= board.size() || row >= board.size()) {
            return;
        }
        Token target = board.peekToken(col, row);

        player.token().move(direction);                    // старая клетка стала пустой

        if (standingOn instanceof AnvilToken) {
            board.placeToken(pos.col(), pos.row(), standingOn);         // ② вернуть наковальню на СТАРУЮ клетку
        }
        standingOn = target;                                   // ③ теперь под игроком — то, на что он встал

        player.interactWithToken(target);
    }

    private int goldLeft() {
        int count = 0;
        for (int row = 0; row < board.size(); row++) {
            for (int col = 0; col < board.size(); col++) {
                if (board.peekToken(col, row).getClass() == GoldToken.class) {
                    count++;
                }
            }
        }
        return count;
    }

    public GameStatus status() {
        if (!player.vitals.isAlive()) return GameStatus.LOST;
        if (goldLeft() == 0) return GameStatus.WON;
        return GameStatus.IN_PROGRESS;
    }

    public GameSnapshot snapshot() {
        List<List<CellType>> cells = new ArrayList<>();
        for (int row = 0; row < board.size(); row++) {
            List<CellType> line = new ArrayList<>();
            for (int col = 0; col < board.size(); col++) {
                line.add(CellType.from(board.peekToken(col, row)));   // ①
            }
            cells.add(List.copyOf(line));                             // ②
        }

        return new GameSnapshot(
                List.copyOf(cells),                                   // ③
                player.token().pos(),
                player.vitals.hydration(),
                player.gold.amount(),
                player.shed().getTool() instanceof PickaxeToken,
                status()
        );
    }

}
