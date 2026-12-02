package model;
import java.awt.*;

//private infos for other class to use
public abstract class Guardian {

    //private fields -- Encapsulation
    private String name;
    private int health, maxHealth, mana, maxMana, attackPower;
    private int potions = 2;
    private int cooldown = 0;
    private boolean defending = false;
    private int barkskinTurns = 0;      // Barkskin: next hit takes 50% damage
    private int thornsDamage = 0;       // Thorns: attacker takes this much damage
    public static final int POTION_HEAL = 30;

    // Constructor
    public Guardian(String name, int maxHealth, int maxMana, int attackPower){
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth; //starting health should be max
        this.maxMana = maxMana;
        this.mana = maxMana; //Starting mana should be max
        this.attackPower = attackPower;
    }


    //Abstract Methods
    public abstract String attack(Guardian target);
    public abstract String useSpecialAttack(Guardian target);
    public abstract Color getColor();
    public abstract String getSpriteName();

    public void takeDamage(int damage) {
        // Barkskin: reduces damage by 50% for one hit
        if (barkskinTurns > 0) {
            damage = damage / 2;
            barkskinTurns = 0;  // Consumed on hit
        }
        // Defending: reduces damage by 50% (stacks with barkskin = 75% reduction)
        if(defending) {
            damage = damage / 2;
            defending = false;
        }
        health = health - damage;
        if(health < 0) {
            health = 0;
        }
    }

    public void defend() {
        defending = true;
    }

    public void stopDefending() {
    defending = false;
}

    // Barkskin: next hit takes 50% damage (stacks with defend for 75%)
    public void applyBarkskin(int turns) {
        barkskinTurns = turns;
    }

    public int getBarkskinTurns() {
        return barkskinTurns;
    }

    // Thorns: attacker takes damage when hitting this guardian
    public void applyThorns(int damage) {
        thornsDamage = damage;
    }

    public int getThornsDamage() {
        return thornsDamage;
    }

    // Call this after taking damage to trigger thorns retaliation
    // Returns the thorns damage to deal back to attacker (0 if none)
    public int triggerThorns() {
        int dmg = thornsDamage;
        thornsDamage = 0;  // Consumed on trigger
        return dmg;
    }

    public boolean usePotion() {
        if(potions <= 0) {
            return false;
        }

        potions--;
        health = health + POTION_HEAL;

        if(health > maxHealth) {
            health = maxHealth;
        }

        return true;
    }

    public void heal(int amount) {
        health = health + amount;

        if(health > maxHealth) { 
            health = maxHealth;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    public boolean canUseSpecial(int manaCost) {
        if(mana >= manaCost && cooldown == 0) {
            return true;
        }
        else {
            return false;
        }
    }

    public void useMana(int amount) {
        mana = mana - amount;
    }

    public void restoreMana(int amount) {
    mana = mana + amount;

    if(mana > maxMana) {
        mana = maxMana;
    }
}


    public void startCooldown(int turns) {
        cooldown = turns;
    }

    public void reduceCooldown() {
        if(cooldown > 0) {
            cooldown--;
        }
    }

    //Getters
    public String getName() {
        return name;
    }

    public int getHealth(){
        return health;
    }

    public int getMaxHealth(){
        return maxHealth;
    }

    public int getMana() {
        return mana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getAttackPower() {
        return attackPower;
    }

    public int getPotions() {
        return potions;
    }

    public int getCooldown() {
        return cooldown;
    }

    public boolean isDefending() {
        return defending;
    }
}
