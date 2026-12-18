import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;


public class HlavneOkno extends JFrame {

    
    private static final int SIRKA_LESA = 120;
    private static final int VYSKA_LESA = 120;

    
    private static final int MIN_ONESKORENIE = 5;
    private static final int MAX_ONESKORENIE = 500;

   
    private Les les;
    private Simulacia simulacia;
    private final ZobrazenieLesa zobrazenie;

   
    private final JSlider posuvnikHustota;
    private final JLabel popisHustota;
    private final JButton tlacidloSetup;
    private final JButton tlacidloGo;
    private final JButton tlacidloKrok;
    private final JButton tlacidloExperiment;
    private final JSlider posuvnikRychlost;
    private final JLabel monitorVyhorene;
    private final JLabel monitorKroky;
    private final JLabel stavovyRiadok;

   
    private final Timer casovac;

    public HlavneOkno() {
        super("Šírenie požiaru v lese");

        this.zobrazenie = new ZobrazenieLesa();

   
        this.posuvnikHustota = new JSlider(0, 100, 59);
        this.posuvnikHustota.setMajorTickSpacing(25);
        this.posuvnikHustota.setMinorTickSpacing(5);
        this.posuvnikHustota.setPaintTicks(true);
        this.posuvnikHustota.setPaintLabels(true);
        this.popisHustota = new JLabel();
        this.posuvnikHustota.addChangeListener(e -> this.aktualizujPopisHustoty());

     
        this.tlacidloSetup = new JButton("Setup");
        this.tlacidloGo = new JButton("Go");
        this.tlacidloKrok = new JButton("Krok");
        this.tlacidloSetup.addActionListener(e -> this.setup());
        this.tlacidloGo.addActionListener(e -> this.prepniBeh());
        this.tlacidloKrok.addActionListener(e -> this.jedenKrok());
        this.tlacidloExperiment = new JButton("Experiment…");
        this.tlacidloExperiment.addActionListener(e -> this.spustiExperiment());

       
        this.posuvnikRychlost = new JSlider(0, 100, 70);

     
        this.monitorVyhorene = new JLabel();
        this.monitorVyhorene.setFont(this.monitorVyhorene.getFont().deriveFont(Font.BOLD, 18f));
        this.monitorKroky = new JLabel();
        this.stavovyRiadok = new JLabel(" ");

        this.casovac = new Timer(this.vypocitajOneskorenie(), e -> this.jedenKrok());
        this.posuvnikRychlost.addChangeListener(e -> this.casovac.setDelay(this.vypocitajOneskorenie()));

        this.poskladajOkno();
        this.aktualizujPopisHustoty();
        this.aktualizujMonitory();
        this.aktualizujTlacidla();
        this.nastavStav("Nastav hustotu a stlač Setup.");

        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }


