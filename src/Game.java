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
            String loadLabel = SaveManager.getLoadGameMenuLabel();
            boolean canLoad = loadLabel != null;

            System.out.println();
            System.out.println("=== Main Menu ===");
            System.out.println("1. New Game");
            if (canLoad) {
                System.out.println("2. " + loadLabel);
                System.out.println("3. Quit");
            } else {
                System.out.println("2. Quit");
            }
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                running = false;
                break;
            }
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                startNewGame();
            } else if (canLoad && choice.equals("2")) {
                loadGame();
            } else if ((canLoad && choice.equals("3")) || (!canLoad && choice.equals("2"))) {
                System.out.println("Farewell, adventurer.");
                running = false;
            } else {
                System.out.println("Invalid choice.");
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
            System.out.println("That save couldn't be loaded. Start a new game instead.");
            return;
        }
        System.out.println("Welcome back, " + player.getName() + "!");
        player.printSheet();
        Story story = new Story(player, input);
        story.loadFlags(SaveManager.getLastLoadedFlags());
        story.playFromSavedScene();
    }
}
