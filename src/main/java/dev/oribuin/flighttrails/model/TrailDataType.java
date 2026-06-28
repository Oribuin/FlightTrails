package dev.oribuin.flighttrails.model;

import org.jetbrains.annotations.Nullable;

public interface TrailDataType<T> {

    /**
     * Create a new data type for the plugin
     *
     * @param value The value in text form
     * @return The value created from the string
     */
    @Nullable T deserialize(@Nullable String value);

    /**
     * Serialize the value into a readable string
     *
     * @param value The value to serialize
     * @return The resulting string if available
     */
    @Nullable String serialize(@Nullable T value);
}
