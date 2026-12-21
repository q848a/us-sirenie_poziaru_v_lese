import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;

/**
 * Čiarový graf: percento vyhoreného lesa podľa kroku simulácie (Člen 3).
 * GUI volá vymaz() pri Setup/Reset a pridajBod(...) po každom kroku.
 * Názvy metód nemeniť.
 */
public class GrafPriebehu extends JPanel {

    public GrafPriebehu() {
        this.setPreferredSize(new Dimension(240, 180));
        this.add(new JLabel("TODO Člen 3: graf priebehu"));
    }

    /**
     * TODO Člen 3: uložiť bod (krok, percento 0 – 100) a prekresliť graf.
     * Zatiaľ nerobí nič.
     */
    public void pridajBod(int krok, double percento) {
    }

    /** TODO Člen 3: vymazať všetky body (nová simulácia). Zatiaľ nerobí nič. */
    public void vymaz() {
    }
}
