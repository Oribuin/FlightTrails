package dev.oribuin.flighttrails;

import org.bukkit.plugin.java.JavaPlugin;

public class FlightTrailsPlugin extends JavaPlugin {
    
    private static FlightTrailsPlugin instance;

    public static FlightTrailsPlugin getInstance() {
        return instance;
    }
}
