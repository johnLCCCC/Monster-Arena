package model;

import java.awt.*;
import java.util.Random;

public class AirGuardian extends Guardian{
    private static final int specialCost = 15;
    private static final int specialCooldown = 3;

    public AirGuardian() {
        super("Air Guardian", 100, 55, 13);
    }

     // Normal attack has a small 15% chance to be a critical hit
    @Override
    public String attack(Guardian target) {
        Random random = new Random();
        int Bonusdamage = random.nextInt(5);
        int totalDamage = getAttackPower() + Bonusdamage;

        int critChance = random.nextInt(100); // Picks a number from 0 to 99
        if(critChance < 15) {
            totalDamage = totalDamage * 2;
            target.takeDamage(totalDamage);
            return getName() + " lands a CRITICAL hit for " + totalDamage + " damage!";
        }

        target.takeDamage(totalDamage);

        return "\n" + getName() + " attacks for " + totalDamage + " damage! ";
    }

    // Air Slash: 60% chance to deal triple damage
    @Override
    public String useSpecialAttack(Guardian target) {
        if(canUseSpecial(specialCost) == false) {
            return "Not enough mana or Air Slash is on cooldown!";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        Random random = new Random();
        int critChance = random.nextInt(100); // Picks a number from 0 to 99
        int damage;

        if(critChance < 60) {
            damage = getAttackPower() * 3;
            target.takeDamage(damage);
            return "\n" + getName() + " casts Air Slash! CRITICAL! " + damage + " damage dealt.";
        } else {
            damage = getAttackPower() + 5;
            target.takeDamage(damage);
            return "\n" + getName() + " casts Air Slash! " + damage + " damage dealt.";
        }
    }

    @Override
    public Color getColor() {
        return new Color(210, 190, 60);
    }

    @Override
    public String getSpriteName() {
        return "air";
    }
}