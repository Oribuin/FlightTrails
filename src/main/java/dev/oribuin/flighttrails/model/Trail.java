package dev.oribuin.flighttrails.model;

import dev.oribuin.flighttrails.model.effect.TrailEffect;

import java.util.UUID;

public class Trail<T> {

    private final UUID owner;
    private final TrailEffect<T> effect;
    private boolean enabled;

    /**
     * Create new trail data for a user
     *
     * @param owner  The owner of the trail
     * @param effect The effect type 
     */
    public Trail(UUID owner, TrailEffect<T> effect) {
        this.owner = owner;
        this.effect = effect;
        this.enabled = true;
    }

    public UUID getOwner() {
        return owner;
    }

    public TrailEffect<T> getEffect() {
        return effect;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
}
