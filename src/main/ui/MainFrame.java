package ui;

import java.awt.*;
import javax.swing.*;
import java.util.function.*;
import model.Guardian;

/**
 * The one and only window. It holds all screens (panels) stacked like cards,
 * and shows one card at a time.
 */
public class MainFrame extends JFrame {

    public static final String GAME_TITLE = "Monster Arena";

    // Screen names (used to switch screens)
    public static final String MENU = "MENU";
    public static final String SELECT = "SELECT";
    public static final String BATTLE = "BATTLE";

    private CardLayout cards = new CardLayout();
    private JPanel container = new JPanel(cards);
    private BattlePanel battlePanel;

    public MainFrame() {
        setTitle(GAME_TITLE);
        setSize(900, 600);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);   // center on screen (call AFTER setSize)

        battlePanel = new BattlePanel(this);

        container.add(new MenuPanel(this), MENU);
        container.add(new SelectPanel(this), SELECT);
        container.add(battlePanel, BATTLE);

        add(container);
        showScreen(MENU);
        setVisible(true);
    }

    public void showScreen(String name) {
        cards.show(container, name);
    }

    // Called by SelectPanel when the player clicks a guardian.
    // "playerMaker" is a recipe that creates a fresh guardian.
    public void startBattle(Supplier<Guardian> playerMaker) {
        battlePanel.startBattle(playerMaker);
        showScreen(BATTLE);
    }
}