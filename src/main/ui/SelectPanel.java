package ui;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import model.AirGuardian;
import model.EarthGuardian;
import model.FireGuardian;
import model.Guardian;
import model.WaterGuardian;

/** Guardian selection screen: one button per guardian. */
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
        addOption(new FireGuardian(), "Fireball: double damage", "Fire", new Color(230, 90, 40));
        addOption(new WaterGuardian(), "Tidal Guard: damage + heal", "Water", new Color(50, 120, 220));
        addOption(new EarthGuardian(), "Regrow: heals 35 HP", "Earth", new Color(70, 150, 70));
        addOption(new AirGuardian(), "Air Slash: crit chance", "Air", new Color(210, 190, 60));
        cardsRow.setOpaque(false);
        add(cardsRow, BorderLayout.CENTER);

        // ----- Back button (bottom) -----
        JButton backBtn = new JButton("Back");
        backBtn.setPreferredSize(new Dimension(150, 45));
        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showScreen(MainFrame.MENU);
            }
        });
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(backBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    // "preview" is only used to read the stats for display.
    // "guardianType" is a String: "Fire", "Water", "Earth", or "Air"
    // "color" is the guardian's theme color for the button background
    private void addOption(Guardian preview, String special, final String guardianType, Color color) {
        String text = "<html><div style='text-align:center'>"
                + "<b style='font-size:16px'>" + preview.getName() + "</b><br><br>"
                + "HP: " + preview.getMaxHealth() + "<br>"
                + "Mana: " + preview.getMaxMana() + "<br>"
                + "Attack: " + preview.getAttackPower() + "<br><br>"
                + "<i>" + special + "</i>"
                + "</div></html>";

        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.startBattle(guardianType);
            }
        });
        cardsRow.add(button);
    }
}