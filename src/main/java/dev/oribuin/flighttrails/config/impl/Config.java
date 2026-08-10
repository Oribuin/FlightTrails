package dev.oribuin.flighttrails.config.impl;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.model.effect.TrailEffect;
import dev.oribuin.flighttrails.model.effect.TrailEffectRegistry;
import org.bukkit.Particle;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal"})
public class Config {

    private DefaultEffect defaultEffect = new DefaultEffect();
    private int tickDelay = 200;
    private List<String> disabledWorlds = new ArrayList<>(List.of("disabled_world_1"));
    private List<Particle> disabledParticles = new ArrayList<>(List.of(
            Particle.BLOCK_MARKER,
            Particle.ELDER_GUARDIAN,
            Particle.FLAME
    ));

    @ConfigSerializable
    public static class DefaultEffect {
        private boolean enabled;
        private Particle particle;
        private String extra;

        public DefaultEffect() {
            this.enabled = true;
            this.particle = Particle.DUST;
            this.extra = "#93bc80";
        }

        public <T> TrailEffect<T> getDefault() {
            return TrailEffectRegistry.get(particle, extra);
        }

        public boolean isEnabled() {
            return enabled;
        }

        public Particle getParticle() {
            return particle;
        }

        public String getExtra() {
            return extra;
        }
    }

    public static Config get() {
        return FlightTrailsPlugin.getInstance().getLoader().get(Config.class);
    }

    public DefaultEffect getDefaultEffect() {
        return defaultEffect;
    }

    public int getTickDelay() {
        return tickDelay;
    }

    public List<String> getDisabledWorlds() {
        return disabledWorlds;
    }

    public List<Particle> getDisabledParticles() {
        return disabledParticles;
    }
}
