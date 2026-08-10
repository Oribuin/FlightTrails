package dev.oribuin.flighttrails.command.impl;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.command.TrailCommand;
import dev.oribuin.flighttrails.config.impl.PluginMessages;
import dev.oribuin.flighttrails.model.Trail;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class ToggleCommand implements TrailCommand {

    private final FlightTrailsPlugin plugin;

    /**
     * Create a new command instance with the provided plugin instance.
     *
     * @param plugin The plugin instance.
     */
    public ToggleCommand(FlightTrailsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Open the main fishing menu for the player
     *
     * @param sender The sender running the command
     */
    @Command("flighttrails|flytrails|ft toggle")
    @Permission("flighttrails.toggle")
    @CommandDescription("Toggles the user's flight trail")
    public void toggleSelf(Player sender) {
        Trail<?> trail = this.plugin.getProvider().getTrail(sender.getUniqueId());
        if (trail == null) {
            sender.sendMessage("Player does not have any trails");
            return;
        }
        
        trail.setEnabled(!trail.isEnabled());
        this.plugin.getProvider().saveTrail(trail);
        sender.sendMessage("You have now set your flight trails to: " + (trail.isEnabled() ? "enabled" : "disabled"));
    }


}
