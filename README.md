# Witch Text (Text-based RPG game)

Witch Text is a silly, imbalanced text-based role-playing game with character creation, battles, equipment, a shop, and a storyline. The name is a loose pun on "rich text." Expect generic fantasy schlock — villages, goblins, caves, and a MacGuffin — not a witch-hunting plot.

## Instructions for Build and Use

Steps to build and/or run the software:

1. Install OpenJDK 26 (or another modern JDK) and ensure `javac` / `java` are on your PATH.
2. From the project root, compile every source file:
   ```
   javac -d out src/*.java
   ```
3. Run the game (working directory must be the project root so `data/` saves resolve correctly):
   ```
   java -cp out Game
   ```

On Windows PowerShell you can use the same commands.

Instructions for using the software:

1. Choose **New Game** from the main menu, enter a name, and pick an archetype (Knight / Mage / Rogue).
2. In the village, visit the **equipment shop** (optional), then head into the forest.
3. Win the **first goblin fight** — Gurg joins as your porter, gives class starter gear, and unlocks inventory management.
4. Fight turn-based battles (Attack, Defend, Use item, Special). Rogues with an off-hand also get **Twin Strike**. Items cost a full turn.
5. Between scenes, **Manage inventory** to equip gear from Gurg's sack.
6. Save when prompted (writes `data/savegame.txt`), or use **Load Game** later to resume.
7. Use **Practice Arena** to spar without gear — handy for testing class matchups.

### Archetypes and resources

* **Knight** — high HP, no resource bar. Shield Bash costs HP and ignores enemy armor.
* **Mage** — Mana (regenerates each round, persists between fights). Firebolt costs Mana. Baseline **3 mana regen/round** with Gurg's Channeling Charm (+2 innate + 1 charm).
* **Rogue** — Stamina (smaller pool, slower regen, **refills every fight**). Backstab costs Stamina. **Twin Strike** (2 Stamina) hits with main hand then off-hand.

Some enemies soft-favor a style (Armored Brute → Knight, Angry Imp → Mage, Regen Skulk → Rogue) but all three archetypes can win with Defend, consumables, and good timing.

### Gold, shop, and equipment

* You start with **25 gold**. Battles award gold on victory.
* The **village shop** sells weapons, armor, charms, and consumables (including **Parrying Dagger** and **Apprentice Robes**).
* Equipment has a **base bonus** anyone can use, plus an extra **affinity bonus** when it matches your archetype.
* **Dual equip slots** reinforce class identity:
  * **Knight** — armor + **shield** (any armor in the shield slot applies **half DEF**; UI shows `Shield (Item Name)`)
  * **Rogue** — main weapon + **off-hand** (off-hand adds **no passive ATK**; effects and Twin Strike only)
  * **Mage** — **charm 1** + **charm 2** (both apply full bonuses)
* Everyone also has weapon, armor, and at least one charm slot as usual.
* Swapped gear goes into Gurg's sack (unlimited storage).
* **Gurg** the goblin porter joins after the first forest fight. He carries all equipment.
* You keep at most **3 consumables** on your belt. If it's full when you find or buy one, you can **swap** an item out or leave the new one behind.

### Gurg starter gifts (after first goblin fight)

| Archetype | Gift |
|-----------|------|
| Knight | Scuffed Hauberk → auto-equipped to **shield** slot |
| Rogue | Rusty Side Sword (main) + Venom Dagger (off-hand, poison on attack) |
| Mage | Channeling Charm (+1 mana regen) |

### Rogue off-hand utilities

* **Venom Dagger** (Gurg gift) — poison on Attack (and Twin Strike hit 2): 3 damage/turn for 3 turns.
* **Parrying Dagger** (shop, ~10g) — while off-hand equipped, **Defend** reflects 33% of damage taken back.

### Charms philosophy

Charms are designed to be useful on any class, with stronger payoff when affinity matches. The Mage's Gurg gift is a deliberate +1 mana regen tutorial exception. **Shiny Rock** is a zero-stat trophy charm.

### Consumables

* Using an item **costs your turn** (like Attack or Defend).
* **Shop:** Potion (heal 18), Throwing Knife (8 raw damage), Scroll of Mist (negate next hit).
* **Loot-only** (rare ~20% encounter drops — sellable, not buyable): Brute's Brew, Imp Ash, Skulk Salve, Spider Venom Flask (poison).
* Encounters never require a specific consumable; they're for difficulty curve and player choice, not puzzle gating.

### Where items come from

| Item | Shop | Encounter / other |
|------|------|-------------------|
| Standard weapons & Leather Vest | Yes | — |
| Plated Gorget, Quilted Coat, Woundwick Charm, Silver Staff, Spiked Buckler | Yes | Also drops on matching path (gorget/brute, coat/spider, charm/skulk, staff/imp) |
| Dented Pauldron, Imp Essence, Sticky Residue | Yes | Also drops on matching fork path |
| Scroll of Mist | Yes | Bandit (rushed path) |
| Brute's Brew, Imp Ash, Skulk Salve, Spider Venom Flask | — | ~20% chance on matching fork / cave fight |
| Gurg starter gifts, Shiny Rock | — | Gurg join / !rushed trail only |

### Story flow (campaign)

1. **Village** — elder supplies, rush the forest, tavern meal, or **equipment shop**.
2. **Forest** — **Goblin fight first** (Gurg joins + starter gifts); optional Bandit if you rushed (Potion + Scroll of Mist); **Shiny Rock** on the trail if you did **not** rush; then a **3-way fork**:
   * Short path → Armored Brute (Dented Pauldron, Plated Gorget; rare Brute's Brew)
   * Middle path → Angry Imp (Imp Essence, Silver Staff; rare Imp Ash)
   * Long path → Regen Skulk (Sticky Residue, Woundwick Charm; rare Skulk Salve)
3. **Cave** — crystal choice, Cave Spider fight (Quilted Coat; rare Spider Venom Flask), Dark Knight boss.

Equip fork loot from **Manage inventory** after the fight. Equip **Shiny Rock** in a charm slot for a small victory easter egg. It sells for 5g at the shop.

## Development Environment

To recreate the development environment, you need the following software and/or libraries with the specified versions:

* OpenJDK 26
* VSCode w/ Microsoft's Extension Pack for Java

## Useful Websites to Learn More

I found these websites useful in developing this software:

* [Cursor](https://cursor.com/dashboard)/[Claude AI](https://claude.ai/)
* [Oracle Java Documentation](https://docs.oracle.com/en/java/)
* [Java Collections Framework overview](https://docs.oracle.com/javase/tutorial/collections/index.html)

## Future Work

The following items I plan to fix, improve, and/or add to this project in the future:

* [ ] More areas and dungeon structure beyond the vertical slice
* [ ] Conditional equipment bonuses (after Defend, vs wounded foes, etc.)
* [ ] Proc-based charms (defense shred, etc.)
* [ ] Richer character creation (stat allocation, starting gear)
* [ ] Combat dialogue — Gurg explaining mechanics during the goblin fight
* [ ] Balance pass across Knight / Mage / Rogue matchups — after major systems are in, not before
