package dev.oribuin.flighttrails.listener;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.model.Trail;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final FlightTrailsPlugin plugin;

    public PlayerListener(FlightTrailsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Load the user's trail data within the plugin
     *
     * @param event The player join event
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onJoin(PlayerJoinEvent event) {
        Trail<?> trail = this.plugin.getProvider().getTrail(event.getPlayer().getUniqueId());
        this.plugin.getProvider().saveTrail(trail);
    }

    /**
     * Unload the user's cached data and save it into the database
     *
     * @param event The player join event
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onJoin(PlayerQuitEvent event) {
        this.plugin.getProvider().saveAndUnload(event.getPlayer().getUniqueId());
    }

}
