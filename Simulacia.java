import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulacia {
    private static final double SPOMALENIE_PROTI_VETRU = 0.8;
    private static final double SANCA_PRESKOKU = 0.5;

    private final Les les;
    private final int[][] intenzita;
    private final Random nahoda;
    private int pocetKrokov;
    private SmerVetra smerVetra;
    private double silaVetra;

    public Simulacia(Les les) {
        this(les, new Random().nextLong());
    }

    public Simulacia(Les les, long seed) {
        this.les = les;
        this.intenzita = new int[les.getSirka()][les.getVyska()];
        this.nahoda = new Random(seed);
        this.pocetKrokov = 0;
        this.smerVetra = SmerVetra.ZIADNY;
        this.silaVetra = 0;
    }

    public void zapalLavyOkraj() {
        this.pocetKrokov = 0;
        for (int x = 0; x < this.les.getSirka(); x++) {
            for (int y = 0; y < this.les.getVyska(); y++) {
                this.intenzita[x][y] = 0;
            }
        }
        for (int y = 0; y < this.les.getVyska(); y++) {
            if (this.les.getStav(0, y) == StavPolicka.STROM) {
                this.les.setStav(0, y, StavPolicka.HORI);
                this.intenzita[0][y] = 3;
            }
        }
    }

    public void krok() {
        List<int[]> noveOhne = new ArrayList<>();
        int[][] smery = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        boolean fuka = this.smerVetra != SmerVetra.ZIADNY && this.silaVetra > 0;

        for (int x = 0; x < this.les.getSirka(); x++) {
            for (int y = 0; y < this.les.getVyska(); y++) {
                StavPolicka stav = this.les.getStav(x, y);

                if (stav == StavPolicka.HORI) {
                    for (int[] s : smery) {
                        int nx = x + s[0];
                        int ny = y + s[1];
                        if (!this.jeVLese(nx, ny)) {
                            continue;
                        }
                        boolean protiVetru = fuka
                            && s[0] == -this.smerVetra.getDx() && s[1] == -this.smerVetra.getDy();
                        boolean poVetre = fuka
                            && s[0] == this.smerVetra.getDx() && s[1] == this.smerVetra.getDy();

                        if (this.les.getStav(nx, ny) == StavPolicka.STROM) {
                            double sanca = protiVetru ? 1.0 - SPOMALENIE_PROTI_VETRU * this.silaVetra : 1.0;
                            if (this.nahoda.nextDouble() < sanca) {
                                noveOhne.add(new int[]{nx, ny});
                            }
                        } else if (poVetre) {
                            int px = nx + s[0];
                            int py = ny + s[1];
                            if (this.jeVLese(px, py) && this.les.getStav(px, py) == StavPolicka.STROM
                                    && this.nahoda.nextDouble() < SANCA_PRESKOKU * this.silaVetra) {
                                noveOhne.add(new int[]{px, py});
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
        this.smerVetra = smer == null ? SmerVetra.ZIADNY : smer;
        this.silaVetra = Double.isNaN(sila) ? 0 : Math.max(0, Math.min(1, sila));
    }

    public int getIntenzita(int x, int y) {
        return this.intenzita[x][y];
    }

    private boolean jeVLese(int x, int y) {
        return x >= 0 && y >= 0 && x < this.les.getSirka() && y < this.les.getVyska();
    }
}
