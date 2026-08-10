package dev.oribuin.flighttrails.model.effect;

import com.destroystokyo.paper.ParticleBuilder;
import dev.oribuin.flighttrails.model.TrailDataType;
import dev.oribuin.flighttrails.util.TrailUtils;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public final class TrailEffect<T> {

    private final String particleId;
    private final T extra;
    private Particle particle;
    private ParticleBuilder builder;
    private Function<String, T> deserializer;
    private Function<T, String> serializer;

    /**
     * Create a new trail effect for the plugin
     *
     * @param particleId The particle id
     * @param extra      Any extra data for the particle
     */
    public TrailEffect(String particleId, T extra, Function<String, T> deserializer, Function<T, String> serializer) {
        this.particleId = particleId;
        this.particle = TrailUtils.getEnum(Particle.class, this.particleId);
        this.extra = extra;
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    /**
     * Create a new trail effect for the plugin
     *
     * @param particleId The particle id
     * @param extra      Any extra data for the particle
     */
    public TrailEffect(String particleId, T extra, TrailDataType<T> dataType) {
        this.particleId = particleId;
        this.particle = TrailUtils.getEnum(Particle.class, this.particleId);
        this.extra = extra;
        this.serializer = dataType::serialize;
        this.deserializer = dataType::deserialize;
    }

    /**
     * Create a new trail effect for the plugin
     *
     * @param particle The particle id
     * @param extra    Any extra data for the particle
     */
    public TrailEffect(Particle particle, T extra, TrailDataType<T> dataType) {
        this.particleId = particle.name();
        this.particle = particle;
        this.extra = extra;
        this.serializer = dataType::serialize;
        this.deserializer = dataType::deserialize;
    }

    /**
     * Create a new trail effect for the plugin
     *
     * @param particleId The particle id
     */
    public TrailEffect(String particleId) {
        this(particleId, null, null, null);
    }

    /**
     * Create a new trail effect for the plugin
     *
     * @param particle The particle
     *
     */
    public TrailEffect(Particle particle) {
        this(particle, null, null, null);
    }

    /**
     * Create a new trail effect for the plugin
     *
     * @param particle     The particle
     * @param extra        Any extra data for the particle
     * @param deserializer The deserializer for the data as a string
     * @param serializer   The serializer from a string to the extra
     */
    public TrailEffect(Particle particle, T extra, Function<String, T> deserializer, Function<T, String> serializer) {
        this.particleId = particle.name();
        this.particle = particle;
        this.extra = extra;
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    /**
     * Play the particle at the location for the receiver (global if null).
     * If effect was not previously established, will define a new builder
     *
     * @param position The position of the particle
     * @param receiver The player receiving the particle if available
     */
    public void play(@NotNull Location position, @Nullable Player receiver) {
        if (this.builder == null) {
            this.builder = this.particle.builder().extra(0);
            if (receiver != null) this.builder = this.builder.receivers(receiver);

            // yo, look away
            if (this.extra instanceof Color color) this.builder = this.builder.color(color);
            else if (this.extra instanceof TrailTransition(Color first, Color second)) this.builder = this.builder.colorTransition(first, second);
            else if (this.extra instanceof Material material) {
                if (this.particle.getDataType().equals(BlockData.class)) {
                    this.builder = this.builder.data(TrailUtils.getMaterialData(material));
                }

                if (this.particle.getDataType().equals(ItemStack.class)) {
                    this.builder = this.builder.data(new ItemStack(material));
                }
            }
        }

        this.builder.clone().location(position).spawn();
    }

    public String getExtraAsString() {
        if (this.extra == null) return null;

        return this.serializer.apply(this.extra);
    }

    public String getParticleId() {
        return particleId;
    }

    public T getExtra() {
        return extra;
    }

    public Particle getParticle() {
        return particle;
    }

    public void setParticle(Particle particle) {
        this.particle = particle;
    }

    public ParticleBuilder getBuilder() {
        return builder;
    }

    public void setBuilder(ParticleBuilder builder) {
        this.builder = builder;
    }

    public Function<String, T> getDeserializer() {
        return deserializer;
    }

    public Function<T, String> getSerializer() {
        return serializer;
    }
}
