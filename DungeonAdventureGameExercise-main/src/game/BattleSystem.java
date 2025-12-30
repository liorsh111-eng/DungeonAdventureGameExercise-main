package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {

    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;

    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;

        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }

    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================

    /**
     * /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     *
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded) {
            throw new InvalidActionException("queue", "Battle has already ended");
        }
        actionQueue.add(action);
    }

    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     *
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType)
            throws InvalidActionException {
        if (battleEnded) {
            throw new InvalidActionException("queuePlayerAction", "Battle already ended");
        }
        BattleAction action = new BattleAction(player, enemy, actionType);
        queueAction(action);
    }

    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     *
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        if (battleEnded) {
            throw new InvalidActionException("queuePlayerItemAction", "Battle already ended");
        }
        BattleAction action = new BattleAction(player, enemy, BattleAction.ActionType.USE_ITEM, itemName);
        queueAction(action);
    }

    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     *
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        double r = Math.random();
        BattleAction.ActionType type;
        if (r < 0.6) {
            type = BattleAction.ActionType.ATTACK;
        } else if (r < 0.85) {
            type = BattleAction.ActionType.SPECIAL;
        } else {
            type = BattleAction.ActionType.DEFEND;
        }
        return new BattleAction(enemy, player, type);
    }

    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     *
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        if (actionQueue.isEmpty()) {
            return null;
        }
        BattleAction action = actionQueue.poll();
        String result = "";
        try {
            switch (action.getActionType()) {
                case ATTACK:
                    int dmg = executeAttack(action.getActor(), action.getTarget());
                    result = action.getActor().getName() + " attacked for " + dmg + " damage.";
                    break;
                case SPECIAL:
                    boolean success = executeSpecialAbility(action.getActor(), action.getTarget());
                    if (success) {
                        result = action.getActor().getName() + " used special ability!";
                    }
                    result = "Special ability failed.";
                    break;
                case USE_ITEM:
                    executeUseItem(action.getActor(), action.getItemName());
                    result = action.getActor().getName() + " used " + action.getItemName();
                    break;
                case DEFEND:
                    executeDefend(action.getActor());
                    result = action.getActor().getName() + " is defending.";
                    break;
                case FLEE:
                    if (executeFlee(action.getActor())) {
                        battleEnded = true;
                        result = action.getActor().getName() + " successfully fled!";
                    } else {
                        result = action.getActor().getName() + " failed to flee.";
                    }
                    break;
            }
        } catch (Exception e) {
            result = "Error: " + e.getMessage();
        }
        checkBattleEnd();
        logMessage(result);
        return result;
        // 1. בדוק שהתור לא ריק
        // 2. הוצא פעולה מהתור
        // 3. בצע את הפעולה לפי הסוג שלה
        // 4. בדוק אם הקרב הסתיים
        // 5. רשום ללוג והחזר תיאור
    }

    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     *
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> result = new ArrayList<>();
        while (!actionQueue.isEmpty() && !battleEnded) {
            result.add(processNextAction());
        }
        return result;
    }

    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================

    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     *
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int damage = attacker.calculateAttackDamage();
        if (damage < 1) {
            damage = 1;
        }
        defender.takeDamage(damage);
        return damage;
    }

    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     *
     * @param actor  המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        double r = Math.random();
        if (r > 0.7) {
            return false;
        }
        int base = actor.calculateAttackDamage();
        int damage = (int) Math.round(base * 1.5);
        if (damage < 1) {
            damage = 1;
        }
        target.takeDamage(damage);
        return true;
    }

    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     *
     * @param actor    המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName)
            throws ItemNotFoundException {
        ArrayList<Item> inventory = actor.getInventory();
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                if (item instanceof Potion) {
                    Potion potion = (Potion) item;
                    if (potion.use(actor)) {
                        actor.pushRecentlyUsed(item);
                        return true;
                    }
                }
                return false;
            }
        }
        throw new ItemNotFoundException(itemName);
        // 1. חפש את הפריט במלאי
        // 2. אם זה Potion, השתמש בו
        // 3. הוסף לסטאק של פריטים אחרונים
    }

    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     *
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        logMessage(defender.getName() + " prepares to reduce next damage");
    }

    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     *
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        int diff = fleeing.getLevel() - enemy.getLevel();
        int chance = 30 + diff * 5;
        chance = Math.max(5, Math.min(95, chance));

        if (Math.random() * 100 < chance) {
            battleEnded = true;
            winner = enemy;
            return true;
        }
        return false;
    }

    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================

    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        if (!player.isAlive()) {
            battleEnded = true;
            winner = enemy;
            logMessage(enemy.getName() + " wins!");
        } else if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
            logMessage(player.getName() + " wins!");
        }
    }

    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================

    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     *
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        actions.sort(new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction a1, BattleAction a2) {
                return Integer.compare(a2.getPriority(), a1.getPriority());
            }
        });
    }

    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     *
     * @param actions רשימת הפעולות
     * @param filter  הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> result = new ArrayList<>();
        for (BattleAction action : actions) {
            if (filter.test(action)) {
                result.add(action);
            }
        }
        return result;
    }

    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }

    // ============================================================
    // Utility Methods
    // ============================================================

    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }

    // Getters
    public Character getPlayer() {
        return player;
    }

    public Character getEnemy() {
        return enemy;
    }

    public boolean isBattleEnded() {
        return battleEnded;
    }

    public Character getWinner() {
        return winner;
    }

    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }

    public int getQueueSize() {
        return actionQueue.size();
    }

    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
