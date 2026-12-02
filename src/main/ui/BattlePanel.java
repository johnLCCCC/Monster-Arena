package ui;

import game.BattleManager;
import java.awt.*;
import java.util.function.Supplier;
import javax.swing.*;
import model.AirGuardian;
import model.EarthGuardian;
import model.FireGuardian;
import model.Guardian;
import model.WaterGuardian;

/**
 * The battle screen.
 *
 * Layout:  TOP    = names, health bars, mana bars
 *          CENTER = the arena (placeholder shapes for now)
 *          BOTTOM = action buttons (left) + battle log (right)
 *
 * This class only DISPLAYS things and passes button clicks to BattleManager.
 * All the battle rules stay in BattleManager and the Guardian classes.
 */
public class BattlePanel extends JPanel {

    private MainFrame frame;
    private BattleManager battle;
    private Supplier<Guardian> playerMaker;   // recipe to create a fresh player guardian
    private Guardian player;
    private Guardian enemy;

    // Top area
    private JLabel playerName = new JLabel();
    private JLabel enemyName = new JLabel();
    private JLabel playerStats = new JLabel();
    private JLabel enemyStats = new JLabel();
    private JProgressBar playerHp = makeBar(new Color(60, 180, 75));
    private JProgressBar playerMana = makeBar(new Color(70, 130, 230));
    private JProgressBar enemyHp = makeBar(new Color(60, 180, 75));
    private JProgressBar enemyMana = makeBar(new Color(70, 130, 230));

    // Center area
    private ArenaPanel arena = new ArenaPanel();

    // Bottom area
    private JButton attackBtn = new JButton("Attack");
    private JButton specialBtn = new JButton("Special");
    private JButton defendBtn = new JButton("Defend");
    private JButton potionBtn = new JButton("Potion");
    private JTextArea log = new JTextArea();

