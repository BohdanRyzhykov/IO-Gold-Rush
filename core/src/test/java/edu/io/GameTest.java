import edu.io.Board;
import edu.io.Game;
import edu.io.RandomPlacementStrategy;
import edu.io.player.Player;
import edu.io.token.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Random;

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

        // золото не должно «затереть» игрока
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
}
