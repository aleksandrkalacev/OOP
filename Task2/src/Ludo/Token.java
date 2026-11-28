package Ludo;

public class Token {
    private final Color owner;
    private final int id;
    private int progress;

    public Token(Color owner, int id, int initialProgress) {
        this.owner = owner;
        this.id = id;
        this.progress = initialProgress;
    }

    public Color getOwner() {
        return owner;
    }

    public int getId() {
        return id;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public TokenState getState() {
        if (progress < 0) {
            return TokenState.BASE;
        }
        if (progress <= 50) {
            return TokenState.SHARED_TRACK;
        }
        if (progress <= 55) {
            return TokenState.COLOR_TRACK;
        }
        return TokenState.HOME;
    }

    public void sendToBase() {
        progress = -1;
    }

    public void sendToColorStart() {
        progress = 51;
    }

    public String describe() {
        TokenState st = getState();
        if (st == TokenState.BASE) {
            return "Фишка " + id + " [БАЗА]";
        }
        if (st == TokenState.HOME) {
            return "Фишка номер" + id + " [ДОМ]";
        }
        if (st == TokenState.COLOR_TRACK) {
            return "Фишка номер" + id + " [шаг " + progress + "/56]";
        }
        return "Фишка номер" + id + " [шаг " + progress + "/56, клетка " + owner.toTrackCell(progress) + "]";
    }
}