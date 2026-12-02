package game;

import model.Guardian;

/**
 * Controls the battle: whose action happens, the enemy's AI, and win/lose.
 * It has NO Swing code. The GUI will only call these methods and show the text.
 */
public class BattleManager {

    private Guardian player;
    private Guardian enemy;

    // Simple helper class to return both message and whether turn was used
    public static class BattleResult {
        public String message;
        public boolean turnUsed;

        public BattleResult(String message, boolean turnUsed) {
            this.message = message;
            this.turnUsed = turnUsed;
        }
    }

    public BattleManager(Guardian player, Guardian enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    // ===================== PLAYER ACTIONS =====================
    // Each method returns a BattleResult with message and whether turn was used.

    public BattleResult playerAttack() {
        player.stopDefending();
        String result = player.attack(enemy);
        // Check for thorns retaliation
        int thorns = enemy.triggerThorns();
        if (thorns > 0) {
            player.takeDamage(thorns);
            result += " " + enemy.getName() + "'s Thorns deals " + thorns + " damage to " + player.getName() + "!";
        }
        player.reduceCooldown();
        player.restoreMana(5);
        return new BattleResult(result, true);
    }

    public BattleResult playerSpecial() {
        player.stopDefending();
        int cooldownBefore = player.getCooldown();
        String result = player.useSpecialAttack(enemy);

        // If the skill worked, the cooldown went from 0 to a higher number.
        boolean usedTurn = (cooldownBefore == 0 && player.getCooldown() > 0);

        // If it worked, the cooldown was just set, so we don't reduce it now.
        // If it failed, the turn is not used, so nothing happens either.
        return new BattleResult(result, usedTurn);
    }

    public BattleResult playerDefend() {
        player.defend();
        player.reduceCooldown();
        player.restoreMana(5);
        return new BattleResult(player.getName() + " braces for the next attack!", true);
    }

    public BattleResult playerUsePotion() {
        player.stopDefending();
        if (!player.usePotion()) {
            return new BattleResult("No potions left!", false);
        }
        player.reduceCooldown();
        player.restoreMana(5);
        return new BattleResult(player.getName() + " drinks a potion and restores " + Guardian.POTION_HEAL + " health!", true);
    }

    // ===================== ENEMY AI =====================

    public BattleResult enemyTurn() {
        if (isBattleOver()) {
            return new BattleResult("", false);
        }

        enemy.stopDefending();

        int roll = (int) (Math.random() * 100);   // number from 0 to 99
        boolean lowHealth = enemy.getHealth() < enemy.getMaxHealth() * 0.3;
        String result;
        boolean usedSpecial = false;

        if (lowHealth && enemy.getPotions() > 0 && roll >= 0 && roll <= 39) {
            // 1) Low health: often drink a potion (40% chance: 0-39)
            enemy.usePotion();
            result = enemy.getName() + " drinks a potion!";

        } else if (roll >= 40 && roll <= 54) {
            // 2) Sometimes defend (15% chance: 40-54)
            enemy.defend();
            result = enemy.getName() + " braces for the next attack!";

        } else if (roll >= 70 && roll <= 99 && enemy.getCooldown() == 0) {
            // 3) Sometimes try the special skill (30% chance: 70-99)
            result = enemy.useSpecialAttack(player);
            if (enemy.getCooldown() > 0) {
                usedSpecial = true;               // it worked
            } else {
                result = enemy.attack(player);    // not enough mana, attack instead
            }

        } else {
            // 4) Otherwise, normal attack (remaining cases)
            result = enemy.attack(player);
        }

        // Check for thorns retaliation after enemy attacks
        int thorns = player.triggerThorns();
        if (thorns > 0) {
            enemy.takeDamage(thorns);
            result += "\n" + " " + player.getName() + "'s Thorns deals " + thorns + " damage to " + enemy.getName() + "!";
        }

        if (!usedSpecial) {
            enemy.reduceCooldown();
        }

        enemy.restoreMana(5);
        return new BattleResult(result, true);
    }

    // ===================== BATTLE STATE =====================

    public boolean isBattleOver() {
        return !player.isAlive() || !enemy.isAlive();
    }

    public boolean playerWon() {
        return isBattleOver() && player.isAlive();
    }

    public Guardian getPlayer() { return player; }
    public Guardian getEnemy()  { return enemy; }
}