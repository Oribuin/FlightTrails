package dev.oribuin.flighttrails.model.effect;

import dev.oribuin.flighttrails.config.impl.Config;
import dev.oribuin.flighttrails.model.TrailDataType;
import dev.oribuin.flighttrails.util.TrailUtils;
import org.bukkit.Particle;

import java.util.HashMap;
import java.util.Map;

import static dev.oribuin.flighttrails.model.TrailDataTypes.COLOR_TYPE;
import static dev.oribuin.flighttrails.model.TrailDataTypes.MATERIAL_TYPE;
import static dev.oribuin.flighttrails.model.TrailDataTypes.TRANSITION_TYPE;

public class TrailEffectRegistry {

    public static final Map<Particle, TrailEffectSupplier<?>> TRAIL_EFFECTS = new HashMap<>();

    /**
     * Initialize the trail effect registry
     */
    public static void init() {
        TRAIL_EFFECTS.clear();

        // region Register the funky ones manually
        register("dust", COLOR_TYPE);
        register("dust_transition", TRANSITION_TYPE);
        register("item", MATERIAL_TYPE);
        register("block", MATERIAL_TYPE);
        register("falling_dust", MATERIAL_TYPE);
        register("dust_pillar", MATERIAL_TYPE);
        register("block_crumble", MATERIAL_TYPE);
        register("block_marker", MATERIAL_TYPE);
        register("spell", COLOR_TYPE);
        register("instant_effect", COLOR_TYPE);
        // endregion

        // Register all the particles otherwise
        for (Particle particle : Particle.values()) {
            if (TRAIL_EFFECTS.containsKey(particle)) continue;
            if (Config.get().getDisabledParticles().contains(particle)) continue;
            // TODO: Config setting for disabled particles
            register(particle);
        }
    }

    /**
     * Establish a new trail effect for the plugin to use
     *
     * @param particleId The particle to use
     * @param data       the data for the particle if applicable
     * @param <T>        The type of data the particle has
     * @return The trail effect if available
     */
    @SuppressWarnings("unchecked")
    public static <T> TrailEffect<T> get(String particleId, T data) {
        Particle particle = TrailUtils.getEnum(Particle.class, particleId);
        if (particle == null) return null;
        if (!TRAIL_EFFECTS.containsKey(particle)) return null;

        TrailEffectSupplier<T> effectSupplier = (TrailEffectSupplier<T>) TRAIL_EFFECTS.get(particle);
        return effectSupplier.establish(data);
    }

    /**
     * Establish a new trail effect for the plugin to use
     *
     * @param particle The particle to use
     * @param data       the data for the particle if applicable
     * @param <T>        The type of data the particle has
     * @return The trail effect if available
     */
    @SuppressWarnings("unchecked")
    public static <T> TrailEffect<T> get(Particle particle, String data) {
        TrailEffectSupplier<?> supplier = TRAIL_EFFECTS.get(particle);
        if (supplier == null) return null;

        return (TrailEffect<T>) supplier.establish(data);
    }

    /**
     * Register a new trail type within the plugin registry
     *
     * @param particleId    The particle to register
     * @param trailDataType The data type for the effect
     * @param <T>           The type of data it may need
     */
    public static <T> void register(String particleId, TrailDataType<T> trailDataType) {
        Particle particle = TrailUtils.getEnum(Particle.class, particleId);
        if (particle == null) return;

        TRAIL_EFFECTS.put(particle, new TrailEffectSupplier<>(particle, trailDataType));
    }

    /**
     * Register a new trail type within the plugin registry
     *
     * @param particle The particle to register
     * @param <T>      The type of data it may need
     */
    public static <T> void register(Particle particle) {
        TRAIL_EFFECTS.put(particle, new TrailEffectSupplier<T>(particle, null));
    }

    /**
     * Create a new trail effect supplier
     *
     * @param particle The effect particle
     * @param dataType THe particle data type
     * @param <T>      The data if available
     */
    public record TrailEffectSupplier<T>(Particle particle, TrailDataType<T> dataType) {
        public TrailEffect<T> establish(T data) {
            if (data == null || dataType == null) return new TrailEffect<>(particle);
            return new TrailEffect<>(particle, data, dataType);
        }
        
        public TrailEffect<T> establish(String data) {
            if (data == null || dataType == null) return new TrailEffect<>(particle);
            return new TrailEffect<>(particle, dataType.deserialize(data), dataType);
        }

    }

}
