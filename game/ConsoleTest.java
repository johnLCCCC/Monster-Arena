package game;

import java.util.Scanner;
import model.AirGuardian;
import model.FireGuardian;
import model.Guardian;

/** Text-only test. Run this to check your battle logic before building the GUI. */
public class ConsoleTest {

    public static void main(String[] args) {
        Guardian player = new FireGuardian();
        Guardian enemy = new AirGuardian();
        BattleManager battle = new BattleManager(player, enemy);
        Scanner input = new Scanner(System.in);

        while (!battle.isBattleOver()) {
            System.out.println("\n" + player.getName() + "  HP " + player.getHealth() + "/"
                    + player.getMaxHealth() + "  Mana " + player.getMana()
                    + "  Potions " + player.getPotions() + "  Cooldown " + player.getCooldown());
            System.out.println(enemy.getName() + "  HP " + enemy.getHealth() + "/"
                    + enemy.getMaxHealth());
            System.out.print("1) Attack  2) Special  3) Defend  4) Potion: ");

            String choice = input.nextLine();
            String result;
            if (choice.equals("1")) {
                result = battle.playerAttack();
            } else if (choice.equals("2")) {
                result = battle.playerSpecial();
            } else if (choice.equals("3")) {
                result = battle.playerDefend();
            } else if (choice.equals("4")) {
                result = battle.playerUsePotion();
            } else {
                System.out.println("Invalid choice.");
                continue;
            }
            System.out.println(result);

            // Only let the enemy act if the player used their turn and the enemy is alive
            if (battle.wasTurnUsed() && !battle.isBattleOver()) {
                System.out.println(battle.enemyTurn());
            }
        }

        System.out.println(battle.playerWon() ? "\nVICTORY!" : "\nDEFEAT...");

        input.close();
    }

}