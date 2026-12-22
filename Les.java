import java.util.Random;

public class Les {
    private final StavPolicka[][] policka;
    private final int pocetStromov;
    private final double hustota;

    public Les(int sirka, int vyska, double hustota) {
        this(sirka, vyska, hustota, new Random().nextLong());
    }
    
    public Les(int sirka, int vyska, double hustota, long seed) {
        this.hustota = hustota;
        this.policka = new StavPolicka[sirka][vyska];
        Random nahoda = new Random(seed);
        int stromy = 0;
        for (int x = 0; x < sirka; x++) {
            for (int y = 0; y < vyska; y++) {
                if (nahoda.nextDouble() < hustota) {
                    this.policka[x][y] = StavPolicka.STROM;
                    stromy++;
                } else {
                    this.policka[x][y] = StavPolicka.PRAZDNE;
                }
            }
        }
        this.pocetStromov = stromy;
    }

    public StavPolicka getStav(int x, int y) {
        return this.policka[x][y];
    }

    public void setStav(int x, int y, StavPolicka stav) {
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
        for (int x = 0; x < this.getSirka(); x++) {
            for (int y = 0; y < this.getVyska(); y++) {
                if (this.policka[x][y] == StavPolicka.HORI 
                        || this.policka[x][y] == StavPolicka.DOHORIEVA 
                        || this.policka[x][y] == StavPolicka.VYHORENE) {
                    this.policka[x][y] = StavPolicka.STROM;
                }
            }
        }
    }
}