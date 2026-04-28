// Defines the contract for all collectible artifacts in the dungeon.
public interface Artifact {
    void applyTo(Player player);
    void revertFrom(Player player);
}
// Provides a shield that blocks 6 damage on the next hit.
class ArmorRelic implements Artifact {
    private int previousShieldValue = 0;
    @Override
    public void applyTo(Player player) {
        previousShieldValue = player.getActiveShieldValue();
        player.setActiveShieldValue(6);
    }
    @Override
    public void revertFrom(Player player) {
        player.setActiveShieldValue(previousShieldValue);
    }
}
// Provides a shield that blocks 4 damage on the next hit.
class BoostRelic implements Artifact {
    private int previousShieldValue = 0;
    @Override
    public void applyTo(Player player) {
        previousShieldValue = player.getActiveShieldValue();
        player.setActiveShieldValue(4);
    }

    @Override
    public void revertFrom(Player player) {
        player.setActiveShieldValue(previousShieldValue);
    }
}
// Instantly heals the player for 10 HP on pickup.
class RelicHeal implements Artifact {
    private int previousHealth = 0;
    @Override
    public void applyTo(Player player) {
        previousHealth = player.getHealth();
        if (previousHealth + 10 > 100) {
            player.setHealth(100);
        } else {
            player.setHealth(previousHealth + 10);
        }
    }

    @Override
    public void revertFrom(Player player) {
        player.setHealth(previousHealth);
    }
}