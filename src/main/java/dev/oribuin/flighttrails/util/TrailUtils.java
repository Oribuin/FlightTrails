package dev.oribuin.flighttrails.util;

import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public final class TrailUtils {

    private static final Map<Material, BlockData> BLOCK_DATA_MAPPING = new HashMap<>();

    /**
     * Create block data from a material and cache it
     *
     * @param material The material to get from the map
     * @return The blockdata to get
     */
    public static BlockData getMaterialData(@NotNull Material material) {
        return BLOCK_DATA_MAPPING.computeIfAbsent(material, Material::createBlockData);
    }

    /**
     * Get an enum from a class or return null
     *
     * @param enumClass The class to get the value from
     * @param name      The name of the enum
     * @param <T>       The enum type
     * @return The enum if available, null otherwise
     */
    public static <T extends Enum<T>> T getEnum(Class<T> enumClass, String name) {
        if (enumClass == null || name == null) return null;

        try {
            return Enum.valueOf(enumClass, name.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

}
