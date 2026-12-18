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

    /**
     * Выводит в консоль список доступных ходов и считывает выбор игрока.
     * Реализует контракт {@link MoveStrategy} для консольного игрока.
     *
     * @param board текущее игровое поле
     * @param color цвет активного игрока
     * @param dice выпавшее значение кубика
     * @param legalMoves список допустимых ходов
     * @return выбранный игроком допустимый ход
     */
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