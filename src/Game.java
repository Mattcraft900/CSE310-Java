import java.util.Scanner;

/**
 * WitchText — entry point and main menu for the text RPG.
 *
 * Java quirk: every standalone program needs a public static void main(String[] args).
 * "static" means the JVM can call it without creating a Game object first.
 */
public class Game {
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        printTitle();
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("=== Main Menu ===");
            System.out.println("1. New Game");
            System.out.println("2. Load Game");
            System.out.println("3. Practice Arena");
            System.out.println("4. Quit");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                running = false;
                break;
            }
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                startNewGame();
            } else if (choice.equals("2")) {
                loadGame();
            } else if (choice.equals("3")) {
                practiceArena();
            } else if (choice.equals("4")) {
                System.out.println("Farewell, adventurer.");
                running = false;
            } else {
                System.out.println("Invalid choice. Enter 1, 2, 3, or 4.");
            }
        }

        input.close();
    }

    private static void printTitle() {
        System.out.println("========================================");
        System.out.println("              WITCH TEXT");
        System.out.println("     (a loose pun on \"rich text\")");
        System.out.println("   Generic fantasy schlock awaits!");
        System.out.println("========================================");
    }

    private static void startNewGame() {
        Player player = Player.create(input);
        player.printSheet();
        Story story = new Story(player, input);
        story.playFromStart();
    }

    private static void loadGame() {
        Player player = SaveManager.load();
        if (player == null) {
            System.out.println("No save found (or save was corrupt). Start a new game instead.");
            return;
        }
        System.out.println("Welcome back, " + player.getName() + "!");
        player.printSheet();
        Story story = new Story(player, input);
        story.loadFlags(SaveManager.getLastLoadedFlags());
        story.playFromSavedScene();
    }

    /**
     * Sandbox fights with a fresh fighter each bout — for matchup / resource testing.
     */
    private static void practiceArena() {
        System.out.println();
        System.out.println("=== Practice Arena ===");
        System.out.println("Fresh stats each fight. No story, no save.");

        boolean inArena = true;
        while (inArena) {
            System.out.println();
            System.out.println("Pick an archetype:");
            System.out.println("1. Knight");
            System.out.println("2. Mage");
            System.out.println("3. Rogue");
            System.out.println("4. Back to main menu");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                return;
            }
            String archChoice = input.nextLine().trim();
            if (archChoice.equals("4")) {
                return;
            }

            Player.Archetype archetype = Player.Archetype.KNIGHT;
            if (archChoice.equals("2")) {
                archetype = Player.Archetype.MAGE;
            } else if (archChoice.equals("3")) {
                archetype = Player.Archetype.ROGUE;
            } else if (!archChoice.equals("1")) {
                System.out.println("Invalid choice.");
                continue;
            }

            System.out.println();
            System.out.println("Pick an enemy:");
            System.out.println("1. Goblin (neutral)");
            System.out.println("2. Armored Brute (favors Knight)");
            System.out.println("3. Angry Imp (favors Mage)");
            System.out.println("4. Regen Skulk (favors Rogue)");
            System.out.println("5. Dark Knight of Mild Inconvenience (boss)");
            System.out.println("6. Back");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                return;
            }
            String enemyChoice = input.nextLine().trim();
            Enemy enemy;
            if (enemyChoice.equals("1")) {
                enemy = Enemy.goblin();
            } else if (enemyChoice.equals("2")) {
                enemy = Enemy.armoredBrute();
            } else if (enemyChoice.equals("3")) {
                enemy = Enemy.angryImp();
            } else if (enemyChoice.equals("4")) {
                enemy = Enemy.regenSkulk();
            } else if (enemyChoice.equals("5")) {
                enemy = Enemy.darkKnight();
            } else if (enemyChoice.equals("6")) {
                continue;
            } else {
                System.out.println("Invalid choice.");
                continue;
            }

            Player fighter = new Player("Sparring " + archetype.getDisplayName(), archetype);
            fighter.printSheet();
            new Battle(fighter, enemy, input).run();
        }
    }
}
