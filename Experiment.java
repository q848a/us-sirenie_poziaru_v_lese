import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Spustí simuláciu pre rozsah hustôt (po 1 %), každú hustotu viackrát,
 * a do CSV uloží priemerné percento vyhoreného lesa, priemerný počet krokov
 * a pravdepodobnosť prechodu ohňa. Ukazuje kritickú hranicu okolo 59 %.
 */
public class Experiment {
    private final int sirka;
    private final int vyska;
    private final int hustotaOd;
    private final int hustotaDo;
    private final int opakovania;

    public Experiment(int sirka, int vyska, int hustotaOd, int hustotaDo, int opakovania) {
        this.sirka = sirka;
        this.vyska = vyska;
        this.hustotaOd = hustotaOd;
        this.hustotaDo = hustotaDo;
        // aspoň jedno opakovanie, inak by priemery vyšli NaN
        this.opakovania = Math.max(1, opakovania);
    }

    /**
     * Spustí experiment a výsledky uloží do CSV súboru.
     * CSV používa bodkočiarku a desatinnú čiarku (slovenský Excel).
     */
    public void spusti(String csvSubor) throws IOException {
        try (PrintWriter csv = new PrintWriter(new FileWriter(csvSubor))) {
            csv.println("hustota;priemer_vyhorene;priemer_krokov;pravdepodobnost_prechodu");

            for (int hustota = this.hustotaOd; hustota <= this.hustotaDo; hustota++) {
                double sucetVyhorene = 0;
                double sucetKrokov = 0;
                int prechody = 0;

                for (int i = 0; i < this.opakovania; i++) {
                    Statistika s = this.spustJednuSimulaciu(hustota / 100.0);
                    sucetVyhorene += s.getPercentoVyhorene();
                    sucetKrokov += s.getPocetKrokov();
                    if (s.isDosiahlPravyOkraj()) {
                        prechody++;
                    }
                }

                double priemerVyhorene = sucetVyhorene / this.opakovania;
                double priemerKrokov = sucetKrokov / this.opakovania;
                double pravdepodobnost = (double)prechody / this.opakovania;
                csv.println(String.format("%d;%.2f;%.2f;%.3f",
                    hustota, priemerVyhorene, priemerKrokov, pravdepodobnost).replace('.', ','));
            }
        }
    }

    private Statistika spustJednuSimulaciu(double hustota) {
        Les les = new Les(this.sirka, this.vyska, hustota);
        Simulacia simulacia = new Simulacia(les);
        simulacia.zapalLavyOkraj();
        while (!simulacia.jeKoniec()) {
            simulacia.krok();
        }
        return new Statistika(les, simulacia);
    }
}
