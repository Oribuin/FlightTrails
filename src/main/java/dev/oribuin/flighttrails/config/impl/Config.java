package dev.oribuin.flighttrails.config.impl;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import org.bukkit.Particle;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.ArrayList;
import java.util.List;

@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal"})
public class Config {

    private List<String> disabledWorlds = new ArrayList<>(List.of("disabled_world_1"));
    private List<Particle> disabledParticles = new ArrayList<>(List.of(
            Particle.BLOCK_MARKER,
            Particle.ELDER_GUARDIAN,
            Particle.FLAME
    ));


    public static Config get() {
        return FlightTrailsPlugin.getInstance().getConfigLoader().get(Config.class);
    }
}
