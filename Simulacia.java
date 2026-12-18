import java.util.ArrayList;
import java.util.List;


public class Simulacia {
    private final Les les;
    private int pocetKrokov;

    public Simulacia(Les les) {
        this.les = les;
        this.pocetKrokov = 0;
    }

   
    public void zapalLavyOkraj() {
        for (int y = 0; y < this.les.getVyska(); y++) {
            if (this.les.getStav(0, y) == StavPolicka.STROM) {
                this.les.setStav(0, y, StavPolicka.HORI);
            }
        }
    }


    public void krok() {
        List<int[]> noveOhne = new ArrayList<>();
        int[][] smery = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

        for (int x = 0; x < this.les.getSirka(); x++) {
            for (int y = 0; y < this.les.getVyska(); y++) {
                StavPolicka stav = this.les.getStav(x, y);
                if (stav == StavPolicka.HORI) {
                    for (int[] s : smery) {
                        int nx = x + s[0];
                        int ny = y + s[1];
                        if (nx >= 0 && ny >= 0 && nx < this.les.getSirka() && ny < this.les.getVyska()
                                && this.les.getStav(nx, ny) == StavPolicka.STROM) {
                            noveOhne.add(new int[]{nx, ny});
                        }
                    }
                    this.les.setStav(x, y, StavPolicka.DOHORIEVA);
                } else if (stav == StavPolicka.DOHORIEVA) {
                    this.les.setStav(x, y, StavPolicka.VYHORENE);
                }
            }
        }
        for (int[] p : noveOhne) {
            this.les.setStav(p[0], p[1], StavPolicka.HORI);
        }
        this.pocetKrokov++;
    }


    public boolean jeKoniec() {
        for (int x = 0; x < this.les.getSirka(); x++) {
            for (int y = 0; y < this.les.getVyska(); y++) {
                StavPolicka stav = this.les.getStav(x, y);
                if (stav == StavPolicka.HORI || stav == StavPolicka.DOHORIEVA) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getPocetKrokov() {
        return this.pocetKrokov;
    }
}
