import java.util.Random;


public class Les {
    private final StavPolicka[][] policka;
    private final int pocetStromov;

    public Les(int sirka, int vyska, double hustota) {
        this.policka = new StavPolicka[sirka][vyska];
        Random nahoda = new Random();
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

    // ------------------------------------------------------------------
    // TODO Člen 1 – GUI už tieto metódy volá, doplň ich telo (názvy nemeniť)
    // ------------------------------------------------------------------

    /**
     * TODO Člen 1: vygenerovať les pomocou new Random(seed),
     * aby rovnaký seed dal vždy rovnaký les.
     * Zatiaľ seed ignoruje.
     */
    public Les(int sirka, int vyska, double hustota, long seed) {
        this(sirka, vyska, hustota);
    }

    /**
     * TODO Člen 1: vrátiť les do stavu po vygenerovaní
     * (horiace, dohorievajúce a vyhorené políčka späť na STROM).
     * Volá ho tlačidlo Reset. Zatiaľ nerobí nič.
     */
    public void reset() {
    }

    /** TODO Člen 1: vrátiť hustotu, s ktorou bol les vytvorený. */
    public double getHustota() {
        return 0;
    }
}
