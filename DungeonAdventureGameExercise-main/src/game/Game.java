package game;

import model.characters.*;
import model.characters.Character;
import model.items.*;
import model.exceptions.*;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * המחלקה הראשית של המשחק.
 * מנהלת את זרימת המשחק והאינטראקציה עם השחקן.
 */
public class Game {

    private Character player;
    private DungeonMap map;
    private Shop shop;
    private Scanner scanner;
    private boolean gameRunning;

    public Game() {
        this.scanner = new Scanner(System.in);
        this.gameRunning = false;
    }

    /**
     * מתחיל את המשחק.
     */
    public void start() {
        System.out.println("=================================");
        System.out.println("  Welcome to Dungeon Adventure!");
        System.out.println("=================================\n");

        createCharacter();
        initializeMap();
        initializeShop();

        gameRunning = true;
        gameLoop();
    }

    /**
     * TODO: מימוש createCharacter
     * מאפשר לשחקן לבחור סוג דמות וליצור אותה.
     */
    private void createCharacter() {
        System.out.print("Enter character name: ");
        String name = scanner.nextLine();
        System.out.println("Choose class:");
        System.out.println("1. Warrior");
        System.out.println("2. Mage");
        System.out.println("3. Archer");
        System.out.print("Choice: ");
        int choice = getPlayerChoice();
        switch (choice) {
            case 1:
                player = new Warrior(name);
                break;
            case 2:
                player = new Mage(name);
                break;
            case 3:
                player = new Archer(name);
                break;
            default:
                System.out.println("Invalid choice, Warrior selected.");
                player = new Warrior(name);
        }
        System.out.println("Character created: " + player.getName());
        player.addGold(250);
    }

    /**
     * TODO: מימוש initializeMap
     * יוצר את מפת המבוך עם כמה מיקומים.
     */
    private void initializeMap() {
        map = new DungeonMap();
        GameLocation a = new GameLocation("A", "Village", "Peaceful village", 1);
        GameLocation b = new GameLocation("B", "Forest", "Dark forest", 2);
        GameLocation c = new GameLocation("C", "Cave", "Cold cave", 3);
        GameLocation d = new GameLocation("D", "Ruins", "Ancient ruins", 4);
        GameLocation e = new GameLocation("E", "Boss Lair", "Dangerous place", 5);
        map.addLocation(a);
        map.addLocation(b);
        map.addLocation(c);
        map.addLocation(d);
        map.addLocation(e);
        try {
            map.connectLocations("A", "B");
            map.connectLocations("B", "C");
            map.connectLocations("C", "D");
            map.connectLocations("D", "E");
        } catch (InvalidActionException ignored) {
        }
        map.setStartLocation("A");
        map.setBossLocation("E");
        c.addLoot(new Weapon("Rusty Sword", "An old but usable sword", 5, 20,
                Item.ItemRarity.COMMON, 5, 10, Weapon.WeaponType.SWORD));
        d.addLoot(new Potion("Health Potion", "Restores 30 HP", 15,
                Item.ItemRarity.COMMON, Potion.PotionType.HEALTH, 30, 1));
        System.out.println("Map initialized.");
    }

    /**
     * TODO: מימוש initializeShop
     * יוצר את החנות עם פריטים התחלתיים.
     */
    private void initializeShop() {
        shop = new Shop("Village Shop");

        shop.addItemToShop(new Weapon("Iron Sword", "A sturdy iron sword", 6, 50,
                Item.ItemRarity.COMMON, 8, 15, Weapon.WeaponType.SWORD), 3);
        shop.addItemToShop(new Weapon("Battle Axe", "A heavy battle axe", 10, 75,
                Item.ItemRarity.UNCOMMON, 12, 20, Weapon.WeaponType.AXE), 2);
        shop.addItemToShop(new Weapon("Oak Staff", "A magical staff", 4, 60,
                Item.ItemRarity.COMMON, 6, 12, Weapon.WeaponType.STAFF), 2);
        shop.addItemToShop(new Weapon("Hunting Bow", "A reliable bow", 3, 55,
                Item.ItemRarity.COMMON, 7, 14, Weapon.WeaponType.BOW), 2);

        shop.addItemToShop(new Armor("Leather Helmet", "Basic head protection", 2, 30,
                Item.ItemRarity.COMMON, 5, Armor.ArmorSlot.HEAD), 3);
        shop.addItemToShop(new Armor("Chain Mail", "Decent chest protection", 8, 80,
                Item.ItemRarity.UNCOMMON, 15, Armor.ArmorSlot.CHEST), 2);
        shop.addItemToShop(new Armor("Iron Boots", "Sturdy boots", 4, 40,
                Item.ItemRarity.COMMON, 8, Armor.ArmorSlot.BOOTS), 3);

        shop.addItemToShop(new Potion("Health Potion", "Restores 30 HP", 20,
                Item.ItemRarity.COMMON, Potion.PotionType.HEALTH, 30, 1), 10);
        shop.addItemToShop(new Potion("Mana Potion", "Restores 25 MP", 25,
                Item.ItemRarity.COMMON, Potion.PotionType.MANA, 25, 1), 8);
        shop.addItemToShop(new Potion("Greater Health Potion", "Restores 60 HP", 50,
                Item.ItemRarity.UNCOMMON, Potion.PotionType.HEALTH, 60, 1), 5);

        System.out.println("Shop initialized successfully!");
    }

