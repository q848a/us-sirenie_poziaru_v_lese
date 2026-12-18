import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;


public class ZobrazenieLesa extends JPanel {
    private static final int VELKOST_POLICKA = 5;
    private Les les;

    public ZobrazenieLesa() {
        this.setPreferredSize(new Dimension(600, 600));
        this.setBackground(Color.BLACK);
    }

    public void setLes(Les les) {
        this.les = les;
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.les == null) {
            return;
        }
        for (int x = 0; x < this.les.getSirka(); x++) {
            for (int y = 0; y < this.les.getVyska(); y++) {
                g.setColor(this.farba(this.les.getStav(x, y)));
                g.fillRect(x * VELKOST_POLICKA, y * VELKOST_POLICKA, VELKOST_POLICKA, VELKOST_POLICKA);
            }
        }
    }

    private Color farba(StavPolicka stav) {
        switch (stav) {
            case STROM:     return new Color(34, 139, 34);
            case HORI:      return Color.RED;
            case DOHORIEVA: return new Color(140, 20, 0);
            case VYHORENE:  return new Color(70, 45, 20);
            default:        return Color.BLACK;
        }
    }
}
