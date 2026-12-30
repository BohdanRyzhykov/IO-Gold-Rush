package edu.io;

import edu.io.Board;
import edu.io.Game;
import edu.io.RandomPlacementStrategy;
import edu.io.player.Player;
import edu.io.player.Vitals;
import edu.io.player.VitalsValues;
import edu.io.state.CellType;
import edu.io.state.GameEvent;
import edu.io.state.GameSnapshot;
import edu.io.state.MoveResult;
import edu.io.token.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Random;

import static edu.io.player.VitalsValues.DEHYDRATION_GOLD;

class GameTest {

    Game game;
    Player player;

    @BeforeEach
    void setUp() {
        game = new Game();
        player = new Player();
    }

    @Test
    void player_join_game_and_get_token() {
        game.join(player);
        Assertions.assertInstanceOf(PlayerToken.class, player.token());
    }

    @Test
    void new_player_token_is_on_the_board() {
        game.join(player);
        try {
            // Find the field in the Game class that holds the board.
            // Never do this in real-life tests!
            // This is for educational purposes only.

            Field[] fields = Game.class.getDeclaredFields();
            for (Field field : fields) {
                if (field.getType().equals(Board.class)) {
                    field.setAccessible(true);
                    Board board = (Board) field.get(game);
                    PlayerToken token = player.token();
                    Assertions.assertEquals(
                            token,
                            board.peekToken(
                                    token.pos().col(),
                                    token.pos().row()));
                }
            }
        }
        catch (Exception e) {
            Assertions.fail();
        }
    }

    @Test
    void has_method_start() {
        Assertions.assertDoesNotThrow(() -> Game.class.getMethod("start"));
    }

