package Ludo.strategy;


import Ludo.Board;
import Ludo.Color;
import Ludo.Move;

import java.util.List;

@FunctionalInterface
public interface MoveStrategy {
    Move selectMove(Board board, Color color, int dice, List<Move> legalMoves);
}