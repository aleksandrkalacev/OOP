package Ludo;

import java.util.ArrayList;
import java.util.List;

public class Rules {
    private final boolean bonusAdvancesEnabled;

    public Rules(boolean bonusAdvancesEnabled) {
        this.bonusAdvancesEnabled = bonusAdvancesEnabled;
    }

    public List<Move> getLegalMoves(Board board, Color player, int dice) {
        List<Move> moves = new ArrayList<>();
        boolean hasBaseTokens = board.countOnBase(player) > 0;
        int effectiveSteps = dice;
        if (dice == 6 && !hasBaseTokens && bonusAdvancesEnabled) {
            effectiveSteps = 7;
        }

        for (Token token : board.getTokens(player)) {
            TokenState state = token.getState();
            if (state == TokenState.HOME) {
                continue;
            }
            if (state == TokenState.BASE) {
                if (dice == 5) {
                    int startCell = player.toTrackCell(0);
                    if (board.canLandOnSharedCell(player, startCell)) {
                        boolean safe = board.isSafeCell(startCell);
                        boolean capture = board.hasOpponentOnCell(player, startCell) && !safe;
                        moves.add(new Move(token, 0, 0, capture, safe));
                    }
                }
                continue;
            }

            int target = token.getProgress() + effectiveSteps;
            if (target > 56) {
                continue;
            }
            if (!isPathClear(board, player, token, effectiveSteps)) {
                continue;
            }

            boolean capture = false;
            boolean safe = false;
            if (target <= 50) {
                int cell = player.toTrackCell(target);
                if (!board.canLandOnSharedCell(player, cell)) {
                    continue;
                }
                safe = board.isSafeCell(cell);
                capture = board.hasOpponentOnCell(player, cell) && !safe;
            }
            moves.add(new Move(token, effectiveSteps, target, capture, safe));
        }
        return moves;
    }

    public void applyMove(Board board, Color player, Move move) {
        Token token = move.getToken();
        token.setProgress(move.getTargetProgress());

        if (token.getState() == TokenState.SHARED_TRACK) {
            int cell = player.toTrackCell(token.getProgress());
            if (move.isCapturesOpponent() && !board.isSafeCell(cell)) {
                for (Token other : new ArrayList<>(board.getTokensOnSharedCell(cell))) {
                    if (other.getOwner() != player) {
                        other.sendToBase();
                        System.out.println("  -> Срублена " + other.getOwner() + " фишка номер" + other.getId() + " (на базу)");
                    }
                }
                if (bonusAdvancesEnabled) {
                    applyBonusAdvance(board, player, token, 20, "за сруб");
                }
            }
        }

        if (token.getState() == TokenState.HOME) {
            System.out.println("  -> Фишка #" + token.getId() + " вошла в ДОМ!");
            if (bonusAdvancesEnabled) {
                Token helper = findHelperToken(board, player, token);
                if (helper != null) {
                    applyBonusAdvance(board, player, helper, 10, "за вход в дом");
                }
            }
        }
    }

    public void applyTripleSixPenalty(Token lastMovedToken, Color currentPlayer) {
        if (lastMovedToken == null || lastMovedToken.getOwner() != currentPlayer) {
            return;
        }
        TokenState state = lastMovedToken.getState();
        if (state == TokenState.COLOR_TRACK) {
            lastMovedToken.sendToColorStart();
            System.out.println("  -> Фишка номер " + lastMovedToken.getId() + " возвращена в начало цветной дорожки (шаг 51).");
        } else if (state != TokenState.HOME) {
            lastMovedToken.sendToBase();
            System.out.println("  -> Фишка номер " + lastMovedToken.getId() + " возвращена на базу.");
        }
    }

    private boolean isPathClear(Board board, Color player, Token token, int steps) {
        int maxStep = Math.min(token.getProgress() + steps, 50);
        for (int p = token.getProgress() + 1; p <= maxStep; p++) {
            int cell = player.toTrackCell(p);
            if (board.isBlockedFor(player, cell)) {
                return false;
            }
        }
        return true;
    }

    private Token findHelperToken(Board board, Color player, Token exclude) {
        for (Token candidate : board.getTokens(player)) {
            if (candidate != exclude && candidate.getState() != TokenState.BASE && candidate.getState() != TokenState.HOME) {
                return candidate;
            }
        }
        return null;
    }

    private void applyBonusAdvance(Board board, Color player, Token token, int bonus, String reason) {
        if (token.getState() == TokenState.HOME || token.getState() == TokenState.BASE) {
            return;
        }
        int target = Math.min(token.getProgress() + bonus, 56);
        if (!isPathClear(board, player, token, target - token.getProgress())) {
            return;
        }
        if (target <= 50) {
            int cell = player.toTrackCell(target);
            if (!board.canLandOnSharedCell(player, cell)) {
                return;
            }
            if (!board.isSafeCell(cell)) {
                for (Token other : new ArrayList<>(board.getTokensOnSharedCell(cell))) {
                    if (other.getOwner() != player) {
                        other.sendToBase();
                    }
                }
            }
        }
        token.setProgress(target);
        System.out.println("  -> Бонус +" + bonus + " " + reason + ": фишка номер" + token.getId() + " теперь на шаге " + token.getProgress());
    }
}
