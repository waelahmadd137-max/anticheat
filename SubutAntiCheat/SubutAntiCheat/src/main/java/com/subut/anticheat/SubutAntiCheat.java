package com.subut.anticheat;

import com.subut.anticheat.checks.AntiESP;
import com.subut.anticheat.checks.AntiFreecam;
import com.subut.anticheat.commands.SubutACCommand;
import com.subut.anticheat.listeners.PlayerListener;
import org.bukkit.plugin.java.JavaPlugin;

public class SubutAntiCheat extends JavaPlugin {
    
    private static SubutAntiCheat instance;
    private AntiESP antiESP;
    private AntiFreecam antiFreecam;
    private ViolationManager violationManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        // Save default config
        saveDefaultConfig();
        
        // Initialize managers and checks
        violationManager = new ViolationManager(this);
        antiESP = new AntiESP(this);
        antiFreecam = new AntiFreecam(this);
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        // Register commands
        getCommand("subutac").setExecutor(new SubutACCommand(this));
        
        // Start checks
        if (getConfig().getBoolean("anti-esp.enabled")) {
            antiESP.start();
            getLogger().info("Anti-ESP enabled");
        }
        
        if (getConfig().getBoolean("anti-freecam.enabled")) {
            antiFreecam.start();
            getLogger().info("Anti-Freecam enabled");
        }
        
        getLogger().info("SubutAntiCheat has been enabled!");
    }
    
    @Override
    public void onDisable() {
        // Stop all checks
        if (antiESP != null) {
            antiESP.stop();
        }
        if (antiFreecam != null) {
            antiFreecam.stop();
        }
        
        getLogger().info("SubutAntiCheat has been disabled!");
    }
    
    public void reload() {
        reloadConfig();
        
        // Restart checks
        if (antiESP != null) {
            antiESP.stop();
        }
        if (antiFreecam != null) {
            antiFreecam.stop();
        }
        
        if (getConfig().getBoolean("anti-esp.enabled")) {
            antiESP.start();
        }
        if (getConfig().getBoolean("anti-freecam.enabled")) {
            antiFreecam.start();
        }
    }
    
    public static SubutAntiCheat getInstance() {
        return instance;
    }
    
    public AntiESP getAntiESP() {
        return antiESP;
    }
    
    public AntiFreecam getAntiFreecam() {
        return antiFreecam;
    }
    
    public ViolationManager getViolationManager() {
        return violationManager;
    }
}
