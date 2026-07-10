import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Branching story scenes for WitchText.
 *
 * Java quirk: HashMap stores key→value pairs. Here we use String flags
 * ("helped_villager" → "true") so earlier choices can change later scenes.
 * We also read flavor blurbs from data/story.txt to show file input beyond saves.
 */
public class Story {
    private final Player player;
    private final Scanner input;
    private final HashMap<String, String> flags;
    private final HashMap<String, String> storyLines;

    public Story(Player player, Scanner input) {
        this.player = player;
        this.input = input;
        this.flags = new HashMap<>();
        this.storyLines = loadStoryFile();
    }

    private HashMap<String, String> loadStoryFile() {
        HashMap<String, String> lines = new HashMap<>();
        File file = new File("data/story.txt");
        if (!file.exists()) {
            return lines;
        }
        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String line = fileIn.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int eq = line.indexOf('=');
                lines.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
        } catch (FileNotFoundException e) {
            System.out.println("(Could not read data/story.txt - using built-in text only.)");
        }
        return lines;
    }

    private void printStoryBlurb(String key) {
        String blurb = storyLines.get(key);
        if (blurb != null) {
            System.out.println("[Chronicle] " + blurb);
        }
    }

    public void setFlag(String key, String value) {
        flags.put(key, value);
    }

    public boolean hasFlag(String key) {
        return "true".equalsIgnoreCase(flags.get(key));
    }

    public HashMap<String, String> getFlags() {
        return flags;
    }

    public void loadFlags(HashMap<String, String> saved) {
        flags.clear();
        flags.putAll(saved);
    }

    public void playFromStart() {
        player.setSceneId("village");
        runLoop();
    }

    public void playFromSavedScene() {
        System.out.println("Resuming at scene: " + player.getSceneId());
        runLoop();
    }

    private void runLoop() {
        boolean playing = true;
        while (playing) {
            String scene = player.getSceneId();
            if (scene.equals("village")) {
                sceneVillage();
            } else if (scene.equals("forest")) {
                sceneForest();
            } else if (scene.equals("cave")) {
                sceneCave();
            } else if (scene.equals("boss")) {
                sceneBoss();
            } else if (scene.equals("victory")) {
                sceneVictory();
                playing = false;
            } else if (scene.equals("gameover")) {
                sceneGameOver();
                playing = false;
            } else {
                System.out.println("Unknown scene '" + scene + "'. Ending story.");
                playing = false;
            }
        }
    }

    private void pause() {
        System.out.println();
        System.out.print("(Press Enter to continue...)");
        if (input.hasNextLine()) {
            input.nextLine();
        }
    }

    private int choose(String prompt, String... options) {
        System.out.println();
        System.out.println(prompt);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.print("Choose: ");
        if (!input.hasNextLine()) {
            return 1;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n >= 1 && n <= options.length) {
                return n;
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        System.out.println("Invalid choice - picking option 1.");
        return 1;
    }

    private void offerSave() {
        int c = choose("Save your progress?", "Yes, save now", "No, keep going");
        if (c == 1) {
            SaveManager.save(player, flags);
        }
    }

    private void sceneVillage() {
        System.out.println();
        System.out.println("=== The Village of Mild Peril ===");
        printStoryBlurb("village");
        System.out.println("You arrive in a muddy village. Chickens scatter. An elder waves you over.");
        System.out.println("\"Hero! Something vaguely evil lurks in the old cave. Also, goblins in the forest.\"");
        System.out.println("\"Please fetch the MacGuffin Crystal before the Dark Knight of Mild Inconvenience does.\"");

        int c = choose("What do you do?",
                "Ask the elder for supplies",
                "Head straight to the forest",
                "Sneak a free meal at the tavern first");

        if (c == 1) {
            player.addItem("Potion");
            flags.put("helped_elder", "true");
            System.out.println("The elder presses a Potion into your hands. \"Don't die. It looks bad on the brochure.\"");
        } else if (c == 2) {
            flags.put("rushed", "true");
            System.out.println("You nod heroically and march toward the trees.");
        } else {
            player.heal(10);
            flags.put("ate_well", "true");
            System.out.println("You eat a suspiciously hearty stew. HP restored a bit. The barkeep shrugs.");
        }

        pause();
        player.setSceneId("forest");
        offerSave();
    }

    private void sceneForest() {
        System.out.println();
        System.out.println("=== Whispering Forest (It Barely Whispers) ===");
        printStoryBlurb("forest");
        System.out.println("Twigs snap. Something small and green jumps from a bush.");

        Battle battle = new Battle(player, Enemy.goblin(), input);
        if (!battle.run()) {
            player.setSceneId("gameover");
            return;
        }

        if (hasFlag("helped_elder")) {
            System.out.println("Remembering the elder's tip, you find a side path marked with chalk.");
            player.addItem("Potion");
            System.out.println("You pocket another Potion. Nice.");
        } else {
            System.out.println("You push onward through brambles. No shortcuts for the impatient.");
        }

        int c = choose("A fork in the path:",
                "Take the short path (something clanks in heavy armor...)",
                "Take the long path (something skitters and heals...)");

        if (c == 1) {
            flags.put("fought_brute", "true");
            Battle bruteFight = new Battle(player, Enemy.armoredBrute(), input);
            if (!bruteFight.run()) {
                player.setSceneId("gameover");
                return;
            }
            System.out.println("The brute's dented pauldron makes a fine souvenir. You keep it anyway.");
            player.addItem("Shiny Rock");
        } else {
            flags.put("fought_skulk", "true");
            Battle skulkFight = new Battle(player, Enemy.regenSkulk(), input);
            if (!skulkFight.run()) {
                player.setSceneId("gameover");
                return;
            }
            System.out.println("The skulk leaves sticky residue. Gross, but you feel slightly tougher.");
            player.setDefense(player.getDefense() + 1);
        }

        player.heal(8);
        System.out.println("You catch your breath (+8 HP). The cave mouth looms ahead.");
        pause();
        player.setSceneId("cave");
        offerSave();
    }

    private void sceneCave() {
        System.out.println();
        System.out.println("=== The Old Cave ===");
        printStoryBlurb("cave");
        System.out.println("Damp stone. Dramatic dripping. A pedestal holds the MacGuffin Crystal.");
        System.out.println("It hums with the power of unfinished plot threads.");

        if (hasFlag("ate_well")) {
            System.out.println("Your tavern stew courage kicks in. You stride boldly forward.");
        }

        int c = choose("The crystal is right there...",
                "Grab it immediately",
                "Look around carefully first");

        if (c == 1) {
            flags.put("grabbed_fast", "true");
            System.out.println("You snatch the crystal. A trap tile clicks. Something heavy approaches.");
        } else {
            flags.put("careful", "true");
            System.out.println("You disarm a silly tripwire made of yarn. Still, footsteps echo...");
            player.heal(5);
        }

        System.out.println("From the shadows: the Dark Knight of Mild Inconvenience!");
        pause();
        player.setSceneId("boss");
    }

    private void sceneBoss() {
        System.out.println();
        System.out.println("=== BOSS: Dark Knight of Mild Inconvenience ===");
        printStoryBlurb("boss");
        System.out.println("\"Halt! I was going to inconvenience this village on Tuesday.\"");
        System.out.println("\"You've moved my schedule up. How rude.\"");

        Enemy boss = Enemy.darkKnight();
        if (hasFlag("careful")) {
            boss.setDefense(Math.max(0, boss.getDefense() - 1));
            System.out.println("(Your careful approach left the knight slightly off-balance.)");
        }
        if (hasFlag("rushed")) {
            boss.setAttack(boss.getAttack() + 1);
            System.out.println("(Rushing earlier left you a bit winded - the knight hits harder.)");
        }

        Battle bossFight = new Battle(player, boss, input);
        if (!bossFight.run()) {
            player.setSceneId("gameover");
            return;
        }

        player.setSceneId("victory");
    }

    private void sceneVictory() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("              YOU WIN!");
        System.out.println("========================================");
        printStoryBlurb("victory");
        System.out.println("The Dark Knight of Mild Inconvenience yields.");
        System.out.println("\"Fine. Reschedule me for next month.\"");
        System.out.println();
        System.out.println("You return the MacGuffin Crystal. The elder weeps tears of mild relief.");
        System.out.println("Chickens resume their chicken business. The realm is... fine, actually.");
        System.out.println();
        player.printSheet();
        System.out.println("Thanks for playing WitchText!");
        SaveManager.deleteSave();
    }

    private void sceneGameOver() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             GAME OVER");
        System.out.println("========================================");
        System.out.println("Your adventure ends in the mud. The MacGuffin remains unclaimed.");
        System.out.println("Perhaps another archetype next time?");
        SaveManager.deleteSave();
    }
}
