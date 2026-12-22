import javax.swing.SwingUtilities;

/**
 * Vstupný bod programu - otvorí hlavné okno.
 * Experiment sa spúšťa tlačidlom "Experiment…" v okne.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(HlavneOkno::new);
    }
}
