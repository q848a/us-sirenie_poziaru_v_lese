/**
 * Smer, KAM vietor fúka (dx, dy = posun v mriežke). Napr. VYCHOD fúka doprava.
 */
public enum SmerVetra {
    ZIADNY(0, 0, "Žiadny"),
    SEVER(0, -1, "Na sever (hore)"),
    JUH(0, 1, "Na juh (dole)"),
    VYCHOD(1, 0, "Na východ (vpravo)"),
    ZAPAD(-1, 0, "Na západ (vľavo)");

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