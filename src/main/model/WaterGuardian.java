package model;

import java.awt.*;
import java.util.Random;

public class WaterGuardian extends Guardian{
    private static final int specialCost = 25;
    private static final int specialCooldown = 3;

    public WaterGuardian() {
        super("Water Guardian", 110, 60, 14);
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
            return "Not enough mana or Tidal Guard is on cooldown!";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        int damage = getAttackPower() + 8;
        target.takeDamage(damage);
        heal(10);

        return "\n" + getName() + " uses Tidal Guard! " + damage + " damage dealt and 10 health restored.";
    }

    @Override
    public Color getColor() {
        return new Color(50, 120, 220);
    }

    @Override
    public String getSpriteName() {
        return "water";
    }
}

