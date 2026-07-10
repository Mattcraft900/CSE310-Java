/**
 * A simple enemy with a name and stats.
 */
public class Enemy extends Character {
    public Enemy(String name, int maxHp, int attack, int defense) {
        super(name, maxHp, attack, defense);
    }

    /** Factory helpers for story encounters. */
    public static Enemy goblin() {
        return new Enemy("Goblin", 18, 6, 1);
    }

    public static Enemy bandit() {
        return new Enemy("Bandit", 22, 7, 2);
    }

    public static Enemy caveSpider() {
        return new Enemy("Cave Spider", 20, 8, 1);
    }

    public static Enemy darkKnight() {
        return new Enemy("Dark Knight of Mild Inconvenience", 38, 9, 3);
    }
}
