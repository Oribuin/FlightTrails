package dev.oribuin.flighttrails.manager;

import com.google.gson.Gson;
import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.config.impl.MySQLConfig;
import dev.oribuin.flighttrails.database.connector.DatabaseConnector;
import dev.oribuin.flighttrails.database.connector.MySQLConnector;
import dev.oribuin.flighttrails.database.connector.SQLiteConnector;
import dev.oribuin.flighttrails.model.Trail;
import dev.oribuin.flighttrails.scheduler.PluginScheduler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataManager implements Manager {

    private static final String USERS_PREFIX = "flighttrails_users";
    private static final Gson GSON = new Gson();

    private final FlightTrailsPlugin plugin;
    private DatabaseConnector connector;

    public DataManager(FlightTrailsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * The task that runs when the plugin is loaded/reloaded
     *
     * @param plugin The plugin reloading
     */
    @Override
    public void reload(FlightTrailsPlugin plugin) {
        this.disable(plugin);

        MySQLConfig sqlConfig = MySQLConfig.get();
        if (sqlConfig.isEnabled()) {
            String hostname = sqlConfig.getHostname();
            int port = sqlConfig.getPort();
            String database = sqlConfig.getDatabaseName();
            String username = sqlConfig.getUsername();
            String password = sqlConfig.getPassword();
            boolean useSSL = sqlConfig.useSSL();
            int poolSize = sqlConfig.getConnectionPoolSize();

            this.connector = new MySQLConnector(this.plugin, hostname, port, database, username, password, useSSL, poolSize);
            this.plugin.getLogger().info("Data manager connected using MySQL.");
        } else {
            this.connector = new SQLiteConnector(this.plugin);
            this.connector.cleanup();
            this.plugin.getLogger().info("Data manager connected using SQLite.");
        }

        // Create the initial table for the plugin
        this.connector.connect(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(CREATE_TABLE)) {
                statement.executeUpdate();
            }
        });
    }

    /**
     * The task that runs when the plugin is disabled, usually takes priority over {@link Manager#reload(FishingPlugin)}
     *
     * @param plugin The plugin being disabled
     */
    public void disable(FlightTrailsPlugin plugin) {
        if (this.connector != null) {
            // Wait for all connections to finish
            long now = System.currentTimeMillis();
            long deadline = now + 5000;
            synchronized (this.connector.getLock()) {
                while (!this.connector.isFinished() && now < deadline) {
                    try {
                        this.connector.getLock().wait(deadline - now);
                        now = System.currentTimeMillis();
                    } catch (InterruptedException ex) {
                        this.plugin.getLogger().severe("Interrupted error occurred: " + ex.getMessage());
                    }
                }
            }

            this.connector.closeConnection();
        }
    }
    
    /**
     * Run a task asynchronously
     *
     * @param runnable The task to run
     */
    public void async(Runnable runnable) {
        PluginScheduler.get().runTaskAsync(runnable);
    }

    // SQL Queries
    private final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS `flighttrails_users` (" +
                                        "`uuid` VARCHAR(36) NOT NULL PRIMARY KEY," +
                                        "`particle` INT NOT NULL," +
                                        "`data` INT NOT NULL," +
                                        "`experience` INT NOT NULL," +
                                        "`skill_points` INT NOT NULL," +
                                        "`skills` TEXT NOT NULL" +
                                        ");";
    private final String SAVE_USER = "REPLACE INTO `fishingplugin_users` " +
                                     "(`uuid`, `entropy`, `level`, `experience`, `skill_points`, `skills`) " +
                                     "VALUES(?, ?, ?, ?, ?, ?)";


}
