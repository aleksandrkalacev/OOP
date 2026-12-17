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


    public void setTokenProgress(Color color, int tokenId, int progress) {
        for (Token token : getTokens(color)) {
            if (token.getId() == tokenId) {
                token.setProgress(progress);
                return;
            }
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
        return (int) getTokens(color).stream()
                .filter(t -> t.getState() == TokenState.BASE)
                .count();
    }


    public boolean allInHome(Color color) {
        return getTokens(color).stream()
                .allMatch(t -> t.getState() == TokenState.HOME);
    }

    public List<Token> getTokensOnSharedCell(int cell) {
        return getAllTokens().stream()
                .filter(t -> t.getState() == TokenState.SHARED_TRACK)
                .filter(t -> t.getOwner().toTrackCell(t.getProgress()) == cell)
                .toList();
    }


    public boolean hasOpponentOnCell(Color player, int cell) {
        return getTokensOnSharedCell(cell).stream()
                .anyMatch(t -> t.getOwner() != player);
    }

    public boolean isBlockedFor(Color player, int cell) {
        List<Token> onCell = getTokensOnSharedCell(cell);
        if (onCell.size() < 2) {
            return false;
        }
        if (isSafeCell(cell)) {
            return true;
        }
        long ownCount = onCell.stream()
                .filter(t -> t.getOwner() == player)
                .count();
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
            List<String> parts = getTokens(color).stream()
                    .map(Token::describe)
                    .toList();
            System.out.println(color + ": " + String.join(" | ", parts));
        }
        System.out.println("----------------------");
    }
}