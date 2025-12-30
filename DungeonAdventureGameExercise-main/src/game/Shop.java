package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {

    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי

    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }

    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================

    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     *
     * @param item     הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        boolean check = false;
        for (Item isExist : inventory) {
            if (isExist.getName().equals(item.getName())) {
                check = true;
                break;
            }
        }
        if (!check) {
            inventory.add(item);
        }
        String itemName = item.getName();
        if (stock.containsKey(itemName)) {
            int currentQuantity = stock.get(itemName);
            stock.put(itemName, currentQuantity + quantity);
        } else {
            stock.put(itemName, quantity);
        }
    }

    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     *
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> availableItems = new ArrayList<>();
        for (Item item : inventory) {
            String itemName = item.getName();
            if (stock.containsKey(itemName)) {
                int amount = stock.get(itemName);
                if (amount > 0) {
                    availableItems.add(item);
                }
            }
        }
        return availableItems;
    }

    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     *
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> result = new ArrayList<>();
        for (Item item : getAvailableItems()) {
            switch (category.toLowerCase()) {
                case ("weapon"):
                    if (item instanceof Weapon) {
                        result.add(item);
                    }
                    break;
                case ("armor"):
                    if (item instanceof Armor) {
                        result.add(item);
                    }
                    break;
                case ("potion"):
                    if (item instanceof Potion) {
                        result.add(item);
                    }
                    break;
                default:
                    System.out.println("No category");
            }
        }
        return result;
    }

    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================

    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     *
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException     אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException    אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName)
            throws ItemNotFoundException, InsufficientGoldException,
            InventoryFullException {
        Item currItem = null;
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                currItem = item;
                break;
            }
        }
        if (currItem == null || !stock.containsKey(itemName) || stock.get(itemName) <= 0) {
            throw new ItemNotFoundException(itemName);
        }
        int price = currItem.getBuyPrice();
        if (customer.getGold() < price) {
            throw new InsufficientGoldException(price, customer.getGold());
        }
        customer.spendGold(price);
        customer.addItem(currItem);
        stock.put(itemName, stock.get(itemName) - 1);
        return currItem;
        // 1. חפש את הפריט ב-inventory לפי שם
        // 2. בדוק שיש מלאי (stock > 0)
        // 3. בדוק שיש לשחקן מספיק זהב
        // 4. בדוק שיש מקום במלאי של השחקן
        // 5. בצע את העסקה: הורד זהב, הוסף פריט לשחקן, הפחת מלאי
    }

    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     *
     * @param seller   השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException  אם הפריט לא נמצא במלאי השחקן
     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName)
            throws ItemNotFoundException {
        Item sellItem = seller.removeItem(itemName);
        if (!sellItem.isSellable()) {
            try {
                seller.addItem(sellItem);
            } catch (InventoryFullException e) {
                // Should not happen
            }
            throw new ItemNotFoundException(itemName);
        }
        int sellPrice = sellItem.getSellPrice();
        seller.addGold(sellPrice);
        addItemToShop(sellItem, 1);
        return sellPrice;
        // 1. חפש את הפריט במלאי השחקן
        // 2. בדוק שהפריט ניתן למכירה (isSellable)
        // 3. הסר מהשחקן והוסף לחנות
        // 4. תן לשחקן את הזהב (getSellPrice)
    }

    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     *
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        if (stock.containsKey(itemName)) {
            return stock.get(itemName);
        }
        return 0;
    }

    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     *
     * @return הערך הכולל
     */
    public int getTotalValue() {
        int total = 0;
        for (Item item : inventory) {
            int quantity = stock.get(item.getName());
            if (quantity > 0) {
                total += item.getBuyPrice() * quantity;
            }
        }
        return total;
        // סכום של (מחיר קנייה * כמות) לכל פריט
    }

    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================

    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     *
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> report = new HashMap<>();
        for (Item item : inventory) {
            String name = item.getName();
            int price = item.getBuyPrice();
            int quantity = stock.getOrDefault(name, 0);

            report.put(name, "Price: " + price + ", Stock: " + quantity);
        }
        return report;
    }

    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     *
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> comparison = new HashMap<>();
        for (Item item : inventory) {
            int[] prices = new int[2];
            prices[0] = item.getBuyPrice();
            prices[1] = item.getSellPrice();
            comparison.put(item.getName(), prices);
        }
        return comparison;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getUniqueItemCount() {
        return inventory.size();
    }

    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
                name, getUniqueItemCount(), getTotalItemCount());
    }
}