    /**
     * לולאת המשחק הראשית.
     */
    private void gameLoop() {
        while (gameRunning) {
            displayMenu();
            int choice = getPlayerChoice();
            handleChoice(choice);
        }

        System.out.println("\nThanks for playing Dungeon Adventure!");
    }

    /**
     * מציג את התפריט הראשי.
     */
    private void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. View Character");
        System.out.println("2. View Inventory");
        System.out.println("3. Move to Location");
        System.out.println("4. Visit Shop");
        System.out.println("5. Battle");
        System.out.println("6. Save & Quit");
        System.out.print("Choose: ");
    }

    /**
     * קורא בחירה מהשחקן.
     */
    private int getPlayerChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * TODO: מימוש handleChoice
     * מטפל בבחירת השחקן.
     */
    private void handleChoice(int choice) {
        // TODO: Implement this method
        // switch על choice וקרא למתודות המתאימות
        switch (choice) {
            case 1:
                viewCharacter();
                break;
            case 2:
                viewInventory();
                break;
            case 3:
                moveToLocation();
                break;
            case 4:
                visitShop();
                break;
            case 5:
                startBattle();
                break;
            case 6:
                gameRunning = false;
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    /**
     * TODO: מימוש viewCharacter
     * מציג מידע על הדמות.
     */
    private void viewCharacter() {
        System.out.println(player);
    }

    /**
     * TODO: מימוש viewInventory
     * מציג את המלאי של השחקן.
     */
    private void viewInventory() {
        System.out.println("\n--- Inventory ---");

        if (player.getInventory().isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        for (Item item : player.getInventory()) {
            System.out.println(item);
        }
    }

    /**
     * TODO: מימוש moveToLocation
     * מאפשר לשחקן לזוז למיקום אחר.
     */
    private void moveToLocation() {
        GameLocation current = map.getCurrentLocation();
        System.out.println("\nCurrent location: " + current.getName());

        ArrayList<GameLocation> options = map.getAccessibleLocations();
        if (options.isEmpty()) {
            System.out.println("No accessible locations.");
            return;
        }

        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i).getName());
        }

        System.out.print("Choose location: ");
        int choice = getPlayerChoice();

        if (choice < 1 || choice > options.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        try {
            map.moveTo(options.get(choice - 1).getId());
            System.out.println("Moved to " + options.get(choice - 1).getName());
        } catch (InvalidActionException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * TODO: מימוש visitShop
     * מאפשר לשחקן לקנות ולמכור בחנות.
     */
    private void visitShop() {
        System.out.println("\n--- Shop ---");
        ArrayList<Item> items = shop.getAvailableItems();

        if (items.isEmpty()) {
            System.out.println("Shop is empty.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }

        System.out.print("Choose item to buy (0 to exit): ");
        int choice = getPlayerChoice();

        if (choice <= 0 || choice > items.size()) {
            return;
        }

        Item item = items.get(choice - 1);
        try {
            shop.buyItem(player, item.getName());
            System.out.println("Bought " + item.getName());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * TODO: מימוש startBattle
     * מתחיל קרב עם אויב.
     */
    private void startBattle() {
        Character enemy = new Warrior("Enemy");
        BattleSystem battle = new BattleSystem(player, enemy);
        try {
            battle.queuePlayerAction(BattleAction.ActionType.ATTACK);
            battle.queueAction(battle.generateEnemyAction());
            battle.processAllActions();
        } catch (InvalidActionException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * נקודת הכניסה למשחק.
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}
