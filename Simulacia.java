import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulacia {
    private final Les les;
    private final int[][] intenzita;
    private final Random nahoda;
    private int pocetKrokov;
    private SmerVetra smerVetra;
    private double silaVetra;

    public Simulacia(Les les) {
        this.les = les;
        this.intenzita = new int[les.getSirka()][les.getVyska()];
        this.nahoda = new Random();
        this.pocetKrokov = 0;
        this.smerVetra = SmerVetra.ZIADNY;
        this.silaVetra = 0;
    }

    public void zapalLavyOkraj() {
        this.pocetKrokov = 0;
        for (int y = 0; y < this.les.getVyska(); y++) {
            if (this.les.getStav(0, y) == StavPolicka.STROM) {
                this.les.setStav(0, y, StavPolicka.HORI);
                this.intenzita[0][y] = 3;
            }
        }
    }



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
                            double sanca = 1.0;
                            if (this.smerVetra != SmerVetra.ZIADNY) {
                                if (s[0] == -this.smerVetra.getDx() && s[1] == -this.smerVetra.getDy()) {
                                    sanca = 1.0 - (0.8 * this.silaVetra);
                                }
                            }
                            if (this.nahoda.nextDouble() < sanca) {
                                noveOhne.add(new int[]{nx, ny});
                            }
                        }
                    }
                    this.les.setStav(x, y, StavPolicka.DOHORIEVA);
                    this.intenzita[x][y] = 2;

                } else if (stav == StavPolicka.DOHORIEVA) {
                    if (this.intenzita[x][y] > 1) {
                        this.intenzita[x][y] = 1;
                    } else {
                        this.les.setStav(x, y, StavPolicka.VYHORENE);
                        this.intenzita[x][y] = 0;
                    }
                }
            }
        }

        for (int[] p : noveOhne) {
            this.les.setStav(p[0], p[1], StavPolicka.HORI);
            this.intenzita[p[0]][p[1]] = 3;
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

    public void setVietor(SmerVetra smer, double sila) {
        this.smerVetra = smer;
        this.silaVetra = sila;
    }

    public int getIntenzita(int x, int y) {
        return this.intenzita[x][y];
    }
}
