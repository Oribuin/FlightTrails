package dev.oribuin.flighttrails.model;

import org.bukkit.Color;
import org.bukkit.Material;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class TrailDataTypes {

    public static TrailDataType<Material> MATERIAL_TYPE = new TrailDataType<>() {
        @Override
        public Material deserialize(@Nullable String value) {
            return value != null ? Material.matchMaterial(value) : null;
        }

        @Override
        public String serialize(@Nullable Material value) {
            return value != null ? value.name() : null;
        }
    };

    public static TrailDataType<Color> COLOR_TYPE = new TrailDataType<>() {
        @Override
        public @NonNull Color deserialize(@Nullable String value) {
            if (value == null) return Color.WHITE;

            java.awt.Color decoded = java.awt.Color.decode(value);
            return Color.fromRGB(decoded.getRed(), decoded.getGreen(), decoded.getBlue());
        }

        @Override
        public @Nullable String serialize(@Nullable Color value) {
            if (value == null) return null;
            return "#" + String.format("%02x%02x%02x", value.getRed(), value.getGreen(), value.getBlue());
        }
    };
}
