package com.subut.anticheat.checks;

import com.subut.anticheat.SubutAntiCheat;
import com.subut.anticheat.ViolationManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AntiFreecam {
    
    private final SubutAntiCheat plugin;
    private BukkitTask task;
    private final Map<UUID, PlayerData> playerData;
    
    public AntiFreecam(SubutAntiCheat plugin) {
        this.plugin = plugin;
        this.playerData = new HashMap<>();
    }
    
    public void start() {
        int interval = plugin.getConfig().getInt("anti-freecam.check-interval", 5);
        
        task = new BukkitRunnable() {
            @Override
            public void run() {
                checkAllPlayers();
            }
        }.runTaskTimer(plugin, 20L, interval);
    }
    
    public void stop() {
        if (task != null) {
            task.cancel();
        }
    }
    
    private void checkAllPlayers() {
        double maxDistance = plugin.getConfig().getDouble("anti-freecam.max-camera-distance", 8);
        int kickThreshold = plugin.getConfig().getInt("anti-freecam.kick-threshold", 10);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("subutanticheat.bypass")) {
                continue;
            }
            
            UUID uuid = player.getUniqueId();
            PlayerData data = playerData.computeIfAbsent(uuid, k -> new PlayerData());
            
            Location currentLoc = player.getLocation();
            
            // First time tracking this player
            if (data.lastLocation == null) {
                data.lastLocation = currentLoc.clone();
                data.lastMoveTime = System.currentTimeMillis();
                continue;
            }
            
            // Check if player has moved
            boolean hasMoved = !isSameLocation(data.lastLocation, currentLoc);
            long timeSinceMove = System.currentTimeMillis() - data.lastMoveTime;
            
            if (hasMoved) {
                // Player moved legitimately
                data.lastLocation = currentLoc.clone();
                data.lastMoveTime = System.currentTimeMillis();
                data.suspiciousStillTime = 0;
            } else {
                // Player hasn't moved
                data.suspiciousStillTime = timeSinceMove;
                
                // Check if they've been still for too long while potentially using freecam
                // This is a simplified check - freecam is hard to detect server-side
                // We're looking for unusual patterns
                if (timeSinceMove > 5000 && isLookingAround(player, data)) {
                    handleFreecamViolation(player, kickThreshold);
                }
            }
            
            data.lastYaw = player.getLocation().getYaw();
            data.lastPitch = player.getLocation().getPitch();
        }
    }
    
    private boolean isSameLocation(Location loc1, Location loc2) {
        return Math.abs(loc1.getX() - loc2.getX()) < 0.01 &&
               Math.abs(loc1.getY() - loc2.getY()) < 0.01 &&
               Math.abs(loc1.getZ() - loc2.getZ()) < 0.01;
    }
    
    private boolean isLookingAround(Player player, PlayerData data) {
        float currentYaw = player.getLocation().getYaw();
        float currentPitch = player.getLocation().getPitch();
        
        // Check if head is moving significantly while body position is static
        float yawDiff = Math.abs(currentYaw - data.lastYaw);
        float pitchDiff = Math.abs(currentPitch - data.lastPitch);
        
        // Normalize yaw difference (handle 360 degree wrap)
        if (yawDiff > 180) {
            yawDiff = 360 - yawDiff;
        }
        
        // If looking around significantly while completely still
        return yawDiff > 5 || pitchDiff > 5;
    }
    
    private void handleFreecamViolation(Player player, int kickThreshold) {
        plugin.getViolationManager().addViolation(player, ViolationManager.ViolationType.FREECAM);
        
        int violations = plugin.getViolationManager().getViolations(player, ViolationManager.ViolationType.FREECAM);
        
        String prefix = ChatColor.translateAlternateColorCodes('&', 
            plugin.getConfig().getString("general.prefix", "&c[SubutAC]&r"));
        
        // Notify admins
        if (plugin.getConfig().getBoolean("actions.freecam-detection.notify")) {
            for (Player admin : Bukkit.getOnlinePlayers()) {
                if (admin.hasPermission("subutanticheat.admin")) {
                    admin.sendMessage(prefix + " " + ChatColor.YELLOW + player.getName() + 
                        ChatColor.GRAY + " might be using Freecam " +
                        ChatColor.RED + "[" + violations + "/" + kickThreshold + "]");
                }
            }
        }
        
        // Teleport back if configured
        if (plugin.getConfig().getBoolean("actions.freecam-detection.teleport-back")) {
            PlayerData data = playerData.get(player.getUniqueId());
            if (data != null && data.lastLocation != null) {
                player.teleport(data.lastLocation);
            }
        }
        
        // Kick if threshold reached
        if (violations >= kickThreshold && 
            plugin.getConfig().getBoolean("actions.freecam-detection.kick-on-threshold")) {
            
            Bukkit.getScheduler().runTask(plugin, () -> {
                player.kickPlayer(ChatColor.RED + "SubutAntiCheat\n\n" +
                    ChatColor.GRAY + "Suspected use of Freecam\n" +
                    ChatColor.DARK_GRAY + "Violations: " + violations);
            });
        }
    }
    
    public void removePlayer(UUID uuid) {
        playerData.remove(uuid);
    }
    
    private static class PlayerData {
        Location lastLocation;
        long lastMoveTime;
        long suspiciousStillTime;
        float lastYaw;
        float lastPitch;
    }
}
