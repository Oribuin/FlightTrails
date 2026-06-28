package dev.oribuin.flighttrails.manager;

import dev.oribuin.flighttrails.FlightTrailsPlugin;

public interface Manager {

    /**
     * The task that runs when the plugin is loaded/reloaded
     *
     * @param plugin The plugin reloading
     */
    default void reload(FlightTrailsPlugin plugin) {
    }

    /**
     * The task that runs when the plugin is disabled, usually takes priority over {@link Manager#reload(FlightTrailsPlugin)}
     *
     * @param plugin The plugin being disabled
     */
    default void disable(FlightTrailsPlugin plugin) {
    }

}
