package Ludo;

public class Move {
    private final Token token;
    private final int steps;
    private final int targetProgress;
    private final boolean capturesOpponent;
    private final boolean landsOnSafeCell;

    public Move(Token token, int steps, int targetProgress, boolean capturesOpponent, boolean landsOnSafeCell) {
        this.token = token;
        this.steps = steps;
        this.targetProgress = targetProgress;
        this.capturesOpponent = capturesOpponent;
        this.landsOnSafeCell = landsOnSafeCell;
    }

    public Token getToken() {
        return token;
    }

    public int getSteps() {
        return steps;
    }

    public int getTargetProgress() {
        return targetProgress;
    }

    public boolean isCapturesOpponent() {
        return capturesOpponent;
    }

    public boolean isLandsOnSafeCell() {
        return landsOnSafeCell;
    }

    public String describe() {
        String text;
        if (token.getState() == TokenState.BASE) {
            text = "Фишка номер " + token.getId() + " -> выход с базы (шаг 0)";
        } else if (targetProgress == 56) {
            text = "Фишка номер " + token.getId() + " -> ДОМ (шаг 56)";
        } else {
            text = "Фишка номер " + token.getId() + ": шаг " + token.getProgress() + " -> " + targetProgress + " (+" + steps + ")";
        }
        if (capturesOpponent) {
            text += " [СРУБ]";
        }
        if (landsOnSafeCell) {
            text += " [БЕЗОПАСНАЯ]";
        }
        return text;
    }
}

