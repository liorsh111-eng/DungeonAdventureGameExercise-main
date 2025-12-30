package game;

import model.exceptions.InvalidActionException;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת את מפת המבוך.
 * משתמשת ב-HashMap למיפוי מזהי מיקום לאובייקטי GameLocation.
 */
public class DungeonMap {

    // HashMap ממזהה מיקום לאובייקט המיקום
    private HashMap<String, GameLocation> locations;
    private String currentLocationId;
    private String startLocationId;
    private String bossLocationId;

    public DungeonMap() {
        this.locations = new HashMap<>();
        this.currentLocationId = null;
        this.startLocationId = null;
        this.bossLocationId = null;
    }

    // ============================================================
    // TODO: ניהול מפה
    // ============================================================

    /**
     * TODO: מימוש addLocation
     * מוסיף מיקום חדש למפה.
     * אם זה המיקום הראשון, מגדיר אותו כנקודת ההתחלה.
     *
     * @param location המיקום להוספה
     */
    public void addLocation(GameLocation location) {
        if (location == null) {
            return;
        }
        locations.put(location.getId(), location);
        startLocationId = location.getId();
        currentLocationId = location.getId();
        location.markAsVisited();

    }

    /**
     * TODO: מימוש connectLocations
     * מחבר שני מיקומים זה לזה (דו-כיווני).
     *
     * @param locationId1 מזהה מיקום ראשון
     * @param locationId2 מזהה מיקום שני
     * @throws InvalidActionException אם אחד המיקומים לא קיים
     */
    public void connectLocations(String locationId1, String locationId2)
            throws InvalidActionException {
        if (!locations.containsKey(locationId1) || !locations.containsKey(locationId2)) {
            throw new InvalidActionException("location do not exist: ", locationId1);
        }
        GameLocation loc1 = locations.get(locationId1);
        GameLocation loc2 = locations.get(locationId2);
        loc1.addConnection(locationId2);
        loc2.addConnection(locationId1);
    }

    /**
     * TODO: מימוש getLocation
     * מחזיר מיקום לפי מזהה.
     *
     * @param locationId מזהה המיקום
     * @return המיקום, או null אם לא קיים
     */
    public GameLocation getLocation(String locationId) {
        return locations.get(locationId);
    }

    /**
     * TODO: מימוש getCurrentLocation
     * מחזיר את המיקום הנוכחי.
     *
     * @return המיקום הנוכחי
     */
    public GameLocation getCurrentLocation() {
        return locations.get(currentLocationId);
    }

    /**
     * TODO: מימוש moveTo
     * מזיז את השחקן למיקום אחר.
     * ניתן לזוז רק למיקום מחובר!
     *
     * @param locationId מזהה המיקום החדש
     * @throws InvalidActionException אם המיקום לא קיים או לא מחובר
     */
    public void moveTo(String locationId) throws InvalidActionException {
        if (!locations.containsKey(locationId)) {
            throw new InvalidActionException("Location does not exist", locationId);
        }
        GameLocation current = getCurrentLocation();
        if (!current.isConnectedTo(locationId)) {
            throw new InvalidActionException("Location is not connected", current.getId());
        }
        currentLocationId = locationId;
        locations.get(locationId).markAsVisited();
    }

    /**
     * TODO: מימוש getAccessibleLocations
     * מחזיר רשימה של כל המיקומים שניתן להגיע אליהם מהמיקום הנוכחי.
     *
     * @return רשימת מיקומים נגישים
     */
    public ArrayList<GameLocation> getAccessibleLocations() {
        ArrayList<GameLocation> result = new ArrayList<>();
        GameLocation current = getCurrentLocation();
        for (String id : current.getConnectedLocationIds()) {
            result.add(locations.get(id));
        }
        return result;
    }

    /**
     * TODO: מימוש getVisitedLocations
     * מחזיר רשימה של כל המיקומים שכבר ביקרנו בהם.
     *
     * @return רשימת מיקומים מבוקרים
     */
    public ArrayList<GameLocation> getVisitedLocations() {
        ArrayList<GameLocation> result = new ArrayList<>();
        for (GameLocation location : locations.values()) {
            if (location.isVisited()) {
                result.add(location);
            }
        }
        return result;
    }

    /**
     * TODO: מימוש getUnvisitedLocations
     * מחזיר רשימה של כל המיקומים שעוד לא ביקרנו בהם.
     *
     * @return רשימת מיקומים לא מבוקרים
     */
    public ArrayList<GameLocation> getUnvisitedLocations() {
        ArrayList<GameLocation> result = new ArrayList<>();
        for (GameLocation location : locations.values()) {
            if (!location.isVisited()) {
                result.add(location);
            }
        }
        return result;

    }

    /**
     * TODO: מימוש getLocationsByDangerLevel
     * מחזיר HashMap שממפה רמת סכנה לרשימת מיקומים.
     *
     * @return HashMap של (Integer -> ArrayList של GameLocation)
     */
    public HashMap<Integer, ArrayList<GameLocation>> getLocationsByDangerLevel() {
        HashMap<Integer, ArrayList<GameLocation>> map = new HashMap<>();
        for (GameLocation location : locations.values()) {
            int danger = location.getDangerLevel();
            if (!map.containsKey(danger)) {
                map.put(danger, new ArrayList<>());
            }
            map.get(danger).add(location);
        }
        return map;
    }

    /**
     * TODO: מימוש getExplorationProgress
     * מחזיר את אחוז ההתקדמות בחקירת המפה.
     *
     * @return אחוז בין 0.0 ל-1.0
     */
    public double getExplorationProgress() {
        if (locations.isEmpty()) {
            return 0.0;
        }
        int visited = 0;
        for (GameLocation location : locations.values()) {
            if (location.isVisited()) {
                visited++;
            }
        }
        return (double) visited / locations.size();
    }

    // Setters for special locations
    public void setStartLocation(String locationId) {
        this.startLocationId = locationId;
        this.currentLocationId = locationId;
        if (locations.containsKey(locationId)) {
            locations.get(locationId).markAsVisited();
        }
    }

    public void setBossLocation(String locationId) {
        this.bossLocationId = locationId;
        if (locations.containsKey(locationId)) {
            locations.get(locationId).setHasMaster(true);
        }
    }

    // Getters
    public String getCurrentLocationId() {
        return currentLocationId;
    }

    public String getStartLocationId() {
        return startLocationId;
    }

    public String getBossLocationId() {
        return bossLocationId;
    }

    public int getTotalLocations() {
        return locations.size();
    }

    public HashMap<String, GameLocation> getAllLocations() {
        return new HashMap<>(locations);
    }
}
