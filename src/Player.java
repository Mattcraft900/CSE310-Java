import java.util.ArrayList;
import java.util.Scanner;

/**
 * The player adventurer: archetype, equipment, consumables, resources, and story progress.
 */
public class Player extends Character {
    public static final int KNIGHT_BASH_HP_COST = 6;
    public static final int MAGE_FIREBOLT_COST = 4;
    public static final int ROGUE_BACKSTAB_COST = 3;
    public static final int ROGUE_TWIN_STRIKE_COST = 2;
    public static final int MAGE_MANA_MAX = 10;
    public static final int MAGE_MANA_REGEN = 2;
    public static final int ROGUE_STAMINA_MAX = 6;
    public static final int ROGUE_STAMINA_REGEN = 1;
    public static final int MAX_CARRIED_CONSUMABLES = 3;
    public static final int STARTING_GOLD = 25;

    /** Where an item can be equipped — archetype-specific secondaries included. */
    public enum EquipTarget {
        MAIN_WEAPON, OFF_WEAPON, BODY_ARMOR, SHIELD, CHARM1, CHARM2
    }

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
    private String sceneId;
    private int resource;
    private int maxResource;

    private int gold;
    private int baseAttack;
    private int baseDefense;
    private int baseMaxHp;

    private String equippedWeapon;
    private String equippedOffWeapon;
    private String equippedArmor;
    private String equippedShield;
    private String equippedCharm;
    private String equippedCharm2;
    private final ArrayList<String> stash;
    private final ArrayList<String> consumables;
    private boolean mistShieldActive;

    public Player(String name, Archetype archetype) {
        super(name, archetype.getStartHp(), archetype.getStartAttack(), archetype.getStartDefense());
        this.archetype = archetype;
        this.sceneId = "village";
        this.maxResource = archetype.getStartMaxResource();
        this.resource = maxResource;
        this.gold = STARTING_GOLD;
        this.baseAttack = archetype.getStartAttack();
        this.baseDefense = archetype.getStartDefense();
        this.baseMaxHp = archetype.getStartHp();
        this.stash = new ArrayList<>();
        this.consumables = new ArrayList<>();
        this.consumables.add(Item.POTION.getName());
        this.consumables.add(Item.POTION.getName());
        recalculateStats();
    }

    public Player(String name, Archetype archetype, int hp, int resource, int maxResource,
                  String sceneId, int gold, int baseAttack, int baseDefense, int baseMaxHp,
                  String equippedWeapon, String equippedOffWeapon,
                  String equippedArmor, String equippedShield,
                  String equippedCharm, String equippedCharm2,
                  ArrayList<String> stash, ArrayList<String> consumables) {
        super(name, baseMaxHp, baseAttack, baseDefense);
        this.archetype = archetype;
        this.hp = hp;
        this.sceneId = sceneId;
        this.maxResource = maxResource;
        this.resource = Math.max(0, Math.min(maxResource, resource));
        this.gold = gold;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.baseMaxHp = baseMaxHp;
        this.equippedWeapon = emptyToNull(equippedWeapon);
        this.equippedOffWeapon = emptyToNull(equippedOffWeapon);
        this.equippedArmor = emptyToNull(equippedArmor);
        this.equippedShield = emptyToNull(equippedShield);
        this.equippedCharm = emptyToNull(equippedCharm);
        this.equippedCharm2 = emptyToNull(equippedCharm2);
        this.stash = stash;
        this.consumables = consumables;
        recalculateStats();
        this.hp = Math.min(hp, maxHp);
    }

    private static String emptyToNull(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value;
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

        Archetype archetype = pickArchetype(input, false);
        Player player = new Player(name, archetype);
        System.out.println();
        System.out.println("Created " + name + " the " + archetype.getDisplayName() + "!");
        return player;
    }

    public static Archetype pickArchetype(Scanner input, boolean allowBack) {
        System.out.println();
        System.out.println("Choose your archetype:");
        System.out.println("1. Knight - high HP; Shield Bash costs HP and ignores armor");
        System.out.println("2. Mage   - Mana pool (regens each round); time your Firebolts");
        System.out.println("3. Rogue  - Stamina (refills each fight); place Backstabs carefully");
        if (!allowBack) {
            System.out.println("   Tip: some foes favor certain styles, but all three can win.");
        }
        if (allowBack) {
            System.out.println("4. Back");
        }
        System.out.print("Choose: ");

        String choice = "1";
        if (input.hasNextLine()) {
            choice = input.nextLine().trim();
        }
        if (allowBack && choice.equals("4")) {
            return null;
        }
        if (choice.equals("2")) {
            return Archetype.MAGE;
        } else if (choice.equals("3")) {
            return Archetype.ROGUE;
        } else if (!choice.equals("1")) {
            System.out.println("Unrecognized choice - defaulting to Knight.");
        }
        return Archetype.KNIGHT;
    }

