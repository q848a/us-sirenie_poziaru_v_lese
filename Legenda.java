import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;

/**
 * Legenda farieb lesa (Člen 3).
 *
 * TODO Člen 3: pre každý stav (strom, horí, dohorieva, vyhorené, prázdne)
 * nakresliť farebný štvorček a popis – rovnaké farby ako v ZobrazenieLesa.
 * GUI ju iba vloží do okna, nič iné od nej nepotrebuje.
 */
public class Legenda extends JPanel {

    public Legenda() {
        this.setPreferredSize(new Dimension(240, 130));
        this.add(new JLabel("TODO Člen 3: legenda"));
    }
}
