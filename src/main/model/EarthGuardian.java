package model;

import java.awt.*;
import java.util.Random;

public class EarthGuardian extends Guardian{
    private static final int specialCost = 25;
    private static final int specialCooldown = 3;

    public EarthGuardian() {
        super("Earth Guardian", 140, 50, 11);
    }

    @Override
    public String attack(Guardian target) {
        Random random = new Random();
        int Bonusdamage = random.nextInt(5);
        int totalDamage = getAttackPower() + Bonusdamage;

        target.takeDamage(totalDamage);

        return "\n" + getName() + " attacks for " + totalDamage + " damage! ";
    }

    // Regrow: heals, grants Barkskin (50% dmg reduction next hit), and Thorns (attacker takes 8 damage)
    @Override
    public String useSpecialAttack(Guardian target) {
        if(canUseSpecial(specialCost) == false) {
            return "Not enough mana or Regrow is on cooldown!";
        }

        // Don't waste the skill if already at full health
        if (getHealth() >= getMaxHealth()) {
            return "Already at full health!";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        heal(25);
        applyBarkskin(1);      // Next hit takes 50% damage
        applyThorns(8);        // Attacker takes 8 damage on next hit

        return "\n" + getName() + " uses Regrow! Restores 25 health, gains Barkskin and Thorns!";
    }

    @Override
    public Color getColor() {
        return new Color(70, 150, 70);
    }

    @Override
    public String getSpriteName() {
        return "earth";
    }

}