    public void recalculateStats() {
        int atk = baseAttack;
        int def = baseDefense;
        int mhp = baseMaxHp;

        atk += bonusAtkFrom(equippedWeapon);
        def += bonusDefFrom(equippedWeapon);
        mhp += bonusHpFrom(equippedWeapon);

        atk += bonusAtkFrom(equippedArmor);
        def += bonusDefFrom(equippedArmor);
        mhp += bonusHpFrom(equippedArmor);

        def += halfDefFrom(equippedShield);
        mhp += halfHpFrom(equippedShield);

        atk += bonusAtkFrom(equippedCharm);
        def += bonusDefFrom(equippedCharm);
        mhp += bonusHpFrom(equippedCharm);

        atk += bonusAtkFrom(equippedCharm2);
        def += bonusDefFrom(equippedCharm2);
        mhp += bonusHpFrom(equippedCharm2);

        int oldMaxHp = maxHp;
        setMaxHp(mhp);
        setAttack(atk);
        setDefense(def);
        if (archetype == Archetype.MAGE) {
            int oldMaxResource = maxResource;
            maxResource = MAGE_MANA_MAX + getManaCapacityBonus();
            if (maxResource > oldMaxResource) {
                resource += maxResource - oldMaxResource;
            }
            resource = Math.min(resource, maxResource);
        }
        if (hp > maxHp) {
            hp = maxHp;
        } else if (maxHp > oldMaxHp) {
            hp += maxHp - oldMaxHp;
        }
    }

