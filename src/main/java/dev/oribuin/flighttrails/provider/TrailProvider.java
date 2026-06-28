package dev.oribuin.flighttrails.provider;

import dev.oribuin.flighttrails.model.Trail;
import dev.oribuin.flighttrails.scheduler.PluginScheduler;
import dev.oribuin.flighttrails.scheduler.task.ScheduledTask;
import dev.oribuin.flighttrails.util.math.VectorUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.nio.channels.NonWritableChannelException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.UnknownFormatConversionException;
import java.util.concurrent.TimeUnit;

public class TrailProvider {

    private static TrailProvider instance;
    private final Map<UUID, Trail<?>> activeTrails;

    public TrailProvider() {
        instance = this;

        this.activeTrails = new LinkedHashMap<>();
        PluginScheduler.get().runTaskTimerAsync(() -> {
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
        }, 1, 1, TimeUnit.SECONDS); // TODO: Config 

    }

}
