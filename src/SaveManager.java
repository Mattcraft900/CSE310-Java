import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Read/write player progress to a plain text save file.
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
            out.println("race=" + player.getRace().name());
            out.println("gender=" + player.getGender().name());
            out.println("vitalityBonus=" + player.getVitalityBonus());
            out.println("bonusAttack=" + player.getBonusAttack());
            out.println("bonusDefense=" + player.getBonusDefense());
            out.println("racialHpRegen=" + player.getHpRegenBonusFromRace());
            out.println("consumableHealBonus=" + player.getConsumableHealBonus());
            out.println("rareDropBonus=" + player.getRareDropBonusPercent());
            out.println("hp=" + player.getHp());
            out.println("baseAttack=" + player.getBaseAttack());
            out.println("baseDefense=" + player.getBaseDefense());
            out.println("baseMaxHp=" + player.getBaseMaxHp());
            out.println("attack=" + player.getAttack());
            out.println("defense=" + player.getDefense());
            out.println("maxHp=" + player.getMaxHp());
            out.println("resource=" + player.getResource());
            out.println("maxResource=" + player.getMaxResource());
            out.println("scene=" + player.getSceneId());
            out.println("gold=" + player.getGold());
            out.println("weapon=" + nullToEmpty(player.getEquippedWeapon()));
            out.println("offWeapon=" + nullToEmpty(player.getEquippedOffWeapon()));
            out.println("armor=" + nullToEmpty(player.getEquippedArmor()));
            out.println("shield=" + nullToEmpty(player.getEquippedShield()));
            out.println("charm=" + nullToEmpty(player.getEquippedCharm()));
            out.println("charm2=" + nullToEmpty(player.getEquippedCharm2()));
            out.println("stash=" + joinList(player.getStash()));
            out.println("consumables=" + joinList(player.getConsumables()));

            for (Map.Entry<String, String> entry : flags.entrySet()) {
                out.println("flag:" + entry.getKey() + "=" + entry.getValue());
            }

            System.out.println("Game saved to " + SAVE_PATH);
        } catch (Exception e) {
            System.out.println("Failed to save: " + e.getMessage());
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String joinList(ArrayList<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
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
            String scene = data.get("scene");

            Player.Race race = Player.Race.HUMAN;
            if (data.containsKey("race")) {
                race = Player.Race.valueOf(data.get("race"));
            }
            Player.Gender gender = Player.Gender.MALE;
            if (data.containsKey("gender")) {
                gender = Player.Gender.valueOf(data.get("gender"));
            }
            int vitalityBonus = Integer.parseInt(data.getOrDefault("vitalityBonus", "0"));
            int bonusAttack = Integer.parseInt(data.getOrDefault("bonusAttack", "0"));
            int bonusDefense = Integer.parseInt(data.getOrDefault("bonusDefense", "0"));
            int racialHpRegen = Integer.parseInt(data.getOrDefault("racialHpRegen", "0"));
            int consumableHealBonus = Integer.parseInt(data.getOrDefault("consumableHealBonus", "0"));
            int rareDropBonus = Integer.parseInt(data.getOrDefault("rareDropBonus", "0"));

            int maxResource = Integer.parseInt(data.getOrDefault("maxResource",
                    String.valueOf(archetype.getStartMaxResource())));
            int resource = Integer.parseInt(data.getOrDefault("resource",
                    String.valueOf(maxResource)));

            int gold = Integer.parseInt(data.getOrDefault("gold",
                    String.valueOf(Player.STARTING_GOLD)));

            int baseAttack;
            int baseDefense;
            int baseMaxHp;
            if (data.containsKey("baseAttack")) {
                baseAttack = Integer.parseInt(data.get("baseAttack"));
                baseDefense = Integer.parseInt(data.get("baseDefense"));
                baseMaxHp = Integer.parseInt(data.get("baseMaxHp"));
            } else {
                baseAttack = Integer.parseInt(data.get("attack"));
                baseDefense = Integer.parseInt(data.get("defense"));
                baseMaxHp = Integer.parseInt(data.get("maxHp"));
            }

            int hp = Integer.parseInt(data.get("hp"));

            ArrayList<String> consumables = parseList(data.getOrDefault("consumables",
                    data.getOrDefault("inventory", "Potion,Potion")));
            ArrayList<String> stash = parseList(data.getOrDefault("stash", ""));

            String weapon = data.getOrDefault("weapon", "");
            String offWeapon = data.getOrDefault("offWeapon", "");
            String armor = data.getOrDefault("armor", "");
            String shield = data.getOrDefault("shield", "");
            String charm = data.getOrDefault("charm", "");
            String charm2 = data.getOrDefault("charm2", "");

            lastLoadedFlags = flags;
            return new Player(name, archetype, hp, resource, maxResource, scene, gold,
                    baseAttack, baseDefense, baseMaxHp,
                    race, gender, vitalityBonus, bonusAttack, bonusDefense,
                    racialHpRegen, consumableHealBonus, rareDropBonus,
                    weapon, offWeapon, armor, shield, charm, charm2,
                    stash, consumables);
        } catch (Exception e) {
            System.out.println("Save file looked weird: " + e.getMessage());
            return null;
        }
    }

    private static ArrayList<String> parseList(String raw) {
        ArrayList<String> list = new ArrayList<>();
        if (raw == null || raw.isEmpty()) {
            return list;
        }
        String[] parts = raw.split(",");
        for (String part : parts) {
            if (!part.isEmpty()) {
                list.add(part);
            }
        }
        return list;
    }

    public static void deleteSave() {
        File file = new File(SAVE_PATH);
        if (file.exists() && file.delete()) {
            // quiet success
        }
    }

    /** Short label for the main menu, or null if no loadable save exists. */
    public static String getLoadGameMenuLabel() {
        HashMap<String, String> data = readSaveData();
        if (data == null) {
            return null;
        }
        try {
            String name = data.get("name");
            if (name == null || name.trim().isEmpty()) {
                return null;
            }
            String firstName = name.trim().split("\\s+")[0];
            Player.Archetype archetype = Player.Archetype.valueOf(data.get("archetype"));
            Player.Race race = Player.Race.HUMAN;
            if (data.containsKey("race")) {
                race = Player.Race.valueOf(data.get("race"));
            }
            return "Load Game (" + firstName + " | " + race.getDisplayName()
                    + " " + archetype.getDisplayName() + ")";
        } catch (Exception e) {
            return null;
        }
    }

    private static HashMap<String, String> readSaveData() {
        File file = new File(SAVE_PATH);
        if (!file.exists()) {
            return null;
        }

        HashMap<String, String> data = new HashMap<>();
        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String line = fileIn.nextLine().trim();
                if (line.isEmpty() || !line.contains("=")) {
                    continue;
                }
                int eq = line.indexOf('=');
                String key = line.substring(0, eq);
                if (key.startsWith("flag:")) {
                    continue;
                }
                data.put(key, line.substring(eq + 1));
            }
        } catch (FileNotFoundException e) {
            return null;
        }

        if (!data.containsKey("name") || !data.containsKey("archetype") || !data.containsKey("scene")) {
            return null;
        }
        return data;
    }
}
