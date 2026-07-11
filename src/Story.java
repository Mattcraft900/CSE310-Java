import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;

/**
 * Branching story scenes for WitchText.
 *
 * Java quirk: HashMap stores key→value pairs. Here we use String flags
 * ("helped_villager" → "true") so earlier choices can change later scenes.
 * We also read flavor blurbs from data/story.txt to show file input beyond saves.
 */
public class Story {
    private static final int LOOT_CONSUMABLE_CHANCE_PERCENT = 20;

    private static final String[] SILLY_GIVEN_NAMES = {
            "Balthazar", "Archibald", "Decantrius", "Kirkpatrick",
            "Throckmorton", "Octavius", "Machievelli"
    };
    private static final String[] SILLY_PREFIXES = {
            "Old", "Fish", "Bad", "King", "Rock", "Uber", "Mutton", "Glad"
    };
    private static final String[] SILLY_SUFFIXES = {
            "face", "man", "slayer", "field", "maker", "foot", "heimer"
    };

    private final Player player;
    private final Scanner input;
    private final Random rng;
    private final HashMap<String, String> flags;
    private final HashMap<String, String> storyLines;

    public Story(Player player, Scanner input) {
        this.player = player;
        this.input = input;
        this.rng = new Random();
        this.flags = new HashMap<>();
        this.storyLines = loadStoryFile();
    }

