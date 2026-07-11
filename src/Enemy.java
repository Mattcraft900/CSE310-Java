/**
 * A combat enemy with stats and a soft class-matchup tag.
 */
public class Enemy extends Character {
    public enum Matchup {
        NEUTRAL,
        ARMORED,
        FRAIL,
        REGEN
    }

    private final Matchup matchup;
    private int poisonTurnsRemaining;
    private int poisonDamagePerTurn;

    public Enemy(String name, int maxHp, int attack, int defense, Matchup matchup) {
        super(name, maxHp, attack, defense);
        this.matchup = matchup;
        this.poisonTurnsRemaining = 0;
        this.poisonDamagePerTurn = 0;
    }

    public Matchup getMatchup() {
        return matchup;
    }

    public String getMatchupHint() {
        switch (matchup) {
            case ARMORED:
                return "This foe looks heavily armored. Normal hits may tickle; armor-piercing helps.";
            case FRAIL:
                return "This foe looks fragile but vicious. Burst it down before it shreds you.";
            case REGEN:
                return "This foe knits wounds while healthy. Drop it below half HP to stop the regen.";
            default:
                return "A straightforward fight. No obvious soft spot.";
        }
    }

    public void applyPoison(int damagePerTurn, int turns) {
        if (turns <= 0 || damagePerTurn <= 0) {
            return;
        }
        poisonDamagePerTurn = Math.max(poisonDamagePerTurn, damagePerTurn);
        poisonTurnsRemaining = Math.max(poisonTurnsRemaining, turns);
    }

    /** Tick poison at start of enemy turn. Returns damage dealt. */
    public int tickPoison() {
        if (poisonTurnsRemaining <= 0) {
            return 0;
        }
        int dealt = Math.max(1, poisonDamagePerTurn);
        hp = Math.max(0, hp - dealt);
        poisonTurnsRemaining--;
        System.out.println(name + " suffers " + dealt + " poison damage!");
        return dealt;
    }

    public int tryRegenTick() {
        if (matchup != Matchup.REGEN) {
            return 0;
        }
        if (hp > maxHp / 2 && hp < maxHp) {
            int before = hp;
            heal(3);
            return hp - before;
        }
        return 0;
    }

    public static Enemy goblin() {
        return new Enemy("Goblin", 18, 6, 1, Matchup.NEUTRAL);
    }

    public static Enemy bandit() {
        return new Enemy("Bandit", 22, 7, 2, Matchup.NEUTRAL);
    }

    public static Enemy caveSpider() {
        return new Enemy("Cave Spider", 20, 8, 1, Matchup.NEUTRAL);
    }

    public static Enemy armoredBrute() {
        return new Enemy("Armored Brute", 28, 7, 6, Matchup.ARMORED);
    }

    public static Enemy angryImp() {
        return new Enemy("Angry Imp", 14, 11, 1, Matchup.FRAIL);
    }

    public static Enemy regenSkulk() {
        return new Enemy("Regen Skulk", 26, 7, 2, Matchup.REGEN);
    }

    public static Enemy darkKnight() {
        return new Enemy("Dark Knight of Mild Inconvenience", 38, 9, 3, Matchup.NEUTRAL);
    }
}
