import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Čiarový graf: percento vyhoreného lesa podľa kroku simulácie.
 * GUI volá vymaz() pri Setup/Reset a pridajBod(...) po každom kroku.
 */
public class GrafPriebehu extends JPanel {
    private static final Color FARBA_CIARY = new Color(37, 125, 224);
    private static final Color FARBA_MRIEZKY = new Color(220, 220, 220);
    private static final Color FARBA_OSI = new Color(150, 150, 150);
    private static final int OKRAJ_VLAVO = 44;
    private static final int OKRAJ_VPRAVO = 10;
    private static final int OKRAJ_HORE = 8;
    private static final int OKRAJ_DOLE = 22;

    private final List<Integer> kroky;
    private final List<Double> percenta;

    public GrafPriebehu() {
        this.kroky = new ArrayList<>();
        this.percenta = new ArrayList<>();
        this.setPreferredSize(new Dimension(240, 180));
        this.setBackground(Color.WHITE);
        this.setBorder(javax.swing.BorderFactory.createLineBorder(FARBA_MRIEZKY));
    }

    /** Uloží bod (krok, percento 0 – 100) a prekreslí graf. */
    public void pridajBod(int krok, double percento) {
        this.kroky.add(krok);
        this.percenta.add(Math.max(0, Math.min(100, percento)));
        this.repaint();
    }

    /** Vymaže všetky body (nová simulácia). */
    public void vymaz() {
        this.kroky.clear();
        this.percenta.clear();
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(this.getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g2.getFontMetrics();

        int x0 = OKRAJ_VLAVO;
        int y0 = OKRAJ_HORE;
        int w = this.getWidth() - OKRAJ_VLAVO - OKRAJ_VPRAVO;
        int h = this.getHeight() - OKRAJ_HORE - OKRAJ_DOLE;
        if (w <= 0 || h <= 0) {
            g2.dispose();
            return;
        }

        // vodorovné čiary a popisy osi y (0, 25, 50, 75, 100 %)
        for (int p = 0; p <= 100; p += 25) {
            int y = y0 + h - (int)Math.round(p / 100.0 * h);
            g2.setColor(FARBA_MRIEZKY);
            g2.drawLine(x0, y, x0 + w, y);
            g2.setColor(Color.DARK_GRAY);
            String text = p + " %";
            g2.drawString(text, x0 - 6 - fm.stringWidth(text), y + fm.getAscent() / 2 - 1);
        }
        g2.setColor(FARBA_OSI);
        g2.drawLine(x0, y0 + h, x0 + w, y0 + h);

        int maxKrok = 1;
        for (int k : this.kroky) {
            maxKrok = Math.max(maxKrok, k);
        }
        // popisy osi x: 0 a posledný krok
        g2.setColor(Color.DARK_GRAY);
        int textY = y0 + h + fm.getAscent() + 4;
        g2.drawString("0", x0, textY);
        String posledny = "krok " + maxKrok;
        g2.drawString(posledny, x0 + w - fm.stringWidth(posledny), textY);

        if (this.kroky.isEmpty()) {
            g2.dispose();
            return;
        }

        Path2D.Double ciara = new Path2D.Double();
        for (int i = 0; i < this.kroky.size(); i++) {
            double x = x0 + (double)this.kroky.get(i) / maxKrok * w;
            double y = y0 + h - this.percenta.get(i) / 100.0 * h;
            if (i == 0) {
                ciara.moveTo(x, y);
            } else {
                ciara.lineTo(x, y);
            }
        }
        g2.setColor(FARBA_CIARY);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(ciara);
        g2.dispose();
    }
}
