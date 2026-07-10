import java.util.Random;
import java.util.Scanner;

/**
 * Turn-based combat between the player and one enemy.
 *
 * Java quirk: Random gives us dice-like variance. Math.max keeps damage from
 * going negative after defense — a common "gotcha" when mixing ints.
 */
public class Battle {
    private final Player player;
    private final Enemy enemy;
    private final Scanner input;
    private final Random rng;

    public Battle(Player player, Enemy enemy, Scanner input) {
        this.player = player;
        this.enemy = enemy;
        this.input = input;
        this.rng = new Random();
    }

    /**
     * Run the fight to completion.
     * @return true if the player won, false if they were defeated
     */
    public boolean run() {
        player.refillForBattle();
        System.out.println();
        System.out.println("*** BATTLE: " + player.getName() + " vs " + enemy.getName() + " ***");
        System.out.println(enemy.getMatchupHint());

        while (player.isAlive() && enemy.isAlive()) {
            printStatus();
            boolean playerActed = playerTurn();
            if (!playerActed) {
                continue;
            }
            if (!player.isAlive() || !enemy.isAlive()) {
                break;
            }
            enemyTurn();
            if (!player.isAlive() || !enemy.isAlive()) {
                break;
            }
            player.regenAfterRound();
        }

        System.out.println();
        if (player.isAlive()) {
            System.out.println("Victory! " + enemy.getName() + " is defeated.");
            return true;
        } else {
            System.out.println("You have been defeated by " + enemy.getName() + "...");
            return false;
        }
    }

    private void printStatus() {
        System.out.println();
        StringBuilder line = new StringBuilder();
        line.append(player.getName()).append(" HP: ").append(player.getHp()).append("/")
                .append(player.getMaxHp());
        String label = player.getResourceLabel();
        if (!label.isEmpty()) {
            line.append("  ").append(label).append(": ").append(player.getResource())
                    .append("/").append(player.getMaxResource());
        }
        line.append("   |   ").append(enemy.getName()).append(" HP: ")
                .append(enemy.getHp()).append("/").append(enemy.getMaxHp());
        System.out.println(line);
    }

    private boolean playerTurn() {
        System.out.println("1. Attack");
        System.out.println("2. Defend");
        System.out.println("3. Use Potion");
        String specialLine = "4. " + player.getSpecialName() + " (" + player.specialCostHint() + ")";
        if (!player.canUseSpecial()) {
            specialLine += " [can't afford]";
        }
        System.out.println(specialLine);
        System.out.print("Your move: ");

        if (!input.hasNextLine()) {
            System.out.println("(No more input - forfeiting.)");
            player.setHp(0);
            return true;
        }
        String choice = input.nextLine().trim();

        if (choice.equals("1")) {
            int variance = rng.nextInt(5) - 2;
            int raw = Math.max(1, player.getAttack() + variance);
            int dealt = enemy.takeDamage(raw);
            System.out.println("You strike for " + dealt + " damage!");
            return true;
        } else if (choice.equals("2")) {
            player.setDefending(true);
            System.out.println("You raise your guard. Incoming damage will be halved.");
            return true;
        } else if (choice.equals("3")) {
            return player.usePotion();
        } else if (choice.equals("4")) {
            int dealt = player.useSpecial(enemy);
            if (dealt < 0) {
                return false;
            }
            System.out.println("It deals " + dealt + " damage!");
            return true;
        } else {
            System.out.println("Invalid choice.");
            return false;
        }
    }

    private void enemyTurn() {
        int regenerated = enemy.tryRegenTick();
        if (regenerated > 0) {
            System.out.println(enemy.getName() + " regenerates " + regenerated + " HP!");
        }

        if (rng.nextInt(5) == 0) {
            enemy.setDefending(true);
            System.out.println(enemy.getName() + " braces for impact!");
            return;
        }

        int variance = rng.nextInt(5) - 2;
        int raw = Math.max(1, enemy.getAttack() + variance);
        int dealt = player.takeDamage(raw);
        System.out.println(enemy.getName() + " hits you for " + dealt + " damage!");
    }
}
