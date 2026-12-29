package edu.io;

import edu.io.player.Player;
import edu.io.token.GoldToken;
import edu.io.token.PlayerToken;
import edu.io.token.Token;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Game game = new Game();
        Player player = new Player();
        game.join(player);
        game.start();

        Scanner in = new Scanner(System.in);

        while (player.vitals.isAlive() && goldLeft(game.board()) > 0) {
            game.displayBoard();
            System.out.printf("Water: %d | Gold: %.1f | Tools: %s%n",
                    player.vitals.hydration(),
                    player.gold.amount(),
                    player.shed().getTool().label());
            System.out.print("Moves (W/A/S/D, Q — Quit): ");

            String input = in.nextLine().trim().toUpperCase();
            if (input.equals("Q")) {
                System.out.println("Quit.");
                return;
            }

            PlayerToken.Move move = switch (input) {
                case "W" -> PlayerToken.Move.UP;
                case "S" -> PlayerToken.Move.DOWN;
                case "A" -> PlayerToken.Move.LEFT;
                case "D" -> PlayerToken.Move.RIGHT;
                default  -> PlayerToken.Move.NONE;
            };

            if (move == PlayerToken.Move.NONE) {
                System.out.println("Не понял. Используй W/A/S/D.");
            } else {
                game.move(move);
            }
        }

        game.displayBoard();
        if (player.vitals.isAlive()) {
            System.out.printf("Win! Gold Collected: %.1f%n", player.gold.amount());
        } else {
            System.out.println("Thirsty...GameOver.");
        }
    }

    // ВРЕМЕННО: в шаге 2.7 эта логика переедет в Game.move()
//    private static void step(Board board, Player player, PlayerToken.Move move) {
//        if (move == PlayerToken.Move.NONE) {
//            System.out.println(" Use only -> W/A/S/D.");
//            return;
//        }
//
//        Board.Coords pos = player.token().pos();
//        int col = pos.col();
//        int row = pos.row();
//        switch (move) {
//            case UP    -> row--;
//            case DOWN  -> row++;
//            case LEFT  -> col--;
//            case RIGHT -> col++;
//            default    -> { }
//        }
//
//        if (col < 0 || row < 0 || col >= board.size() || row >= board.size()) {
//            System.out.println("Borders!!");
//            return;
//        }
//
//        Token target = board.peekToken(col, row);
//
//        player.token().move(move);
//        player.interactWithToken(target);
//    }


    private static int goldLeft(Board board) {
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
}