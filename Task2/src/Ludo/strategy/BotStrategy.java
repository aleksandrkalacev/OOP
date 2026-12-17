package Ludo.strategy;


import Ludo.Move;
import Ludo.TokenState;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class BotStrategy {
    private BotStrategy() {
    }


    public static MoveStrategy aggressive() {
        return (board, color, dice, legalMoves) -> legalMoves.stream()
                .max(Comparator
                        .comparingInt((Move m) -> m.isCapturesOpponent() ? 100 : 0)
                        .thenComparingInt(m -> m.getToken().getState() == TokenState.BASE ? 50 : 0)
                        .thenComparingInt(m -> m.getTargetProgress() == 56 ? 40 : 0)
                        .thenComparingInt(Move::getTargetProgress))
                .orElse(legalMoves.get(0));
    }


    public static MoveStrategy cautious() {
        return (board, color, dice, legalMoves) -> legalMoves.stream()
                .max(Comparator
                        .comparingInt((Move m) -> m.isLandsOnSafeCell() ? 80 : 0)
                        .thenComparingInt(m -> m.getTargetProgress() == 56 ? 60 : 0)
                        .thenComparingInt(m -> m.isCapturesOpponent() ? 30 : 0)
                        .thenComparingInt(Move::getTargetProgress))
                .orElse(legalMoves.get(0));
    }

    public static MoveStrategy random(long seed) {
        Random random = new Random(seed);
        return (board, color, dice, legalMoves) -> legalMoves.get(random.nextInt(legalMoves.size()));
    }
}