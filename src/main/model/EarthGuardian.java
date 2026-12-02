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

    // Regrow: heals the user, does no damage
    @Override
    public String useSpecialAttack(Guardian target) {
        if(canUseSpecial(specialCost) == false) {
            return "Not enough mana or Regrow is on cooldown!";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        heal(35);

        return "\n" + getName() + " uses Regrow and restores 35 health!";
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


