
public class Statistika {


    public static double percentoVyhorene(Les les) {
        if (les.getPocetStromov() == 0) {
            return 0;
        }
        int zasiahnute = 0;
        for (int x = 0; x < les.getSirka(); x++) {
            for (int y = 0; y < les.getVyska(); y++) {
                StavPolicka stav = les.getStav(x, y);
                if (stav == StavPolicka.HORI || stav == StavPolicka.DOHORIEVA || stav == StavPolicka.VYHORENE) {
                    zasiahnute++;
                }
            }
        }
        return 100.0 * zasiahnute / les.getPocetStromov();
    }
}
