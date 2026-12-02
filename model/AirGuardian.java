package model;

import java.util.Random;

public class AirGuardian extends Guardian{
    private static final int specialCost = 20;
    private static final int specialCooldown = 2;

    public AirGuardian() {
        super("Air Guardian", 95, 55, 13);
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

        return getName() + " attacks for " + totalDamage + " damage! ";
    }

    // Thunder Strike: 50% chance to deal triple damage
    @Override
    public String useSpecialAttack(Guardian target) {
        if(canUseSpecial(specialCost) == false) {
            return "Not enough mana or Thunder Strike is on cooldown!";
        }

        useMana(specialCost);
        startCooldown(specialCooldown);

        Random random = new Random();
        int critChance = random.nextInt(100); // Picks a number from 0 to 99
        int damage;

        if(critChance < 50) {
            damage = getAttackPower() * 3;
            target.takeDamage(damage);
            return getName() + " casts Thunder Strike! CRITICAL! " + damage + " damage dealt.";
        } else {
            damage = getAttackPower() + 5;
            target.takeDamage(damage);
            return getName() + " casts Thunder Strike! " + damage + " damage dealt.";
        }
    }


}