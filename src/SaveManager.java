import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Read/write player progress to a plain text save file.
 *
 * Java quirk: try-with-resources (try (PrintWriter out = ...)) auto-closes the
 * file even if something goes wrong — preferred over remembering out.close().
 */
public class SaveManager {
    private static final String SAVE_PATH = "data/savegame.txt";

    public static void save(Player player, HashMap<String, String> flags) {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(SAVE_PATH)) {
            out.println("name=" + player.getName());
            out.println("archetype=" + player.getArchetype().name());
            out.println("maxHp=" + player.getMaxHp());
            out.println("hp=" + player.getHp());
            out.println("attack=" + player.getAttack());
            out.println("defense=" + player.getDefense());
            out.println("resource=" + player.getResource());
            out.println("maxResource=" + player.getMaxResource());
            out.println("scene=" + player.getSceneId());

            StringBuilder items = new StringBuilder();
            ArrayList<String> inv = player.getInventory();
            for (int i = 0; i < inv.size(); i++) {
                items.append(inv.get(i));
                if (i < inv.size() - 1) {
                    items.append(",");
                }
            }
            out.println("inventory=" + items);

            for (Map.Entry<String, String> entry : flags.entrySet()) {
                out.println("flag:" + entry.getKey() + "=" + entry.getValue());
            }

            System.out.println("Game saved to " + SAVE_PATH);
        } catch (Exception e) {
            System.out.println("Failed to save: " + e.getMessage());
        }
    }

    private static HashMap<String, String> lastLoadedFlags = new HashMap<>();

    public static HashMap<String, String> getLastLoadedFlags() {
        return lastLoadedFlags;
    }

    public static Player load() {
        File file = new File(SAVE_PATH);
        if (!file.exists()) {
            return null;
        }

        HashMap<String, String> data = new HashMap<>();
        HashMap<String, String> flags = new HashMap<>();

        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String line = fileIn.nextLine().trim();
                if (line.isEmpty() || !line.contains("=")) {
                    continue;
                }
                int eq = line.indexOf('=');
                String key = line.substring(0, eq);
                String value = line.substring(eq + 1);

                if (key.startsWith("flag:")) {
                    flags.put(key.substring(5), value);
                } else {
                    data.put(key, value);
                }
            }
        } catch (FileNotFoundException e) {
            return null;
        }

        try {
            String name = data.get("name");
            Player.Archetype archetype = Player.Archetype.valueOf(data.get("archetype"));
            int maxHp = Integer.parseInt(data.get("maxHp"));
            int hp = Integer.parseInt(data.get("hp"));
            int attack = Integer.parseInt(data.get("attack"));
            int defense = Integer.parseInt(data.get("defense"));
            String scene = data.get("scene");

            int maxResource = Integer.parseInt(data.getOrDefault("maxResource",
                    String.valueOf(archetype.getStartMaxResource())));
            int resource = Integer.parseInt(data.getOrDefault("resource",
                    String.valueOf(maxResource)));

            ArrayList<String> inventory = new ArrayList<>();
            String invRaw = data.getOrDefault("inventory", "");
            if (!invRaw.isEmpty()) {
                String[] parts = invRaw.split(",");
                for (String part : parts) {
                    if (!part.isEmpty()) {
                        inventory.add(part);
                    }
                }
            }

            lastLoadedFlags = flags;
            return new Player(name, archetype, maxHp, hp, attack, defense, inventory, scene,
                    resource, maxResource);
        } catch (Exception e) {
            System.out.println("Save file looked weird: " + e.getMessage());
            return null;
        }
    }

    public static void deleteSave() {
        File file = new File(SAVE_PATH);
        if (file.exists() && file.delete()) {
            // quiet success
        }
    }
}
