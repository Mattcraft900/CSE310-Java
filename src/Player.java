import java.util.ArrayList;
import java.util.Scanner;

/**
 * The player adventurer: archetype, inventory, resources, and story progress.
 *
 * Java quirk: one integer "resource" field serves Mage Mana and Rogue Stamina.
 * Knight leaves it at 0 and spends HP on Shield Bash instead — same API, different rules.
 */
public class Player extends Character {
    public static final int KNIGHT_BASH_HP_COST = 6;
    public static final int MAGE_FIREBOLT_COST = 4;
    public static final int ROGUE_BACKSTAB_COST = 3;
    public static final int MAGE_MANA_MAX = 10;
    public static final int MAGE_MANA_REGEN = 2;
    public static final int ROGUE_STAMINA_MAX = 6;
    public static final int ROGUE_STAMINA_REGEN = 1;

    public enum Archetype {
        KNIGHT("Knight", 48, 8, 5, "Shield Bash", 0),
        MAGE("Mage", 28, 12, 2, "Firebolt", MAGE_MANA_MAX),
        ROGUE("Rogue", 32, 10, 3, "Backstab", ROGUE_STAMINA_MAX);

        private final String displayName;
        private final int startHp;
        private final int startAttack;
        private final int startDefense;
        private final String specialName;
        private final int startMaxResource;

        Archetype(String displayName, int startHp, int startAttack, int startDefense,
                  String specialName, int startMaxResource) {
            this.displayName = displayName;
            this.startHp = startHp;
            this.startAttack = startAttack;
            this.startDefense = startDefense;
            this.specialName = specialName;
            this.startMaxResource = startMaxResource;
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

        public int getStartMaxResource() {
            return startMaxResource;
        }
    }

    private Archetype archetype;
    private final ArrayList<String> inventory;
    private String sceneId;
    private int resource;
    private int maxResource;

    public Player(String name, Archetype archetype) {
        super(name, archetype.getStartHp(), archetype.getStartAttack(), archetype.getStartDefense());
        this.archetype = archetype;
        this.inventory = new ArrayList<>();
        this.inventory.add("Potion");
        this.inventory.add("Potion");
        this.sceneId = "village";
        this.maxResource = archetype.getStartMaxResource();
        this.resource = maxResource;
    }

