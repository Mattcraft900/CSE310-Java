import java.util.ArrayList;
import java.util.Scanner;

/**
 * Adds a consumable to the player's belt, prompting to swap if already full.
 */
public class ConsumablePickup {
    public static boolean offer(Player player, Scanner input, String itemName) {
        return offer(player, input, itemName, null);
    }

    /**
     * @param pickupMessage optional line printed before handling (e.g. loot flavor)
     * @return true if the item ended up on the belt
     */
    public static boolean offer(Player player, Scanner input, String itemName, String pickupMessage) {
        if (pickupMessage != null && !pickupMessage.isEmpty()) {
            System.out.println(pickupMessage);
        }

        Item item = Item.find(itemName);
        if (item == null || !item.isConsumable()) {
            return false;
        }

        if (player.canAddConsumable()) {
            player.addConsumable(item.getName());
            return true;
        }

        return offerSwap(player, input, item);
    }

    private static boolean offerSwap(Player player, Scanner input, Item item) {
        ArrayList<String> carried = player.getConsumables();
        System.out.println("Your belt is full. Swap one out for " + item.getName() + "?");
        for (int i = 0; i < carried.size(); i++) {
            Item slotItem = Item.find(carried.get(i));
            String desc = slotItem != null ? slotItem.describeBonuses(player.getArchetype()) : "";
            System.out.println((i + 1) + ". Replace " + carried.get(i)
                    + (desc.isEmpty() ? "" : " — " + desc));
        }
        System.out.println((carried.size() + 1) + ". Leave " + item.getName() + " behind");
        System.out.print("Choose: ");

        if (!input.hasNextLine()) {
            System.out.println("You stick with what you have.");
            return false;
        }

        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n == carried.size() + 1) {
                System.out.println("You leave the " + item.getName() + " behind.");
                return false;
            }
            if (n >= 1 && n <= carried.size()) {
                String dropped = player.swapConsumable(n - 1, item.getName());
                if (dropped != null) {
                    System.out.println("You drop " + dropped + " and tuck " + item.getName() + " onto your belt.");
                    return true;
                }
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }

        System.out.println("Invalid choice — leaving it behind.");
        return false;
    }
}
