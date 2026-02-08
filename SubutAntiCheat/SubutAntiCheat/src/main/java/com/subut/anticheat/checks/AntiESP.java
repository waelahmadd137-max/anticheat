package com.subut.anticheat.checks;

import com.subut.anticheat.SubutAntiCheat;
import com.subut.anticheat.ViolationManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class AntiESP {
    
    private final SubutAntiCheat plugin;
    private BukkitTask task;
    
    public AntiESP(SubutAntiCheat plugin) {
        this.plugin = plugin;
    }
    
    public void start() {
        int interval = plugin.getConfig().getInt("anti-esp.check-interval", 10);
        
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
        double hideDistance = plugin.getConfig().getDouble("anti-esp.hide-distance", 48);
        double maxWallDistance = plugin.getConfig().getDouble("anti-esp.max-wall-distance", 32);
        
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.hasPermission("subutanticheat.bypass")) {
                continue;
            }
            
            for (Player target : Bukkit.getOnlinePlayers()) {
                if (viewer.equals(target)) continue;
                if (!viewer.getWorld().equals(target.getWorld())) continue;
                
                Location viewerLoc = viewer.getEyeLocation();
                Location targetLoc = target.getLocation();
                
                double distance = viewerLoc.distance(targetLoc);
                
                // If too far, always hide
                if (distance > hideDistance) {
                    viewer.hidePlayer(plugin, target);
                    continue;
                }
                
                // Check line of sight
                if (distance <= maxWallDistance) {
                    if (hasLineOfSight(viewerLoc, targetLoc)) {
                        viewer.showPlayer(plugin, target);
                    } else {
                        viewer.hidePlayer(plugin, target);
                        
                        if (plugin.getConfig().getBoolean("general.debug-mode")) {
                            notifyESPAttempt(viewer, target, distance);
                        }
                    }
                } else {
                    // Beyond wall distance but within hide distance
                    if (hasLineOfSight(viewerLoc, targetLoc)) {
                        viewer.showPlayer(plugin, target);
                    } else {
                        viewer.hidePlayer(plugin, target);
                    }
                }
            }
        }
    }
    
    private boolean hasLineOfSight(Location from, Location to) {
        Vector direction = to.toVector().subtract(from.toVector());
        double distance = from.distance(to);
        
        RayTraceResult result = from.getWorld().rayTraceBlocks(
            from, 
            direction.normalize(), 
            distance,
            org.bukkit.FluidCollisionMode.NEVER,
            true
        );
        
        // If no block hit, there's a clear line of sight
        return result == null || result.getHitBlock() == null;
    }
    
    private void notifyESPAttempt(Player viewer, Player target, double distance) {
        if (!plugin.getConfig().getBoolean("actions.esp-detection.notify")) {
            return;
        }
        
        String prefix = ChatColor.translateAlternateColorCodes('&', 
            plugin.getConfig().getString("general.prefix", "&c[SubutAC]&r"));
        
        for (Player admin : Bukkit.getOnlinePlayers()) {
            if (admin.hasPermission("subutanticheat.admin")) {
                admin.sendMessage(prefix + " " + ChatColor.YELLOW + viewer.getName() + 
                    ChatColor.GRAY + " might be using ESP (trying to see " + 
                    ChatColor.YELLOW + target.getName() + 
                    ChatColor.GRAY + " through walls at " + 
                    String.format("%.1f", distance) + " blocks)");
            }
        }
        
        plugin.getViolationManager().addViolation(viewer, ViolationManager.ViolationType.ESP);
    }
}
