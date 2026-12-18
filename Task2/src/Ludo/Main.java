package Ludo;

import Ludo.strategy.BotStrategy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    /**
     * Точка входа: запускает либо интерактивную консольную партию с проверкой
     * сохранения и загрузки JSON, либо параллельный турнир на 10 000 партий.
     *
     * @param args аргументы командной строки (не используются)
     * @throws IOException при ошибке работы с файлом сохранения
     */
    public static void main(String[] args) throws IOException {
        long seed = System.currentTimeMillis();
        Scanner scanner = new Scanner(System.in);

        System.out.println("1 - Играть в консоли (с примером сохранения/загрузки JSON)");
        System.out.println("2 - Запустить турнир (10 000 партий: бонусы ВКЛ vs ВЫКЛ)");
        System.out.print("Выбор: ");
        int mode = scanner.nextInt();
        scanner.nextLine();

        if (mode == 2) {
            runTournamentDemo(seed);
            return;
        }

        Board board = new Board();
        Dice dice = new Dice(seed);
        Rules rules = new Rules(true);
        ConsolePlayer p1 = new ConsolePlayer(Color.RED, scanner);
        ConsolePlayer p2 = new ConsolePlayer(Color.GREEN, scanner);

        Path savePath = Path.of("ludo_save.json");
        GameStateIO.saveToFile(savePath, new GameStateIO.SavedGameState(0, 0, 0, true, board));
        GameStateIO.SavedGameState loaded = GameStateIO.loadFromFile(savePath);

        System.out.println("Seed: " + seed + " | Состояние проверено в " + savePath.toAbsolutePath());
        Ludo game = new Ludo(loaded.board(), dice, rules, List.of(p1, p2));
        game.start();
    }

    /**
     * Запускает серии из 10 000 партий с включёнными и выключенными бонусными продвижениями
     * и выводит сравнительную статистику по стратегиям.
     *
     * @param seed базовый seed для генератора случайных чисел
     */
    private static void runTournamentDemo(long seed) {
        List<TournamentRunner.StrategyParticipant> participants = List.of(
                new TournamentRunner.StrategyParticipant(Color.RED, "Aggressive", BotStrategy.aggressive()),
                new TournamentRunner.StrategyParticipant(Color.GREEN, "Cautious", BotStrategy.cautious())
        );

        List<GameResult> withBonuses = TournamentRunner.runParallel(10_000, true, participants, seed);
        List<GameResult> withoutBonuses = TournamentRunner.runParallel(10_000, false, participants, seed + 100_000L);

        TournamentRunner.printStatistics("Турнир с бонусами (+7, +20, +10)", withBonuses);
        TournamentRunner.printStatistics("Турнир без бонусов", withoutBonuses);
    }
}