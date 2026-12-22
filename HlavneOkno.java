import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * Hlavné okno aplikácie – ovládanie simulácie (Člen 4).
 *
 * Vľavo: hustota, tlačidlá (Setup, Go/Pauza, Krok, Reset, Experiment),
 * rýchlosť, vietor a monitory. V strede les, vpravo legenda a graf priebehu.
 *
 * Klávesové skratky: S = Setup, medzerník = Go/Pauza, K = Krok, R = Reset.
 *
 * GUI volá tieto metódy ostatných členov (názvy nemeniť):
 *  - Člen 1: new Les(sirka, vyska, hustota, seed), les.reset()
 *  - Člen 2: simulacia.setVietor(SmerVetra, double sila 0 – 1)
 *  - Člen 3: Legenda, GrafPriebehu.pridajBod(krok, percento), GrafPriebehu.vymaz()
 *  - Člen 5: Experiment, Statistika
 */
public class HlavneOkno extends JFrame {

    private static final int SIRKA_LESA = 120;
    private static final int VYSKA_LESA = 120;

    private static final int MIN_ONESKORENIE = 5;
    private static final int MAX_ONESKORENIE = 500;

    // Model
    private Les les;
    private Simulacia simulacia;
    private long seed;
    private int hustotaLesa;
    private final Random generatorSeedov;

    // Zobrazenie (Člen 3)
    private final ZobrazenieLesa zobrazenie;
    private final Legenda legenda;
    private final GrafPriebehu graf;

    // Ovládacie prvky
    private final JSlider posuvnikHustota;
    private final JLabel popisHustota;
    private final JButton tlacidloSetup;
    private final JButton tlacidloGo;
    private final JButton tlacidloKrok;
    private final JButton tlacidloReset;
    private final JButton tlacidloExperiment;
    private final JSlider posuvnikRychlost;
    private final JComboBox<SmerVetra> vyberSmeruVetra;
    private final JSlider posuvnikSilyVetra;
    private final JLabel popisSilyVetra;
    private final JLabel monitorVyhorene;
    private final JLabel monitorKroky;
    private final JLabel stavovyRiadok;

    private final Timer casovac;

