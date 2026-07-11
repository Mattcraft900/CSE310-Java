import java.util.ArrayList;
import java.util.HashMap;

/**
 * Item catalog: equipment, consumables, and charms.
 * Affinity bonuses apply when the wearer's archetype matches.
 */
public class Item {
    public enum Type {
        WEAPON, ARMOR, CHARM, CONSUMABLE, JUNK
    }

    public enum Slot {
        WEAPON, ARMOR, CHARM, NONE
    }

    public enum ConsumableEffect {
        NONE,
        HEAL_18,
        DAMAGE_8_RAW
    }

    private static final HashMap<String, Item> BY_NAME = new HashMap<>();

    private final String name;
    private final Type type;
    private final Slot slot;
    private final int baseAttack;
    private final int baseDefense;
    private final int baseMaxHp;
    private final int affinityAttack;
    private final int affinityDefense;
    private final int affinityMaxHp;
    private final Player.Archetype affinity;
    private final int buyPrice;
    private final int sellPrice;
    private final boolean soldInShop;
    private final ConsumableEffect consumableEffect;
    private final int manaRegenBonus;
    private final int poisonDamage;
    private final int poisonTurns;
    private final int parryReflectPercent;
    private final boolean trophy;

    private Item(String name, Type type, Slot slot,
                 int baseAttack, int baseDefense, int baseMaxHp,
                 int affinityAttack, int affinityDefense, int affinityMaxHp,
                 Player.Archetype affinity,
                 int buyPrice, int sellPrice, boolean soldInShop,
                 ConsumableEffect consumableEffect,
                 int manaRegenBonus, int poisonDamage, int poisonTurns,
                 int parryReflectPercent, boolean trophy) {
        this.name = name;
        this.type = type;
        this.slot = slot;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.baseMaxHp = baseMaxHp;
        this.affinityAttack = affinityAttack;
        this.affinityDefense = affinityDefense;
        this.affinityMaxHp = affinityMaxHp;
        this.affinity = affinity;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.soldInShop = soldInShop;
        this.consumableEffect = consumableEffect;
        this.manaRegenBonus = manaRegenBonus;
        this.poisonDamage = poisonDamage;
        this.poisonTurns = poisonTurns;
        this.parryReflectPercent = parryReflectPercent;
        this.trophy = trophy;
        BY_NAME.put(name.toLowerCase(), this);
    }

    // --- Shop equipment ---
    public static final Item RUSTY_SWORD = register("Rusty Sword", Type.WEAPON, Slot.WEAPON,
            2, 0, 0, 1, 0, 0, Player.Archetype.KNIGHT, 12, 6, true);
    public static final Item OAK_STAFF = register("Oak Staff", Type.WEAPON, Slot.WEAPON,
            2, 0, 0, 1, 0, 0, Player.Archetype.MAGE, 12, 6, true);
    public static final Item SNEAKY_DAGGER = register("Sneaky Dagger", Type.WEAPON, Slot.WEAPON,
            2, 0, 0, 1, 0, 0, Player.Archetype.ROGUE, 12, 6, true);
    public static final Item LEATHER_VEST = register("Leather Vest", Type.ARMOR, Slot.ARMOR,
            0, 2, 0, 0, 0, 0, null, 10, 5, true);
    public static final Item CHAIN_SHIRT = register("Chain Shirt", Type.ARMOR, Slot.ARMOR,
            0, 2, 5, 0, 1, 0, Player.Archetype.KNIGHT, 18, 9, true);
    public static final Item LUCKY_CHARM = register("Lucky Charm", Type.CHARM, Slot.CHARM,
            0, 0, 3, 1, 0, 0, Player.Archetype.ROGUE, 14, 7, true);
    public static final Item PARRYING_DAGGER = registerEffects("Parrying Dagger", Type.WEAPON, Slot.WEAPON,
            1, 0, 0, 0, 0, 0, null, 10, 5, true,
            0, 0, 0, 33, false);
    public static final Item APPRENTICE_ROBES = registerEffects("Apprentice Robes", Type.ARMOR, Slot.ARMOR,
            0, 1, 0, 0, 0, 0, Player.Archetype.MAGE, 16, 8, true,
            1, 0, 0, 0, false);

