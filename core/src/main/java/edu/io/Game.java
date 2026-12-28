package edu.io;

import edu.io.player.Gold;
import edu.io.player.Player;
import edu.io.token.GoldToken;
import edu.io.token.PlayerToken;

import java.util.Random;

public class Game {

    public static final int GOLD_COUNT = 3;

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
        for (int i = 0; i < GOLD_COUNT; i++) {
            Board.Coords c = placement.findAvailableSquare(board);
            board.placeToken(c.col(), c.row(), new  GoldToken());
        }
    }

    public void displayBoard() {
        if (board != null)
            board.display();
    }

}
