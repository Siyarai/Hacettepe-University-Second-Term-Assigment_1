/**
 * Base class for all dungeon rooms.
 * Each room can apply and revert its effect on the player.
 */
public abstract class Room{
    protected boolean isVisited;
    public abstract void applyEffect(Player player);
    public abstract void revertEffect(Player player);
}
// Restores 15 HP to the player. Health cannot exceed 100.
class HealingRoom extends Room{
    private int healingAmount = 15;
    private int previousHealth;
    @Override
    public void applyEffect(Player player) {
        previousHealth = player.getHealth();
        // cap at 100 to avoid overhealing
        if (previousHealth + healingAmount > 100) {
            player.setHealth(100);
        } else {
            player.setHealth(previousHealth + healingAmount);
        }
    }
    @Override
    public void revertEffect(Player player) {
        player.setHealth(previousHealth);
    }
}
// Deals 20 damage to the player, reduced by active shield.
class TrapRoom extends Room {
    private int damage = 20;
    private int appliedDamage = 0;
    private int previousShieldValue = 0;
    @Override
    public void applyEffect(Player player) {
        previousShieldValue = player.getActiveShieldValue();
        int totalDamage = damage - previousShieldValue; // shield reduces incoming damage
        appliedDamage = totalDamage;
        player.setHealth(player.getHealth() - totalDamage);
        player.setActiveShieldValue(0); // shield is consumed after taking a hit
    }
    @Override
    public void revertEffect(Player player) {
        // restore health and shield to pre-entry state for backtracking
        player.setHealth(player.getHealth() + appliedDamage);
        player.setActiveShieldValue(previousShieldValue);
    }
}
// Deals 30 damage to the player, reduced by active shield.
class MonsterRoom extends Room {
    private int damage = 30;
    private int appliedDamage = 0;
    private int previousShieldValue = 0;
    @Override
    public void applyEffect(Player player) {
        previousShieldValue = player.getActiveShieldValue();
        int totalDamage = damage - previousShieldValue; // shield reduces incoming damage
        appliedDamage = totalDamage;
        player.setHealth(player.getHealth() - totalDamage);
        player.setActiveShieldValue(0); // shield is consumed after taking a hit
    }
    @Override
    public void revertEffect(Player player) {
        // restore health and shield to pre-entry state for backtracking
        player.setHealth(player.getHealth() + appliedDamage);
        player.setActiveShieldValue(previousShieldValue);
    }
}
// Does nothing when entered.
class EmptyRoom extends Room {
    @Override
    public void applyEffect(Player player) {
        // No effect for empty room
    }

    @Override
    public void revertEffect(Player player) {
        // No effect to revert for empty room
    }
    
}
// The goal room. Player must have the key to complete the dungeon.
class ExitRoom extends Room {
    @Override
    public void applyEffect(Player player) {
        if (player.hasKey()) {
            // Player can exit the dungeon
        } else {
            // Player cannot exit, maybe show a message or prevent movement
        }
    }

    @Override
    public void revertEffect(Player player) {
        // No effect to revert for exit room
    }
}
// Gives the key to the player upon entry.
class KeyRoom extends Room {
    private boolean keyStatus;
    @Override
    public void applyEffect(Player player) {
        keyStatus = player.hasKey();
        player.setHasKey(true);
    }
    @Override
    public void revertEffect(Player player) {
        player.setHasKey(keyStatus);
    }
}
// A room that contains an artifact, applied immediately on entry.
class ArtifactRoom extends Room{
    private Artifact artifactInside;
    public ArtifactRoom(Artifact artifact) {
        this.artifactInside = artifact;
    }

    @Override
    public void applyEffect(Player player) {
        artifactInside.applyTo(player);
    }
    @Override
    public void revertEffect(Player player) {
        artifactInside.revertFrom(player);
    }
}