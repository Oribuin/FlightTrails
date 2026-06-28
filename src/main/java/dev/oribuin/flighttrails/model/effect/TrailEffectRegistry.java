package dev.oribuin.flighttrails.model.effect;

import dev.oribuin.flighttrails.util.TrailUtils;
import org.bukkit.Particle;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class TrailEffectRegistry {

    public static final Map<Particle, TrailEffectSupplier<?>> TRAIL_EFFECTS = new HashMap<>();

    /**
     * Initialize the trail effect registry
     */
    public static void init() {
        TRAIL_EFFECTS.clear();

        // region Register the funky ones manually
        register("dust", TrailEffect::new);
        register("dust_transition", TrailEffect::new);
        register("item", TrailEffect::new);
        register("block", TrailEffect::new);
        register("falling_dust", TrailEffect::new);
        register("dust_pillar", TrailEffect::new);
        register("block_crumble", TrailEffect::new);
        register("block_marker", TrailEffect::new);
        register("spell", TrailEffect::new);
        register("instant_effect", TrailEffect::new);
        // endregion

        // Register all the particles otherwise
        for (Particle particle : Particle.values()) {
            if (TRAIL_EFFECTS.containsKey(particle)) continue;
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
     * Register a new trail type within the plugin registry
     *
     * @param particleId The particle to register
     * @param supplier   The supplier for the particle
     * @param <T>        The type of data it may need
     */
    public static <T> void register(String particleId, BiFunction<Particle, T, TrailEffect<T>> supplier) {
        Particle particle = TrailUtils.getEnum(Particle.class, particleId);
        if (particle == null) return;

        TRAIL_EFFECTS.put(particle, new TrailEffectSupplier<T>(data -> supplier.apply(particle, data)));
    }

    /**
     * Register a new trail type within the plugin registry
     *
     * @param particle The particle to register
     * @param <T>      The type of data it may need
     */
    public static <T> void register(Particle particle) {
        TRAIL_EFFECTS.put(particle, new TrailEffectSupplier<T>(data -> new TrailEffect<>(particle)));
    }

    /**
     * Create a new trail effect supplier
     *
     * @param function The function for the trail effect
     * @param <T>      The data if available
     */
    public record TrailEffectSupplier<T>(Function<T, TrailEffect<T>> function) {
        public TrailEffect<T> establish(T data) {
            return function.apply(data);
        }
    }
    
}
