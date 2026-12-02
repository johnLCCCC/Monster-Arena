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

    // Center area - now uses separate ArenaPanel class
    private ArenaPanel arena = new ArenaPanel();

    // Bottom area
    private JButton attackBtn = new JButton("Attack");
    private JButton specialBtn = new JButton("Special");
    private JButton defendBtn = new JButton("Defend");
    private JButton potionBtn = new JButton("Potion");
    private JTextArea log = new JTextArea();

    // Image loading (async with SwingWorker)
    private boolean imagesLoaded = false;

    // HP bar animation
    private int playerHpAnimated = -1;
    private int enemyHpAnimated = -1;
    private int playerManaAnimated = -1;
    private int enemyManaAnimated = -1;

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
        log("[System] " + player.getName() + " vs " + enemy.getName() + " - FIGHT!\n");

        // Initialize animated values
        playerHpAnimated = player.getHealth();
        enemyHpAnimated = enemy.getHealth();
        playerManaAnimated = player.getMana();
        enemyManaAnimated = enemy.getMana();

        updateBars();
        refreshButtons();

        // Pass guardians to arena for rendering
        arena.setGuardians(player, enemy);

        // Load images asynchronously if not already loaded
        if (!imagesLoaded) {
            loadImagesAsync();
        }
    }

    // Load all images in background thread using ImageLoader utility
    private void loadImagesAsync() {
        String[] imagePaths = {
            "src/main/images/fire.png",
            "src/main/images/water.png",
            "src/main/images/earth.png",
            "src/main/images/air.png",
            "src/main/images/arena.png"
        };

        ImageLoader.loadAsync(imagePaths, images -> {
            // Called on EDT when all loading is complete
            // Pass images to ArenaPanel in order: fire, water, earth, air, arena
            arena.setImages(images[0], images[1], images[2], images[3], images[4]);
            imagesLoaded = true;
        });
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
        log("[You] " + result);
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
                log("[Enemy] " + result.message);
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
        // Force bars to actual values BEFORE showing modal dialog
        // (Modal dialog blocks EDT, which would prevent pending animations from running)
        forceBarsToActualValues();

        String message = battle.playerWon() ? "VICTORY!" : "DEFEAT...";
        log("[System] " + message);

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
        // If battle is over, set bars directly without animation (avoids race with modal dialog)
        if (battle != null && battle.isBattleOver()) {
            BarAnimator.setBarDirect(playerHp, player.getHealth(), player.getMaxHealth(), "HP");
            BarAnimator.setBarDirect(playerMana, player.getMana(), player.getMaxMana(), "Mana");
            BarAnimator.setBarDirect(enemyHp, enemy.getHealth(), enemy.getMaxHealth(), "HP");
            BarAnimator.setBarDirect(enemyMana, enemy.getMana(), enemy.getMaxMana(), "Mana");
            playerHpAnimated = player.getHealth();
            playerManaAnimated = player.getMana();
            enemyHpAnimated = enemy.getHealth();
            enemyManaAnimated = enemy.getMana();
        } else {
            // Animate HP and Mana bars smoothly using BarAnimator utility
            BarAnimator.animateBar(playerHp, playerHpAnimated, player.getHealth(), player.getMaxHealth(), "HP",
                       newValue -> playerHpAnimated = newValue);
            BarAnimator.animateBar(playerMana, playerManaAnimated, player.getMana(), player.getMaxMana(), "Mana",
                       newValue -> playerManaAnimated = newValue);
            BarAnimator.animateBar(enemyHp, enemyHpAnimated, enemy.getHealth(), enemy.getMaxHealth(), "HP",
                       newValue -> enemyHpAnimated = newValue);
            BarAnimator.animateBar(enemyMana, enemyManaAnimated, enemy.getMana(), enemy.getMaxMana(), "Mana",
                       newValue -> enemyManaAnimated = newValue);
        }

        playerName.setText("YOU: " + player.getName());
        enemyName.setText("ENEMY: " + enemy.getName());
        playerStats.setText("Potions: " + player.getPotions()
                + "   Skill cooldown: " + player.getCooldown());
        enemyStats.setText("Potions: " + enemy.getPotions()
                + "   Skill cooldown: " + enemy.getCooldown());
        arena.repaint();
    }

    // Forces all bars to their actual current values immediately
    // Called before showing modal dialog (which blocks EDT and would prevent animations)
    private void forceBarsToActualValues() {
        BarAnimator.forceBarToValue(playerHp, player.getHealth(), player.getMaxHealth(), "HP");
        BarAnimator.forceBarToValue(playerMana, player.getMana(), player.getMaxMana(), "Mana");
        BarAnimator.forceBarToValue(enemyHp, enemy.getHealth(), enemy.getMaxHealth(), "HP");
        BarAnimator.forceBarToValue(enemyMana, enemy.getMana(), enemy.getMaxMana(), "Mana");

        // Also sync animated tracking variables so future updates work correctly
        playerHpAnimated = player.getHealth();
        playerManaAnimated = player.getMana();
        enemyHpAnimated = enemy.getHealth();
        enemyManaAnimated = enemy.getMana();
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
}