    @Test
    void throws_when_join_null() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> game.join(null));
    }

    @Test
    void start_places_gold_on_board() {
        Game game = new Game(new RandomPlacementStrategy(new Random(42)));
        game.join(new Player());

        game.start();

        Assertions.assertEquals(Game.GOLD_COUNT, countTokens(game.board(), GoldToken.class));
    }

    @Test
    void player_stays_on_board_after_start() {
        Game game = new Game(new RandomPlacementStrategy(new Random(42)));
        Player p = new Player();
        game.join(p);

        game.start();

        Board.Coords pos = p.token().pos();
        Assertions.assertEquals(p.token(), game.board().peekToken(pos.col(), pos.row()));
    }

    private int countTokens(Board board, Class<? extends Token> type) {
        int count = 0;
        for (int row = 0; row < board.size(); row++) {
            for (int col = 0; col < board.size(); col++) {
                if (board.peekToken(col, row).getClass() == type) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    void start_places_all_items() {
        Game game = new Game(new RandomPlacementStrategy(new Random(42)));
        game.join(new Player());

        game.start();

        Board b = game.board();
        Assertions.assertEquals(Game.GOLD_COUNT, countTokens(b, GoldToken.class));
        Assertions.assertEquals(Game.PYRITE_COUNT, countTokens(b, PyriteToken.class));
        Assertions.assertEquals(Game.WATER_COUNT, countTokens(b, WaterToken.class));
        Assertions.assertEquals(Game.PICKAXE_COUNT, countTokens(b, PickaxeToken.class));
        Assertions.assertEquals(Game.ANVIL_COUNT, countTokens(b, AnvilToken.class));
    }

    @Test
    void moving_onto_gold_collects_it() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));

        game.move(PlayerToken.Move.RIGHT);

        Assertions.assertEquals(new Board.Coords(3, 2), p.token().pos());
        Assertions.assertEquals(1.0, p.gold.amount(), 0.0001);
    }

    @Test
    void moving_onto_empty_square_costs_water() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(4, 4, new GoldToken(1.0));
        game.move(PlayerToken.Move.LEFT);

        Assertions.assertEquals((100 - VitalsValues.DEHYDRATION_MOVE) , p.vitals.hydration());
    }

    @Test
    void cannot_walk_off_the_board() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(4, 4, new GoldToken(1.0));
        game.move(PlayerToken.Move.UP);
        game.move(PlayerToken.Move.UP);
        game.move(PlayerToken.Move.UP);

        Assertions.assertEquals( new Board.Coords(2, 0) , p.token().pos());
    }

    @Test
    void game_is_in_progress_while_gold_remains() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));

        Assertions.assertEquals(GameStatus.IN_PROGRESS, game.status());
    }

    @Test
    void collecting_last_gold_wins() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));

        game.move(PlayerToken.Move.RIGHT);

        Assertions.assertEquals(GameStatus.WON, game.status());
    }

    @Test
    void dehydration_loses() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));

        p.vitals.dehydrate(100);

        Assertions.assertEquals(GameStatus.LOST, game.status());
    }

    @Test
    void dying_on_last_gold_is_a_loss() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));

        p.vitals.dehydrate(100 - DEHYDRATION_GOLD);

        game.move(PlayerToken.Move.RIGHT);

        Assertions.assertEquals(GameStatus.LOST, game.status());
    }

    @Test
    void cannot_move_after_game_is_over() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new GoldToken(1.0));
        p.vitals.dehydrate(100);

        Assertions.assertDoesNotThrow(() -> game.move(PlayerToken.Move.RIGHT));
        Assertions.assertEquals( new Board.Coords(2, 2) , p.token().pos());
    }

    @Test
    void anvil_stays_after_player_leaves() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);
        game.board().placeToken(3, 2, new AnvilToken());

        game.move(PlayerToken.Move.RIGHT);
        game.move(PlayerToken.Move.RIGHT);

        Assertions.assertInstanceOf(AnvilToken.class, game.board().peekToken(3,2));
    }

    @Test
    void snapshot_describes_the_game() {
        Game game = new Game();
        Player p = new Player();
        game.join(p);                                          // (2,2)
        game.board().placeToken(4, 4, new GoldToken(1.0));
        game.board().placeToken(0, 0, new PyriteToken());

        GameSnapshot s = game.snapshot();

        Assertions.assertEquals(CellType.PLAYER, s.cells().get(2).get(2));
        Assertions.assertEquals(CellType.GOLD,   s.cells().get(4).get(4));
        Assertions.assertEquals(CellType.GOLD,   s.cells().get(0).get(0));   // пирит замаскирован
        Assertions.assertEquals(CellType.EMPTY,  s.cells().get(0).get(1));
        Assertions.assertEquals(new Board.Coords(2, 2), s.player());
        Assertions.assertEquals(100, s.hydration());
        Assertions.assertEquals(0.0, s.gold(), 0.0001);
        Assertions.assertFalse(s.hasPickaxe());
        Assertions.assertEquals(GameStatus.IN_PROGRESS, s.status());
    }

    @Test
    void snapshot_cannot_be_modified() {
        Game game = new Game();
        game.join(new Player());

        GameSnapshot s = game.snapshot();

        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> s.cells().get(0).set(0, CellType.GOLD));   // попытка «нарисовать» себе золото
    }

    @Test
    void stepping_on_pyrite_reports_pyrite_not_gold() {
        Game game = new Game();
        game.join(new Player());
        game.board().placeToken(4, 4, new GoldToken(1.0));
        game.board().placeToken(3, 2, new PyriteToken());

        MoveResult r = game.move(PlayerToken.Move.RIGHT);

        Assertions.assertTrue(r.events().contains(GameEvent.PYRITE_FOUND));
        Assertions.assertFalse(r.events().contains(GameEvent.GOLD_FOUND));
    }

    @Test
    void collecting_last_gold_reports_gold_and_win() {
        Game game = new Game();
        game.join(new Player());
        game.board().placeToken(3, 2, new GoldToken(1.0));

        MoveResult r = game.move(PlayerToken.Move.RIGHT);

        Assertions.assertEquals(
                List.of(GameEvent.MOVED, GameEvent.GOLD_FOUND, GameEvent.GAME_WON),
                r.events());
        Assertions.assertEquals(new Board.Coords(3, 2), r.snapshot().player());
    }

    @Test
    void walking_into_edge_reports_blocked() {
        Game game = new Game();
        game.join(new Player());
        game.board().placeToken(4, 4, new GoldToken(1.0));
        game.move(PlayerToken.Move.UP);
        game.move(PlayerToken.Move.UP);

        MoveResult r = game.move(PlayerToken.Move.UP);

        Assertions.assertEquals(List.of(GameEvent.BLOCKED), r.events());
    }
}
