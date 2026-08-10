package dev.oribuin.flighttrails.command.impl;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.command.TrailCommand;
import dev.oribuin.flighttrails.config.impl.PluginMessages;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class ReloadCommand implements TrailCommand {

    private final FlightTrailsPlugin plugin;

    /**
     * Create a new command instance with the provided plugin instance.
     *
     * @param plugin The plugin instance.
     */
    public ReloadCommand(FlightTrailsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Open the main fishing menu for the player
     *
     * @param sender The sender running the command
     */
    @Command("flighttrails|flytrails|ft reload")
    @Permission("flighttrails.reload")
    @CommandDescription("Reloads the plugin")
    public void reload(CommandSender sender) {
        long start = System.currentTimeMillis();
        this.plugin.reload();
        PluginMessages.get().getReload().send(sender, "time", System.currentTimeMillis() - start);
    }


}
