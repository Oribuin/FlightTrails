package dev.oribuin.flighttrails.provider;

import dev.oribuin.flighttrails.FlightTrailsPlugin;
import dev.oribuin.flighttrails.config.impl.Config;
import dev.oribuin.flighttrails.model.Trail;
import dev.oribuin.flighttrails.model.effect.TrailEffect;
import dev.oribuin.flighttrails.scheduler.PluginScheduler;
import dev.oribuin.flighttrails.scheduler.task.ScheduledTask;
import dev.oribuin.flighttrails.util.math.VectorUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class TrailProvider {

    private final FlightTrailsPlugin plugin;
    private final Map<UUID, Trail<?>> activeTrails;
    private ScheduledTask task;

    public TrailProvider(FlightTrailsPlugin plugin) {
        this.plugin = plugin;
        this.activeTrails = new LinkedHashMap<>();

        // Load the active users on the server
        List<UUID> active = Bukkit.getOnlinePlayers().stream().map(Player::getUniqueId).toList();
        this.plugin.getDataManager().loadUsers(active).thenAccept(this.activeTrails::putAll);
    }

    public void reload(FlightTrailsPlugin plugin) {
         long tickDelay = Config.get().getTickDelay();
        if (this.task != null) this.task.cancel();
        if (this.activeTrails.isEmpty()) return; // don't start the task if nothing is there
        this.task = PluginScheduler.get().runTaskTimerAsync(() -> {
            if (this.activeTrails.isEmpty()) return;

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.isFlying() && !player.isGliding()) continue;
                if (player.getGameMode() == GameMode.SPECTATOR) continue;
                if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) continue;
                if (player.hasMetadata("vanished")) continue;

                Trail<?> trail = this.activeTrails.get(player.getUniqueId());
                if (trail == null || !trail.isEnabled()) return;

                // TODO: Check for disabled world
                // TODO: Check if plugin would prefer only viewer sees trail
                // TODO: Config setting for glide effect

                Location location = player.getLocation();
                if (player.isFlying()) {
                    trail.getEffect().play(location, null);
                    continue;
                }

                double distanceFromFeetCenter = 1.2;

                Vector leftWing = VectorUtils.rotateVector(new Vector(-0.25, -0.5, distanceFromFeetCenter), location.getYaw(), location.getPitch());
                Vector rightWing = VectorUtils.rotateVector(new Vector(-0.25, -0.5, -distanceFromFeetCenter), location.getYaw(), location.getPitch());

                trail.getEffect().play(location.clone().subtract(leftWing), null); // TODO: Config for receivers
                trail.getEffect().play(location.clone().subtract(rightWing), null); // TODO: Config for receivers
            }
        }, tickDelay, tickDelay, TimeUnit.MILLISECONDS); // TODO: Config
    }

    /**
     * Save a trail into the plugin
     *
     * @param trail The trail to save
     * @param <T>   The type of data for the trail
     */
    public <T> void saveTrail(Trail<T> trail) {
        this.activeTrails.put(trail.getOwner(), trail);
        this.plugin.getDataManager().saveTrail(trail);
        
        if (this.task == null ||this.task.isCancelled()) this.reload(this.plugin); // restarts task when people are 
    }

    /**
     * Get a trail from a user in the plugin
     *
     * @param owner The owner of the trail
     * @return The default value
     */
    public Trail<?> getTrail(UUID owner) {
        return this.activeTrails.computeIfAbsent(owner, uuid -> {
            boolean enabled = Config.get().getDefaultEffect().isEnabled();
            TrailEffect<?> effect = Config.get().getDefaultEffect().getDefault();
            if (effect == null) return null;

            return new Trail<>(owner, enabled, effect);
        });
    }

    /**
     * Save the owner's trail data and unload it from the cache
     *
     * @param owner The owner of the trail
     */
    public void saveAndUnload(UUID owner) {
        Trail<?> trail = this.activeTrails.remove(owner);
        if (trail != null) this.plugin.getDataManager().saveTrail(trail);
        
        if (this.activeTrails.isEmpty()) this.task.cancel();
    }

}
