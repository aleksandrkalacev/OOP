package Ludo;

import java.util.List;

public class Ludo {
    private final Board board;
    private final Dice dice;
    private final Rules rules;
    private final List<ConsolePlayer> players;

    public Ludo(Board board, Dice dice, Rules rules, List<ConsolePlayer> players) {
        this.board = board;
        this.dice = dice;
        this.rules = rules;
        this.players = players;
    }
    /**
     * Запускает основной игровой цикл до тех пор, пока все фишки одного из игроков
     * не достигнут дома, чередуя ходы игроков и обрабатывая дополнительные броски на шестёрке.
     */
    public void start() {
        int turnCount = 0;
        int turnIdx = 0;
        Token lastMovedToken = null;

        System.out.println("Начинается игра, я открываю ...");

        while (true) {
            ConsolePlayer player = players.get(turnIdx % players.size());
            Color color = player.getColor();
            turnCount++;
            int consecutiveSixes = 0;

            System.out.println("\n===== Хoд " + turnCount + " / Игрк: " + color + " ==========");
            board.print();

            while (true) {
                player.waitForRoll();
                int rolled = dice.roll();
                System.out.println("Выпало: " + rolled);

                if (rolled == 6) {
                    consecutiveSixes++;
                    if (consecutiveSixes == 3) {
                        System.out.println("Три шестерки подряд.Штраф:");
                        rules.applyTripleSixPenalty(lastMovedToken, color);
                        break;
                    }
                } else {
                    consecutiveSixes = 0;
                }

                List<Move> legalMoves = rules.getLegalMoves(board, color, rolled);
                if (legalMoves.isEmpty()) {
                    System.out.println("Допустимых ходов нет.");
                    if (rolled != 6) {
                        break;
                    }
                    continue;
                }

                Move chosen = player.selectMove(board, color, rolled, legalMoves);
                rules.applyMove(board, color, chosen);
                lastMovedToken = chosen.getToken();

                if (board.allInHome(color)) {
                    System.out.println("\nПобедил игрок " + color + " за " + turnCount + " ходов!");
                    return;
                }

                if (rolled != 6) {
                    break;
                }
                System.out.println("Выпала 6 — ещё один бросок для " + color + ".");
            }

            turnIdx++;
        }
    }
}