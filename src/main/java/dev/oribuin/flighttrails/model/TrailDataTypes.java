package dev.oribuin.flighttrails.model;

import dev.oribuin.flighttrails.model.effect.TrailTransition;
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
    
    public static TrailDataType<TrailTransition> TRANSITION_TYPE = new TrailDataType<>() {
        @Override
        public @NonNull TrailTransition deserialize(@Nullable String value) {
            TrailTransition basicTransition = new TrailTransition(Color.WHITE, Color.BLACK);
            if (value == null) return basicTransition;

            String[] split = value.split("-");
            if (split.length != 2) return basicTransition;

            Color first = COLOR_TYPE.deserialize(split[0]);
            Color second = COLOR_TYPE.deserialize(split[1]);

            if (first == null || second == null) return basicTransition;
            return new TrailTransition(first, second);
        }

        @Override
        public @Nullable String serialize(@Nullable TrailTransition value) {
            if (value == null || value.first() == null || value.second() == null) return null;
            
            String first = COLOR_TYPE.serialize(value.first());
            String second = COLOR_TYPE.serialize(value.second());
            
            return first + "-" + second;
        }
    };
    
}
