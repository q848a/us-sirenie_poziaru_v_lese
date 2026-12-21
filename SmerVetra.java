
public enum SmerVetra {
    ZIADNY(0, 0, "Žiadny"),
    SEVER(0, -1, "Sever (hore)"),
    JUH(0, 1, "Juh (dole)"),
    VYCHOD(1, 0, "Východ (vpravo)"),
    ZAPAD(-1, 0, "Západ (vľavo)");

    private final int dx;
    private final int dy;
    private final String popis;

    SmerVetra(int dx, int dy, String popis) {
        this.dx = dx;
        this.dy = dy;
        this.popis = popis;
    }

    public int getDx() {
        return this.dx;
    }

    public int getDy() {
        return this.dy;
    }

    @Override
    public String toString() {
        return this.popis;
    }
}