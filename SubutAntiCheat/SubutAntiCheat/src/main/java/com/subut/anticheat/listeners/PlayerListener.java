package com.subut.anticheat.listeners;

import com.subut.anticheat.SubutAntiCheat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    
    private final SubutAntiCheat plugin;
    
    public PlayerListener(SubutAntiCheat plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Ensure all players can see the joining player if they have line of sight
        // This will be handled by the Anti-ESP check task
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Clean up player data
        if (plugin.getAntiFreecam() != null) {
            plugin.getAntiFreecam().removePlayer(player.getUniqueId());
        }
        
        // Reset violations
        plugin.getViolationManager().resetViolations(player);
        
        // Show player to everyone (cleanup)
        for (Player online : plugin.getServer().getOnlinePlayers()) {
            online.showPlayer(plugin, player);
        }
    }
}
