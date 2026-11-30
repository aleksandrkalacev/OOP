package Ludo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Board {
    public static final List<Integer> SAFE_CELLS = List.of(0, 8, 13, 21, 26, 34, 39, 47);
    private final Map<Color, List<Token>> tokensByColor = new EnumMap<>(Color.class);

    public Board() {
        for (Color color : Color.values()) {
            List<Token> list = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                int startProgress = (i == 0) ? 0 : -1;
                list.add(new Token(color, i, startProgress));
            }
            tokensByColor.put(color, list);
        }
    }

    public List<Token> getTokens(Color color) {
        return tokensByColor.get(color);
    }

    public List<Token> getAllTokens() {
        List<Token> all = new ArrayList<>();
        for (List<Token> list : tokensByColor.values()) {
            all.addAll(list);
        }
        return all;
    }

    public boolean isSafeCell(int cell) {
        return SAFE_CELLS.contains(cell);
    }

    public int countOnBase(Color color) {
        int count = 0;
        for (Token token : getTokens(color)) {
            if (token.getState() == TokenState.BASE) {
                count++;
            }
        }
        return count;
    }

    public boolean allInHome(Color color) {
        for (Token token : getTokens(color)) {
            if (token.getState() != TokenState.HOME) {
                return false;
            }
        }
        return true;
    }

    public List<Token> getTokensOnSharedCell(int cell) {
        List<Token> result = new ArrayList<>();
        for (Token token : getAllTokens()) {
            if (token.getState() == TokenState.SHARED_TRACK && token.getOwner().toTrackCell(token.getProgress()) == cell) {
                result.add(token);
            }
        }
        return result;
    }

    public boolean hasOpponentOnCell(Color player, int cell) {
        for (Token token : getTokensOnSharedCell(cell)) {
            if (token.getOwner() != player) {
                return true;
            }
        }
        return false;
    }

    public boolean isBlockedFor(Color player, int cell) {
        List<Token> onCell = getTokensOnSharedCell(cell);
        if (onCell.size() < 2) {
            return false;
        }
        if (isSafeCell(cell)) {
            return true;
        }
        int ownCount = 0;
        for (Token token : onCell) {
            if (token.getOwner() == player) {
                ownCount++;
            }
        }
        return ownCount >= 2;
    }

    public boolean canLandOnSharedCell(Color player, int cell) {
        if (getTokensOnSharedCell(cell).size() >= 2) {
            return false;
        }
        return !isBlockedFor(player, cell);
    }

    public void print() {
        System.out.println("--- Состояние поля ---");
        for (Color color : Color.values()) {
            List<String> parts = new ArrayList<>();
            for (Token token : getTokens(color)) {
                parts.add(token.describe());
            }
            System.out.println(color + ": " + String.join(" | ", parts));
        }
        System.out.println("----------------------");
    }
}