import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Vykreslenie lesa. Les sa prispôsobí veľkosti panela a je vycentrovaný.
 * Dohorievajúce políčka (uhlíky) tmavnú podľa intenzity zo Simulacie.
 */
public class ZobrazenieLesa extends JPanel {
    public static final Color FARBA_STROM = new Color(34, 139, 34);
    public static final Color FARBA_HORI = Color.RED;
    public static final Color FARBA_UHLIKY_SILNE = new Color(190, 45, 0);
    public static final Color FARBA_UHLIKY_SLABE = new Color(115, 20, 0);
    public static final Color FARBA_VYHORENE = new Color(70, 45, 20);
    public static final Color FARBA_PRAZDNE = Color.BLACK;
    private static final Color FARBA_POZADIA = new Color(45, 45, 48);

    private Les les;
    private Simulacia simulacia;

    public ZobrazenieLesa() {
        this.setPreferredSize(new Dimension(600, 600));
        // pozadie je iné ako prázdne políčka, aby bolo vidno okraj lesa
        this.setBackground(FARBA_POZADIA);
    }

    public void setLes(Les les) {
        this.les = les;
        this.prekresli();
    }

    /** Voliteľné: simulácia dodá intenzitu ohňa pre odtiene uhlíkov. */
    public void setSimulacia(Simulacia simulacia) {
        this.simulacia = simulacia;
        this.prekresli();
    }

    public void prekresli() {
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.les == null) {
            return;
        }

        int sirka = this.les.getSirka();
        int vyska = this.les.getVyska();
        if (sirka <= 0 || vyska <= 0 || this.getWidth() <= 0 || this.getHeight() <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D)g.create();
        int velkostPolicka = Math.min(this.getWidth() / sirka, this.getHeight() / vyska);
        double mierka = 1.0;
        if (velkostPolicka < 1) {
            // panel je menší ako mriežka: zmenšíme celý les, aby sa zmestil celý
            velkostPolicka = 1;
            mierka = Math.min((double)this.getWidth() / sirka, (double)this.getHeight() / vyska);
        }
        double sirkaLesa = sirka * velkostPolicka * mierka;
        double vyskaLesa = vyska * velkostPolicka * mierka;
        g2.translate((this.getWidth() - sirkaLesa) / 2, (this.getHeight() - vyskaLesa) / 2);
        g2.scale(mierka, mierka);

        for (int x = 0; x < sirka; x++) {
            for (int y = 0; y < vyska; y++) {
                g2.setColor(this.farba(x, y));
                g2.fillRect(x * velkostPolicka, y * velkostPolicka, velkostPolicka, velkostPolicka);
            }
        }
        g2.dispose();
    }

    private Color farba(int x, int y) {
        StavPolicka stav = this.les.getStav(x, y);
        if (stav == StavPolicka.DOHORIEVA && this.simulacia != null) {
            return this.simulacia.getIntenzita(x, y) >= 2 ? FARBA_UHLIKY_SILNE : FARBA_UHLIKY_SLABE;
        }
        return ZobrazenieLesa.farbaStavu(stav);
    }

    /** Farba stavu políčka – používa ju aj Legenda, aby farby sedeli. */
    public static Color farbaStavu(StavPolicka stav) {
        if (stav == null) {
            return FARBA_PRAZDNE;
        }
        switch (stav) {
            case STROM:     return FARBA_STROM;
            case HORI:      return FARBA_HORI;
            case DOHORIEVA: return FARBA_UHLIKY_SILNE;
            case VYHORENE:  return FARBA_VYHORENE;
            case PRAZDNE:
            default:        return FARBA_PRAZDNE;
        }
    }
}
