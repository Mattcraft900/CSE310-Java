# Witch Text (Text-based RPG game)

Witch Text is a silly, imbalanced text-based role-playing game with character creation, battles, and a storyline. The name is a loose pun on "rich text." Expect generic fantasy schlock — villages, goblins, caves, and a MacGuffin — not a witch-hunting plot.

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
2. Read each scene, pick numbered choices, and fight turn-based battles (Attack, Defend, Potion, Special).
3. Save when prompted (writes `data/savegame.txt`), or use **Load Game** later to resume.
4. Use **Practice Arena** to spar any enemy with a fresh fighter — handy for testing class matchups.

### Archetypes and resources

* **Knight** — high HP, no resource bar. Shield Bash costs HP and ignores enemy armor.
* **Mage** — Mana (regenerates each round, persists between fights). Firebolt costs Mana.
* **Rogue** — Stamina (smaller pool, slower regen, **refills every fight**). Backstab costs Stamina.

Some enemies soft-favor a style (Armored Brute → Knight, Angry Imp → Mage, Regen Skulk → Rogue) but all three archetypes can win with Defend, potions, and good timing.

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
* [ ] Deeper inventory / equipment / shop system
* [ ] Richer character creation (stat allocation, starting gear)
* [ ] Further balance pass across Knight / Mage / Rogue matchups
