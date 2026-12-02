package ui;

import java.awt.*;
import javax.swing.*;

/**
 * The one and only window. It holds all screens (panels) and shows one at a time
 * by removing the old panel and adding the new one.
 */
public class MainFrame extends JFrame {

    public static final String GAME_TITLE = "Monster Arena";

    // Screen names (used to switch screens)
    public static final String MENU = "MENU";
    public static final String SELECT = "SELECT";
    public static final String BATTLE = "BATTLE";

    private JPanel container = new JPanel();
    private MenuPanel menuPanel;
    private SelectPanel selectPanel;
    private BattlePanel battlePanel;

    public MainFrame() {
        setTitle(GAME_TITLE);
        setSize(900, 600);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);   // center on screen (call AFTER setSize)

        // Create all panels once
        menuPanel = new MenuPanel(this);
        selectPanel = new SelectPanel(this);
        battlePanel = new BattlePanel(this);

        // Start with menu
        container.setLayout(new BorderLayout());
        container.add(menuPanel, BorderLayout.CENTER);
        add(container);
        setVisible(true);
    }

    public void showScreen(String name) {
        container.removeAll();
        if (name.equals(MENU)) {
            container.add(menuPanel, BorderLayout.CENTER);
        } else if (name.equals(SELECT)) {
            container.add(selectPanel, BorderLayout.CENTER);
        } else if (name.equals(BATTLE)) {
            container.add(battlePanel, BorderLayout.CENTER);
        }
        container.revalidate();
        container.repaint();
    }

    // Called by SelectPanel when the player clicks a guardian.
    // guardianType is "Fire", "Water", "Earth", or "Air"
    public void startBattle(String guardianType) {
        battlePanel.startBattle(guardianType);
        showScreen(BATTLE);
    }
}