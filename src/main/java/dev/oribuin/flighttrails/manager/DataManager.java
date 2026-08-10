package dev.oribuin.flighttrails.manager;

import com.google.gson.Gson;
import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.config.impl.MySQLConfig;
import dev.oribuin.flighttrails.database.connector.DatabaseConnector;
import dev.oribuin.flighttrails.database.connector.MySQLConnector;
import dev.oribuin.flighttrails.database.connector.SQLiteConnector;
import dev.oribuin.flighttrails.model.Trail;
import dev.oribuin.flighttrails.model.effect.TrailEffect;
import dev.oribuin.flighttrails.scheduler.PluginScheduler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DataManager implements Manager {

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
     * The task that runs when the plugin is disabled, usually takes priority over {@link Manager#reload(FlightTrailsPlugin)}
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

    public void saveTrail(Trail<?> trail) {
        this.async(() -> this.connector.connect(connection -> {
            TrailEffect<?> effect = trail.getEffect();
            try (PreparedStatement statement = connection.prepareStatement(SAVE_USER)) {
                statement.setString(1, trail.getOwner().toString());
                statement.setBoolean(2, trail.isEnabled());
                statement.setString(3, trail.getEffect().getParticleId());
                statement.setString(4, effect.getExtraAsString());
                statement.executeUpdate();
            }
        }));
    }

    public CompletableFuture<Trail<?>> getTrail(UUID owner) {
        return CompletableFuture.supplyAsync(() -> {
            try (
                    Connection connection = this.connector.connect();
                    PreparedStatement statement = connection.prepareStatement(GET_USER)
            ) {
                statement.setString(1, owner.toString());
                ResultSet result = statement.executeQuery();
                if (!result.next()) return null;

                return Trail.construct(owner, result);
            } catch (SQLException ex) {
                this.plugin.getLogger().warning("Failed to get trail data for user[" + owner + "]: " + ex.getMessage());
                return null;
            }
        });
    }

    public CompletableFuture<Map<UUID, Trail<?>>> loadUsers(List<UUID> uuids) {
        return CompletableFuture.supplyAsync(() -> {
            Map<UUID, Trail<?>> results = new HashMap<>();

            try (
                    Connection connection = this.connector.connect();
                    PreparedStatement statement = connection.prepareStatement(GET_USER)
            ) {

                for (UUID uuid : uuids) {
                    statement.setString(1, uuid.toString());
                    ResultSet result = statement.executeQuery();
                    if (result.next()) {
                        results.put(uuid, Trail.construct(uuid, result));
                    }
                }
            } catch (SQLException ignored) {
                
            }
            return results;
        });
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
            "`enabled` BOOLEAN NOT NULL DEFAULT FALSE, " +
            "`particle` VARCHAR(50) NOT NULL," +
            "`data` VARCHAR(256) NULL" +
            ");";

    private final String SAVE_USER = "REPLACE INTO `flighttrails_users` " +
            "(`uuid`, `enabled`, `particle`, `data`) " +
            "VALUES(?, ?, ?, ?)";

    private final String GET_USER = "SELECT * FROM `flighttrails_users` WHERE `uuid` = ?";

}