    /** Full constructor used when loading a save. */
    public Player(String name, Archetype archetype, int maxHp, int hp, int attack, int defense,
                  ArrayList<String> inventory, String sceneId, int resource, int maxResource) {
        super(name, maxHp, attack, defense);
        this.hp = hp;
        this.archetype = archetype;
        this.inventory = inventory;
        this.sceneId = sceneId;
        this.maxResource = maxResource;
        this.resource = Math.max(0, Math.min(maxResource, resource));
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
        System.out.println("1. Knight - high HP; Shield Bash costs HP and ignores armor");
        System.out.println("2. Mage   - Mana pool (regens each round); time your Firebolts");
        System.out.println("3. Rogue  - Stamina (refills each fight); place Backstabs carefully");
        System.out.println("   Tip: some foes favor certain styles, but all three can win.");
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

    public int getResource() {
        return resource;
    }

    public int getMaxResource() {
        return maxResource;
    }

    public void setResource(int resource) {
        this.resource = Math.max(0, Math.min(maxResource, resource));
    }

    public void setMaxResource(int maxResource) {
        this.maxResource = Math.max(0, maxResource);
        this.resource = Math.min(this.resource, this.maxResource);
    }

    /** Empty string for Knight (no meter); "Mana" or "Stamina" otherwise. */
    public String getResourceLabel() {
        switch (archetype) {
            case MAGE:
                return "Mana";
            case ROGUE:
                return "Stamina";
            default:
                return "";
        }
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
        defending = false;
    }

    /**
     * Rogue: full Stamina. Mage/Knight: no change (Mana persists; Knight has none).
     */
    public void refillForBattle() {
        if (archetype == Archetype.ROGUE) {
            resource = maxResource;
        }
        resetBattleFlags();
    }

    /** End-of-round regen for Mage Mana / Rogue Stamina. */
    public void regenAfterRound() {
        if (archetype == Archetype.MAGE && resource < maxResource) {
            int before = resource;
            resource = Math.min(maxResource, resource + MAGE_MANA_REGEN);
            System.out.println("Mana regenerates +" + (resource - before) + " (" + resource + "/" + maxResource + ").");
        } else if (archetype == Archetype.ROGUE && resource < maxResource) {
            int before = resource;
            resource = Math.min(maxResource, resource + ROGUE_STAMINA_REGEN);
            System.out.println("Stamina recovers +" + (resource - before) + " (" + resource + "/" + maxResource + ").");
        }
    }

    public boolean canUseSpecial() {
        switch (archetype) {
            case KNIGHT:
                return hp > KNIGHT_BASH_HP_COST;
            case MAGE:
                return resource >= MAGE_FIREBOLT_COST;
            case ROGUE:
                return resource >= ROGUE_BACKSTAB_COST;
            default:
                return false;
        }
    }

    public String specialCostHint() {
        switch (archetype) {
            case KNIGHT:
                return "costs " + KNIGHT_BASH_HP_COST + " HP";
            case MAGE:
                return "costs " + MAGE_FIREBOLT_COST + " Mana";
            case ROGUE:
                return "costs " + ROGUE_BACKSTAB_COST + " Stamina";
            default:
                return "";
        }
    }

    public String getSpecialName() {
        return archetype.getSpecialName();
    }

    /**
     * Archetype special. Returns damage dealt, or -1 if the player cannot afford it.
     */
    public int useSpecial(Character target) {
        if (!canUseSpecial()) {
            switch (archetype) {
                case KNIGHT:
                    System.out.println("Not enough HP to Shield Bash (need more than "
                            + KNIGHT_BASH_HP_COST + ").");
                    break;
                case MAGE:
                    System.out.println("Not enough Mana for Firebolt (need "
                            + MAGE_FIREBOLT_COST + ").");
                    break;
                case ROGUE:
                    System.out.println("Not enough Stamina for Backstab (need "
                            + ROGUE_BACKSTAB_COST + ").");
                    break;
                default:
                    break;
            }
            return -1;
        }

        int damage;
        switch (archetype) {
            case KNIGHT:
                hp -= KNIGHT_BASH_HP_COST;
                System.out.println("You slam with Shield Bash! (-" + KNIGHT_BASH_HP_COST + " HP)");
                damage = attack + 4;
                return target.takeRawDamage(damage);
            case MAGE:
                resource -= MAGE_FIREBOLT_COST;
                System.out.println("You unleash Firebolt! (-" + MAGE_FIREBOLT_COST + " Mana)");
                damage = attack * 2;
                return target.takeDamage(damage);
            case ROGUE:
                resource -= ROGUE_BACKSTAB_COST;
                System.out.println("You attempt a Backstab! (-" + ROGUE_BACKSTAB_COST + " Stamina)");
                damage = attack + (target.getHp() < target.getMaxHp() ? 6 : 2);
                return target.takeDamage(damage);
            default:
                return target.takeDamage(attack);
        }
    }

    public void printSheet() {
        System.out.println();
        System.out.println("--- Character Sheet ---");
        System.out.println("Name:      " + name);
        System.out.println("Archetype: " + archetype.getDisplayName());
        System.out.println("HP:        " + hp + "/" + maxHp);
        System.out.println("Attack:    " + attack);
        System.out.println("Defense:   " + defense);
        String label = getResourceLabel();
        if (!label.isEmpty()) {
            System.out.println(label + ":     " + resource + "/" + maxResource);
        } else {
            System.out.println("Resource:  (none - Shield Bash spends HP)");
        }
        System.out.println("Special:   " + archetype.getSpecialName() + " (" + specialCostHint() + ")");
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