    private void setup() {
        this.casovac.stop();
        double hustota = this.posuvnikHustota.getValue() / 100.0;

        this.les = new Les(SIRKA_LESA, VYSKA_LESA, hustota);
        this.simulacia = new Simulacia(this.les);
        this.simulacia.zapalLavyOkraj();

        this.zobrazenie.setLes(this.les);
        this.aktualizujMonitory();
        this.aktualizujTlacidla();
        this.nastavStav("Les pripravený (hustota " + this.posuvnikHustota.getValue() + " %). Stlač Go.");
    }

  
    private void prepniBeh() {
        if (this.simulacia == null) {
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
        this.zobrazenie.repaint();
        this.aktualizujMonitory();

        if (this.simulacia.jeKoniec()) {
            this.casovac.stop();
            this.nastavStav(String.format("Koniec – vyhorelo %.1f %% lesa po %d krokoch.",
                Statistika.percentoVyhorene(this.les), this.simulacia.getPocetKrokov()));
            this.aktualizujTlacidla();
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
        new Thread(() -> {
            String sprava;
            try {
                experiment.spusti(subor);
                sprava = "Experiment hotový, výsledky uložené do " + subor;
            } catch (IOException e) {
                sprava = "Nepodarilo sa uložiť CSV: " + e.getMessage();
            }
            String vysledok = sprava;
            SwingUtilities.invokeLater(() -> {
                this.tlacidloExperiment.setEnabled(true);
                this.nastavStav(vysledok);
                JOptionPane.showMessageDialog(this, vysledok);
            });
        }).start();
    }

    private void aktualizujTlacidla() {
        boolean lesExistuje = this.simulacia != null;
        boolean skoncene = lesExistuje && this.simulacia.jeKoniec();
        boolean bezi = this.casovac.isRunning();

        this.tlacidloGo.setEnabled(lesExistuje && !skoncene);
        this.tlacidloGo.setText(bezi ? "Pauza" : "Go");
        this.tlacidloKrok.setEnabled(lesExistuje && !skoncene && !bezi);
    }

    private void aktualizujMonitory() {
        if (this.les == null) {
            this.monitorVyhorene.setText("Percent burned: –");
            this.monitorKroky.setText("Kroky: 0");
            return;
        }
        this.monitorVyhorene.setText(String.format("Percent burned: %.1f %%", Statistika.percentoVyhorene(this.les)));
        this.monitorKroky.setText("Kroky: " + this.simulacia.getPocetKrokov());
    }

    private void aktualizujPopisHustoty() {
        String text = "Density: " + this.posuvnikHustota.getValue() + " %";

        if (this.les != null) {
            text += " (prejaví sa po Setup)";
        }
        this.popisHustota.setText(text);
    }

    private void nastavStav(String sprava) {
        this.stavovyRiadok.setText(sprava);
    }


    private int vypocitajOneskorenie() {
        double podiel = this.posuvnikRychlost.getValue() / 100.0;
        return (int)Math.round(MAX_ONESKORENIE - podiel * (MAX_ONESKORENIE - MIN_ONESKORENIE));
    }

 
    private void poskladajOkno() {
        JPanel tlacidla = new JPanel();
        tlacidla.setLayout(new BoxLayout(tlacidla, BoxLayout.X_AXIS));
        tlacidla.add(this.tlacidloSetup);
        tlacidla.add(Box.createHorizontalStrut(5));
        tlacidla.add(this.tlacidloGo);
        tlacidla.add(Box.createHorizontalStrut(5));
        tlacidla.add(this.tlacidloKrok);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(260, 0));

        this.pridajDoPanela(panel, this.popisHustota);
        this.pridajDoPanela(panel, this.posuvnikHustota);
        panel.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(panel, tlacidla);
        panel.add(Box.createVerticalStrut(5));
        this.pridajDoPanela(panel, this.tlacidloExperiment);
        panel.add(Box.createVerticalStrut(15));
        this.pridajDoPanela(panel, new JLabel("Rýchlosť (pomaly – rýchlo):"));
        this.pridajDoPanela(panel, this.posuvnikRychlost);
        panel.add(Box.createVerticalStrut(20));
        this.pridajDoPanela(panel, this.monitorVyhorene);
        this.pridajDoPanela(panel, this.monitorKroky);
        panel.add(Box.createVerticalGlue());

        this.stavovyRiadok.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        this.setLayout(new BorderLayout());
        this.add(panel, BorderLayout.WEST);
        this.add(this.zobrazenie, BorderLayout.CENTER);
        this.add(this.stavovyRiadok, BorderLayout.SOUTH);
    }

    private void pridajDoPanela(JPanel panel, javax.swing.JComponent prvok) {
        prvok.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (prvok instanceof JSlider || prvok instanceof JPanel) {
            prvok.setMaximumSize(new Dimension(Integer.MAX_VALUE, prvok.getPreferredSize().height));
        }
        panel.add(prvok);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(HlavneOkno::new);
    }
}