    // --- Gurg gifts ---
    public static final Item SCUFFED_HAUBERG = register("Scuffed Hauberk", Type.ARMOR, Slot.ARMOR,
            0, 2, 0, 0, 0, 0, null, 0, 3, false);
    public static final Item RUSTY_SIDE_SWORD = register("Rusty Side Sword", Type.WEAPON, Slot.WEAPON,
            2, 0, 0, 0, 0, 0, null, 0, 3, false);
    public static final Item VENOM_DAGGER = registerEffects("Venom Dagger", Type.WEAPON, Slot.WEAPON,
            0, 0, 0, 0, 0, 0, null, 0, 3, false,
            0, 3, 3, 0, false);
    public static final Item CHANNELING_CHARM = registerEffects("Channeling Charm", Type.CHARM, Slot.CHARM,
            0, 0, 0, 0, 0, 0, Player.Archetype.MAGE, 0, 4, false,
            1, 0, 0, 0, false);

    // --- Path loot ---
    public static final Item DENTED_PAULDRON = register("Dented Pauldron", Type.ARMOR, Slot.ARMOR,
            0, 1, 0, 0, 1, 0, Player.Archetype.KNIGHT, 0, 4, false);
    public static final Item IMP_ESSENCE = register("Imp Essence", Type.CHARM, Slot.CHARM,
            1, 0, 0, 1, 0, 0, Player.Archetype.MAGE, 0, 4, false);
    public static final Item STICKY_RESIDUE = register("Sticky Residue", Type.CHARM, Slot.CHARM,
            0, 1, 0, 0, 1, 0, Player.Archetype.ROGUE, 0, 4, false);

    // --- Consumables ---
    public static final Item POTION = registerConsumable("Potion", ConsumableEffect.HEAL_18, 8);
    public static final Item THROWING_KNIFE = registerConsumable("Throwing Knife", ConsumableEffect.DAMAGE_8_RAW, 6);

    // --- Trophy charm ---
    public static final Item SHINY_ROCK = registerEffects("Shiny Rock", Type.CHARM, Slot.CHARM,
            0, 0, 0, 0, 0, 0, null, 0, 5, false,
            0, 0, 0, 0, true);

    private static Item register(String name, Type type, Slot slot,
                                 int baseAttack, int baseDefense, int baseMaxHp,
                                 int affinityAttack, int affinityDefense, int affinityMaxHp,
                                 Player.Archetype affinity,
                                 int buyPrice, int sellPrice, boolean soldInShop) {
        return registerEffects(name, type, slot, baseAttack, baseDefense, baseMaxHp,
                affinityAttack, affinityDefense, affinityMaxHp, affinity,
                buyPrice, sellPrice, soldInShop, 0, 0, 0, 0, false);
    }

    private static Item registerConsumable(String name, ConsumableEffect effect, int buyPrice) {
        return new Item(name, Type.CONSUMABLE, Slot.NONE,
                0, 0, 0, 0, 0, 0, null,
                buyPrice, 0, true, effect,
                0, 0, 0, 0, false);
    }

    private static Item registerEffects(String name, Type type, Slot slot,
                                        int baseAttack, int baseDefense, int baseMaxHp,
                                        int affinityAttack, int affinityDefense, int affinityMaxHp,
                                        Player.Archetype affinity,
                                        int buyPrice, int sellPrice, boolean soldInShop,
                                        int manaRegenBonus, int poisonDamage, int poisonTurns,
                                        int parryReflectPercent, boolean trophy) {
        return new Item(name, type, slot, baseAttack, baseDefense, baseMaxHp,
                affinityAttack, affinityDefense, affinityMaxHp, affinity,
                buyPrice, sellPrice, soldInShop, ConsumableEffect.NONE,
                manaRegenBonus, poisonDamage, poisonTurns, parryReflectPercent, trophy);
    }

