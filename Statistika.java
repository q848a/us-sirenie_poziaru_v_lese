/**
 * Výsledky simulácie: percento vyhoreného lesa, počet krokov
 * a informácia, či oheň dosiahol pravý okraj.
 */
public class Statistika {
    private final double percentoVyhorene;
    private final int pocetKrokov;
    private final boolean dosiahlPravyOkraj;

    public Statistika(Les les, Simulacia simulacia) {
        this.percentoVyhorene = Statistika.percentoVyhorene(les);
        this.pocetKrokov = simulacia.getPocetKrokov();
        this.dosiahlPravyOkraj = Statistika.dosiahlPravyOkraj(les);
    }

    public double getPercentoVyhorene() {
        return this.percentoVyhorene;
    }

    public int getPocetKrokov() {
        return this.pocetKrokov;
    }

    public boolean isDosiahlPravyOkraj() {
        return this.dosiahlPravyOkraj;
    }

    /** Percento stromov, ktoré oheň zasiahol (používa aj HlavneOkno). */
    public static double percentoVyhorene(Les les) {
        if (les.getPocetStromov() == 0) {
            return 0;
        }
        int zasiahnute = 0;
        for (int x = 0; x < les.getSirka(); x++) {
            for (int y = 0; y < les.getVyska(); y++) {
                if (Statistika.jeZasiahnute(les.getStav(x, y))) {
                    zasiahnute++;
                }
            }
        }
        return 100.0 * zasiahnute / les.getPocetStromov();
    }

    /** Vráti true, ak oheň zasiahol aspoň jedno políčko v poslednom stĺpci. */
    public static boolean dosiahlPravyOkraj(Les les) {
        // pri jedinom stĺpci je ľavý okraj zároveň pravý - prechod nemá zmysel
        if (les.getSirka() < 2) {
            return false;
        }
        int x = les.getSirka() - 1;
        for (int y = 0; y < les.getVyska(); y++) {
            if (Statistika.jeZasiahnute(les.getStav(x, y))) {
                return true;
            }
        }
        return false;
    }

    private static boolean jeZasiahnute(StavPolicka stav) {
        return stav == StavPolicka.HORI || stav == StavPolicka.DOHORIEVA || stav == StavPolicka.VYHORENE;
    }
}
