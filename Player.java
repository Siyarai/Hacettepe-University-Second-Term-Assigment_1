/**
 * Represents the player navigating the dungeon.
 * Tracks health, key possession and active shield.
 */
public class Player {
    private int health;
    private boolean hasKey;
    private int activeShieldValue;

    public Player(int health) {
        this.health = health;
        this.hasKey = false;
        this.activeShieldValue = 0;
    }
    // return current health of the player
    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }
    // return true if the player has collected the key
    public boolean hasKey() {
        return hasKey;
    }
    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }
    public int getActiveShieldValue() {
        return activeShieldValue;
    }
    public void setActiveShieldValue(int activeShieldValue) {
        this.activeShieldValue = activeShieldValue;
    }
}
