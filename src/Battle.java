import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Turn-based combat between the player and one enemy.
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
            int gold = goldDropFor(enemy);
            player.addGold(gold);
            System.out.println("Victory! " + enemy.getName() + " is defeated. (+" + gold + " gold)");
            return true;
        } else {
            System.out.println("You have been defeated by " + enemy.getName() + "...");
            return false;
        }
    }

    private static int goldDropFor(Enemy enemy) {
        String name = enemy.getName();
        if (name.contains("Baron of Mild Inconvenience")) {
            return 20;
        }
        if (name.contains("Armored Brute") || name.contains("Angry Imp")
                || name.contains("Regen Skulk") || name.contains("Cave Spider")) {
            return 8;
        }
        if (name.contains("Bandit")) {
            return 6;
        }
        return 5;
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
        System.out.println("3. Use item");
        String specialLine = "4. " + player.getSpecialName() + " (" + player.specialCostHint() + ")";
        if (!player.canUseSpecial()) {
            specialLine += " [can't afford]";
        }
        System.out.println(specialLine);

        if (player.getArchetype() == Player.Archetype.ROGUE && player.hasOffHandWeapon()) {
            String twinLine = "5. Twin Strike (costs " + Player.ROGUE_TWIN_STRIKE_COST + " Stamina)";
            if (!player.canUseTwinStrike()) {
                twinLine += " [can't afford]";
            }
            System.out.println(twinLine);
        }

        System.out.print("Your move: ");

        if (!input.hasNextLine()) {
            System.out.println("(No more input - forfeiting.)");
            player.setHp(0);
            return true;
        }
        String choice = input.nextLine().trim();

        if (choice.equals("1")) {
            int variance = rng.nextInt(5) - 2;
            int raw = Math.max(1, player.getStrikePower() + variance);
            int dealt = enemy.takeDamage(raw);
            if (player.mainWeaponUsesDefense()) {
                System.out.println("You bash with your buckler for " + dealt + " damage!");
            } else {
                System.out.println("You strike for " + dealt + " damage!");
            }
            player.applyOffHandPoison(enemy);
            return true;
        } else if (choice.equals("2")) {
            player.setDefending(true);
            int divisor = 2 + player.getDefendDivisorBonus();
            if (divisor > 2) {
                System.out.println("You raise your guard. Incoming damage will be divided by " + divisor + ".");
            } else {
                System.out.println("You raise your guard. Incoming damage will be halved.");
            }
            return true;
        } else if (choice.equals("3")) {
            return useItemTurn();
        } else if (choice.equals("4")) {
            int dealt = player.useSpecial(enemy);
            if (dealt < 0) {
                return false;
            }
            System.out.println("It deals " + dealt + " damage!");
            return true;
        } else if (choice.equals("5") && player.getArchetype() == Player.Archetype.ROGUE) {
            int dealt = player.useTwinStrike(enemy);
            return dealt >= 0;
        } else {
            System.out.println("Invalid choice.");
            return false;
        }
    }

    private boolean useItemTurn() {
        ArrayList<String> carried = player.getConsumables();
        if (carried.isEmpty()) {
            System.out.println("You have no consumables!");
            return false;
        }

        System.out.println("Use which item?");
        for (int i = 0; i < carried.size(); i++) {
            Item item = Item.find(carried.get(i));
            String desc = item != null ? item.describeBonuses(player.getArchetype()) : "";
            System.out.println((i + 1) + ". " + carried.get(i) + (desc.isEmpty() ? "" : " — " + desc));
        }
        System.out.println((carried.size() + 1) + ". Cancel");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return false;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == carried.size() + 1) {
                return false;
            }
            if (n >= 1 && n <= carried.size()) {
                Item item = Item.find(carried.get(n - 1));
                if (item == null) {
                    System.out.println("Unknown item.");
                    return false;
                }
                return player.useConsumable(item, enemy);
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        System.out.println("Invalid choice.");
        return false;
    }

    private void enemyTurn() {
        enemy.tickPoison();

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
        boolean wasDefending = player.isDefending();
        int dealt = player.takeDamage(raw);
        System.out.println(enemy.getName() + " hits you for " + dealt + " damage!");

        if (wasDefending && player.getParryReflectPercent() > 0) {
            int reflect = Math.max(1, dealt * player.getParryReflectPercent() / 100);
            int reflected = enemy.takeDamage(reflect);
            System.out.println("Your parrying dagger ripostes for " + reflected + " damage!");
        }
    }
}
