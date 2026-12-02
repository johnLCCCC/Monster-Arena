package ui;

import java.awt.*;
import java.util.function.*;
import javax.swing.*;
import model.AirGuardian;
import model.EarthGuardian;
import model.FireGuardian;
import model.Guardian;
import model.WaterGuardian;

//** Guardian selection screen: one button per guardian. */
public class SelectPanel extends JPanel {

    private MainFrame frame;
    private JPanel cardsRow = new JPanel(new GridLayout(1, 4, 15, 15));

    public SelectPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(25, 25, 45));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ----- Title (top) -----
        JLabel title = new JLabel("Choose Your Guardian", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        // ----- Four guardian buttons (center) -----
        // "FireGuardian::new" means "a recipe to make a NEW FireGuardian",
        // so every battle starts with a fresh, full-health guardian.
        addOption(new FireGuardian(), "Fireball: double damage", FireGuardian::new);
        addOption(new WaterGuardian(), "Tidal Guard: damage + heal", WaterGuardian::new);
        addOption(new EarthGuardian(), "Regrow: heals 35 HP", EarthGuardian::new);
        addOption(new AirGuardian(), "Thunder Strike: crit chance", AirGuardian::new);
        cardsRow.setOpaque(false);
        add(cardsRow, BorderLayout.CENTER);

        // ----- Back button (bottom) -----
        JButton backBtn = new JButton("Back");
        backBtn.setPreferredSize(new Dimension(150, 45));
        backBtn.addActionListener(e -> frame.showScreen(MainFrame.MENU));
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(backBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    // "preview" is only used to read the stats for display.
    // "maker" creates the real guardian when the button is clicked.
    private void addOption(Guardian preview, String special, Supplier<Guardian> maker) {
        String text = "<html><div style='text-align:center'>"
                + "<b style='font-size:16px'>" + preview.getName() + "</b><br><br>"
                + "HP: " + preview.getMaxHealth() + "<br>"
                + "Mana: " + preview.getMaxMana() + "<br>"
                + "Attack: " + preview.getAttackPower() + "<br><br>"
                + "<i>" + special + "</i>"
                + "</div></html>";

        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.addActionListener(e -> frame.startBattle(maker));
        cardsRow.add(button);
    }
}