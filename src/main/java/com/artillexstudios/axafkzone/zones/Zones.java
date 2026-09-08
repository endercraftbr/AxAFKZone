package com.artillexstudios.axafkzone.zones;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentHashMap;

public class Zones {
    private static final ConcurrentHashMap<String, Zone> zones = new ConcurrentHashMap<>();

    @NotNull
    public static ConcurrentHashMap<String, Zone> getZones() {
        return zones;
    }

    public static void addZone(@NotNull Zone zone) {
        zones.put(zone.getName(), zone);
    }

    @Nullable
    public static Zone getZoneByName(@NotNull String name) {
        if (!zones.containsKey(name)) return null;
        return zones.get(name);
    }

    public static void removeZone(@NotNull Zone zone) {
        zones.remove(zone.getName());
        zone.disable();
    }

    /**
     * Check if a player is currently in any AFK zone
     * @param player The player to check
     * @return true if player is in any zone, false otherwise
     */
    public static boolean isPlayerInAnyZone(@NotNull Player player) {
        for (Zone zone : zones.values()) {
            if (zone.getZonePlayers().containsKey(player)) {
                return true;
            }
        }
        return false;
    }
}
