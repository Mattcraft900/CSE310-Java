import java.util.ArrayList;
import java.util.Scanner;

/**
 * Village equipment shop: buy gear and consumables, sell junk and old equipment.
 */
public class Shop {
    public static void visit(Player player, Scanner input) {
        boolean shopping = true;
        while (shopping) {
            System.out.println();
            System.out.println("=== Village Equipment Shop ===");
            System.out.println("Your gold: " + player.getGold());
            System.out.println("1. Buy equipment");
            System.out.println("2. Buy consumables");
            System.out.println("3. Sell item");
            System.out.println("4. Leave");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                return;
            }
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                buyEquipment(player, input);
            } else if (choice.equals("2")) {
                buyConsumables(player, input);
            } else if (choice.equals("3")) {
                sellItem(player, input);
            } else if (choice.equals("4")) {
                shopping = false;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void buyEquipment(Player player, Scanner input) {
        ArrayList<Item> stock = Item.getShopEquipment();
        System.out.println();
        System.out.println("--- Equipment ---");
        for (int i = 0; i < stock.size(); i++) {
            Item item = stock.get(i);
            System.out.println((i + 1) + ". " + item.getName() + " — "
                    + item.describeBonuses(player.getArchetype()) + " — " + item.getBuyPrice() + "g");
        }
        System.out.println((stock.size() + 1) + ". Back");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == stock.size() + 1) {
                return;
            }
            if (n >= 1 && n <= stock.size()) {
                purchaseEquipment(player, stock.get(n - 1), input);
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
        }
    }

    private static void purchaseEquipment(Player player, Item item, Scanner input) {
        if (!player.spendGold(item.getBuyPrice())) {
            System.out.println("Not enough gold. Need " + item.getBuyPrice() + "g.");
            return;
        }

        Player.EquipTarget target = pickPurchaseTarget(player, item, input);
        if (target == null) {
            player.addGold(item.getBuyPrice());
            System.out.println("Purchase cancelled.");
            return;
        }

        String previous = player.getEquipped(target);
        player.equipToTarget(target, item.getName());
        if (previous != null) {
            player.addToStash(previous);
            System.out.println("Your old " + previous + " goes into Gurg's sack.");
        }
        System.out.println("Purchased and equipped " + player.formatSlotLabel(target, item.getName()) + ".");
    }

    private static Player.EquipTarget pickPurchaseTarget(Player player, Item item, Scanner input) {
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
            System.out.println("Your class cannot equip that item.");
            return null;
        }
        if (options.size() == 1) {
            return options.get(0);
        }

        System.out.println("Equip to which slot?");
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + slotLabel(options.get(i)));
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

    private static String slotLabel(Player.EquipTarget target) {
        switch (target) {
            case MAIN_WEAPON:
                return "Main weapon";
            case OFF_WEAPON:
                return "Off-hand";
            case BODY_ARMOR:
                return "Body armor";
            case SHIELD:
                return "Shield (any armor, half DEF)";
            case CHARM1:
                return "Charm 1";
            case CHARM2:
                return "Charm 2";
            default:
                return target.name();
        }
    }

    private static void buyConsumables(Player player, Scanner input) {
        ArrayList<Item> stock = Item.getShopConsumables();
        System.out.println();
        System.out.println("--- Consumables (max " + Player.MAX_CARRIED_CONSUMABLES + " on your belt) ---");
        for (int i = 0; i < stock.size(); i++) {
            Item item = stock.get(i);
            System.out.println((i + 1) + ". " + item.getName() + " — "
                    + item.describeBonuses(player.getArchetype()) + " — " + item.getBuyPrice() + "g");
        }
        System.out.println((stock.size() + 1) + ". Back");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == stock.size() + 1) {
                return;
            }
            if (n >= 1 && n <= stock.size()) {
                Item item = stock.get(n - 1);
                if (!player.spendGold(item.getBuyPrice())) {
                    System.out.println("Not enough gold. Need " + item.getBuyPrice() + "g.");
                    return;
                }
                if (ConsumablePickup.offer(player, input, item.getName())) {
                    System.out.println("Bought " + item.getName() + ".");
                } else {
                    player.addGold(item.getBuyPrice());
                    System.out.println("Purchase cancelled — gold refunded.");
                }
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
        }
    }

    private static void sellItem(Player player, Scanner input) {
        ArrayList<String> sellable = new ArrayList<>();
        addSellable(sellable, player.getEquippedWeapon());
        addSellable(sellable, player.getEquippedOffWeapon());
        addSellable(sellable, player.getEquippedArmor());
        addSellable(sellable, player.getEquippedShield());
        addSellable(sellable, player.getEquippedCharm());
        addSellable(sellable, player.getEquippedCharm2());
        for (String name : player.getStash()) {
            addSellable(sellable, name);
        }
        for (String name : player.getConsumables()) {
            addSellable(sellable, name);
        }

        if (sellable.isEmpty()) {
            System.out.println("Nothing to sell.");
            return;
        }

        System.out.println();
        System.out.println("--- Sell ---");
        for (int i = 0; i < sellable.size(); i++) {
            Item item = Item.find(sellable.get(i));
            int price = item != null ? item.getSellPrice() : 0;
            System.out.println((i + 1) + ". " + sellable.get(i) + " — " + price + "g");
        }
        System.out.println((sellable.size() + 1) + ". Back");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            return;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == sellable.size() + 1) {
                return;
            }
            if (n >= 1 && n <= sellable.size()) {
                completeSale(player, sellable.get(n - 1));
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
        }
    }

    private static void addSellable(ArrayList<String> list, String itemName) {
        if (itemName == null) {
            return;
        }
        Item item = Item.find(itemName);
        if (item != null && item.getSellPrice() > 0) {
            list.add(item.getName());
        }
    }

    private static void completeSale(Player player, String itemName) {
        Item item = Item.find(itemName);
        if (item == null || item.getSellPrice() <= 0) {
            System.out.println("That can't be sold here.");
            return;
        }

        if (unequipIfEquipped(player, itemName)) {
            player.removeFromStash(itemName);
        } else if (player.getStash().contains(itemName)) {
            player.removeFromStash(itemName);
        } else {
            ArrayList<String> consumables = player.getConsumables();
            boolean removed = false;
            for (int i = 0; i < consumables.size(); i++) {
                if (consumables.get(i).equalsIgnoreCase(itemName)) {
                    consumables.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                System.out.println("You don't have that item.");
                return;
            }
        }

        player.addGold(item.getSellPrice());
        System.out.println("Sold " + item.getName() + " for " + item.getSellPrice() + "g.");
    }

    private static boolean unequipIfEquipped(Player player, String itemName) {
        if (itemName.equals(player.getEquippedWeapon())) {
            player.unequipTarget(Player.EquipTarget.MAIN_WEAPON);
            return true;
        }
        if (itemName.equals(player.getEquippedOffWeapon())) {
            player.unequipTarget(Player.EquipTarget.OFF_WEAPON);
            return true;
        }
        if (itemName.equals(player.getEquippedArmor())) {
            player.unequipTarget(Player.EquipTarget.BODY_ARMOR);
            return true;
        }
        if (itemName.equals(player.getEquippedShield())) {
            player.unequipTarget(Player.EquipTarget.SHIELD);
            return true;
        }
        if (itemName.equals(player.getEquippedCharm())) {
            player.unequipTarget(Player.EquipTarget.CHARM1);
            return true;
        }
        if (itemName.equals(player.getEquippedCharm2())) {
            player.unequipTarget(Player.EquipTarget.CHARM2);
            return true;
        }
        return false;
    }
}