    // =====================================================================
    //  BUILD THE SCREEN (runs once)
    // =====================================================================
    public BattlePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(25, 25, 45));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- TOP: player info (left) and enemy info (right) -----
        JPanel top = new JPanel(new GridLayout(1, 2, 20, 0));
        top.setOpaque(false);
        top.add(makeInfoPanel(playerName, playerHp, playerMana, playerStats));
        top.add(makeInfoPanel(enemyName, enemyHp, enemyMana, enemyStats));
        add(top, BorderLayout.NORTH);

        // ----- CENTER: arena -----
        add(arena, BorderLayout.CENTER);

        // ----- BOTTOM: buttons (left) + log (right) -----
        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        for (JButton b : new JButton[] { attackBtn, specialBtn, defendBtn, potionBtn }) {
            b.setFont(new Font("SansSerif", Font.BOLD, 18));
            b.setFocusPainted(false);
            buttons.add(b);
        }

        log.setEditable(false);          // the player can't type in the log
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane logScroll = new JScrollPane(log);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 15, 0));
        bottom.setOpaque(false);
        bottom.setPreferredSize(new Dimension(0, 170));
        bottom.add(buttons);
        bottom.add(logScroll);
        add(bottom, BorderLayout.SOUTH);

        // ----- BUTTON ACTIONS -----
        // Each button asks BattleManager to do the action, then we show the result.
        attackBtn.addActionListener(e -> playerAction(battle.playerAttack()));
        specialBtn.addActionListener(e -> playerAction(battle.playerSpecial()));
        defendBtn.addActionListener(e -> playerAction(battle.playerDefend()));
        potionBtn.addActionListener(e -> playerAction(battle.playerUsePotion()));
    }

    // =====================================================================
    //  START A BATTLE (runs every time the player picks a guardian)
    // =====================================================================
    public void startBattle(Supplier<Guardian> maker) {
        playerMaker = maker;
        player = maker.get();            // fresh guardian = full health
        enemy = makeEnemy();
        battle = new BattleManager(player, enemy);

        log.setText("");
        log(player.getName() + " vs " + enemy.getName() + " - FIGHT!");
        updateBars();
        refreshButtons();
    }

    // Picks a random enemy that is a different type from the player
    private Guardian makeEnemy() {
        Guardian e;
        do {
            int pick = (int) (Math.random() * 4);
            if (pick == 0) {
                e = new FireGuardian();
            } else if (pick == 1) {
                e = new WaterGuardian();
            } else if (pick == 2) {
                e = new EarthGuardian();
            } else {
                e = new AirGuardian();
            }
        } while (e.getClass() == player.getClass());
        return e;
    }

    // =====================================================================
    //  TURN FLOW
    // =====================================================================

    // Called after the player clicks any action button
    private void playerAction(String result) {
        log(result);
        updateBars();

        // Action was refused (no mana, no potions): player may try again
        if (!battle.wasTurnUsed()) {
            return;
        }
        if (battle.isBattleOver()) {
            endBattle();
            return;
        }
        startEnemyTurn();
    }

    // Enemy acts after a short pause so the player can read what happened
    private void startEnemyTurn() {
        setButtonsEnabled(false);                  // no clicking during enemy turn
        Timer timer = new Timer(1200, e -> {
            log(battle.enemyTurn());
            updateBars();
            if (battle.isBattleOver()) {
                endBattle();
            } else {
                refreshButtons();                  // player's turn again
            }
        });
        timer.setRepeats(false);                   // run only once
        timer.start();
    }

    private void endBattle() {
        setButtonsEnabled(false);
        String message = battle.playerWon() ? "VICTORY!" : "DEFEAT...";
        log(message);

        Object[] options = { "Play Again", "Main Menu" };
        int choice = JOptionPane.showOptionDialog(this, message, "Battle Over",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            startBattle(playerMaker);              // new battle, same guardian type
        } else {
            frame.showScreen(MainFrame.MENU);
        }
    }

    // =====================================================================
    //  UPDATING WHAT THE PLAYER SEES
    // =====================================================================

    // One method that refreshes all bars and labels. Call it after every action.
    private void updateBars() {
        setBar(playerHp, player.getHealth(), player.getMaxHealth(), "HP");
        setBar(playerMana, player.getMana(), player.getMaxMana(), "Mana");
        setBar(enemyHp, enemy.getHealth(), enemy.getMaxHealth(), "HP");
        setBar(enemyMana, enemy.getMana(), enemy.getMaxMana(), "Mana");

        playerName.setText("YOU: " + player.getName());
        enemyName.setText("ENEMY: " + enemy.getName());
        playerStats.setText("Potions: " + player.getPotions()
                + "   Skill cooldown: " + player.getCooldown());
        enemyStats.setText("Potions: " + enemy.getPotions()
                + "   Skill cooldown: " + enemy.getCooldown());
        arena.repaint();
    }

    // Enables the buttons for the player's turn and shows cooldown / potion count
    private void refreshButtons() {
        setButtonsEnabled(true);

        if (player.getCooldown() > 0) {
            specialBtn.setText("Special (" + player.getCooldown() + ")");
            specialBtn.setEnabled(false);
        } else {
            specialBtn.setText("Special");
        }

        potionBtn.setText("Potion (" + player.getPotions() + ")");
        potionBtn.setEnabled(player.getPotions() > 0);
    }

    private void setButtonsEnabled(boolean enabled) {
        attackBtn.setEnabled(enabled);
        specialBtn.setEnabled(enabled);
        defendBtn.setEnabled(enabled);
        potionBtn.setEnabled(enabled);
    }

    private void log(String text) {
        log.append(text + "\n");
        log.setCaretPosition(log.getDocument().getLength());   // scroll to bottom
    }

    // =====================================================================
    //  SMALL HELPERS
    // =====================================================================

    private JProgressBar makeBar(Color color) {
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);      // show text on the bar
        bar.setForeground(color);
        bar.setFont(new Font("SansSerif", Font.BOLD, 13));
        return bar;
    }

    private void setBar(JProgressBar bar, int value, int max, String label) {
        bar.setMaximum(max);
        bar.setValue(value);
        bar.setString(label + " " + value + "/" + max);
    }

    private JPanel makeInfoPanel(JLabel name, JProgressBar hp, JProgressBar mana, JLabel stats) {
        name.setFont(new Font("SansSerif", Font.BOLD, 20));
        name.setForeground(Color.WHITE);
        stats.setForeground(new Color(200, 200, 220));

        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 4));
        panel.setOpaque(false);
        panel.add(name);
        panel.add(hp);
        panel.add(mana);
        panel.add(stats);
        return panel;
    }

    // =====================================================================
    //  ARENA (center area). Draws simple shapes until you add sprites.
    // =====================================================================
    private class ArenaPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Image bg = loadSprite("arena");

            if (bg != null) {
                g2.drawImage(bg, 0, 0, w, h, null);
            } else {
                // No image found: use the gradient and ground instead
                g2.setPaint(new GradientPaint(0, 0, new Color(70, 50, 110), 0, h, new Color(30, 25, 60)));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(90, 75, 60));
                g2.fillRect(0, h - 50, w, 50);
            }

            if (player == null || enemy == null) {
                return;
            }
            drawGuardian(g2, player, w / 5, h - 50);
            drawGuardian(g2, enemy, w * 3 / 5, h - 50);
        }

        private java.util.Map<String, Image> sprites = new java.util.HashMap<>();

        // Loads an image once, then reuses it. Returns null if the file is missing.
        private Image loadSprite(String name) {
            if (!sprites.containsKey(name)) {
                java.net.URL url = getClass().getResource("/images/" + name + ".png");
                sprites.put(name, url == null ? null : new ImageIcon(url).getImage());
            }
            return sprites.get(name);
        }

        // Placeholder "sprite": a colored rounded box standing on the ground.
        // Later, replace this with g2.drawImage(...) using your pixel art.
        private void drawGuardian(Graphics2D g2, Guardian guardian, int x, int groundY) {
            int size = 120;
            int y = groundY - size;

            Image sprite = loadSprite(guardian.getSpriteName());

            if (sprite != null) {
                // Dead guardians turn faded
                Composite old = g2.getComposite();
                if (!guardian.isAlive()) {
                    g2.setComposite(AlphaComposite.SrcOver.derive(0.4f));
                }
                g2.drawImage(sprite, x, y, size, size, null);
                g2.setComposite(old);
            } else {
                // No image found: draw the colored box instead
                g2.setColor(guardian.isAlive() ? guardian.getColor() : Color.GRAY);
                g2.fillRoundRect(x, y, size, size, 30, 30);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(x, y, size, size, 30, 30);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.drawString(guardian.getName(), x + 8, y + size / 2);
            }

            // Defending marker
            if (guardian.isDefending()) {
                g2.setColor(new Color(255, 255, 255, 200));
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.drawString("[DEFENDING]", x + 8, y - 8);
            }
        }
    }
}