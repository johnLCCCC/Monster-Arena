package model;

import java.awt.*;
import java.util.Random;

public class FireGuardian extends Guardian{
    private static final int specialCost = 30;
    private static final int specialCooldown = 3;

    public FireGuardian() {
        super("Fire Guardian", 100, 50, 18);
    }

    @Override 
    public String attack(Guardian target) {
        Random random = new Random();
        int Bonusdamage = random.nextInt(5);
        int totalDamage = getAttackPower() + Bonusdamage;

        target.takeDamage(totalDamage);

        return "\n" + getName() + " attacks for " + totalDamage + " damage! ";
    }

    @Override
    public String useSpecialAttack(Guardian target) {
        if(canUseSpecial(specialCost) == false) {
            return "Not enough mana or skill is in cooldown";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        int damage = getAttackPower() * 2;
        target.takeDamage(damage);

        return "\n" + getName() + " casts Fireball for " + damage + " damage!";
    }

    @Override
    public Color getColor() {
        return new Color(230, 90, 40);
    }

    @Override
    public String getSpriteName() {
        return "fire";
    }
}
