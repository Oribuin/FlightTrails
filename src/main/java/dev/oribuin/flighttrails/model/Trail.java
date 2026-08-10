package dev.oribuin.flighttrails.model;

import dev.oribuin.flighttrails.model.effect.TrailEffect;
import dev.oribuin.flighttrails.model.effect.TrailEffectRegistry;
import dev.oribuin.flighttrails.util.TrailUtils;
import org.bukkit.Particle;

import java.sql.ResultSet;
import java.sql.SQLException;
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

    /**
     * Create new trail data for a user
     *
     * @param owner  The owner of the trail
     * @param effect The effect type
     */
    public Trail(UUID owner, boolean enabled, TrailEffect<T> effect) {
        this.owner = owner;
        this.enabled = enabled;
        this.effect = effect;
    }

    /**
     * Construct a new trail from a SQL ResultSet
     *
     * @param owner  The owner of the trail
     * @param result The resultset to retrieve the trail from
     * @return The resulting trail
     * @throws SQLException Any exceptions that may occur
     */
    public static Trail<?> construct(UUID owner, ResultSet result) throws SQLException {
        boolean enabled = result.getBoolean("enabled");
        Particle particle = TrailUtils.getEnum(Particle.class, result.getString("particle"));
        String extra = result.getString("data");
        TrailEffect<?> effect = new TrailEffect<>(particle);
        if (extra != null) effect = TrailEffectRegistry.get(particle, extra);

        return new Trail<>(owner, enabled, effect);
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
