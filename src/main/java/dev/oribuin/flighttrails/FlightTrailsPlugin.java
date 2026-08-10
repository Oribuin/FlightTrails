package dev.oribuin.flighttrails;

import dev.oribuin.flighttrails.config.ConfigLoader;
import dev.oribuin.flighttrails.config.impl.Config;
import dev.oribuin.flighttrails.config.impl.MySQLConfig;
import dev.oribuin.flighttrails.config.impl.PluginMessages;
import dev.oribuin.flighttrails.listener.PlayerListener;
import dev.oribuin.flighttrails.manager.CommandManager;
import dev.oribuin.flighttrails.manager.DataManager;
import dev.oribuin.flighttrails.model.effect.TrailEffectRegistry;
import dev.oribuin.flighttrails.provider.TrailProvider;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class FlightTrailsPlugin extends JavaPlugin {

    private static FlightTrailsPlugin instance;
    private ConfigLoader loader;
    private CommandManager commandManager;
    private DataManager dataManager;
    private TrailProvider provider;

    @Override
    public void onEnable() {
        instance = this;

        // Load plugin configs
        this.loader = new ConfigLoader();
        this.loader.loadConfig(Config.class, "config");
        this.loader.loadConfig(PluginMessages.class, "messages");
        this.loader.loadConfig(MySQLConfig.class, "database");

        TrailEffectRegistry.init();

        // Load plugin managers
        this.commandManager = new CommandManager(this);
        this.dataManager = new DataManager(this);
        this.provider = new TrailProvider(this);
        this.reload();
        
        // Load plugin listeners
        PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new PlayerListener(this), this);
    }

    public void reload() {
        this.loader.reload();
        this.commandManager.reload(this);
        this.dataManager.reload(this);
        this.provider.reload(this);
    }

    public static FlightTrailsPlugin getInstance() {
        return instance;
    }

    public ConfigLoader getLoader() {
        return loader;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public TrailProvider getProvider() {
        return provider;
    }
}
