import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Legenda farieb lesa – rovnaké farby ako v ZobrazenieLesa.
 */
public class Legenda extends JPanel {
    private static final int VELKOST_STVORCEKA = 16;
    private static final int RIADOK = 24;

    private static final Color[] FARBY = {
        ZobrazenieLesa.FARBA_STROM,
        ZobrazenieLesa.FARBA_HORI,
        ZobrazenieLesa.FARBA_UHLIKY_SILNE,
        ZobrazenieLesa.FARBA_UHLIKY_SLABE,
        ZobrazenieLesa.FARBA_VYHORENE,
        ZobrazenieLesa.FARBA_PRAZDNE
    };
    private static final String[] POPISY = {
        "Strom",
        "Horí",
        "Dohorieva (silné uhlíky)",
        "Dohorieva (slabé uhlíky)",
        "Vyhorené",
        "Prázdne (bez stromu)"
    };

    public Legenda() {
        this.setPreferredSize(new Dimension(240, FARBY.length * RIADOK + 8));
        this.setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(this.getFont().deriveFont(Font.PLAIN, 13f));
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < FARBY.length; i++) {
            int y = 4 + i * RIADOK;
            g2.setColor(FARBY[i]);
            g2.fillRect(0, y, VELKOST_STVORCEKA, VELKOST_STVORCEKA);
            g2.setColor(Color.GRAY);
            g2.drawRect(0, y, VELKOST_STVORCEKA, VELKOST_STVORCEKA);
            g2.setColor(this.getForeground());
            int textY = y + (VELKOST_STVORCEKA + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(POPISY[i], VELKOST_STVORCEKA + 10, textY);
        }
        g2.dispose();
    }
}
