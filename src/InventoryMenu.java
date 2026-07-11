import java.util.ArrayList;
import java.util.Scanner;

/**
 * Inventory screen: view equipment, stash, consumables; equip or unequip gear.
 */
public class InventoryMenu {
    public static void open(Player player, Scanner input) {
        boolean inMenu = true;
        while (inMenu) {
            printView(player);
            System.out.println();
            System.out.println("1. Equip from Gurg's sack");
            System.out.println("2. Unequip item");
            System.out.println("3. Leave");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                return;
            }
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                equipFromStash(player, input);
            } else if (choice.equals("2")) {
                unequipItem(player, input);
            } else if (choice.equals("3")) {
                inMenu = false;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void printView(Player player) {
        System.out.println();
        System.out.println("=== Inventory (Gurg's Sack Service) ===");
        System.out.println("Gold: " + player.getGold());
        System.out.println("Stats: ATK " + player.getAttack()
                + " (base " + player.getBaseAttack()
                + (player.getEquipmentAttackBonus() > 0 ? " +" + player.getEquipmentAttackBonus() : "") + ")"
                + "  DEF " + player.getDefense()
                + " (base " + player.getBaseDefense()
                + (player.getEquipmentDefenseBonus() > 0 ? " +" + player.getEquipmentDefenseBonus() : "") + ")"
                + "  max HP " + player.getMaxHp()
                + " (base " + player.getBaseMaxHp()
                + (player.getEquipmentMaxHpBonus() > 0 ? " +" + player.getEquipmentMaxHpBonus() : "") + ")");
        if (player.getArchetype() == Player.Archetype.MAGE) {
            System.out.println("Mana regen: " + (Player.MAGE_MANA_REGEN + player.getManaRegenBonus()) + "/round");
        }
        System.out.println();
        printSlot("Weapon", player.getEquippedWeapon(), player, false);
        printSlot("Armor", player.getEquippedArmor(), player, false);
        if (player.getArchetype() == Player.Archetype.KNIGHT) {
            printSlot("Shield", player.getEquippedShield(), player, true);
        }
        if (player.getArchetype() == Player.Archetype.ROGUE) {
            printSlot("Off-hand", player.getEquippedOffWeapon(), player, false);
        }
        if (player.getArchetype() == Player.Archetype.MAGE) {
            printSlot("Charm 1", player.getEquippedCharm(), player, false);
            printSlot("Charm 2", player.getEquippedCharm2(), player, false);
        } else {
            printSlot("Charm", player.getEquippedCharm(), player, false);
        }
        System.out.println();
        System.out.println("Consumables (" + player.getConsumables().size()
                + "/" + Player.MAX_CARRIED_CONSUMABLES + "): "
                + formatNames(player.getConsumables()));
        System.out.println("Gurg's sack: " + formatNames(player.getStash()));
    }

    private static void printSlot(String label, String itemName, Player player, boolean shieldSlot) {
        System.out.print(label + ": ");
        if (itemName == null) {
            System.out.println("(none)");
            return;
        }
        Item item = Item.find(itemName);
        if (item == null) {
            System.out.println(shieldSlot ? "Shield (" + itemName + ")" : itemName);
            return;
        }
        String prefix = shieldSlot ? "Shield (" + item.getName() + ")" : item.getName();
        System.out.println(prefix + " — " + item.describeBonuses(player.getArchetype()));
    }

    private static String formatNames(ArrayList<String> names) {
        if (names.isEmpty()) {
            return "(empty)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            sb.append(names.get(i));
            if (i < names.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private static void equipFromStash(Player player, Scanner input) {
        ArrayList<String> stash = player.getStash();
        if (stash.isEmpty()) {
            System.out.println("Gurg's sack is empty.");
            return;
        }

        System.out.println();
        System.out.println("Equip what?");
        for (int i = 0; i < stash.size(); i++) {
            Item item = Item.find(stash.get(i));
            String desc = item != null ? item.describeBonuses(player.getArchetype()) : "";
            System.out.println((i + 1) + ". " + stash.get(i) + (desc.isEmpty() ? "" : " — " + desc));
        }
        System.out.println((stash.size() + 1) + ". Cancel");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == stash.size() + 1) {
                return;
            }
            if (n >= 1 && n <= stash.size()) {
                String itemName = stash.get(n - 1);
                Item item = Item.find(itemName);
                if (item == null) {
                    System.out.println("Unknown item.");
                    return;
                }
                Player.EquipTarget target = pickEquipTarget(player, item, input);
                if (target != null) {
                    player.equipFromStash(itemName, target);
                }
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
        }
    }

    private static Player.EquipTarget pickEquipTarget(Player player, Item item, Scanner input) {
        ArrayList<Player.EquipTarget> options = new ArrayList<>();
        if (player.canEquipToTarget(item, Player.EquipTarget.MAIN_WEAPON)) {
            options.add(Player.EquipTarget.MAIN_WEAPON);
        }
        if (player.canEquipToTarget(item, Player.EquipTarget.OFF_WEAPON)) {
            options.add(Player.EquipTarget.OFF_WEAPON);
        }
        if (player.canEquipToTarget(item, Player.EquipTarget.BODY_ARMOR)) {
            options.add(Player.EquipTarget.BODY_ARMOR);
        }
        if (player.canEquipToTarget(item, Player.EquipTarget.SHIELD)) {
            options.add(Player.EquipTarget.SHIELD);
        }
        if (player.canEquipToTarget(item, Player.EquipTarget.CHARM1)) {
            options.add(Player.EquipTarget.CHARM1);
        }
        if (player.canEquipToTarget(item, Player.EquipTarget.CHARM2)) {
            options.add(Player.EquipTarget.CHARM2);
        }

        if (options.isEmpty()) {
            System.out.println("That item cannot be equipped for your class.");
            return null;
        }
        if (options.size() == 1) {
            return options.get(0);
        }

        System.out.println("Equip to which slot?");
        for (int i = 0; i < options.size(); i++) {
            Player.EquipTarget target = options.get(i);
            String current = player.getEquipped(target);
            String label = slotLabel(target, current);
            System.out.println((i + 1) + ". " + label);
        }
        System.out.println((options.size() + 1) + ". Cancel");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return null;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == options.size() + 1) {
                return null;
            }
            if (n >= 1 && n <= options.size()) {
                return options.get(n - 1);
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        System.out.println("Invalid choice.");
        return null;
    }

    private static String slotLabel(Player.EquipTarget target, String current) {
        switch (target) {
            case MAIN_WEAPON:
                return "Main weapon" + (current != null ? " (replaces " + current + ")" : "");
            case OFF_WEAPON:
                return "Off-hand" + (current != null ? " (replaces " + current + ")" : "");
            case BODY_ARMOR:
                return "Body armor" + (current != null ? " (replaces " + current + ")" : "");
            case SHIELD:
                return "Shield" + (current != null ? " (replaces Shield (" + current + "))" : "");
            case CHARM1:
                return "Charm 1" + (current != null ? " (replaces " + current + ")" : "");
            case CHARM2:
                return "Charm 2" + (current != null ? " (replaces " + current + ")" : "");
            default:
                return target.name();
        }
    }

    private static void unequipItem(Player player, Scanner input) {
        ArrayList<Player.EquipTarget> slots = new ArrayList<>();
        if (player.getEquipped(Player.EquipTarget.MAIN_WEAPON) != null) {
            slots.add(Player.EquipTarget.MAIN_WEAPON);
        }
        if (player.getEquipped(Player.EquipTarget.OFF_WEAPON) != null) {
            slots.add(Player.EquipTarget.OFF_WEAPON);
        }
        if (player.getEquipped(Player.EquipTarget.BODY_ARMOR) != null) {
            slots.add(Player.EquipTarget.BODY_ARMOR);
        }
        if (player.getEquipped(Player.EquipTarget.SHIELD) != null) {
            slots.add(Player.EquipTarget.SHIELD);
        }
        if (player.getEquipped(Player.EquipTarget.CHARM1) != null) {
            slots.add(Player.EquipTarget.CHARM1);
        }
        if (player.getEquipped(Player.EquipTarget.CHARM2) != null) {
            slots.add(Player.EquipTarget.CHARM2);
        }

        if (slots.isEmpty()) {
            System.out.println("Nothing equipped to remove.");
            return;
        }

        System.out.println();
        System.out.println("Unequip which slot?");
        for (int i = 0; i < slots.size(); i++) {
            Player.EquipTarget target = slots.get(i);
            System.out.println((i + 1) + ". " + player.formatSlotLabel(target, player.getEquipped(target)));
        }
        System.out.println((slots.size() + 1) + ". Cancel");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == slots.size() + 1) {
                return;
            }
            if (n >= 1 && n <= slots.size()) {
                if (player.unequipTarget(slots.get(n - 1))) {
                    System.out.println("Item stowed in Gurg's sack.");
                }
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
        }
    }
}