    public HlavneOkno() {
        super("Šírenie požiaru v lese");

        this.generatorSeedov = new Random();
        this.zobrazenie = new ZobrazenieLesa();
        this.legenda = new Legenda();
        this.graf = new GrafPriebehu();

        // --- Hustota ---
        this.posuvnikHustota = new JSlider(0, 100, 59);
        this.posuvnikHustota.setMajorTickSpacing(25);
        this.posuvnikHustota.setMinorTickSpacing(5);
        this.posuvnikHustota.setPaintTicks(true);
        this.posuvnikHustota.setPaintLabels(true);
        this.popisHustota = new JLabel();
        this.posuvnikHustota.addChangeListener(e -> this.aktualizujPopisHustoty());

        // --- Tlačidlá ---
        this.tlacidloSetup = new JButton("Setup");
        this.tlacidloGo = new JButton("Go");
        this.tlacidloKrok = new JButton("Krok");
        this.tlacidloReset = new JButton("Reset");
        this.tlacidloExperiment = new JButton("Experiment…");
        this.tlacidloSetup.addActionListener(e -> this.setup());
        this.tlacidloGo.addActionListener(e -> this.prepniBeh());
        this.tlacidloKrok.addActionListener(e -> this.jedenKrok());
        this.tlacidloReset.addActionListener(e -> this.reset());
        this.tlacidloExperiment.addActionListener(e -> this.spustiExperiment());
        this.tlacidloSetup.setToolTipText("Nový les podľa hustoty (S)");
        this.tlacidloGo.setToolTipText("Spustiť / pozastaviť (medzerník)");
        this.tlacidloKrok.setToolTipText("Jeden krok simulácie (K)");
        this.tlacidloReset.setToolTipText("Ten istý les znova od začiatku (R)");

        // --- Rýchlosť ---
        this.posuvnikRychlost = new JSlider(0, 100, 70);
        java.util.Hashtable<Integer, JLabel> popisyRychlosti = new java.util.Hashtable<>();
        popisyRychlosti.put(0, new JLabel("pomaly"));
        popisyRychlosti.put(100, new JLabel("rýchlo"));
        this.posuvnikRychlost.setLabelTable(popisyRychlosti);
        this.posuvnikRychlost.setMajorTickSpacing(25);
        this.posuvnikRychlost.setPaintTicks(true);
        this.posuvnikRychlost.setPaintLabels(true);

        // --- Vietor (Člen 2: Simulacia.setVietor) ---
        this.vyberSmeruVetra = new JComboBox<>(SmerVetra.values());
        this.posuvnikSilyVetra = new JSlider(0, 100, 50);
        this.popisSilyVetra = new JLabel();
        this.vyberSmeruVetra.addActionListener(e -> this.zmenVietor());
        this.posuvnikSilyVetra.addChangeListener(e -> this.zmenVietor());

        // --- Monitory ---
        this.monitorVyhorene = new JLabel();
        this.monitorVyhorene.setFont(this.monitorVyhorene.getFont().deriveFont(Font.BOLD, 18f));
        this.monitorKroky = new JLabel();
        this.stavovyRiadok = new JLabel(" ");

        this.casovac = new Timer(this.vypocitajOneskorenie(), e -> this.jedenKrok());
        this.posuvnikRychlost.addChangeListener(e -> {
            // aj prvý krok po stlačení Go má počkať podľa posuvníka
            this.casovac.setDelay(this.vypocitajOneskorenie());
            this.casovac.setInitialDelay(this.vypocitajOneskorenie());
        });

        this.poskladajOkno();
        this.nastavKlavesoveSkratky();
        this.aktualizujPopisHustoty();
        this.aktualizujPopisVetra();
        this.aktualizujMonitory();
        this.aktualizujTlacidla();
        this.nastavStav("Nastav hustotu a stlač Setup (S).");

        // Pri zatvorení okna zastavíme časovač - inak by Java bežala ďalej na pozadí
        // (v BlueJ by simulácia pokračovala neviditeľne a mimo BlueJ by sa program neukončil).
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                HlavneOkno.this.casovac.stop();
            }
        });
        this.pack();
        this.setMinimumSize(new Dimension(820, 520));
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    // ------------------------------------------------------------------
    // Akcie
    // ------------------------------------------------------------------

    /** Setup: nový náhodný les podľa hustoty. Seed si pamätáme pre Reset. */
    private void setup() {
        this.casovac.stop();
        this.hustotaLesa = this.posuvnikHustota.getValue();
        this.seed = this.generatorSeedov.nextLong();

        this.les = new Les(SIRKA_LESA, VYSKA_LESA, this.hustotaLesa / 100.0, this.seed);
        this.spustiOdZaciatku();
        this.aktualizujPopisHustoty();
        this.nastavStav("Les pripravený (hustota " + this.posuvnikHustota.getValue() + " %). Stlač Go.");
    }

    /** Reset: ten istý les (rovnaký seed) od začiatku – na porovnanie behov. */
    private void reset() {
        if (this.les == null) {
            return;
        }
        this.casovac.stop();
        this.les.reset();
        this.spustiOdZaciatku();
        this.nastavStav("Reset – ten istý les od začiatku. Stlač Go.");
    }

    /** Spoločná časť Setup a Reset: nová simulácia nad aktuálnym lesom. */
    private void spustiOdZaciatku() {
        // seed odvodený od seedu lesa -> Reset zopakuje rovnaký priebeh aj pri vetre
        // (posunutý, aby les a simulácia nepoužívali tú istú postupnosť náhodných čísel)
        this.simulacia = new Simulacia(this.les, this.seed + 0x9E3779B97F4A7C15L);
        this.zobrazenie.setSimulacia(this.simulacia);
        this.zmenVietor();
        this.simulacia.zapalLavyOkraj();

        this.graf.vymaz();
        this.graf.pridajBod(0, Statistika.percentoVyhorene(this.les));
        this.zobrazenie.setLes(this.les);
        this.aktualizujMonitory();
        this.aktualizujTlacidla();
    }

    private void prepniBeh() {
        if (this.simulacia == null || this.simulacia.jeKoniec()) {
            return;
        }
        if (this.casovac.isRunning()) {
            this.casovac.stop();
            this.nastavStav("Pozastavené.");
        } else {
            this.casovac.start();
            this.nastavStav("Simulácia beží...");
        }
        this.aktualizujTlacidla();
    }

    private void jedenKrok() {
        if (this.simulacia == null || this.simulacia.jeKoniec()) {
            this.casovac.stop();
            this.aktualizujTlacidla();
            return;
        }

        this.simulacia.krok();
        double percento = Statistika.percentoVyhorene(this.les);
        this.graf.pridajBod(this.simulacia.getPocetKrokov(), percento);
        this.zobrazenie.repaint();
        this.aktualizujMonitory();

        if (!this.casovac.isRunning()) {
            this.nastavStav("Krok " + this.simulacia.getPocetKrokov() + " – pokračuj Krokom (K) alebo Go.");
        }

        if (this.simulacia.jeKoniec()) {
            this.casovac.stop();
            this.nastavStav(String.format("Koniec – vyhorelo %.1f %% lesa po %d krokoch.",
                percento, this.simulacia.getPocetKrokov()));
            this.aktualizujTlacidla();
        }
    }

    /** Pošle aktuálny smer a silu vetra do simulácie (Člen 2). */
    private void zmenVietor() {
        this.aktualizujPopisVetra();
        if (this.simulacia != null) {
            SmerVetra smer = (SmerVetra)this.vyberSmeruVetra.getSelectedItem();
            this.simulacia.setVietor(smer, this.posuvnikSilyVetra.getValue() / 100.0);
        }
    }

    private void spustiExperiment() {
        JSpinner od = new JSpinner(new SpinnerNumberModel(50, 0, 100, 1));
        JSpinner po = new JSpinner(new SpinnerNumberModel(70, 0, 100, 1));
        JSpinner opakovania = new JSpinner(new SpinnerNumberModel(20, 1, 1000, 1));
        JPanel nastavenia = new JPanel(new GridLayout(0, 2, 10, 5));
        nastavenia.add(new JLabel("Hustota od (%):"));
        nastavenia.add(od);
        nastavenia.add(new JLabel("Hustota do (%):"));
        nastavenia.add(po);
        nastavenia.add(new JLabel("Opakovaní pre hustotu:"));
        nastavenia.add(opakovania);

        if (JOptionPane.showConfirmDialog(this, nastavenia, "Experiment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        int hustotaOd = (Integer)od.getValue();
        int hustotaDo = (Integer)po.getValue();
        if (hustotaOd > hustotaDo) {
            JOptionPane.showMessageDialog(this, "Hustota „od“ nemôže byť väčšia ako „do“.");
            return;
        }

        JFileChooser vyber = new JFileChooser();
        vyber.setSelectedFile(new File("vysledky.csv"));
        if (vyber.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String subor = vyber.getSelectedFile().getPath();
        Experiment experiment = new Experiment(SIRKA_LESA, VYSKA_LESA, hustotaOd, hustotaDo, (Integer)opakovania.getValue());

        // experiment trvá niekoľko sekúnd - beží na pozadí, aby okno nezamrzlo
        this.tlacidloExperiment.setEnabled(false);
        this.nastavStav("Experiment beží...");
        Thread vlakno = new Thread(() -> {
            String sprava;
            try {
                experiment.spusti(subor);
                sprava = "Experiment hotový, výsledky uložené do " + subor;
            } catch (IOException e) {
                sprava = "Nepodarilo sa uložiť CSV: " + e.getMessage();
            } catch (RuntimeException e) {
                // aby tlačidlo Experiment neostalo navždy vypnuté
                sprava = "Experiment zlyhal: " + e;
            }
            String vysledok = sprava;
            SwingUtilities.invokeLater(() -> {
                this.tlacidloExperiment.setEnabled(true);
                this.nastavStav(vysledok);
                JOptionPane.showMessageDialog(this, vysledok);
            });
        });
        // vlákno na pozadí nebráni ukončeniu programu po zatvorení okna
        vlakno.setDaemon(true);
        vlakno.start();
    }

    // ------------------------------------------------------------------
    // Aktualizácia prvkov
    // ------------------------------------------------------------------

    private void aktualizujTlacidla() {
        boolean lesExistuje = this.simulacia != null;
        boolean skoncene = lesExistuje && this.simulacia.jeKoniec();
        boolean bezi = this.casovac.isRunning();

        this.tlacidloGo.setEnabled(lesExistuje && !skoncene);
        this.tlacidloGo.setText(bezi ? "Pauza" : "Go");
        this.tlacidloKrok.setEnabled(lesExistuje && !skoncene && !bezi);
        this.tlacidloReset.setEnabled(lesExistuje);
    }

    private void aktualizujMonitory() {
        if (this.les == null) {
            this.monitorVyhorene.setText("Vyhorené: –");
            this.monitorKroky.setText("Kroky: 0");
            return;
        }
        this.monitorVyhorene.setText(String.format("Vyhorené: %.1f %%", Statistika.percentoVyhorene(this.les)));
        this.monitorKroky.setText("Kroky: " + this.simulacia.getPocetKrokov());
    }

    private void aktualizujPopisHustoty() {
        String text = "Hustota lesa: " + this.posuvnikHustota.getValue() + " %";
        // Ako v NetLogu: nová hustota sa prejaví až po Setup
        if (this.les != null && this.hustotaLesa != this.posuvnikHustota.getValue()) {
            text += " (po Setup)";
        }
        this.popisHustota.setText(text);
    }

    private void aktualizujPopisVetra() {
        boolean bezVetra = this.vyberSmeruVetra.getSelectedItem() == SmerVetra.ZIADNY;
        this.posuvnikSilyVetra.setEnabled(!bezVetra);
        this.popisSilyVetra.setText(bezVetra ? "Sila vetra: –" : "Sila vetra: " + this.posuvnikSilyVetra.getValue() + " %");
    }

    private void nastavStav(String sprava) {
        this.stavovyRiadok.setText(sprava);
    }

    private int vypocitajOneskorenie() {
        double podiel = this.posuvnikRychlost.getValue() / 100.0;
        return (int)Math.round(MAX_ONESKORENIE - podiel * (MAX_ONESKORENIE - MIN_ONESKORENIE));
    }

    // ------------------------------------------------------------------
    // Rozloženie okna a skratky
    // ------------------------------------------------------------------

    private void poskladajOkno() {
        JPanel tlacidla1 = this.riadokTlacidiel(this.tlacidloSetup, this.tlacidloGo, this.tlacidloKrok);
        JPanel tlacidla2 = this.riadokTlacidiel(this.tlacidloReset, this.tlacidloExperiment);

        JPanel vlavo = new JPanel();
        vlavo.setLayout(new BoxLayout(vlavo, BoxLayout.Y_AXIS));
        vlavo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        vlavo.setPreferredSize(new Dimension(260, 0));

        this.pridajDoPanela(vlavo, this.popisHustota);
        this.pridajDoPanela(vlavo, this.posuvnikHustota);
        vlavo.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(vlavo, tlacidla1);
        vlavo.add(Box.createVerticalStrut(5));
        this.pridajDoPanela(vlavo, tlacidla2);
        vlavo.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(vlavo, new JLabel("Rýchlosť simulácie:"));
        this.pridajDoPanela(vlavo, this.posuvnikRychlost);
        vlavo.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(vlavo, new JLabel("Smer vetra:"));
        this.pridajDoPanela(vlavo, this.vyberSmeruVetra);
        this.pridajDoPanela(vlavo, this.popisSilyVetra);
        this.pridajDoPanela(vlavo, this.posuvnikSilyVetra);
        vlavo.add(Box.createVerticalStrut(20));
        this.pridajDoPanela(vlavo, this.monitorVyhorene);
        this.pridajDoPanela(vlavo, this.monitorKroky);
        vlavo.add(Box.createVerticalGlue());

        JPanel vpravo = new JPanel();
        vpravo.setLayout(new BoxLayout(vpravo, BoxLayout.Y_AXIS));
        vpravo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        vpravo.setPreferredSize(new Dimension(260, 0));
        this.pridajDoPanela(vpravo, new JLabel("Legenda:"));
        this.pridajDoPanela(vpravo, this.legenda);
        vpravo.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(vpravo, new JLabel("Priebeh požiaru (% vyhorené / krok):"));
        this.pridajDoPanela(vpravo, this.graf);
        vpravo.add(Box.createVerticalGlue());

        this.stavovyRiadok.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        this.setLayout(new BorderLayout());
        this.add(vlavo, BorderLayout.WEST);
        this.add(this.zobrazenie, BorderLayout.CENTER);
        this.add(vpravo, BorderLayout.EAST);
        this.add(this.stavovyRiadok, BorderLayout.SOUTH);
    }

    private JPanel riadokTlacidiel(JButton... tlacidla) {
        JPanel riadok = new JPanel(new GridLayout(1, 0, 5, 0));
        for (JButton t : tlacidla) {
            // Tlačidlá nedostanú focus, aby medzerník nespúšťal tlačidlo pod kurzorom
            t.setFocusable(false);
            riadok.add(t);
        }
        return riadok;
    }

    private void pridajDoPanela(JPanel panel, JComponent prvok) {
        prvok.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (prvok instanceof JSlider || prvok instanceof JPanel || prvok instanceof JComboBox) {
            prvok.setMaximumSize(new Dimension(Integer.MAX_VALUE, prvok.getPreferredSize().height));
        }
        panel.add(prvok);
    }

    /** S = Setup, medzerník = Go/Pauza, K = Krok, R = Reset. */
    private void nastavKlavesoveSkratky() {
        this.vyberSmeruVetra.setFocusable(false);
        this.pridajSkratku("S", "setup", this::setup);
        this.pridajSkratku("SPACE", "go", this::prepniBeh);
        this.pridajSkratku("K", "krok", () -> {
            if (this.tlacidloKrok.isEnabled()) {
                this.jedenKrok();
            }
        });
        this.pridajSkratku("R", "reset", this::reset);
    }

    private void pridajSkratku(String klaves, String nazov, Runnable akcia) {
        JComponent koren = this.getRootPane();
        InputMap mapa = koren.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        mapa.put(KeyStroke.getKeyStroke(klaves), nazov);
        koren.getActionMap().put(nazov, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                akcia.run();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HlavneOkno::new);
    }
}
