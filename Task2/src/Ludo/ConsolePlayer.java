package Ludo;


import Ludo.strategy.MoveStrategy;

import java.util.List;
import java.util.Scanner;

public class ConsolePlayer implements MoveStrategy {
    private final Color color;
    private final Scanner scanner;

    public ConsolePlayer(Color color, Scanner scanner) {
        this.color = color;
        this.scanner = scanner;
    }

    public Color getColor() {
        return color;
    }


    public void waitForRoll() {
        System.out.print("Enter для броска...");
        scanner.nextLine();
    }

    @Override
    public Move selectMove(Board board, Color color, int dice, List<Move> legalMoves) {
        for (int i = 0; i < legalMoves.size(); i++) {
            System.out.println((i + 1) + ". " + legalMoves.get(i).describe());
        }
        int index = scanner.nextInt() - 1;
        scanner.nextLine();
        return legalMoves.get(index);
    }
}