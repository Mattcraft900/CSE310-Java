/**
 * Shared combatant stats for players and enemies.
 *
 * Java quirk: this is a base class. Player and Enemy extend it so they inherit
 * fields and methods without copying them. "protected" means subclasses can see
 * these members, but unrelated classes cannot.
 */
public class Character {
    protected String name;
    protected int maxHp;
    protected int hp;
    protected int attack;
    protected int defense;
    protected boolean defending;

    public Character(String name, int maxHp, int attack, int defense) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.defending = false;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    public boolean isDefending() {
        return defending;
    }

    /**
     * Apply damage after defense (and optional defend stance).
     * Returns the actual damage dealt.
     */
    public int takeDamage(int rawDamage) {
        int mitigated = Math.max(1, rawDamage - defense);
        if (defending) {
            mitigated = Math.max(1, mitigated / 2);
            defending = false;
        }
        hp = Math.max(0, hp - mitigated);
        return mitigated;
    }

    /**
     * Damage that ignores defense and defend stance (e.g. Knight Shield Bash).
     */
    public int takeRawDamage(int amount) {
        int dealt = Math.max(1, amount);
        hp = Math.max(0, hp - dealt);
        defending = false;
        return dealt;
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public void setName(String name) {
        this.name = name;
    }
}
