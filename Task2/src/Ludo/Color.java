package Ludo;


public enum Color {
    RED(0),
    GREEN(1);


    private final int slot;

    Color(int slot) {
        this.slot = slot;
    }

    public int toTrackCell(int progress) {
        return (slot * 26 + progress) % 52;
    }
}