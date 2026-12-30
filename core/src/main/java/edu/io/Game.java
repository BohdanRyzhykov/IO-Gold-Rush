package edu.io;

import edu.io.player.Gold;
import edu.io.player.Player;
import edu.io.state.CellType;
import edu.io.state.GameEvent;
import edu.io.state.GameSnapshot;
import edu.io.state.MoveResult;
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

    public MoveResult move(PlayerToken.Move direction) {
        if (status() != GameStatus.IN_PROGRESS || direction == PlayerToken.Move.NONE) {
            return result(GameEvent.IGNORED);
        }

        Board.Coords pos = player.token().pos();
        int col = pos.col();
        int row = pos.row();
        switch (direction) {
            case UP    -> row--;
            case DOWN  -> row++;
            case LEFT  -> col--;
            case RIGHT -> col++;
            default    -> { }
        }

        if (col < 0 || row < 0 || col >= board.size() || row >= board.size()) {
            return result(GameEvent.BLOCKED);
        }

        Token target = board.peekToken(col, row);
        boolean hadPickaxe = player.shed().getTool() instanceof PickaxeToken;   // нужно для наковальни

        player.token().move(direction);
        if (standingOn instanceof AnvilToken) {
            board.placeToken(pos.col(), pos.row(), standingOn);
        }
        standingOn = target;
        player.interactWithToken(target);

        // собираем события
        List<GameEvent> events = new ArrayList<>();
        events.add(GameEvent.MOVED);
        addFoundEvent(target, hadPickaxe, events);
        if (status() == GameStatus.WON)  events.add(GameEvent.GAME_WON);
        if (status() == GameStatus.LOST) events.add(GameEvent.GAME_LOST);

        return new MoveResult(List.copyOf(events), snapshot());
    }

    // какое событие вызвала фишка, на которую встал игрок
    private void addFoundEvent(Token target, boolean hadPickaxe, List<GameEvent> events) {
        switch (target) {

            case PyriteToken p -> events.add(GameEvent.PYRITE_FOUND);
            case GoldToken  g -> events.add(GameEvent.GOLD_FOUND);
            case WaterToken w   -> events.add(GameEvent.WATER_DRUNK);
            case PickaxeToken pk -> events.add(GameEvent.PICKAXE_TAKEN);
            case AnvilToken a   -> { if (hadPickaxe) events.add(GameEvent.PICKAXE_REPAIRED); }
            default             -> { }
        }
    }

    // ответ из одного события (для отказов: край поля, игра окончена)
    private MoveResult result(GameEvent event) {
        return new MoveResult(List.of(event), snapshot());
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