    public static Item find(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return BY_NAME.get(name.toLowerCase());
    }

    public static ArrayList<Item> getShopEquipment() {
        ArrayList<Item> list = new ArrayList<>();
        for (Item item : BY_NAME.values()) {
            if (item.soldInShop && item.type != Type.CONSUMABLE) {
                list.add(item);
            }
        }
        return list;
    }

    public static ArrayList<Item> getShopConsumables() {
        ArrayList<Item> list = new ArrayList<>();
        for (Item item : BY_NAME.values()) {
            if (item.soldInShop && item.type == Type.CONSUMABLE) {
                list.add(item);
            }
        }
        return list;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public Slot getSlot() {
        return slot;
    }

    public int getBuyPrice() {
        return buyPrice;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public boolean isSoldInShop() {
        return soldInShop;
    }

    public ConsumableEffect getConsumableEffect() {
        return consumableEffect;
    }

    public Player.Archetype getAffinity() {
        return affinity;
    }

    public int getManaRegenBonus() {
        return manaRegenBonus;
    }

    public int getPoisonDamage() {
        return poisonDamage;
    }

    public int getPoisonTurns() {
        return poisonTurns;
    }

    public int getParryReflectPercent() {
        return parryReflectPercent;
    }

    public boolean isTrophy() {
        return trophy;
    }

    public boolean isEquipment() {
        return type == Type.WEAPON || type == Type.ARMOR || type == Type.CHARM;
    }

    public boolean isConsumable() {
        return type == Type.CONSUMABLE;
    }

    public boolean isJunk() {
        return type == Type.JUNK;
    }

    public int getAttackBonus(Player.Archetype wearer) {
        int bonus = baseAttack;
        if (affinity != null && affinity == wearer) {
            bonus += affinityAttack;
        }
        return bonus;
    }

    public int getDefenseBonus(Player.Archetype wearer) {
        int bonus = baseDefense;
        if (affinity != null && affinity == wearer) {
            bonus += affinityDefense;
        }
        return bonus;
    }

    public int getMaxHpBonus(Player.Archetype wearer) {
        int bonus = baseMaxHp;
        if (affinity != null && affinity == wearer) {
            bonus += affinityMaxHp;
        }
        return bonus;
    }

    public String describeBonuses(Player.Archetype wearer) {
        StringBuilder sb = new StringBuilder();
        int atk = getAttackBonus(wearer);
        int def = getDefenseBonus(wearer);
        int hp = getMaxHpBonus(wearer);
        if (atk > 0) {
            sb.append("+").append(atk).append(" ATK ");
        }
        if (def > 0) {
            sb.append("+").append(def).append(" DEF ");
        }
        if (hp > 0) {
            sb.append("+").append(hp).append(" max HP ");
        }
        if (manaRegenBonus > 0) {
            sb.append("+").append(manaRegenBonus).append(" Mana regen ");
        }
        if (poisonDamage > 0) {
            sb.append("(poison ").append(poisonDamage).append("/turn, ").append(poisonTurns).append(" turns) ");
        }
        if (parryReflectPercent > 0) {
            sb.append("(parry: reflect ").append(parryReflectPercent).append("% when Defending) ");
        }
        if (affinity != null) {
            sb.append("[").append(affinity.getDisplayName()).append(" affinity] ");
        }
        if (trophy) {
            sb.append("(trophy — no stats, but it sparkles) ");
        }
        if (type == Type.CONSUMABLE) {
            if (consumableEffect == ConsumableEffect.HEAL_18) {
                sb.append("(heal 18 HP, uses turn)");
            } else if (consumableEffect == ConsumableEffect.DAMAGE_8_RAW) {
                sb.append("(8 damage, uses turn)");
            }
        }
        return sb.toString().trim();
    }
}
