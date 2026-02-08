package com.subut.anticheat.commands;

import com.subut.anticheat.SubutAntiCheat;
import com.subut.anticheat.ViolationManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SubutACCommand implements CommandExecutor, TabCompleter {
    
    private final SubutAntiCheat plugin;
    
    public SubutACCommand(SubutAntiCheat plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("subutanticheat.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "reload":
                handleReload(sender);
                break;
                
            case "stats":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /subutac stats <player>");
                    return true;
                }
                handleStats(sender, args[1]);
                break;
                
            case "toggle":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /subutac toggle <esp|freecam>");
                    return true;
                }
                handleToggle(sender, args[1]);
                break;
                
            case "reset":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /subutac reset <player>");
                    return true;
                }
                handleReset(sender, args[1]);
                break;
                
            default:
                sendHelp(sender);
                break;
        }
        
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "===== SubutAntiCheat Commands =====");
        sender.sendMessage(ChatColor.YELLOW + "/subutac reload" + ChatColor.GRAY + " - Reload the configuration");
        sender.sendMessage(ChatColor.YELLOW + "/subutac stats <player>" + ChatColor.GRAY + " - View player violations");
        sender.sendMessage(ChatColor.YELLOW + "/subutac toggle <esp|freecam>" + ChatColor.GRAY + " - Toggle checks");
        sender.sendMessage(ChatColor.YELLOW + "/subutac reset <player>" + ChatColor.GRAY + " - Reset player violations");
    }
    
    private void handleReload(CommandSender sender) {
        plugin.reload();
        sender.sendMessage(ChatColor.GREEN + "SubutAntiCheat configuration reloaded!");
    }
    
    private void handleStats(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return;
        }
        
        int freecamViolations = plugin.getViolationManager()
            .getViolations(target, ViolationManager.ViolationType.FREECAM);
        int espViolations = plugin.getViolationManager()
            .getViolations(target, ViolationManager.ViolationType.ESP);
        
        sender.sendMessage(ChatColor.GOLD + "===== " + target.getName() + " Statistics =====");
        sender.sendMessage(ChatColor.YELLOW + "Freecam Violations: " + ChatColor.WHITE + freecamViolations);
        sender.sendMessage(ChatColor.YELLOW + "ESP Violations: " + ChatColor.WHITE + espViolations);
    }
    
    private void handleToggle(CommandSender sender, String checkType) {
        switch (checkType.toLowerCase()) {
            case "esp":
                boolean espEnabled = plugin.getConfig().getBoolean("anti-esp.enabled");
                plugin.getConfig().set("anti-esp.enabled", !espEnabled);
                plugin.saveConfig();
                
                if (!espEnabled) {
                    plugin.getAntiESP().start();
                    sender.sendMessage(ChatColor.GREEN + "Anti-ESP has been enabled!");
                } else {
                    plugin.getAntiESP().stop();
                    sender.sendMessage(ChatColor.YELLOW + "Anti-ESP has been disabled!");
                }
                break;
                
            case "freecam":
                boolean freecamEnabled = plugin.getConfig().getBoolean("anti-freecam.enabled");
                plugin.getConfig().set("anti-freecam.enabled", !freecamEnabled);
                plugin.saveConfig();
                
                if (!freecamEnabled) {
                    plugin.getAntiFreecam().start();
                    sender.sendMessage(ChatColor.GREEN + "Anti-Freecam has been enabled!");
                } else {
                    plugin.getAntiFreecam().stop();
                    sender.sendMessage(ChatColor.YELLOW + "Anti-Freecam has been disabled!");
                }
                break;
                
            default:
                sender.sendMessage(ChatColor.RED + "Unknown check type! Use: esp or freecam");
                break;
        }
    }
    
    private void handleReset(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return;
        }
        
        plugin.getViolationManager().resetViolations(target);
        sender.sendMessage(ChatColor.GREEN + "Reset violations for " + target.getName());
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            completions.addAll(Arrays.asList("reload", "stats", "toggle", "reset"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("toggle")) {
                completions.addAll(Arrays.asList("esp", "freecam"));
            } else if (args[0].equalsIgnoreCase("stats") || args[0].equalsIgnoreCase("reset")) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    completions.add(player.getName());
                }
            }
        }
        
        return completions;
    }
}
