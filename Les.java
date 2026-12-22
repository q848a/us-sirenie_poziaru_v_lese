import java.util.Random;

public class Les {
    private final StavPolicka[][] policka;
    private final StavPolicka[][] povodnyStav;
    private final double hustota;
    private int pocetStromov;

    public Les(int sirka, int vyska, double hustota) {
        this(sirka, vyska, hustota, new Random().nextLong());
    }

    public Les(int sirka, int vyska, double hustota, long seed) {
        if (sirka <= 0 || vyska <= 0) {
            throw new IllegalArgumentException("Rozmery lesa musia byť kladné: " + sirka + " × " + vyska);
        }
        if (Double.isNaN(hustota) || hustota < 0 || hustota > 1) {
            throw new IllegalArgumentException("Hustota musí byť v rozsahu 0 – 1: " + hustota);
        }
        this.hustota = hustota;
        this.policka = new StavPolicka[sirka][vyska];
        this.povodnyStav = new StavPolicka[sirka][vyska];
        Random nahoda = new Random(seed);
        for (int x = 0; x < sirka; x++) {
            for (int y = 0; y < vyska; y++) {
                StavPolicka stav = nahoda.nextDouble() < hustota ? StavPolicka.STROM : StavPolicka.PRAZDNE;
                this.policka[x][y] = stav;
                this.povodnyStav[x][y] = stav;
                if (stav != StavPolicka.PRAZDNE) {
                    this.pocetStromov++;
                }
            }
        }
    }

    public StavPolicka getStav(int x, int y) {
        return this.policka[x][y];
    }

    public void setStav(int x, int y, StavPolicka stav) {
        if (stav == null) {
            stav = StavPolicka.PRAZDNE;
        }
        boolean bolStrom = this.policka[x][y] != StavPolicka.PRAZDNE;
        boolean budeStrom = stav != StavPolicka.PRAZDNE;
        if (bolStrom != budeStrom) {
            this.pocetStromov += budeStrom ? 1 : -1;
        }
        this.policka[x][y] = stav;
    }

    public int getSirka() {
        return this.policka.length;
    }

    public int getVyska() {
        return this.policka[0].length;
    }

    public int getPocetStromov() {
        return this.pocetStromov;
    }

    public double getHustota() {
        return this.hustota;
    }

    public void reset() {
        this.pocetStromov = 0;
        for (int x = 0; x < this.getSirka(); x++) {
            for (int y = 0; y < this.getVyska(); y++) {
                this.policka[x][y] = this.povodnyStav[x][y];
                if (this.povodnyStav[x][y] != StavPolicka.PRAZDNE) {
                    this.pocetStromov++;
                }
            }
        }
    }
}
