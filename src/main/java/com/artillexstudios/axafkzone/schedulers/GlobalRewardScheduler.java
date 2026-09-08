package com.artillexstudios.axafkzone.schedulers;

import com.artillexstudios.axafkzone.reward.Reward;
import com.artillexstudios.axafkzone.utils.RandomUtils;
import com.artillexstudios.axafkzone.zones.Zones;
import com.artillexstudios.axapi.libs.boostedyaml.block.implementation.Section;
import com.artillexstudios.axapi.utils.ActionBar;
import com.artillexstudios.axapi.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.artillexstudios.axafkzone.AxAFKZone.CONFIG;

public class GlobalRewardScheduler {
    private static ScheduledExecutorService service = null;
    private static final ConcurrentHashMap<Player, Integer> trackedPlayers = new ConcurrentHashMap<>();
    private static final LinkedList<Reward> globalRewards = new LinkedList<>();
    private static boolean enabled = false;
    private static String permission = "axafkzone.globalreward";
    private static int intervalSeconds = 300;
    private static int rollAmount = 1;

    public static void start() {
        if (service != null) service.shutdown();

        // Load configuration
        loadConfig();

        // If disabled, don't start
        if (!enabled) return;

        service = Executors.newSingleThreadScheduledExecutor();
        service.scheduleAtFixedRate(() -> {
            try {
                tick();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }, 1000, 1000, TimeUnit.MILLISECONDS); // Run every 1 second (1000ms)
    }

    public static void stop() {
        if (service == null) return;
        service.shutdown();
        trackedPlayers.clear();
    }

    private static void loadConfig() {
        Section globalSection = CONFIG.getSection("global-rewards");
        if (globalSection == null) {
            enabled = false;
            return;
        }

        enabled = globalSection.getBoolean("enabled", false);
        permission = globalSection.getString("permission", "axafkzone.globalreward");
        intervalSeconds = globalSection.getInt("interval-seconds", 300);
        rollAmount = globalSection.getInt("roll-amount", 1);

        // Load rewards
        globalRewards.clear();
        var rewardsList = globalSection.getMapList("rewards");
        if (rewardsList != null) {
            for (var rewardMap : rewardsList) {
                globalRewards.add(new Reward((Map<Object, Object>) rewardMap));
            }
        }
    }

    private static void tick() {
        // Process online players
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Check if player has permission
            if (!player.hasPermission(permission)) {
                trackedPlayers.remove(player);
                continue;
            }

            // Check if player is in any AFK zone
            if (Zones.isPlayerInAnyZone(player)) {
                // Player is in zone, keep them tracked but don't increment
                // This ensures when they leave the zone, the timer is preserved
                continue;
            }

            // Increment player's time
            int currentTime = trackedPlayers.getOrDefault(player, 0);
            int newTime = currentTime + 1;
            trackedPlayers.put(player, newTime);

            // Check if player reached the reward interval
            if (newTime >= intervalSeconds && newTime % intervalSeconds == 0) {
                giveGlobalRewards(player);
                // Reset timer after giving reward
                trackedPlayers.put(player, 0);
            }
        }

        // Clean up disconnected players
        trackedPlayers.entrySet().removeIf(entry -> !entry.getKey().isOnline());
    }

    private static void giveGlobalRewards(Player player) {
        if (globalRewards.isEmpty()) return;

        // Roll rewards
        List<Reward> rolledRewards;
        if (rollAmount == -1) {
            rolledRewards = RandomUtils.rollIndependent(globalRewards);
        } else {
            HashMap<Reward, Double> weightedRewards = new HashMap<>();
            for (Reward reward : globalRewards) {
                weightedRewards.put(reward, reward.getChance());
            }
            rolledRewards = new ArrayList<>();
            for (int i = 0; i < rollAmount; i++) {
                Reward reward = RandomUtils.randomValue(weightedRewards);
                if (reward != null) {
                    rolledRewards.add(reward);
                }
            }
        }

        // Give rewards and send actionbar
        for (Reward reward : rolledRewards) {
            reward.run(player);

            // Send simple actionbar with display text
            String display = reward.getDisplay();
            if (display != null && !display.isBlank()) {
                ActionBar.send(player, StringUtils.format(display));
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void reload() {
        stop();
        start();
    }
}
