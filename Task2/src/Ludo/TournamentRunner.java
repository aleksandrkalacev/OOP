package Ludo;


import Ludo.strategy.MoveStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class TournamentRunner {

    public record StrategyParticipant(
            Color color,
            String name,
            MoveStrategy strategy) { }

    /**
     * Запускает заданное количество партий параллельно в пуле потоков {@link java.util.concurrent.ExecutorService},
     * используя отдельный детерминированный seed для каждой игры.
     *
     * @param gamesCount количество партий в серии
     * @param bonusAdvancesEnabled флаг включения бонусных продвижений
     * @param participants список участников со стратегиями выбора хода
     * @param baseSeed базовый seed для генерации seed отдельных партий
     * @return список результатов всех сыгранных партий
     */
    public static List<GameResult> runParallel(
            int gamesCount,
            boolean bonusAdvancesEnabled,
            List<StrategyParticipant> participants,
            long baseSeed)
    {
        int threads = Math.min(Runtime.getRuntime().availableProcessors(), 8);
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));
        try {
            List<Callable<GameResult>> tasks = new ArrayList<>(gamesCount);
            for (int i = 0; i < gamesCount; i++) {
                final long gameSeed = baseSeed + i * 7919L;
                tasks.add(() -> playSingleBotGame(gameSeed, bonusAdvancesEnabled, participants));
            }

            List<Future<GameResult>> futures = pool.invokeAll(tasks);
            List<GameResult> results = new ArrayList<>(gamesCount);
            for (Future<GameResult> f : futures) {
                results.add(f.get());
            }
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Параллельный запуск был прерван", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка при выполнении партии", e.getCause());
        } finally {
            pool.shutdown();
        }
    }
    /**
     * Проводит одну автоматическую партию между стратегиями до победы одного из участников
     * или достижения защитного лимита ходов.
     *
     * @param seed seed генератора кубика для данной партии
     * @param bonusAdvancesEnabled флаг включения бонусных продвижений
     * @param participants список участников партии
     * @return результат сыгранной партии
     */
    private static GameResult playSingleBotGame(
            long seed,
            boolean bonusAdvancesEnabled,
            List<StrategyParticipant> participants
    ) {
        Board board = new Board();
        Dice dice = new Dice(seed);
        Rules rules = new Rules(bonusAdvancesEnabled);

        int turnCount = 0;
        int turnIdx = 0;
        Token lastMovedToken = null;
        int maxTurnsGuard = 5000;

        while (turnCount < maxTurnsGuard) {
            StrategyParticipant current = participants.get(turnIdx % participants.size());
            Color color = current.color();
            turnCount++;
            int consecutiveSixes = 0;

            while (true) {
                int rolled = dice.roll();
                if (rolled == 6) {
                    consecutiveSixes++;
                    if (consecutiveSixes == 3) {
                        rules.applyTripleSixPenalty(lastMovedToken, color);
                        break;
                    }
                } else {
                    consecutiveSixes = 0;
                }

                List<Move> legalMoves = rules.getLegalMoves(board, color, rolled);
                if (legalMoves.isEmpty()) {
                    if (rolled != 6) {
                        break;
                    }
                    continue;
                }

                Move chosen = current.strategy().selectMove(board, color, rolled, legalMoves);
                rules.applyMove(board, color, chosen);
                lastMovedToken = chosen.getToken();

                if (board.allInHome(color)) {
                    return new GameResult(color, current.name(), turnCount, bonusAdvancesEnabled);
                }

                if (rolled != 6) {
                    break;
                }
            }
            turnIdx++;
        }

        StrategyParticipant fallback = participants.get(turnIdx % participants.size());
        return new GameResult(fallback.color(), fallback.name(), turnCount, bonusAdvancesEnabled);
    }

    /**
     * Вычисляет и выводит в консоль статистику по результатам серии партий:
     * долю побед каждой стратегии и среднюю длительность партии в ходах.
     *
     * @param title заголовок блока статистики
     * @param results список результатов сыгранных партий
     */
    public static void printStatistics(String title, List<GameResult> results) {
        System.out.println("\n=== " + title + " (партий: " + results.size() + ") ===");
        if (results.isEmpty()) {
            return;
        }

        double avgTurns = results.stream()
                .mapToInt(GameResult::turns)
                .average()
                .orElse(0.0);

        Map<String, Long> winsByStrategy = results.stream()
                .collect(Collectors.groupingBy(GameResult::winnerStrategy, Collectors.counting()));

        winsByStrategy.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .forEach(entry -> {
                    double share = (entry.getValue() * 100.0) / results.size();
                    System.out.printf("  Стратегия %-14s: %5d побед (%.2f%%)%n", entry.getKey(), entry.getValue(), share);
                });

        System.out.printf("  Средняя длительность партии: %.2f ходов%n", avgTurns);
    }
}
