import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

public class ZobrazenieLesa extends JPanel {
    private static final int PREDVOLENA_VELKOST_POLICKA = 5;
    private static final Color FARBA_STROM = new Color(34, 139, 34);
    private static final Color FARBA_HORI = Color.RED;
    private static final Color FARBA_DOHORIEVA = new Color(140, 20, 0);
    private static final Color FARBA_VYHORENE = new Color(70, 45, 20);
    private static final Color FARBA_PRAZDNE = Color.BLACK;

    private Les les;

    public ZobrazenieLesa() {
        this.setPreferredSize(new Dimension(600, 600));
        this.setBackground(FARBA_PRAZDNE);
    }

    public void setLes(Les les) {
        this.les = les;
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
        if (sirka <= 0 || vyska <= 0) {
            return;
        }

        int velkostX = this.getWidth() / sirka;
        int velkostY = this.getHeight() / vyska;
        int velkostPolicka = Math.max(1, Math.min(velkostX, velkostY));

        if (velkostX == 0 || velkostY == 0) {
            velkostPolicka = PREDVOLENA_VELKOST_POLICKA;
        }

        int offsetX = (this.getWidth() - sirka * velkostPolicka) / 2;
        int offsetY = (this.getHeight() - vyska * velkostPolicka) / 2;

        for (int x = 0; x < sirka; x++) {
            for (int y = 0; y < vyska; y++) {
                g.setColor(this.farba(this.les.getStav(x, y)));
                g.fillRect(
                    offsetX + x * velkostPolicka,
                    offsetY + y * velkostPolicka,
                    velkostPolicka,
                    velkostPolicka
                );
            }
        }
    }

    private Color farba(StavPolicka stav) {
        if (stav == null) {
            return FARBA_PRAZDNE;
        }
        switch (stav) {
            case STROM:     return FARBA_STROM;
            case HORI:      return FARBA_HORI;
            case DOHORIEVA: return FARBA_DOHORIEVA;
            case VYHORENE:  return FARBA_VYHORENE;
            case PRAZDNE:
            default:        return FARBA_PRAZDNE;
        }
    }
}
