package com.subut.anticheat;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ViolationManager {
    
    private final SubutAntiCheat plugin;
    private final Map<UUID, PlayerViolations> violations;
    
    public ViolationManager(SubutAntiCheat plugin) {
        this.plugin = plugin;
        this.violations = new HashMap<>();
        startResetTask();
    }
    
    public void addViolation(Player player, ViolationType type) {
        if (player.hasPermission("subutanticheat.bypass")) {
            return;
        }
        
        UUID uuid = player.getUniqueId();
        PlayerViolations pv = violations.computeIfAbsent(uuid, k -> new PlayerViolations());
        
        switch (type) {
            case FREECAM:
                pv.freecamViolations++;
                break;
            case ESP:
                pv.espViolations++;
                break;
        }
        
        pv.lastViolation = System.currentTimeMillis();
    }
    
    public int getViolations(Player player, ViolationType type) {
        PlayerViolations pv = violations.get(player.getUniqueId());
        if (pv == null) return 0;
        
        switch (type) {
            case FREECAM:
                return pv.freecamViolations;
            case ESP:
                return pv.espViolations;
            default:
                return 0;
        }
    }
    
    public void resetViolations(Player player) {
        violations.remove(player.getUniqueId());
    }
    
    private void startResetTask() {
        int resetTime = plugin.getConfig().getInt("anti-freecam.violation-reset-time", 60);
        
        new BukkitRunnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                long resetThreshold = resetTime * 1000L;
                
                violations.entrySet().removeIf(entry -> 
                    currentTime - entry.getValue().lastViolation > resetThreshold
                );
            }
        }.runTaskTimer(plugin, 20L * 10, 20L * 10); // Run every 10 seconds
    }
    
    public enum ViolationType {
        FREECAM,
        ESP
    }
    
    private static class PlayerViolations {
        int freecamViolations = 0;
        int espViolations = 0;
        long lastViolation = System.currentTimeMillis();
    }
}
