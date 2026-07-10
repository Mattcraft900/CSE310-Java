import java.util.ArrayList;
import java.util.Scanner;

/**
 * The player adventurer: archetype, inventory, and story progress.
 *
 * Java quirk: ArrayList is from the Collections Framework — a resizable list.
 * Unlike a fixed array (String[]), you can add/remove items freely.
 */
public class Player extends Character {
    public enum Archetype {
        KNIGHT("Knight", 40, 8, 5, "Shield Bash"),
        MAGE("Mage", 28, 12, 2, "Firebolt"),
        ROGUE("Rogue", 32, 10, 3, "Backstab");

        private final String displayName;
        private final int startHp;
        private final int startAttack;
        private final int startDefense;
        private final String specialName;

        Archetype(String displayName, int startHp, int startAttack, int startDefense, String specialName) {
            this.displayName = displayName;
            this.startHp = startHp;
            this.startAttack = startAttack;
            this.startDefense = startDefense;
            this.specialName = specialName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getStartHp() {
            return startHp;
        }

        public int getStartAttack() {
            return startAttack;
        }

        public int getStartDefense() {
            return startDefense;
        }

        public String getSpecialName() {
            return specialName;
        }
    }

    private Archetype archetype;
    private final ArrayList<String> inventory;
    private String sceneId;
    private boolean specialUsedThisBattle;

    public Player(String name, Archetype archetype) {
        super(name, archetype.getStartHp(), archetype.getStartAttack(), archetype.getStartDefense());
        this.archetype = archetype;
        this.inventory = new ArrayList<>();
        this.inventory.add("Potion");
        this.inventory.add("Potion");
        this.sceneId = "village";
        this.specialUsedThisBattle = false;
    }

    /** Full constructor used when loading a save. */
    public Player(String name, Archetype archetype, int maxHp, int hp, int attack, int defense,
                  ArrayList<String> inventory, String sceneId) {
        super(name, maxHp, attack, defense);
        this.hp = hp;
        this.archetype = archetype;
        this.inventory = inventory;
        this.sceneId = sceneId;
        this.specialUsedThisBattle = false;
    }

    public static Player create(Scanner input) {
        System.out.println();
        System.out.println("--- Character Creation ---");
        System.out.print("Enter your name: ");
        String name = "Nameless Hero";
        if (input.hasNextLine()) {
            name = input.nextLine().trim();
            if (name.isEmpty()) {
                name = "Nameless Hero";
            }
        }

        System.out.println();
        System.out.println("Choose your archetype:");
        System.out.println("1. Knight  - sturdy, Shield Bash (bonus damage through armor)");
        System.out.println("2. Mage    - glass cannon, Firebolt (high damage, once per battle)");
        System.out.println("3. Rogue   - balanced, Backstab (bonus if enemy is hurt)");
        System.out.print("Choose: ");

        Archetype archetype = Archetype.KNIGHT;
        String choice = "1";
        if (input.hasNextLine()) {
            choice = input.nextLine().trim();
        }
        if (choice.equals("2")) {
            archetype = Archetype.MAGE;
        } else if (choice.equals("3")) {
            archetype = Archetype.ROGUE;
        } else if (!choice.equals("1")) {
            System.out.println("Unrecognized choice - defaulting to Knight.");
        }

        Player player = new Player(name, archetype);
        System.out.println();
        System.out.println("Created " + name + " the " + archetype.getDisplayName() + "!");
        return player;
    }

    public Archetype getArchetype() {
        return archetype;
    }

    public ArrayList<String> getInventory() {
        return inventory;
    }

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }

    public void addItem(String item) {
        inventory.add(item);
    }

    public boolean usePotion() {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).equalsIgnoreCase("Potion")) {
                inventory.remove(i);
                int before = hp;
                heal(15);
                System.out.println("You drink a Potion and recover " + (hp - before) + " HP.");
                return true;
            }
        }
        System.out.println("You have no Potions left!");
        return false;
    }

    public void resetBattleFlags() {
        specialUsedThisBattle = false;
        defending = false;
    }

    public boolean canUseSpecial() {
        return !specialUsedThisBattle;
    }

    public void markSpecialUsed() {
        specialUsedThisBattle = true;
    }

    public String getSpecialName() {
        return archetype.getSpecialName();
    }

    /**
     * Archetype special attack. Returns damage dealt (0 if unavailable).
     */
    public int useSpecial(Character target) {
        if (specialUsedThisBattle) {
            System.out.println(archetype.getSpecialName() + " is already spent this battle!");
            return 0;
        }

        int damage;
        switch (archetype) {
            case KNIGHT:
                // Reliable chunk of damage through armor
                damage = attack + 4;
                System.out.println("You slam with Shield Bash!");
                break;
            case MAGE:
                damage = attack * 2;
                System.out.println("You unleash Firebolt!");
                break;
            case ROGUE:
                damage = attack + (target.getHp() < target.getMaxHp() ? 6 : 2);
                System.out.println("You attempt a Backstab!");
                break;
            default:
                damage = attack;
                break;
        }

        specialUsedThisBattle = true;
        return target.takeDamage(damage);
    }

    public void printSheet() {
        System.out.println();
        System.out.println("--- Character Sheet ---");
        System.out.println("Name:      " + name);
        System.out.println("Archetype: " + archetype.getDisplayName());
        System.out.println("HP:        " + hp + "/" + maxHp);
        System.out.println("Attack:    " + attack);
        System.out.println("Defense:   " + defense);
        System.out.println("Special:   " + archetype.getSpecialName());
        System.out.print("Inventory: ");
        if (inventory.isEmpty()) {
            System.out.println("(empty)");
        } else {
            for (int i = 0; i < inventory.size(); i++) {
                System.out.print(inventory.get(i));
                if (i < inventory.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
        System.out.println("-----------------------");
    }
}