    private int bonusAtkFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getAttackBonus(archetype);
    }

    private int bonusDefFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getDefenseBonus(archetype);
    }

    private int bonusHpFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getMaxHpBonus(archetype);
    }

    private int halfDefFrom(String itemName) {
        Item item = Item.find(itemName);
        if (item == null) {
            return 0;
        }
        int def = item.getDefenseBonus(archetype);
        return (def + 1) / 2;
    }

    private int halfHpFrom(String itemName) {
        Item item = Item.find(itemName);
        if (item == null) {
            return 0;
        }
        int hpBonus = item.getMaxHpBonus(archetype);
        return (hpBonus + 1) / 2;
    }

    public int getManaRegenBonus() {
        int total = 0;
        total += manaRegenFrom(equippedWeapon);
        total += manaRegenFrom(equippedOffWeapon);
        total += manaRegenFrom(equippedArmor);
        total += manaRegenFrom(equippedShield);
        total += manaRegenFrom(equippedCharm);
        total += manaRegenFrom(equippedCharm2);
        return total;
    }

    private int manaRegenFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getManaRegenBonus();
    }

    public int getManaCapacityBonus() {
        int total = 0;
        total += manaCapacityFrom(equippedWeapon);
        total += manaCapacityFrom(equippedOffWeapon);
        total += manaCapacityFrom(equippedArmor);
        total += manaCapacityFrom(equippedShield);
        total += manaCapacityFrom(equippedCharm);
        total += manaCapacityFrom(equippedCharm2);
        return total;
    }

    private int manaCapacityFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getManaCapacityBonus(archetype);
    }

    public int getHpRegenBonus() {
        int total = 0;
        total += hpRegenFrom(equippedWeapon);
        total += hpRegenFrom(equippedOffWeapon);
        total += hpRegenFrom(equippedArmor);
        total += hpRegenFrom(equippedShield);
        total += hpRegenFrom(equippedCharm);
        total += hpRegenFrom(equippedCharm2);
        return total;
    }

    private int hpRegenFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getHpRegenPerRound();
    }

    public int getDefendDivisorBonus() {
        int total = 0;
        total += defendDivisorFrom(equippedWeapon);
        total += defendDivisorFrom(equippedOffWeapon);
        total += defendDivisorFrom(equippedArmor);
        total += defendDivisorFrom(equippedShield);
        total += defendDivisorFrom(equippedCharm);
        total += defendDivisorFrom(equippedCharm2);
        return total;
    }

    private int defendDivisorFrom(String itemName) {
        Item item = Item.find(itemName);
        return item == null ? 0 : item.getDefendDivisorBonus(archetype);
    }

    public boolean mainWeaponUsesDefense() {
        Item weapon = Item.find(equippedWeapon);
        return weapon != null && weapon.isAttackUsesDefense();
    }

    public int getStrikePower() {
        return mainWeaponUsesDefense() ? defense : attack;
    }

    @Override
    public int takeDamage(int rawDamage) {
        if (mistShieldActive) {
            mistShieldActive = false;
            defending = false;
            System.out.println("The mist absorbs the blow entirely!");
            return 0;
        }
        int mitigated = Math.max(1, rawDamage - defense);
        if (defending) {
            int divisor = 2 + getDefendDivisorBonus();
            mitigated = Math.max(1, mitigated / divisor);
            defending = false;
        }
        hp = Math.max(0, hp - mitigated);
        return mitigated;
    }

    public void activateMistShield() {
        mistShieldActive = true;
    }

    public Item getOffHandWeaponItem() {
        return Item.find(equippedOffWeapon);
    }

    public int getParryReflectPercent() {
        Item off = getOffHandWeaponItem();
        return off == null ? 0 : off.getParryReflectPercent();
    }

    public int getOffHandStrikeDamage() {
        Item off = getOffHandWeaponItem();
        if (off == null) {
            return 0;
        }
        return Math.max(1, off.getAttackBonus(archetype));
    }

    public boolean hasOffHandWeapon() {
        return equippedOffWeapon != null;
    }

    public boolean canUseTwinStrike() {
        return archetype == Archetype.ROGUE && hasOffHandWeapon()
                && resource >= ROGUE_TWIN_STRIKE_COST;
    }

    public boolean hasShinyRockEquipped() {
        return isShinyRock(equippedCharm) || isShinyRock(equippedCharm2);
    }

    private boolean isShinyRock(String itemName) {
        if (itemName == null) {
            return false;
        }
        Item item = Item.find(itemName);
        return item != null && item.isTrophy();
    }

    public void applyOffHandPoison(Enemy enemy) {
        Item off = getOffHandWeaponItem();
        if (off != null && off.getPoisonDamage() > 0) {
            enemy.applyPoison(off.getPoisonDamage(), off.getPoisonTurns());
            System.out.println("Poison from " + off.getName() + "!");
        }
    }

    public Archetype getArchetype() {
        return archetype;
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

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        gold = Math.max(0, gold + amount);
    }

    public boolean spendGold(int amount) {
        if (gold < amount) {
            return false;
        }
        gold -= amount;
        return true;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public int getBaseMaxHp() {
        return baseMaxHp;
    }

    public int getEquipmentAttackBonus() {
        return attack - baseAttack;
    }

    public int getEquipmentDefenseBonus() {
        return defense - baseDefense;
    }

    public int getEquipmentMaxHpBonus() {
        return maxHp - baseMaxHp;
    }

    public String getEquippedWeapon() {
        return equippedWeapon;
    }

    public String getEquippedOffWeapon() {
        return equippedOffWeapon;
    }

    public String getEquippedArmor() {
        return equippedArmor;
    }

    public String getEquippedShield() {
        return equippedShield;
    }

    public String getEquippedCharm() {
        return equippedCharm;
    }

    public String getEquippedCharm2() {
        return equippedCharm2;
    }

    public ArrayList<String> getStash() {
        return stash;
    }

    public ArrayList<String> getConsumables() {
        return consumables;
    }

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

    public boolean canAddConsumable() {
        return consumables.size() < MAX_CARRIED_CONSUMABLES;
    }

    public boolean addConsumable(String itemName) {
        Item item = Item.find(itemName);
        if (item == null || !item.isConsumable()) {
            return false;
        }
        if (!canAddConsumable()) {
            return false;
        }
        consumables.add(item.getName());
        return true;
    }

    /** Replace a belt slot with a new consumable. Returns the item that was dropped. */
    public String swapConsumable(int index, String newItemName) {
        Item item = Item.find(newItemName);
        if (item == null || !item.isConsumable()) {
            return null;
        }
        if (index < 0 || index >= consumables.size()) {
            return null;
        }
        String dropped = consumables.get(index);
        consumables.set(index, item.getName());
        return dropped;
    }

    public void addItem(String itemName) {
        Item item = Item.find(itemName);
        if (item == null) {
            return;
        }
        if (item.isConsumable()) {
            addConsumable(item.getName());
        } else if (item.isEquipment() || item.isTrophy()) {
            addToStash(item.getName());
        }
    }

    public void addToStash(String itemName) {
        Item item = Item.find(itemName);
        if (item == null || item.isConsumable()) {
            return;
        }
        stash.add(item.getName());
    }

    public boolean removeFromStash(String itemName) {
        for (int i = 0; i < stash.size(); i++) {
            if (stash.get(i).equalsIgnoreCase(itemName)) {
                stash.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean equipFromStash(String itemName, EquipTarget target) {
        Item item = Item.find(itemName);
        if (item == null || !canEquipToTarget(item, target)) {
            System.out.println("That item cannot go in that slot.");
            return false;
        }
        if (!removeFromStash(item.getName())) {
            System.out.println("You don't have that in Gurg's sack.");
            return false;
        }
        unequipTarget(target);
        setEquipped(target, item.getName());
        recalculateStats();
        System.out.println("Equipped " + formatSlotLabel(target, item.getName()) + ".");
        return true;
    }

    public boolean equipFromStashAuto(String itemName) {
        Item item = Item.find(itemName);
        if (item == null || !item.isEquipment()) {
            System.out.println("That item cannot be equipped.");
            return false;
        }
        EquipTarget target = defaultTargetFor(item);
        if (target == null) {
            System.out.println("No open slot for that item.");
            return false;
        }
        return equipFromStash(itemName, target);
    }

    public EquipTarget defaultTargetFor(Item item) {
        if (item.getSlot() == Item.Slot.WEAPON) {
            if (archetype == Archetype.ROGUE) {
                if (equippedWeapon == null) {
                    return EquipTarget.MAIN_WEAPON;
                }
                if (equippedOffWeapon == null) {
                    return EquipTarget.OFF_WEAPON;
                }
            } else if (equippedWeapon == null) {
                return EquipTarget.MAIN_WEAPON;
            }
            return null;
        }
        if (item.getSlot() == Item.Slot.ARMOR) {
            if (archetype == Archetype.KNIGHT) {
                if (equippedArmor == null) {
                    return EquipTarget.BODY_ARMOR;
                }
                if (equippedShield == null) {
                    return EquipTarget.SHIELD;
                }
            } else if (equippedArmor == null) {
                return EquipTarget.BODY_ARMOR;
            }
            return null;
        }
        if (item.getSlot() == Item.Slot.CHARM) {
            if (archetype == Archetype.MAGE) {
                if (equippedCharm == null) {
                    return EquipTarget.CHARM1;
                }
                if (equippedCharm2 == null) {
                    return EquipTarget.CHARM2;
                }
            } else if (equippedCharm == null) {
                return EquipTarget.CHARM1;
            }
            return null;
        }
        return null;
    }

    public boolean canEquipToTarget(Item item, EquipTarget target) {
        if (item == null) {
            return false;
        }
        switch (target) {
            case MAIN_WEAPON:
                return item.getSlot() == Item.Slot.WEAPON;
            case OFF_WEAPON:
                return archetype == Archetype.ROGUE && item.getSlot() == Item.Slot.WEAPON;
            case BODY_ARMOR:
                return item.getSlot() == Item.Slot.ARMOR;
            case SHIELD:
                return archetype == Archetype.KNIGHT && item.getSlot() == Item.Slot.ARMOR;
            case CHARM1:
            case CHARM2:
                return item.getSlot() == Item.Slot.CHARM
                        && (archetype == Archetype.MAGE || target == EquipTarget.CHARM1);
            default:
                return false;
        }
    }

    public boolean unequipTarget(EquipTarget target) {
        String current = getEquipped(target);
        if (current == null) {
            return false;
        }
        setEquipped(target, null);
        stash.add(current);
        recalculateStats();
        return true;
    }

    public boolean unequipSlot(Item.Slot slot) {
        EquipTarget target;
        switch (slot) {
            case WEAPON:
                target = EquipTarget.MAIN_WEAPON;
                break;
            case ARMOR:
                target = EquipTarget.BODY_ARMOR;
                break;
            case CHARM:
                target = EquipTarget.CHARM1;
                break;
            default:
                return false;
        }
        return unequipTarget(target);
    }

    public void equipToTarget(EquipTarget target, String itemName) {
        Item item = Item.find(itemName);
        if (item == null) {
            return;
        }
        unequipTarget(target);
        setEquipped(target, item.getName());
        recalculateStats();
    }

    public boolean equipPurchased(Item item) {
        EquipTarget target = defaultTargetFor(item);
        if (target == null) {
            return false;
        }
        unequipTarget(target);
        setEquipped(target, item.getName());
        recalculateStats();
        return true;
    }

    public String getEquipped(EquipTarget target) {
        switch (target) {
            case MAIN_WEAPON:
                return equippedWeapon;
            case OFF_WEAPON:
                return equippedOffWeapon;
            case BODY_ARMOR:
                return equippedArmor;
            case SHIELD:
                return equippedShield;
            case CHARM1:
                return equippedCharm;
            case CHARM2:
                return equippedCharm2;
            default:
                return null;
        }
    }

    private void setEquipped(EquipTarget target, String itemName) {
        switch (target) {
            case MAIN_WEAPON:
                equippedWeapon = itemName;
                break;
            case OFF_WEAPON:
                equippedOffWeapon = itemName;
                break;
            case BODY_ARMOR:
                equippedArmor = itemName;
                break;
            case SHIELD:
                equippedShield = itemName;
                break;
            case CHARM1:
                equippedCharm = itemName;
                break;
            case CHARM2:
                equippedCharm2 = itemName;
                break;
            default:
                break;
        }
    }

    public String formatSlotLabel(EquipTarget target, String itemName) {
        if (itemName == null) {
            return "(none)";
        }
        if (target == EquipTarget.SHIELD) {
            return "Shield (" + itemName + ")";
        }
        return itemName;
    }

    public int useTwinStrike(Character target) {
        if (!canUseTwinStrike()) {
            System.out.println("Not enough Stamina for Twin Strike (need " + ROGUE_TWIN_STRIKE_COST + ").");
            return -1;
        }
        resource -= ROGUE_TWIN_STRIKE_COST;
        System.out.println("You lash out with both blades! (-" + ROGUE_TWIN_STRIKE_COST + " Stamina)");

        int variance = (int) (Math.random() * 5) - 2;
        int hit1 = Math.max(1, attack + variance);
        int dealt1 = target.takeDamage(hit1);
        System.out.println("Main hand hits for " + dealt1 + " damage!");

        int hit2 = getOffHandStrikeDamage();
        int dealt2 = target.takeDamage(hit2);
        System.out.println("Off hand hits for " + dealt2 + " damage!");

        if (target instanceof Enemy) {
            applyOffHandPoison((Enemy) target);
        }
        return dealt1 + dealt2;
    }

    public boolean useConsumable(Item item, Character target) {
        if (item == null || !item.isConsumable()) {
            return false;
        }
        int index = -1;
        for (int i = 0; i < consumables.size(); i++) {
            if (consumables.get(i).equalsIgnoreCase(item.getName())) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            System.out.println("You don't have any " + item.getName() + ".");
            return false;
        }

        consumables.remove(index);
        switch (item.getConsumableEffect()) {
            case HEAL_12:
                return useHealConsumable(item, 12);
            case HEAL_18:
                return useHealConsumable(item, 18);
            case HEAL_22:
                return useHealConsumable(item, 22);
            case DAMAGE_8_RAW:
                return useDamageConsumable(item, target, 8);
            case DAMAGE_12_RAW:
                return useDamageConsumable(item, target, 12);
            case APPLY_POISON:
                if (target == null || !(target instanceof Enemy)) {
                    consumables.add(item.getName());
                    return false;
                }
                Enemy poisonTarget = (Enemy) target;
                poisonTarget.applyPoison(item.getPoisonDamage(), item.getPoisonTurns());
                System.out.println("You splash " + item.getName() + " — poison sets in!");
                return true;
            case NEGATE_NEXT_HIT:
                activateMistShield();
                System.out.println("You unfurl a Scroll of Mist. The next hit will vanish into fog.");
                return true;
            default:
                return false;
        }
    }

    private boolean useHealConsumable(Item item, int amount) {
        int before = hp;
        heal(amount);
        System.out.println("You use " + item.getName() + " and recover " + (hp - before) + " HP.");
        return true;
    }

    private boolean useDamageConsumable(Item item, Character target, int amount) {
        if (target == null) {
            consumables.add(item.getName());
            return false;
        }
        int dealt = target.takeRawDamage(amount);
        System.out.println("You unleash " + item.getName() + " for " + dealt + " damage!");
        return true;
    }

    public void resetBattleFlags() {
        defending = false;
        mistShieldActive = false;
    }

    public void refillForBattle() {
        if (archetype == Archetype.ROGUE) {
            resource = maxResource;
        }
        resetBattleFlags();
    }

    public void regenAfterRound() {
        int hpRegen = getHpRegenBonus();
        if (hpRegen > 0 && hp < maxHp) {
            int before = hp;
            heal(hpRegen);
            System.out.println("You recover +" + (hp - before) + " HP from your gear.");
        }
        if (archetype == Archetype.MAGE && resource < maxResource) {
            int regen = MAGE_MANA_REGEN + getManaRegenBonus();
            int before = resource;
            resource = Math.min(maxResource, resource + regen);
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

    public void giveGurgStarterGifts() {
        switch (archetype) {
            case KNIGHT:
                equipToTarget(EquipTarget.SHIELD, Item.SCUFFED_HAUBERG.getName());
                System.out.println("Gurg tosses you a Scuffed Hauberk.");
                System.out.println("\"This is a shield now. Any armor works as a shield if you squint.");
                System.out.println("Don't think too hard about it.\"");
                break;
            case ROGUE:
                equipToTarget(EquipTarget.MAIN_WEAPON, Item.RUSTY_SIDE_SWORD.getName());
                equipToTarget(EquipTarget.OFF_WEAPON, Item.VENOM_DAGGER.getName());
                System.out.println("Gurg hands you a Rusty Side Sword and a Venom Dagger.");
                System.out.println("\"Stab with the big one, poke with the little one.");
                System.out.println("The little one makes folks feel unwell.\"");
                break;
            case MAGE:
                equipToTarget(EquipTarget.CHARM1, Item.CHANNELING_CHARM.getName());
                System.out.println("Gurg gives you a Channeling Charm.");
                System.out.println("\"Hold this and think channel-y thoughts. I'll hold your snacks.\"");
                break;
            default:
                break;
        }
    }

    public void printSheet() {
        System.out.println();
        System.out.println("--- Character Sheet ---");
        System.out.println("Name:      " + name);
        System.out.println("Archetype: " + archetype.getDisplayName());
        System.out.println("Gold:      " + gold);
        System.out.println("HP:        " + hp + "/" + maxHp);
        System.out.println("Attack:    " + attack + " (base " + baseAttack + ")");
        System.out.println("Defense:   " + defense + " (base " + baseDefense + ")");
        String label = getResourceLabel();
        if (!label.isEmpty()) {
            String regenNote = archetype == Archetype.MAGE
                    ? "  [regen " + (MAGE_MANA_REGEN + getManaRegenBonus()) + "/round]" : "";
            System.out.println(label + ":     " + resource + "/" + maxResource + regenNote);
        }
        printEquipSlots();
        System.out.println("Consumables (" + consumables.size() + "/" + MAX_CARRIED_CONSUMABLES + "): "
                + formatList(consumables));
        if (!stash.isEmpty()) {
            System.out.println("Gurg carries: " + formatList(stash));
        }
        System.out.println("-----------------------");
    }

    private void printEquipSlots() {
        System.out.println("Weapon:    " + formatEquipped(equippedWeapon));
        System.out.println("Armor:     " + formatEquipped(equippedArmor));
        if (archetype == Archetype.KNIGHT) {
            System.out.println("Shield:    " + formatEquipped(equippedShield, true));
        }
        if (archetype == Archetype.ROGUE) {
            System.out.println("Off-hand:  " + formatEquipped(equippedOffWeapon));
        }
        if (archetype == Archetype.MAGE) {
            System.out.println("Charm 1:   " + formatEquipped(equippedCharm));
            System.out.println("Charm 2:   " + formatEquipped(equippedCharm2));
        } else {
            System.out.println("Charm:     " + formatEquipped(equippedCharm));
        }
    }

    private String formatEquipped(String itemName) {
        return formatEquipped(itemName, false);
    }

    private String formatEquipped(String itemName, boolean shieldSlot) {
        if (itemName == null) {
            return "(none)";
        }
        Item item = Item.find(itemName);
        if (item == null) {
            return shieldSlot ? "Shield (" + itemName + ")" : itemName;
        }
        String prefix = shieldSlot ? "Shield (" + item.getName() + ")" : item.getName();
        return prefix + " — " + item.describeBonuses(archetype);
    }

    private String formatList(ArrayList<String> list) {
        if (list.isEmpty()) {
            return "(empty)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
