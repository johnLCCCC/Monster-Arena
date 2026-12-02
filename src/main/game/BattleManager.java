package game;

import model.Guardian;

/**
 * Controls the battle: whose action happens, the enemy's AI, and win/lose.
 * It has NO Swing code. The GUI will only call these methods and show the text.
 */
public class BattleManager {

    private Guardian player;
    private Guardian enemy;

    // Did the last player action actually use up the player's turn?
    // (A failed special skill, or a potion with none left, should NOT.)
    private boolean turnUsed;

    public BattleManager(Guardian player, Guardian enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    // ===================== PLAYER ACTIONS =====================
    // Each method returns a text message for the battle log.

    
    public String playerAttack() {
        player.stopDefending();
        String result = player.attack(enemy);
        turnUsed = true;
        player.reduceCooldown();
        player.restoreMana(5);
        return result;
    }

    public String playerSpecial() {
        player.stopDefending();
        int cooldownBefore = player.getCooldown();
        String result = player.useSpecialAttack(enemy);

        // If the skill worked, the cooldown went from 0 to a higher number.
        turnUsed = (cooldownBefore == 0 && player.getCooldown() > 0);

        // If it worked, the cooldown was just set, so we don't reduce it now.
        // If it failed, the turn is not used, so nothing happens either.
        return result;
    }

    public String playerDefend() {
        player.defend();
        turnUsed = true;
        player.reduceCooldown();
        player.restoreMana(5);
        return player.getName() + " braces for the next attack!";
    }

    public String playerUsePotion() {
        player.stopDefending();
        if (!player.usePotion()) {
            turnUsed = false;
            return "No potions left!";
        }
        turnUsed = true;
        player.reduceCooldown();
        player.restoreMana(5);
        return player.getName() + " drinks a potion and restores " + Guardian.POTION_HEAL + " health!";
    }

    // ===================== ENEMY AI =====================

    public String enemyTurn() {
        if (isBattleOver()) {
            return "";
        }

        enemy.stopDefending();

        int roll = (int) (Math.random() * 100);   // number from 0 to 99
        boolean lowHealth = enemy.getHealth() < enemy.getMaxHealth() * 0.3;
        String result;
        boolean usedSpecial = false;

        if (lowHealth && enemy.getPotions() > 0 && roll < 40) {
            // 1) Low health: often drink a potion
            enemy.usePotion();
            result = enemy.getName() + " drinks a potion!";

        } else if (roll < 15) {
            // 2) Sometimes defend
            enemy.defend();
            result = enemy.getName() + " braces for the next attack!";

        } else if (roll < 45 && enemy.getCooldown() == 0) {
            // 3) Sometimes try the special skill
            result = enemy.useSpecialAttack(player);
            if (enemy.getCooldown() > 0) {
                usedSpecial = true;               // it worked
            } else {
                result = enemy.attack(player);    // not enough mana, attack instead
            }

        } else {
            // 4) Otherwise, normal attack
            result = enemy.attack(player);
        }

        if (!usedSpecial) {
            enemy.reduceCooldown();
        }

        enemy.restoreMana(5);
        return result;
    }

    // ===================== BATTLE STATE =====================

    public boolean isBattleOver() {
        return !player.isAlive() || !enemy.isAlive();
    }

    public boolean playerWon() {
        return isBattleOver() && player.isAlive();
    }

    public boolean wasTurnUsed() {
        return turnUsed;
    }

    public Guardian getPlayer() { return player; }
    public Guardian getEnemy()  { return enemy; }
}