    private HashMap<String, String> loadStoryFile() {
        HashMap<String, String> lines = new HashMap<>();
        File file = new File("data/story.txt");
        if (!file.exists()) {
            return lines;
        }
        try (Scanner fileIn = new Scanner(file)) {
            while (fileIn.hasNextLine()) {
                String line = fileIn.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int eq = line.indexOf('=');
                lines.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
        } catch (FileNotFoundException e) {
            System.out.println("(Could not read data/story.txt - using built-in text only.)");
        }
        return lines;
    }

    private void printStoryBlurb(String key) {
        String blurb = storyLines.get(key);
        if (blurb != null) {
            System.out.println("[Chronicle] " + blurb);
        }
    }

    public void setFlag(String key, String value) {
        flags.put(key, value);
    }

    public boolean hasFlag(String key) {
        return "true".equalsIgnoreCase(flags.get(key));
    }

    public HashMap<String, String> getFlags() {
        return flags;
    }

    public void loadFlags(HashMap<String, String> saved) {
        flags.clear();
        flags.putAll(saved);
    }

    public void playFromStart() {
        player.setSceneId("village");
        runLoop();
    }

    public void playFromSavedScene() {
        System.out.println("Resuming at scene: " + player.getSceneId());
        runLoop();
    }

    private void runLoop() {
        boolean playing = true;
        while (playing) {
            String scene = player.getSceneId();
            if (scene.equals("village")) {
                sceneVillage();
            } else if (scene.equals("forest")) {
                // Legacy save — treat as forest entry before crossroads events.
                sceneForest();
            } else if (scene.equals("forest_crossroads")) {
                sceneForestCrossroads();
            } else if (scene.equals("forest_fork")) {
                sceneForestFork();
            } else if (scene.equals("forest_deep")) {
                sceneForestDeep();
            } else if (scene.equals("cave_entrance")) {
                sceneCaveEntrance();
            } else if (scene.equals("cave_gallery")) {
                sceneCaveGallery();
            } else if (scene.equals("cave") || scene.equals("cave_crypt")) {
                sceneCaveCrypt();
            } else if (scene.equals("boss")) {
                sceneBoss();
            } else if (scene.equals("victory")) {
                sceneVictory();
                playing = false;
            } else if (scene.equals("gameover")) {
                sceneGameOver();
                playing = false;
            } else {
                System.out.println("Unknown scene '" + scene + "'. Ending story.");
                playing = false;
            }
        }
    }

    // --- Dialogue helpers (race, gender, name) ---

    private String name() {
        return player.getName();
    }

    private String sub() {
        return player.getGender().getSubjectPronoun();
    }

    private String obj() {
        return player.getGender().getObjectPronoun();
    }

    private String pos() {
        return player.getGender().getPossessive();
    }

    private String capSub() {
        String s = sub();
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private String race() {
        return player.getRace().getDisplayName();
    }

    private String genderTitle() {
        return player.getGender() == Player.Gender.FEMALE ? "miss" : "sir";
    }

    private String[] nameParts() {
        return player.getName().trim().split("\\s+");
    }

    private int nameWordCount() {
        return nameParts().length;
    }

    private String joinNameParts(String[] parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    private String swapFirstLetters(String wordA, String wordB) {
        if (wordA.isEmpty() || wordB.isEmpty()) {
            return wordA + " " + wordB;
        }
        String swappedA = wordB.charAt(0) + wordA.substring(1);
        String swappedB = wordA.charAt(0) + wordB.substring(1);
        return swappedA + " " + swappedB;
    }

    private String randomSillyGiven() {
        return SILLY_GIVEN_NAMES[rng.nextInt(SILLY_GIVEN_NAMES.length)];
    }

    private String randomComboName() {
        String prefix = SILLY_PREFIXES[rng.nextInt(SILLY_PREFIXES.length)];
        String suffix = SILLY_SUFFIXES[rng.nextInt(SILLY_SUFFIXES.length)];
        return prefix + suffix;
    }

    private String buildNameWithSwappedSecondThird(String[] parts) {
        if (parts.length < 3) {
            return joinNameParts(parts);
        }
        String[] copy = parts.clone();
        String swapped = swapFirstLetters(copy[1], copy[2]);
        String[] pair = swapped.split(" ", 2);
        copy[1] = pair[0];
        copy[2] = pair[1];
        return joinNameParts(copy);
    }

    private String buildExtendedLongName(String[] parts, String sillyGiven, String comboName) {
        String[] extended = new String[parts.length + 2];
        extended[0] = parts[0];
        extended[1] = sillyGiven;
        extended[2] = comboName;
        System.arraycopy(parts, 1, extended, 3, parts.length - 1);
        return joinNameParts(extended);
    }

    private String buildVowName() {
        String[] parts = nameParts();
        String extended = buildExtendedLongName(parts, randomSillyGiven(), randomComboName());
        return extended + " " + randomComboName() + " III";
    }

    private String buildBossName() {
        String[] parts = nameParts();
        if (parts.length < 3) {
            return joinNameParts(parts) + " III";
        }

        String[] tail = new String[parts.length - 1];
        System.arraycopy(parts, 1, tail, 0, tail.length);
        shuffleArray(tail);

        StringBuilder sb = new StringBuilder(parts[0]);
        sb.append(' ').append(randomSillyGiven());
        for (int i = 0; i < 3; i++) {
            sb.append(' ').append(randomComboName());
        }
        for (String piece : tail) {
            sb.append(' ').append(piece);
        }
        sb.append(" III");
        return sb.toString();
    }

    private void shuffleArray(String[] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            String tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    /**
     * After the hero introduces themselves: surname question, optional long-name comedy,
     * or Gurg's first-name bit (tavern only, before the forest fight).
     */
    private void eventSurnameAsk(String npcLabel, boolean gurgPresent) {
        if (hasFlag("surname_scene_done")) {
            return;
        }
        flags.put("surname_scene_done", "true");

        System.out.println();
        System.out.println("The " + npcLabel + " sets down " + (npcLabel.equals("barkeep") ? "a glass" : "a quill")
                + ". \"And your surname?\"");

        if (nameWordCount() >= 3) {
            eventLongNameComedy(npcLabel);
        } else if (nameWordCount() == 2) {
            String[] parts = nameParts();
            System.out.println("\"" + parts[1] + ",\" you say. \"" + joinNameParts(parts) + ", if you're being formal.\"");
            System.out.println("The " + npcLabel + " nods and writes it down without comment.");
        } else {
            System.out.println("\"" + name() + " is the whole of it,\" you admit.");
            System.out.println("The " + npcLabel + " squints. \"One-name heroes. Fine. Tradition, I suppose.\"");
            if (gurgPresent) {
                eventGurgFirstNameBit();
            } else {
                flags.put("gurg_firstname_pending", "true");
            }
        }
    }

    private void eventLongNameComedy(String npcLabel) {
        flags.put("name_comedy_long", "true");
        String[] parts = nameParts();
        String fullName = joinNameParts(parts);

        System.out.println();
        System.out.println("You recite: \"" + fullName + ".\"");

        String[] parrotParts = parts.clone();
        parrotParts[parrotParts.length - 1] = "...uh...";
        System.out.println("The " + npcLabel + " repeats: \"" + joinNameParts(parrotParts) + "\"");
        System.out.println("\"Sorry. The last one again?\"");

        System.out.println();
        String swapped = buildNameWithSwappedSecondThird(parts);
        System.out.println("You recite: \"" + swapped + ".\"");

        System.out.println("The " + npcLabel + " blinks, erases the slate, and starts over.");

        System.out.println();
        String extended = buildExtendedLongName(parts, randomSillyGiven(), randomComboName());
        flags.put("name_comedy_extended", extended);
        System.out.println("You recite: \"" + extended + ".\"");

        System.out.println();
        System.out.println("The " + npcLabel + " stares at the slate. Then at you. Then at the slate.");
        System.out.println();
        System.out.println("You sigh. \"Just put it under 'Gurg.'\"");
        System.out.println("The " + npcLabel + " writes GURG in large letters and seems much happier.");
    }

    private void eventGurgFirstNameBit() {
        if (hasFlag("gurg_firstname_done")) {
            return;
        }
        flags.put("gurg_firstname_done", "true");
        flags.remove("gurg_firstname_pending");

        System.out.println();
        System.out.println("A goblin in the corner looks up from his cider. \"I never got a first name.\"");
        System.out.println();
        System.out.println("You nod at the stitching on his sack. \"You have one, though. Gurg.\"");
        System.out.println();
        System.out.println("\"Gurg's my last name,\" he says.");
        System.out.println();
        int c = choose("He looks genuinely puzzled.",
                "\"What's your first name, then?\"",
                "Let it go");

        if (c == 1) {
            System.out.println();
            System.out.println("Gurg spreads his hands. \"What kind of first name is 'Gurg'? "
                    + race() + " names are weird.\"");
        } else {
            System.out.println();
            System.out.println("Gurg shrugs. \"Exactly,\" he says, though it's unclear what that means.");
        }
        System.out.println();
        System.out.println("He gathers his sack and wanders out the back door without another word.");
    }

    private void maybeGurgFirstNameAfterRecruit() {
        if (!hasFlag("gurg_firstname_pending") || hasFlag("gurg_firstname_done")) {
            return;
        }
        System.out.println();
        System.out.println("Gurg hefts his sack. \"I never got a first name, you know.\"");
        System.out.println();
        System.out.println("You raise an eyebrow. \"Gurg is a first name.\"");
        System.out.println();
        System.out.println("\"Gurg's my last name,\" he says.");
        System.out.println();
        System.out.println("You open your mouth. He holds up a hand.");
        System.out.println("\"What kind of first name is 'Gurg'? " + race() + " names are weird.\"");
        System.out.println();
        System.out.println("He shuffles ahead before you can argue. The topic is closed.");
        flags.put("gurg_firstname_done", "true");
        flags.remove("gurg_firstname_pending");
    }

    private void pause() {
        System.out.println();
        System.out.print("(Press Enter to continue...)");
        if (input.hasNextLine()) {
            input.nextLine();
        }
    }

    private boolean fight(Enemy enemy) {
        if (!new Battle(player, enemy, input).run()) {
            player.setSceneId("gameover");
            return false;
        }
        return true;
    }

    /** Roll for a rare consumable drop (~20% by default, plus race bonus). */
    private void tryRareConsumableDrop(Item item, String foundMessage) {
        int chance = LOOT_CONSUMABLE_CHANCE_PERCENT + player.getRareDropBonusPercent();
        if (rng.nextInt(100) >= chance) {
            return;
        }
        ConsumablePickup.offer(player, input, item.getName(), foundMessage);
    }

    private int choose(String prompt, String... options) {
        System.out.println();
        System.out.println(prompt);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.print("Choose: ");
        if (!input.hasNextLine()) {
            return 1;
        }
        String raw = input.nextLine().trim();
        try {
            int n = Integer.parseInt(raw);
            if (n >= 1 && n <= options.length) {
                return n;
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        System.out.println("Invalid choice - picking option 1.");
        return 1;
    }

    private void offerSave() {
        if (hasFlag("gurg_porter")) {
            int c = choose("Before moving on...",
                    "Manage inventory",
                    "Save game",
                    "Keep going");
            if (c == 1) {
                InventoryMenu.open(player, input);
                offerSave();
            } else if (c == 2) {
                SaveManager.save(player, flags);
            }
            return;
        }
        int c = choose("Save your progress?", "Yes, save now", "No, keep going");
        if (c == 1) {
            SaveManager.save(player, flags);
        }
    }

    private void gurgTravelChat() {
        if (!hasFlag("gurg_porter") || hasFlag("gurg_shedding_chat_done")) {
            return;
        }
        eventGurgSheddingChat();
    }

    private void eventGurgSheddingChat() {
        flags.put("gurg_shedding_chat_done", "true");
        System.out.println();
        System.out.println("Gurg falls into step beside you. He has been thinking.");
        System.out.println("\"Hey. Quick question. What do " + race() + "s do when they need to shed their skin?\"");

        int c = choose("Gurg waits with genuine curiosity.",
                "Um... what?",
                "Explain that you don't do that",
                "Make something up");

        if (c == 1) {
            gurgSheddingUmWhat();
        } else if (c == 2) {
            gurgSheddingLateBloomer();
        } else {
            gurgSheddingFabricated();
        }
    }

    private void gurgSheddingUmWhat() {
        System.out.println();
        System.out.println("Gurg nods like this is a normal topic.");
        System.out.println("\"Oh, you know. The whole thing. The peeling. The soft bits underneath.\"");
        System.out.println("He gestures vaguely at your shoulders, then your elbows, then somewhere you prefer not to think about.");
        System.out.println("\"Sometimes it comes off in one piece. Sometimes it—well.\"");
        System.out.println("He mimes a slow, wet tug. Your brain supplies details you did not request.");
        System.out.println("\"I've seen " + race() + "s hang the old skin on branches. Like laundry. "
                + "Very dignified. Or damp. One of those.\"");
        System.out.println();
        System.out.println("Gurg beams. \"So? What do " + race() + "s do?\"");

        int c = choose("You need a real answer now.",
                "Explain that you don't do that",
                "Make something up");

        if (c == 1) {
            gurgSheddingLateBloomer();
        } else {
            gurgSheddingFabricated();
        }
    }

    private void gurgSheddingLateBloomer() {
        flags.put("gurg_shedding_late_bloomer", "true");
        System.out.println();
        System.out.println("You explain, carefully, that " + race() + "s do not shed their skin.");
        System.out.println("Gurg stares. \"...Oh.\"");
        System.out.println("He pats your arm with unexpected tenderness.");
        System.out.println("\"That's all right, " + name() + ". You haven't reached that age yet.\"");
        System.out.println("\"Some people are late bloomers. Happens. My cousin didn't molt until—\"");
        System.out.println("He catches himself. \"Point is: no rush. You'll shed when you're ready.\"");
        System.out.println();
        System.out.println("You decide not to correct him.");
    }

    private void gurgSheddingFabricated() {
        flags.put("gurg_shedding_fabricated", "true");
        System.out.println();
        System.out.println("You straighten up and describe the intricate, highly symbolic shedding process of "
                + race() + "s.");
        System.out.println(fabricatedSheddingLore());
        System.out.println();
        System.out.println("Gurg listens with wide eyes, nodding at every word.");
        System.out.println("\"Wow,\" he whispers. \"That's... that's a lot of ceremony for one skin.\"");
        System.out.println("He nods again, slower. Something behind his eyes has gone slightly unfocused.");
        System.out.println();
        System.out.println("The rest of the walk passes in silence. Gurg does not bring it up again.");
    }

    private String fabricatedSheddingLore() {
        switch (player.getRace()) {
            case ELF:
                return "You mention moon-blessed groves, three nights of fasting, and the Elder's Song "
                        + "that must be sung while the old skin is folded into a specific leaf shape. "
                        + "You are making all of this up. It sounds plausible anyway.";
            case DWARF:
                return "You describe underground salt baths, ancestral hammers tapping the shoulders "
                        + "until the old layer 'honors the stone and releases,' and a feast afterward "
                        + "that no outsider has witnessed. Gurg is riveted.";
            case HALFLING:
                return "You spin a tale of pantry blessings, seven crumbs placed in a circle, "
                        + "and the Shedding Biscuit that must be eaten backward. "
                        + "You don't know why you said that last part.";
            case ORC:
                return "You speak of war-chants, the clan drum, and how the old skin is offered "
                        + "to the fire so one's ancestors can wear it in the afterlife. "
                        + "It feels wrong to be this creative about it.";
            case GNOME:
                return "You outline gear ratios, a lubricating tincture brewed from clock oil and thyme, "
                        + "and a forty-step disassembly process after which the skin 'exits stage left.' "
                        + "Gurg nods as if this is standard engineering.";
            case HUMAN:
            default:
                return "You invent village witnesses, a town crier announcing the Shedding Hour, "
                        + "and a formal procession where the old skin is paraded once around the well "
                        + "before being buried with honors. You almost believe it yourself.";
        }
    }

    // --- Scenes ---

    private void sceneVillage() {
        System.out.println();
        System.out.println("=== The Village of Mild Peril ===");
        printStoryBlurb("village");
        System.out.println("You arrive in a muddy village. Chickens scatter. An elder waves you over.");
        System.out.println("\"Hero! Something vaguely evil lurks in the old cave. Also, goblins in the forest.\"");
        System.out.println("\"Please fetch the MacGuffin Crystal before the Baron of Mild Inconvenience does.\"");
        System.out.println();
        System.out.println("The elder squints at you. \"And your name is... " + name() + ", is it? "
                + "Good. I shall write that down somewhere important.\"");
        printElderRaceReaction();

        int c = choose("What do you do?",
                "Ask the elder for supplies",
                "Introduce yourself properly at the tavern",
                "Head straight to the forest",
                "Visit the equipment shop");

        if (c == 1) {
            flags.put("helped_elder", "true");
            System.out.println();
            if (!hasFlag("surname_scene_done")) {
                System.out.println("The elder squints again. \"And the rest of your name, for the village log?\"");
                eventSurnameAsk("elder", false);
            }
            System.out.println("The elder presses a Potion into your hands.");
            System.out.println("\"Don't die, " + name() + ". It looks bad on the brochure.\"");
            ConsumablePickup.offer(player, input, Item.POTION.getName());
        } else if (c == 2) {
            flags.put("ate_well", "true");
            flags.put("introduced_tavern", "true");
            sceneTavernIntro();
        } else if (c == 3) {
            flags.put("rushed", "true");
            System.out.println();
            System.out.println("You nod heroically and march toward the trees.");
            System.out.println("The elder calls after you, \"You forgot to sign the waiver!\"");
        } else {
            flags.put("visited_shop", "true");
            if (!hasFlag("surname_scene_done")) {
                System.out.println();
                System.out.println("=== Village Equipment Shop ===");
                System.out.println("The shopkeep looks up. \"New face. State your business — and your name, for the ledger.\"");
                System.out.println();
                System.out.println("You introduce yourself as " + name() + ".");
                eventSurnameAsk("shopkeep", false);
            }
            Shop.visit(player, input);
        }

        pause();
        player.setSceneId("forest");
        offerSave();
    }

    private void printElderRaceReaction() {
        switch (player.getRace()) {
            case ELF:
                System.out.println("\"An elf! We haven't had one since the census. Try not to look down on our thatching.\"");
                break;
            case DWARF:
                System.out.println("\"A dwarf! The well could use a look, if you have a moment after saving the realm.\"");
                break;
            case HALFLING:
                System.out.println("\"A halfling! Splendid. Short folk dodge taxes better. I mean—good luck out there.\"");
                break;
            case ORC:
                System.out.println("\"An orc! How modern of us. Please don't dent the gate on the way out.\"");
                break;
            case GNOME:
                System.out.println("\"A gnome! Keep your hands off the village clock. It already lies.\"");
                break;
            case HUMAN:
            default:
                System.out.println("\"A human! How reassuringly average. We do love average here.\"");
                break;
        }
    }

    private void sceneTavernIntro() {
        System.out.println();
        System.out.println("=== The Mildly Perilous Arms ===");
        System.out.println("The barkeep wipes a glass that was already clean. \"What'll it be, " + genderTitle() + "?\"");
        System.out.println("A goblin in the corner nurses a cider. His sack is embroidered with the word GURG.");
        System.out.println();
        System.out.println("You tell the barkeep your name is " + name() + ". The room goes quiet for half a second.");
        System.out.println("Someone in the back says, \"That's a " + race() + " name if I ever heard one.\" "
                + "Nobody argues.");

        eventSurnameAsk("barkeep", true);

        int c = choose("The barkeep waits.",
                "Order the house stew (hearty)",
                "Buy a round for the room (costs 5 gold)",
                "Ask about the forest");

        if (c == 1) {
            player.heal(10);
            System.out.println("The stew is suspiciously hearty. You feel better. The barkeep nods at " + name() + ".");
        } else if (c == 2) {
            if (player.spendGold(5)) {
                flags.put("tavern_hero", "true");
                System.out.println("Cheers go up. A farmer claps you on the shoulder.");
                System.out.println("\"Go get that crystal, " + name() + "! And tell the Baron we're cross!\"");
                player.heal(5);
            } else {
                System.out.println("You pat your pockets. The barkeep sighs. \"On the house, then. One stew.\"");
                player.heal(8);
            }
        } else {
            System.out.println("The barkeep leans in. \"Chalk marks on the trees, " + genderTitle()
                    + ". Elder put 'em up. Also goblins. Mostly goblins.\"");
            flags.put("heard_chalk_tip", "true");
        }
    }

    private void sceneForest() {
        System.out.println();
        System.out.println("=== Whispering Forest (It Barely Whispers) ===");
        printStoryBlurb("forest");
        System.out.println("Twigs snap. Something small and green jumps from a bush.");

        if (!fight(Enemy.goblin())) {
            return;
        }

        if (!hasFlag("gurg_porter")) {
            System.out.println();
            System.out.println("The goblin sits up, rubbing his head. \"Okay, okay! You win. Name's Gurg.\"");
            System.out.println("\"I'll follow you and haul your heavy loot in my sack. Deal?\"");
            System.out.println("\"Fair warning: I can't resist snacks. Keep three consumables on your belt max");
            System.out.println("or I'll 'sample' the extras. Organics are delicious.\"");
            flags.put("gurg_porter", "true");
            player.giveGurgStarterGifts();
            maybeGurgFirstNameAfterRecruit();
            pause();
        }

        player.setSceneId("forest_crossroads");
        offerSave();
    }

    private void sceneForestCrossroads() {
        System.out.println();
        System.out.println("=== Forest Crossroads ===");
        printStoryBlurb("forest_crossroads");

        if (!hasFlag("rushed")) {
            System.out.println("Gurg spots something glinting on the chalk-marked trail.");
            player.addToStash(Item.SHINY_ROCK.getName());
            System.out.println("\"Shiny Rock!\" he whispers reverently. \"For " + name()
                    + ". Definitely for " + obj() + ".\"");
        }

        if (hasFlag("rushed")) {
            eventBanditShortcut();
            if (player.getSceneId().equals("gameover")) {
                return;
            }
        }

        if (hasFlag("helped_elder") || hasFlag("heard_chalk_tip")) {
            System.out.println();
            System.out.println("Remembering the chalk marks, you find a side path.");
            ConsumablePickup.offer(player, input, Item.POTION.getName(),
                    "You pocket a Potion someone wedged between two roots. Nice.");
        }

        eventSignpost();
        eventWhisperingToad();
        eventFallenChest();

        pause();
        player.setSceneId("forest_fork");
        offerSave();
    }

    private void eventBanditShortcut() {
        System.out.println();
        System.out.println("You charged in without the elder's chalk marks. A bandit steps from behind a tree.");
        System.out.println("\"Wrong shortcut, " + genderTitle() + ". Hand over your lunch money.\"");
        if (!fight(Enemy.bandit())) {
            return;
        }
        flags.put("fought_bandit", "true");
        ConsumablePickup.offer(player, input, Item.POTION.getName(),
                "You loot a Potion from the bandit's satchel.");
        ConsumablePickup.offer(player, input, Item.SCROLL_OF_MIST.getName(),
                "A Scroll of Mist is tucked in there too.");
        System.out.println("Gurg kicks the satchel. \"" + capSub() + " won't be needing this.\"");
    }

    private void eventSignpost() {
        System.out.println();
        System.out.println("A mossy signpost lists three directions in faded paint:");
        System.out.println("  LEFT  — \"Certain Doom\"");
        System.out.println("  RIGHT — \"Also Doom, But Prettier\"");
        System.out.println("  AHEAD — \"Cave (Probably Fine)\"");

        int c = choose("Gurg looks to you for guidance.",
                "Go left (for the bit)",
                "Go right (for the other bit)",
                "Ignore the sign (sensible)");

        if (c == 1) {
            flags.put("chose_left_sign", "true");
            System.out.println("You take the left path for thirty seconds, then rejoin the main trail.");
            System.out.println("Gurg: \"Good bit. Very doomed. Worth it.\"");
        } else if (c == 2) {
            flags.put("chose_right_sign", "true");
            System.out.println("The right path has nicer trees. Gurg collects an acorn and presents it to you.");
            System.out.println("You decline. He eats it.");
        } else {
            System.out.println("You walk past the sign. Gurg salutes it anyway.");
        }
    }

    private void eventWhisperingToad() {
        System.out.println();
        System.out.println("A large toad sits on a stump. It appears to be whispering.");

        int c = choose("Gurg freezes. \"That's either magic or indigestion.\"",
                "Listen politely",
                "Step around it",
                "Ask Gurg to ask it");

        if (c == 1) {
            System.out.println("The toad whispers: \"...beware the baron who schedules on Tuesdays...\"");
            System.out.println("You feel oddly reassured. (+6 HP)");
            player.heal(6);
            flags.put("heard_toad", "true");
        } else if (c == 2) {
            System.out.println("You give the toad a wide berth. It whispers at your back anyway.");
        } else {
            System.out.println("Gurg clears his throat. The toad hops into a bush.");
            System.out.println("\"Rude,\" Gurg says. \"But alive. I'll take it.\"");
        }
    }

    private void eventFallenChest() {
        System.out.println();
        System.out.println("A rotten chest lies half-buried in leaves. No lock. Suspiciously convenient.");

        int c = choose("What now?",
                "Open it carefully",
                "Leave it (traps exist in fiction for a reason)",
                "Kick it (assert dominance)");

        if (c == 1) {
            int gold = 4 + rng.nextInt(5);
            player.addGold(gold);
            System.out.println("Inside: " + gold + " gold and a note reading 'NOT A TRAP.'");
            System.out.println("Gurg pockets the gold. \"" + name() + " can have the note.\"");
            flags.put("opened_chest", "true");
        } else if (c == 2) {
            System.out.println("You walk on. Gurg lingers, then catches up. \"Discipline. Respect.\"");
        } else {
            System.out.println("The chest splinters. A spring clicks harmlessly. Gurg applauds.");
            player.addGold(2);
            System.out.println("Two coins skitter out. \"Victory,\" Gurg says.");
        }
    }

    private void sceneForestFork() {
        System.out.println();
        System.out.println("=== The Fork (Armour Optional) ===");
        printStoryBlurb("forest_fork");

        int c = choose("A fork in the path:",
                "Take the short path (something clanks in heavy armor...)",
                "Take the middle path (something shrieks and hurls fire...)",
                "Take the long path (something skitters and heals...)");

        if (c == 1) {
            flags.put("fought_brute", "true");
            if (!fight(Enemy.armoredBrute())) {
                return;
            }
            System.out.println("The brute's dented pauldron makes a fine souvenir.");
            player.addToStash(Item.DENTED_PAULDRON.getName());
            player.addToStash(Item.PLATED_GORGET.getName());
            System.out.println("Gurg stuffs the pauldron and a plated gorget into his sack.");
            tryRareConsumableDrop(Item.BRUTES_BREW,
                    "The brute dropped a sloshing flask. \"Brute's Brew,\" Gurg reads. \"Probably fine.\"");
        } else if (c == 2) {
            flags.put("fought_imp", "true");
            if (!fight(Enemy.angryImp())) {
                return;
            }
            System.out.println("Imp essence clings to a jagged shard. Gurg pockets it.");
            player.addToStash(Item.IMP_ESSENCE.getName());
            player.addToStash(Item.SILVER_STAFF.getName());
            System.out.println("A Silver Staff leans against a scorched tree. Gurg shrugs and grabs it.");
            tryRareConsumableDrop(Item.IMP_ASH,
                    "Imp Ash sifts down from the smoke. Gurg coughs and bags it.");
        } else {
            flags.put("fought_skulk", "true");
            if (!fight(Enemy.regenSkulk())) {
                return;
            }
            System.out.println("The skulk leaves sticky residue. Gurg scrapes it into a jar.");
            player.addToStash(Item.STICKY_RESIDUE.getName());
            player.addToStash(Item.WOUNDWICK_CHARM.getName());
            System.out.println("A Woundwick Charm dangles from a root. \"Smells like healing,\" Gurg mutters.");
            tryRareConsumableDrop(Item.SKULK_SALVE,
                    "He also scoops up Skulk Salve from a puddle. \"Topical!\"");
        }

        pause();
        player.setSceneId("forest_deep");
        offerSave();
    }

    private void sceneForestDeep() {
        System.out.println();
        System.out.println("=== Deeper Woods ===");
        printStoryBlurb("forest_deep");

        gurgTravelChat();

        if (!hasFlag("met_merchant")) {
            eventTreeMerchant();
        }

        eventBogCrossing();

        player.heal(8);
        System.out.println();
        System.out.println("You catch your breath (+8 HP). The cave mouth looms ahead, exhaling cold air.");
        pause();
        player.setSceneId("cave_entrance");
        offerSave();
    }

    private void eventTreeMerchant() {
        System.out.println();
        System.out.println("A voice above: \"Psst! Down here! No, up! I'm in the tree!\"");
        System.out.println("A travel merchant dangles from a branch, knapsack swaying.");

        int c = choose("Gurg waves. \"Customer!\"",
                "Buy rope (5 gold — probably useless)",
                "Ask for directions to the cave",
                "Politely decline and move on");

        flags.put("met_merchant", "true");
        if (c == 1) {
            if (player.spendGold(5)) {
                System.out.println("You buy rope. Gurg ties it around his sack. \"Decorative,\" he says.");
                flags.put("bought_rope", "true");
            } else {
                System.out.println("\"No gold, no rope,\" the merchant sings, and climbs higher.");
            }
        } else if (c == 2) {
            System.out.println("\"Straight on till damp,\" the merchant says. \"Mind the baron. "
                    + "He invoices.\"");
            flags.put("merchant_tip", "true");
            if (hasFlag("gurg_porter")) {
                System.out.println("Gurg whispers, \"Invoices are worse than swords.\"");
            }
        } else {
            System.out.println("The merchant shrugs. \"Tell your friends! If you have any! "
                    + "Besides the goblin!\"");
        }
    }

    private void eventBogCrossing() {
        System.out.println();
        System.out.println("A bog blocks the trail. Something bubbles. It might be sentimental.");

        int c = choose("How do you cross?",
                "Wade through (quick, muddy)",
                "Pick your way around on stones (slow, dignified)",
                "Throw a rock and see what happens");

        if (c == 1) {
            System.out.println("Cold mud grabs your boots. (-3 HP)");
            player.setHp(Math.max(1, player.getHp() - 3));
            flags.put("waded_bog", "true");
            System.out.println("Gurg: \"" + capSub() + " has the legs of a " + race() + ". Sturdy. Wet, but sturdy.\"");
        } else if (c == 2) {
            System.out.println("You hop stone to stone like a person in a fairy tale with sensible footwear.");
            player.heal(3);
            System.out.println("(+3 HP from not drowning in peat.)");
        } else {
            System.out.println("The bubble pops. Nothing happens.");
            System.out.println("Gurg: \"Science.\"");
        }
    }

    private void sceneCaveEntrance() {
        System.out.println();
        System.out.println("=== Cave Mouth ===");
        printStoryBlurb("cave_entrance");
        System.out.println("Damp stone. Dramatic dripping. A draft smells of old plot significance.");

        if (hasFlag("ate_well") || hasFlag("tavern_hero")) {
            System.out.println("Your tavern courage settles in. " + capSub() + " stands a little taller.");
        }

        int c = choose("At the threshold...",
                "Announce yourself (\"I am " + name() + "!\")",
                "Sneak in quietly",
                "Let Gurg go first");

        if (c == 1) {
            System.out.println("Your voice echoes: \"I AM " + name().toUpperCase() + "!\"");
            System.out.println("The cave echoes back something rude. Gurg pretends not to hear.");
            flags.put("announced_cave", "true");
        } else if (c == 2) {
            flags.put("careful", "true");
            System.out.println("You creep forward. Gurg tiptoes with surprising grace for someone carrying a sack.");
        } else {
            System.out.println("Gurg peers inside. \"Coast clear. Also drippy.\"");
            flags.put("gurg_scouted", "true");
        }

        pause();
        player.setSceneId("cave_gallery");
        offerSave();
    }

    private void sceneCaveGallery() {
        System.out.println();
        System.out.println("=== Cave Gallery ===");
        printStoryBlurb("cave_gallery");

        eventStalactitePassage();
        eventShedSkin();
        eventUndergroundPool();
        eventSkeletonNote();

        pause();
        player.setSceneId("cave_crypt");
        offerSave();
    }

    private void eventStalactitePassage() {
        System.out.println();
        System.out.println("Stalactites and stalagmites form a narrow passage. Gurg bonks his head.");

        int c = choose("Two routes:",
                "Left passage (dripping)",
                "Right passage (also dripping, but fancier)");

        if (c == 1) {
            System.out.println("A cluster of pale mushrooms glows faintly.");
            int c2 = choose("Gurg looks hungry. You...",
                    "Harvest a mushroom (heal)",
                    "Leave them (Gurg sighs)");

            if (c2 == 1) {
                player.heal(7);
                System.out.println("Earthy. Probably not poisonous. (+7 HP)");
                flags.put("ate_mushroom", "true");
            } else {
                System.out.println("\"Discipline,\" Gurg mutters, staring at the mushrooms.");
            }
        } else {
            System.out.println("A bat colony stirs. One bat swoops and snatches a coin pouch.");
            if (player.getGold() >= 5) {
                player.addGold(-5);
                System.out.println("(-5 gold. Gurg shakes a fist at the ceiling.)");
            } else {
                System.out.println("It finds nothing. Gurg respects the bat's hustle.");
            }
        }
    }

    private void eventShedSkin() {
        if (!hasFlag("gurg_shedding_fabricated")) {
            return;
        }
        System.out.println();
        System.out.println("Something papery lies curled on the rock floor. A shed skin.");
        System.out.println("Definitely from something that lives in caves. Probably.");
        System.out.println("You and Gurg glance at each other.");
        System.out.println("You keep walking. Neither of you says a word.");
    }

    private void eventUndergroundPool() {
        System.out.println();
        System.out.println("A still pool mirrors the torchlight. Your reflection blinks back.");

        switch (player.getRace()) {
            case ELF:
                System.out.println("Gurg: \"Very pointy ears in the water, " + name() + ". "
                        + "Classic " + race() + ".\"");
                break;
            case DWARF:
                System.out.println("Gurg: \"Beard's implied. Strong jaw. Good reflection for a " + race() + ".\"");
                break;
            case ORC:
                System.out.println("Gurg: \"Fearsome. If the pool offers compliments, "
                        + sub() + " earned it.\"");
                break;
            default:
                System.out.println("Gurg: \"That's you all right. Bit heroic. Bit muddy.\"");
                break;
        }

        int c = choose("The pool ripples.",
                "Touch the water",
                "Skip it");

        if (c == 1) {
            player.heal(4);
            System.out.println("It's cold. Refreshing. (+4 HP)");
        }
    }

    private void eventSkeletonNote() {
        System.out.println();
        System.out.println("A skeleton slumps against the wall, clutching a mildewed note.");

        int c = choose("Gurg: \"Former customer?\"",
                "Read the note",
                "Leave the dead to their filing");

        if (c == 1) {
            System.out.println("The note says: 'The Baron telegraphs the heavy swing. Step left.'");
            flags.put("read_skeleton_note", "true");
            System.out.println("Useful, if vague. Gurg salutes the skeleton.");
        } else {
            System.out.println("You avert your eyes. The skeleton seems fine with that.");
        }
    }

    private void sceneCaveCrypt() {
        System.out.println();
        System.out.println("=== The Crypt of the MacGuffin ===");
        printStoryBlurb("cave_crypt");
        System.out.println("A pedestal holds the MacGuffin Crystal. It hums with unfinished plot threads.");

        int c = choose("The crystal is right there...",
                "Grab it immediately",
                "Look around carefully first");

        if (c == 1) {
            flags.put("grabbed_fast", "true");
            System.out.println("You snatch the crystal. A trap tile clicks. Webbing rains from above!");
        } else {
            flags.put("careful", "true");
            System.out.println("You disarm a silly tripwire made of yarn. Webbing rustles in the dark...");
            player.heal(5);
        }

        System.out.println("A Cave Spider drops from the ceiling.");
        if (!fight(Enemy.caveSpider())) {
            return;
        }
        flags.put("fought_spider", "true");
        player.addToStash(Item.QUILTED_COAT.getName());
        System.out.println("You peel a Quilted Coat free from the webbing. Gurg nods approvingly.");
        tryRareConsumableDrop(Item.SPIDER_VENOM_FLASK,
                "A Spider Venom Flask clinks in the debris. Gurg tucks it on your belt.");

        if (hasFlag("name_comedy_long")) {
            System.out.println();
            System.out.println("You tighten your grip on the crystal. \"I'll stop the Baron, "
                    + "or my name isn't " + buildVowName() + "!\"");
            if (hasFlag("gurg_porter")) {
                System.out.println("Gurg nods with grave solemnity. Neither of you remarks on the name.");
            }
        }

        System.out.println();
        System.out.println("Footsteps echo deeper in the cave. The Baron of Mild Inconvenience approaches.");
        pause();
        player.setSceneId("boss");
        offerSave();
    }

    private void sceneBoss() {
        System.out.println();
        System.out.println("=== BOSS: Baron of Mild Inconvenience ===");
        printStoryBlurb("boss");

        Enemy boss = Enemy.mildBaron();
        if (hasFlag("careful") || hasFlag("read_skeleton_note")) {
            boss.setDefense(Math.max(0, boss.getDefense() - 1));
        }
        if (hasFlag("rushed")) {
            boss.setAttack(boss.getAttack() + 1);
        }

        if (hasFlag("name_comedy_long")) {
            System.out.println("An armoured figure blocks the exit. He checks a pocket calendar.");
            System.out.println();
            System.out.println("\"At last we meet, " + buildBossName() + "!\"");
            System.out.println();
            System.out.println("You draw your weapon. \"Indeed. I've been waiting to do this for a long time!\"");
            printBossPrepModifiers();
        } else {
            System.out.println("A armoured figure blocks the exit. He checks a pocket calendar.");
            System.out.println("\"Ah. " + name() + ". The " + race() + " " + player.getArchetype().getDisplayName() + ".\"");
            System.out.println("\"Word reached me that " + sub() + " might interfere. And here " + sub() + " is. Typical.\"");
            System.out.println();
            System.out.println("\"I was going to inconvenience this village on Tuesday. You've moved my schedule up. "
                    + "How rude.\"");

            if (hasFlag("heard_toad")) {
                System.out.println("(You remember the toad's warning about Tuesday. Huh.)");
            }
            if (hasFlag("merchant_tip")) {
                System.out.println("(Something about invoices nags at you. Probably unrelated.)");
            }
            printBossPrepModifiers();
            if (hasFlag("announced_cave")) {
                System.out.println("\"And must " + sub() + " shout " + pos() + " name in every dungeon? "
                        + "Honestly.\"");
            }
            if (hasFlag("gurg_shedding_late_bloomer")) {
                System.out.println();
                System.out.println("The Baron's mask tilts. \"Still soft, aren't you, " + name()
                        + "? Word is your kind keeps the old skin on too long.\"");
                System.out.println();
                System.out.println("Gurg steps forward. \"" + name() + " hasn't shed yet, sure. "
                        + "But " + sub() + "'s plenty strong. Some bloom late.\"");
                System.out.println("The Baron pauses. \"...What?\"");
                System.out.println("Gurg: \"You heard me.\"");
                System.out.println();
                System.out.println("The Baron shakes his head and reaches for his sword.");
            }
        }

        if (!fight(boss)) {
            return;
        }

        player.setSceneId("victory");
    }

    private void printBossPrepModifiers() {
        if (hasFlag("careful") || hasFlag("read_skeleton_note")) {
            System.out.println();
            System.out.println("(Your preparation left the Baron slightly off-balance.)");
        }
        if (hasFlag("rushed")) {
            System.out.println("(Rushing earlier left you winded — the Baron hits harder.)");
        }
    }

    private void sceneVictory() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("              YOU WIN!");
        System.out.println("========================================");
        printStoryBlurb("victory");
        System.out.println("The Baron of Mild Inconvenience yields.");
        System.out.println("\"Fine. Reschedule me for next month, " + name() + ". You've made your point.\"");

        if (player.hasShinyRockEquipped()) {
            System.out.println();
            System.out.println("Gurg holds up your Shiny Rock to the torchlight.");
            System.out.println("\"We did it,\" he says softly. \"The rock saw everything.\"");
        }

        System.out.println();
        System.out.println("You return the MacGuffin Crystal. The elder weeps tears of mild relief.");
        System.out.println("\"Well done, " + name() + ". The village owes you a debt. "
                + "A small one. We're not wealthy.\"");
        printVictoryRaceEpilogue();
        System.out.println("Chickens resume their chicken business. The realm is... fine, actually.");
        System.out.println();
        player.printSheet();
        System.out.println("Thanks for playing WitchText!");
        SaveManager.deleteSave();
    }

    private void printVictoryRaceEpilogue() {
        switch (player.getRace()) {
            case ELF:
                System.out.println("An elf child asks if your ears are real. You pretend not to hear.");
                break;
            case DWARF:
                System.out.println("Someone mentions the well again. You pretend not to hear that either.");
                break;
            case HALFLING:
                System.out.println("The barkeep slides you a stew on the house. No tax jokes this time.");
                break;
            case ORC:
                System.out.println("The gate has a fresh dent. You agree to call it \"character.\"");
                break;
            case GNOME:
                System.out.println("The village clock runs two minutes slow now. Coincidence, surely.");
                break;
            case HUMAN:
            default:
                System.out.println("Average hero, average celebration. Exactly as advertised.");
                break;
        }
    }

    private void sceneGameOver() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("             GAME OVER");
        System.out.println("========================================");
        System.out.println("Your adventure ends in the mud. The MacGuffin remains unclaimed.");
        if (hasFlag("gurg_porter")) {
            System.out.println("Gurg pokes you gently. \"Bad luck, " + name()
                    + ". Want to try again before I eat your snacks?\"");
        }
        System.out.println("Perhaps another archetype next time?");
        SaveManager.deleteSave();
    }
}
