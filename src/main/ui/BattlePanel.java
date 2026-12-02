package ui;

import game.BattleManager;
import game.BattleManager.BattleResult;
import java.awt.*;
import java.awt.event.*;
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

        JButton[] actionButtons = { attackBtn, specialBtn, defendBtn, potionBtn };
        Font buttonFont = new Font("SansSerif", Font.BOLD, 18);

        for (int i = 0; i < actionButtons.length; i++) {
            JButton currentButton = actionButtons[i];
            
            currentButton.setFont(buttonFont);
            currentButton.setFocusPainted(false);
            buttons.add(currentButton);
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
        attackBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BattleResult result = battle.playerAttack();
                playerAction(result.message, result.turnUsed);
            }
        });
        specialBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BattleResult result = battle.playerSpecial();
                playerAction(result.message, result.turnUsed);
            }
        });
        defendBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BattleResult result = battle.playerDefend();
                playerAction(result.message, result.turnUsed);
            }
        });
        potionBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BattleResult result = battle.playerUsePotion();
                playerAction(result.message, result.turnUsed);
            }
        });
    }

    // =====================================================================
    //  START A BATTLE (runs every time the player picks a guardian)
    // =====================================================================
    public void startBattle(String guardianType) {
        // Create fresh guardian based on type
        if (guardianType.equals("Fire")) {
            player = new FireGuardian();
        } else if (guardianType.equals("Water")) {
            player = new WaterGuardian();
        } else if (guardianType.equals("Earth")) {
            player = new EarthGuardian();
        } else if (guardianType.equals("Air")) {
            player = new AirGuardian();
        } else {
            player = new FireGuardian(); // fallback
        }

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
    private void playerAction(String result, boolean turnUsed) {
        log(result);
        updateBars();

        // Action was refused (no mana, no potions): player may try again
        if (!turnUsed) {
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
        Timer timer = new Timer(1200, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                BattleResult result = battle.enemyTurn();
                log(result.message);
                updateBars();
                if (battle.isBattleOver()) {
                    endBattle();
                } else {
                    refreshButtons();                  // player's turn again
                }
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
            // Restart with same guardian type - we need to know what type it was
            // For simplicity, get the class name
            String type = player.getClass().getSimpleName();
            if (type.equals("FireGuardian")) {
                startBattle("Fire");
            } else if (type.equals("WaterGuardian")) {
                startBattle("Water");
            } else if (type.equals("EarthGuardian")) {
                startBattle("Earth");
            } else if (type.equals("AirGuardian")) {
                startBattle("Air");
            }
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

        // Load images once in constructor
        private Image fireImg;
        private Image waterImg;
        private Image earthImg;
        private Image airImg;
        private Image arenaImg;

        public ArenaPanel() {
            // Load images using file paths (works in IDE)
            fireImg = loadImage("src/main/images/fire.png");
            waterImg = loadImage("src/main/images/water.png");
            earthImg = loadImage("src/main/images/earth.png");
            airImg = loadImage("src/main/images/air.png");
            arenaImg = loadImage("src/main/images/arena.png");
        }

        // Helper to load an image from file path
        private Image loadImage(String path) {
            try {
                return new ImageIcon(path).getImage();
            } catch (Exception e) {
                return null; // Image not found
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Draw background
            if (arenaImg != null) {
                g2.drawImage(arenaImg, 0, 0, w, h, null);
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

        // Draw a guardian using its sprite image or fallback colored box
        private void drawGuardian(Graphics2D g2, Guardian guardian, int x, int groundY) {
            int size = 120;
            int y = groundY - size;

            // Get the right sprite image for this guardian
            Image sprite = getSpriteForGuardian(guardian);

            if (sprite != null) {
                // Draw the sprite image
                // Dead guardians turn faded by drawing a semi-transparent gray overlay
                g2.drawImage(sprite, x, y, size, size, null);
                if (!guardian.isAlive()) {
                    g2.setColor(new Color(128, 128, 128, 128)); // semi-transparent gray
                    g2.fillRect(x, y, size, size);
                }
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

        // Returns the right sprite image for a guardian
        private Image getSpriteForGuardian(Guardian guardian) {
            String className = guardian.getClass().getSimpleName();
            if (className.equals("FireGuardian")) {
                return fireImg;
            } else if (className.equals("WaterGuardian")) {
                return waterImg;
            } else if (className.equals("EarthGuardian")) {
                return earthImg;
            } else if (className.equals("AirGuardian")) {
                return airImg;
            }
            return null;
        }
    }
}